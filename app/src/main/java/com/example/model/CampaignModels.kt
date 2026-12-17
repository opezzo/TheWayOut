package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

enum class OpponentTier(
    val label: String,
    val shortLabel: String,
    val accentColor: Color,
) {
    MINOR("MINOR", "MNR", MetallicSilver),
    MAJOR("MAJOR", "MJR", MorphinGold),
    BOSS("BOSS", "BOSS", RangerCrimson),
    GIANT_BOSS("GIANT BOSS", "TITAN", ShadowViolet),
}

data class CampaignOpponentDef(
    val id: String,
    val name: String,
    val tier: OpponentTier,
    val faction: String,
    val hp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int,
    val color: Color,
) {
    fun toEnemyTemplate(): EnemyTemplate = EnemyTemplate(
        id = id,
        name = name,
        isGiant = tier == OpponentTier.GIANT_BOSS,
        hp = hp,
        atk = atk,
        def = def,
        spd = spd,
        color = color,
        tier = tier,
    )
}

data class ChapterStarChestDef(
    val id: String,
    val chapterId: String,
    val requiredStars: Int,
    val title: String,
    val powerCoins: Int,
    val morphinCrystals: Int,
    val supplyKeys: Int = 0,
    val zordAlloys: Int = 0,
    val shardTargetId: String,
    val shardAmount: Int,
    val isZordShard: Boolean = false,
) {
    val rewardCoins: Int get() = powerCoins
    val rewardCrystals: Int get() = morphinCrystals
}

data class CampaignMissionDef(
    val id: String,
    val chapterId: String,
    val missionCode: String,
    val missionIndex: Int,
    val title: String,
    val subtitle: String,
    val recommendedPower: Int,
    val opponents: List<CampaignOpponentDef>,
    val giantBoss: CampaignOpponentDef? = null,
    val isZordMission: Boolean = false,
    val rewardCoins: Int,
    val rewardCrystals: Int,
    val rewardKeys: Int,
    val rewardPassXp: Int,
    val rewardAlloys: Int,
    val rewardShardTargetId: String,
    val rewardShardAmount: Int,
    val isZordShardReward: Boolean = false,
    val secondaryRewardShardTargetId: String? = null,
    val secondaryRewardShardAmount: Int = 0,
    val secondaryIsZordShardReward: Boolean = false,
    val firstThreeStarCoins: Int = 180,
    val firstThreeStarCrystals: Int = 25,
    val firstThreeStarShards: Int = 4,
    val recommendedLevel: Int = ((recommendedPower - 360).coerceAtLeast(0) / 24 + 1).coerceIn(1, 100),
    @param:androidx.annotation.DrawableRes val customBackdropResId: Int? = null,
    val environmentCue: String? = null,
) {
    val allDisplayedOpponents: List<CampaignOpponentDef>
        get() = if (giantBoss != null) opponents + giantBoss else opponents

    val hasBoss: Boolean
        get() = allDisplayedOpponents.any {
            it.tier == OpponentTier.BOSS || it.tier == OpponentTier.GIANT_BOSS
        }

    val missionDef: MissionDef get() = toMissionDef()
    val tacticalHint: String get() = subtitle

    fun toMissionDef(): MissionDef = MissionDef(
        id = id,
        title = "$missionCode: $title",
        subtitle = subtitle,
        isEvent = false,
        isZordMission = isZordMission,
        recommendedPower = recommendedPower,
        recommendedLevel = recommendedLevel,
        enemies = opponents.map { it.toEnemyTemplate() },
        giantBoss = giantBoss?.toEnemyTemplate(),
        rewardCoins = rewardCoins,
        rewardCrystals = rewardCrystals,
        rewardKeys = rewardKeys,
        rewardPassXp = rewardPassXp,
        rewardAlloys = rewardAlloys,
        rewardShardTargetId = rewardShardTargetId,
        rewardShardAmount = rewardShardAmount,
        isZordShardReward = isZordShardReward,
        secondaryRewardShardTargetId = secondaryRewardShardTargetId,
        secondaryRewardShardAmount = secondaryRewardShardAmount,
        secondaryIsZordShardReward = secondaryIsZordShardReward,
        customBackdropResId = customBackdropResId,
        environmentCue = environmentCue,
    )
}

data class CampaignChapterDef(
    val id: String,
    val chapterNumber: Int,
    val title: String,
    val eraLabel: String,
    val villainFaction: String,
    val synopsis: String,
    val requiredPreviousStars: Int,
    val prerequisiteBossMissionId: String?,
    val accentColor: Color,
    val missions: List<CampaignMissionDef>,
    val starChests: List<ChapterStarChestDef>,
    val starsPerStage: Int = 3,
) {
    val maxStars: Int get() = missions.size * starsPerStage
}

