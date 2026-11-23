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
)

/**
 * Centralized Loot Pod acquisition policy enforced across ALL Loot Pods (Standard, Mega-Grid,
 * and every Seasonal Pod) in both Firestore and Offline repositories.
 *
 * Strict rules:
 * 1. Event-exclusive Rangers (Ninjor, In Space Silver, and any future Character Event Rangers)
 *    are NEVER obtainable from ANY Loot Pod — even after the player has unlocked them via their Event.
 * 2. Alien Rangers (Aquitian team) ARE explicitly authorized for Loot Pod drops.
 * 3. Zords drop as matching Zord Shards ONLY (never direct complete Zord grants).
 * 4. Every Loot Pod grants strictly 3 rewards per opening and never duplicates character unlocks.
 */
object LootPodEligibilityPolicy {

    const val REWARDS_PER_POD: Int = 3

    /**
     * Explicit exclusion set combining every active Character Event Ranger plus hardcoded guards
     * for Ninjor and In Space Silver so future refactors cannot accidentally leak them into pods.
     */
    val excludedEventRangerIds: Set<String>
        get() = SpecialCampaignCatalog.eventRangerIds + setOf(
            "mmpr_ninjor",
            "in_space_silver",
            "jungle_purple",
            "zeo_gold",
        )

    fun isRangerEligibleForLootPods(rangerId: String): Boolean {
        if (rangerId in excludedEventRangerIds) return false
        return GameCatalog.getRanger(rangerId) != null
    }

    fun allEligibleRangers(): List<RangerDef> =
        GameCatalog.rangers.filter { isRangerEligibleForLootPods(it.id) }

    fun eligibleRangersForSeason(season: RangerSeason): List<RangerDef> =
        GameCatalog.rangers.filter { it.season == season && isRangerEligibleForLootPods(it.id) }

    /** All catalog Zords (including Shogun Megazord) are eligible for matching Zord Shard drops ONLY. */
    fun isZordShardEligibleForLootPods(zordId: String): Boolean =
        GameCatalog.getZord(zordId) != null
}

/**
 * Splits Supply Pods into 7 Season-Specific Morphin Pods (including the Alien Aquitar Pod).
 * Every Seasonal Pod strictly awards 3 distinct draws sampled from the seasonal pool:
 * Ranger Shards, Color-Aligned Crystals, Currency/Materials, Matching Signature Zord Shards,
 * and Signature Weapon Forge upgrades.
 */
object SeasonalPodCatalog {

