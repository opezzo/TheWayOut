package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

data class SeasonalPodDef(
    val season: RangerSeason,
    val id: String,
    val name: String,
    val subtitle: String,
    val signatureZordId: String,
    val crystalColors: List<GemColor>,
    val keyCost: Long = 1L,
    val crystalCost: Long = 60L,
    val accentColor: Color,
    val enabled: Boolean = true,
    val gemColor: GemColor = crystalColors.firstOrNull() ?: GemColor.RED,
    val featuredRangerIds: List<String> = emptyList(),
) {
    val badgeLabel: String
        get() = gemColor.label.uppercase()
}

/**
 * Centralized Loot Pod acquisition policy enforced across ALL Loot Pods (Standard, Mega-Grid,
 * and every Color-Aligned Pod) in both Firestore and Offline repositories.
 *
 * Strict rules:
 * 1. Event-exclusive Rangers, Battle Tower Champions, Campaign Act rewards/reserves, Terra Venture
 *    Master Sanctuary exclusives, Expedition exclusives, and Special Ops exclusives are NEVER
 *    obtainable from ANY Loot Pod.
 * 2. Each of the 6 Color-Aligned Loot Pods contains strictly TWO color-matched Rangers and
 *    ONE randomly assigned eligible Zord without an established exclusive acquisition location.
 * 3. Zords drop as matching Zord Shards ONLY, and Event-exclusive / mode-exclusive Zords are
 *    NEVER obtainable from Loot Pods.
 */
object LootPodEligibilityPolicy {

    const val REWARDS_PER_POD: Int = 3
    const val RANGERS_PER_COLOR_POD: Int = 2
    const val ZORDS_PER_COLOR_POD: Int = 1

    /**
     * Explicit exclusion set combining every active Character Event Ranger plus guards
     * for event-exclusive, Battle Tower-exclusive, Expedition-exclusive, Campaign-exclusive,
     * Terra Venture-exclusive, and Special Ops-exclusive Rangers.
     */
    val excludedEventRangerIds: Set<String>
        get() = SpecialCampaignCatalog.eventRangerIds + setOf(
            "mmpr_red",
            "mmpr_ninjor",
            "in_space_silver",
            "mmpr_pink",
            "zeo_auric",
            "jungle_purple",
            "zeo_gold",
            "lost_galaxy_phoenix",
            "alien_black",
            "alien_red",
            "turbo_red",
            "turbo_blue",
            "turbo_green",
            "turbo_yellow",
            "turbo_pink",
            "turbo_blue_centurion",
            "dairanger_red",
            "lost_galaxy_green",
            "ranger_titanium",
            "ranger_turtle",
            "mystic_gold",
            "ninja_green",
            "time_force_pink",
            AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID,
        ) + EarthPrimeCampaignCatalog.ACT_3_RESERVED_RANGER_IDS + TerraVentureCatalog.confirmedExclusiveRangerIds

    /**
     * Event-exclusive, Expedition-exclusive, Campaign Act-reserved, Tower-exclusive,
     * Terra Venture-exclusive, Grid Dungeon-exclusive, and Special Ops-exclusive Zords
     * that cannot drop from Loot Pods.
     */
    val excludedEventZordIds: Set<String>
        get() = SpecialCampaignCatalog.eventZordIds + setOf(
            "zord_white_falcon",
            "zord_red_dragon_thunder",
            "zord_condor_galactazord",
            "zord_dragonzord",
            "zord_mega_winger",
            "zord_turbo_red_lightning",
            "zord_turbo_mountain_blaster",
            "zord_turbo_desert_thunder",
            "zord_turbo_dune_star",
            "zord_turbo_wind_chaser",
            "zord_turbo_megazord",
            "zord_robo_racer",
            "zord_samurai_star",
            "zord_stratoforce_megazord",
            "zord_max_solarzord",
            "zord_tor_shuttle",
            "zord_artillatron",
            "zord_pyramidas",
            "zord_solaris_titan",
            "zord_super_zeo_1",
            "zord_super_zeo_2",
            "zord_super_zeo_3",
            "zord_super_zeo_4",
            "zord_super_zeo_5",
            "zord_super_zeo_megazord",
            AuricConquerorRules.GIANT_ZORD_ID,
            AuricConquerorRules.NINJOR_BATTLE_MODE_ZORD_ID,
            AuricConquerorRules.TOROZORD_ID,
        ) + EarthPrimeCampaignCatalog.ACT_3_RESERVED_ZORD_IDS + TerraVentureCatalog.confirmedExclusiveZordIds