object CampaignCatalog {

    val chapters: List<CampaignChapterDef> = listOf(
        // CHAPTER 1: Mighty Morphin — Rita Repulsa's Lunar Armada
        CampaignChapterDef(
            id = "ch1_angel_grove",
            chapterNumber = 1,
            title = "Angel Grove Siege",
            eraLabel = "MIGHTY MORPHIN",
            villainFaction = "Rita Repulsa's Lunar Armada",
            synopsis = "Putty foot soldiers and winged Tengas are storming Angel Grove. Push through Rita's monsters and confront Goldar at the Dark Spire.",
            requiredPreviousStars = 0,
            prerequisiteBossMissionId = null,
            accentColor = RangerCrimson,
            missions = listOf(
                CampaignMissionDef(
                    id = "camp_ch1_m1",
                    chapterId = "ch1_angel_grove",
                    missionCode = "1-1",
                    missionIndex = 0,
                    title = "Youth Center Ambush",
                    subtitle = "Repel Rita's Putty Patroller scouting squad disrupting the city relay.",
                    recommendedPower = 400,
                    recommendedLevel = 1,
                    opponents = listOf(
                        CampaignOpponentDef("putty_scout_a", "Putty Patroller", OpponentTier.MINOR, "Rita's Armada", 480, 74, 34, 82, Color(0xFF7D8597)),
                        CampaignOpponentDef("putty_scout_b", "Putty Patroller", OpponentTier.MINOR, "Rita's Armada", 480, 76, 36, 84, Color(0xFF8D99AE)),
                        CampaignOpponentDef("putty_enforcer", "Putty Brawler", OpponentTier.MINOR, "Rita's Armada", 560, 86, 42, 80, Color(0xFF6C757D)),
                    ),
                    rewardCoins = 180,
                    rewardCrystals = 20,
                    rewardKeys = 1,
                    rewardPassXp = 60,
                    rewardAlloys = 1,
                    rewardShardTargetId = "mmpr_red",
                    rewardShardAmount = 4,
                    firstThreeStarCoins = 150,
                    firstThreeStarCrystals = 20,
                    firstThreeStarShards = 4,
                ),
                CampaignMissionDef(
                    id = "camp_ch1_m2",
                    chapterId = "ch1_angel_grove",
                    missionCode = "1-2",
                    missionIndex = 1,
                    title = "Park Relay Outpost",
                    subtitle = "Winged Tengas flank Eye Guy as he drains power from the Morphin Grid pylon.",
                    recommendedPower = 460,
                    recommendedLevel = 3,
                    opponents = listOf(
                        CampaignOpponentDef("tenga_flanker", "Tenga Warrior", OpponentTier.MINOR, "Rita's Armada", 540, 92, 42, 96, Color(0xFF5A189A)),
                        CampaignOpponentDef("putty_guard", "Putty Guard", OpponentTier.MINOR, "Rita's Armada", 580, 82, 52, 78, Color(0xFF7D8597)),
                        CampaignOpponentDef("major_eye_guy", "Eye Guy", OpponentTier.MAJOR, "Rita's Armada", 860, 118, 58, 92, Color(0xFFE09F3E)),
                    ),
                    rewardCoins = 230,
                    rewardCrystals = 25,
                    rewardKeys = 1,
                    rewardPassXp = 75,
                    rewardAlloys = 1,
                    rewardShardTargetId = "mmpr_green",
                    rewardShardAmount = 5,
                    firstThreeStarCoins = 180,
                    firstThreeStarCrystals = 25,
                    firstThreeStarShards = 5,
                ),
                CampaignMissionDef(
                    id = "camp_ch1_m3",
                    chapterId = "ch1_angel_grove",
                    missionCode = "1-3",
                    missionIndex = 2,
                    title = "Goldar's Dark Spire",
                    subtitle = "Defeat Snizzard and Goldar, then summon the Megazord when Rita makes Goldar grow!",
                    recommendedPower = 540,
                    recommendedLevel = 6,
                    opponents = listOf(
                        CampaignOpponentDef("tenga_sentinel", "Tenga Sentinel", OpponentTier.MINOR, "Rita's Armada", 580, 96, 46, 98, Color(0xFF7B2CBF)),
                        CampaignOpponentDef("major_snizzard", "Snizzard", OpponentTier.MAJOR, "Rita's Armada", 880, 122, 62, 95, Color(0xFF2B9348)),
                        CampaignOpponentDef("boss_goldar", "Goldar", OpponentTier.BOSS, "Rita's Armada", 1180, 138, 74, 102, Color(0xFFDAA520)),
                    ),
                    giantBoss = CampaignOpponentDef(
                        id = "giant_goldar_titan",
                        name = "Giant Goldar Titan",
                        tier = OpponentTier.GIANT_BOSS,
                        faction = "Rita's Armada",
                        hp = 2350,
                        atk = 215,
                        def = 115,
                        spd = 86,
                        color = Color(0xFFB8860B),
                    ),
                    rewardCoins = 320,
                    rewardCrystals = 40,
                    rewardKeys = 1,
                    rewardPassXp = 105,
                    rewardAlloys = 2,
                    rewardShardTargetId = "zord_dino_megazord",
                    rewardShardAmount = 6,
                    isZordShardReward = true,
                    firstThreeStarCoins = 240,
                    firstThreeStarCrystals = 35,
                    firstThreeStarShards = 6,
                ),
            ),
            starChests = listOf(
                ChapterStarChestDef(
                    id = "chest_ch1_3",
                    chapterId = "ch1_angel_grove",
                    requiredStars = 3,
                    title = "Grid Recon Cache",
                    powerCoins = 300,
                    morphinCrystals = 35,
                    supplyKeys = 1,
                    shardTargetId = "mmpr_red",
                    shardAmount = 6,
                ),
                ChapterStarChestDef(
                    id = "chest_ch1_6",
                    chapterId = "ch1_angel_grove",
                    requiredStars = 6,
                    title = "Angel Grove Vault",
                    powerCoins = 500,
                    morphinCrystals = 60,
                    supplyKeys = 2,
                    zordAlloys = 2,
                    shardTargetId = "mmpr_green",
                    shardAmount = 8,
                ),
                ChapterStarChestDef(
                    id = "chest_ch1_9",
                    chapterId = "ch1_angel_grove",
                    requiredStars = 9,
                    title = "Lunar Mastery Chest",
                    powerCoins = 800,
                    morphinCrystals = 110,
                    supplyKeys = 2,
                    zordAlloys = 4,
                    shardTargetId = "zord_dino_megazord",
                    shardAmount = 10,
                    isZordShard = true,
                ),
            ),
        ),

        // CHAPTER 2: Lord Zedd's Dark Palace
        CampaignChapterDef(
            id = "ch2_zedd_palace",
            chapterNumber = 2,
            title = "Zedd's Dark Palace",
            eraLabel = "MIGHTY MORPHIN S2",
            villainFaction = "Lord Zedd's Empire",
            synopsis = "Lord Zedd has unleashed armored Z-Putties and ruthless generals. Breach the lunar palace and topple the Emperor of Evil.",
            requiredPreviousStars = 5,
            prerequisiteBossMissionId = "camp_ch1_m3",
            accentColor = MorphinGold,
            missions = listOf(
                CampaignMissionDef(
                    id = "camp_ch2_m1",
                    chapterId = "ch2_zedd_palace",
                    missionCode = "2-1",
                    missionIndex = 0,
                    title = "Z-Putty Vanguard",
                    subtitle = "Armored Z-Putties guard the moon-gate teleporter with a heavy Vanguard Captain.",
                    recommendedPower = 620,
                    recommendedLevel = 9,
                    opponents = listOf(
                        CampaignOpponentDef("zputty_a", "Z-Putty Patroller", OpponentTier.MINOR, "Zedd's Empire", 660, 102, 54, 90, Color(0xFF9E2A2B)),
                        CampaignOpponentDef("zputty_b", "Z-Putty Striker", OpponentTier.MINOR, "Zedd's Empire", 690, 108, 52, 94, Color(0xFF8D99AE)),
                        CampaignOpponentDef("major_zputty_cpt", "Z-Putty Captain", OpponentTier.MAJOR, "Zedd's Empire", 1020, 134, 70, 96, Color(0xFFB5179E)),
                    ),
                    rewardCoins = 280,
                    rewardCrystals = 30,
                    rewardKeys = 1,
                    rewardPassXp = 90,
                    rewardAlloys = 2,
                    rewardShardTargetId = "dino_red",
                    rewardShardAmount = 5,
                    firstThreeStarCoins = 220,
                    firstThreeStarCrystals = 30,
                    firstThreeStarShards = 5,
                ),
                CampaignMissionDef(
                    id = "camp_ch2_m2",
                    chapterId = "ch2_zedd_palace",
                    missionCode = "2-2",
                    missionIndex = 1,
                    title = "Pirantishead Ambush",
                    subtitle = "Pirantishead's flute jams Zord frequencies while Saliguana torches the perimeter.",
                    recommendedPower = 700,
                    recommendedLevel = 12,
                    opponents = listOf(
                        CampaignOpponentDef("zputty_shield", "Z-Putty Shielder", OpponentTier.MINOR, "Zedd's Empire", 740, 106, 68, 86, Color(0xFF6C757D)),
                        CampaignOpponentDef("major_pirantishead", "Pirantishead", OpponentTier.MAJOR, "Zedd's Empire", 1120, 142, 72, 104, Color(0xFF0096C7)),
                        CampaignOpponentDef("major_saliguana", "Saliguana", OpponentTier.MAJOR, "Zedd's Empire", 1080, 148, 68, 98, Color(0xFFE85D04)),
                    ),
                    rewardCoins = 340,
                    rewardCrystals = 35,
                    rewardKeys = 1,
                    rewardPassXp = 105,
                    rewardAlloys = 2,
                    rewardShardTargetId = "dino_black",
                    rewardShardAmount = 5,
                    firstThreeStarCoins = 260,
                    firstThreeStarCrystals = 35,
                    firstThreeStarShards = 5,
                ),
                CampaignMissionDef(
                    id = "camp_ch2_m3",
                    chapterId = "ch2_zedd_palace",
                    missionCode = "2-3",
                    missionIndex = 2,
                    title = "Throne of Lord Zedd",
                    subtitle = "Battle Scorpina and Lord Zedd before Serpentera rises in Megazord combat!",
                    recommendedPower = 800,
                    recommendedLevel = 16,
                    opponents = listOf(
                        CampaignOpponentDef("zputty_elite", "Z-Putty Elite", OpponentTier.MINOR, "Zedd's Empire", 760, 114, 62, 96, Color(0xFF9E2A2B)),
                        CampaignOpponentDef("major_scorpina", "Scorpina", OpponentTier.MAJOR, "Zedd's Empire", 1160, 152, 76, 110, Color(0xFFCA6702)),
                        CampaignOpponentDef("boss_lord_zedd", "Lord Zedd", OpponentTier.BOSS, "Zedd's Empire", 1520, 168, 86, 108, Color(0xFFD90429)),
                    ),
                    giantBoss = CampaignOpponentDef(
                        id = "giant_serpentera",
                        name = "Serpentera Dreadnought",
                        tier = OpponentTier.GIANT_BOSS,
                        faction = "Zedd's Empire",
                        hp = 2900,
                        atk = 248,
                        def = 132,
                        spd = 92,
                        color = Color(0xFF9D0208),
                    ),
                    rewardCoins = 420,
                    rewardCrystals = 55,
                    rewardKeys = 2,
                    rewardPassXp = 135,
                    rewardAlloys = 3,
                    rewardShardTargetId = "zord_dragonzord",
                    rewardShardAmount = 7,
                    isZordShardReward = true,
                    firstThreeStarCoins = 320,
                    firstThreeStarCrystals = 45,
                    firstThreeStarShards = 6,
                ),
            ),
            starChests = listOf(
                ChapterStarChestDef(
                    id = "chest_ch2_3",
                    chapterId = "ch2_zedd_palace",
                    requiredStars = 3,
                    title = "Z-Staff Salvage",
                    powerCoins = 400,
                    morphinCrystals = 45,
                    supplyKeys = 1,
                    shardTargetId = "dino_red",
                    shardAmount = 6,
                ),
                ChapterStarChestDef(
                    id = "chest_ch2_6",
                    chapterId = "ch2_zedd_palace",
                    requiredStars = 6,
                    title = "Palace Armory Vault",
                    powerCoins = 650,
                    morphinCrystals = 75,
                    supplyKeys = 2,
                    zordAlloys = 3,
                    shardTargetId = "dino_black",
                    shardAmount = 8,
                ),
                ChapterStarChestDef(
                    id = "chest_ch2_9",
                    chapterId = "ch2_zedd_palace",
                    requiredStars = 9,
                    title = "Emperor's Trophy Chest",
                    powerCoins = 1000,
                    morphinCrystals = 135,
                    supplyKeys = 3,
                    zordAlloys = 5,
                    shardTargetId = "zord_dragonzord",
                    shardAmount = 12,
                    isZordShard = true,
                ),
            ),
        ),

        // CHAPTER 3: Dino & Delta Incursion
        CampaignChapterDef(
            id = "ch3_dino_spd",
            chapterNumber = 3,
            title = "Dino & Delta Incursion",
            eraLabel = "DINO THUNDER • S.P.D.",
            villainFaction = "Mesogog & Troobian Armada",
            synopsis = "A dimensional alliance between Mesogog's Tyrannodrones and Emperor Gruumm's Krybots threatens Newtech City.",
            requiredPreviousStars = 11,
            prerequisiteBossMissionId = "camp_ch2_m3",
            accentColor = RangerBlue,
            missions = listOf(
                CampaignMissionDef(
                    id = "camp_ch3_m1",
                    chapterId = "ch3_dino_spd",
                    missionCode = "3-1",
                    missionIndex = 0,
                    title = "Reefside Rift Patrol",
                    subtitle = "Clear Tyrannodrone packs backed by a Blue-Head Krybot field commander.",
                    recommendedPower = 900,
                    recommendedLevel = 20,
                    opponents = listOf(
                        CampaignOpponentDef("tyrannodrone_a", "Tyrannodrone", OpponentTier.MINOR, "Mesogog Lab", 820, 124, 62, 102, Color(0xFF4F5D75)),
                        CampaignOpponentDef("tyrannodrone_b", "Tyrannodrone", OpponentTier.MINOR, "Mesogog Lab", 840, 126, 64, 104, Color(0xFF3D5A80)),
                        CampaignOpponentDef("major_blue_krybot", "Blue-Head Krybot", OpponentTier.MAJOR, "Troobian Armada", 1240, 154, 82, 108, Color(0xFF1D4ED8)),
                    ),
                    rewardCoins = 360,
                    rewardCrystals = 40,
                    rewardKeys = 1,
                    rewardPassXp = 115,
                    rewardAlloys = 2,
                    rewardShardTargetId = "spd_red",
                    rewardShardAmount = 6,
                    firstThreeStarCoins = 280,
                    firstThreeStarCrystals = 40,
                    firstThreeStarShards = 6,
                ),
                CampaignMissionDef(
                    id = "camp_ch3_m2",
                    chapterId = "ch3_dino_spd",
                    missionCode = "3-2",
                    missionIndex = 1,
                    title = "Newtech City Lockdown",
                    subtitle = "Zeltrax leads an armored Krybot strike force straight toward S.P.D. Delta Base.",
                    recommendedPower = 1010,
                    recommendedLevel = 24,
                    opponents = listOf(
                        CampaignOpponentDef("krybot_trooper", "Krybot Trooper", OpponentTier.MINOR, "Troobian Armada", 880, 132, 68, 104, Color(0xFF495057)),
                        CampaignOpponentDef("major_orange_krybot", "Orange-Head Krybot", OpponentTier.MAJOR, "Troobian Armada", 1280, 162, 84, 106, Color(0xFFF77F00)),
                        CampaignOpponentDef("major_zeltrax", "Zeltrax", OpponentTier.MAJOR, "Mesogog Lab", 1420, 174, 88, 114, Color(0xFF7209B7)),
                    ),
                    rewardCoins = 420,
                    rewardCrystals = 45,
                    rewardKeys = 2,
                    rewardPassXp = 130,
                    rewardAlloys = 3,
                    rewardShardTargetId = "spd_shadow",
                    rewardShardAmount = 6,
                    firstThreeStarCoins = 320,
                    firstThreeStarCrystals = 45,
                    firstThreeStarShards = 6,
                ),
                CampaignMissionDef(
                    id = "camp_ch3_m3",
                    chapterId = "ch3_dino_spd",
                    missionCode = "3-3",
                    missionIndex = 2,
                    title = "Troobian Flagship Bridge",
                    subtitle = "Storm the orbital bridge against Emperor Gruumm and his Omni-Magnificence mech!",
                    recommendedPower = 1130,
                    recommendedLevel = 28,
                    opponents = listOf(
                        CampaignOpponentDef("krybot_elite", "Krybot Commando", OpponentTier.MINOR, "Troobian Armada", 920, 138, 72, 106, Color(0xFF5C677D)),
                        CampaignOpponentDef("major_morgana", "Morgana", OpponentTier.MAJOR, "Troobian Armada", 1360, 168, 86, 112, Color(0xFF9D4EDD)),
                        CampaignOpponentDef("boss_gruumm", "Emperor Gruumm", OpponentTier.BOSS, "Troobian Armada", 1820, 192, 98, 116, Color(0xFF0077B6)),
                    ),
                    giantBoss = CampaignOpponentDef(
                        id = "giant_omni_titan",
                        name = "Omni-Magnificence Titan",
                        tier = OpponentTier.GIANT_BOSS,
                        faction = "Troobian Armada",
                        hp = 3500,
                        atk = 280,
                        def = 148,
                        spd = 98,
                        color = Color(0xFF023E8A),
                    ),
                    rewardCoins = 520,
                    rewardCrystals = 65,
                    rewardKeys = 2,
                    rewardPassXp = 160,
                    rewardAlloys = 4,
                    rewardShardTargetId = "zord_delta_squad",
                    rewardShardAmount = 8,
                    isZordShardReward = true,
                    firstThreeStarCoins = 380,
                    firstThreeStarCrystals = 55,
                    firstThreeStarShards = 7,
                ),
            ),
            starChests = listOf(
                ChapterStarChestDef(
                    id = "chest_ch3_3",
                    chapterId = "ch3_dino_spd",
                    requiredStars = 3,
                    title = "Delta Containment Crate",
                    powerCoins = 500,
                    morphinCrystals = 55,
                    supplyKeys = 2,
                    shardTargetId = "spd_red",
                    shardAmount = 8,
                ),
                ChapterStarChestDef(
                    id = "chest_ch3_6",
                    chapterId = "ch3_dino_spd",
                    requiredStars = 6,
                    title = "Shadow Sabre Cache",
                    powerCoins = 800,
                    morphinCrystals = 90,
                    supplyKeys = 2,
                    zordAlloys = 4,
                    shardTargetId = "spd_shadow",
                    shardAmount = 10,
                ),
                ChapterStarChestDef(
                    id = "chest_ch3_9",
                    chapterId = "ch3_dino_spd",
                    requiredStars = 9,
                    title = "Troobian Overlord Vault",
                    powerCoins = 1250,
                    morphinCrystals = 160,
                    supplyKeys = 3,
                    zordAlloys = 6,
                    shardTargetId = "zord_delta_squad",
                    shardAmount = 14,
                    isZordShard = true,
                ),
            ),
        ),

        // CHAPTER 4: Shattered Grid Citadel
        CampaignChapterDef(
            id = "ch4_shattered_grid",
            chapterNumber = 4,
            title = "Shattered Grid Citadel",
            eraLabel = "SHATTERED GRID",
            villainFaction = "Lord Drakkon's Regime",
            synopsis = "Corrupted Ranger Sentries and Psycho Rangers defend Lord Drakkon's throne at the nexus of the Morphin Grid.",
            requiredPreviousStars = 17,
            prerequisiteBossMissionId = "camp_ch3_m3",
            accentColor = DragonEmerald,
            missions = listOf(
                CampaignMissionDef(
                    id = "camp_ch4_m1",
                    chapterId = "ch4_shattered_grid",
                    missionCode = "4-1",
                    missionIndex = 0,
                    title = "Ranger Sentry Perimeter",
                    subtitle = "Break through Drakkon's militarized Mastodon and Tyrannosaurus Ranger Sentries.",
                    recommendedPower = 1260,
                    recommendedLevel = 33,
                    opponents = listOf(
                        CampaignOpponentDef("sentry_mastodon", "Mastodon Sentry", OpponentTier.MINOR, "Drakkon Regime", 1040, 152, 82, 108, Color(0xFF343A40)),
                        CampaignOpponentDef("major_sentry_tyranno", "Tyrannosaurus Sentry", OpponentTier.MAJOR, "Drakkon Regime", 1480, 182, 92, 114, Color(0xFFBA181B)),
                        CampaignOpponentDef("major_sentry_saber", "Sabertooth Sentry", OpponentTier.MAJOR, "Drakkon Regime", 1420, 178, 88, 120, Color(0xFFFFB703)),
                    ),
                    rewardCoins = 460,
                    rewardCrystals = 55,
                    rewardKeys = 2,
                    rewardPassXp = 145,
                    rewardAlloys = 3,
                    rewardShardTargetId = "ninja_red",
                    rewardShardAmount = 7,
                    firstThreeStarCoins = 360,
                    firstThreeStarCrystals = 50,
                    firstThreeStarShards = 6,
                ),
                CampaignMissionDef(
                    id = "camp_ch4_m2",
                    chapterId = "ch4_shattered_grid",
                    missionCode = "4-2",
                    missionIndex = 1,
                    title = "Coinless Vault Breach",
                    subtitle = "Psycho Red and Finster-5 unleash corrupted Morphin energy inside the Grid Foundry.",
                    recommendedPower = 1400,
                    recommendedLevel = 38,
                    opponents = listOf(
                        CampaignOpponentDef("sentry_pterodactyl", "Pterodactyl Sentry", OpponentTier.MINOR, "Drakkon Regime", 1080, 160, 84, 118, Color(0xFFD63384)),
                        CampaignOpponentDef("major_finster5", "Finster-5", OpponentTier.MAJOR, "Drakkon Regime", 1540, 184, 96, 110, Color(0xFF6F42C1)),
                        CampaignOpponentDef("major_psycho_red", "Psycho Red", OpponentTier.MAJOR, "Drakkon Regime", 1720, 202, 102, 122, Color(0xFFE5383B)),
                    ),
                    rewardCoins = 540,
                    rewardCrystals = 65,
                    rewardKeys = 2,
                    rewardPassXp = 165,
                    rewardAlloys = 4,
                    rewardShardTargetId = "mystic_red",
                    rewardShardAmount = 7,
                    firstThreeStarCoins = 420,
                    firstThreeStarCrystals = 60,
                    firstThreeStarShards = 7,
                ),
                CampaignMissionDef(
                    id = "camp_ch4_m3",
                    chapterId = "ch4_shattered_grid",
                    missionCode = "4-3",
                    missionIndex = 2,
                    title = "Heart of the Morphin Grid",
                    subtitle = "Confront Ranger Slayer and Lord Drakkon, then shatter the Grid Colossus Mk-X!",
                    recommendedPower = 1580,
                    recommendedLevel = 44,
                    opponents = listOf(
                        CampaignOpponentDef("major_drakkon_guard", "Black Dragon Guard", OpponentTier.MAJOR, "Drakkon Regime", 1580, 192, 98, 114, Color(0xFF212529)),
                        CampaignOpponentDef("major_ranger_slayer", "Ranger Slayer", OpponentTier.MAJOR, "Drakkon Regime", 1680, 204, 96, 124, Color(0xFFE056FD)),
                        CampaignOpponentDef("boss_lord_drakkon", "Lord Drakkon", OpponentTier.BOSS, "Drakkon Regime", 2150, 224, 112, 126, Color(0xFF00C853)),
                    ),
                    giantBoss = CampaignOpponentDef(
                        id = "giant_grid_colossus",
                        name = "Grid Colossus Mk-X",
                        tier = OpponentTier.GIANT_BOSS,
                        faction = "Drakkon Regime",
                        hp = 4200,
                        atk = 315,
                        def = 165,
                        spd = 104,
                        color = CyberCyan,
                    ),
                    rewardCoins = 680,
                    rewardCrystals = 85,
                    rewardKeys = 3,
                    rewardPassXp = 210,
                    rewardAlloys = 5,
                    rewardShardTargetId = "zord_solaris_titan",
                    rewardShardAmount = 10,
                    isZordShardReward = true,
                    firstThreeStarCoins = 500,
                    firstThreeStarCrystals = 80,
                    firstThreeStarShards = 8,
                ),
            ),
            starChests = listOf(
                ChapterStarChestDef(
                    id = "chest_ch4_3",
                    chapterId = "ch4_shattered_grid",
                    requiredStars = 3,
                    title = "Sentry Breacher Cache",
                    powerCoins = 650,
                    morphinCrystals = 75,
                    supplyKeys = 2,
                    shardTargetId = "ninja_navy",
                    shardAmount = 8,
                ),
                ChapterStarChestDef(
                    id = "chest_ch4_6",
                    chapterId = "ch4_shattered_grid",
                    requiredStars = 6,
                    title = "Grid Nexus Reliquary",
                    powerCoins = 1000,
                    morphinCrystals = 120,
                    supplyKeys = 3,
                    zordAlloys = 5,
                    shardTargetId = "mystic_solaris",
                    shardAmount = 10,
                ),
                ChapterStarChestDef(
                    id = "chest_ch4_9",
                    chapterId = "ch4_shattered_grid",
                    requiredStars = 9,
                    title = "Shattered Grid Crown Chest",
                    powerCoins = 1600,
                    morphinCrystals = 220,
                    supplyKeys = 4,
                    zordAlloys = 8,
                    shardTargetId = "zord_solaris_titan",
                    shardAmount = 16,
                    isZordShard = true,
                ),
            ),
        ),
    )

