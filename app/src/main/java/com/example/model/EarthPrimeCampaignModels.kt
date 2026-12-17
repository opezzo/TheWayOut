package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt

/**
 * Lightweight graphic-novel / comic-book panel definition used across the Earth Prime campaign.
 */
data class ComicPanelDef(
    val speakerName: String,
    val speakerRole: String,
    val portraitKey: String,
    val dialogue: String,
    val captionNarration: String? = null,
    val accentColor: Color = MorphinGold,
    val isAlpha5Guide: Boolean = false,
    val isTerraVentureComms: Boolean = false,
    val highlightGridPortal: Boolean = false,
    val isCutToBlack: Boolean = false,
)

data class ComicSceneDef(
    val id: String,
    val title: String,
    val locationLabel: String,
    val panels: List<ComicPanelDef>,
)

/**
 * Protected non-combat ally placed directly on the battlefield (e.g., injured Master Kaku in Act I).
 * Renders using a dedicated downed battle sprite and real HP bar; mission fails if HP reaches 0.
 */
data class ProtectedAllyDef(
    val id: String,
    val name: String,
    val title: String,
    val maxHp: Int,
    @param:DrawableRes val downedSpriteRes: Int,
    val accentColor: Color,
    val isDownedThroughout: Boolean = true,
    val enemyTargetChancePct: Int = 38,
)

enum class ActChallengeCategory(val label: String, val accentColor: Color) {
    STORY("STORY", MorphinGold),
    COMBAT("COMBAT", RangerCrimson),
    DIFFICULTY("DIFFICULTY", ShadowViolet),
    ACT_SPECIFIC("ACT SPECIAL", CyberCyan),
}

/**
 * Player-selectable Equipped Zord option unlocked across all Campaign missions after the
 * initial completion of Mission 1-8 (Awaken, Red Dragon!).
 */
enum class CampaignZordDeployOption(
    val shortLabel: String,
    val description: String,
) {
    STORY_OR_STANDARD("STORY ZORD", "Pilot Story Zord"),
    EQUIPPED_ZORD("MY ZORD", "Pilot Equipped Zord"),
}

/**
 * Act-level Challenge tracked independently from 5-Star performance ratings.
 * Achieving 5 stars NEVER auto-completes these challenges unless the challenge's own rule is satisfied.
 */
data class ActChallengeDef(
    val id: String,
    val actId: String,
    val title: String,
    val description: String,
    val category: ActChallengeCategory,
    val rewardCoins: Int,
    val rewardCrystals: Int,
    val rewardCores: Int,
    val isCompleted: (PlayerProfile) -> Boolean,
    val progressLabel: (PlayerProfile) -> String,
)

/**
 * Dynamic Act Star Milestone (25%, 50%, 75%, 100% of total available stars in an Act).
 */
data class ActStarMilestoneDef(
    val id: String,
    val actId: String,
    val percent: Int,
    val title: String,
    val rewardCoins: Int,
    val rewardCrystals: Int,
    val rewardSupplyKeys: Int,
    val rewardZordAlloys: Int,
    val accentColor: Color,
) {
    fun requiredStarsFor(actMaxStars: Int): Int =
        ((actMaxStars * percent) / 100f).roundToInt().coerceAtLeast(1)
}

/**
 * Separate optional Act Mastery state (distinct from Story Completion).
 * Never gates permanent Dairanger Red, Unrestricted Replay, or the Permanent Red Dragon Thunder Zord Event.
 */
data class ActMasteryDef(
    val actId: String,
    val title: String,
    val description: String,
    val requiredStarPercent: Int = 75,
    val requiredCompletedChallenges: Int = 4,
    val rewardCoins: Int = 1500,
    val rewardCrystals: Int = 180,
    val rewardSupplyKeys: Int = 5,
    val rewardTitleBadge: String = "Earth Prime Vanguard",
)

data class ActCompletionRewardPackage(
    val actId: String,
    val permanentRangerId: String,
    val unlocksPermanentEventId: String,
    val powerCoins: Int,
    val morphinCrystals: Int,
    val supplyKeys: Int,
    val upgradeCores: Int,
    val summaryText: String,
    val permanentZordId: String? = null,
)

/**
 * Single mission inside an Earth Prime Campaign Act.
 */
data class ActMissionDef(
    val id: String,
    val actId: String,
    val missionCode: String,
    val missionIndex: Int,
    val title: String,
    val subtitle: String,
    val storyBeatLabel: String,
    val recommendedPower: Int,
    val recommendedLevel: Int,
    val targetTurns: Int,
    val opponents: List<CampaignOpponentDef>,
    val giantBoss: CampaignOpponentDef? = null,
    val isStoryZordMission: Boolean = false,
    val isRescueMission: Boolean = false,
    val isMidActMilestone: Boolean = false,
    val isActFinale: Boolean = false,
    val protectedAlly: ProtectedAllyDef? = null,
    val forcedTrialRangerId: String? = null,
    val forcedTrialRangerIds: List<String> = emptyList(),
    val forcedStoryZordId: String? = null,
    val forcedStoryZordFormId: String? = null,
    val allowMultiZordDeployment: Boolean = false,
    val strictSingleZordOnly: Boolean = false,
    val forcedStoryZordIds: List<String> = emptyList(),
    @param:DrawableRes val customBackdropResId: Int? = null,
    val environmentCue: String? = null,
    val introScene: ComicSceneDef,
    val outroScene: ComicSceneDef? = null,
    val rewardCoins: Int,
    val rewardCrystals: Int,
    val rewardKeys: Int,
    val rewardPassXp: Int,
    val rewardAlloys: Int,
    val rewardCores: Int,
    val rewardGridCreds: Int = 10,
) {
    val hasZordGameplay: Boolean
        get() = isStoryZordMission ||
            giantBoss != null ||
            allowMultiZordDeployment ||
            !forcedStoryZordId.isNullOrBlank() ||
            forcedStoryZordIds.isNotEmpty()

    fun toMissionDef(): MissionDef = MissionDef(
        id = id,
        chapter = 1,
        missionIndex = missionIndex,
        title = "$missionCode: $title",
        subtitle = subtitle,
        isEvent = false,
        recommendedPower = recommendedPower,
        enemies = opponents.map { it.toEnemyTemplate() },
        giantBoss = giantBoss?.toEnemyTemplate(),
        isZordMission = isStoryZordMission,
        rewardCoins = rewardCoins,
        rewardCrystals = rewardCrystals,
        rewardKeys = rewardKeys,
        rewardPassXp = rewardPassXp,
        rewardAlloys = rewardAlloys,
        rewardCores = rewardCores,
        rewardGridCreds = rewardGridCreds,
        rewardShardTargetId = "",
        rewardShardAmount = 0,
        isZordShardReward = false,
        protectedAlly = protectedAlly,
        isRescueObjective = isRescueMission,
        targetTurns = targetTurns,
        actId = actId,
        forcedTrialRangerId = forcedTrialRangerId,
        forcedTrialRangerIds = forcedTrialRangerIds,
        forcedStoryZordId = forcedStoryZordId,
        forcedStoryZordFormId = forcedStoryZordFormId,
        allowMultiZordDeployment = allowMultiZordDeployment,
        strictSingleZordOnly = strictSingleZordOnly,
        forcedStoryZordIds = forcedStoryZordIds,
        customBackdropResId = customBackdropResId,
        environmentCue = environmentCue,
    )
}

/**
 * Expandable Campaign Act model.
 * Max stars are ALWAYS computed dynamically as `missions.size * StoryDifficulty.entries.size * 5`.
 */
data class CampaignActDef(
    val id: String,
    val actNumber: Int,
    val actNumeral: String,
    val title: String,
    val subtitle: String,
    val synopsis: String,
    val featuredRangerId: String,
    @param:DrawableRes val posterRes: Int,
    val accentColor: Color,
    val secondaryColor: Color,
    val missions: List<ActMissionDef>,
    val completionPackage: ActCompletionRewardPackage,
    val milestones: List<ActStarMilestoneDef>,
    val challenges: List<ActChallengeDef>,
    val mastery: ActMasteryDef,
) {
    val missionCount: Int get() = missions.size
    val difficultyCount: Int get() = StoryDifficulty.entries.size
    val maxStars: Int get() = missionCount * difficultyCount * PerformanceRatingConfig.MAX_STARS
    val finalMissionId: String get() = missions.last().id
}

data class ActProgressSnapshot(
    val act: CampaignActDef,
    val earnedStars: Int,
    val maxStars: Int,
    val storyCompleted: Boolean,
    val unrestrictedReplayUnlocked: Boolean,
    val completedMissionsNormalOrHigher: Int,
    val completedChallengesCount: Int,
    val totalChallengesCount: Int,
    val masteryUnlocked: Boolean,
    val masteryClaimed: Boolean,
) {
    val starProgressFraction: Float
        get() = if (maxStars <= 0) 0f else (earnedStars.toFloat() / maxStars.toFloat()).coerceIn(0f, 1f)
}

/**
 * Authoritative Earth Prime Campaign Catalog.
 * Launches with complete Act I: "The Beginning of the Crisis" (9 chronological missions covering
 * every confirmed story beat) and cleanly supports adding Act II, Act III, and beyond.
 */
object EarthPrimeCampaignCatalog {

    const val ACT_1_ID = "act1_beginning_of_crisis"
    const val ACT_2_ID = "act_2_galaxies_divide"
    const val ACT_3_ID = "act_3_upcoming"
    const val DAIRANGER_RED_ID = "dairanger_red"
    const val LOST_GALAXY_GREEN_ID = "lost_galaxy_green"
    const val LOST_GALAXY_GREEN_ORION_SUIT_ID = "suit_lost_galaxy_green_orion"
    const val LOST_GALAXY_PHOENIX_ID = "lost_galaxy_phoenix"
    const val IN_SPACE_YELLOW_ID = "in_space_yellow"
    const val IN_SPACE_PINK_ID = "in_space_pink"
    const val RED_DRAGON_ZORD_ID = "zord_red_dragon_thunder"
    const val CONDOR_ZORD_ID = "zord_condor_galactazord"
    const val STRATOFORCE_ZORD_ID = "zord_stratoforce_megazord"
    const val STRATOFORCE_MEGAZORD_ID = STRATOFORCE_ZORD_ID
    const val ASTRO_MEGAZORD_ID = "zord_astro_megazord"
    const val RED_DRAGON_EVENT_ID = "sp_zord_red_dragon_thunder"
    const val GALAXY_TOWER_EVENT_ID = "tower_galaxy_stratoforce"

    /**
     * Approved assets saved strictly for Campaign Act III and its post-Act III Astro Megaship Event.
     * Not earnable via Loot Pods, Color Season Passes, Shops, Expeditions, or shard assembly.
     */
    val ACT_3_RESERVED_RANGER_IDS: Set<String> = setOf(
        IN_SPACE_YELLOW_ID,
        IN_SPACE_PINK_ID,
    )

