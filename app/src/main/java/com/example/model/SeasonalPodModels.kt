package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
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
)

/**
 * Centralized Loot Pod acquisition policy enforced across ALL Loot Pods (Standard, Mega-Grid,
 * and every Seasonal Pod) in both Firestore and Offline repositories.
 *
 * Strict rules:
 * 1. Event-exclusive Rangers (Ninjor, In Space Silver, MMPR Pink, and any future Character Event Rangers)
 *    and Battle Tower Champions (Wolf Ranger, Gold Zeo Ranger) are NEVER obtainable from ANY Loot Pod.
 * 2. Alien Rangers (Aquitian team) ARE explicitly authorized for Loot Pod drops.
 * 3. Zords drop as matching Zord Shards ONLY, and Event-exclusive Zords (White Falconzord)
 *    are NEVER obtainable from Loot Pods.
 * 4. Standard Seasonal Pods assign Rangers strictly matching their own [RangerSeason] with
 *    zero cross-season fallback.
 */
object LootPodEligibilityPolicy {

    const val REWARDS_PER_POD: Int = 3

    /**
     * Explicit exclusion set combining every active Character Event Ranger plus hardcoded guards
     * for event-exclusive and Battle Tower-exclusive Rangers.
     */
    val excludedEventRangerIds: Set<String>
        get() = SpecialCampaignCatalog.eventRangerIds + setOf(
            "mmpr_ninjor",
            "in_space_silver",
            "mmpr_pink",
            "jungle_purple",
            "zeo_gold",
            "turbo_red",
            "turbo_blue",
            "turbo_green",
            "turbo_yellow",
            "turbo_pink",
            "turbo_blue_centurion",
            "dairanger_red",
            "lost_galaxy_green",
            "lost_galaxy_phoenix",
            "ranger_titanium",
        ) + EarthPrimeCampaignCatalog.ACT_3_RESERVED_RANGER_IDS + TerraVentureCatalog.confirmedExclusiveRangerIds

    /**
     * Event-exclusive, Expedition-exclusive, Campaign Act-reserved, and Special Ops-exclusive Zords
     * that cannot drop from standard Loot Pods.
     */
    val excludedEventZordIds: Set<String>
        get() = SpecialCampaignCatalog.eventZordIds + setOf(
            "zord_white_falcon",
            "zord_turbo_red_lightning",
            "zord_turbo_mountain_blaster",
            "zord_turbo_desert_thunder",
            "zord_turbo_dune_star",
            "zord_turbo_wind_chaser",
            "zord_turbo_megazord",
            "zord_robo_racer",
            "zord_samurai_star",
            "zord_red_dragon_thunder",
            "zord_condor_galactazord",
            "zord_stratoforce_megazord",
            "zord_max_solarzord",
            AuricConquerorRules.GIANT_ZORD_ID,
            AuricConquerorRules.NINJOR_BATTLE_MODE_ZORD_ID,
        ) + EarthPrimeCampaignCatalog.ACT_3_RESERVED_ZORD_IDS + TerraVentureCatalog.confirmedExclusiveZordIds

    fun isRangerEligibleForLootPods(rangerId: String): Boolean {
        if (rangerId in excludedEventRangerIds) return false
        return GameCatalog.getRanger(rangerId) != null
    }

    fun allEligibleRangers(): List<RangerDef> =
        GameCatalog.rangers.filter { isRangerEligibleForLootPods(it.id) }

    fun eligibleRangersForSeason(season: RangerSeason): List<RangerDef> =
        GameCatalog.rangers.filter { it.season == season && isRangerEligibleForLootPods(it.id) }

    /** Catalog Zords eligible for matching Zord Shard drops (excludes Event-exclusive Zords). */
    fun isZordShardEligibleForLootPods(zordId: String): Boolean {
        if (zordId in excludedEventZordIds) return false
        return GameCatalog.getZord(zordId) != null
    }
}

/**
 * Splits Supply Pods into Season-Specific Morphin Pods (7 enabled pods; Jungle Fury & Zeo disabled).
 * Every Seasonal Pod strictly awards 3 distinct draws sampled from the seasonal pool:
 * Ranger Shards, Color-Aligned Crystals, Currency/Materials, Matching Signature Zord Shards,
 * and Signature Weapon Forge upgrades.
 */
object SeasonalPodCatalog {