    val allMissions: List<CampaignMissionDef> = chapters.flatMap { it.missions }
    val allChests: List<ChapterStarChestDef> = chapters.flatMap { it.starChests }
    val maxCampaignStars: Int = chapters.sumOf { it.maxStars }

    fun findMissionById(missionId: String): CampaignMissionDef? =
        allMissions.find { it.id == missionId }
            ?: SpecialCampaignCatalog.findMissionById(missionId)

    fun findChestById(chestId: String): ChapterStarChestDef? =
        allChests.find { it.id == chestId }
            ?: SpecialCampaignCatalog.findChestById(chestId)

    fun findChapterById(chapterId: String): CampaignChapterDef? =
        chapters.find { it.id == chapterId }
            ?: SpecialCampaignCatalog.findChapterById(chapterId)

    /**
     * Computes 0-3 star rating for a completed campaign mission based on squad survival,
     * average remaining HP, and turn efficiency.
     */
    fun calculateBattleStars(
        victory: Boolean,
        survivingAllies: Int,
        totalAllies: Int,
        avgHpPercent: Float,
        turnsTaken: Int,
    ): Int {
        if (!victory) return 0
        val safeTotal = totalAllies.coerceAtLeast(1)
        val fallen = (safeTotal - survivingAllies).coerceAtLeast(0)
        return when {
            fallen == 0 && avgHpPercent >= 0.50f && turnsTaken <= 10 -> 3
            fallen == 0 || (fallen <= 1 && avgHpPercent >= 0.35f) -> 2
            else -> 1
        }
    }

