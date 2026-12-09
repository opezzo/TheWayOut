package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlack
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

enum class PassSystemKind {
    SEASON_PASS,
    TOWER_BATTLE_PASS,
}

enum class SeasonPassTrackId(
    val id: String,
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val accentColor: Color,
    val claimPrefix: String,
    val capstoneRangerId: String? = null,
    val systemKind: PassSystemKind = PassSystemKind.SEASON_PASS,
    val gemColor: GemColor? = null,
    val associatedTowerId: BattleTowerId? = null,
    val xpPerRank: Int = BattlePassCatalog.XP_PER_RANK,
) {
    // Season Pass 1 — Reference Pass (100% Untouched)
    GENERAL(
        id = "general",
        title = "Morphin Wave Season Pass",
        shortLabel = "Season Pass 1",
        subtitle = "200 Ranks + Prestige • Shards, Materials & Grid Creds",
        accentColor = MorphinGold,
        claimPrefix = "F_",
        capstoneRangerId = null,
        systemKind = PassSystemKind.SEASON_PASS,
        gemColor = null,
        associatedTowerId = null,
        xpPerRank = BattlePassCatalog.XP_PER_RANK,
    ),

    // Six New Color-Themed Season Passes (Tuned progression: 125 XP/Rank, 3-Choice Battlizer Finale)
    COLOR_RED(
        id = "season_crimson",
        title = "Crimson Flame Season Pass",
        shortLabel = "Crimson",
        subtitle = "200 Ranks • Crimson Rangers, Crystals, Gems & Rank 200 Battlizer Selection",
        accentColor = RangerCrimson,
        claimPrefix = "COLOR_RED_",
        capstoneRangerId = null,
        systemKind = PassSystemKind.SEASON_PASS,
        gemColor = GemColor.RED,
        associatedTowerId = null,
        xpPerRank = ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK,
    ),
    COLOR_BLUE(
        id = "season_cobalt",
        title = "Cobalt Surge Season Pass",
        shortLabel = "Cobalt",
        subtitle = "200 Ranks • Cobalt Rangers, Crystals, Gems & Rank 200 Battlizer Selection",
        accentColor = RangerBlue,
        claimPrefix = "COLOR_BLUE_",
        capstoneRangerId = null,
        systemKind = PassSystemKind.SEASON_PASS,
        gemColor = GemColor.BLUE,
        associatedTowerId = null,
        xpPerRank = ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK,
    ),
    COLOR_GREEN(
        id = "season_emerald",
        title = "Emerald Dragon Season Pass",
        shortLabel = "Emerald",
        subtitle = "200 Ranks • Emerald Rangers, Crystals, Gems & Rank 200 Battlizer Selection",
        accentColor = DragonEmerald,
        claimPrefix = "COLOR_GREEN_",
        capstoneRangerId = null,
        systemKind = PassSystemKind.SEASON_PASS,
        gemColor = GemColor.GREEN,
        associatedTowerId = null,
        xpPerRank = ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK,
    ),
    COLOR_YELLOW(
        id = "season_solar",
        title = "Solar Thunder Season Pass",
        shortLabel = "Solar",
        subtitle = "200 Ranks • Solar Rangers, Crystals, Gems & Rank 200 Battlizer Selection",
        accentColor = RangerYellow,
        claimPrefix = "COLOR_YELLOW_",
        capstoneRangerId = null,
        systemKind = PassSystemKind.SEASON_PASS,
        gemColor = GemColor.YELLOW,
        associatedTowerId = null,
        xpPerRank = ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK,
    ),
    COLOR_BLACK(
        id = "season_obsidian",
        title = "Obsidian Shadow Season Pass",
        shortLabel = "Obsidian",
        subtitle = "200 Ranks • Obsidian Rangers, Crystals, Gems & Rank 200 Battlizer Selection",
        accentColor = Color(0xFF94A3B8),
        claimPrefix = "COLOR_BLACK_",
        capstoneRangerId = null,
        systemKind = PassSystemKind.SEASON_PASS,
        gemColor = GemColor.BLACK,
        associatedTowerId = null,
        xpPerRank = ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK,
    ),
    COLOR_GOLD(
        id = "season_aurelia",
        title = "Aurelia Sovereign Season Pass",
        shortLabel = "Aurelia",
        subtitle = "200 Ranks • Aurelia Rangers, Crystals, Gems & Rank 200 Battlizer Selection",
        accentColor = MorphinGold,
        claimPrefix = "COLOR_GOLD_",
        capstoneRangerId = null,
        systemKind = PassSystemKind.SEASON_PASS,
        gemColor = GemColor.GOLD,
        associatedTowerId = null,
        xpPerRank = ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK,
    ),

    // Tower Battle Passes — Relocated Exclusively Into Their Respective Tower Blades
    STANDARD_TOWER(
        id = "standard_tower",
        title = "Standard Tower Battle Pass",
        shortLabel = "Standard Tower",
        subtitle = "200 Ranks + Prestige • Rank 200 Unlocks Purple Wolf Ranger (RJ)",
        accentColor = ShadowViolet,
        claimPrefix = "STANDARD_TOWER_",
        capstoneRangerId = "jungle_purple",
        systemKind = PassSystemKind.TOWER_BATTLE_PASS,
        gemColor = null,
        associatedTowerId = BattleTowerId.STANDARD,
        xpPerRank = BattlePassCatalog.XP_PER_RANK,
    ),
    ADVANCED_TOWER(
        id = "advanced_tower",
        title = "Advanced Tower Battle Pass",
        shortLabel = "Advanced Tower",
        subtitle = "200 Ranks + Prestige • Rank 200 Unlocks Gold Zeo Ranger",
        accentColor = MorphinGold,
        claimPrefix = "ADVANCED_TOWER_",
        capstoneRangerId = "zeo_gold",
        systemKind = PassSystemKind.TOWER_BATTLE_PASS,
        gemColor = null,
        associatedTowerId = BattleTowerId.ADVANCED,
        xpPerRank = BattlePassCatalog.XP_PER_RANK,
    ),
    GALAXY_TOWER(
        id = "galaxy_tower",
        title = "Galaxy Stratoforce Tower Pass",
        shortLabel = "Galaxy Tower",
        subtitle = "200 Ranks + Prestige • Rank 150 Unlocks Stratoforce Megazord • Rank 200 Unlocks Lost Galaxy Phoenix Ranger",
        accentColor = CyberCyan,
        claimPrefix = "GALAXY_TOWER_",
        capstoneRangerId = "lost_galaxy_phoenix",
        systemKind = PassSystemKind.TOWER_BATTLE_PASS,
        gemColor = null,
        associatedTowerId = BattleTowerId.GALAXY_STRATOFORCE,
        xpPerRank = BattlePassCatalog.XP_PER_RANK,
    ),
    AQUITAR_RED_TOWER(
        id = "aquitar_red_tower",
        title = "Aquitar Crimson Spire Tower Pass",
        shortLabel = "Aquitar Red",
        subtitle = "200 Ranks + Prestige • Rank 200 Unlocks Red Alien Ranger (Aurico)",
        accentColor = RangerCrimson,
        claimPrefix = "AQUITAR_RED_TOWER_",
        capstoneRangerId = "alien_red",
        systemKind = PassSystemKind.TOWER_BATTLE_PASS,
        gemColor = null,
        associatedTowerId = BattleTowerId.AQUITAR_RED_SPIRE,
        xpPerRank = BattlePassCatalog.XP_PER_RANK,
    ),
    AQUITAR_BLACK_TOWER(
        id = "aquitar_black_tower",
        title = "Aquitar Obsidian Trench Tower Pass",
        shortLabel = "Aquitar Black",
        subtitle = "200 Ranks + Prestige • Rank 200 Unlocks Black Alien Ranger (Corcus)",
        accentColor = ShadowViolet,
        claimPrefix = "AQUITAR_BLACK_TOWER_",
        capstoneRangerId = "alien_black",
        systemKind = PassSystemKind.TOWER_BATTLE_PASS,
        gemColor = null,
        associatedTowerId = BattleTowerId.AQUITAR_BLACK_ABYSS,
        xpPerRank = BattlePassCatalog.XP_PER_RANK,
    ),
    ASTRO_SPACE_TOWER(
        id = "astro_space_tower",
        title = "Astro Starlight Spire Tower Pass",
        shortLabel = "Astro Spire",
        subtitle = "200 Ranks + Prestige • Rank 150 Unlocks In Space Yellow • Rank 200 Unlocks In Space Pink",
        accentColor = Color(0xFFF472B6),
        claimPrefix = "ASTRO_SPACE_TOWER_",
        capstoneRangerId = "in_space_pink",
        systemKind = PassSystemKind.TOWER_BATTLE_PASS,
        gemColor = null,
        associatedTowerId = BattleTowerId.ASTRO_SPACE_SPIRE,
        xpPerRank = BattlePassCatalog.XP_PER_RANK,
    );

    val isSeasonPass: Boolean
        get() = systemKind == PassSystemKind.SEASON_PASS

    val isTowerBattlePass: Boolean
        get() = systemKind == PassSystemKind.TOWER_BATTLE_PASS

    val isColorSeasonPass: Boolean
        get() = systemKind == PassSystemKind.SEASON_PASS && gemColor != null

    val maxBaseXp: Long
        get() = BattlePassCatalog.MAX_BASE_RANK.toLong() * xpPerRank.toLong()

    fun rankClaimKey(rank: Int): String = "$claimPrefix$rank"

    fun prestigeClaimKey(rankNum: Int): String = when (this) {
        GENERAL -> "P_$rankNum"
        else -> "${id.uppercase()}_P_$rankNum"
    }

    companion object {
        fun fromId(id: String?): SeasonPassTrackId =
            entries.find { it.id == id } ?: GENERAL
    }
}

