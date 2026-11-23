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
 * strictly at Base Rank with zero pre-applied upgrades (Lv. 1, 1★, Gear Tier 1, 0 bonus shards).
 */
data class BaseCharacterUnlockSpec(
    val level: Long = 1L,
    val stars: Long = 1L,
    val gearTier: Long = 1L,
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

/**
 * Registry of all Character Unlock Event Campaigns hosted inside the Events tab.
 * Completing the final stage of an event campaign unlocks the featured Ranger at base stats
 * (Lv. 1 • 1★ • Gear Tier 1) without upgrades.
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
                recommendedPower = 280,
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
                recommendedPower = 370,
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
                recommendedPower = 460,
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
        bannerRes = R.drawable.img_event_in_space_silver_banner,
        accentColor = CyberCyan,
        chapter = inSpaceSilverCampaign,
        finalUnlockMissionId = FINAL_UNLOCK_MISSION_ID,
        baseUnlockSpec = BaseCharacterUnlockSpec(
            level = 1L,
            stars = 1L,
            gearTier = 1L,
            startingShards = 0L,
        ),
        unlockSummary = "Complete Stage SV-3 to unlock In Space Silver Ranger at Base Rank (Lv. 1 • 1★ • Gear Tier 1 — No Upgrades). Event Exclusive — Not in Loot Pods.",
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
                recommendedPower = 280,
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
                recommendedPower = 380,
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
                recommendedPower = 480,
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
        bannerRes = R.drawable.img_event_ninjor_banner,
        accentColor = MorphinGold,
        chapter = ninjorCampaign,
        finalUnlockMissionId = NINJOR_FINAL_MISSION_ID,
        baseUnlockSpec = BaseCharacterUnlockSpec(
            level = 1L,
            stars = 1L,
            gearTier = 1L,
            startingShards = 0L,
        ),
        unlockSummary = "Complete Stage NJ-3 to unlock Ninjor (4 Melee + 1 Ranged Combo) at Base Rank (Lv. 1 • 1★ • Gear Tier 1 — No Upgrades).",
    )

    /**
     * Master list of all Character Unlock Event Campaigns displayed in the Events Tab.
     * New Ranger campaigns simply append here.
     */
    val eventCampaigns: List<CharacterEventCampaignDef> = listOf(
        inSpaceSilverEvent,
        ninjorEvent,
    )

    val eventRangerIds: Set<String> = eventCampaigns.map { it.featuredRangerId }.toSet()

    fun findEventById(eventId: String): CharacterEventCampaignDef? =
        eventCampaigns.find { it.id == eventId }

    fun findEventByFinalMissionId(missionId: String): CharacterEventCampaignDef? =
        eventCampaigns.find { it.finalUnlockMissionId == missionId }

    fun findMissionById(missionId: String): CampaignMissionDef? =
        eventCampaigns.asSequence().flatMap { it.chapter.missions.asSequence() }.find { it.id == missionId }

    fun findChestById(chestId: String): ChapterStarChestDef? =
        eventCampaigns.asSequence().flatMap { it.chapter.starChests.asSequence() }.find { it.id == chestId }

    fun findChapterById(chapterId: String): CampaignChapterDef? =
        eventCampaigns.find { it.chapter.id == chapterId }?.chapter

    fun isStageUnlocked(
        event: CharacterEventCampaignDef,
        mission: CampaignMissionDef,
        missionStars: Map<String, Long>,
    ): Boolean {
        if (mission.missionIndex <= 0) return true
        val prev = event.chapter.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return CampaignCatalog.earnedStarsForMission(prev.id, missionStars) >= 1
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
