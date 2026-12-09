package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt

enum class BattleTowerId(
    val key: String,
    val title: String,
    val subtitle: String,
    val maxFloor: Int,
    val checkpointInterval: Int,
    val difficultyLabel: String,
    val accentColor: Color,
    val featuredRangerId: String?,
    val requiredCompletedActId: String? = null,
    val companionFeaturedRangerId: String? = null,
) {
    STANDARD(
        key = "standard",
        title = "Standard Battle Tower",
        subtitle = "100 Floors • Zero Checkpoints (Defeat resets run to Floor 1) • Wolf Ranger Featured",
        maxFloor = 100,
        checkpointInterval = 0, // NO checkpoints!
        difficultyLabel = "NORMAL",
        accentColor = ShadowViolet,
        featuredRangerId = "jungle_purple",
    ),
    ADVANCED(
        key = "advanced",
        title = "Advanced Battle Tower",
        subtitle = "100 Floors • Saved Checkpoints Every 10 Floors • Gold Zeo Ranger Featured",
        maxFloor = 100,
        checkpointInterval = 10,
        difficultyLabel = "MEDIUM",
        accentColor = MorphinGold,
        featuredRangerId = "zeo_gold",
    ),
    EXPERT_LORD_ZEDD(
        key = "expert_zedd",
        title = "Expert Tower: Lord Zedd's Throne",
        subtitle = "50 Floors • Saved Checkpoints Every 5 Floors • Endgame Zord & Crystal Crucible",
        maxFloor = 50,
        checkpointInterval = 5,
        difficultyLabel = "EXPERT",
        accentColor = RangerCrimson,
        featuredRangerId = null,
    ),
    GALAXY_STRATOFORCE(
        key = "galaxy_stratoforce",
        title = "Tower 4: Galaxy Stratoforce Spire",
        subtitle = "100 Floors • Checkpoints Every 10 Floors • Stratoforce Megazord (Rank 150) & Lost Galaxy Phoenix Ranger (Rank 200)",
        maxFloor = 100,
        checkpointInterval = 10,
        difficultyLabel = "GALAXY",
        accentColor = CyberCyan,
        featuredRangerId = "lost_galaxy_phoenix",
        requiredCompletedActId = EarthPrimeCampaignCatalog.ACT_2_ID,
    ),
    AQUITAR_RED_SPIRE(
        key = "aquitar_red_spire",
        title = "Tower 5: Aquitar Crimson Waterfall Spire",
        subtitle = "100 Floors • Checkpoints Every 10 Floors • Red Alien Ranger (Aurico) Featured",
        maxFloor = 100,
        checkpointInterval = 10,
        difficultyLabel = "AQUITAR",
        accentColor = RangerCrimson,
        featuredRangerId = "alien_red",
    ),
    AQUITAR_BLACK_ABYSS(
        key = "aquitar_black_abyss",
        title = "Tower 6: Aquitar Obsidian Trench Bastion",
        subtitle = "100 Floors • Checkpoints Every 10 Floors • Black Alien Ranger (Corcus) Featured",
        maxFloor = 100,
        checkpointInterval = 10,
        difficultyLabel = "ABYSSAL",
        accentColor = ShadowViolet,
        featuredRangerId = "alien_black",
    ),
    OVERDRIVE_BLUE_GYRO_SPIRE(
        key = "overdrive_blue_gyro_spire",
        title = "Tower 7: Hartford Overdrive Gyro-Spire",
        subtitle = "100 Floors • Checkpoints Every 10 Floors • Blue Operation Overdrive Ranger & Hovertek Sonic Rotor Battlizer",
        maxFloor = 100,
        checkpointInterval = 10,
        difficultyLabel = "OVERDRIVE",
        accentColor = Color(0xFF2563EB),
        featuredRangerId = "overdrive_blue",
    ),
    ASTRO_SPACE_SPIRE(
        key = "astro_space_spire",
        title = "Tower 8: Astro Starlight Spire",
        subtitle = "100 Floors • Checkpoints Every 10 Floors • In Space Yellow (Rank 150) & In Space Pink (Rank 200)",
        maxFloor = 100,
        checkpointInterval = 10,
        difficultyLabel = "ASTRO",
        accentColor = Color(0xFFF472B6),
        featuredRangerId = "in_space_pink",
        requiredCompletedActId = EarthPrimeCampaignCatalog.ACT_3_ID,
        companionFeaturedRangerId = "in_space_yellow",
    );

    companion object {
        fun fromKey(key: String): BattleTowerId =
            entries.find { it.key == key } ?: STANDARD
    }
}

data class TowerModifierDef(
    val id: String,
    val name: String,
    val summary: String,
    val enemyHpMultiplier: Float,
    val enemyAtkMultiplier: Float,
    val enemySpdBonus: Int,
    val rewardMultiplierBonus: Float,
    val accentColor: Color,
)