    fun isRangerEligibleForLootPods(rangerId: String): Boolean {
        if (rangerId in excludedEventRangerIds) return false
        return GameCatalog.getRanger(rangerId) != null
    }

    fun allEligibleRangers(): List<RangerDef> =
        SeasonalPodCatalog.pods
            .flatMap { it.featuredRangerIds }
            .distinct()
            .mapNotNull { GameCatalog.getRanger(it) }
            .ifEmpty { GameCatalog.rangers.filter { isRangerEligibleForLootPods(it.id) } }

    fun eligibleRangersForColor(gemColor: GemColor): List<RangerDef> =
        SeasonalPodCatalog.podForColor(gemColor)
            .featuredRangerIds
            .mapNotNull { GameCatalog.getRanger(it) }
            .filter { isRangerEligibleForLootPods(it.id) && RangerMoveCatalog.gemColorFor(it.id) == gemColor }

    fun eligibleRangersForSeason(season: RangerSeason): List<RangerDef> {
        val pod = SeasonalPodCatalog.podDefinitionFor(season)
        if (!pod.enabled) return emptyList()
        return pod.featuredRangerIds
            .mapNotNull { GameCatalog.getRanger(it) }
            .filter { isRangerEligibleForLootPods(it.id) }
    }

    /** Catalog Zords eligible for matching Zord Shard drops (excludes Event-exclusive & Pyramidas Challenge-exclusive Zords). */
    fun isZordShardEligibleForLootPods(zordId: String): Boolean {
        if (!PyramidasAcquisitionPolicy.isAllowedInGeneralZordPool(zordId)) return false
        if (zordId in excludedEventZordIds) return false
        return GameCatalog.getZord(zordId) != null
    }
}

/**
 * Six Color-Aligned Loot Pods corresponding to the game's six existing crystal colors:
 * - Crimson Crystal Pod ([GemColor.RED])
 * - Cobalt Crystal Pod ([GemColor.BLUE])
 * - Emerald Crystal Pod ([GemColor.GREEN])
 * - Solar Crystal Pod ([GemColor.YELLOW])
 * - Obsidian Crystal Pod ([GemColor.BLACK])
 * - Aurelia Crystal Pod ([GemColor.GOLD])
 *
 * Each active Loot Pod contains:
 * - Strictly TWO Rangers corresponding to the color of that pod's crystal.
 * - Strictly ONE Zord randomly assigned from eligible Zords without an established exclusive acquisition location.
 */
object SeasonalPodCatalog {

