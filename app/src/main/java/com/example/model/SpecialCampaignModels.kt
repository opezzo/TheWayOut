package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson

/**
 * Guarantees that completing a Character Event Campaign unlocks the featured Ranger
 * strictly at Base Rank with zero pre-applied upgrades (Lv. 1, 1★, Prestige 0, 0 bonus shards).
 */
data class BaseCharacterUnlockSpec(
    val level: Long = 1L,
    val stars: Long = 1L,
    val startingShards: Long = 0L,
)

/**
 * Reusable blueprint for Character Unlock Event Campaigns hosted in the dedicated Events tab.
 * Every campaign added to [SpecialCampaignCatalog.eventCampaigns] renders with its custom banner,
 * sequential trial stages, star milestone chests, and base-character unlock on final stage clear.
 */
data class CharacterEventCampaignDef(
    val id: String,
    val featuredRangerId: String,
    val eventBadge: String,
    @DrawableRes val bannerRes: Int,
    val accentColor: Color,
    val chapter: CampaignChapterDef,
    val finalUnlockMissionId: String,
    val baseUnlockSpec: BaseCharacterUnlockSpec = BaseCharacterUnlockSpec(),
    val unlockSummary: String,
)

data class BaseZordUnlockSpec(
    val level: Long = 1L,
    val stars: Long = 1L,
    val prestigeLevel: Long = 0L,
    val reactorTier: Long = 1L,
    val chassisTier: Long = 1L,
    val startingShards: Long = 0L,
)

/**
 * Reusable blueprint for Zord Unlock Event Campaigns hosted in the Events tab.
 * - [chapter] contains the sequential progression stages culminating in [finalUnlockMissionId],
 *   which directly unlocks [featuredZordId] at Base Rank (Lv.1 • 1★ • Prestige 0) with NO shard gate.
 * - [shardFarmMission] is a repeatable stage unlocked once [finalUnlockMissionId] is cleared,
 *   awarding [shardFarmRewardAmount] Zord-specific shards per victory for 5-Star & Prestige upgrades.
 */
data class ZordEventCampaignDef(
    val id: String,
    val featuredZordId: String,
    val eventBadge: String,
    @DrawableRes val bannerRes: Int,
    val accentColor: Color,
    val chapter: CampaignChapterDef,
    val finalUnlockMissionId: String,
    val shardFarmMission: CampaignMissionDef,
    val shardFarmRewardAmount: Int,
    val baseUnlockSpec: BaseZordUnlockSpec = BaseZordUnlockSpec(),
    val unlockSummary: String,
    val requiresActCompletionId: String? = null,
    val isPermanentPostActEvent: Boolean = false,
) {
    val title: String get() = chapter.title
    val subtitle: String get() = chapter.synopsis
    val loreBrief: String get() = unlockSummary
    val featuredZordName: String get() = GameCatalog.getZord(featuredZordId)?.name ?: "White Falconzord"
    val featuredSeason: RangerSeason get() = GameCatalog.getZord(featuredZordId)?.season ?: RangerSeason.MMPR
    val stages: List<CampaignMissionDef> get() = chapter.missions
    val starChests: List<ChapterStarChestDef> get() = chapter.starChests
    val postEventShardFarmStage: MissionDef get() = shardFarmMission.toMissionDef()
    val shardFarmPerWin: Int get() = shardFarmRewardAmount
}

/**
 * Registry of all Character & Zord Unlock Event Campaigns hosted inside the Events tab.
 * Completing the final stage of an event campaign unlocks the featured Ranger or Zord at base stats
 * (Lv. 1 • 1★) without upgrades.
 */
object SpecialCampaignCatalog {

    const val FEATURED_RANGER_ID = "in_space_silver"
    const val CAMPAIGN_ID = "sp_in_space_silver"
    const val FINAL_UNLOCK_MISSION_ID = "special_in_space_silver_m3"

    // Legacy ID preserved strictly for backward-compatible mission lookup on older saves.
    const val LEGACY_SPACE_BLUE_CAMPAIGN_ID = "sp_in_space_blue"

    const val NINJOR_RANGER_ID = "mmpr_ninjor"
    const val NINJOR_CAMPAIGN_ID = "sp_ninjor"
    const val NINJOR_FINAL_MISSION_ID = "special_ninjor_m3"

    const val MMPR_PINK_RANGER_ID = "mmpr_pink"
    const val MMPR_PINK_CAMPAIGN_ID = "sp_mmpr_pink"
    const val MMPR_PINK_FINAL_MISSION_ID = "special_mmpr_pink_m3"

    const val AURIC_RANGER_ID = "zeo_auric"
    const val AURIC_CAMPAIGN_ID = "sp_zeo_auric"
    const val AURIC_FINAL_MISSION_ID = "special_zeo_auric_m3"

    const val MAGNA_DEFENDER_RANGER_ID = AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID
    const val MAGNA_DEFENDER_CAMPAIGN_ID = "sp_magna_defender"
    const val MAGNA_DEFENDER_FINAL_MISSION_ID = "special_magna_defender_m6"
    const val TOROZORD_ID = AuricConquerorRules.TOROZORD_ID

    const val WHITE_FALCON_ZORD_ID = "zord_white_falcon"
    const val WHITE_FALCON_CAMPAIGN_ID = "sp_zord_white_falcon"
    const val WHITE_FALCON_FINAL_MISSION_ID = "special_white_falcon_m3"
    const val WHITE_FALCON_SHARD_FARM_MISSION_ID = "special_white_falcon_shard_farm"

    const val RED_DRAGON_ZORD_ID = EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID
    const val RED_DRAGON_CAMPAIGN_ID = EarthPrimeCampaignCatalog.RED_DRAGON_EVENT_ID
    const val RED_DRAGON_FINAL_MISSION_ID = "special_red_dragon_m3"
    const val RED_DRAGON_SHARD_FARM_MISSION_ID = "special_red_dragon_shard_farm"

    const val CONDOR_GALACTAZORD_ID = "zord_condor_galactazord"
    const val CONDOR_GALACTAZORD_CAMPAIGN_ID = "special_condor_galactazord_event"
    const val CONDOR_GALACTAZORD_FINAL_MISSION_ID = "special_condor_galactazord_m3"
    const val CONDOR_GALACTAZORD_SHARD_FARM_MISSION_ID = "special_condor_galactazord_shard_farm"

    const val DRAGONZORD_ID = "zord_dragonzord"
    const val DRAGONZORD_CAMPAIGN_ID = "special_dragonzord_event"
    const val DRAGONZORD_FINAL_MISSION_ID = "special_dragonzord_m3"
    const val DRAGONZORD_SHARD_FARM_MISSION_ID = "special_dragonzord_shard_farm"

    const val MEGA_WINGER_ID = "zord_mega_winger"
    const val MEGA_WINGER_CAMPAIGN_ID = "special_mega_winger_event"
    const val MEGA_WINGER_FINAL_MISSION_ID = "special_mega_winger_m3"
    const val MEGA_WINGER_SHARD_FARM_MISSION_ID = "special_mega_winger_shard_farm"