    val pods: List<SeasonalPodDef> = listOf(
        SeasonalPodDef(
            season = RangerSeason.MMPR,
            id = "pod_mmpr",
            name = "Mighty Morphin Pod",
            subtitle = "Tyranno, Green, Blue & White Tiger Shards • Dino Megazord Shards • Power Weapons",
            signatureZordId = "zord_dino_megazord",
            crystalColors = listOf(GemColor.RED, GemColor.GREEN, GemColor.BLUE, GemColor.GOLD),
            accentColor = RangerCrimson,
        ),
        SeasonalPodDef(
            season = RangerSeason.DINO_THUNDER,
            id = "pod_dino_thunder",
            name = "Dino Thunder Pod",
            subtitle = "Dino Red, Black, Yellow & White Drago Shards • Thundersaurus Shards • Dino Arms",
            signatureZordId = "zord_thundersaurus",
            crystalColors = listOf(GemColor.RED, GemColor.BLACK, GemColor.YELLOW, GemColor.GOLD),
            accentColor = MorphinGold,
        ),
        SeasonalPodDef(
            season = RangerSeason.SPD,
            id = "pod_spd",
            name = "S.P.D. Delta Pod",
            subtitle = "S.P.D. Red, Shadow, Blue & Green Shards • Delta Squad Shards • Delta Arms",
            signatureZordId = "zord_delta_squad",
            crystalColors = listOf(GemColor.RED, GemColor.BLACK, GemColor.BLUE, GemColor.GREEN),
            accentColor = CyberCyan,
        ),
        SeasonalPodDef(
            season = RangerSeason.NINJA_STORM,
            id = "pod_ninja_storm",
            name = "Ninja Storm Pod",
            subtitle = "Wind Red, Navy, Yellow & Green Samurai Shards • Dragonzord Shards • Ninja Arms",
            signatureZordId = "zord_dragonzord",
            crystalColors = listOf(GemColor.RED, GemColor.BLUE, GemColor.YELLOW, GemColor.GREEN),
            accentColor = DragonEmerald,
        ),
        SeasonalPodDef(
            season = RangerSeason.MYSTIC_FORCE,
            id = "pod_mystic_force",
            name = "Mystic Force Pod",
            subtitle = "Mystic Red, Gold, Green & Blue Shards • Solaris Titan Shards • Magi Arms",
            signatureZordId = "zord_solaris_titan",
            crystalColors = listOf(GemColor.RED, GemColor.GOLD, GemColor.GREEN, GemColor.BLUE),
            accentColor = ShadowViolet,
        ),
        SeasonalPodDef(
            season = RangerSeason.IN_SPACE,
            id = "pod_in_space",
            name = "In Space Astro Pod",
            subtitle = "Red, Blue & Black Space Shards • Delta Squad Shards • Astro Arms (Silver Event-Only)",
            signatureZordId = "zord_delta_squad",
            crystalColors = listOf(GemColor.RED, GemColor.BLUE, GemColor.BLACK),
            accentColor = RangerBlue,
        ),
        SeasonalPodDef(
            season = RangerSeason.ALIEN,
            id = "pod_alien",
            name = "Alien Aquitar Pod",
            subtitle = "White, Red, Blue, Yellow & Black Alien Shards • Shogun Megazord Shards • Aquitian Arms",
            signatureZordId = "zord_shogun_megazord",
            crystalColors = listOf(GemColor.GOLD, GemColor.RED, GemColor.BLUE, GemColor.YELLOW, GemColor.BLACK),
            accentColor = CyberCyan,
        ),
        SeasonalPodDef(
            season = RangerSeason.JUNGLE_FURY,
            id = "pod_jungle_fury",
            name = "Jungle Fury Spirit Pod",
            subtitle = "Obsidian & Crimson Crystals • Animal Spirit Forge Gear • Dino Megazord Shards (Wolf via Tower)",
            signatureZordId = "zord_dino_megazord",
            crystalColors = listOf(GemColor.BLACK, GemColor.RED, GemColor.BLUE),
            accentColor = ShadowViolet,
        ),
        SeasonalPodDef(
            season = RangerSeason.ZEO,
            id = "pod_zeo",
            name = "Zeo Crystal Relay Pod",
            subtitle = "Aurelia Gold & Cobalt Crystals • Triforian Vault Cores • Solaris Titan Shards (Gold via Tower)",
            signatureZordId = "zord_solaris_titan",
            crystalColors = listOf(GemColor.GOLD, GemColor.RED, GemColor.BLUE, GemColor.GREEN),
            accentColor = MorphinGold,
        ),
    )

    fun podFor(season: RangerSeason): SeasonalPodDef =
        pods.find { it.season == season } ?: pods.first()

    /**
     * Returns Rangers eligible to receive shard drops from this season's pod.
     * Strictly enforces [LootPodEligibilityPolicy] — event-exclusive Rangers (Ninjor,
     * In Space Silver, and future event Rangers) NEVER enter the pod pool, even once unlocked.
     */
    fun eligibleRangersFor(
        season: RangerSeason,
        ownedRangers: List<OwnedRanger> = emptyList(),
    ): List<RangerDef> {
        val eligible = LootPodEligibilityPolicy.eligibleRangersForSeason(season)
        return eligible.ifEmpty { LootPodEligibilityPolicy.allEligibleRangers() }
    }
}