data class TowerFloorRewards(
    val coins: Int,
    val morphinCrystals: Int,
    val passXp: Int,
    val upgradeCores: Int,
    val xazordAlloys: Int,
    val materialX: Int,
    val materialY: Int,
    val materialZ: Int,
    val gemColor: GemColor?,
    val gemTier: GemTier?,
    val gemAmount: Int,
    val featuredShardRangerId: String? = null,
    val featuredShardAmount: Int = 0,
    val isFirstClearBonus: Boolean = false,
    val unlockedCosmeticId: String? = null,
    val specialSummary: String = "",
    val gridCreds: Int = 0,
)

data class TowerMilestoneDef(
    val towerId: BattleTowerId,
    val floor: Int,
    val milestoneKey: String,
    val title: String,
    val rewardLabel: String,
    val gemColor: GemColor? = null,
    val gemTier: GemTier? = null,
    val gemAmount: Int = 0,
    val shardRangerId: String? = null,
    val shardAmount: Int = 0,
    val coins: Int = 0,
    val morphinCrystals: Int = 0,
    val gridCreds: Int = 0,
    val materialX: Int = 0,
    val materialY: Int = 0,
    val materialZ: Int = 0,
    val xazordAlloys: Int = 0,
)

data class TowerProgressSnapshot(
    val towerId: BattleTowerId,
    val currentFloor: Int,
    val highestFloor: Int,
    val checkpointFloor: Int,
    val clearCount: Int,
    val activeModifiersAtRunStart: List<String>,
)

object BattleTowerCatalog {

    const val MAX_ACTIVE_MODIFIERS = 3
    const val EXPERT_HIDDEN_ZORD_BOSS_ID = "serpentera_eclipse"
    const val EXPERT_HIDDEN_ZORD_BOSS_NAME = "Serpentera Eclipse Titan"
    const val EXPERT_HIDDEN_ZORD_REWARD_COSMETIC = "plate_serpentera_eclipse"

    val modifiers: List<TowerModifierDef> = listOf(
        TowerModifierDef(
            id = "mod_overcharged_foes",
            name = "Overcharged Grid",
            summary = "Enemies +22% HP & +12% ATK • +25% Tower Score & Currency",
            enemyHpMultiplier = 1.22f,
            enemyAtkMultiplier = 1.12f,
            enemySpdBonus = 0,
            rewardMultiplierBonus = 0.25f,
            accentColor = RangerCrimson,
        ),
        TowerModifierDef(
            id = "mod_hyper_velocity",
            name = "Hyper Velocity",
            summary = "Enemies +12 SPD & +15% ATK • +25% Tower Score & Material Yield",
            enemyHpMultiplier = 1.05f,
            enemyAtkMultiplier = 1.15f,
            enemySpdBonus = 12,
            rewardMultiplierBonus = 0.25f,
            accentColor = CyberCyan,
        ),
        TowerModifierDef(
            id = "mod_zedd_edict",
            name = "Emperor's Edict",
            summary = "Enemies +28% HP & +18% ATK • Required trio piece for Floor 50 Hidden Zord",
            enemyHpMultiplier = 1.28f,
            enemyAtkMultiplier = 1.18f,
            enemySpdBonus = 6,
            rewardMultiplierBonus = 0.30f,
            accentColor = MorphinGold,
        ),
        TowerModifierDef(
            id = "mod_fortified_barriers",
            name = "Iron Phalanx",
            summary = "Enemies +30% Armor/HP scaling • +20% Tower Score & Currency",
            enemyHpMultiplier = 1.30f,
            enemyAtkMultiplier = 1.06f,
            enemySpdBonus = 0,
            rewardMultiplierBonus = 0.20f,
            accentColor = DragonEmerald,
        ),
        TowerModifierDef(
            id = "mod_chaos_resonance",
            name = "Dark Moon Static",
            summary = "Enemies +20% ATK & +8 SPD • +25% Tower Score & Currency",
            enemyHpMultiplier = 1.10f,
            enemyAtkMultiplier = 1.20f,
            enemySpdBonus = 8,
            rewardMultiplierBonus = 0.25f,
            accentColor = ShadowViolet,
        ),
    )

    fun modifierById(id: String): TowerModifierDef? = modifiers.find { it.id == id }

    fun clampModifiers(selectedIds: List<String>): List<String> =
        selectedIds.distinct().filter { modifierById(it) != null }.take(MAX_ACTIVE_MODIFIERS)

    fun hasAllThreeModifiers(selectedIds: List<String>): Boolean =
        clampModifiers(selectedIds).size == MAX_ACTIVE_MODIFIERS

    fun rewardMultiplierForModifiers(selectedIds: List<String>): Float {
        val active = clampModifiers(selectedIds).mapNotNull { modifierById(it) }
        val sum = active.sumOf { it.rewardMultiplierBonus.toDouble() }.toFloat()
        return (1f + sum).coerceAtMost(2.0f)
    }

    /**
     * Computes checkpoint floor for the given tower.
     * Standard Battle Tower intentionally has NO checkpoints (always returns 1).
     */
    fun checkpointFloorFor(towerId: BattleTowerId, highestFloorReached: Int): Int {
        if (towerId.checkpointInterval <= 0 || highestFloorReached <= 1) return 1
        val interval = towerId.checkpointInterval
        val snapped = (highestFloorReached / interval) * interval
        return snapped.coerceIn(1, towerId.maxFloor)
    }