    val inSpaceSilverCampaign: CampaignChapterDef = CampaignChapterDef(
        id = CAMPAIGN_ID,
        chapterNumber = 0,
        title = "KO-35 Cryo Vault: Silver Ranger Awakening",
        eraLabel = "IN SPACE • CHARACTER EVENT",
        villainFaction = "Astronema's Dark Fortress",
        synopsis = "Zhane's cryo-pod aboard the Astro Megaship is surging back to life just as Astronema dispatches Psycho Silver Replicants to seize his Digimorpher! Break the Dark Fortress siege and defeat Psycho Silver in Stage SV-3 to unlock base In Space Silver Ranger (Lv. 1 • 1★ • No Upgrades).",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = CyberCyan,
        missions = listOf(
            CampaignMissionDef(
                id = "special_in_space_silver_m1",
                chapterId = CAMPAIGN_ID,
                missionCode = "SV-1",
                missionIndex = 0,
                title = "Cryo-Bay Orbital Breach",
                subtitle = "Intercept Astronema's Quantron boarding squad and Craterite Swarm outside the Cryo Vault.",
                recommendedPower = 510,
                recommendedLevel = 6,
                customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
                opponents = listOf(
                    CampaignOpponentDef(
                        id = "sp_quantron_a",
                        name = "Quantron Raider",
                        tier = OpponentTier.MINOR,
                        faction = "Dark Fortress",
                        hp = 510,
                        atk = 78,
                        def = 38,
                        spd = 86,
                        color = Color(0xFF6B7280),
                    ),
                    CampaignOpponentDef(
                        id = "sp_quantron_b",
                        name = "Quantron Striker",
                        tier = OpponentTier.MINOR,
                        faction = "Dark Fortress",
                        hp = 530,
                        atk = 82,
                        def = 38,
                        spd = 90,
                        color = Color(0xFF4B5563),
                    ),
                    CampaignOpponentDef(
                        id = "sp_craterite_swarm",
                        name = "Craterite Swarm",
                        tier = OpponentTier.MAJOR,
                        faction = "Dark Fortress",
                        hp = 800,
                        atk = 106,
                        def = 52,
                        spd = 94,
                        color = Color(0xFF6366F1),
                    ),
                ),
                rewardCoins = 270,
                rewardCrystals = 35,
                rewardKeys = 1,
                rewardPassXp = 85,
                rewardAlloys = 2,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 210,
                firstThreeStarCrystals = 25,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_in_space_silver_m2",
                chapterId = CAMPAIGN_ID,
                missionCode = "SV-2",
                missionIndex = 1,
                title = "Galactic Rover Intercept",
                subtitle = "Clash with Darkonda and Ecliptor (Special Archetype Shift Boss) across the KO-35 hangar deck.",
                recommendedPower = 670,
                recommendedLevel = 12,
                customBackdropResId = R.drawable.img_bg_cutscene_megaship_bridge,
                opponents = listOf(
                    CampaignOpponentDef(
                        id = "sp_quantron_guard",
                        name = "Quantron Vanguard",
                        tier = OpponentTier.MINOR,
                        faction = "Dark Fortress",
                        hp = 620,
                        atk = 94,
                        def = 46,
                        spd = 94,
                        color = Color(0xFF64748B),
                    ),
                    CampaignOpponentDef(
                        id = "sp_major_darkonda",
                        name = "Darkonda",
                        tier = OpponentTier.MAJOR,
                        faction = "Dark Fortress",
                        hp = 940,
                        atk = 124,
                        def = 62,
                        spd = 102,
                        color = Color(0xFF9333EA),
                    ),
                    CampaignOpponentDef(
                        id = "sp_major_ecliptor",
                        name = "Ecliptor",
                        tier = OpponentTier.BOSS,
                        faction = "Dark Fortress",
                        hp = 1120,
                        atk = 136,
                        def = 70,
                        spd = 106,
                        color = Color(0xFF10B981),
                    ),
                ),
                rewardCoins = 370,
                rewardCrystals = 45,
                rewardKeys = 1,
                rewardPassXp = 115,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 270,
                firstThreeStarCrystals = 35,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = FINAL_UNLOCK_MISSION_ID,
                chapterId = CAMPAIGN_ID,
                missionCode = "SV-3",
                missionIndex = 2,
                title = "Psycho Silver Showdown",
                subtitle = "Defeat Astronema & Psycho Silver Replicant (Multi-Phase Boss), then crush the Silver Fortress Titan to unlock base In Space Silver!",
                recommendedPower = 840,
                recommendedLevel = 18,
                customBackdropResId = R.drawable.img_terra_venture_exterior,
                opponents = listOf(
                    CampaignOpponentDef(
                        id = "sp_quantron_elite",
                        name = "Quantron Sentinel",
                        tier = OpponentTier.MINOR,
                        faction = "Dark Fortress",
                        hp = 650,
                        atk = 98,
                        def = 50,
                        spd = 98,
                        color = Color(0xFF475569),
                    ),
                    CampaignOpponentDef(
                        id = "sp_major_astronema",
                        name = "Astronema",
                        tier = OpponentTier.MAJOR,
                        faction = "Dark Fortress",
                        hp = 1100,
                        atk = 140,
                        def = 68,
                        spd = 110,
                        color = Color(0xFFEC4899),
                    ),
                    CampaignOpponentDef(
                        id = "sp_boss_psycho_silver",
                        name = "Psycho Silver Replicant",
                        tier = OpponentTier.BOSS,
                        faction = "Psycho Rangers",
                        hp = 1480,
                        atk = 162,
                        def = 82,
                        spd = 116,
                        color = Color(0xFFE2E8F0),
                    ),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "sp_giant_psycho_silver",
                    name = "Psycho Silver Mega-Construct",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Psycho Rangers",
                    hp = 2720,
                    atk = 234,
                    def = 124,
                    spd = 98,
                    color = CyberCyan,
                ),
                rewardCoins = 520,
                rewardCrystals = 65,
                rewardKeys = 2,
                rewardPassXp = 155,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 380,
                firstThreeStarCrystals = 50,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef(
                id = "chest_sp_in_space_silver_3",
                chapterId = CAMPAIGN_ID,
                requiredStars = 3,
                title = "Digimorpher Cache",
                powerCoins = 420,
                morphinCrystals = 45,
                supplyKeys = 1,
                zordAlloys = 2,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_in_space_silver_6",
                chapterId = CAMPAIGN_ID,
                requiredStars = 6,
                title = "Galactic Rover Supply",
                powerCoins = 700,
                morphinCrystals = 80,
                supplyKeys = 2,
                zordAlloys = 3,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_in_space_silver_9",
                chapterId = CAMPAIGN_ID,
                requiredStars = 9,
                title = "KO-35 Silver Vault",
                powerCoins = 1150,
                morphinCrystals = 140,
                supplyKeys = 3,
                zordAlloys = 5,
                shardTargetId = "",
                shardAmount = 0,
            ),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val inSpaceSilverEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = CAMPAIGN_ID,
        featuredRangerId = FEATURED_RANGER_ID,
        eventBadge = "CHARACTER EVENT • IN SPACE SILVER",
        bannerRes = R.drawable.img_event_banner_in_space_silver,
        accentColor = CyberCyan,
        chapter = inSpaceSilverCampaign,
        finalUnlockMissionId = FINAL_UNLOCK_MISSION_ID,
        baseUnlockSpec = BaseCharacterUnlockSpec(
            level = 1L,
            stars = 1L,
            startingShards = 0L,
        ),
        unlockSummary = "Complete Stage SV-3 to unlock In Space Silver Ranger at Base Rank (Lv. 1 • 1★ — No Upgrades). Event Exclusive — Not in Loot Pods.",
    )

    val ninjorCampaign: CampaignChapterDef = CampaignChapterDef(
        id = NINJOR_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Temple of Power: Ninjor's Trial",
        eraLabel = "MIGHTY MORPHIN • CHARACTER EVENT",
        villainFaction = "Rito Revolto's Tenga Legion",
        synopsis = "Ascend the Desert of Despair to awaken Ninjor at the ancient Temple of Power! Outmaneuver Rito Revolto's Tenga Warriors across 6-unit tactical grids and defeat Master Vile's Battle Construct in Stage NJ-3 to unlock base Ninjor (Lv. 1 • 1★ • No Upgrades).",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = MorphinGold,
        missions = listOf(
            CampaignMissionDef(
                id = "special_ninjor_m1",
                chapterId = NINJOR_CAMPAIGN_ID,
                missionCode = "NJ-1",
                missionIndex = 0,
                title = "Desert of Despair Ambush",
                subtitle = "Break through a 4-unit Tenga Warrior scouting formation guarding the Temple approach.",
                recommendedPower = 520,
                recommendedLevel = 6,
                customBackdropResId = R.drawable.img_expedition_bg_desert_foundry,
                opponents = listOf(
                    CampaignOpponentDef("nj_tenga_a", "Tenga Claw", OpponentTier.MINOR, "Tenga Legion", 480, 74, 34, 88, Color(0xFF4C1D95)),
                    CampaignOpponentDef("nj_tenga_b", "Tenga Talon", OpponentTier.MINOR, "Tenga Legion", 500, 78, 36, 90, Color(0xFF5B21B6)),
                    CampaignOpponentDef("nj_tenga_c", "Tenga Wing", OpponentTier.MINOR, "Tenga Legion", 460, 82, 30, 96, Color(0xFF6D28D9)),
                    CampaignOpponentDef("nj_tenga_d", "Tenga Striker", OpponentTier.MAJOR, "Tenga Legion", 720, 98, 46, 94, Color(0xFF7C3AED)),
                ),
                rewardCoins = 280,
                rewardCrystals = 35,
                rewardKeys = 1,
                rewardPassXp = 90,
                rewardAlloys = 2,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 220,
                firstThreeStarCrystals = 25,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_ninjor_m2",
                chapterId = NINJOR_CAMPAIGN_ID,
                missionCode = "NJ-2",
                missionIndex = 1,
                title = "Rito Revolto's Siege",
                subtitle = "Defeat Rito Revolto, Goldar, and a 5-unit ambush before they breach the Temple gates.",
                recommendedPower = 690,
                recommendedLevel = 13,
                customBackdropResId = R.drawable.img_expedition_bg_mountain_canyon,
                opponents = listOf(
                    CampaignOpponentDef("nj_tenga_guard_1", "Tenga Bulwark", OpponentTier.MINOR, "Tenga Legion", 580, 88, 44, 90, Color(0xFF5B21B6)),
                    CampaignOpponentDef("nj_major_goldar", "Goldar", OpponentTier.MAJOR, "Moon Palace", 960, 124, 62, 98, MorphinGold),
                    CampaignOpponentDef("nj_tenga_guard_2", "Tenga Guard", OpponentTier.MINOR, "Tenga Legion", 580, 88, 44, 92, Color(0xFF4C1D95)),
                    CampaignOpponentDef("nj_major_rito", "Rito Revolto", OpponentTier.MAJOR, "Moon Palace", 1040, 134, 64, 102, Color(0xFFE5E7EB)),
                    CampaignOpponentDef("nj_tenga_sniper", "Tenga Shadow", OpponentTier.MINOR, "Tenga Legion", 520, 104, 38, 106, Color(0xFF9333EA)),
                ),
                rewardCoins = 380,
                rewardCrystals = 45,
                rewardKeys = 1,
                rewardPassXp = 115,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 280,
                firstThreeStarCrystals = 35,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = NINJOR_FINAL_MISSION_ID,
                chapterId = NINJOR_CAMPAIGN_ID,
                missionCode = "NJ-3",
                missionIndex = 2,
                title = "Trial of the Temple Guardian",
                subtitle = "Clear Master Vile's full 6-unit Dark Vanguard & Giant Rito Colossus to unlock base Ninjor!",
                recommendedPower = 880,
                recommendedLevel = 19,
                customBackdropResId = R.drawable.img_expedition_bg_mountain_canyon,
                opponents = listOf(
                    CampaignOpponentDef("nj_vanguard_a", "Tenga Sentinel A", OpponentTier.MINOR, "Tenga Legion", 600, 96, 48, 94, Color(0xFF5B21B6)),
                    CampaignOpponentDef("nj_boss_vile", "Master Vile", OpponentTier.BOSS, "Dark Temple", 1460, 162, 82, 110, RangerCrimson),
                    CampaignOpponentDef("nj_vanguard_b", "Tenga Sentinel B", OpponentTier.MINOR, "Tenga Legion", 600, 96, 48, 96, Color(0xFF5B21B6)),
                    CampaignOpponentDef("nj_elite_rito", "Rito Revolto", OpponentTier.MAJOR, "Moon Palace", 980, 136, 58, 104, Color(0xFFE5E7EB)),
                    CampaignOpponentDef("nj_elite_finster", "Shadow Sculptor", OpponentTier.MAJOR, "Moon Palace", 860, 128, 52, 106, CyberCyan),
                    CampaignOpponentDef("nj_elite_tenga", "Tenga Warlord", OpponentTier.MAJOR, "Tenga Legion", 900, 132, 54, 108, Color(0xFF7C3AED)),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "nj_giant_rito",
                    name = "Giant Rito & Tenga Colossus",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Moon Palace",
                    hp = 2750,
                    atk = 236,
                    def = 124,
                    spd = 96,
                    color = MorphinGold,
                ),
                rewardCoins = 520,
                rewardCrystals = 65,
                rewardKeys = 2,
                rewardPassXp = 155,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 380,
                firstThreeStarCrystals = 50,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef(
                id = "chest_sp_ninjor_3",
                chapterId = NINJOR_CAMPAIGN_ID,
                requiredStars = 3,
                title = "Temple Scroll Cache",
                powerCoins = 420,
                morphinCrystals = 45,
                supplyKeys = 1,
                zordAlloys = 2,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_ninjor_6",
                chapterId = NINJOR_CAMPAIGN_ID,
                requiredStars = 6,
                title = "Ninja Coin Reliquary",
                powerCoins = 700,
                morphinCrystals = 80,
                supplyKeys = 2,
                zordAlloys = 3,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_ninjor_9",
                chapterId = NINJOR_CAMPAIGN_ID,
                requiredStars = 9,
                title = "Guardian of Power Vault",
                powerCoins = 1150,
                morphinCrystals = 140,
                supplyKeys = 3,
                zordAlloys = 5,
                shardTargetId = "",
                shardAmount = 0,
            ),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val ninjorEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = NINJOR_CAMPAIGN_ID,
        featuredRangerId = NINJOR_RANGER_ID,
        eventBadge = "CHARACTER EVENT • TEMPLE OF POWER",
        bannerRes = R.drawable.img_event_banner_ninjor,
        accentColor = MorphinGold,
        chapter = ninjorCampaign,
        finalUnlockMissionId = NINJOR_FINAL_MISSION_ID,
        baseUnlockSpec = BaseCharacterUnlockSpec(
            level = 1L,
            stars = 1L,
            startingShards = 0L,
        ),
        unlockSummary = "Complete Stage NJ-3 to unlock Ninjor (4 Melee + 1 Ranged Combo) at Base Rank (Lv. 1 • 1★ — No Upgrades).",
    )

    val mmprPinkCampaign: CampaignChapterDef = CampaignChapterDef(
        id = MMPR_PINK_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Angel Grove Sky Defense: Pterodactyl Arrow",
        eraLabel = "MIGHTY MORPHIN • CHARACTER EVENT",
        villainFaction = "Rita & Zedd's Sky Armada",
        synopsis = "Lord Zedd's aerial ambush has pinned down Angel Grove! Guide Kimberly Ann Hart through the storm clouds, shatter Goldar's sky blockade, and defeat Lord Zedd's Terror Blossom in Stage PK-3 to unlock base Pink Pterodactyl Ranger (Lv. 1 • 1★ • No Upgrades).",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = Color(0xFFEC4899),
        missions = listOf(
            CampaignMissionDef(
                id = "special_mmpr_pink_m1",
                chapterId = MMPR_PINK_CAMPAIGN_ID,
                missionCode = "PK-1",
                missionIndex = 0,
                title = "Youth Center Rooftop Ambush",
                subtitle = "Repel Z-Putty Patrollers and Tengu sky-raiders descending on Angel Grove.",
                recommendedPower = 490,
                recommendedLevel = 5,
                customBackdropResId = R.drawable.img_pixel_arena_cityscape,
                opponents = listOf(
                    CampaignOpponentDef("pk_putty_a", "Z-Putty Vanguard", OpponentTier.MINOR, "Moon Palace", 490, 75, 35, 88, Color(0xFF94A3B8)),
                    CampaignOpponentDef("pk_tengu_a", "Tengu Sky Raider", OpponentTier.MINOR, "Moon Palace", 500, 80, 36, 94, Color(0xFF7C3AED)),
                    CampaignOpponentDef("pk_snizzard", "Snizzard Archer", OpponentTier.MAJOR, "Moon Palace", 760, 102, 48, 96, Color(0xFF10B981)),
                ),
                rewardCoins = 270,
                rewardCrystals = 35,
                rewardKeys = 1,
                rewardPassXp = 85,
                rewardAlloys = 2,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 210,
                firstThreeStarCrystals = 25,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_mmpr_pink_m2",
                chapterId = MMPR_PINK_CAMPAIGN_ID,
                missionCode = "PK-2",
                missionIndex = 1,
                title = "Volcanic Canyon Intercept",
                subtitle = "Break through Scorpina and Goldar's aerial formation guarding the Power Bow shrine.",
                recommendedPower = 650,
                recommendedLevel = 11,
                customBackdropResId = R.drawable.img_expedition_bg_mountain_canyon,
                opponents = listOf(
                    CampaignOpponentDef("pk_tengu_guard", "Tengu dive-bomber", OpponentTier.MINOR, "Moon Palace", 600, 90, 44, 96, Color(0xFF6D28D9)),
                    CampaignOpponentDef("pk_scorpina", "Scorpina", OpponentTier.MAJOR, "Moon Palace", 940, 122, 60, 104, Color(0xFFF59E0B)),
                    CampaignOpponentDef("pk_goldar", "Goldar", OpponentTier.BOSS, "Moon Palace", 1120, 134, 68, 102, MorphinGold),
                ),
                rewardCoins = 370,
                rewardCrystals = 45,
                rewardKeys = 1,
                rewardPassXp = 115,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 270,
                firstThreeStarCrystals = 35,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = MMPR_PINK_FINAL_MISSION_ID,
                chapterId = MMPR_PINK_CAMPAIGN_ID,
                missionCode = "PK-3",
                missionIndex = 2,
                title = "Pterodactyl Power Bow Trial",
                subtitle = "Defeat Lord Zedd and the Giant Terror Blossom Colossus to unlock base Pink Pterodactyl Ranger!",
                recommendedPower = 820,
                recommendedLevel = 17,
                customBackdropResId = R.drawable.img_bg_act3_upper_atmosphere,
                opponents = listOf(
                    CampaignOpponentDef("pk_tengu_elite", "Tengu Royal Guard", OpponentTier.MINOR, "Moon Palace", 640, 96, 48, 98, Color(0xFF7C3AED)),
                    CampaignOpponentDef("pk_terror_blossom", "Terror Blossom", OpponentTier.MAJOR, "Moon Palace", 1060, 136, 66, 106, Color(0xFFEC4899)),
                    CampaignOpponentDef("pk_boss_zedd", "Lord Zedd", OpponentTier.BOSS, "Moon Palace", 1450, 158, 80, 112, RangerCrimson),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "pk_giant_blossom",
                    name = "Giant Terror Blossom Titan",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Moon Palace",
                    hp = 2680,
                    atk = 230,
                    def = 122,
                    spd = 96,
                    color = Color(0xFFEC4899),
                ),
                rewardCoins = 520,
                rewardCrystals = 65,
                rewardKeys = 2,
                rewardPassXp = 155,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 380,
                firstThreeStarCrystals = 50,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef(
                id = "chest_sp_mmpr_pink_3",
                chapterId = MMPR_PINK_CAMPAIGN_ID,
                requiredStars = 3,
                title = "Pterodactyl Coin Cache",
                powerCoins = 420,
                morphinCrystals = 45,
                supplyKeys = 1,
                zordAlloys = 2,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_mmpr_pink_6",
                chapterId = MMPR_PINK_CAMPAIGN_ID,
                requiredStars = 6,
                title = "Power Bow Quiver Supply",
                powerCoins = 700,
                morphinCrystals = 80,
                supplyKeys = 2,
                zordAlloys = 3,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_mmpr_pink_9",
                chapterId = MMPR_PINK_CAMPAIGN_ID,
                requiredStars = 9,
                title = "Angel Grove Pink Reliquary",
                powerCoins = 1150,
                morphinCrystals = 140,
                supplyKeys = 3,
                zordAlloys = 5,
                shardTargetId = "",
                shardAmount = 0,
            ),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val mmprPinkEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = MMPR_PINK_CAMPAIGN_ID,
        featuredRangerId = MMPR_PINK_RANGER_ID,
        eventBadge = "CHARACTER EVENT • MMPR PINK RANGER",
        bannerRes = R.drawable.img_event_banner_mmpr_pink,
        accentColor = Color(0xFFEC4899),
        chapter = mmprPinkCampaign,
        finalUnlockMissionId = MMPR_PINK_FINAL_MISSION_ID,
        baseUnlockSpec = BaseCharacterUnlockSpec(
            level = 1L,
            stars = 1L,
            startingShards = 0L,
        ),
        unlockSummary = "Complete Stage PK-3 to unlock Pink Pterodactyl Ranger (Kimberly) at Base Rank (Lv. 1 • 1★ — No Upgrades). Event Exclusive — Not in Loot Pods.",
    )

    val zeoAuricCampaign: CampaignChapterDef = CampaignChapterDef(
        id = AURIC_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Pyramid of Gold: Auric the Conqueror Awakening",
        eraLabel = "ZEO • CHARACTER EVENT",
        villainFaction = "Machine Empire & Pyramidas Guard",
        synopsis = "Awaken Auric the Conqueror from his golden sarcophagus! Break through King Mondo's Cogs and Gasket legions across Zeo crystal shrines and defeat Prince Gasket in Stage AU-3 to unlock base Auric the Conqueror (Lv. 1 • 1★ • No Upgrades).",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = MorphinGold,
        missions = listOf(
            CampaignMissionDef(
                id = "special_zeo_auric_m1",
                chapterId = AURIC_CAMPAIGN_ID,
                missionCode = "AU-1",
                missionIndex = 0,
                title = "Pyramid Perimeter Cogs",
                subtitle = "Repel King Mondo's advance guard of Cogs and Super-Cogs protecting the Golden Sarcophagus.",
                recommendedPower = 560,
                recommendedLevel = 7,
                customBackdropResId = R.drawable.img_expedition_bg_desert_foundry,
                opponents = listOf(
                    CampaignOpponentDef("au_cog_1", "Cog Vanguard A", OpponentTier.MINOR, "Machine Empire", 520, 78, 36, 88, Color(0xFF94A3B8)),
                    CampaignOpponentDef("au_cog_2", "Cog Vanguard B", OpponentTier.MINOR, "Machine Empire", 540, 82, 38, 92, Color(0xFF64748B)),
                    CampaignOpponentDef("au_cog_major", "Super Cog General", OpponentTier.MAJOR, "Machine Empire", 840, 110, 52, 96, MorphinGold),
                ),
                rewardCoins = 290,
                rewardCrystals = 38,
                rewardKeys = 1,
                rewardPassXp = 90,
                rewardAlloys = 2,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 220,
                firstThreeStarCrystals = 28,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_zeo_auric_m2",
                chapterId = AURIC_CAMPAIGN_ID,
                missionCode = "AU-2",
                missionIndex = 1,
                title = "Machine Empire Vault Siege",
                subtitle = "Clash with Prince Gasket and Klank across the golden Zeo crystal chambers.",
                recommendedPower = 720,
                recommendedLevel = 13,
                customBackdropResId = R.drawable.img_expedition_bg_subcraft_vault,
                opponents = listOf(
                    CampaignOpponentDef("au_cog_guard", "Machine Centurion", OpponentTier.MINOR, "Machine Empire", 610, 92, 44, 94, Color(0xFF475569)),
                    CampaignOpponentDef("au_klank", "Klank", OpponentTier.MAJOR, "Machine Empire", 980, 126, 62, 100, CyberCyan),
                    CampaignOpponentDef("au_gasket", "Prince Gasket", OpponentTier.BOSS, "Machine Empire", 1150, 138, 70, 104, RangerCrimson),
                ),
                rewardCoins = 390,
                rewardCrystals = 48,
                rewardKeys = 1,
                rewardPassXp = 120,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 280,
                firstThreeStarCrystals = 38,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = AURIC_FINAL_MISSION_ID,
                chapterId = AURIC_CAMPAIGN_ID,
                missionCode = "AU-3",
                missionIndex = 2,
                title = "Conqueror's Judgment",
                subtitle = "Defeat King Mondo & Giant Cogsman Colossus to awaken and unlock base Auric the Conqueror!",
                recommendedPower = 900,
                recommendedLevel = 20,
                customBackdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
                opponents = listOf(
                    CampaignOpponentDef("au_elite_cog", "Royal Cog Elite", OpponentTier.MINOR, "Machine Empire", 680, 100, 50, 98, MorphinGold),
                    CampaignOpponentDef("au_mondo", "King Mondo", OpponentTier.BOSS, "Machine Empire", 1520, 166, 84, 112, RangerCrimson),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "au_giant_cog_colossus",
                    name = "Giant Cogsman Dreadnought",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Machine Empire",
                    hp = 2850,
                    atk = 242,
                    def = 128,
                    spd = 98,
                    color = MorphinGold,
                ),
                rewardCoins = 550,
                rewardCrystals = 70,
                rewardKeys = 2,
                rewardPassXp = 160,
                rewardAlloys = 5,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 400,
                firstThreeStarCrystals = 55,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef(
                id = "chest_sp_zeo_auric_3",
                chapterId = AURIC_CAMPAIGN_ID,
                requiredStars = 3,
                title = "Zeo Gold Reliquary",
                powerCoins = 450,
                morphinCrystals = 50,
                supplyKeys = 1,
                zordAlloys = 3,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_zeo_auric_6",
                chapterId = AURIC_CAMPAIGN_ID,
                requiredStars = 6,
                title = "Pyramid Vault Cache",
                powerCoins = 750,
                morphinCrystals = 85,
                supplyKeys = 2,
                zordAlloys = 5,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_zeo_auric_9",
                chapterId = AURIC_CAMPAIGN_ID,
                requiredStars = 9,
                title = "Conqueror's Golden Vault",
                powerCoins = 1250,
                morphinCrystals = 150,
                supplyKeys = 3,
                zordAlloys = 8,
                shardTargetId = "",
                shardAmount = 0,
            ),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val zeoAuricEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = AURIC_CAMPAIGN_ID,
        featuredRangerId = AURIC_RANGER_ID,
        eventBadge = "CHARACTER EVENT • AURIC THE CONQUEROR",
        bannerRes = R.drawable.img_event_banner_zeo_auric,
        accentColor = MorphinGold,
        chapter = zeoAuricCampaign,
        finalUnlockMissionId = AURIC_FINAL_MISSION_ID,
        baseUnlockSpec = BaseCharacterUnlockSpec(
            level = 1L,
            stars = 1L,
            startingShards = 0L,
        ),
        unlockSummary = "Complete Stage AU-3 to unlock Auric the Conqueror at Base Rank (Lv. 1 • 1★ — No Upgrades) & permanently unlock Post-Event Gold Crystal Farm. Event Exclusive — Not in Loot Pods.",
    )

    val magnaDefenderCampaign: CampaignChapterDef = CampaignChapterDef(
        id = MAGNA_DEFENDER_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Vengeance & Honor: Magna Defender Awakening",
        eraLabel = "LOST GALAXY • HIGH-DIFFICULTY 10K EVENT",
        villainFaction = "Scorpius & Trakeena's Scorpion Stinger",
        synopsis = "Deep within Terra Venture and Mirinoi's volcanic rifts, Scorpius's elite generals are converging on the ancient Torozord shrine! Endure all 6 high-difficulty 10,000-Power trials and defeat Trakeena & Titanisaur in Stage MD-6 to unlock base Magna Defender (Lv. 1 • 1★ • No Upgrades), Torozord Giant Form, and the daily 3/day Magna Defender & Torozord Shard Farm.",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = DragonEmerald,
        missions = listOf(
            CampaignMissionDef(
                id = "special_magna_defender_m1",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                missionCode = "MD-1",
                missionIndex = 0,
                title = "Mirinoi Crater Breach",
                subtitle = "Repel Scorpius's vanguard Swabbies and Stingwingers encroaching on the ancient obsidian cavern.",
                recommendedPower = 10_000,
                recommendedLevel = 95,
                customBackdropResId = R.drawable.img_expedition_bg_mountain_canyon,
                opponents = listOf(
                    CampaignOpponentDef("md_swabbie_1", "Stingwinger Shock Trooper", OpponentTier.MINOR, "Scorpion Stinger", 5200, 480, 240, 122, Color(0xFF64748B)),
                    CampaignOpponentDef("md_swabbie_2", "Swabbie Marauder", OpponentTier.MINOR, "Scorpion Stinger", 5400, 490, 245, 124, Color(0xFF475569)),
                    CampaignOpponentDef("md_radster", "Radster Assassin", OpponentTier.MAJOR, "Scorpion Stinger", 7400, 560, 275, 130, DragonEmerald),
                ),
                rewardCoins = 950,
                rewardCrystals = 90,
                rewardKeys = 1,
                rewardPassXp = 180,
                rewardAlloys = 5,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 600,
                firstThreeStarCrystals = 60,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_magna_defender_m2",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                missionCode = "MD-2",
                missionIndex = 1,
                title = "Torozord Cavern Seal",
                subtitle = "Break through Furio's stone warriors guarding the buried horned colossus Torozord.",
                recommendedPower = 10_000,
                recommendedLevel = 95,
                customBackdropResId = R.drawable.img_expedition_bg_subcraft_vault,
                opponents = listOf(
                    CampaignOpponentDef("md_sting_elite_2", "Armored Stingwinger", OpponentTier.MINOR, "Scorpion Stinger", 5600, 510, 260, 124, Color(0xFF64748B)),
                    CampaignOpponentDef("md_impostra", "Impostra Saboteur", OpponentTier.MAJOR, "Scorpion Stinger", 7600, 580, 285, 132, Color(0xFF8B5CF6)),
                    CampaignOpponentDef("md_furio", "Furio the Stone Brute", OpponentTier.BOSS, "Scorpion Stinger", 9200, 620, 320, 128, Color(0xFFF59E0B)),
                ),
                rewardCoins = 1050,
                rewardCrystals = 100,
                rewardKeys = 1,
                rewardPassXp = 200,
                rewardAlloys = 6,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 650,
                firstThreeStarCrystals = 65,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_magna_defender_m3",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                missionCode = "MD-3",
                missionIndex = 2,
                title = "Duel of the Shark Honor",
                subtitle = "Cross blades with Treacheron and his elite royal Stingwinger phalanx inside Terra Venture's Mountain Dome.",
                recommendedPower = 10_000,
                recommendedLevel = 95,
                customBackdropResId = R.drawable.img_terra_venture_exterior,
                opponents = listOf(
                    CampaignOpponentDef("md_swabbie_3", "Mountain Dome Stingwinger", OpponentTier.MINOR, "Scorpion Stinger", 5800, 525, 265, 126, Color(0xFF475569)),
                    CampaignOpponentDef("md_brunt", "Brunt Enforcer", OpponentTier.MAJOR, "Scorpion Stinger", 8000, 590, 300, 128, CyberCyan),
                    CampaignOpponentDef("md_treacheron", "General Treacheron", OpponentTier.BOSS, "Scorpion Stinger", 9800, 650, 330, 134, RangerBlue),
                ),
                rewardCoins = 1150,
                rewardCrystals = 110,
                rewardKeys = 2,
                rewardPassXp = 220,
                rewardAlloys = 7,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 700,
                firstThreeStarCrystals = 75,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_magna_defender_m4",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                missionCode = "MD-4",
                missionIndex = 3,
                title = "Lights of Orion Crossfire",
                subtitle = "Outmaneuver Deviot's relentless cyber-assassins and Villamax's swordsmanship under siege.",
                recommendedPower = 10_000,
                recommendedLevel = 95,
                customBackdropResId = R.drawable.img_expedition_bg_starlight_dunes,
                opponents = listOf(
                    CampaignOpponentDef("md_keonta", "Keonta Striker", OpponentTier.MAJOR, "Scorpion Stinger", 7900, 610, 290, 134, Color(0xFFEC4899)),
                    CampaignOpponentDef("md_deviot", "Deviot Commander", OpponentTier.BOSS, "Scorpion Stinger", 9600, 665, 325, 136, Color(0xFF7C3AED)),
                    CampaignOpponentDef("md_villamax", "Villamax Honorable Duelist", OpponentTier.BOSS, "Scorpion Stinger", 10200, 680, 340, 138, RangerCrimson),
                ),
                rewardCoins = 1250,
                rewardCrystals = 120,
                rewardKeys = 2,
                rewardPassXp = 240,
                rewardAlloys = 8,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 750,
                firstThreeStarCrystals = 80,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_magna_defender_m5",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                missionCode = "MD-5",
                missionIndex = 4,
                title = "Scorpion Stinger Command Deck",
                subtitle = "Storm Scorpius's throne chamber as the colossal bio-titan Mutiny & Barbarax block the final gate.",
                recommendedPower = 10_000,
                recommendedLevel = 95,
                customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
                opponents = listOf(
                    CampaignOpponentDef("md_barbarax", "Barbarax Ironwarden", OpponentTier.MAJOR, "Scorpion Stinger", 8600, 635, 320, 130, MorphinGold),
                    CampaignOpponentDef("md_captain_mutiny", "Captain Mutiny", OpponentTier.BOSS, "Scorpion Stinger", 10400, 690, 345, 136, Color(0xFFEA580C)),
                    CampaignOpponentDef("md_scorpius", "Emperor Scorpius", OpponentTier.BOSS, "Scorpion Stinger", 11200, 710, 360, 134, DragonEmerald),
                ),
                rewardCoins = 1400,
                rewardCrystals = 135,
                rewardKeys = 2,
                rewardPassXp = 270,
                rewardAlloys = 9,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 850,
                firstThreeStarCrystals = 90,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = MAGNA_DEFENDER_FINAL_MISSION_ID,
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                missionCode = "MD-6",
                missionIndex = 5,
                title = "Redemption of Mike Corbett",
                subtitle = "Shatter Trakeena's Insectoid Armor & the Giant Titanisaur Dreadnought to unlock Base Magna Defender (Lv. 1) & Torozord!",
                recommendedPower = 10_000,
                recommendedLevel = 95,
                customBackdropResId = R.drawable.img_tower_bg_expert_zedd,
                opponents = listOf(
                    CampaignOpponentDef("md_royal_sting", "Royal Hive Stingwinger", OpponentTier.MAJOR, "Scorpion Stinger", 8800, 645, 330, 136, Color(0xFF64748B)),
                    CampaignOpponentDef("md_trakeena", "Trakeena (Armored Queen)", OpponentTier.BOSS, "Scorpion Stinger", 12200, 740, 375, 142, RangerCrimson),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "md_giant_titanisaur",
                    name = "Giant Titanisaur Destroyer",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Scorpion Stinger",
                    hp = 26000,
                    atk = 860,
                    def = 420,
                    spd = 116,
                    color = DragonEmerald,
                ),
                rewardCoins = 1800,
                rewardCrystals = 180,
                rewardKeys = 3,
                rewardPassXp = 340,
                rewardAlloys = 12,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 1100,
                firstThreeStarCrystals = 120,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef(
                id = "chest_sp_magna_defender_6",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                requiredStars = 6,
                title = "Defender Armory Cache",
                powerCoins = 1100,
                morphinCrystals = 110,
                supplyKeys = 2,
                zordAlloys = 6,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_magna_defender_12",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                requiredStars = 12,
                title = "Taurus Horn Reliquary",
                powerCoins = 1800,
                morphinCrystals = 180,
                supplyKeys = 3,
                zordAlloys = 10,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_magna_defender_18",
                chapterId = MAGNA_DEFENDER_CAMPAIGN_ID,
                requiredStars = 18,
                title = "Magna Defender Sovereign Vault",
                powerCoins = 2600,
                morphinCrystals = 260,
                supplyKeys = 4,
                zordAlloys = 14,
                shardTargetId = "",
                shardAmount = 0,
            ),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val magnaDefenderEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = MAGNA_DEFENDER_CAMPAIGN_ID,
        featuredRangerId = MAGNA_DEFENDER_RANGER_ID,
        eventBadge = "10K HIGH-DIFFICULTY • 6-MISSION EVENT",
        bannerRes = R.drawable.img_event_banner_magna_defender,
        accentColor = DragonEmerald,
        chapter = magnaDefenderCampaign,
        finalUnlockMissionId = MAGNA_DEFENDER_FINAL_MISSION_ID,
        baseUnlockSpec = BaseCharacterUnlockSpec(
            level = 1L,
            stars = 1L,
            startingShards = 0L,
        ),
        unlockSummary = "Complete Stage MD-6 to unlock Magna Defender at Base Level 1 (Lv. 1 • 1★ — No Upgrades), pair-unlock Torozord Giant Form, & open the 3/day 10K Ranger & Zord Gem/Shard Farm. Event Exclusive — Not in Loot Pods.",
    )

    val whiteFalconZordCampaign: CampaignChapterDef = CampaignChapterDef(
        id = WHITE_FALCON_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Wings of the Temple: White Falconzord Awakening",
        eraLabel = "MIGHTY MORPHIN • FIRST ZORD EVENT",
        villainFaction = "Master Vile's Dark Sky Armada",
        synopsis = "Soar above the Clouds of Destiny to awaken the legendary White Falconzord! Complete Stage WF-3 to directly unlock the White Falconzord at Base Rank (Lv. 1 • 1★ • No Shard Gate), then replay Stage WF-FARM to earn White Falconzord Shards for 5-Star & Prestige upgrades.",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = MorphinGold,
        missions = listOf(
            CampaignMissionDef(
                id = "special_white_falcon_m1",
                chapterId = WHITE_FALCON_CAMPAIGN_ID,
                missionCode = "WF-1",
                missionIndex = 0,
                title = "Cloud Temple Perimeter",
                subtitle = "Clear Tenga Sky-Sentinels guarding the ancient Falcon hangar crest.",
                recommendedPower = 540,
                recommendedLevel = 7,
                customBackdropResId = R.drawable.img_bg_act3_upper_atmosphere,
                opponents = listOf(
                    CampaignOpponentDef("wf_tenga_1", "Tenga Sky Claw", OpponentTier.MINOR, "Tenga Legion", 510, 78, 36, 92, Color(0xFF5B21B6)),
                    CampaignOpponentDef("wf_tenga_2", "Tenga Storm Wing", OpponentTier.MINOR, "Tenga Legion", 530, 82, 38, 96, Color(0xFF6D28D9)),
                    CampaignOpponentDef("wf_falcon_sentry", "Corrupted Sky Sentry", OpponentTier.MAJOR, "Dark Armada", 820, 108, 52, 98, MorphinGold),
                ),
                rewardCoins = 290,
                rewardCrystals = 35,
                rewardKeys = 1,
                rewardPassXp = 90,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 220,
                firstThreeStarCrystals = 25,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_white_falcon_m2",
                chapterId = WHITE_FALCON_CAMPAIGN_ID,
                missionCode = "WF-2",
                missionIndex = 1,
                title = "Aerial Citadel Breach",
                subtitle = "Defeat Rito Revolto and the Centiback Sky Commander to unseal the Falconzord Bay.",
                recommendedPower = 710,
                recommendedLevel = 13,
                customBackdropResId = R.drawable.img_expedition_bg_mountain_canyon,
                opponents = listOf(
                    CampaignOpponentDef("wf_tenga_vanguard", "Tenga Sky Bulwark", OpponentTier.MINOR, "Tenga Legion", 620, 92, 46, 96, Color(0xFF4C1D95)),
                    CampaignOpponentDef("wf_centiback", "Centiback Commander", OpponentTier.MAJOR, "Dark Armada", 960, 124, 62, 102, Color(0xFF0EA5E9)),
                    CampaignOpponentDef("wf_rito_sky", "Rito Revolto", OpponentTier.BOSS, "Moon Palace", 1140, 138, 70, 104, Color(0xFFE2E8F0)),
                ),
                rewardCoins = 390,
                rewardCrystals = 45,
                rewardKeys = 1,
                rewardPassXp = 120,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 280,
                firstThreeStarCrystals = 35,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = WHITE_FALCON_FINAL_MISSION_ID,
                chapterId = WHITE_FALCON_CAMPAIGN_ID,
                missionCode = "WF-3",
                missionIndex = 2,
                title = "Awakening of the White Falconzord",
                subtitle = "Defeat Master Vile & Giant Globbor Sky-Titan to directly unlock the White Falconzord (Lv. 1 • 1★)!",
                recommendedPower = 880,
                recommendedLevel = 19,
                customBackdropResId = R.drawable.img_bg_act3_upper_atmosphere,
                opponents = listOf(
                    CampaignOpponentDef("wf_tenga_elite", "Tenga Apex Wing", OpponentTier.MINOR, "Tenga Legion", 660, 98, 50, 100, Color(0xFF7C3AED)),
                    CampaignOpponentDef("wf_globbor_core", "Globbor Vanguard", OpponentTier.MAJOR, "Dark Armada", 1090, 140, 68, 106, CyberCyan),
                    CampaignOpponentDef("wf_master_vile", "Master Vile", OpponentTier.BOSS, "Dark Armada", 1480, 162, 82, 112, RangerCrimson),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "wf_giant_globbor",
                    name = "Giant Globbor Sky-Titan",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Dark Armada",
                    hp = 2780,
                    atk = 236,
                    def = 124,
                    spd = 100,
                    color = MorphinGold,
                ),
                rewardCoins = 540,
                rewardCrystals = 70,
                rewardKeys = 2,
                rewardPassXp = 160,
                rewardAlloys = 5,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 400,
                firstThreeStarCrystals = 55,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef(
                id = "chest_sp_white_falcon_3",
                chapterId = WHITE_FALCON_CAMPAIGN_ID,
                requiredStars = 3,
                title = "Falcon Pinion Cache",
                powerCoins = 450,
                morphinCrystals = 50,
                supplyKeys = 1,
                zordAlloys = 3,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_white_falcon_6",
                chapterId = WHITE_FALCON_CAMPAIGN_ID,
                requiredStars = 6,
                title = "Cloud Temple Alloy Vault",
                powerCoins = 750,
                morphinCrystals = 85,
                supplyKeys = 2,
                zordAlloys = 5,
                shardTargetId = "",
                shardAmount = 0,
            ),
            ChapterStarChestDef(
                id = "chest_sp_white_falcon_9",
                chapterId = WHITE_FALCON_CAMPAIGN_ID,
                requiredStars = 9,
                title = "Apex Ninja Falcon Reliquary",
                powerCoins = 1200,
                morphinCrystals = 150,
                supplyKeys = 3,
                zordAlloys = 8,
                shardTargetId = WHITE_FALCON_ZORD_ID,
                shardAmount = 10,
                isZordShard = true,
            ),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val whiteFalconShardFarmMission: CampaignMissionDef = CampaignMissionDef(
        id = WHITE_FALCON_SHARD_FARM_MISSION_ID,
        chapterId = WHITE_FALCON_CAMPAIGN_ID,
        missionCode = "WF-FARM",
        missionIndex = 3,
        title = "Repeatable: Falcon Pinion Shard Trial",
        subtitle = "Unlocked after WF-3! Replay anytime to farm +8 White Falconzord Shards per clear for 5-Star & Prestige upgrades.",
        recommendedPower = 900,
        recommendedLevel = 20,
        customBackdropResId = R.drawable.img_bg_act3_upper_atmosphere,
        opponents = listOf(
            CampaignOpponentDef("wff_tenga_a", "Tenga Sky Sentinel", OpponentTier.MINOR, "Tenga Legion", 640, 96, 48, 100, Color(0xFF6D28D9)),
            CampaignOpponentDef("wff_rito_guard", "Rito Sky Enforcer", OpponentTier.MAJOR, "Moon Palace", 1040, 134, 64, 104, Color(0xFFE2E8F0)),
        ),
        giantBoss = CampaignOpponentDef(
            id = "wff_giant_cyclopsis_sky",
            name = "Sky-Dreadnought Construct",
            tier = OpponentTier.GIANT_BOSS,
            faction = "Dark Armada",
            hp = 2650,
            atk = 228,
            def = 120,
            spd = 98,
            color = CyberCyan,
        ),
        rewardCoins = 420,
        rewardCrystals = 35,
        rewardKeys = 1,
        rewardPassXp = 120,
        rewardAlloys = 4,
        rewardShardTargetId = WHITE_FALCON_ZORD_ID,
        rewardShardAmount = 8,
        isZordShardReward = true,
        firstThreeStarCoins = 250,
        firstThreeStarCrystals = 30,
        firstThreeStarShards = 0,
    )

    val whiteFalconZordEvent: ZordEventCampaignDef = ZordEventCampaignDef(
        id = WHITE_FALCON_CAMPAIGN_ID,
        featuredZordId = WHITE_FALCON_ZORD_ID,
        eventBadge = "ZORD EVENT • WHITE FALCONZORD",
        bannerRes = R.drawable.img_event_banner_white_falconzord,
        accentColor = MorphinGold,
        chapter = whiteFalconZordCampaign,
        finalUnlockMissionId = WHITE_FALCON_FINAL_MISSION_ID,
        shardFarmMission = whiteFalconShardFarmMission,
        shardFarmRewardAmount = 8,
        baseUnlockSpec = BaseZordUnlockSpec(
            level = 1L,
            stars = 1L,
            prestigeLevel = 0L,
            reactorTier = 1L,
            chassisTier = 1L,
        ),
        unlockSummary = "Complete Stage WF-3 to directly unlock White Falconzord (Lv. 1 • 1★ • No Shard Gate), then farm Stage WF-FARM for 5-Star & Prestige shards! Compatible with Shogun Megazord at Rank 100.",
    )

    val redDragonThunderZordCampaign: CampaignChapterDef = CampaignChapterDef(
        id = RED_DRAGON_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Trial of the Celestial Dragon: Red Dragon Thunder Zord",
        eraLabel = "EARTH PRIME • PERMANENT ZORD EVENT",
        villainFaction = "Grid Anomaly Vanguard",
        synopsis = "Permanently unlocked after completing Earth Prime Act I! Reconnect Dairanger Red's Heavenly Fire Qi with the Morphin Grid to earn the permanent Red Dragon Thunder Zord (Dragon Form & Warrior Mode via In-Combat Mode Change). This event never expires.",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = RangerCrimson,
        missions = listOf(
            CampaignMissionDef(
                id = "special_red_dragon_m1",
                chapterId = RED_DRAGON_CAMPAIGN_ID,
                missionCode = "RD-1",
                missionIndex = 0,
                title = "Echoes of the Crimson Rift",
                subtitle = "Track the residual Grid Portal signature left behind by the Red Dragon Thunder Zord.",
                recommendedPower = 620,
                recommendedLevel = 10,
                customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
                environmentCue = "EARTH_PRIME_PORTAL_SURGE",
                opponents = listOf(
                    CampaignOpponentDef("rd_rift_1", "Rift Hound Alpha", OpponentTier.MINOR, "Grid Anomaly Force", 560, 88, 42, 96, Color(0xFF475569)),
                    CampaignOpponentDef("rd_rift_2", "Rift Hound Beta", OpponentTier.MINOR, "Grid Anomaly Force", 580, 90, 44, 98, Color(0xFF64748B)),
                    CampaignOpponentDef("rd_anchor", "Crimson Rift Keeper", OpponentTier.MAJOR, "Grid Anomaly Force", 880, 118, 56, 100, RangerCrimson),
                ),
                rewardCoins = 310,
                rewardCrystals = 38,
                rewardKeys = 1,
                rewardPassXp = 100,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 220,
                firstThreeStarCrystals = 25,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_red_dragon_m2",
                chapterId = RED_DRAGON_CAMPAIGN_ID,
                missionCode = "RD-2",
                missionIndex = 1,
                title = "Crucible of Heavenly Fire",
                subtitle = "Defeat the Anomaly Warden trying to sever the Thunder Zord's link to Earth Prime.",
                recommendedPower = 780,
                recommendedLevel = 14,
                customBackdropResId = R.drawable.img_expedition_bg_desert_foundry,
                opponents = listOf(
                    CampaignOpponentDef("rd_guard_1", "Portal Breaker", OpponentTier.MINOR, "Grid Anomaly Force", 660, 102, 48, 100, Color(0xFF7C3AED)),
                    CampaignOpponentDef("rd_guard_2", "Grid Nullifier", OpponentTier.MAJOR, "Grid Anomaly Force", 980, 128, 60, 104, CyberCyan),
                    CampaignOpponentDef("rd_warden", "Anomaly Flame Warden", OpponentTier.BOSS, "Grid Anomaly Force", 1220, 146, 68, 106, RangerCrimson),
                ),
                rewardCoins = 410,
                rewardCrystals = 48,
                rewardKeys = 1,
                rewardPassXp = 130,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 300,
                firstThreeStarCrystals = 35,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = RED_DRAGON_FINAL_MISSION_ID,
                chapterId = RED_DRAGON_CAMPAIGN_ID,
                missionCode = "RD-3",
                missionIndex = 2,
                title = "Bond of the Red Dragon Thunder Zord",
                subtitle = "Defeat the Portal Colossus to permanently unlock the Red Dragon Thunder Zord (Dragon & Warrior Modes)!",
                recommendedPower = 940,
                recommendedLevel = 18,
                customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
                environmentCue = "EARTH_PRIME_PORTAL_SURGE",
                opponents = listOf(
                    CampaignOpponentDef("rd_elite_1", "Rift Lancer Elite", OpponentTier.MINOR, "Grid Anomaly Force", 700, 106, 52, 102, Color(0xFF475569)),
                    CampaignOpponentDef("rd_elite_2", "Portal Storm Herald", OpponentTier.MAJOR, "Grid Anomaly Force", 1120, 142, 68, 106, MorphinGold),
                    CampaignOpponentDef("rd_overlord", "Rift Overlord", OpponentTier.BOSS, "Grid Anomaly Force", 1480, 162, 80, 110, RangerCrimson),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "rd_giant_colossus",
                    name = "Portal-Forged Thunder Colossus",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Grid Anomaly Force",
                    hp = 2900,
                    atk = 240,
                    def = 126,
                    spd = 102,
                    color = RangerCrimson,
                ),
                rewardCoins = 560,
                rewardCrystals = 75,
                rewardKeys = 2,
                rewardPassXp = 175,
                rewardAlloys = 6,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 420,
                firstThreeStarCrystals = 60,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef("chest_sp_red_dragon_3", RED_DRAGON_CAMPAIGN_ID, 3, "Dragon Scale Cache", 450, 50, 1, 3, "", 0),
            ChapterStarChestDef("chest_sp_red_dragon_6", RED_DRAGON_CAMPAIGN_ID, 6, "Thunder Qi Vault", 800, 90, 2, 5, "", 0),
            ChapterStarChestDef("chest_sp_red_dragon_9", RED_DRAGON_CAMPAIGN_ID, 9, "Celestial Dragon Reliquary", 1300, 150, 3, 8, RED_DRAGON_ZORD_ID, 10, isZordShard = true),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val redDragonShardFarmMission: CampaignMissionDef = CampaignMissionDef(
        id = RED_DRAGON_SHARD_FARM_MISSION_ID,
        chapterId = RED_DRAGON_CAMPAIGN_ID,
        missionCode = "RD-FARM",
        missionIndex = 3,
        title = "Repeatable: Red Dragon Thunder Shard Trial",
        subtitle = "Unlocked after RD-3! Replay anytime to earn +8 Red Dragon Thunder Zord Shards per clear.",
        recommendedPower = 960,
        recommendedLevel = 20,
        customBackdropResId = R.drawable.img_expedition_bg_desert_foundry,
        opponents = listOf(
            CampaignOpponentDef("rdf_guard_1", "Rift Striker", OpponentTier.MINOR, "Grid Anomaly Force", 660, 100, 50, 102, Color(0xFF64748B)),
            CampaignOpponentDef("rdf_guard_2", "Rift Sentinel", OpponentTier.MAJOR, "Grid Anomaly Force", 1060, 138, 66, 106, RangerCrimson),
        ),
        giantBoss = CampaignOpponentDef(
            id = "rdf_giant_construct",
            name = "Anomaly Dragon Construct",
            tier = OpponentTier.GIANT_BOSS,
            faction = "Grid Anomaly Force",
            hp = 2780,
            atk = 232,
            def = 122,
            spd = 100,
            color = MorphinGold,
        ),
        rewardCoins = 440,
        rewardCrystals = 40,
        rewardKeys = 1,
        rewardPassXp = 130,
        rewardAlloys = 4,
        rewardShardTargetId = RED_DRAGON_ZORD_ID,
        rewardShardAmount = 8,
        isZordShardReward = true,
        firstThreeStarCoins = 260,
        firstThreeStarCrystals = 30,
        firstThreeStarShards = 0,
    )

    val redDragonThunderZordEvent: ZordEventCampaignDef = ZordEventCampaignDef(
        id = RED_DRAGON_CAMPAIGN_ID,
        featuredZordId = RED_DRAGON_ZORD_ID,
        eventBadge = "PERMANENT ZORD EVENT • RED DRAGON THUNDER ZORD",
        bannerRes = R.drawable.img_event_banner_red_dragon_zord,
        accentColor = RangerCrimson,
        chapter = redDragonThunderZordCampaign,
        finalUnlockMissionId = RED_DRAGON_FINAL_MISSION_ID,
        shardFarmMission = redDragonShardFarmMission,
        shardFarmRewardAmount = 8,
        baseUnlockSpec = BaseZordUnlockSpec(
            level = 1L,
            stars = 1L,
            prestigeLevel = 0L,
            reactorTier = 1L,
            chassisTier = 1L,
        ),
        unlockSummary = "Unlocks permanently after completing Earth Prime Act I! Clear Stage RD-3 to permanently acquire Red Dragon Thunder Zord (Dragon Form & Warrior Mode via In-Combat Mode Change), then replay RD-FARM (3/day) anytime.",
        requiresActCompletionId = EarthPrimeCampaignCatalog.ACT_1_ID,
        isPermanentPostActEvent = true,
    )

    val condorGalactazordCampaign: CampaignChapterDef = CampaignChapterDef(
        id = CONDOR_GALACTAZORD_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Wings of Mirinoi: Condor Galactabeast Awakening",
        eraLabel = "EARTH PRIME • PERMANENT POST-ACT II ZORD EVENT",
        villainFaction = "Scorpius's Stingwing Armada",
        synopsis = "Permanently unlocked after completing Earth Prime Act II! Channel Damon's Transdagger Sky Bond on Mirinoi to awaken the Condor Galactabeast at Base Rank (Lv. 1 • 1★), then farm Stage CG-FARM (3 completions/day) for 5-Star & Prestige shards.",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = Color(0xFF10B981),
        missions = listOf(
            CampaignMissionDef(
                id = "special_condor_galactazord_m1",
                chapterId = CONDOR_GALACTAZORD_CAMPAIGN_ID,
                missionCode = "CG-1",
                missionIndex = 0,
                title = "Mirinoi Canopy Intercept",
                subtitle = "Drive back Scorpius's Stingwing scouts circling the petrified Condor cliffside.",
                recommendedPower = 680,
                recommendedLevel = 12,
                customBackdropResId = R.drawable.img_expedition_bg_coastal_wind_cliffs,
                opponents = listOf(
                    CampaignOpponentDef("cg_sting_1", "Stingwing Sky Raider", OpponentTier.MINOR, "Scorpion Stinger", 610, 94, 46, 100, Color(0xFF059669)),
                    CampaignOpponentDef("cg_sting_2", "Stingwing Gale Drone", OpponentTier.MINOR, "Scorpion Stinger", 630, 96, 48, 102, Color(0xFF10B981)),
                    CampaignOpponentDef("cg_furio_lt", "Radster Sky Vanguard", OpponentTier.MAJOR, "Scorpion Stinger", 940, 126, 60, 104, MorphinGold),
                ),
                rewardCoins = 340,
                rewardCrystals = 40,
                rewardKeys = 1,
                rewardPassXp = 110,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 240,
                firstThreeStarCrystals = 28,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_condor_galactazord_m2",
                chapterId = CONDOR_GALACTAZORD_CAMPAIGN_ID,
                missionCode = "CG-2",
                missionIndex = 1,
                title = "Terra Venture Dome Siege",
                subtitle = "Defeat Treacheron and Destruxo before they trap the Condor Galactabeast inside the Mountain Dome.",
                recommendedPower = 840,
                recommendedLevel = 16,
                customBackdropResId = R.drawable.img_terra_venture_exterior,
                opponents = listOf(
                    CampaignOpponentDef("cg_guard_1", "Stingwing Enforcer", OpponentTier.MINOR, "Scorpion Stinger", 710, 108, 52, 102, Color(0xFF047857)),
                    CampaignOpponentDef("cg_destruxo", "Destruxo", OpponentTier.MAJOR, "Scorpion Stinger", 1040, 134, 64, 106, RangerCrimson),
                    CampaignOpponentDef("cg_treacheron", "Treacheron", OpponentTier.BOSS, "Scorpion Stinger", 1310, 152, 74, 108, CyberCyan),
                ),
                rewardCoins = 440,
                rewardCrystals = 52,
                rewardKeys = 1,
                rewardPassXp = 140,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 320,
                firstThreeStarCrystals = 38,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = CONDOR_GALACTAZORD_FINAL_MISSION_ID,
                chapterId = CONDOR_GALACTAZORD_CAMPAIGN_ID,
                missionCode = "CG-3",
                missionIndex = 2,
                title = "Oath of the Condor Galactabeast",
                subtitle = "Defeat Trakeena & Giant Loyax Sky-Colossus to permanently unlock the Condor Galactabeast (Lv. 1 • 1★)!",
                recommendedPower = 1020,
                recommendedLevel = 20,
                customBackdropResId = R.drawable.img_expedition_bg_starlight_dunes,
                opponents = listOf(
                    CampaignOpponentDef("cg_elite_1", "Royal Stingwing Guard", OpponentTier.MINOR, "Scorpion Stinger", 760, 114, 56, 104, Color(0xFF10B981)),
                    CampaignOpponentDef("cg_villamax", "Villamax Vanguard", OpponentTier.MAJOR, "Scorpion Stinger", 1180, 148, 72, 108, MorphinGold),
                    CampaignOpponentDef("cg_trakeena", "Trakeena", OpponentTier.BOSS, "Scorpion Stinger", 1560, 170, 84, 112, Color(0xFF10B981)),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "cg_giant_loyax",
                    name = "Giant Loyax Sky-Colossus",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Scorpion Stinger",
                    hp = 3050,
                    atk = 248,
                    def = 132,
                    spd = 104,
                    color = Color(0xFF10B981),
                ),
                rewardCoins = 600,
                rewardCrystals = 80,
                rewardKeys = 2,
                rewardPassXp = 185,
                rewardAlloys = 6,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 450,
                firstThreeStarCrystals = 65,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef("chest_sp_condor_3", CONDOR_GALACTAZORD_CAMPAIGN_ID, 3, "Mirinoi Feather Cache", 480, 55, 1, 3, "", 0),
            ChapterStarChestDef("chest_sp_condor_6", CONDOR_GALACTAZORD_CAMPAIGN_ID, 6, "Transdagger Sky Vault", 840, 95, 2, 5, "", 0),
            ChapterStarChestDef("chest_sp_condor_9", CONDOR_GALACTAZORD_CAMPAIGN_ID, 9, "Condor Galactabeast Reliquary", 1350, 160, 3, 8, CONDOR_GALACTAZORD_ID, 10, isZordShard = true),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val condorGalactazordShardFarmMission: CampaignMissionDef = CampaignMissionDef(
        id = CONDOR_GALACTAZORD_SHARD_FARM_MISSION_ID,
        chapterId = CONDOR_GALACTAZORD_CAMPAIGN_ID,
        missionCode = "CG-FARM",
        missionIndex = 3,
        title = "Repeatable: Condor Galactabeast Shard Trial",
        subtitle = "Unlocked after CG-3! Replay up to 3 times per day to earn +8 Condor Galactabeast Shards per clear.",
        recommendedPower = 1040,
        recommendedLevel = 21,
        customBackdropResId = R.drawable.img_terra_venture_exterior,
        opponents = listOf(
            CampaignOpponentDef("cgf_guard_1", "Stingwing Sky Striker", OpponentTier.MINOR, "Scorpion Stinger", 720, 108, 54, 104, Color(0xFF059669)),
            CampaignOpponentDef("cgf_guard_2", "Deviot Sky Enforcer", OpponentTier.MAJOR, "Scorpion Stinger", 1120, 144, 70, 108, Color(0xFF10B981)),
        ),
        giantBoss = CampaignOpponentDef(
            id = "cgf_giant_stinger",
            name = "Stinger Sky-Dreadnought",
            tier = OpponentTier.GIANT_BOSS,
            faction = "Scorpion Stinger",
            hp = 2900,
            atk = 240,
            def = 128,
            spd = 102,
            color = Color(0xFF10B981),
        ),
        rewardCoins = 460,
        rewardCrystals = 42,
        rewardKeys = 1,
        rewardPassXp = 135,
        rewardAlloys = 4,
        rewardShardTargetId = CONDOR_GALACTAZORD_ID,
        rewardShardAmount = 8,
        isZordShardReward = true,
        firstThreeStarCoins = 280,
        firstThreeStarCrystals = 32,
        firstThreeStarShards = 0,
    )

    val condorGalactazordEvent: ZordEventCampaignDef = ZordEventCampaignDef(
        id = CONDOR_GALACTAZORD_CAMPAIGN_ID,
        featuredZordId = CONDOR_GALACTAZORD_ID,
        eventBadge = "PERMANENT ZORD EVENT • CONDOR GALACTABEAST",
        bannerRes = R.drawable.img_event_banner_condor_galactazord,
        accentColor = Color(0xFF10B981),
        chapter = condorGalactazordCampaign,
        finalUnlockMissionId = CONDOR_GALACTAZORD_FINAL_MISSION_ID,
        shardFarmMission = condorGalactazordShardFarmMission,
        shardFarmRewardAmount = 8,
        baseUnlockSpec = BaseZordUnlockSpec(
            level = 1L,
            stars = 1L,
            prestigeLevel = 0L,
            reactorTier = 1L,
            chassisTier = 1L,
        ),
        unlockSummary = "Unlocks permanently after completing Earth Prime Act II! Clear Stage CG-3 to permanently acquire Condor Galactabeast (Lv. 1 • 1★), then replay CG-FARM (3 completions/day) anytime. Required component for Galaxy Megazord at Rank 100.",
        requiresActCompletionId = EarthPrimeCampaignCatalog.ACT_2_ID,
        isPermanentPostActEvent = true,
    )

    val dragonzordCampaign: CampaignChapterDef = CampaignChapterDef(
        id = DRAGONZORD_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Call of the Dragon Dagger: Dragonzord Rising",
        eraLabel = "MIGHTY MORPHIN • ZORD RECRUITMENT EVENT",
        villainFaction = "Rita Repulsa's Dark Harbor Siege",
        synopsis = "Sound the Dragon Dagger across Angel Grove Bay! Break Rita Repulsa's Dark Spell and complete Stage DZ-3 to directly unlock the mighty Dragonzord at Base Rank (Lv. 1 • 1★ • No Shard Gate), then replay Stage DZ-FARM (3/day) for Dragonzord Shards.",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = Color(0xFF10B981),
        missions = listOf(
            CampaignMissionDef(
                id = "special_dragonzord_m1",
                chapterId = DRAGONZORD_CAMPAIGN_ID,
                missionCode = "DZ-1",
                missionIndex = 0,
                title = "Angel Grove Bay Breakwater",
                subtitle = "Clear Putty Patrol coastal ambushers and Knasty Knight along the harbor pier.",
                recommendedPower = 560,
                recommendedLevel = 8,
                customBackdropResId = R.drawable.img_expedition_bg_coastal_wind_cliffs,
                opponents = listOf(
                    CampaignOpponentDef("dz_putty_1", "Harbor Putty Raider", OpponentTier.MINOR, "Moon Palace", 530, 80, 38, 92, Color(0xFF64748B)),
                    CampaignOpponentDef("dz_putty_2", "Tidal Putty Bruiser", OpponentTier.MINOR, "Moon Palace", 550, 84, 40, 94, Color(0xFF475569)),
                    CampaignOpponentDef("dz_knasty", "Knasty Knight", OpponentTier.MAJOR, "Moon Palace", 850, 112, 54, 98, MorphinGold),
                ),
                rewardCoins = 300,
                rewardCrystals = 36,
                rewardKeys = 1,
                rewardPassXp = 95,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 220,
                firstThreeStarCrystals = 25,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_dragonzord_m2",
                chapterId = DRAGONZORD_CAMPAIGN_ID,
                missionCode = "DZ-2",
                missionIndex = 1,
                title = "Resonance of the Dragon Flute",
                subtitle = "Defeat Scorpina and Goldar before they corrupt the Dragon Dagger's acoustic beacon.",
                recommendedPower = 730,
                recommendedLevel = 13,
                customBackdropResId = R.drawable.img_expedition_bg_coastal_wind_cliffs,
                opponents = listOf(
                    CampaignOpponentDef("dz_super_putty", "Super Putty Sentinel", OpponentTier.MINOR, "Moon Palace", 640, 94, 48, 96, Color(0xFF64748B)),
                    CampaignOpponentDef("dz_scorpina", "Scorpina", OpponentTier.MAJOR, "Moon Palace", 980, 126, 62, 102, MorphinGold),
                    CampaignOpponentDef("dz_goldar", "Goldar", OpponentTier.BOSS, "Moon Palace", 1180, 142, 72, 104, MorphinGold),
                ),
                rewardCoins = 400,
                rewardCrystals = 46,
                rewardKeys = 1,
                rewardPassXp = 125,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 290,
                firstThreeStarCrystals = 35,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = DRAGONZORD_FINAL_MISSION_ID,
                chapterId = DRAGONZORD_CAMPAIGN_ID,
                missionCode = "DZ-3",
                missionIndex = 2,
                title = "Awakening From the Depths",
                subtitle = "Defeat Evil Green Clone & Giant Cyclopsis Dreadnought to directly unlock the Dragonzord (Lv. 1 • 1★)!",
                recommendedPower = 900,
                recommendedLevel = 19,
                customBackdropResId = R.drawable.img_expedition_bg_subcraft_vault,
                opponents = listOf(
                    CampaignOpponentDef("dz_putty_elite", "Z-Putty Vanguard", OpponentTier.MINOR, "Moon Palace", 680, 100, 52, 100, Color(0xFF475569)),
                    CampaignOpponentDef("dz_dramole", "Dramole Commander", OpponentTier.MAJOR, "Moon Palace", 1100, 140, 68, 104, Color(0xFF10B981)),
                    CampaignOpponentDef("dz_clone", "Dark Dragon Warlord", OpponentTier.BOSS, "Moon Palace", 1500, 164, 82, 110, Color(0xFF10B981)),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "dz_giant_cyclopsis",
                    name = "Cyclopsis Harbor Titan",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Moon Palace",
                    hp = 2820,
                    atk = 238,
                    def = 126,
                    spd = 100,
                    color = Color(0xFF10B981),
                ),
                rewardCoins = 550,
                rewardCrystals = 72,
                rewardKeys = 2,
                rewardPassXp = 165,
                rewardAlloys = 5,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 410,
                firstThreeStarCrystals = 55,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef("chest_sp_dragonzord_3", DRAGONZORD_CAMPAIGN_ID, 3, "Emerald Crest Cache", 450, 50, 1, 3, "", 0),
            ChapterStarChestDef("chest_sp_dragonzord_6", DRAGONZORD_CAMPAIGN_ID, 6, "Tail Drill Alloy Vault", 760, 85, 2, 5, "", 0),
            ChapterStarChestDef("chest_sp_dragonzord_9", DRAGONZORD_CAMPAIGN_ID, 9, "Dragon Dagger Reliquary", 1220, 150, 3, 8, DRAGONZORD_ID, 10, isZordShard = true),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val dragonzordShardFarmMission: CampaignMissionDef = CampaignMissionDef(
        id = DRAGONZORD_SHARD_FARM_MISSION_ID,
        chapterId = DRAGONZORD_CAMPAIGN_ID,
        missionCode = "DZ-FARM",
        missionIndex = 3,
        title = "Repeatable: Dragonzord Harbor Shard Trial",
        subtitle = "Unlocked after DZ-3! Replay up to 3 times per day to farm +8 Dragonzord Shards per clear.",
        recommendedPower = 920,
        recommendedLevel = 20,
        customBackdropResId = R.drawable.img_expedition_bg_coastal_wind_cliffs,
        opponents = listOf(
            CampaignOpponentDef("dzf_putty", "Tidal Z-Putty", OpponentTier.MINOR, "Moon Palace", 650, 98, 50, 100, Color(0xFF64748B)),
            CampaignOpponentDef("dzf_goldar_lt", "Goldar Harbor Enforcer", OpponentTier.MAJOR, "Moon Palace", 1050, 136, 66, 104, MorphinGold),
        ),
        giantBoss = CampaignOpponentDef(
            id = "dzf_giant_mutitus",
            name = "Mutitus Coastal Behemoth",
            tier = OpponentTier.GIANT_BOSS,
            faction = "Moon Palace",
            hp = 2700,
            atk = 230,
            def = 122,
            spd = 98,
            color = Color(0xFF10B981),
        ),
        rewardCoins = 430,
        rewardCrystals = 36,
        rewardKeys = 1,
        rewardPassXp = 125,
        rewardAlloys = 4,
        rewardShardTargetId = DRAGONZORD_ID,
        rewardShardAmount = 8,
        isZordShardReward = true,
        firstThreeStarCoins = 250,
        firstThreeStarCrystals = 30,
        firstThreeStarShards = 0,
    )

    val dragonzordEvent: ZordEventCampaignDef = ZordEventCampaignDef(
        id = DRAGONZORD_CAMPAIGN_ID,
        featuredZordId = DRAGONZORD_ID,
        eventBadge = "ZORD EVENT • DRAGONZORD",
        bannerRes = R.drawable.img_event_banner_dragonzord,
        accentColor = Color(0xFF10B981),
        chapter = dragonzordCampaign,
        finalUnlockMissionId = DRAGONZORD_FINAL_MISSION_ID,
        shardFarmMission = dragonzordShardFarmMission,
        shardFarmRewardAmount = 8,
        baseUnlockSpec = BaseZordUnlockSpec(
            level = 1L,
            stars = 1L,
            prestigeLevel = 0L,
            reactorTier = 1L,
            chassisTier = 1L,
        ),
        unlockSummary = "Complete Stage DZ-3 to directly unlock Dragonzord (Lv. 1 • 1★ • No Shard Gate), then farm Stage DZ-FARM (3 completions/day) for 5-Star & Prestige shards! Enables Dragonzord Battle Mode & Mega Dragonzord combinations.",
    )

    val megaWingerCampaign: CampaignChapterDef = CampaignChapterDef(
        id = MEGA_WINGER_CAMPAIGN_ID,
        chapterNumber = 0,
        title = "Silver Wings of KO-35: Mega Winger Deployment",
        eraLabel = "IN SPACE • ZORD RECRUITMENT EVENT",
        villainFaction = "Astronema's Orbital Armada",
        synopsis = "Scramble from the Rebel Hangar on KO-35! Repel Darkonda's Velocifighter squadron and complete Stage MW-3 to directly unlock Zhane's Mega Winger at Base Rank (Lv. 1 • 1★ • Fighter & Warrior Modes), then replay Stage MW-FARM (3/day) for Mega Winger Shards.",
        requiredPreviousStars = 0,
        prerequisiteBossMissionId = null,
        accentColor = CyberCyan,
        missions = listOf(
            CampaignMissionDef(
                id = "special_mega_winger_m1",
                chapterId = MEGA_WINGER_CAMPAIGN_ID,
                missionCode = "MW-1",
                missionIndex = 0,
                title = "KO-35 Orbital Perimeter",
                subtitle = "Intercept Quantron Velocifighter pilots targeting the Mega Winger launch bay.",
                recommendedPower = 580,
                recommendedLevel = 9,
                customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
                opponents = listOf(
                    CampaignOpponentDef("mw_quantron_1", "Quantron Wing Pilot", OpponentTier.MINOR, "Dark Fortress", 540, 82, 40, 96, Color(0xFF64748B)),
                    CampaignOpponentDef("mw_quantron_2", "Quantron Gunner", OpponentTier.MINOR, "Dark Fortress", 560, 86, 42, 98, Color(0xFF475569)),
                    CampaignOpponentDef("mw_corruptor", " psycho Flight Ace", OpponentTier.MAJOR, "Dark Fortress", 870, 114, 56, 102, CyberCyan),
                ),
                rewardCoins = 310,
                rewardCrystals = 38,
                rewardKeys = 1,
                rewardPassXp = 100,
                rewardAlloys = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 230,
                firstThreeStarCrystals = 26,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = "special_mega_winger_m2",
                chapterId = MEGA_WINGER_CAMPAIGN_ID,
                missionCode = "MW-2",
                missionIndex = 1,
                title = "Dark Fortress Dogfight",
                subtitle = "Break through Elgar and Darkonda's orbital blockade to power the Winger Cannon.",
                recommendedPower = 750,
                recommendedLevel = 14,
                customBackdropResId = R.drawable.img_bg_cutscene_megaship_bridge,
                opponents = listOf(
                    CampaignOpponentDef("mw_craterite", "Craterite Boarding Pod", OpponentTier.MINOR, "Dark Fortress", 650, 96, 48, 98, Color(0xFF6366F1)),
                    CampaignOpponentDef("mw_elgar", "Elgar Sky Raider", OpponentTier.MAJOR, "Dark Fortress", 990, 128, 62, 102, MorphinGold),
                    CampaignOpponentDef("mw_darkonda", "Darkonda", OpponentTier.BOSS, "Dark Fortress", 1200, 144, 72, 106, RangerCrimson),
                ),
                rewardCoins = 410,
                rewardCrystals = 48,
                rewardKeys = 1,
                rewardPassXp = 130,
                rewardAlloys = 4,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 300,
                firstThreeStarCrystals = 36,
                firstThreeStarShards = 0,
            ),
            CampaignMissionDef(
                id = MEGA_WINGER_FINAL_MISSION_ID,
                chapterId = MEGA_WINGER_CAMPAIGN_ID,
                missionCode = "MW-3",
                missionIndex = 2,
                title = "Flight of the Mega Winger",
                subtitle = "Defeat Ecliptor & Giant Darkonda Super-Mutant to directly unlock the Mega Winger (Lv. 1 • 1★)!",
                recommendedPower = 920,
                recommendedLevel = 19,
                customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
                opponents = listOf(
                    CampaignOpponentDef("mw_quantron_ace", "Quantron Royal Guard", OpponentTier.MINOR, "Dark Fortress", 690, 102, 52, 102, Color(0xFF475569)),
                    CampaignOpponentDef("mw_psycho_silver", "Psycho Silver Echo", OpponentTier.MAJOR, "Dark Fortress", 1120, 142, 70, 108, CyberCyan),
                    CampaignOpponentDef("mw_ecliptor", "Cyber-Ecliptor", OpponentTier.BOSS, "Dark Fortress", 1520, 166, 84, 112, Color(0xFF10B981)),
                ),
                giantBoss = CampaignOpponentDef(
                    id = "mw_giant_darkonda",
                    name = "Giant Darkonda Orbital Mutant",
                    tier = OpponentTier.GIANT_BOSS,
                    faction = "Dark Fortress",
                    hp = 2860,
                    atk = 240,
                    def = 128,
                    spd = 104,
                    color = CyberCyan,
                ),
                rewardCoins = 560,
                rewardCrystals = 75,
                rewardKeys = 2,
                rewardPassXp = 170,
                rewardAlloys = 6,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
                firstThreeStarCoins = 420,
                firstThreeStarCrystals = 58,
                firstThreeStarShards = 0,
            ),
        ),
        starChests = listOf(
            ChapterStarChestDef("chest_sp_megawinger_3", MEGA_WINGER_CAMPAIGN_ID, 3, "KO-35 Thruster Cache", 450, 50, 1, 3, "", 0),
            ChapterStarChestDef("chest_sp_megawinger_6", MEGA_WINGER_CAMPAIGN_ID, 6, "Winger Cannon Alloy Vault", 780, 88, 2, 5, "", 0),
            ChapterStarChestDef("chest_sp_megawinger_9", MEGA_WINGER_CAMPAIGN_ID, 9, "Silver Digimorpher Reliquary", 1250, 150, 3, 8, MEGA_WINGER_ID, 10, isZordShard = true),
        ),
        starsPerStage = PerformanceRatingConfig.MAX_STARS,
    )

    val megaWingerShardFarmMission: CampaignMissionDef = CampaignMissionDef(
        id = MEGA_WINGER_SHARD_FARM_MISSION_ID,
        chapterId = MEGA_WINGER_CAMPAIGN_ID,
        missionCode = "MW-FARM",
        missionIndex = 3,
        title = "Repeatable: Mega Winger Orbital Shard Trial",
        subtitle = "Unlocked after MW-3! Replay up to 3 times per day to farm +8 Mega Winger Shards per clear.",
        recommendedPower = 940,
        recommendedLevel = 20,
        customBackdropResId = R.drawable.img_terra_venture_exterior,
        opponents = listOf(
            CampaignOpponentDef("mwf_quantron", "Quantron Interceptor", OpponentTier.MINOR, "Dark Fortress", 660, 100, 50, 102, Color(0xFF64748B)),
            CampaignOpponentDef("mwf_ecliptor_lt", "Dark Fortress Wing Commander", OpponentTier.MAJOR, "Dark Fortress", 1060, 138, 66, 106, CyberCyan),
        ),
        giantBoss = CampaignOpponentDef(
            id = "mwf_giant_tankenstein",
            name = "Tankenstein Orbital Dreadnought",
            tier = OpponentTier.GIANT_BOSS,
            faction = "Dark Fortress",
            hp = 2740,
            atk = 232,
            def = 124,
            spd = 100,
            color = CyberCyan,
        ),
        rewardCoins = 435,
        rewardCrystals = 38,
        rewardKeys = 1,
        rewardPassXp = 128,
        rewardAlloys = 4,
        rewardShardTargetId = MEGA_WINGER_ID,
        rewardShardAmount = 8,
        isZordShardReward = true,
        firstThreeStarCoins = 260,
        firstThreeStarCrystals = 30,
        firstThreeStarShards = 0,
    )

    val megaWingerEvent: ZordEventCampaignDef = ZordEventCampaignDef(
        id = MEGA_WINGER_CAMPAIGN_ID,
        featuredZordId = MEGA_WINGER_ID,
        eventBadge = "ZORD EVENT • MEGA WINGER",
        bannerRes = R.drawable.img_event_banner_mega_winger,
        accentColor = CyberCyan,
        chapter = megaWingerCampaign,
        finalUnlockMissionId = MEGA_WINGER_FINAL_MISSION_ID,
        shardFarmMission = megaWingerShardFarmMission,
        shardFarmRewardAmount = 8,
        baseUnlockSpec = BaseZordUnlockSpec(
            level = 1L,
            stars = 1L,
            prestigeLevel = 0L,
            reactorTier = 1L,
            chassisTier = 1L,
        ),
        unlockSummary = "Complete Stage MW-3 to directly unlock Mega Winger (Lv. 1 • 1★ • No Shard Gate), then farm Stage MW-FARM (3 completions/day) for 5-Star & Prestige shards! Supports Winged Mega Voyager in-combat fusion.",
    )

    /**
     * Master list of all Character Unlock Event Campaigns displayed in the Events Tab.
     */
    val eventCampaigns: List<CharacterEventCampaignDef> = listOf(
        inSpaceSilverEvent,
        ninjorEvent,
        mmprPinkEvent,
        zeoAuricEvent,
        magnaDefenderEvent,
    )

    /**
     * Master list of all Zord Unlock Event Campaigns displayed in the Events Tab.
     */
    val zordEventCampaigns: List<ZordEventCampaignDef> = listOf(
        redDragonThunderZordEvent,
        condorGalactazordEvent,
        whiteFalconZordEvent,
        dragonzordEvent,
        megaWingerEvent,
    )

    fun isZordEventUnlockedForProfile(event: ZordEventCampaignDef, profile: PlayerProfile): Boolean {
        val reqAct = event.requiresActCompletionId ?: return true
        return EarthPrimeCampaignCatalog.isActStoryCompleted(profile, reqAct)
    }

    val eventRangerIds: Set<String> = eventCampaigns.map { it.featuredRangerId }.toSet() + EarthPrimeCampaignCatalog.DAIRANGER_RED_ID
    val eventZordIds: Set<String> = zordEventCampaigns.map { it.featuredZordId }.toSet()

    fun findEventById(eventId: String): CharacterEventCampaignDef? =
        eventCampaigns.find { it.id == eventId }

    fun findEventByFinalMissionId(missionId: String): CharacterEventCampaignDef? =
        eventCampaigns.find { it.finalUnlockMissionId == missionId }

    fun findZordEventById(eventId: String): ZordEventCampaignDef? =
        zordEventCampaigns.find { it.id == eventId }

    fun findZordEventByFinalMissionId(missionId: String): ZordEventCampaignDef? =
        zordEventCampaigns.find { it.finalUnlockMissionId == missionId }

    fun findZordEventByShardFarmMissionId(missionId: String): ZordEventCampaignDef? =
        zordEventCampaigns.find { it.shardFarmMission.id == missionId }

    val allEventCampaignMissionIds: Set<String> by lazy {
        (eventCampaigns.flatMap { it.chapter.missions } +
            zordEventCampaigns.flatMap { it.chapter.missions })
            .map { it.id }
            .toSet()
    }

    val permanentPostActMissionIds: Set<String> by lazy {
        zordEventCampaigns
            .filter { it.isPermanentPostActEvent }
            .flatMap { it.chapter.missions + it.shardFarmMission }
            .map { it.id }
            .toSet()
    }

    val limitedRotatingEventMissionIds: Set<String> by lazy {
        (eventCampaigns.flatMap { it.chapter.missions } +
            zordEventCampaigns.filter { !it.isPermanentPostActEvent }.flatMap { it.chapter.missions })
            .map { it.id }
            .toSet()
    }

    fun isEventCampaignMissionId(missionId: String): Boolean =
        missionId in allEventCampaignMissionIds

    fun isPermanentPostActMissionId(missionId: String): Boolean =
        missionId in permanentPostActMissionIds

    fun isLimitedRotatingEventMissionId(missionId: String): Boolean =
        missionId in limitedRotatingEventMissionIds

    fun findMissionById(missionId: String): CampaignMissionDef? =
        eventCampaigns.asSequence().flatMap { it.chapter.missions.asSequence() }.find { it.id == missionId }
            ?: zordEventCampaigns.asSequence().flatMap {
                (it.chapter.missions + it.shardFarmMission).asSequence()
            }.find { it.id == missionId }

    fun findChestById(chestId: String): ChapterStarChestDef? =
        eventCampaigns.asSequence().flatMap { it.chapter.starChests.asSequence() }.find { it.id == chestId }
            ?: zordEventCampaigns.asSequence().flatMap { it.chapter.starChests.asSequence() }.find { it.id == chestId }

    fun findChapterById(chapterId: String): CampaignChapterDef? =
        eventCampaigns.find { it.chapter.id == chapterId }?.chapter
            ?: zordEventCampaigns.find { it.chapter.id == chapterId }?.chapter

    fun earnedStarsForStage(missionId: String, profile: PlayerProfile): Int =
        CampaignCatalog.earnedStarsForMission(missionId, profile.missionStars, profile.activityBestStars)

    fun bestScoreForStage(missionId: String, profile: PlayerProfile): Int =
        (profile.activityBestScores[PerformanceRatingConfig.storyRecordKey(missionId, StoryDifficulty.NORMAL)] ?: 0L)
            .toInt()
            .coerceIn(0, PerformanceRatingConfig.MAX_SCORE)

    fun isStageUnlocked(
        event: CharacterEventCampaignDef,
        mission: CampaignMissionDef,
        missionStars: Map<String, Long>,
    ): Boolean {
        if (mission.missionIndex <= 0) return true
        val prev = event.chapter.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return CampaignCatalog.earnedStarsForMission(prev.id, missionStars) >= 1
    }

    fun isStageUnlocked(
        event: CharacterEventCampaignDef,
        mission: CampaignMissionDef,
        profile: PlayerProfile,
    ): Boolean {
        if (mission.missionIndex <= 0) return true
        val prev = event.chapter.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return earnedStarsForStage(prev.id, profile) >= 1
    }

    fun isZordEventStageUnlocked(
        event: ZordEventCampaignDef,
        mission: CampaignMissionDef,
        missionStars: Map<String, Long>,
    ): Boolean {
        if (mission.id == event.shardFarmMission.id) {
            return isZordEventFinalBossCleared(event, missionStars)
        }
        if (mission.missionIndex <= 0) return true
        val prev = event.chapter.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return CampaignCatalog.earnedStarsForMission(prev.id, missionStars) >= 1
    }

    fun isZordEventStageUnlocked(
        event: ZordEventCampaignDef,
        mission: CampaignMissionDef,
        profile: PlayerProfile,
    ): Boolean {
        if (mission.id == event.shardFarmMission.id) {
            return isZordEventFinalBossCleared(event, profile)
        }
        if (mission.missionIndex <= 0) return true
        val prev = event.chapter.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return earnedStarsForStage(prev.id, profile) >= 1
    }

    fun isZordEventFinalBossCleared(event: ZordEventCampaignDef, missionStars: Map<String, Long>): Boolean =
        CampaignCatalog.earnedStarsForMission(event.finalUnlockMissionId, missionStars) >= 1

    fun isZordEventFinalBossCleared(event: ZordEventCampaignDef, profile: PlayerProfile): Boolean =
        earnedStarsForStage(event.finalUnlockMissionId, profile) >= 1

    fun earnedStars(event: ZordEventCampaignDef, missionStars: Map<String, Long>): Int =
        CampaignCatalog.chapterEarnedStars(event.chapter, missionStars)

    fun earnedStars(event: ZordEventCampaignDef, profile: PlayerProfile): Int =
        CampaignCatalog.chapterEarnedStars(event.chapter, profile.missionStars, profile.activityBestStars)

    fun earnedStarsForZordEvent(missionStars: Map<String, Long>, event: ZordEventCampaignDef): Int =
        earnedStars(event, missionStars)

    fun completedStageCount(event: ZordEventCampaignDef, missionStars: Map<String, Long>): Int =
        event.chapter.missions.count { CampaignCatalog.earnedStarsForMission(it.id, missionStars) >= 1 }

    fun completedStageCount(event: ZordEventCampaignDef, profile: PlayerProfile): Int =
        event.chapter.missions.count { earnedStarsForStage(it.id, profile) >= 1 }

    fun isChestClaimable(
        event: ZordEventCampaignDef,
        chest: ChapterStarChestDef,
        missionStars: Map<String, Long>,
        claimedChests: List<String>,
        activityBestStars: Map<String, Long> = emptyMap(),
    ): Boolean {
        if (chest.id in claimedChests) return false
        return CampaignCatalog.chapterEarnedStars(event.chapter, missionStars, activityBestStars) >= chest.requiredStars
    }

    fun isStageUnlocked(mission: CampaignMissionDef, missionStars: Map<String, Long>): Boolean =
        isStageUnlocked(inSpaceSilverEvent, mission, missionStars)

    fun earnedStars(event: CharacterEventCampaignDef, missionStars: Map<String, Long>): Int =
        CampaignCatalog.chapterEarnedStars(event.chapter, missionStars)

    fun earnedStars(event: CharacterEventCampaignDef, profile: PlayerProfile): Int =
        CampaignCatalog.chapterEarnedStars(event.chapter, profile.missionStars, profile.activityBestStars)

    fun earnedStars(missionStars: Map<String, Long>): Int =
        earnedStars(inSpaceSilverEvent, missionStars)

    fun totalEarnedEventStars(profile: PlayerProfile): Int =
        eventCampaigns.sumOf { earnedStars(it, profile) } +
            zordEventCampaigns.sumOf { earnedStars(it, profile) }

    fun completedStageCount(event: CharacterEventCampaignDef, missionStars: Map<String, Long>): Int =
        event.chapter.missions.count { CampaignCatalog.earnedStarsForMission(it.id, missionStars) >= 1 }

    fun completedStageCount(event: CharacterEventCampaignDef, profile: PlayerProfile): Int =
        event.chapter.missions.count { earnedStarsForStage(it.id, profile) >= 1 }

    fun completedStageCount(missionStars: Map<String, Long>): Int =
        completedStageCount(inSpaceSilverEvent, missionStars)

    fun isFinalBossCleared(event: CharacterEventCampaignDef, missionStars: Map<String, Long>): Boolean =
        CampaignCatalog.earnedStarsForMission(event.finalUnlockMissionId, missionStars) >= 1

    fun isFinalBossCleared(event: CharacterEventCampaignDef, profile: PlayerProfile): Boolean =
        earnedStarsForStage(event.finalUnlockMissionId, profile) >= 1

    fun isFinalBossCleared(missionStars: Map<String, Long>): Boolean =
        isFinalBossCleared(inSpaceSilverEvent, missionStars)

    fun isChestClaimable(
        event: CharacterEventCampaignDef,
        chest: ChapterStarChestDef,
        missionStars: Map<String, Long>,
        claimedChests: List<String>,
        activityBestStars: Map<String, Long> = emptyMap(),
    ): Boolean {
        if (chest.id in claimedChests) return false
        return CampaignCatalog.chapterEarnedStars(event.chapter, missionStars, activityBestStars) >= chest.requiredStars
    }

    fun isChestClaimable(
        chest: ChapterStarChestDef,
        missionStars: Map<String, Long>,
        claimedChests: List<String>,
    ): Boolean = isChestClaimable(inSpaceSilverEvent, chest, missionStars, claimedChests)
}