    val allPodDefinitions: List<SeasonalPodDef> = listOf(
        // 1. RED — Crimson Crystal Pod
        SeasonalPodDef(
            season = RangerSeason.MMPR,
            id = "pod_color_red",
            name = "Crimson Crystal Pod",
            subtitle = "S.P.D. Red & Mystic Force Red Shards • Delta Squad Megazord Shards • Crimson Crystals",
            signatureZordId = "zord_delta_squad",
            crystalColors = listOf(GemColor.RED),
            accentColor = RangerCrimson,
            enabled = true,
            gemColor = GemColor.RED,
            featuredRangerIds = listOf("spd_red", "mystic_red"),
        ),
        // 2. BLUE — Cobalt Crystal Pod
        SeasonalPodDef(
            season = RangerSeason.SPD,
            id = "pod_color_blue",
            name = "Cobalt Crystal Pod",
            subtitle = "Blue Alien Ranger & Blue Wind Ranger Shards • Dragonzord Battle Mode Shards • Cobalt Crystals",
            signatureZordId = "zord_dragonzord_battle_mode",
            crystalColors = listOf(GemColor.BLUE),
            accentColor = RangerBlue,
            enabled = true,
            gemColor = GemColor.BLUE,
            featuredRangerIds = listOf("alien_blue", "ninja_blue"),
        ),
        // 3. GREEN — Emerald Crystal Pod
        SeasonalPodDef(
            season = RangerSeason.NINJA_STORM,
            id = "pod_color_green",
            name = "Emerald Crystal Pod",
            subtitle = "S.P.D. Green & Mystic Minotaur Shards • Thundersaurus Megazord Shards • Emerald Crystals",
            signatureZordId = "zord_thundersaurus",
            crystalColors = listOf(GemColor.GREEN),
            accentColor = DragonEmerald,
            enabled = true,
            gemColor = GemColor.GREEN,
            featuredRangerIds = listOf("spd_green", "mystic_green"),
        ),
        // 4. YELLOW — Solar Crystal Pod
        SeasonalPodDef(
            season = RangerSeason.DINO_THUNDER,
            id = "pod_color_yellow",
            name = "Solar Crystal Pod",
            subtitle = "Yellow Alien Ranger & Dino Thunder Yellow Shards • Crimson Beetle Zord Shards • Solar Crystals",
            signatureZordId = "zord_crimson_beetle",
            crystalColors = listOf(GemColor.YELLOW),
            accentColor = RangerYellow,
            enabled = true,
            gemColor = GemColor.YELLOW,
            featuredRangerIds = listOf("alien_yellow", "dino_yellow"),
        ),
        // 5. BLACK — Obsidian Crystal Pod
        SeasonalPodDef(
            season = RangerSeason.IN_SPACE,
            id = "pod_color_black",
            name = "Obsidian Crystal Pod",
            subtitle = "S.P.D. Shadow & Dino Thunder Black Shards • Shogun Megazord Shards • Obsidian Crystals",
            signatureZordId = "zord_shogun_megazord",
            crystalColors = listOf(GemColor.BLACK),
            accentColor = ShadowViolet,
            enabled = true,
            gemColor = GemColor.BLACK,
            featuredRangerIds = listOf("spd_shadow", "dino_black"),
        ),
        // 6. GOLD — Aurelia Crystal Pod
        SeasonalPodDef(
            season = RangerSeason.MYSTIC_FORCE,
            id = "pod_color_gold",
            name = "Aurelia Crystal Pod",
            subtitle = "White Dino Ranger & White Tiger Ranger Shards • Navy Beetle Zord Shards • Aurelia Crystals",
            signatureZordId = "zord_navy_beetle",
            crystalColors = listOf(GemColor.GOLD),
            accentColor = MorphinGold,
            enabled = true,
            gemColor = GemColor.GOLD,
            featuredRangerIds = listOf("dino_white", "mmpr_white"),
        ),

        // Disabled legacy season entries preserved for backward-compatible season lookup guards
        SeasonalPodDef(
            season = RangerSeason.ALIEN,
            id = "pod_alien",
            name = "Aquitar Citadel Relay",
            subtitle = "Disabled — Aquitar Red & Black headline the Aquitar Battle Towers; Blue, Yellow & White are distributed across Color Pods & Season Passes",
            signatureZordId = "zord_shogun_megazord",
            crystalColors = listOf(GemColor.BLUE),
            accentColor = CyberCyan,
            enabled = false,
            gemColor = GemColor.BLUE,
        ),
        SeasonalPodDef(
            season = RangerSeason.JUNGLE_FURY,
            id = "pod_jungle_fury",
            name = "Jungle Fury Spirit Pod",
            subtitle = "Disabled — Wolf Ranger is exclusively earned via the Standard Battle Tower Pass",
            signatureZordId = "zord_dino_megazord",
            crystalColors = listOf(GemColor.BLACK),
            accentColor = ShadowViolet,
            enabled = false,
            gemColor = GemColor.BLACK,
        ),
        SeasonalPodDef(
            season = RangerSeason.ZEO,
            id = "pod_zeo",
            name = "Zeo Crystal Relay Pod",
            subtitle = "Disabled — Gold Zeo Ranger is exclusively earned via the Advanced Battle Tower Pass",
            signatureZordId = "zord_solaris_titan",
            crystalColors = listOf(GemColor.GOLD),
            accentColor = MorphinGold,
            enabled = false,
            gemColor = GemColor.GOLD,
        ),
        SeasonalPodDef(
            season = RangerSeason.TURBO,
            id = "pod_turbo",
            name = "Turbo Shift Expedition Pod",
            subtitle = "Disabled — Turbo Rangers & Zords are exclusively earned via Expeditions and the Expedition Shop",
            signatureZordId = "zord_turbo_megazord",
            crystalColors = listOf(GemColor.RED),
            accentColor = RangerCrimson,
            enabled = false,
            gemColor = GemColor.RED,
        ),
        SeasonalPodDef(
            season = RangerSeason.DAIRANGER,
            id = "pod_dairanger",
            name = "Gosei Sentai Dairanger Pod",
            subtitle = "Disabled — Dairanger Red is exclusively unlocked by completing Earth Prime Campaign Act I",
            signatureZordId = "zord_red_dragon_thunder",
            crystalColors = listOf(GemColor.RED),
            accentColor = RangerCrimson,
            enabled = false,
            gemColor = GemColor.RED,
        ),
        SeasonalPodDef(
            season = RangerSeason.LOST_GALAXY,
            id = "pod_lost_galaxy",
            name = "Lost Galaxy Mirinoi Pod",
            subtitle = "Disabled — Lost Galaxy Green unlocks via Act II Campaign and Phoenix Ranger via Galaxy Battle Tower",
            signatureZordId = "zord_stratoforce_megazord",
            crystalColors = listOf(GemColor.GREEN),
            accentColor = DragonEmerald,
            enabled = false,
            gemColor = GemColor.GREEN,
        ),
        SeasonalPodDef(
            season = RangerSeason.LIGHTSPEED_RESCUE,
            id = "pod_lightspeed_rescue",
            name = "Lightspeed Rescue Aquabase Pod",
            subtitle = "Disabled — Titanium Ranger & Max Solarzord are exclusively earned via Captain Mitchell's Master Sanctuary",
            signatureZordId = "zord_max_solarzord",
            crystalColors = listOf(GemColor.GOLD),
            accentColor = Color(0xFF94A3B8),
            enabled = false,
            gemColor = GemColor.GOLD,
        ),
        SeasonalPodDef(
            season = RangerSeason.OPERATION_OVERDRIVE,
            id = "pod_operation_overdrive",
            name = "Hartford Corona Pod",
            subtitle = "Disabled — Blue Overdrive Ranger is exclusively earned via the Color Blue Season Pass Track",
            signatureZordId = "zord_max_solarzord",
            crystalColors = listOf(GemColor.BLUE),
            accentColor = RangerBlue,
            enabled = false,
            gemColor = GemColor.BLUE,
        ),
        SeasonalPodDef(
            season = RangerSeason.TIME_FORCE,
            id = "pod_time_force",
            name = "Millennium Chrono Vault Pod",
            subtitle = "Disabled — Time Force Pink (Jen Scotts) is acquired via Cred Shop Requisition & Command Roster",
            signatureZordId = "zord_delta_squad",
            crystalColors = listOf(GemColor.RED),
            accentColor = Color(0xFFEC4899),
            enabled = false,
            gemColor = GemColor.RED,
        ),
    )