    /**
     * Reads saved Battle Tower progress cleanly from `profile.towerProgress`.
     */
    fun snapshotFor(profile: PlayerProfile, towerId: BattleTowerId): TowerProgressSnapshot {
        val p = profile.towerProgress
        val current = (p["${towerId.key}_current"]?.toIntOrNull() ?: 1).coerceIn(1, towerId.maxFloor)
        val highest = (p["${towerId.key}_highest"]?.toIntOrNull() ?: 0).coerceIn(0, towerId.maxFloor)
        val clears = (p["${towerId.key}_clears"]?.toIntOrNull() ?: 0).coerceAtLeast(0)
        val startModsRaw = p["${towerId.key}_start_mods"].orEmpty()
        val startMods = if (startModsRaw.isBlank()) {
            emptyList()
        } else {
            clampModifiers(startModsRaw.split(","))
        }
        return TowerProgressSnapshot(
            towerId = towerId,
            currentFloor = current,
            highestFloor = highest,
            checkpointFloor = checkpointFloorFor(towerId, highest),
            clearCount = clears,
            activeModifiersAtRunStart = startMods,
        )
    }

    fun isTowerUnlocked(towerId: BattleTowerId, profile: PlayerProfile): Boolean {
        val requiredAct = towerId.requiredCompletedActId ?: return true
        return EarthPrimeCampaignCatalog.isActStoryCompleted(profile, requiredAct)
    }

    fun initialProgressMap(): Map<String, String> = mapOf(
        "${BattleTowerId.STANDARD.key}_current" to "1",
        "${BattleTowerId.STANDARD.key}_highest" to "0",
        "${BattleTowerId.ADVANCED.key}_current" to "1",
        "${BattleTowerId.ADVANCED.key}_highest" to "0",
        "${BattleTowerId.EXPERT_LORD_ZEDD.key}_current" to "1",
        "${BattleTowerId.EXPERT_LORD_ZEDD.key}_highest" to "0",
        "${BattleTowerId.GALAXY_STRATOFORCE.key}_current" to "1",
        "${BattleTowerId.GALAXY_STRATOFORCE.key}_highest" to "0",
        "${BattleTowerId.AQUITAR_RED_SPIRE.key}_current" to "1",
        "${BattleTowerId.AQUITAR_RED_SPIRE.key}_highest" to "0",
        "${BattleTowerId.AQUITAR_BLACK_ABYSS.key}_current" to "1",
        "${BattleTowerId.AQUITAR_BLACK_ABYSS.key}_highest" to "0",
        "${BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE.key}_current" to "1",
        "${BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE.key}_highest" to "0",
        "${BattleTowerId.ASTRO_SPACE_SPIRE.key}_current" to "1",
        "${BattleTowerId.ASTRO_SPACE_SPIRE.key}_highest" to "0",
    )