    val ACT_3_RESERVED_ZORD_IDS: Set<String> = setOf(
        ASTRO_MEGAZORD_ID,
    )

    fun isAct3ReservedRanger(rangerId: String): Boolean = rangerId in ACT_3_RESERVED_RANGER_IDS

    fun isAct3ReservedZord(zordId: String): Boolean = zordId in ACT_3_RESERVED_ZORD_IDS

    const val ACT_1_M1 = "act1_m1_arrival"
    const val ACT_1_M2 = "act1_m2_investigate"
    const val ACT_1_M3 = "act1_m3_abduction"
    const val ACT_1_M4 = "act1_m4_sabotage"
    const val ACT_1_M5 = "act1_m5_kaku_revealed"
    const val ACT_1_M6 = "act1_m6_protect_kaku"
    const val ACT_1_M7 = "act1_m7_portal_growth"
    const val ACT_1_M8 = "act1_m8_red_dragon_battle"
    const val ACT_1_M9 = "act1_m9_what_is_earth_prime"

    const val ACT_2_M1 = "act2_m1_warehouse_briefing"
    const val ACT_2_M2 = "act2_m2_terra_venture_comms"
    const val ACT_2_M3 = "act2_m3_evacuation_corridor"
    const val ACT_2_M4 = "act2_m4_shelter_perimeter"
    const val ACT_2_M5 = "act2_m5_mysterious_arrival"
    const val ACT_2_M6 = "act2_m6_warehouse_ambush"
    const val ACT_2_M7 = "act2_m7_lights_of_orion"
    const val ACT_2_M8 = "act2_m8_rangers_counterattack"
    const val ACT_2_M9 = "act2_m9_growth_beam"
    const val ACT_2_M10 = "act2_m10_multi_zord_clash"
    const val ACT_2_M11 = "act2_m11_shuttle_evacuation"

    // Dedicated challenge telemetry stat keys stored in PlayerProfile.expeditionStats / missionDifficultyClears / completedActChallenges
    const val CHALLENGE_ACT1_PROTECT_PERFECT = "chal_act1_protect_kaku_high_hp"
    const val CHALLENGE_ACT1_RESCUE_FAST = "chal_act1_rescue_swift"
    const val CHALLENGE_ACT1_HARD_CLEAR = "chal_act1_hard_crusader"
    const val CHALLENGE_ACT1_DRAGON_SLAYER = "chal_act1_dragon_thunder_clear"
    const val CHALLENGE_ACT1_NIGHTMARE_TRIAL = "chal_act1_nightmare_victor"

    const val CHALLENGE_ACT2_EVACUATION_HERO = "chal_act2_evacuation_hero"
    const val CHALLENGE_ACT2_SHUTTLE_GUARD = CHALLENGE_ACT2_EVACUATION_HERO
    const val CHALLENGE_ACT2_PHOENIX_ASCENT = "chal_act2_phoenix_ascent"
    const val CHALLENGE_ACT2_MULTI_ZORD_VICTOR = "chal_act2_multi_zord_victor"
    const val CHALLENGE_ACT2_HARD_DEFENDER = "chal_act2_hard_defender"
    const val CHALLENGE_ACT2_NIGHTMARE_GALAXY = "chal_act2_nightmare_galaxy"

    val act1ProtectedMasterKaku = ProtectedAllyDef(
        id = "protected_master_kaku",
        name = "Master Kaku",
        title = "Injured Martial Grandmaster",
        maxHp = 1050,
        downedSpriteRes = R.drawable.img_mentor_master_kaku_downed,
        accentColor = Color(0xFF991B1B),
        isDownedThroughout = true,
        enemyTargetChancePct = 36,
    )

    val act1Missions: List<ActMissionDef> = listOf(
        // MISSION 1: Arrival on Earth Prime
        ActMissionDef(
            id = ACT_1_M1,
            actId = ACT_1_ID,
            missionCode = "1-1",
            missionIndex = 0,
            title = "Arrival on Earth Prime",
            subtitle = "A Grid Energy Portal opens above a devastated city street. Step forward as Dairanger Red and rescue trapped civilians!",
            storyBeatLabel = "BEAT 1 • PORTAL ARRIVAL",
            recommendedPower = 300,
            recommendedLevel = 1,
            targetTurns = 5,
            isRescueMission = true,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            opponents = listOf(
                CampaignOpponentDef("ep_raider_1", "Portal Raider Scout", OpponentTier.MINOR, "Grid Anomaly Force", 340, 52, 22, 82, Color(0xFF64748B)),
                CampaignOpponentDef("ep_raider_2", "Portal Raider Trooper", OpponentTier.MINOR, "Grid Anomaly Force", 360, 56, 24, 86, Color(0xFF475569)),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m1_intro",
                title = "Issue #1: Shattered Sky",
                locationLabel = "EARTH PRIME • DEVASTATED AVENUE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Alpha 5",
                        speakerRole = "Morphin Grid Guide",
                        portraitKey = "alpha_5",
                        dialogue = "Ai-yi-yi! Ranger, abnormal Morphin Grid Energy Portals are opening across Earth Prime! Follow the story missions to earn up to 5 Stars per difficulty and uncover who is behind the crisis!",
                        captionNarration = "TERRA VENTURE TELEMETRY — ANOMALY DETECTED",
                        accentColor = MorphinGold,
                        isAlpha5Guide = true,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = "grid_portal",
                        dialogue = "Smoke coils over a shattered city street. With a thunderous crack, a swirling cyan-and-gold Grid Energy Portal tears open in the twilight sky.",
                        captionNarration = "EARTH PRIME — SECTOR 01",
                        accentColor = CyberCyan,
                        highlightGridPortal = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "Featured Story Ranger (Trial)",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Where am I...? That rift pulled me straight out of my world. Wait—civilians are pinned down under attack! Hold on, I'm coming!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act1_m1_outro",
                title = "Civilians Secured",
                locationLabel = "EARTH PRIME • SHATTERED INTERSECTION",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Get to cover! Those soldiers aren't Cotpotros... I need to find out what this city is and why they're hunting innocent people.",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 180,
            rewardCrystals = 20,
            rewardKeys = 1,
            rewardPassXp = 30,
            rewardAlloys = 2,
            rewardCores = 2,
        ),

        // MISSION 2: Investigating the Area
        ActMissionDef(
            id = ACT_1_M2,
            actId = ACT_1_ID,
            missionCode = "1-2",
            missionIndex = 1,
            title = "Shadows in the Ruins",
            subtitle = "Explore the wrecked avenues, track an unfamiliar enemy patrol, and intercept their vanguard before they raise the alarm.",
            storyBeatLabel = "BEAT 2 • RECONNAISSANCE",
            recommendedPower = 380,
            recommendedLevel = 3,
            targetTurns = 5,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            opponents = listOf(
                CampaignOpponentDef("ep_patrol_1", "Rift Patrol Striker", OpponentTier.MINOR, "Grid Anomaly Force", 410, 62, 28, 88, Color(0xFF475569)),
                CampaignOpponentDef("ep_patrol_2", "Rift Patrol Recon", OpponentTier.MINOR, "Grid Anomaly Force", 420, 66, 26, 92, Color(0xFF334155)),
                CampaignOpponentDef("ep_patrol_lead", "Vanguard Enforcer", OpponentTier.MAJOR, "Grid Anomaly Force", 560, 78, 36, 90, ShadowViolet),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m2_intro",
                title = "Issue #2: Unfamiliar Banner",
                locationLabel = "EARTH PRIME • RUINED DISTRICT",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "There—an armed enemy patrol moving toward the civic plaza. I've never seen armor like theirs before. I'll follow them closely and see where they're heading.",
                        captionNarration = "SHADOWING THE HOSTILE PATROL...",
                        accentColor = RangerCrimson,
                    ),
                    ComicPanelDef(
                        speakerName = "Vanguard Enforcer",
                        speakerRole = "Hostile Patrol Leader",
                        portraitKey = "enemy_enforcer",
                        dialogue = "Movement on the ridge! A red warrior—eliminate him before he reaches the loading zone!",
                        accentColor = ShadowViolet,
                    ),
                ),
            ),
            rewardCoins = 210,
            rewardCrystals = 22,
            rewardKeys = 1,
            rewardPassXp = 34,
            rewardAlloys = 2,
            rewardCores = 2,
        ),