    val allPodDefinitions: List<SeasonalPodDef> = listOf(
        SeasonalPodDef(
            season = RangerSeason.MMPR,
            id = "pod_mmpr",
            name = "Mighty Morphin Pod",
            subtitle = "Tyranno, Green, Blue & White Tiger Shards • Dino Megazord Shards • Power Weapons",
            signatureZordId = "zord_dino_megazord",
            crystalColors = listOf(GemColor.RED, GemColor.GREEN, GemColor.BLUE, GemColor.GOLD),
            accentColor = RangerCrimson,
            enabled = true,
        ),
        SeasonalPodDef(
            season = RangerSeason.DINO_THUNDER,
            id = "pod_dino_thunder",
            name = "Dino Thunder Pod",
            subtitle = "Dino Red, Black, Yellow & White Drago Shards • Thundersaurus Shards • Dino Arms",
            signatureZordId = "zord_thundersaurus",
            crystalColors = listOf(GemColor.RED, GemColor.BLACK, GemColor.YELLOW, GemColor.GOLD),
            accentColor = MorphinGold,
            enabled = true,
        ),
        SeasonalPodDef(
            season = RangerSeason.SPD,
            id = "pod_spd",
            name = "S.P.D. Delta Pod",
            subtitle = "S.P.D. Red, Shadow, Blue & Green Shards • Delta Squad Shards • Delta Arms",
            signatureZordId = "zord_delta_squad",
            crystalColors = listOf(GemColor.RED, GemColor.BLACK, GemColor.BLUE, GemColor.GREEN),
            accentColor = CyberCyan,
            enabled = true,
        ),
        SeasonalPodDef(
            season = RangerSeason.NINJA_STORM,
            id = "pod_ninja_storm",
            name = "Ninja Storm Pod",
            subtitle = "Wind Trio, Thunder Brothers & Samurai Shards • Crimson & Navy Beetle Zord Shards • Ninja Arms",
            signatureZordId = "zord_crimson_beetle",
            crystalColors = listOf(GemColor.RED, GemColor.BLUE, GemColor.YELLOW, GemColor.GREEN),
            accentColor = DragonEmerald,
            enabled = true,
        ),
        SeasonalPodDef(
            season = RangerSeason.MYSTIC_FORCE,
            id = "pod_mystic_force",
            name = "Mystic Force Pod",
            subtitle = "Mystic Red, Gold, Green & Mystic Mermaid Shards • Solaris Titan Shards • Magi Arms",
            signatureZordId = "zord_solaris_titan",
            crystalColors = listOf(GemColor.RED, GemColor.GOLD, GemColor.GREEN, GemColor.BLUE),
            accentColor = ShadowViolet,
            enabled = true,
        ),
        SeasonalPodDef(
            season = RangerSeason.IN_SPACE,
            id = "pod_in_space",
            name = "In Space Astro Pod",
            subtitle = "Red, Black & Blue Space Shards • Astro Arms (Silver Event-Only • Yellow, Pink & Astro Zord Act III Reserved)",
            signatureZordId = "zord_astro_megazord",
            crystalColors = listOf(GemColor.RED, GemColor.BLUE, GemColor.BLACK),
            accentColor = RangerBlue,
            enabled = true,
        ),
        SeasonalPodDef(
            season = RangerSeason.ALIEN,
            id = "pod_alien",
            name = "Alien Aquitar Pod",
            subtitle = "White, Red, Blue, Yellow & Black Alien Shards • Shogun Megazord Shards • Aquitian Arms",
            signatureZordId = "zord_shogun_megazord",
            crystalColors = listOf(GemColor.GOLD, GemColor.RED, GemColor.BLUE, GemColor.YELLOW, GemColor.BLACK),
            accentColor = CyberCyan,
            enabled = true,
        ),
        SeasonalPodDef(
            season = RangerSeason.JUNGLE_FURY,
            id = "pod_jungle_fury",
            name = "Jungle Fury Spirit Pod",
            subtitle = "Disabled — Wolf Ranger is exclusively earned via the Standard Battle Tower Pass",
            signatureZordId = "zord_dino_megazord",
            crystalColors = listOf(GemColor.BLACK, GemColor.RED, GemColor.BLUE),
            accentColor = ShadowViolet,
            enabled = false,
        ),
        SeasonalPodDef(
            season = RangerSeason.ZEO,
            id = "pod_zeo",
            name = "Zeo Crystal Relay Pod",
            subtitle = "Disabled — Gold Zeo Ranger is exclusively earned via the Advanced Battle Tower Pass",
            signatureZordId = "zord_solaris_titan",
            crystalColors = listOf(GemColor.GOLD, GemColor.RED, GemColor.BLUE, GemColor.GREEN),
            accentColor = MorphinGold,
            enabled = false,
        ),
        SeasonalPodDef(
            season = RangerSeason.TURBO,
            id = "pod_turbo",
            name = "Turbo Shift Expedition Pod",
            subtitle = "Disabled — Turbo Rangers & Zords are exclusively earned via Expeditions and the Expedition Shop",
            signatureZordId = "zord_turbo_megazord",
            crystalColors = listOf(GemColor.RED, GemColor.BLUE, GemColor.GREEN, GemColor.YELLOW),
            accentColor = RangerCrimson,
            enabled = false,
        ),
        SeasonalPodDef(
            season = RangerSeason.DAIRANGER,
            id = "pod_dairanger",
            name = "Gosei Sentai Dairanger Pod",
            subtitle = "Disabled — Dairanger Red is exclusively unlocked by completing Earth Prime Campaign Act I",
            signatureZordId = "zord_red_dragon_thunder",
            crystalColors = listOf(GemColor.RED, GemColor.GOLD),
            accentColor = RangerCrimson,
            enabled = false,
        ),
        SeasonalPodDef(
            season = RangerSeason.LOST_GALAXY,
            id = "pod_lost_galaxy",
            name = "Lost Galaxy Mirinoi Pod",
            subtitle = "Disabled — Lost Galaxy Green unlocks via Act II Campaign and Phoenix Ranger via Galaxy Battle Tower",
            signatureZordId = "zord_stratoforce_megazord",
            crystalColors = listOf(GemColor.GREEN, GemColor.BLUE, GemColor.GOLD),
            accentColor = DragonEmerald,
            enabled = false,
        ),
        SeasonalPodDef(
            season = RangerSeason.LIGHTSPEED_RESCUE,
            id = "pod_lightspeed_rescue",
            name = "Lightspeed Rescue Aquabase Pod",
            subtitle = "Disabled — Titanium Ranger & Max Solarzord are exclusively earned via Captain Mitchell's Master Sanctuary",
            signatureZordId = "zord_max_solarzord",
            crystalColors = listOf(GemColor.GOLD, GemColor.BLUE, GemColor.RED),
            accentColor = Color(0xFF94A3B8),
            enabled = false,
        ),
    )