    val milestones: List<TowerMilestoneDef> = listOf(
        TowerMilestoneDef(
            towerId = BattleTowerId.STANDARD,
            floor = 50,
            milestoneKey = "tower_standard_f50",
            title = "Standard Floor 50: Wolf Forge Cache",
            rewardLabel = "50 Wolf Ranger Weapon Materials (50 Large Obsidian Crystals) + 2,500 Coins",
            gemColor = GemColor.BLACK,
            gemTier = GemTier.LARGE,
            gemAmount = 50,
            coins = 2500,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.STANDARD,
            floor = 100,
            milestoneKey = "tower_standard_f100",
            title = "Standard Floor 100: Master Wolf Ascension",
            rewardLabel = "50 Wolf Ranger Shards + 120 Morphin Crystals",
            shardRangerId = "jungle_purple",
            shardAmount = 50,
            morphinCrystals = 120,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.ADVANCED,
            floor = 50,
            milestoneKey = "tower_advanced_f50",
            title = "Advanced Floor 50: Triforian Forge Cache",
            rewardLabel = "50 Gold Zeo Ranger Weapon Materials (50 Large Aurelia Crystals) + 3,000 Coins",
            gemColor = GemColor.GOLD,
            gemTier = GemTier.LARGE,
            gemAmount = 50,
            coins = 3000,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.ADVANCED,
            floor = 100,
            milestoneKey = "tower_advanced_f100",
            title = "Advanced Floor 100: King of Gold Legacy",
            rewardLabel = "50 Gold Zeo Ranger Shards + 180 Morphin Crystals",
            shardRangerId = "zeo_gold",
            shardAmount = 50,
            morphinCrystals = 180,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.EXPERT_LORD_ZEDD,
            floor = 50,
            milestoneKey = "tower_expert_f50_first",
            title = "Expert Floor 50 First Clear: Lord Zedd Defeated",
            rewardLabel = "450 Morphin Crystals + 300 Grid Creds + 5 X / 5 Y / 5 Z / 10 Zord Alloys",
            morphinCrystals = 450,
            gridCreds = 300,
            materialX = 5,
            materialY = 5,
            materialZ = 5,
            xazordAlloys = 10,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.GALAXY_STRATOFORCE,
            floor = 50,
            milestoneKey = "tower_galaxy_f50",
            title = "Galaxy Floor 50: Stratoforce Forge Cache",
            rewardLabel = "50 Phoenix Weapon Materials (50 Large Crimson Crystals) + 3,500 Coins + 8 Zord Alloys",
            gemColor = GemColor.RED,
            gemTier = GemTier.LARGE,
            gemAmount = 50,
            coins = 3500,
            xazordAlloys = 8,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.GALAXY_STRATOFORCE,
            floor = 100,
            milestoneKey = "tower_galaxy_f100",
            title = "Galaxy Floor 100: Lights of Orion Ascension",
            rewardLabel = "50 Lost Galaxy Phoenix Ranger Shards + 220 Morphin Crystals",
            shardRangerId = "lost_galaxy_phoenix",
            shardAmount = 50,
            morphinCrystals = 220,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.AQUITAR_RED_SPIRE,
            floor = 50,
            milestoneKey = "tower_aquitar_red_f50",
            title = "Aquitar Crimson Floor 50: Eternal Falls Forge",
            rewardLabel = "50 Red Alien Ranger Weapon Materials (50 Large Crimson Crystals) + 3,200 Coins",
            gemColor = GemColor.RED,
            gemTier = GemTier.LARGE,
            gemAmount = 50,
            coins = 3200,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.AQUITAR_RED_SPIRE,
            floor = 100,
            milestoneKey = "tower_aquitar_red_f100",
            title = "Aquitar Crimson Floor 100: Aurico Tidal Mastery",
            rewardLabel = "50 Red Alien Ranger Shards + 200 Morphin Crystals",
            shardRangerId = "alien_red",
            shardAmount = 50,
            morphinCrystals = 200,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.AQUITAR_BLACK_ABYSS,
            floor = 50,
            milestoneKey = "tower_aquitar_black_f50",
            title = "Aquitar Trench Floor 50: Deep Current Forge",
            rewardLabel = "50 Black Alien Ranger Weapon Materials (50 Large Obsidian Crystals) + 3,200 Coins",
            gemColor = GemColor.BLACK,
            gemTier = GemTier.LARGE,
            gemAmount = 50,
            coins = 3200,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.AQUITAR_BLACK_ABYSS,
            floor = 100,
            milestoneKey = "tower_aquitar_black_f100",
            title = "Aquitar Trench Floor 100: Corcus Abyssal Mastery",
            rewardLabel = "50 Black Alien Ranger Shards + 200 Morphin Crystals",
            shardRangerId = "alien_black",
            shardAmount = 50,
            morphinCrystals = 200,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE,
            floor = 50,
            milestoneKey = "tower_overdrive_blue_f50",
            title = "Overdrive Gyro Floor 50: Hartford Gyro Forge",
            rewardLabel = "50 Blue Overdrive Weapon Materials (50 Large Cobalt Crystals) + 3,400 Coins",
            gemColor = GemColor.BLUE,
            gemTier = GemTier.LARGE,
            gemAmount = 50,
            coins = 3400,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE,
            floor = 100,
            milestoneKey = "tower_overdrive_blue_f100",
            title = "Overdrive Gyro Floor 100: Dax Lo Sonic Rotor Mastery",
            rewardLabel = "50 Blue Operation Overdrive Ranger Shards + 210 Morphin Crystals",
            shardRangerId = "overdrive_blue",
            shardAmount = 50,
            morphinCrystals = 210,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.ASTRO_SPACE_SPIRE,
            floor = 25,
            milestoneKey = "tower_astro_space_f25",
            title = "Astro Spire Floor 25: Starlight Slinger Vanguard",
            rewardLabel = "30 In Space Yellow Ranger Shards + 2,500 Coins + 6 Zord Alloys",
            shardRangerId = "in_space_yellow",
            shardAmount = 30,
            coins = 2500,
            xazordAlloys = 6,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.ASTRO_SPACE_SPIRE,
            floor = 50,
            milestoneKey = "tower_astro_space_f50",
            title = "Astro Spire Floor 50: Satellite Stunner & Starlight Forge",
            rewardLabel = "50 Large Solar Crystals + 3,800 Coins + 8 Zord Alloys",
            gemColor = GemColor.YELLOW,
            gemTier = GemTier.LARGE,
            gemAmount = 50,
            coins = 3800,
            xazordAlloys = 8,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.ASTRO_SPACE_SPIRE,
            floor = 75,
            milestoneKey = "tower_astro_space_f75",
            title = "Astro Spire Floor 75: Ashley Starlight Reserve",
            rewardLabel = "50 In Space Yellow Ranger Shards + 180 Morphin Crystals",
            shardRangerId = "in_space_yellow",
            shardAmount = 50,
            morphinCrystals = 180,
        ),
        TowerMilestoneDef(
            towerId = BattleTowerId.ASTRO_SPACE_SPIRE,
            floor = 100,
            milestoneKey = "tower_astro_space_f100",
            title = "Astro Spire Floor 100: Cassie Cosmic Constellation Ascension",
            rewardLabel = "50 In Space Pink Ranger Shards + 240 Morphin Crystals",
            shardRangerId = "in_space_pink",
            shardAmount = 50,
            morphinCrystals = 240,
        ),
    )