        // MISSION 3: The Abduction Operation
        ActMissionDef(
            id = ACT_1_M3,
            actId = ACT_1_ID,
            missionCode = "1-3",
            missionIndex = 2,
            title = "The Abduction Operation",
            subtitle = "Enemies are forcing captured civilians onto parked dropships. Break their line and free the prisoners!",
            storyBeatLabel = "BEAT 3 • CIVILIAN RESCUE",
            recommendedPower = 460,
            recommendedLevel = 5,
            targetTurns = 6,
            isRescueMission = true,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_expedition_bg_angel_grove_highway,
            opponents = listOf(
                CampaignOpponentDef("ep_loader_1", "Dropship Guard", OpponentTier.MINOR, "Grid Anomaly Force", 470, 72, 34, 90, Color(0xFF475569)),
                CampaignOpponentDef("ep_loader_2", "Containment Trooper", OpponentTier.MINOR, "Grid Anomaly Force", 490, 74, 34, 92, Color(0xFF64748B)),
                CampaignOpponentDef("ep_warden", "Abduction Warden", OpponentTier.MAJOR, "Grid Anomaly Force", 680, 92, 44, 94, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m3_intro",
                title = "Issue #3: The Dropship Yards",
                locationLabel = "EARTH PRIME • LANDING PLAZA",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "They're herding civilians straight onto those parked transport ships! Not on my watch—Star Sword, ready!",
                        captionNarration = "DOZENS OF CIVILIANS TRAPPED BY THE LOADING RAMPS",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act1_m3_outro",
                title = "Breakout!",
                locationLabel = "EARTH PRIME • LANDING PLAZA",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "The locks are broken—everyone, get clear of the ships! Wait... what's that hissing near the fuel pods?!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            rewardCoins = 240,
            rewardCrystals = 26,
            rewardKeys = 1,
            rewardPassXp = 38,
            rewardAlloys = 3,
            rewardCores = 2,
        ),

        // MISSION 4: The Ship Explosions
        ActMissionDef(
            id = ACT_1_M4,
            actId = ACT_1_ID,
            missionCode = "1-4",
            missionIndex = 3,
            title = "Flames Over the Dropships",
            subtitle = "Sudden explosions tear through the parked enemy transports! Hold off the panic-stricken troops while the civilians escape.",
            storyBeatLabel = "BEAT 4 • SHIP SABOTAGE",
            recommendedPower = 540,
            recommendedLevel = 7,
            targetTurns = 6,
            isRescueMission = true,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_expedition_bg_desert_foundry,
            opponents = listOf(
                CampaignOpponentDef("ep_shock_1", "Shock Trooper Alpha", OpponentTier.MINOR, "Grid Anomaly Force", 530, 82, 38, 94, Color(0xFF991B1B)),
                CampaignOpponentDef("ep_shock_2", "Shock Trooper Beta", OpponentTier.MINOR, "Grid Anomaly Force", 540, 84, 38, 96, Color(0xFFB91C1C)),
                CampaignOpponentDef("ep_pyro_cmd", "Siege Pyromancer", OpponentTier.MAJOR, "Grid Anomaly Force", 780, 102, 48, 98, MorphinGold),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m4_intro",
                title = "Issue #4: Chain Detonation",
                locationLabel = "EARTH PRIME • BURNING RUNWAY",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = "explosion",
                        dialogue = "BOOM! Rapid precision charges detonate along the enemy dropships' engines, sending shockwaves down the plaza as civilians sprint for safety!",
                        captionNarration = "THE ENEMY TRANSPORTS ERUPT IN FLAMES!",
                        accentColor = MorphinGold,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Who blew up their transports?! Whoever it is, they just bought these people a chance to escape—I'll hold the line!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 270,
            rewardCrystals = 30,
            rewardKeys = 1,
            rewardPassXp = 42,
            rewardAlloys = 3,
            rewardCores = 3,
        ),

        // MISSION 5: Mid-Act Milestone — Master Kaku Revealed & Ambushed
        ActMissionDef(
            id = ACT_1_M5,
            actId = ACT_1_ID,
            missionCode = "1-5",
            missionIndex = 4,
            title = "The Saboteur Revealed",
            subtitle = "Through the smoke steps Master Kaku—the mind behind the ship explosions! Repel the counterattack before the enemy commander strikes.",
            storyBeatLabel = "BEAT 5 • MID-ACT MILESTONE",
            recommendedPower = 620,
            recommendedLevel = 9,
            targetTurns = 6,
            isMidActMilestone = true,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            opponents = listOf(
                CampaignOpponentDef("ep_elite_1", "Rift Striker Elite", OpponentTier.MINOR, "Grid Anomaly Force", 600, 92, 44, 96, Color(0xFF475569)),
                CampaignOpponentDef("ep_elite_2", "Rift Vanguard Heavy", OpponentTier.MAJOR, "Grid Anomaly Force", 840, 112, 54, 98, ShadowViolet),
                CampaignOpponentDef("ep_major_foe_phase1", "Dread General Vexor", OpponentTier.BOSS, "Grid Anomaly Force", 1020, 126, 60, 102, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m5_intro",
                title = "Issue #5: Master Kaku!",
                locationLabel = "EARTH PRIME • SMOKE-SHROUDED SQUARE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Martial Grandmaster",
                        portraitKey = "master_kaku",
                        dialogue = "Well fought, Red! Their vessels won't take a single soul from this city while we still stand!",
                        captionNarration = "STEPPING THROUGH THE SMOKE OF THE SABOTAGED SHIPS...",
                        accentColor = Color(0xFF991B1B),
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Master Kaku?! You were pulled through the portal too! Careful—their commander is closing in!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act1_m5_outro",
                title = "Ambush from Behind!",
                locationLabel = "EARTH PRIME • SHATTERED SQUARE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dread General Vexor",
                        speakerRole = "Hostile Commander",
                        portraitKey = "enemy_boss",
                        dialogue = "Foolish elder—your sabotage ends right here!",
                        captionNarration = "VEXOR STRIKES MASTER KAKU FROM BEHIND WITH A DEVASTATING BLOW!",
                        accentColor = ShadowViolet,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "MASTER KAKU!! Stay down—I won't let them touch you again!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 320,
            rewardCrystals = 36,
            rewardKeys = 2,
            rewardPassXp = 50,
            rewardAlloys = 4,
            rewardCores = 3,
        ),

        // MISSION 6: CRITICAL ENCOUNTER — Protect the Master
        ActMissionDef(
            id = ACT_1_M6,
            actId = ACT_1_ID,
            missionCode = "1-6",
            missionIndex = 5,
            title = "Protect the Master",
            subtitle = "Master Kaku lies injured on the battlefield! Defeat all hostile forces while keeping Master Kaku alive—if his HP hits 0, the mission fails!",
            storyBeatLabel = "BEAT 6 • PROTECT MASTER KAKU",
            recommendedPower = 700,
            recommendedLevel = 11,
            targetTurns = 7,
            protectedAlly = act1ProtectedMasterKaku,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            opponents = listOf(
                CampaignOpponentDef("ep_assassin_1", "Rift Blade Stalker", OpponentTier.MINOR, "Grid Anomaly Force", 640, 96, 46, 102, Color(0xFF7C3AED)),
                CampaignOpponentDef("ep_assassin_2", "Rift Lancer", OpponentTier.MINOR, "Grid Anomaly Force", 660, 98, 48, 100, Color(0xFF475569)),
                CampaignOpponentDef("ep_major_foe_protect", "Dread General Vexor", OpponentTier.BOSS, "Grid Anomaly Force", 1180, 134, 62, 104, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m6_intro",
                title = "Issue #6: Shield of the Dragon",
                locationLabel = "EARTH PRIME • FALLEN PLAZA",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Downed Ally (Protect!)",
                        portraitKey = "master_kaku_downed",
                        dialogue = "Urgh... my shoulder... Do not worry for me, Red—watch their blades! Focus your Qi!",
                        captionNarration = "OBJECTIVE: PROTECT MASTER KAKU — MISSION FAILS IF HIS HP REACHES 0",
                        accentColor = Color(0xFF991B1B),
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Get back! Anyone who wants Master Kaku has to go through me first!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act1_m6_outro",
                title = "The Line Held",
                locationLabel = "EARTH PRIME • FALLEN PLAZA",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dread General Vexor",
                        speakerRole = "Hostile Commander",
                        portraitKey = "enemy_boss",
                        dialogue = "Impossible... beaten back by a lone warrior?! No—look above you! The Grid Portal is answering my call!",
                        accentColor = ShadowViolet,
                        highlightGridPortal = true,
                    ),
                ),
            ),
            rewardCoins = 380,
            rewardCrystals = 42,
            rewardKeys = 2,
            rewardPassXp = 58,
            rewardAlloys = 4,
            rewardCores = 4,
        ),

        // MISSION 7: Portal-Enhanced Enemy
        ActMissionDef(
            id = ACT_1_M7,
            actId = ACT_1_ID,
            missionCode = "1-7",
            missionIndex = 6,
            title = "Surge of the Grid Portal",
            subtitle = "A Grid Energy Portal fires a beam into the fallen commander, triggering exponential growth! Clear his surging guard before he towers over the skyline.",
            storyBeatLabel = "BEAT 7 • PORTAL ENHANCEMENT",
            recommendedPower = 780,
            recommendedLevel = 13,
            targetTurns = 6,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            environmentCue = "EARTH_PRIME_PORTAL_SURGE",
            opponents = listOf(
                CampaignOpponentDef("ep_surge_1", "Portal-Charged Sentinel", OpponentTier.MINOR, "Grid Anomaly Force", 710, 108, 52, 100, CyberCyan),
                CampaignOpponentDef("ep_surge_2", "Rift Conduit Guard", OpponentTier.MAJOR, "Grid Anomaly Force", 960, 128, 60, 104, ShadowViolet),
                CampaignOpponentDef("ep_vexor_surging", "Overcharged Vexor", OpponentTier.BOSS, "Grid Anomaly Force", 1280, 144, 68, 106, MorphinGold),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m7_intro",
                title = "Issue #7: Anomaly Beam",
                locationLabel = "EARTH PRIME • PORTAL EPICENTER",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Terra Venture Comms",
                        speakerRole = "Lost Galaxy Monitoring Array",
                        portraitKey = "terra_venture",
                        dialogue = "Alert! Massive Morphin Grid Portal discharge detected over Earth Prime Sector 01—hostile bio-signature expanding exponentially!",
                        captionNarration = "TERRA VENTURE ORBITAL RELAY",
                        accentColor = CyberCyan,
                        isTerraVentureComms = true,
                        highlightGridPortal = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "A beam straight from the portal—he's growing! I have to break through his guard before he crushes the whole block!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act1_m7_outro",
                title = "Titanic Transformation",
                locationLabel = "EARTH PRIME • SHATTERED SKYLINE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "He's gigantic! Master Kaku, stay clear—I'm calling on all my Qi! COME FORTH, RED DRAGON THUNDER ZORD!!",
                        captionNarration = "DAIRANGER RED FOCUSES HIS QI AND SUMMONS THE RED DRAGON THUNDER ZORD!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 420,
            rewardCrystals = 48,
            rewardKeys = 2,
            rewardPassXp = 64,
            rewardAlloys = 5,
            rewardCores = 4,
        ),

        // MISSION 8: Red Dragon Thunder Zord Story Battle (Dragon Form Trial Summon)
        ActMissionDef(
            id = ACT_1_M8,
            actId = ACT_1_ID,
            missionCode = "1-8",
            missionIndex = 7,
            title = "Awaken, Red Dragon!",
            subtitle = "Command the Red Dragon Thunder Zord in Dragon Form to bring down Portal-Empowered Giant Vexor! (Temporary Story Summon)",
            storyBeatLabel = "BEAT 8 • RED DRAGON ZORD BATTLE",
            recommendedPower = 850,
            recommendedLevel = 15,
            targetTurns = 6,
            isStoryZordMission = true,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            forcedStoryZordId = RED_DRAGON_ZORD_ID,
            forcedStoryZordFormId = "dragon",
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            environmentCue = "EARTH_PRIME_PORTAL_SURGE",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "ep_giant_vexor",
                name = "Portal-Empowered Giant Vexor",
                tier = OpponentTier.GIANT_BOSS,
                faction = "Grid Anomaly Force",
                hp = 2650,
                atk = 215,
                def = 112,
                spd = 96,
                color = ShadowViolet,
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m8_intro",
                title = "Issue #8: Roar of the Thunder Dragon",
                locationLabel = "EARTH PRIME • BURNING SKYLINE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Alpha 5",
                        speakerRole = "Morphin Grid Guide",
                        portraitKey = "alpha_5",
                        dialogue = "Incredible! Dairanger Red's Qi answered across dimensions—the Red Dragon Thunder Zord has arrived in Dragon Form! Bring that giant down!",
                        captionNarration = "STORY TRIAL ZORD DEPLOYED — DRAGON FORM",
                        accentColor = MorphinGold,
                        isAlpha5Guide = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Red Dragon Thunder Zord—strike with the fury of heaven and earth!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act1_m8_outro",
                title = "Giant Fallen",
                locationLabel = "EARTH PRIME • DUST-FILLED AVENUE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = RED_DRAGON_ZORD_ID,
                        dialogue = "In a tempest of crimson lightning, Portal-Empowered Vexor collapses and vanishes back into unstable static as the Red Dragon Thunder Zord ascends into the clouds.",
                        captionNarration = "THE GIANT THREAT IS NEUTRALIZED!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            rewardCoins = 480,
            rewardCrystals = 55,
            rewardKeys = 2,
            rewardPassXp = 74,
            rewardAlloys = 6,
            rewardCores = 5,
        ),

        // MISSION 9: Act I Finale — Aftermath & Lost Galaxy Green Arrival ("What is Earth Prime?")
        ActMissionDef(
            id = ACT_1_M9,
            actId = ACT_1_ID,
            missionCode = "1-9",
            missionIndex = 8,
            title = "What Is Earth Prime?",
            subtitle = "Clear the last hostile stragglers securing the square and witness a mysterious Ranger step out from the dust.",
            storyBeatLabel = "BEAT 9 • ACT I FINALE",
            recommendedPower = 900,
            recommendedLevel = 16,
            targetTurns = 6,
            isActFinale = true,
            forcedTrialRangerId = DAIRANGER_RED_ID,
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            opponents = listOf(
                CampaignOpponentDef("ep_remnant_1", "Rift Remnant Trooper", OpponentTier.MINOR, "Grid Anomaly Force", 720, 108, 52, 98, Color(0xFF475569)),
                CampaignOpponentDef("ep_remnant_2", "Rift Remnant Captain", OpponentTier.MAJOR, "Grid Anomaly Force", 1020, 134, 62, 102, ShadowViolet),
                CampaignOpponentDef("ep_remnant_warden", "Portal Anchor Warden", OpponentTier.BOSS, "Grid Anomaly Force", 1320, 148, 70, 104, CyberCyan),
            ),
            introScene = ComicSceneDef(
                id = "scene_act1_m9_intro",
                title = "Issue #9: Clearing the Dust",
                locationLabel = "EARTH PRIME • AFTERMATH SQUARE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Hold on, Master Kaku—one last wave of stragglers is trying to seal the exit. Once they're down, we can finally catch our breath!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act1_m9_outro",
                title = "Act I Finale: A New Arrival",
                locationLabel = "EARTH PRIME • TWILIGHT RUINS",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Take my hand, Master Kaku. It's over—the monster is gone and the street is clear.",
                        captionNarration = "AS THE DUST SETTLES, DAIRANGER RED HELPS MASTER KAKU TO HIS FEET.",
                        accentColor = RangerCrimson,
                    ),
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Martial Grandmaster",
                        portraitKey = "master_kaku",
                        dialogue = "Wait... Red. Look behind you.",
                        captionNarration = "A LONE SILHOUETTE STEPS SLOWLY OUT OF THE RISING SMOKE...",
                        accentColor = Color(0xFF991B1B),
                    ),
                    ComicPanelDef(
                        speakerName = "Lost Galaxy Green Ranger",
                        speakerRole = "Terra Venture Defense Force",
                        portraitKey = "lost_galaxy_green",
                        dialogue = "Incredible work out there, both of you. While your Zord kept that giant busy, I got the civilians to safety and routed them to shelter.",
                        captionNarration = "THE SILHOUETTE RESOLVES INTO THE LOST GALAXY GREEN RANGER!",
                        accentColor = DragonEmerald,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Lost Galaxy Green Ranger",
                        speakerRole = "Terra Venture Defense Force",
                        portraitKey = "lost_galaxy_green",
                        dialogue = "We've been tracking these Morphin Grid Portals from Terra Venture, and this attack isn't isolated. Something dangerous is happening all over Earth Prime.",
                        accentColor = DragonEmerald,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red & Master Kaku",
                        speakerRole = "Act I Cliffhanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "\"What is Earth Prime?\"",
                        captionNarration = "END OF ACT I — TO BE CONTINUED IN ACT II...",
                        accentColor = MorphinGold,
                        isCutToBlack = true,
                    ),
                ),
            ),
            rewardCoins = 600,
            rewardCrystals = 75,
            rewardKeys = 3,
            rewardPassXp = 92,
            rewardAlloys = 8,
            rewardCores = 6,
            rewardGridCreds = 25,
        ),
    )

    val act1Milestones: List<ActStarMilestoneDef> = listOf(
        ActStarMilestoneDef("ms_act1_25", ACT_1_ID, 25, "25% Act I Star Cache", 500, 50, 2, 4, DragonEmerald),
        ActStarMilestoneDef("ms_act1_50", ACT_1_ID, 50, "50% Act I Grid Vault", 850, 90, 3, 6, CyberCyan),
        ActStarMilestoneDef("ms_act1_75", ACT_1_ID, 75, "75% Act I Dragon Reliquary", 1300, 140, 4, 10, ShadowViolet),
        ActStarMilestoneDef("ms_act1_100", ACT_1_ID, 100, "100% Act I Sovereign Chest", 2200, 250, 6, 16, MorphinGold),
    )

    val act1Challenges: List<ActChallengeDef> = listOf(
        ActChallengeDef(
            id = CHALLENGE_ACT1_PROTECT_PERFECT,
            actId = ACT_1_ID,
            title = "Unbroken Shield of Kaku",
            description = "Complete Mission 1-6 (Protect the Master) with Master Kaku above 75% HP.",
            category = ActChallengeCategory.ACT_SPECIFIC,
            rewardCoins = 450,
            rewardCrystals = 45,
            rewardCores = 4,
            isCompleted = { profile -> CHALLENGE_ACT1_PROTECT_PERFECT in profile.completedActChallenges },
            progressLabel = { profile -> if (CHALLENGE_ACT1_PROTECT_PERFECT in profile.completedActChallenges) "COMPLETED" else "0 / 1" },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT1_RESCUE_FAST,
            actId = ACT_1_ID,
            title = "Rapid Evacuation",
            description = "Clear all 3 Civilian Rescue missions (1-1, 1-3, 1-4) on any difficulty.",
            category = ActChallengeCategory.STORY,
            rewardCoins = 350,
            rewardCrystals = 35,
            rewardCores = 3,
            isCompleted = { profile ->
                listOf(ACT_1_M1, ACT_1_M3, ACT_1_M4).all { mId ->
                    isMissionCleared(profile, mId)
                }
            },
            progressLabel = { profile ->
                val done = listOf(ACT_1_M1, ACT_1_M3, ACT_1_M4).count { mId ->
                    isMissionCleared(profile, mId)
                }
                "$done / 3 Rescue Stages"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT1_DRAGON_SLAYER,
            actId = ACT_1_ID,
            title = "Celestial Dragon Roar",
            description = "Defeat Portal-Empowered Giant Vexor in Mission 1-8 (Awaken, Red Dragon!).",
            category = ActChallengeCategory.COMBAT,
            rewardCoins = 400,
            rewardCrystals = 40,
            rewardCores = 4,
            isCompleted = { profile ->
                isMissionCleared(profile, ACT_1_M8)
            },
            progressLabel = { profile ->
                if (isMissionCleared(profile, ACT_1_M8)) "COMPLETED" else "0 / 1"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT1_HARD_CLEAR,
            actId = ACT_1_ID,
            title = "Hardened Defender",
            description = "Complete at least 5 Act I missions on Hard difficulty or higher.",
            category = ActChallengeCategory.DIFFICULTY,
            rewardCoins = 600,
            rewardCrystals = 65,
            rewardCores = 5,
            isCompleted = { profile ->
                countMissionsClearedAtDifficultyOrHigher(profile, ACT_1_ID, StoryDifficulty.HARD) >= 5
            },
            progressLabel = { profile ->
                val c = countMissionsClearedAtDifficultyOrHigher(profile, ACT_1_ID, StoryDifficulty.HARD).coerceAtMost(5)
                "$c / 5 Hard+ Clears"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT1_NIGHTMARE_TRIAL,
            actId = ACT_1_ID,
            title = "Crisis Overlord",
            description = "Complete any Act I mission on Nightmare difficulty.",
            category = ActChallengeCategory.DIFFICULTY,
            rewardCoins = 850,
            rewardCrystals = 95,
            rewardCores = 6,
            isCompleted = { profile ->
                countMissionsClearedAtDifficultyOrHigher(profile, ACT_1_ID, StoryDifficulty.NIGHTMARE) >= 1
            },
            progressLabel = { profile ->
                val c = countMissionsClearedAtDifficultyOrHigher(profile, ACT_1_ID, StoryDifficulty.NIGHTMARE).coerceAtMost(1)
                "$c / 1 Nightmare Clear"
            },
        ),
    )

    val act1: CampaignActDef = CampaignActDef(
        id = ACT_1_ID,
        actNumber = 1,
        actNumeral = "ACT I",
        title = "The Beginning of the Crisis",
        subtitle = "Dairanger Red • Master Kaku • Grid Energy Portals",
        synopsis = "Abnormal Morphin Grid Energy Portals tear open above Earth Prime, pulling Dairanger Red and Master Kaku into a devastated city under siege. Protect the innocent, defend Master Kaku, awaken the Red Dragon Thunder Zord, and discover the truth behind Earth Prime.",
        featuredRangerId = DAIRANGER_RED_ID,
        posterRes = R.drawable.img_campaign_act1_poster,
        accentColor = RangerCrimson,
        secondaryColor = MorphinGold,
        missions = act1Missions,
        completionPackage = ActCompletionRewardPackage(
            actId = ACT_1_ID,
            permanentRangerId = DAIRANGER_RED_ID,
            unlocksPermanentEventId = RED_DRAGON_EVENT_ID,
            powerCoins = 1200,
            morphinCrystals = 150,
            supplyKeys = 4,
            upgradeCores = 8,
            summaryText = "Permanently unlocks Dairanger Red (Base Lv.1 • 1★), Unrestricted Act I Replay, and the Permanent Red Dragon Thunder Zord Event!",
        ),
        milestones = act1Milestones,
        challenges = act1Challenges,
        mastery = ActMasteryDef(
            actId = ACT_1_ID,
            title = "Act I Mastery: Dragon of Earth Prime",
            description = "Optional Mastery State: Earn 75%+ of Act I's total Stars across difficulties and complete at least 4 Act I Challenges.",
            requiredStarPercent = 75,
            requiredCompletedChallenges = 4,
            rewardCoins = 1800,
            rewardCrystals = 220,
            rewardSupplyKeys = 6,
            rewardTitleBadge = "Dragon of Earth Prime",
        ),
    )

    val act2Missions: List<ActMissionDef> = listOf(
        // MISSION 2-1: Arrival and Briefing at the Resistance Warehouse (BEAT 1)
        ActMissionDef(
            id = ACT_2_M1,
            actId = ACT_2_ID,
            missionCode = "2-1",
            missionIndex = 0,
            title = "Resistance Warehouse Briefing",
            subtitle = "Arrive at the resistance warehouse with Damon, Dairanger Red, and Master Kaku. Secure the outer perimeter while Damon explains the interdimensional crisis on Earth Prime.",
            storyBeatLabel = "BEAT 1 • ARRIVAL & BRIEFING",
            recommendedPower = 940,
            recommendedLevel = 17,
            targetTurns = 6,
            forcedTrialRangerIds = listOf(LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_resistance_warehouse,
            opponents = listOf(
                CampaignOpponentDef("ep2_scout_1", "Rift Recon Stalker", OpponentTier.MINOR, "Interdimensional Legion", 760, 114, 54, 100, Color(0xFF475569)),
                CampaignOpponentDef("ep2_scout_2", "Rift Recon Vanguard", OpponentTier.MINOR, "Interdimensional Legion", 790, 118, 56, 102, Color(0xFF334155)),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m1_intro",
                title = "Act II • Issue #1: Welcome to Earth Prime",
                locationLabel = "EARTH PRIME • RESISTANCE WAREHOUSE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "Inside, quick—this warehouse is our forward refuge. Listen closely: you're on Earth Prime, an alternate reality at the center of an interdimensional crisis.",
                        captionNarration = "DAMON BRIEFING DAIRANGER RED AND MASTER KAKU INSIDE THE REFUGE",
                        accentColor = DragonEmerald,
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "These portal attacks extend far beyond this city. If the resistance is going to survive, we have to understand the larger threat and coordinate our response—right after we clear those scouts outside!",
                        accentColor = DragonEmerald,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "An entire world caught in the crossfire... Master Kaku, stay by the command console. Damon and I will sweep the street!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 420,
            rewardCrystals = 45,
            rewardKeys = 1,
            rewardPassXp = 58,
            rewardAlloys = 5,
            rewardCores = 4,
        ),

        // MISSION 2-2: Contacting Terra Venture (BEAT 2)
        ActMissionDef(
            id = ACT_2_M2,
            actId = ACT_2_ID,
            missionCode = "2-2",
            missionIndex = 1,
            title = "Uplink to Terra Venture",
            subtitle = "Defend the warehouse communications relay while Damon establishes contact with Terra Venture to report the displaced civilians and request an evacuation shuttle.",
            storyBeatLabel = "BEAT 2 • CONTACTING TERRA VENTURE",
            recommendedPower = 980,
            recommendedLevel = 18,
            targetTurns = 6,
            forcedTrialRangerIds = listOf(LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_resistance_warehouse,
            opponents = listOf(
                CampaignOpponentDef("ep2_jammer_1", "Signal Jammer Trooper", OpponentTier.MINOR, "Interdimensional Legion", 800, 120, 58, 102, CyberCyan),
                CampaignOpponentDef("ep2_jammer_2", "Relay Saboteur", OpponentTier.MAJOR, "Interdimensional Legion", 1060, 138, 64, 104, ShadowViolet),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m2_intro",
                title = "Act II • Issue #2: Orbital Signal",
                locationLabel = "EARTH PRIME • WAREHOUSE COMMS BAY",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "Terra Venture Command, this is Damon! Uploading our coordinates now—the city is heavily damaged, displaced civilians are pouring in, and we need an emergency evacuation plan.",
                        captionNarration = "ESTABLISHING LONG-RANGE SUBSPACE UPLINK TO TERRA VENTURE...",
                        accentColor = DragonEmerald,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Terra Venture Comms",
                        speakerRole = "Orbital Command Relay",
                        portraitKey = "terra_venture",
                        dialogue = "Copy that, Green Ranger. Multiple Lost Galaxy Ranger teams are currently deployed across different regions of Earth Prime—and each team has encountered other Rangers, forging new alliances in the global resistance.",
                        captionNarration = "TERRA VENTURE STRATEGIC BRIEFING",
                        accentColor = CyberCyan,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Terra Venture Comms",
                        speakerRole = "Orbital Command Relay",
                        portraitKey = "terra_venture",
                        dialogue = "We are prepping a high-capacity rescue shuttle to evacuate your civilians as soon as you secure a safe landing window. Hold your sector until the shuttle arrives!",
                        accentColor = CyberCyan,
                        isTerraVentureComms = true,
                    ),
                ),
            ),
            rewardCoins = 440,
            rewardCrystals = 48,
            rewardKeys = 1,
            rewardPassXp = 62,
            rewardAlloys = 5,
            rewardCores = 4,
        ),

        // MISSION 2-3: Civilian Evacuation Operations — Corridor (BEAT 3A)
        ActMissionDef(
            id = ACT_2_M3,
            actId = ACT_2_ID,
            missionCode = "2-3",
            missionIndex = 2,
            title = "Evacuation Corridor",
            subtitle = "Master Kaku organizes the civilian groups toward the warehouse while Damon and Dairanger Red clear hostile patrols blocking the evacuation route.",
            storyBeatLabel = "BEAT 3 • CIVILIAN EVACUATION",
            recommendedPower = 1030,
            recommendedLevel = 19,
            targetTurns = 6,
            isRescueMission = true,
            forcedTrialRangerIds = listOf(LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_expedition_bg_angel_grove_highway,
            opponents = listOf(
                CampaignOpponentDef("ep2_block_1", "Blockade Enforcer", OpponentTier.MINOR, "Interdimensional Legion", 830, 124, 60, 102, Color(0xFF475569)),
                CampaignOpponentDef("ep2_block_2", "Hunter Patrol", OpponentTier.MINOR, "Interdimensional Legion", 850, 126, 60, 104, Color(0xFF64748B)),
                CampaignOpponentDef("ep2_block_3", "Corridor Overseer", OpponentTier.MAJOR, "Interdimensional Legion", 1120, 144, 66, 106, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m3_intro",
                title = "Act II • Issue #3: The Guiding Hand",
                locationLabel = "EARTH PRIME • EVACUATION CORRIDOR",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Evacuation Coordinator",
                        portraitKey = "master_kaku",
                        dialogue = "Stay together and keep moving toward the warehouse markers! Do not look back—our Rangers are holding the boulevard ahead!",
                        captionNarration = "MASTER KAKU LEADS DISPLACED FAMILIES TOWARD THE WAREHOUSE REFUGE",
                        accentColor = MorphinGold,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Master Kaku has the evacuation column organized. Damon, let's break that blockade before they spot the families!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 460,
            rewardCrystals = 50,
            rewardKeys = 1,
            rewardPassXp = 65,
            rewardAlloys = 5,
            rewardCores = 4,
        ),

        // MISSION 2-4: Civilian Evacuation Operations — Perimeter Defense (BEAT 3B)
        ActMissionDef(
            id = ACT_2_M4,
            actId = ACT_2_ID,
            missionCode = "2-4",
            missionIndex = 3,
            title = "Shielding the Refuge",
            subtitle = "Protect the final civilian convoy entering the warehouse gates as enemy raiders attempt to breach the outer barricade.",
            storyBeatLabel = "BEAT 3 • REFUGE PERIMETER",
            recommendedPower = 1080,
            recommendedLevel = 20,
            targetTurns = 6,
            isRescueMission = true,
            forcedTrialRangerIds = listOf(LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            opponents = listOf(
                CampaignOpponentDef("ep2_raider_1", "Breach Raider Alpha", OpponentTier.MINOR, "Interdimensional Legion", 870, 128, 62, 104, Color(0xFF475569)),
                CampaignOpponentDef("ep2_raider_2", "Breach Raider Beta", OpponentTier.MINOR, "Interdimensional Legion", 890, 130, 62, 106, Color(0xFF334155)),
                CampaignOpponentDef("ep2_raider_cmd", "Siege Vanguard Captain", OpponentTier.MAJOR, "Interdimensional Legion", 1180, 148, 68, 108, ShadowViolet),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m4_intro",
                title = "Act II • Issue #4: The Last Convoy",
                locationLabel = "EARTH PRIME • WAREHOUSE GATES",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "That's the last group from the eastern district! Hold the gate for thirty more seconds and everyone inside will be accounted for!",
                        accentColor = DragonEmerald,
                    ),
                ),
            ),
            rewardCoins = 480,
            rewardCrystals = 52,
            rewardKeys = 2,
            rewardPassXp = 68,
            rewardAlloys = 6,
            rewardCores = 4,
        ),

        // MISSION 2-5: A Mysterious Arrival — Kendrix Morgan (BEAT 4)
        ActMissionDef(
            id = ACT_2_M5,
            actId = ACT_2_ID,
            missionCode = "2-5",
            missionIndex = 4,
            title = "A Mysterious Arrival",
            subtitle = "While sheltering civilians inside the warehouse, someone approaches the entrance—Damon immediately recognizes Kendrix from his own timeline, but to this Kendrix, he is a complete stranger.",
            storyBeatLabel = "BEAT 4 • KENDRIX ARRIVES",
            recommendedPower = 1130,
            recommendedLevel = 21,
            targetTurns = 6,
            isMidActMilestone = true,
            forcedTrialRangerIds = listOf(LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_resistance_warehouse,
            opponents = listOf(
                CampaignOpponentDef("ep2_pursuer_1", "Rift Tracker", OpponentTier.MINOR, "Interdimensional Legion", 910, 134, 64, 106, Color(0xFF64748B)),
                CampaignOpponentDef("ep2_pursuer_2", "Portal Hound Handler", OpponentTier.MAJOR, "Interdimensional Legion", 1220, 154, 70, 108, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m5_intro",
                title = "Act II • Issue #5: A Familiar Stranger",
                locationLabel = "EARTH PRIME • WAREHOUSE ENTRANCE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Martial Grandmaster",
                        portraitKey = "master_kaku",
                        dialogue = "Wait—hold your weapons. Someone is approaching the warehouse entrance alone through the fog.",
                        captionNarration = "FOOTSTEPS ECHO OUTSIDE THE BARRICADED DOORS...",
                        accentColor = MorphinGold,
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "Kendrix...? No—it can't be... you're really standing right there.",
                        captionNarration = "DAMON FREEZES AS KENDRIX STEPS INTO THE WAREHOUSE LIGHT",
                        accentColor = DragonEmerald,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Earth Prime Survivor",
                        portraitKey = "kendrix_civilian",
                        dialogue = "You look like you've just seen a ghost. Have we met before?",
                        accentColor = Color(0xFFF43F5E),
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "...No. I'm sorry—for a second, I thought you were someone I lost a long time ago. I'm Damon, Lost Galaxy Green Ranger. Are you hurt?",
                        captionNarration = "DAMON PAUSES, REALIZING THAT TO HER, HE REALLY IS A STRANGER",
                        accentColor = DragonEmerald,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Earth Prime Survivor",
                        portraitKey = "kendrix_civilian",
                        dialogue = "I'm Kendrix. You look like you're carrying a heavy burden, Damon—thank you for letting me inside. Keep your guard up, though: enemy patrols tracked me all the way to these doors!",
                        accentColor = Color(0xFFF43F5E),
                    ),
                ),
            ),
            rewardCoins = 520,
            rewardCrystals = 56,
            rewardKeys = 2,
            rewardPassXp = 72,
            rewardAlloys = 6,
            rewardCores = 5,
        ),

        // MISSION 2-6: The Warehouse Ambush (BEAT 5)
        ActMissionDef(
            id = ACT_2_M6,
            actId = ACT_2_ID,
            missionCode = "2-6",
            missionIndex = 5,
            title = "The Warehouse Ambush",
            subtitle = "An interdimensional strike force surrounds the warehouse! Damon and Dairanger Red are pushed to the brink as civilians and a powerless Kendrix are trapped inside.",
            storyBeatLabel = "BEAT 5 • THE WAREHOUSE AMBUSH",
            recommendedPower = 1190,
            recommendedLevel = 22,
            targetTurns = 7,
            forcedTrialRangerIds = listOf(LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_resistance_warehouse,
            opponents = listOf(
                CampaignOpponentDef("ep2_ambush_1", "Void Shock Trooper", OpponentTier.MINOR, "Interdimensional Legion", 950, 140, 66, 108, Color(0xFF475569)),
                CampaignOpponentDef("ep2_ambush_2", "Void Assault Heavy", OpponentTier.MAJOR, "Interdimensional Legion", 1280, 160, 74, 110, ShadowViolet),
                CampaignOpponentDef("ep2_ambush_boss", "Archon Malakor", OpponentTier.BOSS, "Interdimensional Legion", 1580, 174, 80, 112, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m6_intro",
                title = "Act II • Issue #6: Surrounded!",
                locationLabel = "EARTH PRIME • BESIEGED WAREHOUSE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Archon Malakor",
                        speakerRole = "Interdimensional Siege Commander",
                        portraitKey = "enemy_boss",
                        dialogue = "We found your little sanctuary! Tear down the walls—no one leaves this sector alive!",
                        captionNarration = "EXPLOSIONS ROCK THE WAREHOUSE ROOF AS ENEMY SQUADS BREACH EVERY EXIT!",
                        accentColor = ShadowViolet,
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "There are too many of them! Dairanger Red, keep them off the civilian shelter—even if it takes everything we have left!",
                        accentColor = DragonEmerald,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act2_m6_outro",
                title = "Pushed to the Brink",
                locationLabel = "EARTH PRIME • CRUMBLING REFUGE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Powerless Hero",
                        portraitKey = "kendrix_civilian",
                        dialogue = "Damon and the Red Ranger are being overwhelmed... the civilians have nowhere to run, and I don't even have Ranger powers. No—I won't stand by while innocent people are hurt!",
                        captionNarration = "KENDRIX STEPS BETWEEN THE FALLEN BARRICADE AND THE TERRIFIED FAMILIES...",
                        accentColor = Color(0xFFF43F5E),
                    ),
                ),
            ),
            rewardCoins = 550,
            rewardCrystals = 60,
            rewardKeys = 2,
            rewardPassXp = 76,
            rewardAlloys = 7,
            rewardCores = 5,
        ),

        // MISSION 2-7: The Lights of Orion — Rise of the Lost Galaxy Phoenix Ranger (BEAT 6)
        ActMissionDef(
            id = ACT_2_M7,
            actId = ACT_2_ID,
            missionCode = "2-7",
            missionIndex = 6,
            title = "The Lights of Orion",
            subtitle = "Golden energy descends into the warehouse! The Lights of Orion answer Kendrix's resolve, transforming her into the Lost Galaxy Phoenix Ranger!",
            storyBeatLabel = "BEAT 6 • THE LIGHTS OF ORION",
            recommendedPower = 1250,
            recommendedLevel = 23,
            targetTurns = 7,
            forcedTrialRangerId = LOST_GALAXY_PHOENIX_ID,
            forcedTrialRangerIds = listOf(LOST_GALAXY_PHOENIX_ID, LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_resistance_warehouse,
            environmentCue = "ACT2_LIGHTS_OF_ORION",
            opponents = listOf(
                CampaignOpponentDef("ep2_orion_foe_1", "Abyssal Enforcer", OpponentTier.MINOR, "Interdimensional Legion", 920, 134, 62, 106, Color(0xFF475569)),
                CampaignOpponentDef("ep2_orion_foe_2", "Abyssal Executioner", OpponentTier.MAJOR, "Interdimensional Legion", 1220, 152, 68, 108, ShadowViolet),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m7_intro",
                title = "Act II • Issue #7: Phoenix Reborn",
                locationLabel = "EARTH PRIME • GOLDEN LIGHT OF THE REFUGE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = "grid_portal",
                        dialogue = "A blinding column of golden starlight pierces the warehouse ceiling! The Lights of Orion resonate with Kendrix's unwavering courage, forging a crimson-and-gold crest around her.",
                        captionNarration = "THE LIGHTS OF ORION BESTOW A NEW POWER!",
                        accentColor = MorphinGold,
                        highlightGridPortal = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Lost Galaxy Phoenix Ranger (Story Trial)",
                        portraitKey = LOST_GALAXY_PHOENIX_ID,
                        dialogue = "I can feel the Lights of Orion surging through the Morphin Grid... Galaxy Phoenix Power! Step away from these people!",
                        captionNarration = "KENDRIX TRANSFORMS INTO THE LOST GALAXY PHOENIX RANGER!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 580,
            rewardCrystals = 64,
            rewardKeys = 2,
            rewardPassXp = 80,
            rewardAlloys = 7,
            rewardCores = 5,
        ),

        // MISSION 2-8: Turning the Tide — 3-Ranger Counterattack (BEAT 7)
        ActMissionDef(
            id = ACT_2_M8,
            actId = ACT_2_ID,
            missionCode = "2-8",
            missionIndex = 7,
            title = "Turning the Tide",
            subtitle = "Fight alongside the Lost Galaxy Phoenix Ranger, Damon (Lost Galaxy Green), and Dairanger Red to drive Archon Malakor's forces out of the warehouse!",
            storyBeatLabel = "BEAT 7 • TURNING THE TIDE",
            recommendedPower = 1310,
            recommendedLevel = 24,
            targetTurns = 6,
            forcedTrialRangerIds = listOf(LOST_GALAXY_PHOENIX_ID, LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            opponents = listOf(
                CampaignOpponentDef("ep2_tide_1", "Legion Vanguard", OpponentTier.MINOR, "Interdimensional Legion", 1020, 150, 70, 110, Color(0xFF475569)),
                CampaignOpponentDef("ep2_tide_2", "Legion Centurion", OpponentTier.MAJOR, "Interdimensional Legion", 1390, 172, 78, 112, ShadowViolet),
                CampaignOpponentDef("ep2_tide_boss", "Archon Malakor", OpponentTier.BOSS, "Interdimensional Legion", 1720, 186, 84, 114, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m8_intro",
                title = "Act II • Issue #8: Three Blazing Crests",
                locationLabel = "EARTH PRIME • WAREHOUSE COURTYARD",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "That armor—it's infused with the Lights of Orion and the Stratoforce crest! You stepped up when these people needed you most, Kendrix. I'm glad to have you fighting beside us!",
                        accentColor = DragonEmerald,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Lost Galaxy Phoenix Ranger",
                        portraitKey = LOST_GALAXY_PHOENIX_ID,
                        dialogue = "I'm still getting used to this power, Damon—but I know how to protect people. Tell me where you need me!",
                        accentColor = RangerCrimson,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = DAIRANGER_RED_ID,
                        dialogue = "Three Rangers standing as one! Let's push their commander all the way back into the plaza!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 610,
            rewardCrystals = 68,
            rewardKeys = 2,
            rewardPassXp = 86,
            rewardAlloys = 8,
            rewardCores = 5,
        ),

        // MISSION 2-9: Escalation to Giant Combat (BEAT 8)
        ActMissionDef(
            id = ACT_2_M9,
            actId = ACT_2_ID,
            missionCode = "2-9",
            missionIndex = 8,
            title = "Rift Growth Beam",
            subtitle = "A massive energy beam erupts from the overhead portal, striking Archon Malakor and expanding him to colossal size! Defeat his portal guard as the Rangers summon their Zords.",
            storyBeatLabel = "BEAT 8 • ESCALATION TO GIANT COMBAT",
            recommendedPower = 1370,
            recommendedLevel = 25,
            targetTurns = 6,
            forcedTrialRangerIds = listOf(LOST_GALAXY_PHOENIX_ID, LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
            environmentCue = "EARTH_PRIME_PORTAL_SURGE",
            opponents = listOf(
                CampaignOpponentDef("ep2_beam_1", "Rift Conduit Guard", OpponentTier.MINOR, "Interdimensional Legion", 1060, 156, 72, 112, CyberCyan),
                CampaignOpponentDef("ep2_beam_2", "Overcharged Malakor", OpponentTier.BOSS, "Interdimensional Legion", 1840, 194, 88, 116, MorphinGold),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m9_intro",
                title = "Act II • Issue #9: Colossal Shadow",
                locationLabel = "EARTH PRIME • RIFT EPICENTER",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Archon Malakor",
                        speakerRole = "Portal-Amplified Warlord",
                        portraitKey = "enemy_boss",
                        dialogue = "You think three Rangers can stop the rift?! Portal Core—fire the growth beam!!",
                        captionNarration = "A TOWERING VIOLET BEAM STRIKES MALAKOR AS THE GROUND TREMBLES!",
                        accentColor = ShadowViolet,
                        highlightGridPortal = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Lost Galaxy Phoenix Ranger",
                        portraitKey = LOST_GALAXY_PHOENIX_ID,
                        dialogue = "One Zord alone won't hold him back before he crushes the warehouse! Damon, Red—we need all three of our Zords together!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act2_m9_outro",
                title = "Triple Zord Summon!",
                locationLabel = "EARTH PRIME • SHATTERED SKYLINE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Damon, Red & Kendrix",
                        speakerRole = "Multi-Zord Vanguard",
                        portraitKey = LOST_GALAXY_PHOENIX_ID,
                        dialogue = "Condor Galactabeast! Red Dragon Thunder Zord! Stratoforce Megazord! Launch into Multi-Zord Formation!",
                        captionNarration = "THREE COLOSSAL ZORDS DESCEND SIDE BY SIDE TO DEFEND THE REFUGE!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            rewardCoins = 650,
            rewardCrystals = 72,
            rewardKeys = 2,
            rewardPassXp = 92,
            rewardAlloys = 8,
            rewardCores = 6,
        ),

        // MISSION 2-10: Multi-Zord Battle Showcase (BEAT 9)
        ActMissionDef(
            id = ACT_2_M10,
            actId = ACT_2_ID,
            missionCode = "2-10",
            missionIndex = 9,
            title = "Wings of the Galactabeasts",
            subtitle = "Command a 3-Zord Squadron—Lost Galaxy Condor Zord, Red Dragon Thunder Zord, and Stratoforce Megazord—in a landmark Multi-Zord Battle against Giant Archon Malakor!",
            storyBeatLabel = "BEAT 9 • MULTI-ZORD BATTLE",
            recommendedPower = 1440,
            recommendedLevel = 26,
            targetTurns = 7,
            isStoryZordMission = true,
            allowMultiZordDeployment = true,
            forcedTrialRangerIds = listOf(LOST_GALAXY_PHOENIX_ID, LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            forcedStoryZordId = STRATOFORCE_ZORD_ID,
            forcedStoryZordIds = listOf(CONDOR_ZORD_ID, RED_DRAGON_ZORD_ID, STRATOFORCE_ZORD_ID),
            customBackdropResId = R.drawable.img_pixel_arena_cityscape,
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "ep2_giant_malakor",
                name = "Rift Behemoth Malakor",
                tier = OpponentTier.GIANT_BOSS,
                faction = "Interdimensional Legion",
                hp = 4200,
                atk = 245,
                def = 128,
                spd = 104,
                color = ShadowViolet,
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m10_intro",
                title = "Act II • Issue #10: Multi-Zord Squadron",
                locationLabel = "EARTH PRIME • SKYLINE BATTLEFIELD",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Alpha 5",
                        speakerRole = "Morphin Grid Guide",
                        portraitKey = "alpha_5",
                        dialogue = "Ai-yi-yi! All three Zords are deployed at once! Use your Multi-Zord Squadron controls, trigger Team Combo Attacks, and unleash the Stratoforce Boomerang and Condor Galactazord strike!",
                        captionNarration = "MULTI-ZORD BATTLE SYSTEM ENGAGED — 3 ZORDS DEPLOYED",
                        accentColor = MorphinGold,
                        isAlpha5Guide = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Lost Galaxy Phoenix Ranger",
                        portraitKey = LOST_GALAXY_PHOENIX_ID,
                        dialogue = "Stratoforce Megazord, lock wings with the Condor Zord and Red Dragon Thunder Zord! Bring him down!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act2_m10_outro",
                title = "Skyline Cleared",
                locationLabel = "EARTH PRIME • LANDING ZONE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "Target destroyed! Look up through the clouds—the Terra Venture evacuation shuttle is descending on approach vector!",
                        accentColor = DragonEmerald,
                        isTerraVentureComms = true,
                    ),
                ),
            ),
            rewardCoins = 720,
            rewardCrystals = 80,
            rewardKeys = 3,
            rewardPassXp = 102,
            rewardAlloys = 10,
            rewardCores = 6,
        ),

        // MISSION 2-11: Act II Finale — Evacuation and Next Steps (BEAT 10)
        ActMissionDef(
            id = ACT_2_M11,
            actId = ACT_2_ID,
            missionCode = "2-11",
            missionIndex = 10,
            title = "Shuttle to Terra Venture",
            subtitle = "Hold the landing pad as the Terra Venture shuttle boards the civilians and Master Kaku. Complete Act II to permanently unlock Damon (Lost Galaxy Green) and the Galaxy Stratoforce Tower!",
            storyBeatLabel = "BEAT 10 • ACT II FINALE",
            recommendedPower = 1500,
            recommendedLevel = 27,
            targetTurns = 6,
            isActFinale = true,
            isRescueMission = true,
            forcedTrialRangerIds = listOf(LOST_GALAXY_PHOENIX_ID, LOST_GALAXY_GREEN_ID, DAIRANGER_RED_ID),
            customBackdropResId = R.drawable.img_expedition_bg_starlight_dunes,
            opponents = listOf(
                CampaignOpponentDef("ep2_finale_1", "Rift Rearguard Striker", OpponentTier.MINOR, "Interdimensional Legion", 1120, 162, 76, 114, Color(0xFF475569)),
                CampaignOpponentDef("ep2_finale_2", "Rift Rearguard Warden", OpponentTier.MAJOR, "Interdimensional Legion", 1480, 182, 82, 116, ShadowViolet),
                CampaignOpponentDef("ep2_finale_boss", "Portal Overseer Kraxx", OpponentTier.BOSS, "Interdimensional Legion", 1960, 204, 92, 118, CyberCyan),
            ),
            introScene = ComicSceneDef(
                id = "scene_act2_m11_intro",
                title = "Act II • Issue #11: Final Boarding",
                locationLabel = "EARTH PRIME • SHUTTLE LANDING PAD",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Evacuation Coordinator",
                        portraitKey = "master_kaku",
                        dialogue = "The shuttle ramps are down! Everyone board in orderly rows—I will accompany the families to Terra Venture and coordinate the relief effort from orbit!",
                        accentColor = MorphinGold,
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "One last enemy detachment is rushing the landing thrusters! Red, Kendrix—let's buy that shuttle a clean launch!",
                        accentColor = DragonEmerald,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act2_m11_outro",
                title = "Act II Finale: Boarding the Rescue Shuttle",
                locationLabel = "EARTH PRIME • LAUNCH APRON",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Aboard Civilian Rescue Shuttle",
                        portraitKey = "civilian_rescue_shuttle",
                        dialogue = "Every rescued civilian is buckled in—get aboard the ramp now! More rift patrols are closing on the pad, and Terra Venture needs all of you!",
                        captionNarration = "DAIRANGER RED, DAMON, AND KENDRIX BOARD THE TERRA VENTURE CIVILIAN RESCUE SHUTTLE WITH MASTER KAKU",
                        accentColor = MorphinGold,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Lost Galaxy Phoenix Ranger",
                        portraitKey = LOST_GALAXY_PHOENIX_ID,
                        dialogue = "The hatch is sealing and thrusters are firing—we're lifting off toward Terra Venture together! Whatever waits in the upper atmosphere, we'll protect these families all the way.",
                        accentColor = RangerCrimson,
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = LOST_GALAXY_GREEN_ID,
                        dialogue = "Course locked for Terra Venture! I'm staying with your squad permanently—and the Galaxy Stratoforce Battle Tower is now open!",
                        captionNarration = "END OF ACT II — DAMON UNLOCKED • CONTINUED DIRECTLY IN ACT III: VOYAGE TO TERRA VENTURE!",
                        accentColor = DragonEmerald,
                        isCutToBlack = true,
                    ),
                ),
            ),
            rewardCoins = 850,
            rewardCrystals = 100,
            rewardKeys = 4,
            rewardPassXp = 115,
            rewardAlloys = 12,
            rewardCores = 8,
            rewardGridCreds = 35,
        ),
    )

    val act2Milestones: List<ActStarMilestoneDef> = listOf(
        ActStarMilestoneDef("ms_act2_25", ACT_2_ID, 25, "25% Act II Terra Cache", 650, 65, 2, 6, DragonEmerald),
        ActStarMilestoneDef("ms_act2_50", ACT_2_ID, 50, "50% Act II Orion Vault", 1050, 110, 3, 8, CyberCyan),
        ActStarMilestoneDef("ms_act2_75", ACT_2_ID, 75, "75% Act II Stratoforce Reliquary", 1600, 170, 5, 12, ShadowViolet),
        ActStarMilestoneDef("ms_act2_100", ACT_2_ID, 100, "100% Act II Galactabeast Chest", 2600, 300, 7, 20, MorphinGold),
    )

    val act2Challenges: List<ActChallengeDef> = listOf(
        ActChallengeDef(
            id = CHALLENGE_ACT2_EVACUATION_HERO,
            actId = ACT_2_ID,
            title = "Guardian of the Convoy",
            description = "Clear all 3 Act II Civilian Evacuation stages (2-3, 2-4, 2-11) on any difficulty.",
            category = ActChallengeCategory.STORY,
            rewardCoins = 500,
            rewardCrystals = 50,
            rewardCores = 4,
            isCompleted = { profile ->
                listOf(ACT_2_M3, ACT_2_M4, ACT_2_M11).all { mId ->
                    isMissionCleared(profile, mId)
                }
            },
            progressLabel = { profile ->
                val done = listOf(ACT_2_M3, ACT_2_M4, ACT_2_M11).count { mId ->
                    isMissionCleared(profile, mId)
                }
                "$done / 3 Evacuation Stages"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT2_PHOENIX_ASCENT,
            actId = ACT_2_ID,
            title = "Chosen by the Lights of Orion",
            description = "Complete Mission 2-7 (The Lights of Orion) as the Lost Galaxy Phoenix Ranger.",
            category = ActChallengeCategory.ACT_SPECIFIC,
            rewardCoins = 550,
            rewardCrystals = 55,
            rewardCores = 5,
            isCompleted = { profile ->
                isMissionCleared(profile, ACT_2_M7)
            },
            progressLabel = { profile ->
                if (isMissionCleared(profile, ACT_2_M7)) "COMPLETED" else "0 / 1"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT2_MULTI_ZORD_VICTOR,
            actId = ACT_2_ID,
            title = "Tri-Zord Squadron Commander",
            description = "Defeat Rift Behemoth Malakor in Mission 2-10 (Wings of the Galactabeasts).",
            category = ActChallengeCategory.COMBAT,
            rewardCoins = 600,
            rewardCrystals = 65,
            rewardCores = 5,
            isCompleted = { profile ->
                isMissionCleared(profile, ACT_2_M10)
            },
            progressLabel = { profile ->
                if (isMissionCleared(profile, ACT_2_M10)) "COMPLETED" else "0 / 1"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT2_HARD_DEFENDER,
            actId = ACT_2_ID,
            title = "Terra Venture Vanguard",
            description = "Complete at least 6 Act II missions on Hard difficulty or higher.",
            category = ActChallengeCategory.DIFFICULTY,
            rewardCoins = 750,
            rewardCrystals = 80,
            rewardCores = 6,
            isCompleted = { profile ->
                countMissionsClearedAtDifficultyOrHigher(profile, ACT_2_ID, StoryDifficulty.HARD) >= 6
            },
            progressLabel = { profile ->
                val c = countMissionsClearedAtDifficultyOrHigher(profile, ACT_2_ID, StoryDifficulty.HARD).coerceAtMost(6)
                "$c / 6 Hard+ Clears"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT2_NIGHTMARE_GALAXY,
            actId = ACT_2_ID,
            title = "Sovereign of Lost Galaxy",
            description = "Complete any Act II mission on Nightmare difficulty.",
            category = ActChallengeCategory.DIFFICULTY,
            rewardCoins = 950,
            rewardCrystals = 110,
            rewardCores = 7,
            isCompleted = { profile ->
                countMissionsClearedAtDifficultyOrHigher(profile, ACT_2_ID, StoryDifficulty.NIGHTMARE) >= 1
            },
            progressLabel = { profile ->
                val c = countMissionsClearedAtDifficultyOrHigher(profile, ACT_2_ID, StoryDifficulty.NIGHTMARE).coerceAtMost(1)
                "$c / 1 Nightmare Clear"
            },
        ),
    )

    val act2: CampaignActDef = CampaignActDef(
        id = ACT_2_ID,
        actNumber = 2,
        actNumeral = "ACT II",
        title = "Galaxies Divide",
        subtitle = "Damon • Lost Galaxy Phoenix Ranger • Multi-Zord Squadron",
        synopsis = "Inside the resistance warehouse on Earth Prime, Damon, Dairanger Red, and Master Kaku coordinate with Terra Venture to evacuate displaced civilians. When Damon encounters a version of Kendrix who does not know him and the refuge is ambushed, her courage awakens the Lights of Orion, forging the Lost Galaxy Phoenix Ranger and launching a three-Zord counterattack.",
        featuredRangerId = LOST_GALAXY_GREEN_ID,
        posterRes = R.drawable.img_campaign_act2_poster,
        accentColor = DragonEmerald,
        secondaryColor = MorphinGold,
        missions = act2Missions,
        completionPackage = ActCompletionRewardPackage(
            actId = ACT_2_ID,
            permanentRangerId = LOST_GALAXY_GREEN_ID,
            unlocksPermanentEventId = GALAXY_TOWER_EVENT_ID,
            powerCoins = 1600,
            morphinCrystals = 200,
            supplyKeys = 5,
            upgradeCores = 10,
            summaryText = "Permanently unlocks Lost Galaxy Green (Damon • Base Lv.1), Unrestricted Act II Replay, and Tower 4: Galaxy Stratoforce Spire (featuring Track 4 Rank 150 Stratoforce Megazord & Rank 200 Lost Galaxy Phoenix Ranger)!",
        ),
        milestones = act2Milestones,
        challenges = act2Challenges,
        mastery = ActMasteryDef(
            actId = ACT_2_ID,
            title = "Act II Mastery: Wings of Terra Venture",
            description = "Optional Mastery State: Earn 75%+ of Act II's total Stars across difficulties and complete at least 4 Act II Challenges.",
            requiredStarPercent = 75,
            requiredCompletedChallenges = 4,
            rewardCoins = 2200,
            rewardCrystals = 260,
            rewardSupplyKeys = 7,
            rewardTitleBadge = "Phoenix of Terra Venture",
        ),
    )

    val act3: CampaignActDef get() = EarthPrimeActThreeCatalog.act3

    // Expandable Act registry — Act I, Act II & Act III live.
    val acts: List<CampaignActDef> by lazy { listOf(act1, act2, act3) }

    fun actById(actId: String): CampaignActDef? = acts.find { it.id == actId }

    fun missionById(missionId: String): ActMissionDef? =
        acts.flatMap { it.missions }.find { it.id == missionId }

    fun isActMissionId(missionId: String): Boolean = missionById(missionId) != null

    private val missionZordOptions = mutableStateMapOf<String, CampaignZordDeployOption>()

    fun zordOptionForMission(missionId: String): CampaignZordDeployOption =
        missionZordOptions[missionId] ?: CampaignZordDeployOption.EQUIPPED_ZORD

    fun setZordOptionForMission(missionId: String, option: CampaignZordDeployOption) {
        missionZordOptions[missionId] = option
    }

    fun isMissionCleared(profile: PlayerProfile, missionId: String): Boolean {
        if ((profile.missionStars[missionId] ?: 0L) >= 1L) return true
        if (StoryDifficulty.entries.any { diff -> earnedStarsForMission(profile, missionId, diff) >= 1 }) return true
        return StoryDifficulty.entries.any { diff ->
            StoryDifficultyEngine.clearKey(missionId, diff) in profile.missionDifficultyClears
        }
    }

    /**
     * Once Mission 1-8 (Awaken, Red Dragon!) is initially completed on any difficulty,
     * the player unlocks the option to use their Equipped Zord across all campaign missions!
     */
    fun isEquippedZordUnlockedForCampaign(profile: PlayerProfile): Boolean =
        isMissionCleared(profile, ACT_1_M8) ||
            isActStoryCompleted(profile, ACT_1_ID) ||
            isActStoryCompleted(profile, ACT_2_ID) ||
            isActStoryCompleted(profile, ACT_3_ID)

    fun isActStoryCompleted(profile: PlayerProfile, actId: String): Boolean {
        if (actId in profile.completedCampaignActs) return true
        val act = actById(actId) ?: return false
        return isMissionCleared(profile, act.finalMissionId)
    }

    fun isUnrestrictedReplayUnlocked(profile: PlayerProfile, actId: String): Boolean =
        isActStoryCompleted(profile, actId)

    fun isMissionReplayUnlocked(profile: PlayerProfile, mission: ActMissionDef): Boolean =
        isMissionCleared(profile, mission.id) || isUnrestrictedReplayUnlocked(profile, mission.actId)

    fun canChooseZordOptionForMission(profile: PlayerProfile, mission: ActMissionDef): Boolean =
        mission.hasZordGameplay &&
            isEquippedZordUnlockedForCampaign(profile) &&
            isMissionReplayUnlocked(profile, mission)

    /**
     * Enforces featured story Ranger trial during first playthrough (prior to clearing the mission
     * or completing the Act story). Once a mission has a completion, the player can deploy their own team.
     */
    fun requiresForcedTrialRanger(profile: PlayerProfile, mission: ActMissionDef): Boolean =
        (mission.forcedTrialRangerId != null || mission.forcedTrialRangerIds.isNotEmpty()) &&
            !isMissionReplayUnlocked(profile, mission)

    /**
     * Enforces featured Story Zord until the mission has at least one completion (or the Act is cleared).
     * Once the mission is cleared and Equipped Zord is unlocked, the player can toggle between
     * STORY_OR_STANDARD ("STORY ZORD") and EQUIPPED_ZORD ("MY ZORD").
     */
    fun requiresForcedStoryZord(
        profile: PlayerProfile,
        mission: ActMissionDef,
        selectedOption: CampaignZordDeployOption = zordOptionForMission(mission.id),
    ): Boolean {
        val hasForcedZord = mission.forcedStoryZordId != null || mission.forcedStoryZordIds.isNotEmpty()
        if (!hasForcedZord) return false
        if (!isMissionReplayUnlocked(profile, mission)) return true
        return selectedOption == CampaignZordDeployOption.STORY_OR_STANDARD
    }

    fun isMissionUnlocked(profile: PlayerProfile, mission: ActMissionDef): Boolean {
        val act = actById(mission.actId) ?: return false
        if (mission.missionIndex == 0) return true
        if (isActStoryCompleted(profile, mission.actId)) return true
        val prev = act.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return isMissionCleared(profile, prev.id)
    }

    fun isDifficultyUnlockedForMission(
        profile: PlayerProfile,
        mission: ActMissionDef,
        difficulty: StoryDifficulty,
    ): Boolean {
        if (difficulty == StoryDifficulty.NORMAL) return isMissionUnlocked(profile, mission)
        if (!isMissionUnlocked(profile, mission)) return false
        val prevDiff = when (difficulty) {
            StoryDifficulty.NORMAL -> return true
            StoryDifficulty.HARD -> StoryDifficulty.NORMAL
            StoryDifficulty.EXPERT -> StoryDifficulty.HARD
            StoryDifficulty.NIGHTMARE -> StoryDifficulty.EXPERT
        }
        return earnedStarsForMission(profile, mission.id, prevDiff) >= 1
    }

    fun earnedStarsForMission(
        profile: PlayerProfile,
        missionId: String,
        difficulty: StoryDifficulty,
    ): Int {
        val bestFromActivity = (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(missionId, difficulty)] ?: 0L).toInt()
        if (bestFromActivity > 0) return bestFromActivity.coerceIn(0, PerformanceRatingConfig.MAX_STARS)
        if (difficulty == StoryDifficulty.NORMAL) {
            val legacy = (profile.missionStars[missionId] ?: 0L).toInt()
            if (legacy > 0) return legacy.coerceIn(0, PerformanceRatingConfig.MAX_STARS)
        }
        if (StoryDifficultyEngine.clearKey(missionId, difficulty) in profile.missionDifficultyClears) {
            return 3
        }
        return 0
    }

    fun bestScoreForMission(
        profile: PlayerProfile,
        missionId: String,
        difficulty: StoryDifficulty,
    ): Int = (profile.activityBestScores[PerformanceRatingConfig.storyRecordKey(missionId, difficulty)] ?: 0L)
        .toInt()
        .coerceIn(0, PerformanceRatingConfig.MAX_SCORE)

    fun earnedStarsForAct(profile: PlayerProfile, actId: String): Int {
        val act = actById(actId) ?: return 0
        return act.missions.sumOf { mission ->
            StoryDifficulty.entries.sumOf { diff ->
                earnedStarsForMission(profile, mission.id, diff)
            }
        }
    }

    fun countMissionsClearedAtDifficultyOrHigher(
        profile: PlayerProfile,
        actId: String,
        minDifficulty: StoryDifficulty,
    ): Int {
        val act = actById(actId) ?: return 0
        val qualifying = StoryDifficulty.entries.filter { it.ordinal >= minDifficulty.ordinal }
        return act.missions.count { mission ->
            qualifying.any { d -> earnedStarsForMission(profile, mission.id, d) >= 1 }
        }
    }

    fun evaluateActProgress(profile: PlayerProfile, actId: String): ActProgressSnapshot {
        val act = actById(actId) ?: act1
        val earnedStars = earnedStarsForAct(profile, act.id)
        val maxStars = act.maxStars
        val storyCompleted = isActStoryCompleted(profile, act.id)
        val completedMissions = countMissionsClearedAtDifficultyOrHigher(profile, act.id, StoryDifficulty.NORMAL)
        val completedChallenges = act.challenges.count { it.isCompleted(profile) }
        val requiredMasteryStars = ((maxStars * act.mastery.requiredStarPercent) / 100f).roundToInt()
        val masteryUnlocked = storyCompleted &&
            earnedStars >= requiredMasteryStars &&
            completedChallenges >= act.mastery.requiredCompletedChallenges
        return ActProgressSnapshot(
            act = act,
            earnedStars = earnedStars,
            maxStars = maxStars,
            storyCompleted = storyCompleted,
            unrestrictedReplayUnlocked = storyCompleted,
            completedMissionsNormalOrHigher = completedMissions,
            completedChallengesCount = completedChallenges,
            totalChallengesCount = act.challenges.size,
            masteryUnlocked = masteryUnlocked,
            masteryClaimed = act.id in profile.claimedActMasteryRewards,
        )
    }

    /**
     * Checks whether the Permanent Red Dragon Thunder Zord Event is unlocked.
     * Unlocks strictly after Act I Story Completion and stays permanently open indefinitely.
     */
    fun isRedDragonZordEventUnlocked(profile: PlayerProfile): Boolean =
        isActStoryCompleted(profile, ACT_1_ID)
}