    fun starCriteriaSummary(stars: Int): String = when (stars) {
        3 -> "3★ FLAWLESS: Full squad survived at ≥50% HP in ≤10 turns (+30% Bonus)"
        2 -> "2★ TACTICAL: Strong clear with minimal losses (+15% Bonus)"
        1 -> "1★ CLEARED: Mission objective secured"
        else -> "DEFEAT: Upgrade Rangers or Zord and retry"
    }

    fun starRewardMultiplier(stars: Int): Float = when (stars) {
        3 -> 1.30f
        2 -> 1.15f
        else -> 1.0f
    }

    fun maxStarsForMission(missionId: String): Int =
        if (SpecialCampaignCatalog.isEventCampaignMissionId(missionId)) {
            PerformanceRatingConfig.MAX_STARS
        } else {
            3
        }

    fun earnedStarsForMission(missionId: String, missionStars: Map<String, Long>): Int =
        (missionStars[missionId] ?: 0L).toInt().coerceIn(0, maxStarsForMission(missionId))

    fun earnedStarsForMission(
        missionId: String,
        missionStars: Map<String, Long>,
        activityBestStars: Map<String, Long>,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    ): Int {
        val cap = maxStarsForMission(missionId)
        val direct = missionStars[missionId] ?: 0L
        val rated = activityBestStars[PerformanceRatingConfig.storyRecordKey(missionId, difficulty)] ?: 0L
        return maxOf(direct, rated).toInt().coerceIn(0, cap)
    }

