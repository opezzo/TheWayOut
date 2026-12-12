package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

enum class MaterialFarmType(val label: String, val shortBadge: String) {
    POWER_COINS("Power Coins", "COINS"),
    UPGRADE_CORES("Upgrade Cores", "CORES"),
    ZORD_ALLOY_XA("Zord Alloy", "ZORD ALLOY"),
    ZORD_MATERIALS("Zord Materials X/Y/Z", "MAT X/Y/Z"),
    MORPHIN_SUPPLY("Morphin Crystals & Keys", "SUPPLY"),
    GRID_CREDS("Grid Creds", "GRID CREDS"),
}

/**
 * Dedicated Material Farming Event (for non-Ranger-Crystal resources) hosted in the Events tab.
 * Uses the exact same daily-limit mechanics (3 runs/day, UTC midnight reset) as Color Crystal Trials.
 */
data class MaterialFarmingEventDef(
    val id: String,
    val materialType: MaterialFarmType,
    val title: String,
    val subtitle: String,
    val rewardSummary: String,
    val accentColor: Color,
    val maxDailyRuns: Int = ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL,
    val missionDef: MissionDef,
)

/**
 * Permanent, repeatable Post-Event Character Crystal Farming mission unlocked after clearing
 * a Character Event Campaign (e.g. In Space Silver or Ninjor).
 * Features a dedicated separate reward pool and a daily completion limit (UTC midnight reset).
 */
data class PostEventFarmingMissionDef(
    val id: String,
    val eventCampaignId: String,
    val requiredClearMissionId: String,
    val featuredRangerId: String,
    val title: String,
    val subtitle: String,
    val rewardPoolLabel: String,
    val accentColor: Color,
    val maxDailyRuns: Int = ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL,
    val missionDef: MissionDef,
)

object MaterialFarmingCatalog {

    const val SPACE_SILVER_FARM_MISSION_ID = "post_event_farm_in_space_silver"
    const val NINJOR_FARM_MISSION_ID = "post_event_farm_mmpr_ninjor"
    const val MMPR_PINK_FARM_MISSION_ID = "post_event_farm_mmpr_pink"
    const val AURIC_FARM_MISSION_ID = "post_event_farm_zeo_auric"
    const val MAGNA_DEFENDER_FARM_MISSION_ID = "post_event_farm_magna_defender"