    fun milestoneFor(towerId: BattleTowerId, floor: Int): TowerMilestoneDef? =
        milestones.find { it.towerId == towerId && it.floor == floor }

    /**
     * Generates a scaled, lore-rich 6v6 encounter for any tower floor.
     * Floor 50 on Expert features Lord Zedd as the final Ranger-combat boss.
     */
    fun buildFloorMission(
        towerId: BattleTowerId,
        floor: Int,
        activeModifierIds: List<String>,
    ): MissionDef {
        val clampedFloor = floor.coerceIn(1, towerId.maxFloor)
        val mods = clampModifiers(activeModifierIds).mapNotNull { modifierById(it) }
        // Strictly additive modifier stacking (no multiplicative compounding)
        val hpMult = (1.0f + mods.sumOf { (it.enemyHpMultiplier - 1f).toDouble() }.toFloat()).coerceAtMost(2.5f)
        val atkMult = (1.0f + mods.sumOf { (it.enemyAtkMultiplier - 1f).toDouble() }.toFloat()).coerceAtMost(2.0f)
        val spdBonus = mods.sumOf { it.enemySpdBonus }

        val diffScale = when (towerId) {
            BattleTowerId.STANDARD -> 0.92f + clampedFloor * 0.018f
            BattleTowerId.ADVANCED -> 1.15f + clampedFloor * 0.025f
            BattleTowerId.EXPERT_LORD_ZEDD -> 1.50f + clampedFloor * 0.045f
            BattleTowerId.GALAXY_STRATOFORCE -> 1.25f + clampedFloor * 0.028f
            BattleTowerId.AQUITAR_RED_SPIRE -> 1.18f + clampedFloor * 0.026f
            BattleTowerId.AQUITAR_BLACK_ABYSS -> 1.20f + clampedFloor * 0.027f
            BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> 1.21f + clampedFloor * 0.027f
            BattleTowerId.ASTRO_SPACE_SPIRE -> 1.28f + clampedFloor * 0.029f
        }

        val isFinalBossFloor = clampedFloor == towerId.maxFloor
        val isMiniBoss = !isFinalBossFloor && clampedFloor % 10 == 0

        val enemies: List<EnemyTemplate> = when {
            towerId == BattleTowerId.EXPERT_LORD_ZEDD && isFinalBossFloor -> listOf(
                EnemyTemplate(
                    id = "lord_zedd",
                    name = "Emperor Lord Zedd",
                    isGiant = false,
                    hp = (3200 * diffScale * hpMult).roundToInt(),
                    atk = (240 * diffScale * atkMult).roundToInt(),
                    def = (135 * diffScale).roundToInt(),
                    spd = 126 + spdBonus,
                    color = RangerCrimson,
                    tier = OpponentTier.BOSS,
                ),
                EnemyTemplate(
                    id = "zedd_tengu_guard_1",
                    name = "Zedd Imperial Tengu",
                    isGiant = false,
                    hp = (1450 * diffScale * hpMult).roundToInt(),
                    atk = (165 * diffScale * atkMult).roundToInt(),
                    def = (88 * diffScale).roundToInt(),
                    spd = 112 + spdBonus,
                    color = ShadowViolet,
                    tier = OpponentTier.MAJOR,
                ),
                EnemyTemplate(
                    id = "zedd_goldar_champion",
                    name = "Royal Knight Goldar",
                    isGiant = false,
                    hp = (1850 * diffScale * hpMult).roundToInt(),
                    atk = (190 * diffScale * atkMult).roundToInt(),
                    def = (110 * diffScale).roundToInt(),
                    spd = 108 + spdBonus,
                    color = MorphinGold,
                    tier = OpponentTier.MAJOR,
                ),
            )
            else -> {
                val basePrefix = when (towerId) {
                    BattleTowerId.STANDARD -> "jungle_"
                    BattleTowerId.ADVANCED -> "zeo_"
                    BattleTowerId.EXPERT_LORD_ZEDD -> "mmpr_"
                    BattleTowerId.GALAXY_STRATOFORCE -> "galaxy_"
                    BattleTowerId.AQUITAR_RED_SPIRE -> "aquitar_red_"
                    BattleTowerId.AQUITAR_BLACK_ABYSS -> "aquitar_black_"
                    BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> "overdrive_"
                    BattleTowerId.ASTRO_SPACE_SPIRE -> "astro_space_"
                }
                val leadName = when {
                    isFinalBossFloor && towerId == BattleTowerId.STANDARD -> "Dai Shi Phantom General"
                    isFinalBossFloor && towerId == BattleTowerId.ADVANCED -> "King Mondo Sovereign"
                    isFinalBossFloor && towerId == BattleTowerId.GALAXY_STRATOFORCE -> "Trakeena Scorpion Sovereign"
                    isFinalBossFloor && towerId == BattleTowerId.AQUITAR_RED_SPIRE -> "Emperor Hydro-Hog Prime"
                    isFinalBossFloor && towerId == BattleTowerId.AQUITAR_BLACK_ABYSS -> "Master Vile Abyssal Overlord"
                    isFinalBossFloor && towerId == BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> "Moltor & Flurious Dual Overlords"
                    isFinalBossFloor && towerId == BattleTowerId.ASTRO_SPACE_SPIRE -> "Astronema & Ecliptor Starlight Apex"
                    isMiniBoss && towerId == BattleTowerId.STANDARD -> "Camille Warden"
                    isMiniBoss && towerId == BattleTowerId.ADVANCED -> "General Klank Mk-X"
                    isMiniBoss && towerId == BattleTowerId.GALAXY_STRATOFORCE -> "Villamax Vanguard"
                    isMiniBoss && towerId == BattleTowerId.AQUITAR_RED_SPIRE -> "Professor Longnose Warden"
                    isMiniBoss && towerId == BattleTowerId.AQUITAR_BLACK_ABYSS -> "Slotsky Trench Commander"
                    isMiniBoss && towerId == BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> "Kamdor Shadow Master"
                    isMiniBoss && towerId == BattleTowerId.ASTRO_SPACE_SPIRE -> "Darkonda Dread Commander"
                    isMiniBoss -> "Rito Revolto Commander"
                    towerId == BattleTowerId.STANDARD -> "Rinshi Sentinel"
                    towerId == BattleTowerId.ADVANCED -> "Cog Enforcer"
                    towerId == BattleTowerId.GALAXY_STRATOFORCE -> "Stingwinger Sentinel"
                    towerId == BattleTowerId.AQUITAR_RED_SPIRE -> "Barbaric Simon Raider"
                    towerId == BattleTowerId.AQUITAR_BLACK_ABYSS -> "Bratboy Trench Vanguard"
                    towerId == BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> "Lava Lizard Sentinel"
                    towerId == BattleTowerId.ASTRO_SPACE_SPIRE -> "Quantron Orbital Raider"
                    else -> "Z-Putty Vanguard"
                }
                val unitCount = when {
                    isFinalBossFloor -> 4
                    isMiniBoss -> 3
                    clampedFloor >= 20 -> 3
                    else -> 2
                }
                (0 until unitCount).map { idx ->
                    val isBossUnit = idx == 0 && (isFinalBossFloor || isMiniBoss)
                    val tier = when {
                        isFinalBossFloor && idx == 0 -> OpponentTier.BOSS
                        isBossUnit || idx == 1 && unitCount >= 3 -> OpponentTier.MAJOR
                        else -> OpponentTier.MINOR
                    }
                    val unitHp = ((if (isBossUnit) 1650 else 660) * diffScale * hpMult).roundToInt()
                    val unitAtk = ((if (isBossUnit) 172 else 95) * diffScale * atkMult).roundToInt()
                    val unitDef = ((if (isBossUnit) 84 else 42) * diffScale).roundToInt()
                    EnemyTemplate(
                        id = "${basePrefix}t_${clampedFloor}_$idx",
                        name = if (idx == 0) leadName else "$leadName Unit ${idx + 1}",
                        isGiant = false,
                        hp = unitHp,
                        atk = unitAtk,
                        def = unitDef,
                        spd = (94 + clampedFloor / 3 + spdBonus).coerceAtMost(165),
                        color = towerId.accentColor,
                        tier = tier,
                    )
                }
            }
        }

        val previewRewards = previewFloorRewards(
            towerId = towerId,
            floor = clampedFloor,
            activeModifierIds = activeModifierIds,
            isFirstClearOfMilestone = false,
            hiddenZordCleared = false,
        )

        val recPowerBase = when (towerId) {
            BattleTowerId.STANDARD -> 520f
            BattleTowerId.ADVANCED -> 640f
            BattleTowerId.EXPERT_LORD_ZEDD -> 780f
            BattleTowerId.GALAXY_STRATOFORCE -> 690f
            BattleTowerId.AQUITAR_RED_SPIRE -> 660f
            BattleTowerId.AQUITAR_BLACK_ABYSS -> 670f
            BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> 675f
            BattleTowerId.ASTRO_SPACE_SPIRE -> 710f
        }
        val recLevel = when (towerId) {
            BattleTowerId.STANDARD -> (6 + clampedFloor * 0.45f).roundToInt()
            BattleTowerId.ADVANCED -> (18 + clampedFloor * 0.60f).roundToInt()
            BattleTowerId.EXPERT_LORD_ZEDD -> (35 + clampedFloor * 1.10f).roundToInt()
            BattleTowerId.GALAXY_STRATOFORCE -> (22 + clampedFloor * 0.65f).roundToInt()
            BattleTowerId.AQUITAR_RED_SPIRE -> (20 + clampedFloor * 0.62f).roundToInt()
            BattleTowerId.AQUITAR_BLACK_ABYSS -> (20 + clampedFloor * 0.62f).roundToInt()
            BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> (20 + clampedFloor * 0.63f).roundToInt()
            BattleTowerId.ASTRO_SPACE_SPIRE -> (24 + clampedFloor * 0.68f).roundToInt()
        }.coerceIn(1, 100)

        return MissionDef(
            id = "tower_${towerId.key}_f$clampedFloor",
            title = "${towerId.title} • Floor $clampedFloor",
            subtitle = if (isFinalBossFloor) "APEX FLOOR $clampedFloor BOSS" else "Floor $clampedFloor / ${towerId.maxFloor}",
            isEvent = true,
            isZordMission = false,
            recommendedPower = (recPowerBase * diffScale).roundToInt(),
            recommendedLevel = recLevel,
            enemies = enemies,
            giantBoss = null,
            rewardCoins = previewRewards.coins,
            rewardCrystals = previewRewards.morphinCrystals,
            rewardKeys = 0,
            rewardPassXp = previewRewards.passXp,
            rewardAlloys = previewRewards.xazordAlloys,
            rewardShardTargetId = towerId.featuredRangerId ?: "mmpr_red",
            rewardShardAmount = previewRewards.featuredShardAmount,
            rewardGemColor = previewRewards.gemColor,
            rewardGemTier = previewRewards.gemTier,
            rewardGemAmount = previewRewards.gemAmount,
            rewardCores = previewRewards.upgradeCores,
        )
    }