    fun chapterEarnedStars(chapter: CampaignChapterDef, missionStars: Map<String, Long>): Int =
        chapter.missions.sumOf { earnedStarsForMission(it.id, missionStars) }

    fun chapterEarnedStars(
        chapter: CampaignChapterDef,
        missionStars: Map<String, Long>,
        activityBestStars: Map<String, Long>,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    ): Int =
        chapter.missions.sumOf { earnedStarsForMission(it.id, missionStars, activityBestStars, difficulty) }

    fun totalEarnedStars(missionStars: Map<String, Long>): Int =
        chapters.sumOf { chapterEarnedStars(it, missionStars) }

    fun isChapterUnlocked(chapter: CampaignChapterDef, missionStars: Map<String, Long>): Boolean {
        if (chapter.chapterNumber <= 1) return true
        val totalStars = totalEarnedStars(missionStars)
        if (totalStars >= chapter.requiredPreviousStars) return true
        val bossId = chapter.prerequisiteBossMissionId ?: return true
        return earnedStarsForMission(bossId, missionStars) >= 1
    }

    fun isMissionUnlocked(
        chapter: CampaignChapterDef,
        mission: CampaignMissionDef,
        missionStars: Map<String, Long>,
    ): Boolean {
        if (!isChapterUnlocked(chapter, missionStars)) return false
        if (mission.missionIndex <= 0) return true
        val prevMission = chapter.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return earnedStarsForMission(prevMission.id, missionStars) >= 1
    }

    fun isChestClaimable(
        chest: ChapterStarChestDef,
        chapter: CampaignChapterDef,
        missionStars: Map<String, Long>,
        claimedChests: List<String>,
        activityBestStars: Map<String, Long> = emptyMap(),
    ): Boolean {
        if (chest.id in claimedChests) return false
        return chapterEarnedStars(chapter, missionStars, activityBestStars) >= chest.requiredStars
    }
}