enum class PassRewardCategory(val label: String) {
    SUIT_FORM("MODE CHANGE FORM"),
    RANGER_SHARDS("RANGER SHARDS"),
    ZORD_SHARDS("ZORD SHARDS"),
    GRID_CREDS("GRID CREDS"),
    CURRENCY("CURRENCIES"),
    SUPPLY_KEYS("SUPPLY VAULT"),
    ZORD_MATERIALS("ZORD MATERIALS"),
    CRYSTALS("COLOR CRYSTALS"),
    COSMETICS("COSMETICS"),
}

enum class PassActCadence(val label: String, val accent: Color) {
    DAILY("DAILY CHALLENGE", DragonEmerald),
    WEEKLY("WEEKLY CHALLENGE", MorphinGold),
    ELITE_WEEKLY("ELITE CHALLENGE", RangerCrimson),
}

/**
 * Equippable alternate Ranger Suit Form earned via the Season Pass or Cred Shop.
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
    val isModeChangeForm: Boolean = false,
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
    val materialX: Int = 0,
    val materialY: Int = 0,
    val materialZ: Int = 0,
    val gemColor: GemColor? = null,
    val gemTier: GemTier? = null,
    val gemAmount: Int = 0,
    val unlockRangerId: String? = null,
    val unlockZordId: String? = null,
    val cosmeticId: String? = null,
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
    val cosmeticId: String? = null,
    val materialX: Int = 0,
    val materialY: Int = 0,
    val materialZ: Int = 0,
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
    val trackId: SeasonPassTrackId = SeasonPassTrackId.GENERAL,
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
        get() = currentXp >= trackId.maxBaseXp
}

object BattlePassCatalog {
    const val SEASON_TITLE = "MORPHIN WAVE: SHATTERED GRID"
    const val XP_PER_RANK = 100
    const val MAX_BASE_RANK = 200
    const val MAX_BASE_XP = MAX_BASE_RANK * XP_PER_RANK
    const val PRESTIGE_CREDS_PER_RANK = 25
    const val PRESTIGE_CRED_REWARD = PRESTIGE_CREDS_PER_RANK.toLong()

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
            unlockSourceLabel = "Morphin Wave Pass • Rank 5",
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
            unlockSourceLabel = "Morphin Wave Pass • Rank 10",
            isModeChangeForm = true,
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
            unlockSourceLabel = "Morphin Wave Pass • Rank 12",
            isModeChangeForm = true,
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
            unlockSourceLabel = "Morphin Wave Pass • Rank 15",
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
            unlockSourceLabel = "Cred Shop • 60 Grid Creds",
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
            unlockSourceLabel = "Cred Shop • 60 Grid Creds",
        ),
        SuitFormDef(
            id = "suit_jungle_purple_master",
            rangerId = "jungle_purple",
            name = "Jungle Master Wolf Gi",
            subtitle = "Unlocked Animal Spirit Form",
            description = "White-accented Pai Zhuq master uniform radiating heightened violet Wolf Spirit chi.",
            primaryAccent = ShadowViolet,
            trimAccent = Color.White,
            atkBonusPercent = 9,
            spdBonus = 6,
            unlockSourceLabel = "Standard Tower Pass • Rank 150 / Cred Shop",
        ),
        SuitFormDef(
            id = "suit_zeo_gold_sovereign",
            rangerId = "zeo_gold",
            name = "Pyramidis Sovereign Plate",
            subtitle = "Triforian Royal Crest",
            description = "Gleaming gold battle mantle reinforced by the Triforian Triad pyramid resonance.",
            primaryAccent = MorphinGold,
            trimAccent = CyberCyan,
            hpBonusPercent = 7,
            atkBonusPercent = 9,
            defBonusPercent = 7,
            unlockSourceLabel = "Advanced Tower Pass • Rank 150 / Cred Shop",
        ),
        SuitFormDef(
            id = "suit_turbo_red_phantom",
            rangerId = "turbo_red",
            name = "Phantom Overdrive Suit",
            subtitle = "Expedition Pass Lv. 50 Form",
            description = "Sleek obsidian-crimson racing chassis infused with Phantom Ranger stealth telemetry.",
            primaryAccent = RangerCrimson,
            trimAccent = MorphinGold,
            atkBonusPercent = 8,
            spdBonus = 5,
            unlockSourceLabel = "Expedition Pass • Lv. 50",
        ),
        SuitFormDef(
            id = "suit_turbo_blue_hydraulic",
            rangerId = "turbo_blue",
            name = "Hydraulic Overboost Rig",
            subtitle = "Expedition Pass Lv. 150 Form",
            description = "Reinforced cobalt turbine plating engineered for heavy rescue sprints.",
            primaryAccent = RangerBlue,
            trimAccent = CyberCyan,
            hpBonusPercent = 7,
            defBonusPercent = 7,
            unlockSourceLabel = "Expedition Pass • Lv. 150",
        ),
        SuitFormDef(
            id = "suit_turbo_green_overclock",
            rangerId = "turbo_green",
            name = "Desert Thunder Overclock",
            subtitle = "Expedition Pass Lv. 250 Form",
            description = "High-torque emerald-gold armor channeling dual Turbo Cannon capacitors.",
            primaryAccent = DragonEmerald,
            trimAccent = MorphinGold,
            atkBonusPercent = 9,
            hpBonusPercent = 6,
            unlockSourceLabel = "Expedition Pass • Lv. 250",
        ),
        SuitFormDef(
            id = "suit_turbo_pink_slipstream",
            rangerId = "turbo_pink",
            name = "Wind Chaser Slipstream",
            subtitle = "Expedition Pass Lv. 350 Form",
            description = "Aerodynamic magenta-pearl suit tuned for high-altitude reconnaissance.",
            primaryAccent = Color(0xFFEC4899),
            trimAccent = Color.White,
            spdBonus = 8,
            defBonusPercent = 6,
            unlockSourceLabel = "Expedition Pass • Lv. 350",
        ),
        SuitFormDef(
            id = "suit_centurion_marshal",
            rangerId = "turbo_blue_centurion",
            name = "Intergalactic Marshal Plate",
            subtitle = "Expedition Pass Lv. 450 Form",
            description = "Ceremonial white-cobalt peacekeeping mantle with amplified Synergizer beacons.",
            primaryAccent = CyberCyan,
            trimAccent = MorphinGold,
            hpBonusPercent = 8,
            atkBonusPercent = 8,
            defBonusPercent = 8,
            unlockSourceLabel = "Expedition Pass • Lv. 450",
        ),
        SuitFormDef(
            id = "suit_ninja_crimson_plate",
            rangerId = "ninja_crimson",
            name = "Thunder Academy Horned Plate",
            subtitle = "Reinforced Crimson Beetle Mantle",
            description = "Heavy gilded shoulder armor surging with high-voltage Crimson Thunder lightning.",
            primaryAccent = Color(0xFF991B1B),
            trimAccent = MorphinGold,
            hpBonusPercent = 6,
            atkBonusPercent = 8,
            unlockSourceLabel = "Cred Shop • 60 Grid Creds",
        ),
        // ---- Combat Codex Rewards: Dino Thunder Super Dino Mode ----
        SuitFormDef(
            id = "suit_dino_red_super",
            rangerId = "dino_red",
            name = "Super Dino Tyranno",
            subtitle = "Awakened Red Dino-Gem Mode",
            description = "Primal crimson plates sprout jagged Tyranno shoulder, forearm, and shin spikes powered by the Red Dino Gem.",
            primaryAccent = RangerCrimson,
            trimAccent = Color.White,
            atkBonusPercent = 8,
            spdBonus = 5,
            unlockSourceLabel = "Combat Codex • Zeltrax Dossier 100%",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_dino_yellow_super",
            rangerId = "dino_yellow",
            name = "Super Dino Ptera",
            subtitle = "Awakened Yellow Dino-Gem Mode",
            description = "Razor-edged golden Ptera wing-spikes flare along the limbs, amplifying sonic shrieks and aerial agility.",
            primaryAccent = RangerYellow,
            trimAccent = MorphinGold,
            spdBonus = 8,
            atkBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Tyrannodrone Dossier 100%",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_dino_white_super",
            rangerId = "dino_white",
            name = "Super Dino Drago",
            subtitle = "Awakened White Dino-Gem Mode",
            description = "Obsidian-trimmed ivory armor erupts with serrated Drago spikes and surging White Dino Gem energy.",
            primaryAccent = Color.White,
            trimAccent = RangerCrimson,
            atkBonusPercent = 9,
            defBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Mesogog's Dino Lab 100%",
            isModeChangeForm = true,
        ),
        // ---- Combat Codex Rewards: Leftover Canon Alternate Costumes (Non-Battlizer, Non-Pass) ----
        SuitFormDef(
            id = "suit_mmpr_blue_metallic",
            rangerId = "mmpr_blue",
            name = "Metallic Tricera Armor",
            subtitle = "90s Command Center Alloy",
            description = "Shimmering cobalt metallic plating engineered by Zordon and Billy for high-radiation battles.",
            primaryAccent = RangerBlue,
            trimAccent = Color.White,
            defBonusPercent = 7,
            hpBonusPercent = 5,
            unlockSourceLabel = "Combat Codex • Putty Patroller Dossier 100%",
        ),
        SuitFormDef(
            id = "suit_mmpr_pink_metallic",
            rangerId = "mmpr_pink",
            name = "Metallic Pterodactyl Armor",
            subtitle = "90s Command Center Alloy",
            description = "Prismatic rose-silver Command Center battle weave heightening aerial evasion and Power Bow velocity.",
            primaryAccent = Color(0xFFEC4899),
            trimAccent = Color.White,
            spdBonus = 7,
            atkBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Rita's Lunar Armada 100%",
        ),
        SuitFormDef(
            id = "suit_mmpr_white_metallic",
            rangerId = "mmpr_white",
            name = "Metallic White Tiger Armor",
            subtitle = "90s Command Center Alloy",
            description = "Glistening pearl-gold Metallic Armor amplifying Saba strikes with concentrated White Light.",
            primaryAccent = Color.White,
            trimAccent = MorphinGold,
            atkBonusPercent = 8,
            defBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Lord Zedd's Empire 100%",
        ),
        SuitFormDef(
            id = "suit_mmpr_ninjor_battle",
            rangerId = "mmpr_ninjor",
            name = "Ninjor Battle Mode",
            subtitle = "Crimson Temple War Form",
            description = "Ninjor flips his ceremonial helmet into crimson-gold Battle Mode for unstoppable Temple of Power swordplay.",
            primaryAccent = RangerCrimson,
            trimAccent = MorphinGold,
            atkBonusPercent = 9,
            defBonusPercent = 7,
            unlockSourceLabel = "Combat Codex • Goldar Dossier 100%",
        ),
        SuitFormDef(
            id = "suit_mmpr_ninjor_classic_shinobi",
            rangerId = "mmpr_ninjor",
            name = "Azure Temple Shinobi",
            subtitle = "Legacy V-Crest Ninja Garb",
            description = "Ninjor's original azure shinobi attire with golden V-crest headband and white cloth ninja face wrap.",
            primaryAccent = Color(0xFF1D4ED8),
            trimAccent = MorphinGold,
            spdBonus = 6,
            atkBonusPercent = 7,
            unlockSourceLabel = "Grid Cred Shop • 60 Creds",
        ),
        SuitFormDef(
            id = "suit_spd_red_swat",
            rangerId = "spd_red",
            name = "S.W.A.T. Tactical Red",
            subtitle = "Special Weapons & Tactics Vest",
            description = "Heavy charcoal-crimson B-Squad S.W.A.T. vest and comm-visor built for Delta Enforcer suppression fire.",
            primaryAccent = RangerCrimson,
            trimAccent = CyberCyan,
            atkBonusPercent = 8,
            defBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Troobian Empire 100%",
        ),
        SuitFormDef(
            id = "suit_spd_blue_swat",
            rangerId = "spd_blue",
            name = "S.W.A.T. Tactical Blue",
            subtitle = "Special Weapons & Tactics Vest",
            description = "Reinforced cobalt B-Squad S.W.A.T. tactical plating stabilizing Sky's defensive energy barriers.",
            primaryAccent = RangerBlue,
            trimAccent = CyberCyan,
            defBonusPercent = 8,
            hpBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Morgana Dossier 100%",
        ),
        SuitFormDef(
            id = "suit_spd_green_swat",
            rangerId = "spd_green",
            name = "S.W.A.T. Tactical Green",
            subtitle = "Special Weapons & Tactics Vest",
            description = "Emerald B-Squad S.W.A.T. sensor harness enhancing Bridge's aura scans and precision counterstrikes.",
            primaryAccent = DragonEmerald,
            trimAccent = CyberCyan,
            spdBonus = 6,
            defBonusPercent = 7,
            unlockSourceLabel = "Combat Codex • Krybot Trooper Dossier 100%",
        ),
        SuitFormDef(
            id = "suit_mystic_green_legend",
            rangerId = "mystic_green",
            name = "Legend Warrior Minotaur",
            subtitle = "Tribunal of Magic Vestments",
            description = "Gilded forest-gold Legend Mode armor channeling ancient Earth elemental resonance.",
            primaryAccent = DragonEmerald,
            trimAccent = MorphinGold,
            hpBonusPercent = 7,
            defBonusPercent = 7,
            unlockSourceLabel = "Combat Codex • 25% Milestone",
        ),
        SuitFormDef(
            id = "suit_mystic_blue_legend",
            rangerId = "mystic_blue",
            name = "Legend Warrior Mermaid",
            subtitle = "Tribunal of Magic Vestments",
            description = "Luminous sapphire-gold Legend Mode mantle magnifying tidal restorative spells and barrier flow.",
            primaryAccent = RangerBlue,
            trimAccent = MorphinGold,
            hpBonusPercent = 6,
            spdBonus = 7,
            unlockSourceLabel = "Combat Codex • 50% Milestone",
        ),
        SuitFormDef(
            id = "suit_mystic_red_legend",
            rangerId = "mystic_red",
            name = "Legend Warrior Phoenix",
            subtitle = "Tribunal of Magic Vestments",
            description = "Blazing scarlet-and-gold Legend Mode battle coat granted by the Tribunal of Magic.",
            primaryAccent = RangerCrimson,
            trimAccent = MorphinGold,
            atkBonusPercent = 9,
            spdBonus = 5,
            unlockSourceLabel = "Combat Codex • 75% Milestone",
        ),
        SuitFormDef(
            id = "suit_turbo_yellow_overdrive",
            rangerId = "turbo_yellow",
            name = "Dune Star Overdrive",
            subtitle = "High-Traction Turbo Rig",
            description = "Solar-amber reinforced rally plating completing the high-output Turbo squad configuration.",
            primaryAccent = RangerYellow,
            trimAccent = MorphinGold,
            spdBonus = 7,
            atkBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Scorpina Dossier 100%",
        ),
        SuitFormDef(
            id = "suit_ninja_navy_plate",
            rangerId = "ninja_navy",
            name = "Thunder Academy Navy Plate",
            subtitle = "Reinforced Navy Beetle Mantle",
            description = "Heavy gilded navy-and-gold shoulder armor surging with deep Thunder Academy storm charge.",
            primaryAccent = RangerBlue,
            trimAccent = MorphinGold,
            defBonusPercent = 7,
            atkBonusPercent = 7,
            unlockSourceLabel = "Combat Codex • Morphin Grid Anomalies 100%",
        ),
        SuitFormDef(
            id = "suit_in_space_red_astro",
            rangerId = "in_space_red",
            name = "Astro Mega Vanguard",
            subtitle = "KO-35 Orbital Command Weave",
            description = "Deep-space crimson orbital plate with chrome collar telemetry for flagship Spiral Saber assaults.",
            primaryAccent = RangerCrimson,
            trimAccent = CyberCyan,
            atkBonusPercent = 8,
            hpBonusPercent = 6,
            unlockSourceLabel = "Combat Codex • Lord Drakkon's Regime 100%",
        ),
        SuitFormDef(
            id = "suit_in_space_silver_megavoyager",
            rangerId = "in_space_silver",
            name = "Mega Winger Vanguard",
            subtitle = "KO-35 Sovereign Flight Plate",
            description = "Mirror-chrome KO-35 flight armor channeling Mega Winger thrusters and golden Super Silverizer bursts.",
            primaryAccent = Color(0xFFE2E8F0),
            trimAccent = MorphinGold,
            atkBonusPercent = 9,
            spdBonus = 7,
            unlockSourceLabel = "Combat Codex • 100% Grid Codex Milestone",
        ),
        SuitFormDef(
            id = "suit_ninja_green_super_samurai",
            rangerId = "ninja_green",
            name = "Super Samurai Mode",
            subtitle = "Unarmored High-Speed Shinobi Form",
            description = "Cam sheds the heavy golden Samurai Shield vest and rotates his helmet visor 180 degrees into the jagged crown-point Super Samurai visor, unveiling the gold-piped sleeveless emerald tunic emblazoned with the golden Samurai Wind Crest for maximum iaido speed.",
            primaryAccent = DragonEmerald,
            trimAccent = MorphinGold,
            atkBonusPercent = 8,
            spdBonus = 9,
            unlockSourceLabel = "Combat Codex • Eye Guy Dossier 100%",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_mystic_gold_ancient_mystic",
            rangerId = "mystic_gold",
            name = "Ancient Mystic Mode",
            subtitle = "Primordial Solaris Battle Form",
            description = "Daggeron invokes the Ancient Mystic spell, transforming into his radiant celestial gold-and-white solar knight form with sunburst crown diadem, angelic light-wings, flowing battle cape, and solar blade.",
            primaryAccent = MorphinGold,
            trimAccent = Color(0xFFFF6B35),
            atkBonusPercent = 8,
            hpBonusPercent = 6,
            spdBonus = 6,
            unlockSourceLabel = "Native In-Battle Mode Change (Solaris Knight)",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_mystic_red_battlizer",
            rangerId = "mystic_red",
            name = "Red Dragon Fire Ranger",
            subtitle = "Fire Heart Mystic Battlizer",
            description = "Nick merges with the dragon Fire Heart to unleash his winged crimson-and-gold Dragon Fire Battlizer, unlocking his in-battle Battlizer Mode Change.",
            primaryAccent = RangerCrimson,
            trimAccent = MorphinGold,
            atkBonusPercent = 12,
            hpBonusPercent = 8,
            spdBonus = 8,
            unlockSourceLabel = "Red Season Pass • Rank 200 Battlizer Selection Vault",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_lost_galaxy_green_orion",
            rangerId = "lost_galaxy_green",
            name = "Lights of Orion Mode",
            subtitle = "Orion Star Crest Golden Armor",
            description = "Damon channels the ancient Lights of Orion, adorning his emerald Quasar suit with golden Orion chest armor, shoulder guards, and gauntlets.",
            primaryAccent = DragonEmerald,
            trimAccent = MorphinGold,
            atkBonusPercent = 8,
            defBonusPercent = 8,
            spdBonus = 6,
            unlockSourceLabel = "Native In-Battle Mode Change (Galaxy Green)",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_overdrive_blue_battlizer",
            rangerId = "overdrive_blue",
            name = "Hovertek Sonic Rotor Battlizer",
            subtitle = "Hovertek VTOL Turbine Mode",
            description = "Dax fuses with his Hovertek Cycle to deploy twin VTOL sonic-rotor wing pauldrons, sternum searchlight cannons, forearm fairing rotor-shield, and thruster greaves.",
            primaryAccent = RangerBlue,
            trimAccent = CyberCyan,
            atkBonusPercent = 10,
            defBonusPercent = 8,
            spdBonus = 10,
            unlockSourceLabel = "Blue Season Pass • Rank 200 Battlizer Selection Vault",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_time_force_pink_vector_cycle",
            rangerId = "time_force_pink",
            name = "Vector Cycle Mode",
            subtitle = "Mounted Time Force Combat Vehicle",
            description = "Jen deploys and mounts her high-velocity Pink Vector Cycle, transforming her silhouette, movement, and mounted combat arsenal for armored temporal strikes.",
            primaryAccent = Color(0xFFEC4899),
            trimAccent = CyberCyan,
            atkBonusPercent = 10,
            defBonusPercent = 8,
            spdBonus = 14,
            unlockSourceLabel = "Native In-Battle Mode Change (Time Force Pink)",
            isModeChangeForm = true,
        ),
        SuitFormDef(
            id = "suit_phantom_invisible",
            rangerId = "ranger_phantom",
            name = "Phantom Optical Cloak (Invisible Form)",
            subtitle = "Translucent Eltarian Optical Stealth",
            description = "Phantom Ranger channels his Power Ruby to phase his black tactical armor and Turbo Navigator into a translucent crystal-glass stealth form with extreme evasion and armor-piercing ambush precision.",
            primaryAccent = Color(0xFF93C5FD),
            trimAccent = Color(0xFFDC2626),
            atkBonusPercent = 10,
            defBonusPercent = 6,
            spdBonus = 16,
            unlockSourceLabel = "Native In-Battle Optical Cloak & Mode Change (Phantom Ranger)",
            isModeChangeForm = true,
        ),
    )

    private val curatedGeneralRanks1To15: List<FreePassRankDef> = listOf(
        FreePassRankDef(
            rank = 1,
            requiredXp = 100,
            title = "50 Grid Creds + 300 Coins",
            subtitle = "Spend Grid Creds in the Cred Shop",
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
            subtitle = "Zord Systems & Vault currencies",
            category = PassRewardCategory.CURRENCY,
            morphinCrystals = 50,
            upgradeCores = 4,
        ),
        FreePassRankDef(
            rank = 4,
            requiredXp = 400,
            title = "8x Dino Red Shards",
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
            subtitle = "Cred Shop funds & Vault Keys",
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
            subtitle = "Stock up for Suit Forms & Cosmetics in Cred Shop",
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
            subtitle = "Alternate Suit for Green Dragon (+10% ATK, +8% DEF)",
            category = PassRewardCategory.SUIT_FORM,
            gridCreds = 100,
            suitFormId = "suit_mmpr_green_white_tiger",
        ),
    )

    private val generalRangerRotation = listOf(
        "dino_red", "ninja_red", "ninja_crimson", "in_space_red",
        "mmpr_blue", "spd_blue", "mystic_blue", "in_space_blue", "ninja_navy",
        "mmpr_green", "ninja_yellow", "in_space_black", "alien_white",
        "mmpr_red", "mmpr_white", "dino_black", "dino_yellow", "dino_white",
        "spd_red", "spd_shadow", "spd_green", "ninja_blue",
        "mystic_red", "mystic_green", "alien_blue", "alien_yellow",
    )

    private val zordRotation = listOf(
        "zord_dino_megazord",
        "zord_dragonzord",
        "zord_thundersaurus",
        "zord_delta_squad",
        "zord_solaris_titan",
        "zord_shogun_megazord",
    )

    private fun buildExtendedGeneralRanks(): List<FreePassRankDef> {
        val list = curatedGeneralRanks1To15.toMutableList()
        for (rank in 16..MAX_BASE_RANK) {
            val xp = rank * XP_PER_RANK
            val item = when {
                rank == 50 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Rank 50: 150 Creds + Vane Plate & Zord Pack",
                    subtitle = "Milestone: +3 Material X/Y + 6 Zord Alloys + 150 Grid Creds",
                    category = PassRewardCategory.GRID_CREDS,
                    gridCreds = 150,
                    materialX = 3,
                    materialY = 3,
                    zordAlloys = 6,
                    cosmeticId = "plate_grid_pass_50",
                )
                rank == 100 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Rank 100: 250 Crystals + Shogun Vanguard VFX",
                    subtitle = "Centurion Milestone: Super Charged Crystal & Ability VFX",
                    category = PassRewardCategory.COSMETICS,
                    morphinCrystals = 250,
                    gemColor = GemColor.GOLD,
                    gemTier = GemTier.SUPER_CHARGED,
                    gemAmount = 3,
                    cosmeticId = "vfx_crimson_dragon_flame",
                )
                rank == 150 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Rank 150: 300 Creds + Hyper-Alloy Zord Core",
                    subtitle = "Elite Milestone: +6 Material Z + 8 Zord Alloys + Zord Paint",
                    category = PassRewardCategory.ZORD_MATERIALS,
                    gridCreds = 300,
                    materialZ = 6,
                    zordAlloys = 8,
                    cosmeticId = "zord_skin_prism_overdrive",
                )
                rank == 200 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Rank 200 APEX: 500 Crystals + 25x Shogun Zord Shards",
                    subtitle = "Season Capstone + Morphing Wave Legend Banner",
                    category = PassRewardCategory.ZORD_SHARDS,
                    morphinCrystals = 500,
                    gridCreds = 250,
                    shardTargetId = "zord_shogun_megazord",
                    shardAmount = 25,
                    isZordShard = true,
                    cosmeticId = "plate_morphin_wave_200",
                )
                rank % 10 == 0 -> {
                    val zordId = zordRotation[(rank / 10) % zordRotation.size]
                    val zordName = GameCatalog.getZord(zordId)?.name ?: "Megazord"
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = xp,
                        title = "10x $zordName Shards + 45 Creds",
                        subtitle = "Decade Zord & Cred Supply",
                        category = PassRewardCategory.ZORD_SHARDS,
                        gridCreds = 45,
                        shardTargetId = zordId,
                        shardAmount = 10,
                        isZordShard = true,
                    )
                }
                rank % 5 == 0 -> {
                    val color = GemColor.entries[(rank / 5) % GemColor.entries.size]
                    val tier = when {
                        rank >= 140 -> GemTier.SUPER_CHARGED
                        rank >= 80 -> GemTier.LARGE
                        else -> GemTier.MEDIUM
                    }
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = xp,
                        title = "3x ${color.label} ${tier.shortLabel} Crystals + 40 Creds",
                        subtitle = "Weapon & Move Upgrade Catalyst",
                        category = PassRewardCategory.CRYSTALS,
                        gridCreds = 40,
                        gemColor = color,
                        gemTier = tier,
                        gemAmount = 3,
                    )
                }
                rank % 4 == 0 -> {
                    val rangerId = generalRangerRotation[(rank / 4) % generalRangerRotation.size]
                    val rName = GameCatalog.getRanger(rangerId)?.name ?: "Ranger"
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = xp,
                        title = "8x $rName Shards",
                        subtitle = "Roster Promotion Cache",
                        category = PassRewardCategory.RANGER_SHARDS,
                        shardTargetId = rangerId,
                        shardAmount = 8,
                    )
                }
                rank % 3 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Zord Materials X/Y + 25 Crystals",
                    subtitle = "+2 Material X • +2 Material Y • +2 Zord Alloys",
                    category = PassRewardCategory.ZORD_MATERIALS,
                    morphinCrystals = 25,
                    materialX = 2,
                    materialY = 2,
                    zordAlloys = 2,
                )
                rank % 2 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "${350 + rank * 3} Coins + 3 Upgrade Cores",
                    subtitle = "Zord Hangar & Command Logistics",
                    category = PassRewardCategory.CURRENCY,
                    powerCoins = 350 + rank * 3,
                    upgradeCores = 3,
                )
                else -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "30 Grid Creds + 2 Supply Keys",
                    subtitle = "Cred Shop Tokens & Vault Keys",
                    category = PassRewardCategory.GRID_CREDS,
                    supplyKeys = 2,
                    gridCreds = 30,
                )
            }
            list.add(item)
        }
        return list
    }

    private fun buildTowerPassRanks(
        trackId: SeasonPassTrackId,
        featuredRangerId: String,
        featuredName: String,
        featuredGemColor: GemColor,
        featuredSuitId: String,
        rank150UnlockZordId: String? = null,
        rank150UnlockZordName: String? = null,
        rank150UnlockRangerId: String? = null,
        rank150UnlockRangerName: String? = null,
        secondaryShardRangerId: String? = null,
        secondaryShardRangerName: String? = null,
    ): List<FreePassRankDef> {
        val isStandard = trackId == SeasonPassTrackId.STANDARD_TOWER
        val isGalaxy = trackId == SeasonPassTrackId.GALAXY_TOWER
        val isAstroSpace = trackId == SeasonPassTrackId.ASTRO_SPACE_TOWER
        val accentGem = featuredGemColor
        return (1..MAX_BASE_RANK).map { rank ->
            val xp = rank * XP_PER_RANK
            when {
                rank == MAX_BASE_RANK -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "RANK 200 UNLOCK: $featuredName (Base Lv.1, 1★)",
                    subtitle = "Unlocks playable $featuredName at base Lv.1, 1★ + 300 Crystals",
                    category = PassRewardCategory.RANGER_SHARDS,
                    morphinCrystals = 300,
                    gridCreds = 200,
                    unlockRangerId = featuredRangerId,
                )
                rank == 150 && rank150UnlockRangerId != null -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "RANK 150 UNLOCK: ${rank150UnlockRangerName ?: "Featured Ranger"} (Base Lv.1, 1★)",
                    subtitle = "Unlocks playable ${rank150UnlockRangerName ?: "Featured Ranger"} at base Lv.1, 1★ + 200 Creds",
                    category = PassRewardCategory.RANGER_SHARDS,
                    morphinCrystals = 200,
                    gridCreds = 200,
                    unlockRangerId = rank150UnlockRangerId,
                )
                rank == 150 && rank150UnlockZordId != null -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "RANK 150 UNLOCK: ${rank150UnlockZordName ?: "Stratoforce Megazord"}",
                    subtitle = "Directly unlocks ${rank150UnlockZordName ?: "Stratoforce Megazord"} (Standard & Beast Mode) + 150 Creds",
                    category = PassRewardCategory.ZORD_SHARDS,
                    gridCreds = 150,
                    zordAlloys = 10,
                    unlockZordId = rank150UnlockZordId,
                )
                rank == 150 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Rank 150: 30x $featuredName Shards + 250 Creds",
                    subtitle = "Grid Mastery Reserve for $featuredName",
                    category = PassRewardCategory.RANGER_SHARDS,
                    shardTargetId = featuredRangerId,
                    shardAmount = 30,
                    gridCreds = 250,
                    zordAlloys = 10,
                )
                rank == 100 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = if (secondaryShardRangerId != null) {
                        "Rank 100: 20x ${secondaryShardRangerName ?: featuredName} Shards + 5 Material Z"
                    } else {
                        "Rank 100: 15x $featuredName Shards + 5 Material Z"
                    },
                    subtitle = if (secondaryShardRangerId != null) {
                        "Starlight Reserve for ${secondaryShardRangerName ?: featuredName}"
                    } else {
                        "Promotes $featuredName once unlocked at Rank 200"
                    },
                    category = PassRewardCategory.RANGER_SHARDS,
                    shardTargetId = secondaryShardRangerId ?: featuredRangerId,
                    shardAmount = if (secondaryShardRangerId != null) 20 else 15,
                    materialZ = 5,
                    zordAlloys = 6,
                )
                rank == 50 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Rank 50: 10x ${accentGem.label} Large Crystals + 120 Creds",
                    subtitle = "Weapon Forge reserves for $featuredName",
                    category = PassRewardCategory.CRYSTALS,
                    gridCreds = 120,
                    gemColor = accentGem,
                    gemTier = GemTier.LARGE,
                    gemAmount = 10,
                )
                rank % 10 == 0 -> {
                    val zordId = when {
                        isAstroSpace -> "zord_astro_megazord"
                        isGalaxy -> "zord_stratoforce_megazord"
                        isStandard -> "zord_dino_megazord"
                        else -> "zord_solaris_titan"
                    }
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = xp,
                        title = "8x Zord Shards + ${if (isStandard) "3 X" else "3 Y"} & 40 Creds",
                        subtitle = "Battle Tower Mecha Supply",
                        category = PassRewardCategory.ZORD_SHARDS,
                        gridCreds = 40,
                        shardTargetId = zordId,
                        shardAmount = 8,
                        isZordShard = true,
                        materialX = if (isStandard) 3 else 1,
                        materialY = if (isStandard) 1 else 3,
                    )
                }
                rank % 5 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "4x ${accentGem.label} ${if (rank >= 120) "LG" else "MD"} Crystals + 35 Creds",
                    subtitle = "$featuredName Color-Aligned Crystal Pack",
                    category = PassRewardCategory.CRYSTALS,
                    gridCreds = 35,
                    gemColor = accentGem,
                    gemTier = if (rank >= 120) GemTier.LARGE else GemTier.MEDIUM,
                    gemAmount = 4,
                )
                rank % 3 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "Zord Materials + 40 Crystals",
                    subtitle = "Materials: 2 X • 2 Y • ${if (rank >= 60) "1 Z • " else ""}3 Zord Alloys",
                    category = PassRewardCategory.ZORD_MATERIALS,
                    morphinCrystals = 40,
                    materialX = 2,
                    materialY = 2,
                    materialZ = if (rank >= 60) 1 else 0,
                    zordAlloys = 3,
                )
                rank % 2 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "${420 + rank * 4} Coins + 3 Upgrade Cores",
                    subtitle = "Battle Tower Combat Stipend",
                    category = PassRewardCategory.CURRENCY,
                    powerCoins = 420 + rank * 4,
                    upgradeCores = 3,
                )
                else -> FreePassRankDef(
                    rank = rank,
                    requiredXp = xp,
                    title = "35 Grid Creds + 2 Supply Keys",
                    subtitle = "Cred Shop Funds & Supply Keys",
                    category = PassRewardCategory.GRID_CREDS,
                    supplyKeys = 2,
                    gridCreds = 35,
                )
            }
        }
    }

    /**
     * 200-Rank General Season Pass rewards (preserves original ranks 1..15 and extends cleanly to 200).
     */
    val freeRanks: List<FreePassRankDef> = buildExtendedGeneralRanks()

    val standardTowerRanks: List<FreePassRankDef> = buildTowerPassRanks(
        trackId = SeasonPassTrackId.STANDARD_TOWER,
        featuredRangerId = "jungle_purple",
        featuredName = "Purple Wolf Ranger (RJ)",
        featuredGemColor = GemColor.BLACK,
        featuredSuitId = "suit_jungle_purple_master",
    )

    val advancedTowerRanks: List<FreePassRankDef> = buildTowerPassRanks(
        trackId = SeasonPassTrackId.ADVANCED_TOWER,
        featuredRangerId = "zeo_gold",
        featuredName = "Gold Zeo Ranger",
        featuredGemColor = GemColor.GOLD,
        featuredSuitId = "suit_zeo_gold_sovereign",
    )

    val galaxyTowerRanks: List<FreePassRankDef> = buildTowerPassRanks(
        trackId = SeasonPassTrackId.GALAXY_TOWER,
        featuredRangerId = "lost_galaxy_phoenix",
        featuredName = "Lost Galaxy Phoenix Ranger",
        featuredGemColor = GemColor.RED,
        featuredSuitId = "suit_lost_galaxy_green_orion",
        rank150UnlockZordId = "zord_stratoforce_megazord",
        rank150UnlockZordName = "Stratoforce Megazord",
    )

    val aquitarRedTowerRanks: List<FreePassRankDef> = buildTowerPassRanks(
        trackId = SeasonPassTrackId.AQUITAR_RED_TOWER,
        featuredRangerId = "alien_red",
        featuredName = "Red Alien Ranger (Aurico)",
        featuredGemColor = GemColor.RED,
        featuredSuitId = "suit_mystic_red_battlizer",
    )

    val aquitarBlackTowerRanks: List<FreePassRankDef> = buildTowerPassRanks(
        trackId = SeasonPassTrackId.AQUITAR_BLACK_TOWER,
        featuredRangerId = "alien_black",
        featuredName = "Black Alien Ranger (Corcus)",
        featuredGemColor = GemColor.BLACK,
        featuredSuitId = "suit_dino_black_super",
    )

    val astroSpaceTowerRanks: List<FreePassRankDef> = buildTowerPassRanks(
        trackId = SeasonPassTrackId.ASTRO_SPACE_TOWER,
        featuredRangerId = "in_space_pink",
        featuredName = "In Space Pink Ranger (Cassie)",
        featuredGemColor = GemColor.YELLOW,
        featuredSuitId = "suit_in_space_pink_starlight",
        rank150UnlockRangerId = "in_space_yellow",
        rank150UnlockRangerName = "In Space Yellow Ranger (Ashley)",
        secondaryShardRangerId = "in_space_yellow",
        secondaryShardRangerName = "In Space Yellow Ranger (Ashley)",
    )

    val seasonPassTracks: List<SeasonPassTrackId> = SeasonPassTrackId.entries.filter { it.isSeasonPass }

    val colorSeasonPassTracks: List<SeasonPassTrackId> = SeasonPassTrackId.entries.filter { it.isColorSeasonPass }

    val towerBattlePassTracks: List<SeasonPassTrackId> = SeasonPassTrackId.entries.filter { it.isTowerBattlePass }

    fun battlePassForTower(towerId: BattleTowerId): SeasonPassTrackId? =
        towerBattlePassTracks.find { it.associatedTowerId == towerId }

    fun ranksForTrack(trackId: SeasonPassTrackId): List<FreePassRankDef> = when (trackId) {
        SeasonPassTrackId.GENERAL -> freeRanks
        SeasonPassTrackId.COLOR_RED -> ColorSeasonPassCatalog.crimsonRanks
        SeasonPassTrackId.COLOR_BLUE -> ColorSeasonPassCatalog.cobaltRanks
        SeasonPassTrackId.COLOR_GREEN -> ColorSeasonPassCatalog.emeraldRanks
        SeasonPassTrackId.COLOR_YELLOW -> ColorSeasonPassCatalog.solarRanks
        SeasonPassTrackId.COLOR_BLACK -> ColorSeasonPassCatalog.obsidianRanks
        SeasonPassTrackId.COLOR_GOLD -> ColorSeasonPassCatalog.aureliaRanks
        SeasonPassTrackId.STANDARD_TOWER -> standardTowerRanks
        SeasonPassTrackId.ADVANCED_TOWER -> advancedTowerRanks
        SeasonPassTrackId.GALAXY_TOWER -> galaxyTowerRanks
        SeasonPassTrackId.AQUITAR_RED_TOWER -> aquitarRedTowerRanks
        SeasonPassTrackId.AQUITAR_BLACK_TOWER -> aquitarBlackTowerRanks
        SeasonPassTrackId.ASTRO_SPACE_TOWER -> astroSpaceTowerRanks
    }

    /**
     * Expanded Season Pass Challenges across roster growth, synergy, color polarity, status tactics,
     * Zords, bosses, and Battle Tower climbing.
     */
    val acts: List<PassActDef> = listOf(
        PassActDef(
            id = "act_squad_assembly",
            title = "Squad Formation",
            description = "Assign at least 2 Rangers to your active Morphin Squad.",
            cadence = PassActCadence.DAILY,
            rewardXp = 40,
            targetCount = 2,
        ),
        PassActDef(
            id = "act_grid_calibration",
            title = "Grid Patrol",
            description = "Complete 1 Story or Battle Tower mission.",
            cadence = PassActCadence.DAILY,
            rewardXp = 40,
            targetCount = 1,
        ),
        PassActDef(
            id = "act_united_attacks",
            title = "United Team Assault",
            description = "Unleash 3 United / Combo Attacks in live combat.",
            cadence = PassActCadence.DAILY,
            rewardXp = 55,
            targetCount = 3,
        ),
        PassActDef(
            id = "act_special_strikes",
            title = "Morphin Special Mastery",
            description = "Execute 8 Signature Special Attacks (40+ EP finishers).",
            cadence = PassActCadence.DAILY,
            rewardXp = 60,
            targetCount = 8,
        ),
        PassActDef(
            id = "act_status_tactics",
            title = "Grid Status Tactician",
            description = "Apply 10 Buffs or Status Effects (Burn, Stun, Armor Break, Support).",
            cadence = PassActCadence.DAILY,
            rewardXp = 60,
            targetCount = 10,
        ),
        PassActDef(
            id = "act_zord_bay_online",
            title = "Zord Bay Ready",
            description = "Have at least 1 unlocked Megazord ready in your Zord Hangar.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 65,
            targetCount = 1,
        ),
        PassActDef(
            id = "act_morpher_tuning",
            title = "Ranger Training",
            description = "Train any Ranger to Lv.2+ or advance a Ranger's Star or Prestige Rank.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 65,
            targetCount = 1,
        ),
        PassActDef(
            id = "act_collector_roster",
            title = "Recruit the Grid",
            description = "Unlock 6 or more playable Rangers in your Command Roster.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 95,
            targetCount = 6,
        ),
        PassActDef(
            id = "act_team_synergy",
            title = "Season & Color Polarity",
            description = "Win 3 battles using an active Same-Team or Color Polarity passive.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 105,
            targetCount = 3,
        ),
        PassActDef(
            id = "act_zord_command",
            title = "Colossus Pilot",
            description = "Complete 3 Zord or Boss Challenge battles.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 115,
            targetCount = 3,
        ),
        PassActDef(
            id = "act_event_vanguard",
            title = "Event Vanguard",
            description = "Clear 2 Campaign, Character Event, or Crystal Trial missions.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 85,
            targetCount = 2,
        ),
        PassActDef(
            id = "act_clan_vanguard",
            title = "Tower & Command Vanguard",
            description = "Clear 3 Battle Tower floors or 3 Story Missions.",
            cadence = PassActCadence.ELITE_WEEKLY,
            rewardXp = 145,
            targetCount = 3,
        ),
        PassActDef(
            id = "act_tower_ascension",
            title = "Battle Tower Ascendant",
            description = "Climb to Floor 10+ in any Battle Tower.",
            cadence = PassActCadence.ELITE_WEEKLY,
            rewardXp = 175,
            targetCount = 10,
        ),
    )

    /**
     * Expanded Cred Shop featuring Suit Forms, Profile Plates & Titles, Zord Skins, Ability VFX,
     * Ranger/Zord Shards, and Upgrade Resource Bundles.
     */
    val credOfferings: List<CredOfferingDef> = listOf(
        CredOfferingDef(
            id = "cred_cosmetic_plate_neon",
            title = "Grid Hologram Profile Plate",
            subtitle = "Animated Cyan/Gold Command Profile Banner",
            category = PassRewardCategory.COSMETICS,
            credCost = 55,
            cosmeticId = "plate_grid_hologram",
        ),
        CredOfferingDef(
            id = "cred_cosmetic_zord_gold",
            title = "Obsidian-Gold Zord Finish",
            subtitle = "Prestige Mecha Coating usable in Zord Loadout & Profile",
            category = PassRewardCategory.COSMETICS,
            credCost = 70,
            cosmeticId = "zord_skin_obsidian_gold",
        ),
        CredOfferingDef(
            id = "cred_cosmetic_vfx_morphin",
            title = "Prismatic Surge Ability VFX",
            subtitle = "Custom chromatic slash & beam trail aesthetic",
            category = PassRewardCategory.COSMETICS,
            credCost = 65,
            cosmeticId = "vfx_prismatic_surge",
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
            id = "cred_shards_time_force_pink",
            title = "10x Time Force Pink Shards",
            subtitle = "Recruit or promote Jen Scotts (Chrono Sabers & V5)",
            category = PassRewardCategory.RANGER_SHARDS,
            credCost = 40,
            shardTargetId = "time_force_pink",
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
            id = "cred_shards_ninja_blue",
            title = "10x Blue Wind Ranger Shards",
            subtitle = "Direct Ninja Storm Wind Trio Shards",
            category = PassRewardCategory.RANGER_SHARDS,
            credCost = 40,
            shardTargetId = "ninja_blue",
            shardAmount = 10,
        ),
        CredOfferingDef(
            id = "cred_shards_ninja_crimson",
            title = "10x Crimson Thunder Ranger Shards",
            subtitle = "Direct Thunder Academy Ranger Shards",
            category = PassRewardCategory.RANGER_SHARDS,
            credCost = 40,
            shardTargetId = "ninja_crimson",
            shardAmount = 10,
        ),
        CredOfferingDef(
            id = "cred_shards_crimson_beetle",
            title = "10x Crimson Beetle Zord Shards",
            subtitle = "Crimson Thunder Zord Assembly & Scaling Shards",
            category = PassRewardCategory.ZORD_SHARDS,
            credCost = 45,
            shardTargetId = "zord_crimson_beetle",
            shardAmount = 10,
            isZordShard = true,
        ),
        CredOfferingDef(
            id = "cred_shards_navy_beetle",
            title = "10x Navy Beetle Zord Shards",
            subtitle = "Navy Thunder Zord Assembly & Scaling Shards",
            category = PassRewardCategory.ZORD_SHARDS,
            credCost = 45,
            shardTargetId = "zord_navy_beetle",
            shardAmount = 10,
            isZordShard = true,
        ),
        CredOfferingDef(
            id = "cred_pack_zord_xyz",
            title = "Zord Foundry Cache (3 X / 3 Y / 2 Z)",
            subtitle = "Direct Battle Tower Zord materials",
            category = PassRewardCategory.ZORD_MATERIALS,
            credCost = 50,
            materialX = 3,
            materialY = 3,
            materialZ = 2,
            zordAlloys = 4,
        ),
        CredOfferingDef(
            id = "cred_pack_keys_cores",
            title = "2x Supply Keys + 5 Cores",
            subtitle = "Vault Keys & Zord Upgrade Core Pack",
            category = PassRewardCategory.SUPPLY_KEYS,
            credCost = 30,
            supplyKeys = 2,
            upgradeCores = 5,
        ),
        CredOfferingDef(
            id = "cred_pack_coins_alloys",
            title = "500 Power Coins + 4 Zord Alloys",
            subtitle = "Training Coins & Zord Alloy Bundle",
            category = PassRewardCategory.CURRENCY,
            credCost = 25,
            powerCoins = 500,
            zordAlloys = 4,
        ),
    )

    fun activeTrack(profile: PlayerProfile): SeasonPassTrackId =
        SeasonPassTrackId.fromId(profile.activeSeasonPassId)

    /**
     * Returns the player's currently active Season Pass (always a [PassSystemKind.SEASON_PASS]).
     * Legacy profiles that previously had a Tower Battle Pass selected gracefully default to
     * Season Pass 1 (`GENERAL`) while preserving all saved Tower Battle Pass XP intact.
     */
    fun activeSeasonPassTrack(profile: PlayerProfile): SeasonPassTrackId =
        activeTrack(profile).takeIf { it.isSeasonPass } ?: SeasonPassTrackId.GENERAL

    fun xpPerRankForTrack(trackId: SeasonPassTrackId): Int = trackId.xpPerRank

    fun maxBaseXpForTrack(trackId: SeasonPassTrackId): Long = trackId.maxBaseXp

    /**
     * Reads saved XP for a specific pass track while remaining 100% compatible with legacy saves
     * that only populated `profile.passXp`.
     */
    fun xpForTrack(profile: PlayerProfile, trackId: SeasonPassTrackId): Long {
        val mapped = profile.passXpByTrack[trackId.id]
        return when {
            mapped != null -> mapped.coerceAtLeast(0L)
            trackId == SeasonPassTrackId.GENERAL -> profile.passXp.coerceAtLeast(0L)
            else -> 0L
        }
    }

    fun totalSeasonalXpAcrossAllPasses(profile: PlayerProfile): Long =
        SeasonPassTrackId.entries.sumOf { xpForTrack(profile, it) }

    fun getSuitForm(id: String?): SuitFormDef? = id?.let { target -> suitForms.find { it.id == target } }

    fun suitsForRanger(rangerId: String): List<SuitFormDef> =
        suitForms.filter { it.rangerId == rangerId && it.isModeChangeForm }

    fun modeChangeSuitsForRanger(rangerId: String): List<SuitFormDef> =
        suitForms.filter { it.rangerId == rangerId && it.isModeChangeForm }

    /**
     * Non-transformation cosmetic Alternate Costumes have been retired and replaced by
     * legitimate in-battle Mode Changes ([RangerModeChangeCatalog]).
     */
    fun equippableSuitsForRanger(rangerId: String): List<SuitFormDef> = emptyList()

    fun equippedSuitForRanger(profile: PlayerProfile, rangerId: String): SuitFormDef? = null

    fun currentRank(
        passXp: Long,
        trackId: SeasonPassTrackId = SeasonPassTrackId.GENERAL,
    ): Int = (passXp / trackId.xpPerRank.toLong()).toInt().coerceIn(0, MAX_BASE_RANK)

    fun prestigeStatus(
        passXp: Long,
        claimedKeys: List<String>,
        trackId: SeasonPassTrackId = SeasonPassTrackId.GENERAL,
    ): PrestigeCredStatus {
        val extraXp = (passXp - trackId.maxBaseXp).coerceAtLeast(0L)
        val prestigeCount = (extraXp / trackId.xpPerRank.toLong()).toInt()
        val nextClaimable = (1..prestigeCount).firstOrNull { offset ->
            val rankNum = MAX_BASE_RANK + offset
            trackId.prestigeClaimKey(rankNum) !in claimedKeys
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
        val stats = profile.combatStats
        val bestTowerFloor = BattleTowerId.entries.maxOfOrNull {
            BattleTowerCatalog.snapshotFor(profile, it).highestFloor
        } ?: 0
        val current = when (act.id) {
            "act_squad_assembly" -> profile.squadIds.size
            "act_grid_calibration" -> (profile.completedMissions + (stats["tower_floors_cleared"] ?: 0L)).toInt()
            "act_united_attacks" -> (stats["united_attacks"] ?: 0L).toInt()
            "act_special_strikes" -> (stats["special_attacks"] ?: 0L).toInt()
            "act_status_tactics" -> ((stats["status_effects_applied"] ?: 0L) + (stats["support_moves_used"] ?: 0L)).toInt()
            "act_zord_bay_online" -> zords.count { it.unlocked }
            "act_morpher_tuning" -> if (rangers.any { it.level >= 2L || it.stars >= 2L || it.prestigeLevel >= 1L }) 1 else 0
            "act_collector_roster" -> rangers.count { it.unlocked }
            "act_team_synergy" -> (stats["synergy_wins"] ?: 0L).toInt()
            "act_zord_command" -> ((stats["zord_battles_won"] ?: 0L) + (stats["bosses_defeated"] ?: 0L)).toInt()
            "act_event_vanguard" -> maxOf(profile.completedMissions.toInt(), profile.missionStars.count { it.value >= 1L })
            "act_clan_vanguard" -> ((stats["tower_floors_cleared"] ?: 0L) + profile.completedMissions).toInt()
            "act_tower_ascension" -> bestTowerFloor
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

    fun computeProgressSnapshot(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId = activeTrack(profile),
    ): SeasonalPassProgressSnapshot {
        val xp = xpForTrack(profile, trackId)
        val ranks = ranksForTrack(trackId)
        val tierSpan = trackId.xpPerRank
        val maxBaseXp = trackId.maxBaseXp
        val baseRank = currentRank(xp, trackId)
        val prestige = prestigeStatus(xp, profile.claimedPassTiers, trackId)
        val currentLevel = baseRank + prestige.unlockedPrestigeRanks
        val nextTierLevel = currentLevel + 1
        val xpIntoTier = (xp % tierSpan.toLong()).toInt()
        val remainingXp = (tierSpan - xpIntoTier).coerceIn(1, tierSpan)
        val tierFraction = (xpIntoTier.toFloat() / tierSpan.toFloat()).coerceIn(0f, 1f)
        val seasonFraction = (xp.toFloat() / maxBaseXp.toFloat()).coerceIn(0f, 1f)
        val nextTierDef = ranks.firstOrNull { xp < it.requiredXp.toLong() }

        val spotlightRanks = when (trackId) {
            SeasonPassTrackId.GENERAL -> listOf(
                5 to "Dragon Shield",
                15 to "White Tiger",
                50 to "Rank 50 Creds",
                100 to "Centurion VFX",
                150 to "Hyper Z-Core",
                200 to "Apex Lv.200",
            )
            SeasonPassTrackId.STANDARD_TOWER -> listOf(
                25 to "Crystal Cache",
                50 to "Wolf Forge",
                100 to "Wolf Shards",
                150 to "Master Suit",
                200 to "Wolf Ranger",
            )
            SeasonPassTrackId.ADVANCED_TOWER -> listOf(
                25 to "Crystal Cache",
                50 to "Gold Forge",
                100 to "Zeo Shards",
                150 to "Sovereign",
                200 to "Gold Zeo Ranger",
            )
            SeasonPassTrackId.GALAXY_TOWER -> listOf(
                25 to "Crystal Cache",
                50 to "Phoenix Forge",
                100 to "Phoenix Shards",
                150 to "Stratoforce Megazord",
                200 to "Phoenix Ranger",
            )
            SeasonPassTrackId.ASTRO_SPACE_TOWER -> listOf(
                25 to "Starlight Cache",
                50 to "Solar Forge",
                100 to "Yellow Shards",
                150 to "In Space Yellow",
                200 to "In Space Pink",
            )
            else -> ColorSeasonPassCatalog.themeSpec(trackId)?.spotlightLabels ?: emptyList()
        }
        val nextUpcomingMilestoneRank = spotlightRanks
            .mapNotNull { (rank, _) -> ranks.find { it.rank == rank } }
            .firstOrNull { xp < it.requiredXp.toLong() }
            ?.rank

        val markers = spotlightRanks.mapNotNull { (rank, shortLabel) ->
            val rankDef = ranks.find { it.rank == rank } ?: return@mapNotNull null
            val unlocked = xp >= rankDef.requiredXp.toLong()
            val claimed = trackId.rankClaimKey(rankDef.rank) in profile.claimedPassTiers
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

        val claimedBaseCount = profile.claimedPassTiers.count { it.startsWith(trackId.claimPrefix) }
        val claimableRankCount = ranks.count { rank ->
            xp >= rank.requiredXp.toLong() && trackId.rankClaimKey(rank.rank) !in profile.claimedPassTiers
        } + if (prestige.nextClaimableRank != null) 1 else 0

        return SeasonalPassProgressSnapshot(
            trackId = trackId,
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
        trackId: SeasonPassTrackId = activeSeasonPassTrack(profile),
    ): Int {
        val xp = xpForTrack(profile, trackId)
        val ranks = ranksForTrack(trackId)
        val rankClaims = ranks.count { rank ->
            xp >= rank.requiredXp && trackId.rankClaimKey(rank.rank) !in profile.claimedPassTiers
        }
        val actClaims = if (trackId.isSeasonPass) {
            acts.count { act ->
                val p = evaluateActProgress(act, profile, rangers, zords)
                p.isCompleted && !p.isClaimed
            }
        } else {
            0
        }
        val prestigeClaim = if (prestigeStatus(xp, profile.claimedPassTiers, trackId).nextClaimableRank != null) 1 else 0
        return rankClaims + actClaims + prestigeClaim
    }

    fun countClaimableRewardsForTrackOnly(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
    ): Int {
        val xp = xpForTrack(profile, trackId)
        val ranks = ranksForTrack(trackId)
        val rankClaims = ranks.count { rank ->
            xp >= rank.requiredXp && trackId.rankClaimKey(rank.rank) !in profile.claimedPassTiers
        }
        val prestigeClaim = if (prestigeStatus(xp, profile.claimedPassTiers, trackId).nextClaimableRank != null) 1 else 0
        return rankClaims + prestigeClaim
    }

    fun claimableBaseRanksForTrack(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
    ): List<FreePassRankDef> {
        val xp = xpForTrack(profile, trackId)
        val claimedSet = profile.claimedPassTiers.toSet()
        return ranksForTrack(trackId).filter { rank ->
            xp >= rank.requiredXp.toLong() && trackId.rankClaimKey(rank.rank) !in claimedSet
        }
    }

    fun claimablePrestigeRanksForTrack(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
    ): List<Int> {
        val xp = xpForTrack(profile, trackId)
        val extraXp = (xp - trackId.maxBaseXp).coerceAtLeast(0L)
        val prestigeCount = (extraXp / trackId.xpPerRank.toLong()).toInt()
        if (prestigeCount <= 0) return emptyList()
        val claimedSet = profile.claimedPassTiers.toSet()
        return (1..prestigeCount).mapNotNull { offset ->
            val rankNum = MAX_BASE_RANK + offset
            if (trackId.prestigeClaimKey(rankNum) !in claimedSet) rankNum else null
        }
    }
}