    /** Only active, player-openable Color-Aligned Loot Pods (6 enabled, one per GemColor). */
    val pods: List<SeasonalPodDef> = allPodDefinitions.filter { it.enabled }

    val allPodDefs: List<SeasonalPodDef> get() = allPodDefinitions

    fun podForColor(gemColor: GemColor): SeasonalPodDef =
        pods.find { it.gemColor == gemColor } ?: pods.first()

    fun podDefinitionFor(season: RangerSeason): SeasonalPodDef =
        allPodDefinitions.find { it.season == season } ?: allPodDefinitions.first()

    fun isPodEnabled(season: RangerSeason): Boolean =
        allPodDefinitions.find { it.season == season }?.enabled == true

    fun podFor(season: RangerSeason): SeasonalPodDef =
        pods.find { it.season == season } ?: pods.first()

    /**
     * Returns the strictly 2 color-matched Rangers assigned to this pod.
     */
    fun eligibleRangersFor(
        season: RangerSeason,
        ownedRangers: List<OwnedRanger> = emptyList(),
    ): List<RangerDef> {
        if (!isPodEnabled(season)) return emptyList()
        return LootPodEligibilityPolicy.eligibleRangersForSeason(season)
    }

    /**
     * Returns the strictly 1 randomly assigned eligible Zord for this pod.
     */
    fun eligibleZordShardIdsForSeason(season: RangerSeason): List<String> {
        if (!isPodEnabled(season)) return emptyList()
        val sig = podDefinitionFor(season).signatureZordId
        return if (LootPodEligibilityPolicy.isZordShardEligibleForLootPods(sig)) listOf(sig) else emptyList()
    }
}
