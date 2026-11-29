package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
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

    const val WHITE_FALCON_ZORD_ID = "zord_white_falcon"
    const val WHITE_FALCON_CAMPAIGN_ID = "sp_zord_white_falcon"
    const val WHITE_FALCON_FINAL_MISSION_ID = "special_white_falcon_m3"
    const val WHITE_FALCON_SHARD_FARM_MISSION_ID = "special_white_falcon_shard_farm"

    const val RED_DRAGON_ZORD_ID = EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID
    const val RED_DRAGON_CAMPAIGN_ID = EarthPrimeCampaignCatalog.RED_DRAGON_EVENT_ID
    const val RED_DRAGON_FINAL_MISSION_ID = "special_red_dragon_m3"
    const val RED_DRAGON_SHARD_FARM_MISSION_ID = "special_red_dragon_shard_farm"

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
    )

    val inSpaceSilverEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = CAMPAIGN_ID,
        featuredRangerId = FEATURED_RANGER_ID,
        eventBadge = "CHARACTER EVENT • IN SPACE SILVER",
        bannerRes = R.drawable.img_pixel_events_banner,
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
    )

    val ninjorEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = NINJOR_CAMPAIGN_ID,
        featuredRangerId = NINJOR_RANGER_ID,
        eventBadge = "CHARACTER EVENT • TEMPLE OF POWER",
        bannerRes = R.drawable.img_pixel_command_backdrop,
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
    )

    val mmprPinkEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = MMPR_PINK_CAMPAIGN_ID,
        featuredRangerId = MMPR_PINK_RANGER_ID,
        eventBadge = "CHARACTER EVENT • MMPR PINK RANGER",
        bannerRes = R.drawable.img_pixel_pass_banner,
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
    )

    val zeoAuricEvent: CharacterEventCampaignDef = CharacterEventCampaignDef(
        id = AURIC_CAMPAIGN_ID,
        featuredRangerId = AURIC_RANGER_ID,
        eventBadge = "CHARACTER EVENT • AURIC THE CONQUEROR",
        bannerRes = R.drawable.img_pixel_events_banner,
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
        bannerRes = R.drawable.img_pixel_arena_cityscape,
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
        bannerRes = R.drawable.img_campaign_act1_poster,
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
        unlockSummary = "Unlocks permanently after completing Earth Prime Act I! Clear Stage RD-3 to permanently acquire Red Dragon Thunder Zord (Dragon Form & Warrior Mode via In-Combat Mode Change), then replay RD-FARM anytime.",
        requiresActCompletionId = EarthPrimeCampaignCatalog.ACT_1_ID,
        isPermanentPostActEvent = true,
    )

    /**
     * Master list of all Character Unlock Event Campaigns displayed in the Events Tab.
     */
    val eventCampaigns: List<CharacterEventCampaignDef> = listOf(
        inSpaceSilverEvent,
        ninjorEvent,
        mmprPinkEvent,
        zeoAuricEvent,
    )

    /**
     * Master list of all Zord Unlock Event Campaigns displayed in the Events Tab.
     */
    val zordEventCampaigns: List<ZordEventCampaignDef> = listOf(
        redDragonThunderZordEvent,
        whiteFalconZordEvent,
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

    fun isStageUnlocked(
        event: CharacterEventCampaignDef,
        mission: CampaignMissionDef,
        missionStars: Map<String, Long>,
    ): Boolean {
        if (mission.missionIndex <= 0) return true
        val prev = event.chapter.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return CampaignCatalog.earnedStarsForMission(prev.id, missionStars) >= 1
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

    fun isZordEventFinalBossCleared(event: ZordEventCampaignDef, missionStars: Map<String, Long>): Boolean =
        CampaignCatalog.earnedStarsForMission(event.finalUnlockMissionId, missionStars) >= 1

    fun earnedStars(event: ZordEventCampaignDef, missionStars: Map<String, Long>): Int =
        CampaignCatalog.chapterEarnedStars(event.chapter, missionStars)

    fun earnedStarsForZordEvent(missionStars: Map<String, Long>, event: ZordEventCampaignDef): Int =
        earnedStars(event, missionStars)

    fun completedStageCount(event: ZordEventCampaignDef, missionStars: Map<String, Long>): Int =
        event.chapter.missions.count { CampaignCatalog.earnedStarsForMission(it.id, missionStars) >= 1 }

    fun isChestClaimable(
        event: ZordEventCampaignDef,
        chest: ChapterStarChestDef,
        missionStars: Map<String, Long>,
        claimedChests: List<String>,
    ): Boolean {
        if (chest.id in claimedChests) return false
        return earnedStars(event, missionStars) >= chest.requiredStars
    }

    fun isStageUnlocked(mission: CampaignMissionDef, missionStars: Map<String, Long>): Boolean =
        isStageUnlocked(inSpaceSilverEvent, mission, missionStars)

    fun earnedStars(event: CharacterEventCampaignDef, missionStars: Map<String, Long>): Int =
        CampaignCatalog.chapterEarnedStars(event.chapter, missionStars)

    fun earnedStars(missionStars: Map<String, Long>): Int =
        earnedStars(inSpaceSilverEvent, missionStars)

    fun completedStageCount(event: CharacterEventCampaignDef, missionStars: Map<String, Long>): Int =
        event.chapter.missions.count { CampaignCatalog.earnedStarsForMission(it.id, missionStars) >= 1 }

    fun completedStageCount(missionStars: Map<String, Long>): Int =
        completedStageCount(inSpaceSilverEvent, missionStars)

    fun isFinalBossCleared(event: CharacterEventCampaignDef, missionStars: Map<String, Long>): Boolean =
        CampaignCatalog.earnedStarsForMission(event.finalUnlockMissionId, missionStars) >= 1

    fun isFinalBossCleared(missionStars: Map<String, Long>): Boolean =
        isFinalBossCleared(inSpaceSilverEvent, missionStars)

    fun isChestClaimable(
        event: CharacterEventCampaignDef,
        chest: ChapterStarChestDef,
        missionStars: Map<String, Long>,
        claimedChests: List<String>,
    ): Boolean {
        if (chest.id in claimedChests) return false
        return earnedStars(event, missionStars) >= chest.requiredStars
    }

    fun isChestClaimable(
        chest: ChapterStarChestDef,
        missionStars: Map<String, Long>,
        claimedChests: List<String>,
    ): Boolean = isChestClaimable(inSpaceSilverEvent, chest, missionStars, claimedChests)
}