    val materialEvents: List<MaterialFarmingEventDef> = listOf(
        MaterialFarmingEventDef(
            id = "mat_farm_power_coins",
            materialType = MaterialFarmType.POWER_COINS,
            title = "Angel Grove Treasury Vault",
            subtitle = "6v6 Grid • High-yield Power Coin & Morphin reserve raid",
            rewardSummary = "+1,250 Power Coins • +20 Morphin Crystals • +12 Grid Creds • +2 Upgrade Cores • +38 Pass XP",
            accentColor = MorphinGold,
            missionDef = MissionDef(
                id = "mat_farm_power_coins",
                title = "Angel Grove Treasury Vault",
                subtitle = "Material Event • Power Coin Vault Defense",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 520,
                recommendedLevel = 6,
                enemies = listOf(
                    EnemyTemplate("mf_coin_1", "Vault Putty Guard", false, 520, 74, 34, 84, MorphinGold, OpponentTier.MINOR),
                    EnemyTemplate("mf_coin_2", "Gilded Cogsman", false, 640, 86, 44, 90, MorphinGold, OpponentTier.MAJOR),
                    EnemyTemplate("mf_coin_3", "Vault Putty Striker", false, 520, 76, 34, 86, RangerCrimson, OpponentTier.MINOR),
                    EnemyTemplate("mf_coin_4", "Coin Drone Alpha", false, 480, 82, 30, 94, CyberCyan, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 1250,
                rewardCrystals = 20,
                rewardKeys = 0,
                rewardPassXp = 38,
                rewardAlloys = 0,
                rewardCores = 2,
                rewardGridCreds = 12,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
            ),
        ),
        MaterialFarmingEventDef(
            id = "mat_farm_upgrade_cores",
            materialType = MaterialFarmType.UPGRADE_CORES,
            title = "Command Center Core Foundry",
            subtitle = "6v6 Grid • Refine Upgrade Cores for Ranger & Zord systems",
            rewardSummary = "+10 Upgrade Cores • +320 Power Coins • +20 Morphin Crystals • +12 Grid Creds • +40 Pass XP",
            accentColor = CyberCyan,
            missionDef = MissionDef(
                id = "mat_farm_upgrade_cores",
                title = "Command Center Core Foundry",
                subtitle = "Material Event • Upgrade Core Refinery",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 650,
                recommendedLevel = 11,
                enemies = listOf(
                    EnemyTemplate("mf_core_1", "Foundry Krybot A", false, 600, 84, 42, 88, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("mf_core_2", "Core Sentinel", false, 780, 96, 52, 92, RangerBlue, OpponentTier.MAJOR),
                    EnemyTemplate("mf_core_3", "Foundry Krybot B", false, 600, 84, 42, 90, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("mf_core_4", "Arc Disruptor", false, 540, 92, 36, 98, ShadowViolet, OpponentTier.MINOR),
                    EnemyTemplate("mf_core_5", "Plasma Turret", false, 560, 94, 38, 95, MorphinGold, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 320,
                rewardCrystals = 20,
                rewardKeys = 0,
                rewardPassXp = 40,
                rewardAlloys = 0,
                rewardCores = 10,
                rewardGridCreds = 12,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
            ),
        ),
        MaterialFarmingEventDef(
            id = "mat_farm_xazord_crystals",
            materialType = MaterialFarmType.ZORD_ALLOY_XA,
            title = "Zord Alloy Quarry",
            subtitle = "6v6 Grid • Mine Zord Alloys for Zord Ranks 1–100 & Passives",
            rewardSummary = "+12 Zord Alloy • +350 Power Coins • +3 Upgrade Cores • +20 Morphin Crystals • +42 Pass XP",
            accentColor = MorphinGold,
            missionDef = MissionDef(
                id = "mat_farm_xazord_crystals",
                title = "Zord Alloy Quarry",
                subtitle = "Material Event • Zord Alloy Extraction",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 790,
                recommendedLevel = 16,
                enemies = listOf(
                    EnemyTemplate("mf_xaz_1", "Quarry Tyrannodrone", false, 700, 92, 48, 88, DragonEmerald, OpponentTier.MINOR),
                    EnemyTemplate("mf_xaz_2", "Zord Alloy Colossus Drone", false, 920, 108, 58, 94, MorphinGold, OpponentTier.MAJOR),
                    EnemyTemplate("mf_xaz_3", "Quarry Excavator", false, 700, 92, 48, 90, DragonEmerald, OpponentTier.MINOR),
                    EnemyTemplate("mf_xaz_4", "Seismic Gunner", false, 620, 102, 40, 98, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("mf_xaz_5", "Alloy Warden", false, 680, 98, 46, 96, RangerCrimson, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 350,
                rewardCrystals = 20,
                rewardKeys = 0,
                rewardPassXp = 42,
                rewardAlloys = 12,
                rewardCores = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
            ),
        ),
        MaterialFarmingEventDef(
            id = "mat_farm_zord_materials",
            materialType = MaterialFarmType.ZORD_MATERIALS,
            title = "Zord Component Forge (X/Y/Z)",
            subtitle = "6v6 Grid • Harvest Zord Materials X, Y & Z for Components & Infusions",
            rewardSummary = "+10 Mat X • +10 Mat Y • +8 Mat Z • +4 Zord Alloy • +340 Power Coins • +45 Pass XP",
            accentColor = DragonEmerald,
            missionDef = MissionDef(
                id = "mat_farm_zord_materials",
                title = "Zord Component Forge (X/Y/Z)",
                subtitle = "Material Event • Zord Material X/Y/Z Refinery",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 850,
                recommendedLevel = 19,
                enemies = listOf(
                    EnemyTemplate("mf_zm_1", "Actuator Sentinel X", false, 740, 98, 50, 94, CyberCyan, OpponentTier.MAJOR),
                    EnemyTemplate("mf_zm_2", "Hyper-Alloy Warden Z", false, 1040, 114, 60, 96, ShadowViolet, OpponentTier.BOSS),
                    EnemyTemplate("mf_zm_3", "Conduit Enforcer Y", false, 740, 96, 52, 92, DragonEmerald, OpponentTier.MAJOR),
                    EnemyTemplate("mf_zm_4", "Reactor Spark Drone", false, 640, 104, 42, 102, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("mf_zm_5", "Plasma Welder Unit", false, 660, 102, 46, 98, MorphinGold, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 340,
                rewardCrystals = 20,
                rewardKeys = 0,
                rewardPassXp = 45,
                rewardAlloys = 4,
                rewardCores = 3,
                rewardMaterialX = 10,
                rewardMaterialY = 10,
                rewardMaterialZ = 8,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
            ),
        ),
        MaterialFarmingEventDef(
            id = "mat_farm_supply_cache",
            materialType = MaterialFarmType.MORPHIN_SUPPLY,
            title = "Morphin Grid Supply Run",
            subtitle = "6v6 Grid • Secure Morphin Crystals & Supply Vault Keys",
            rewardSummary = "+85 Morphin Crystals • +2 Supply Vault Keys • +300 Power Coins • +3 Upgrade Cores • +45 Pass XP",
            accentColor = ShadowViolet,
            missionDef = MissionDef(
                id = "mat_farm_supply_cache",
                title = "Morphin Grid Supply Run",
                subtitle = "Material Event • Supply Pod Convoy Recovery",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 900,
                recommendedLevel = 21,
                enemies = listOf(
                    EnemyTemplate("mf_sup_1", "Dark Quantron A", false, 760, 98, 50, 92, ShadowViolet, OpponentTier.MAJOR),
                    EnemyTemplate("mf_sup_2", "Convoy Raider Boss", false, 1020, 114, 62, 96, RangerCrimson, OpponentTier.BOSS),
                    EnemyTemplate("mf_sup_3", "Dark Quantron B", false, 760, 98, 50, 94, ShadowViolet, OpponentTier.MAJOR),
                    EnemyTemplate("mf_sup_4", "Grid Jammer", false, 640, 106, 44, 102, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("mf_sup_5", "Orbital Sniper", false, 640, 110, 42, 104, MorphinGold, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 300,
                rewardCrystals = 85,
                rewardKeys = 2,
                rewardPassXp = 45,
                rewardAlloys = 2,
                rewardCores = 3,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
            ),
        ),
        MaterialFarmingEventDef(
            id = "mat_farm_grid_creds",
            materialType = MaterialFarmType.GRID_CREDS,
            title = "Grid Creds Exchange Relay",
            subtitle = "6v6 Grid • Earn Grid Creds for the Credits Resource Exchange",
            rewardSummary = "+45 Grid Creds • +400 Power Coins • +25 Morphin Crystals • +3 Upgrade Cores • +50 Pass XP",
            accentColor = Color(0xFFFFD54F),
            missionDef = MissionDef(
                id = "mat_farm_grid_creds",
                title = "Grid Creds Exchange Relay",
                subtitle = "Material Event • Command Creds Vault Raid",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 960,
                recommendedLevel = 24,
                enemies = listOf(
                    EnemyTemplate("mf_gc_1", "Cred Vault Praetorian", false, 810, 104, 54, 96, MorphinGold, OpponentTier.MAJOR),
                    EnemyTemplate("mf_gc_2", "Arch-Broker Automaton", false, 1120, 120, 64, 100, RangerCrimson, OpponentTier.BOSS),
                    EnemyTemplate("mf_gc_3", "Cipher Guard", false, 790, 102, 54, 94, CyberCyan, OpponentTier.MAJOR),
                    EnemyTemplate("mf_gc_4", "Vault Sniper Drone", false, 680, 114, 44, 106, ShadowViolet, OpponentTier.MINOR),
                    EnemyTemplate("mf_gc_5", "Relay Escort Unit", false, 700, 108, 48, 100, DragonEmerald, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 400,
                rewardCrystals = 25,
                rewardKeys = 0,
                rewardPassXp = 50,
                rewardAlloys = 2,
                rewardCores = 3,
                rewardGridCreds = 45,
                rewardShardTargetId = "",
                rewardShardAmount = 0,
            ),
        ),
    )

    /**
     * Permanent, repeatable Post-Event Ranger Crystal Farming Missions for In Space Silver & Ninjor.
     * Separate reward pools from the main campaigns; permanently unlocked upon clearing each event's
     * final stage, subject to a daily completion limit (3/day, UTC reset).
     */
    val postEventFarmingMissions: List<PostEventFarmingMissionDef> = listOf(
        PostEventFarmingMissionDef(
            id = SPACE_SILVER_FARM_MISSION_ID,
            eventCampaignId = SpecialCampaignCatalog.CAMPAIGN_ID,
            requiredClearMissionId = SpecialCampaignCatalog.FINAL_UNLOCK_MISSION_ID,
            featuredRangerId = SpecialCampaignCatalog.FEATURED_RANGER_ID,
            title = "Space Silver Crystal Conduit",
            subtitle = "Permanent Post-Event Farm • KO-35 Silverizer Solar Crystal Pool",
            rewardPoolLabel = "+3 Gold MD • +2 Gold SM • +4 Space Silver Shards • +260 Coins",
            accentColor = CyberCyan,
            missionDef = MissionDef(
                id = SPACE_SILVER_FARM_MISSION_ID,
                title = "Space Silver Crystal Conduit",
                subtitle = "Post-Event Farm • In Space Silver Crystal Reserve",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 820,
                recommendedLevel = 17,
                enemies = listOf(
                    EnemyTemplate("pe_sv_1", "Quantron Interceptor", false, 650, 90, 46, 92, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("pe_sv_2", "Psycho Silver Echo", false, 980, 114, 58, 102, Color(0xFFE2E8F0), OpponentTier.BOSS),
                    EnemyTemplate("pe_sv_3", "Quantron Lancer", false, 650, 90, 46, 94, RangerBlue, OpponentTier.MINOR),
                    EnemyTemplate("pe_sv_4", "Craterite Marksman", false, 590, 98, 40, 98, ShadowViolet, OpponentTier.MINOR),
                    EnemyTemplate("pe_sv_5", "Dark Fortress Drone", false, 590, 96, 42, 96, MorphinGold, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 260,
                rewardCrystals = 20,
                rewardKeys = 0,
                rewardPassXp = 40,
                rewardAlloys = 1,
                rewardCores = 2,
                rewardShardTargetId = SpecialCampaignCatalog.FEATURED_RANGER_ID,
                rewardShardAmount = 4,
                isZordShardReward = false,
                rewardGemColor = GemColor.GOLD,
                rewardGemTier = GemTier.MEDIUM,
                rewardGemAmount = 3,
                bonusLowerTierGemAmount = 2,
            ),
        ),
        PostEventFarmingMissionDef(
            id = NINJOR_FARM_MISSION_ID,
            eventCampaignId = SpecialCampaignCatalog.NINJOR_CAMPAIGN_ID,
            requiredClearMissionId = SpecialCampaignCatalog.NINJOR_FINAL_MISSION_ID,
            featuredRangerId = SpecialCampaignCatalog.NINJOR_RANGER_ID,
            title = "Ninjor Temple Crystal Vault",
            subtitle = "Permanent Post-Event Farm • Desert Temple Cobalt Crystal Pool",
            rewardPoolLabel = "+3 Cobalt LG • +2 Cobalt MD • +4 Ninjor Shards • +280 Coins",
            accentColor = CyberCyan,
            missionDef = MissionDef(
                id = NINJOR_FARM_MISSION_ID,
                title = "Ninjor Temple Crystal Vault",
                subtitle = "Post-Event Farm • Ninjor Sacred Crystal Reserve",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 940,
                recommendedLevel = 21,
                enemies = listOf(
                    EnemyTemplate("pe_nj_1", "Tengu Temple Guard", false, 720, 96, 48, 94, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("pe_nj_2", "Rito Shadow General", false, 1080, 118, 60, 98, RangerCrimson, OpponentTier.BOSS),
                    EnemyTemplate("pe_nj_3", "Tengu Blade Wing", false, 720, 96, 48, 96, CyberCyan, OpponentTier.MINOR),
                    EnemyTemplate("pe_nj_4", "Temple Tengu Marksman", false, 640, 104, 42, 102, MorphinGold, OpponentTier.MINOR),
                    EnemyTemplate("pe_nj_5", "Putty Temple Warden", false, 700, 98, 52, 92, ShadowViolet, OpponentTier.MAJOR),
                ),
                giantBoss = null,
                rewardCoins = 280,
                rewardCrystals = 25,
                rewardKeys = 0,
                rewardPassXp = 42,
                rewardAlloys = 1,
                rewardCores = 2,
                rewardShardTargetId = SpecialCampaignCatalog.NINJOR_RANGER_ID,
                rewardShardAmount = 4,
                isZordShardReward = false,
                rewardGemColor = GemColor.BLUE,
                rewardGemTier = GemTier.LARGE,
                rewardGemAmount = 3,
                bonusLowerTierGemAmount = 2,
            ),
        ),
        PostEventFarmingMissionDef(
            id = MMPR_PINK_FARM_MISSION_ID,
            eventCampaignId = SpecialCampaignCatalog.MMPR_PINK_CAMPAIGN_ID,
            requiredClearMissionId = SpecialCampaignCatalog.MMPR_PINK_FINAL_MISSION_ID,
            featuredRangerId = SpecialCampaignCatalog.MMPR_PINK_RANGER_ID,
            title = "Pterodactyl Sky Crystal Sanctuary",
            subtitle = "Permanent Post-Event Farm • Power Bow Crimson Crystal Pool",
            rewardPoolLabel = "+3 Ruby MD • +2 Ruby SM • +4 MMPR Pink Shards • +270 Coins",
            accentColor = Color(0xFFF472B6),
            missionDef = MissionDef(
                id = MMPR_PINK_FARM_MISSION_ID,
                title = "Pterodactyl Sky Crystal Sanctuary",
                subtitle = "Post-Event Farm • MMPR Pink Crystal Reserve",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 760,
                recommendedLevel = 15,
                enemies = listOf(
                    EnemyTemplate("pe_pk_1", "Tenga Sky Sentry", false, 630, 88, 44, 96, ShadowViolet, OpponentTier.MINOR),
                    EnemyTemplate("pe_pk_2", "Grumble Bee Elite", false, 960, 112, 54, 104, MorphinGold, OpponentTier.BOSS),
                    EnemyTemplate("pe_pk_3", "Tenga Wing Scout", false, 610, 92, 40, 98, ShadowViolet, OpponentTier.MINOR),
                    EnemyTemplate("pe_pk_4", "Putty Sky Sniper", false, 580, 90, 42, 94, RangerCrimson, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 270,
                rewardCrystals = 22,
                rewardKeys = 0,
                rewardPassXp = 40,
                rewardAlloys = 1,
                rewardCores = 2,
                rewardShardTargetId = SpecialCampaignCatalog.MMPR_PINK_RANGER_ID,
                rewardShardAmount = 4,
                isZordShardReward = false,
                rewardGemColor = GemColor.RED,
                rewardGemTier = GemTier.MEDIUM,
                rewardGemAmount = 3,
                bonusLowerTierGemAmount = 2,
            ),
        ),
        PostEventFarmingMissionDef(
            id = AURIC_FARM_MISSION_ID,
            eventCampaignId = SpecialCampaignCatalog.AURIC_CAMPAIGN_ID,
            requiredClearMissionId = SpecialCampaignCatalog.AURIC_FINAL_MISSION_ID,
            featuredRangerId = SpecialCampaignCatalog.AURIC_RANGER_ID,
            title = "Auric Golden Pyramid Crystal Conduit",
            subtitle = "Permanent Post-Event Farm • Zeo Gold Crystal Pool",
            rewardPoolLabel = "+3 Gold LG • +2 Gold MD • +4 Auric Shards • +300 Coins",
            accentColor = MorphinGold,
            missionDef = MissionDef(
                id = AURIC_FARM_MISSION_ID,
                title = "Auric Golden Pyramid Crystal Conduit",
                subtitle = "Post-Event Farm • Auric Sacred Crystal Reserve",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 920,
                recommendedLevel = 21,
                enemies = listOf(
                    EnemyTemplate("pe_au_1", "Cog Guard Elite", false, 720, 98, 50, 96, MorphinGold, OpponentTier.MINOR),
                    EnemyTemplate("pe_au_2", "Machine Centurion Boss", false, 1100, 122, 62, 102, RangerCrimson, OpponentTier.BOSS),
                    EnemyTemplate("pe_au_3", "Super Cog Lancer", false, 720, 98, 50, 98, MorphinGold, OpponentTier.MINOR),
                    EnemyTemplate("pe_au_4", "Empire Drone Sniper", false, 650, 108, 44, 104, CyberCyan, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 300,
                rewardCrystals = 25,
                rewardKeys = 0,
                rewardPassXp = 45,
                rewardAlloys = 1,
                rewardCores = 2,
                rewardShardTargetId = SpecialCampaignCatalog.AURIC_RANGER_ID,
                rewardShardAmount = 4,
                isZordShardReward = false,
                rewardGemColor = GemColor.GOLD,
                rewardGemTier = GemTier.LARGE,
                rewardGemAmount = 3,
                bonusLowerTierGemAmount = 2,
            ),
        ),
        PostEventFarmingMissionDef(
            id = MAGNA_DEFENDER_FARM_MISSION_ID,
            eventCampaignId = SpecialCampaignCatalog.MAGNA_DEFENDER_CAMPAIGN_ID,
            requiredClearMissionId = SpecialCampaignCatalog.MAGNA_DEFENDER_FINAL_MISSION_ID,
            featuredRangerId = SpecialCampaignCatalog.MAGNA_DEFENDER_RANGER_ID,
            title = "Torozord & Magna Defender Relic Conduit",
            subtitle = "10K High-Difficulty Farm • Drops Magna Defender & Torozord Shards + Black Crystals",
            rewardPoolLabel = "+4 Magna Defender Shards • +4 Torozord Shards • +3 Black LG • +2 Black MD • +4 Alloys",
            accentColor = DragonEmerald,
            maxDailyRuns = 3,
            missionDef = MissionDef(
                id = MAGNA_DEFENDER_FARM_MISSION_ID,
                title = "Torozord & Magna Defender Relic Conduit",
                subtitle = "Post-Event 10K Farm • Magna Defender & Torozord Dual Shards",
                isEvent = true,
                isZordMission = false,
                recommendedPower = 10_000,
                recommendedLevel = 95,
                enemies = listOf(
                    EnemyTemplate("pe_md_1", "Royal Stingwinger", false, 6200, 560, 290, 128, Color(0xFF64748B), OpponentTier.MINOR),
                    EnemyTemplate("pe_md_2", "Villamax Shadow Echo", false, 9800, 675, 345, 138, RangerCrimson, OpponentTier.BOSS),
                    EnemyTemplate("pe_md_3", "Swabbie Raider Elite", false, 6200, 560, 290, 126, Color(0xFF475569), OpponentTier.MINOR),
                    EnemyTemplate("pe_md_4", "Scorpion Stinger Marksman", false, 5900, 590, 270, 134, DragonEmerald, OpponentTier.MINOR),
                ),
                giantBoss = null,
                rewardCoins = 850,
                rewardCrystals = 65,
                rewardKeys = 0,
                rewardPassXp = 110,
                rewardAlloys = 4,
                rewardCores = 4,
                rewardShardTargetId = SpecialCampaignCatalog.MAGNA_DEFENDER_RANGER_ID,
                rewardShardAmount = 4,
                isZordShardReward = false,
                secondaryRewardShardTargetId = SpecialCampaignCatalog.TOROZORD_ID,
                secondaryRewardShardAmount = 4,
                secondaryIsZordShardReward = true,
                rewardGemColor = GemColor.BLACK,
                rewardGemTier = GemTier.LARGE,
                rewardGemAmount = 3,
                bonusLowerTierGemAmount = 2,
            ),
        ),
    )

    fun findMaterialEvent(missionId: String): MaterialFarmingEventDef? =
        materialEvents.find { it.missionDef.id == missionId }

    fun findPostEventFarm(missionId: String): PostEventFarmingMissionDef? =
        postEventFarmingMissions.find { it.missionDef.id == missionId }

    fun postEventFarmForCampaign(eventCampaignId: String): PostEventFarmingMissionDef? =
        postEventFarmingMissions.find { it.eventCampaignId == eventCampaignId }

    fun isPostEventFarmUnlocked(
        farm: PostEventFarmingMissionDef,
        missionStars: Map<String, Long>,
    ): Boolean = (missionStars[farm.requiredClearMissionId] ?: 0L) >= 1L

    fun isDailyLimitedFarmingMission(missionId: String): Boolean =
        ColorCrystalTrialCatalog.findByMissionId(missionId) != null ||
            findMaterialEvent(missionId) != null ||
            findPostEventFarm(missionId) != null ||
            SpecialCampaignCatalog.findZordEventByShardFarmMissionId(missionId) != null

    fun maxDailyRunsFor(missionId: String): Int =
        findMaterialEvent(missionId)?.maxDailyRuns
            ?: findPostEventFarm(missionId)?.maxDailyRuns
            ?: ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL

    fun runsRemainingToday(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Int {
        val maxRuns = maxDailyRunsFor(missionId)
        val used = ColorCrystalTrialCatalog.runsUsedToday(profile, missionId, todayKey)
        return (maxRuns - used).coerceAtLeast(0)
    }

    fun canRunToday(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Boolean = runsRemainingToday(profile, missionId, todayKey) > 0
}