    /**
     * Builds the Hidden 2nd-Stage Zord Boss encountered after Lord Zedd on Expert Floor 50
     * ONLY when all 3 modifiers were active at run start and victory.
     */
    fun buildExpertHiddenZordBoss(activeModifierIds: List<String>): EnemyTemplate {
        val mods = clampModifiers(activeModifierIds).mapNotNull { modifierById(it) }
        val hpMult = (1.0f + mods.sumOf { (it.enemyHpMultiplier - 1f).toDouble() }.toFloat()).coerceAtMost(2.5f)
        val atkMult = (1.0f + mods.sumOf { (it.enemyAtkMultiplier - 1f).toDouble() }.toFloat()).coerceAtMost(2.0f)
        return EnemyTemplate(
            id = EXPERT_HIDDEN_ZORD_BOSS_ID,
            name = EXPERT_HIDDEN_ZORD_BOSS_NAME,
            isGiant = true,
            hp = (7800 * hpMult).roundToInt(),
            atk = (480 * atkMult).roundToInt(),
            def = 240,
            spd = 118,
            color = RangerCrimson,
            tier = OpponentTier.GIANT_BOSS,
        )
    }

    /**
     * Computes floor rewards clearly separating one-time first-clear payouts from repeat-clear yields.
     */
    fun previewFloorRewards(
        towerId: BattleTowerId,
        floor: Int,
        activeModifierIds: List<String>,
        isFirstClearOfMilestone: Boolean,
        hiddenZordCleared: Boolean,
    ): TowerFloorRewards {
        val clamped = floor.coerceIn(1, towerId.maxFloor)
        val modMult = rewardMultiplierForModifiers(activeModifierIds)
        val isBossFloor = clamped % 10 == 0 || clamped == towerId.maxFloor

        val baseCoins = ((140 + clamped * 16) * (if (towerId == BattleTowerId.EXPERT_LORD_ZEDD) 1.55f else 1.0f) * modMult).roundToInt()
        val basePassXp = (20 + clamped / 4 + if (isBossFloor) 16 else 0)
        val baseCores = if (isBossFloor) 3 else if (clamped % 5 == 0) 2 else 1

        var coins = baseCoins
        var morphinCrystals = if (isBossFloor) 18 else 6
        var alloys = if (isBossFloor) 2 else 1
        var matX = if (clamped % 2 == 0) 1 else 0
        var matY = if (clamped % 3 == 0) 1 else 0
        var matZ = if (towerId == BattleTowerId.EXPERT_LORD_ZEDD && clamped >= 20 && clamped % 4 == 0) 1 else 0
        var gemColor: GemColor? = when (towerId) {
            BattleTowerId.STANDARD -> if (clamped % 5 == 0) GemColor.BLACK else null
            BattleTowerId.ADVANCED -> if (clamped % 5 == 0) GemColor.GOLD else null
            BattleTowerId.EXPERT_LORD_ZEDD -> GemColor.entries[clamped % GemColor.entries.size]
            BattleTowerId.GALAXY_STRATOFORCE -> if (clamped % 5 == 0) GemColor.RED else null
            BattleTowerId.AQUITAR_RED_SPIRE -> if (clamped % 5 == 0) GemColor.RED else null
            BattleTowerId.AQUITAR_BLACK_ABYSS -> if (clamped % 5 == 0) GemColor.BLACK else null
            BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> if (clamped % 5 == 0) GemColor.BLUE else null
            BattleTowerId.ASTRO_SPACE_SPIRE -> when {
                clamped % 10 == 0 -> GemColor.RED
                clamped % 5 == 0 -> GemColor.YELLOW
                else -> null
            }
        }
        var gemTier: GemTier? = when (towerId) {
            BattleTowerId.STANDARD -> if (clamped >= 60) GemTier.MEDIUM else GemTier.SMALL
            BattleTowerId.ADVANCED -> if (clamped >= 50) GemTier.LARGE else GemTier.MEDIUM
            BattleTowerId.EXPERT_LORD_ZEDD -> when {
                clamped == 50 -> GemTier.SUPER_CHARGED
                clamped >= 30 -> GemTier.LARGE
                else -> GemTier.MEDIUM
            }
            BattleTowerId.GALAXY_STRATOFORCE -> if (clamped >= 50) GemTier.LARGE else GemTier.MEDIUM
            BattleTowerId.AQUITAR_RED_SPIRE -> if (clamped >= 50) GemTier.LARGE else GemTier.MEDIUM
            BattleTowerId.AQUITAR_BLACK_ABYSS -> if (clamped >= 50) GemTier.LARGE else GemTier.MEDIUM
            BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> if (clamped >= 50) GemTier.LARGE else GemTier.MEDIUM
            BattleTowerId.ASTRO_SPACE_SPIRE -> if (clamped >= 50) GemTier.LARGE else GemTier.MEDIUM
        }
        var gemAmount = when (towerId) {
            BattleTowerId.EXPERT_LORD_ZEDD -> if (clamped == 50) 4 else 2
            else -> if (gemColor != null) 2 else 0
        }

        // Expert repeat-clear guarantees Medium+ Ranger Crystals + X/Y/Z/X-A Zord Materials
        if (towerId == BattleTowerId.EXPERT_LORD_ZEDD && clamped == 50) {
            matX += 2
            matY += 2
            matZ += 2
            alloys += 4
            morphinCrystals = 45
            coins += 800
        }

        var shardRangerId: String? = null
        var shardAmount = 0
        var gridCreds = 0
        var cosmeticId: String? = null
        val summaryParts = mutableListOf<String>()

        if (isFirstClearOfMilestone) {
            milestoneFor(towerId, clamped)?.let { m ->
                coins += m.coins
                morphinCrystals += m.morphinCrystals
                gridCreds += m.gridCreds
                matX += m.materialX
                matY += m.materialY
                matZ += m.materialZ
                alloys += m.xazordAlloys
                if (m.gemColor != null && m.gemAmount > 0) {
                    gemColor = m.gemColor
                    gemTier = m.gemTier
                    gemAmount = m.gemAmount
                }
                if (m.shardRangerId != null && m.shardAmount > 0) {
                    shardRangerId = m.shardRangerId
                    shardAmount = m.shardAmount
                }
                summaryParts += "FIRST CLEAR: ${m.title}"
            }
        } else if (towerId == BattleTowerId.EXPERT_LORD_ZEDD && clamped == 50) {
            summaryParts += "Repeat Expert Clear: Medium+ Color Crystals & X/Y/Z/Zord Alloy Materials"
        }

        if (hiddenZordCleared && towerId == BattleTowerId.EXPERT_LORD_ZEDD && clamped == 50) {
            morphinCrystals += 150
            gridCreds += 100
            matZ += 4
            alloys += 6
            cosmeticId = EXPERT_HIDDEN_ZORD_REWARD_COSMETIC
            summaryParts += "Hidden Zord Victory: Serpentera Eclipse Plate + Bonus Zord Z Alloys"
        }

        return TowerFloorRewards(
            coins = coins,
            morphinCrystals = morphinCrystals,
            passXp = basePassXp,
            upgradeCores = baseCores,
            xazordAlloys = alloys,
            materialX = matX,
            materialY = matY,
            materialZ = matZ,
            gemColor = gemColor,
            gemTier = gemTier,
            gemAmount = gemAmount,
            featuredShardRangerId = shardRangerId,
            featuredShardAmount = shardAmount,
            isFirstClearBonus = isFirstClearOfMilestone,
            unlockedCosmeticId = cosmeticId,
            specialSummary = summaryParts.joinToString(" • "),
            gridCreds = gridCreds,
        )
    }