    /** Only active, player-openable Seasonal Loot Pods (7 enabled). */
    val pods: List<SeasonalPodDef> = allPodDefinitions.filter { it.enabled }

    val allPodDefs: List<SeasonalPodDef> get() = allPodDefinitions

    fun podDefinitionFor(season: RangerSeason): SeasonalPodDef =
        allPodDefinitions.find { it.season == season } ?: allPodDefinitions.first()

    fun isPodEnabled(season: RangerSeason): Boolean =
        allPodDefinitions.find { it.season == season }?.enabled == true

    fun podFor(season: RangerSeason): SeasonalPodDef =
        pods.find { it.season == season } ?: pods.first()

    /**
     * Returns Rangers eligible to receive shard drops from this season's pod.
     * Strictly matches [RangerSeason], enforces [LootPodEligibilityPolicy], and returns emptyList()
     * if the pod is disabled or has no eligible same-season Rangers (zero cross-season fallback).
     */
    fun eligibleRangersFor(
        season: RangerSeason,
        ownedRangers: List<OwnedRanger> = emptyList(),
    ): List<RangerDef> {
        if (!isPodEnabled(season)) return emptyList()
        return LootPodEligibilityPolicy.eligibleRangersForSeason(season)
    }

    /**
     * Returns all eligible matching Zord Shard IDs for a given seasonal pod (strictly excluding event-only Zords).
     * Ninja Storm pods independently drop Crimson Beetle Zord and Navy Beetle Zord shards.
     */
    fun eligibleZordShardIdsForSeason(season: RangerSeason): List<String> {
        if (!isPodEnabled(season)) return emptyList()
        val seasonalZords = GameCatalog.zords
            .filter { it.season == season && LootPodEligibilityPolicy.isZordShardEligibleForLootPods(it.id) }
            .map { it.id }
        if (seasonalZords.isNotEmpty()) return seasonalZords
        val sig = podDefinitionFor(season).signatureZordId
        return if (LootPodEligibilityPolicy.isZordShardEligibleForLootPods(sig)) listOf(sig) else emptyList()
    }
}
