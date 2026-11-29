package com.example.model

import androidx.annotation.DrawableRes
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
    val forcedStoryZordId: String? = null,
    val forcedStoryZordFormId: String? = null,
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
        forcedStoryZordId = forcedStoryZordId,
        forcedStoryZordFormId = forcedStoryZordFormId,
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
    const val DAIRANGER_RED_ID = "dairanger_red"
    const val RED_DRAGON_ZORD_ID = "zord_red_dragon_thunder"
    const val RED_DRAGON_EVENT_ID = "sp_zord_red_dragon_thunder"

    const val ACT_1_M1 = "act1_m1_arrival"
    const val ACT_1_M2 = "act1_m2_investigate"
    const val ACT_1_M3 = "act1_m3_abduction"
    const val ACT_1_M4 = "act1_m4_sabotage"
    const val ACT_1_M5 = "act1_m5_kaku_revealed"
    const val ACT_1_M6 = "act1_m6_protect_kaku"
    const val ACT_1_M7 = "act1_m7_portal_growth"
    const val ACT_1_M8 = "act1_m8_red_dragon_battle"
    const val ACT_1_M9 = "act1_m9_what_is_earth_prime"

    // Dedicated challenge telemetry stat keys stored in PlayerProfile.expeditionStats / missionDifficultyClears / completedActChallenges
    const val CHALLENGE_ACT1_PROTECT_PERFECT = "chal_act1_protect_kaku_high_hp"
    const val CHALLENGE_ACT1_RESCUE_FAST = "chal_act1_rescue_swift"
    const val CHALLENGE_ACT1_HARD_CLEAR = "chal_act1_hard_crusader"
    const val CHALLENGE_ACT1_DRAGON_SLAYER = "chal_act1_dragon_thunder_clear"
    const val CHALLENGE_ACT1_NIGHTMARE_TRIAL = "chal_act1_nightmare_victor"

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
            rewardPassXp = 65,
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
            rewardPassXp = 75,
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
            rewardPassXp = 85,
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
            rewardPassXp = 95,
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
            rewardPassXp = 115,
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
            rewardPassXp = 135,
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
            rewardPassXp = 150,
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
            rewardPassXp = 175,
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
            rewardPassXp = 220,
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
                    StoryDifficulty.entries.any { d ->
                        (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(mId, d)] ?: 0L) >= 1L
                    }
                }
            },
            progressLabel = { profile ->
                val done = listOf(ACT_1_M1, ACT_1_M3, ACT_1_M4).count { mId ->
                    StoryDifficulty.entries.any { d ->
                        (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(mId, d)] ?: 0L) >= 1L
                    }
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
                StoryDifficulty.entries.any { d ->
                    (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(ACT_1_M8, d)] ?: 0L) >= 1L
                }
            },
            progressLabel = { profile ->
                val cleared = StoryDifficulty.entries.any { d ->
                    (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(ACT_1_M8, d)] ?: 0L) >= 1L
                }
                if (cleared) "COMPLETED" else "0 / 1"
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

    // Expandable Act registry — ready for Act II, Act III, etc.
    val acts: List<CampaignActDef> = listOf(act1)

    fun actById(actId: String): CampaignActDef? = acts.find { it.id == actId }

    fun missionById(missionId: String): ActMissionDef? =
        acts.flatMap { it.missions }.find { it.id == missionId }

    fun isActMissionId(missionId: String): Boolean = missionById(missionId) != null

    fun isActStoryCompleted(profile: PlayerProfile, actId: String): Boolean {
        if (actId in profile.completedCampaignActs) return true
        val act = actById(actId) ?: return false
        return StoryDifficulty.entries.any { diff ->
            (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(act.finalMissionId, diff)] ?: 0L) >= 1L
        }
    }

    fun isUnrestrictedReplayUnlocked(profile: PlayerProfile, actId: String): Boolean =
        isActStoryCompleted(profile, actId)

    /**
     * Enforces featured story Ranger trial during first playthrough (prior to Act completion).
     * Once the Act story is completed, Unrestricted Replay allows any owned Rangers/Zords.
     */
    fun requiresForcedTrialRanger(profile: PlayerProfile, mission: ActMissionDef): Boolean =
        mission.forcedTrialRangerId != null && !isUnrestrictedReplayUnlocked(profile, mission.actId)

    fun requiresForcedStoryZord(profile: PlayerProfile, mission: ActMissionDef): Boolean =
        mission.forcedStoryZordId != null && !isUnrestrictedReplayUnlocked(profile, mission.actId)

    fun isMissionUnlocked(profile: PlayerProfile, mission: ActMissionDef): Boolean {
        val act = actById(mission.actId) ?: return false
        if (mission.missionIndex == 0) return true
        if (isActStoryCompleted(profile, mission.actId)) return true
        val prev = act.missions.getOrNull(mission.missionIndex - 1) ?: return true
        return StoryDifficulty.entries.any { diff ->
            (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(prev.id, diff)] ?: 0L) >= 1L
        }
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
        return (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(mission.id, prevDiff)] ?: 0L) >= 1L
    }

    fun earnedStarsForMission(
        profile: PlayerProfile,
        missionId: String,
        difficulty: StoryDifficulty,
    ): Int = (profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(missionId, difficulty)] ?: 0L)
        .toInt()
        .coerceIn(0, PerformanceRatingConfig.MAX_STARS)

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