    /**
     * Authoritative Score Calculation per Tower & Modifier Multiplier.
     */
    fun computeBattleTowerScore(profile: PlayerProfile): Long {
        val std = snapshotFor(profile, BattleTowerId.STANDARD)
        val adv = snapshotFor(profile, BattleTowerId.ADVANCED)
        val exp = snapshotFor(profile, BattleTowerId.EXPERT_LORD_ZEDD)
        val gal = snapshotFor(profile, BattleTowerId.GALAXY_STRATOFORCE)
        val aqRed = snapshotFor(profile, BattleTowerId.AQUITAR_RED_SPIRE)
        val aqBlk = snapshotFor(profile, BattleTowerId.AQUITAR_BLACK_ABYSS)
        val overdrive = snapshotFor(profile, BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE)
        val astro = snapshotFor(profile, BattleTowerId.ASTRO_SPACE_SPIRE)
        return std.highestFloor * 100L +
            adv.highestFloor * 140L +
            exp.highestFloor * 260L +
            gal.highestFloor * 160L +
            aqRed.highestFloor * 150L +
            aqBlk.highestFloor * 150L +
            overdrive.highestFloor * 160L +
            astro.highestFloor * 170L +
            (std.clearCount + adv.clearCount + gal.clearCount + aqRed.clearCount + aqBlk.clearCount + overdrive.clearCount + astro.clearCount) * 600L +
            exp.clearCount * 1500L +
            (profile.combatStats["tower_hidden_zord_clears"] ?: 0L) * 2000L
    }
}
