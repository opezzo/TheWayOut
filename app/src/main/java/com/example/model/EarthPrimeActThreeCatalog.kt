package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

/**
 * Authoritative Earth Prime Campaign Act III: "Voyage to Terra Venture".
 *
 * Implements all 10 locked narrative beats across 10 chronological missions (3-1 through 3-10):
 *  - Beat 1: Escape aboard Terra Venture Civilian Rescue Shuttle; Astro Megaship arrives as escort.
 *  - Beat 2: Upper-atmosphere engagement (cloud/fog backdrop + Civilian Rescue Shuttle protection).
 *  - Beat 3: Transition into deep open space against In Space patrol vessels (Velocifighters / Quantrons).
 *  - Beat 4: Multi-Zord space battle deploying Stratoforce Megazord + Condor Galactazord.
 *  - Beat 5: Dark Fortress Dreadnought arrival & EMP / Grid-Disruption disabling pulse.
 *  - Beat 6: Two distinct interior boarding defenses — Astro Megaship (In Space Yellow + Pink)
 *            and Civilian Shuttle Cabin (Dairanger Red + Lost Galaxy Green + Lost Galaxy Phoenix).
 *  - Beat 7: In Space Silver surprise entrance piloting Mega Winger to defeat the Dreadnought.
 *  - Beat 8: Grid Portal opens over Dreadnought wreckage, mutating debris into the Grid-Mutated Dreadnought Colossus.
 *  - Beat 9: Final Multi-Zord battle — restored Astro Megazord + Mega Winger vs Grid-Mutated Dreadnought Colossus.
 *  - Beat 10: Safe continuation toward Terra Venture; permanently unlocks Astro Megazord & Astro Starlight Spire Tower.
 */
object EarthPrimeActThreeCatalog {

    const val ACT_3_ID = EarthPrimeCampaignCatalog.ACT_3_ID
    const val IN_SPACE_YELLOW_ID = EarthPrimeCampaignCatalog.IN_SPACE_YELLOW_ID
    const val IN_SPACE_PINK_ID = EarthPrimeCampaignCatalog.IN_SPACE_PINK_ID
    const val IN_SPACE_SILVER_ID = "in_space_silver"
    const val ASTRO_MEGASHIP_ZORD_ID = "zord_astro_megaship"
    const val ASTRO_MEGAZORD_ID = EarthPrimeCampaignCatalog.ASTRO_MEGAZORD_ID
    const val MEGA_WINGER_ZORD_ID = "zord_mega_winger"
    const val ASTRO_SPACE_TOWER_EVENT_ID = "tower_astro_space_spire"

    const val ACT_3_M1 = "act3_m1_upper_atmosphere_escort"
    const val ACT_3_M2 = "act3_m2_breaking_stratosphere"
    const val ACT_3_M3 = "act3_m3_open_space_patrol"
    const val ACT_3_M4 = "act3_m4_stratoforce_condor_clash"
    const val ACT_3_M5 = "act3_m5_dark_fortress_emp"
    const val ACT_3_M6 = "act3_m6_astro_megaship_defense"
    const val ACT_3_M7 = "act3_m7_civilian_shuttle_defense"
    const val ACT_3_M8 = "act3_m8_mega_winger_arrival"
    const val ACT_3_M9 = "act3_m9_grid_portal_mutation"
    const val ACT_3_M10 = "act3_m10_mutated_colossus_finale"

    const val CHALLENGE_ACT3_SHUTTLE_ESCORT = "chal_act3_shuttle_escort"
    const val CHALLENGE_ACT3_BOARDING_DEFENSE = "chal_act3_boarding_defense"
    const val CHALLENGE_ACT3_MULTI_ZORD_SPACE = "chal_act3_multi_zord_space"
    const val CHALLENGE_ACT3_HARD_VOYAGER = "chal_act3_hard_voyager"
    const val CHALLENGE_ACT3_NIGHTMARE_COLOSSUS = "chal_act3_nightmare_colossus"

    val act3ProtectedCivilianShuttle = ProtectedAllyDef(
        id = "protected_civilian_rescue_shuttle",
        name = "Civilian Rescue Shuttle",
        title = "Terra Venture Evacuation Transport",
        maxHp = 2400,
        downedSpriteRes = R.drawable.img_zord_civilian_rescue_shuttle,
        accentColor = CyberCyan,
        isDownedThroughout = false,
        enemyTargetChancePct = 34,
    )

    val act3ProtectedShuttleCivilians = ProtectedAllyDef(
        id = "protected_shuttle_civilians",
        name = "Master Kaku & Civilians",
        title = "Evacuee Shelter Bay",
        maxHp = 1550,
        downedSpriteRes = R.drawable.img_mentor_master_kaku_option_b,
        accentColor = MorphinGold,
        isDownedThroughout = false,
        enemyTargetChancePct = 32,
    )

    val missions: List<ActMissionDef> = listOf(
        // MISSION 3-1: Beat 1 & Beat 2 — Civilian Shuttle Launch, Astro Megaship Escort & Upper Atmosphere Clash
        ActMissionDef(
            id = ACT_3_M1,
            actId = ACT_3_ID,
            missionCode = "3-1",
            missionIndex = 0,
            title = "Ascent Through the Clouds",
            subtitle = "Escort the Terra Venture civilian rescue shuttle through Earth Prime's upper atmosphere as the Astro Megaship arrives to intercept In Space raiders!",
            storyBeatLabel = "BEAT 1–2 • UPPER ATMOSPHERE ESCORT",
            recommendedPower = 1560,
            recommendedLevel = 28,
            targetTurns = 6,
            isStoryZordMission = true,
            isRescueMission = true,
            protectedAlly = act3ProtectedCivilianShuttle,
            forcedTrialRangerIds = listOf(IN_SPACE_YELLOW_ID, IN_SPACE_PINK_ID),
            forcedStoryZordId = ASTRO_MEGASHIP_ZORD_ID,
            customBackdropResId = R.drawable.img_bg_act3_upper_atmosphere,
            environmentCue = "ACT3_UPPER_ATMOSPHERE",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "act3_velocifighter_lead",
                name = "Velocifighter Interceptor Wing",
                tier = OpponentTier.GIANT_BOSS,
                faction = "United Alliance of Evil",
                hp = 3100,
                atk = 210,
                def = 112,
                spd = 104,
                color = ShadowViolet,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m1_intro",
                title = "Act III • Issue #1: Skies of Escape",
                locationLabel = "EARTH PRIME • UPPER ATMOSPHERE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Aboard Civilian Rescue Shuttle",
                        portraitKey = "civilian_rescue_shuttle",
                        dialogue = "Steady, everyone! The civilian rescue shuttle is climbing past the storm clouds—Dairanger Red, Damon, and Kendrix are aboard with us as we set course for Terra Venture.",
                        captionNarration = "THE TERRA VENTURE CIVILIAN RESCUE SHUTTLE ASCENDS THROUGH THE HIGH-ALTITUDE CLOUDS...",
                        accentColor = MorphinGold,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID,
                        dialogue = "Contacts on high-altitude radar—Velocifighters diving out of the clouds! Our rescue shuttle isn't armed for a dogfight!",
                        accentColor = DragonEmerald,
                    ),
                    ComicPanelDef(
                        speakerName = "Ashley Hammond",
                        speakerRole = "In Space Yellow Ranger • Astro Megaship",
                        portraitKey = IN_SPACE_YELLOW_ID,
                        dialogue = "Rescue Shuttle, this is the Astro Megaship! We picked up your distress transponder—tuck in behind our shields, we've got your escort!",
                        captionNarration = "THE ASTRO MEGASHIP SWOOPS THROUGH THE CLOUD DECK TO SHIELD THE SMALLER SHUTTLE!",
                        accentColor = MorphinGold,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Cassie Chan",
                        speakerRole = "In Space Pink Ranger • Astro Megaship",
                        portraitKey = IN_SPACE_PINK_ID,
                        dialogue = "Weapons hot on the Megaship! Let's clear these Velocifighters before they scratch the shuttle's hull!",
                        accentColor = Color(0xFFF472B6),
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m1_outro",
                title = "Escort Locked In",
                locationLabel = "EARTH PRIME • CLOUD CANOPY",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Ashley Hammond",
                        speakerRole = "In Space Yellow Ranger",
                        portraitKey = IN_SPACE_YELLOW_ID,
                        dialogue = "First interceptor wave down! Keep climbing, Rescue Shuttle—we're almost past the stratosphere!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            rewardCoins = 680,
            rewardCrystals = 68,
            rewardKeys = 2,
            rewardPassXp = 62,
            rewardAlloys = 8,
            rewardCores = 5,
        ),

        // MISSION 3-2: Beat 2 — Breaking the Stratosphere (Upper Atmosphere Climax -> Space Transition)
        ActMissionDef(
            id = ACT_3_M2,
            actId = ACT_3_ID,
            missionCode = "3-2",
            missionIndex = 1,
            title = "Breaking the Stratosphere",
            subtitle = "Punch through the final upper-atmosphere blockade as the cloud fog thins and Earth Prime's horizon gives way to the starfield!",
            storyBeatLabel = "BEAT 2 • STRATOSPHERE BREAKOUT",
            recommendedPower = 1620,
            recommendedLevel = 29,
            targetTurns = 6,
            isStoryZordMission = true,
            isRescueMission = true,
            protectedAlly = act3ProtectedCivilianShuttle,
            forcedTrialRangerIds = listOf(IN_SPACE_YELLOW_ID, IN_SPACE_PINK_ID),
            forcedStoryZordId = ASTRO_MEGASHIP_ZORD_ID,
            customBackdropResId = R.drawable.img_bg_act3_upper_atmosphere,
            environmentCue = "ACT3_UPPER_ATMOSPHERE",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "act3_velocifighter_squadron",
                name = "Dark Velocifighter Squadron",
                tier = OpponentTier.GIANT_BOSS,
                faction = "United Alliance of Evil",
                hp = 3350,
                atk = 220,
                def = 118,
                spd = 106,
                color = RangerCrimson,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m2_intro",
                title = "Act III • Issue #2: Edge of Orbit",
                locationLabel = "EARTH PRIME • UPPER STRATOSPHERE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Cassie Chan",
                        speakerRole = "In Space Pink Ranger",
                        portraitKey = IN_SPACE_PINK_ID,
                        dialogue = "Atmospheric fog is clearing—I can see the stars ahead! One more Velocifighter wing is trying to pin us in the upper atmosphere!",
                        captionNarration = "THE SUNLIT CLOUD DECK RECEDES BELOW AS THE CONVOY ACCELERATES TOWARD ORBIT",
                        accentColor = Color(0xFFF472B6),
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "Aboard Civilian Rescue Shuttle",
                        portraitKey = EarthPrimeCampaignCatalog.DAIRANGER_RED_ID,
                        dialogue = "Hold steady, Astro Megaship—our hull seals are locked for vacuum transit. Break us through!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            rewardCoins = 710,
            rewardCrystals = 72,
            rewardKeys = 2,
            rewardPassXp = 66,
            rewardAlloys = 8,
            rewardCores = 5,
        ),

        // MISSION 3-3: Beat 3 — Open Space Engagement vs In Space Patrol Vessels
        ActMissionDef(
            id = ACT_3_M3,
            actId = ACT_3_ID,
            missionCode = "3-3",
            missionIndex = 2,
            title = "Deep Space Ambush",
            subtitle = "The clouds dissolve into deep outer space—only for In Space enemy patrol cruisers to ambush the Terra Venture transit corridor!",
            storyBeatLabel = "BEAT 3 • OPEN SPACE TRANSIT",
            recommendedPower = 1690,
            recommendedLevel = 30,
            targetTurns = 6,
            isStoryZordMission = true,
            forcedTrialRangerIds = listOf(IN_SPACE_YELLOW_ID, IN_SPACE_PINK_ID),
            forcedStoryZordId = ASTRO_MEGASHIP_ZORD_ID,
            customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
            environmentCue = "ACT3_OPEN_SPACE",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "act3_quantron_patrol_cruiser",
                name = "Quantron Patrol Cruiser",
                tier = OpponentTier.GIANT_BOSS,
                faction = "United Alliance of Evil",
                hp = 3650,
                atk = 232,
                def = 124,
                spd = 108,
                color = CyberCyan,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m3_intro",
                title = "Act III • Issue #3: Into the Starfield",
                locationLabel = "DEEP SPACE • TERRA VENTURE CORRIDOR",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = ASTRO_MEGASHIP_ZORD_ID,
                        dialogue = "The swirling clouds vanish behind them. Ahead lies the cold expanse of open space—and in the far distance, the shining ring of Terra Venture.",
                        captionNarration = "UPPER ATMOSPHERE CLEARED — ENTERING DEEP SPACE TRANSIT",
                        accentColor = CyberCyan,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Ashley Hammond",
                        speakerRole = "In Space Yellow Ranger",
                        portraitKey = IN_SPACE_YELLOW_ID,
                        dialogue = "Sensors are lighting up! A Quantron Patrol Cruiser and Velocifighter escorts just dropped out of stealth across our vector!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            rewardCoins = 740,
            rewardCrystals = 76,
            rewardKeys = 2,
            rewardPassXp = 70,
            rewardAlloys = 9,
            rewardCores = 6,
        ),

        // MISSION 3-4: Beat 4 — Multi-Zord Space Battle (Stratoforce Megazord + Condor Galactazord)
        ActMissionDef(
            id = ACT_3_M4,
            actId = ACT_3_ID,
            missionCode = "3-4",
            missionIndex = 3,
            title = "Wings Over the Void",
            subtitle = "Deploy Stratoforce Megazord and Condor Galactazord together in open-space Multi-Zord formation to shatter the enemy cruiser flotilla!",
            storyBeatLabel = "BEAT 4 • MULTI-ZORD SPACE BATTLE",
            recommendedPower = 1760,
            recommendedLevel = 31,
            targetTurns = 7,
            isStoryZordMission = true,
            allowMultiZordDeployment = true,
            forcedTrialRangerIds = listOf(
                EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID,
                EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID,
            ),
            forcedStoryZordId = EarthPrimeCampaignCatalog.STRATOFORCE_ZORD_ID,
            forcedStoryZordIds = listOf(
                EarthPrimeCampaignCatalog.STRATOFORCE_ZORD_ID,
                EarthPrimeCampaignCatalog.CONDOR_ZORD_ID,
            ),
            customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
            environmentCue = "ACT3_OPEN_SPACE",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "act3_in_space_flotilla_flag",
                name = "Quantron Destroyer Flotilla",
                tier = OpponentTier.GIANT_BOSS,
                faction = "United Alliance of Evil",
                hp = 4350,
                atk = 248,
                def = 132,
                spd = 110,
                color = ShadowViolet,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m4_intro",
                title = "Act III • Issue #4: Galactabeasts in Orbit",
                locationLabel = "DEEP SPACE • BLOCKADE SECTOR",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Lost Galaxy Phoenix Ranger",
                        portraitKey = EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID,
                        dialogue = "Too many enemy patrol ships for the Astro Megaship to flank alone! Damon—let's launch Stratoforce Megazord and Condor Galactazord into open space!",
                        captionNarration = "MULTI-ZORD SPACE ENGAGEMENT — STRATOFORCE MEGAZORD & CONDOR GALACTAZORD DEPLOYED",
                        accentColor = RangerCrimson,
                    ),
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID,
                        dialogue = "Condor Galactazord locked on your wing, Kendrix! Astro Megaship, keep covering the civilian shuttle while we tear this blockade apart!",
                        accentColor = DragonEmerald,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m4_outro",
                title = "Shadow on Long-Range Sensors",
                locationLabel = "DEEP SPACE • BLOCKADE SECTOR",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Cassie Chan",
                        speakerRole = "In Space Pink Ranger",
                        portraitKey = IN_SPACE_PINK_ID,
                        dialogue = "The patrol flotilla is breaking—wait, massive hyperspace signature dead ahead! That's a Dark Fortress Dreadnought!",
                        captionNarration = "A COLOSSAL DARK FORTRESS DREADNOUGHT WARPS ACROSS THE TRANSIT LANE!",
                        accentColor = ShadowViolet,
                    ),
                ),
            ),
            rewardCoins = 780,
            rewardCrystals = 82,
            rewardKeys = 2,
            rewardPassXp = 74,
            rewardAlloys = 10,
            rewardCores = 6,
        ),

        // MISSION 3-5: Beat 5 — Mid-Act Milestone: Dark Fortress Dreadnought & EMP Disabling Pulse
        ActMissionDef(
            id = ACT_3_M5,
            actId = ACT_3_ID,
            missionCode = "3-5",
            missionIndex = 4,
            title = "Shadow of the Dark Fortress",
            subtitle = "Confront the Dark Fortress Dreadnought as it charges its Grid-Disruption EMP spires to cripple the Astro Megaship, Megazords, and rescue shuttle!",
            storyBeatLabel = "BEAT 5 • MID-ACT • EMP DISRUPTION",
            recommendedPower = 1830,
            recommendedLevel = 32,
            targetTurns = 7,
            isMidActMilestone = true,
            isStoryZordMission = true,
            allowMultiZordDeployment = true,
            forcedTrialRangerIds = listOf(
                IN_SPACE_YELLOW_ID,
                IN_SPACE_PINK_ID,
                EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID,
            ),
            forcedStoryZordId = ASTRO_MEGASHIP_ZORD_ID,
            forcedStoryZordIds = listOf(
                ASTRO_MEGASHIP_ZORD_ID,
                EarthPrimeCampaignCatalog.STRATOFORCE_ZORD_ID,
                EarthPrimeCampaignCatalog.CONDOR_ZORD_ID,
            ),
            customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
            environmentCue = "ACT3_EMP_DISABLE",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "dark_fortress_dreadnought",
                name = "Dark Fortress Dreadnought",
                tier = OpponentTier.GIANT_BOSS,
                faction = "United Alliance of Evil",
                hp = 4850,
                atk = 262,
                def = 140,
                spd = 112,
                color = ShadowViolet,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m5_intro",
                title = "Act III • Issue #5: The Dreadnought's Pulse",
                locationLabel = "DEEP SPACE • DREADNOUGHT ENGAGEMENT ZONE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Dark Fortress Dreadnought",
                        speakerRole = "In Space Flagship",
                        portraitKey = "dark_fortress_dreadnought",
                        dialogue = "Target lock acquired on the Astro Megaship and refugee shuttle. Charging twin EMP Grid-Disruption spires—prepare boarding pods!",
                        captionNarration = "VIOLET-CRIMSON EMP ARCS CRACKLE ALONG THE DREADNOUGHT'S BOW!",
                        accentColor = ShadowViolet,
                    ),
                    ComicPanelDef(
                        speakerName = "Ashley Hammond",
                        speakerRole = "In Space Yellow Ranger",
                        portraitKey = IN_SPACE_YELLOW_ID,
                        dialogue = "All Zords, engage full evasive maneuvers! We have to disrupt that EMP array before it shuts down every ship in the convoy!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m5_outro",
                title = "Systems Offline — Boarding Alert!",
                locationLabel = "DEEP SPACE • ADRIFT IN THE VOID",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = "emp_surge",
                        dialogue = "CRACK-BOOM! Even under fire, the Dark Fortress Dreadnought unleashes a blinding electromagnetic shockwave! Shields collapse across the Astro Megaship, the allied Megazords power down, and the civilian shuttle drifts on backup lights.",
                        captionNarration = "EMP DISRUPTION PULSE — ALLIED SHIPS & ZORDS TEMPORARILY INCAPACITATED!",
                        accentColor = ShadowViolet,
                    ),
                    ComicPanelDef(
                        speakerName = "Cassie Chan",
                        speakerRole = "In Space Pink Ranger",
                        portraitKey = IN_SPACE_PINK_ID,
                        dialogue = "Main thrusters and Megazord transformation conduits are locked out! Wait—enemy boarding pods just breached both the Astro Megaship AND the civilian rescue shuttle!",
                        accentColor = Color(0xFFF472B6),
                    ),
                ),
            ),
            rewardCoins = 840,
            rewardCrystals = 90,
            rewardKeys = 3,
            rewardPassXp = 82,
            rewardAlloys = 10,
            rewardCores = 7,
        ),

        // MISSION 3-6: Beat 6A — Boarding Defense #1: Astro Megaship Interior (In Space Yellow + Pink)
        ActMissionDef(
            id = ACT_3_M6,
            actId = ACT_3_ID,
            missionCode = "3-6",
            missionIndex = 5,
            title = "Breach on the Astro Megaship",
            subtitle = "Inside the darkened Astro Megaship bridge, In Space Yellow and In Space Pink fight off Quantron boarding squads to bring the ship's systems back online!",
            storyBeatLabel = "BEAT 6A • ASTRO MEGASHIP INTERIOR",
            recommendedPower = 1880,
            recommendedLevel = 33,
            targetTurns = 6,
            forcedTrialRangerIds = listOf(IN_SPACE_YELLOW_ID, IN_SPACE_PINK_ID),
            customBackdropResId = R.drawable.img_pixel_command_backdrop,
            environmentCue = "ACT3_ASTRO_INTERIOR",
            opponents = listOf(
                CampaignOpponentDef("act3_astro_q1", "Quantron Boarder Alpha", OpponentTier.MINOR, "United Alliance of Evil", 1220, 174, 82, 114, Color(0xFF475569)),
                CampaignOpponentDef("act3_astro_q2", "Quantron Saboteur", OpponentTier.MINOR, "United Alliance of Evil", 1260, 178, 84, 116, CyberCyan),
                CampaignOpponentDef("act3_astro_ecliptor", "Ecliptor Strike Officer", OpponentTier.BOSS, "United Alliance of Evil", 2150, 214, 96, 120, ShadowViolet),
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m6_intro",
                title = "Act III • Issue #6: Defend the Bridge",
                locationLabel = "ASTRO MEGASHIP • COMMAND BRIDGE INTERIOR",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Ashley Hammond",
                        speakerRole = "In Space Yellow Ranger",
                        portraitKey = IN_SPACE_YELLOW_ID,
                        dialogue = "Emergency cyan consoles are flicking back on, Cassie! If we clear these Quantrons off the bridge, D.E.C.A. can start the core reboot!",
                        captionNarration = "ASTRO MEGASHIP INTERIOR — COOL CYAN EMERGENCY LIGHTING & HOLO-BULKHEADS",
                        accentColor = MorphinGold,
                    ),
                    ComicPanelDef(
                        speakerName = "Cassie Chan",
                        speakerRole = "In Space Pink Ranger",
                        portraitKey = IN_SPACE_PINK_ID,
                        dialogue = "Satellite Stunner ready! Nobody takes over the Astro Megaship on our watch—let's sweep the deck!",
                        accentColor = Color(0xFFF472B6),
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m6_outro",
                title = "Core Reboot Initiated",
                locationLabel = "ASTRO MEGASHIP • COMMAND BRIDGE INTERIOR",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Ashley Hammond",
                        speakerRole = "In Space Yellow Ranger",
                        portraitKey = IN_SPACE_YELLOW_ID,
                        dialogue = "Bridge clear! Reactor reboot is climbing—hold on, Rescue Shuttle, we're routing every spare spark back into our engines!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            rewardCoins = 860,
            rewardCrystals = 92,
            rewardKeys = 2,
            rewardPassXp = 84,
            rewardAlloys = 10,
            rewardCores = 7,
        ),

        // MISSION 3-7: Beat 6B — Boarding Defense #2: Civilian Rescue Shuttle Interior (Dairanger Red + LG Green + LG Phoenix)
        ActMissionDef(
            id = ACT_3_M7,
            actId = ACT_3_ID,
            missionCode = "3-7",
            missionIndex = 6,
            title = "Stand Inside the Rescue Shuttle",
            subtitle = "Inside the Civilian Rescue Shuttle's amber shelter cabin, Dairanger Red, Lost Galaxy Green, and Lost Galaxy Phoenix protect Master Kaku and the civilians from boarders!",
            storyBeatLabel = "BEAT 6B • CIVILIAN SHUTTLE INTERIOR",
            recommendedPower = 1940,
            recommendedLevel = 34,
            targetTurns = 7,
            isRescueMission = true,
            protectedAlly = act3ProtectedShuttleCivilians,
            forcedTrialRangerIds = listOf(
                EarthPrimeCampaignCatalog.DAIRANGER_RED_ID,
                EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID,
                EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID,
            ),
            customBackdropResId = R.drawable.img_expedition_bg_subcraft_vault,
            environmentCue = "ACT3_SHUTTLE_INTERIOR",
            opponents = listOf(
                CampaignOpponentDef("act3_shuttle_q1", "Quantron Airlock Breacher", OpponentTier.MINOR, "United Alliance of Evil", 1280, 180, 86, 116, Color(0xFF475569)),
                CampaignOpponentDef("act3_shuttle_q2", "Quantron Shock Guard", OpponentTier.MAJOR, "United Alliance of Evil", 1620, 198, 92, 118, MorphinGold),
                CampaignOpponentDef("act3_shuttle_boss", "Darkonda Boarding Captain", OpponentTier.BOSS, "United Alliance of Evil", 2280, 220, 100, 122, RangerCrimson),
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m7_intro",
                title = "Act III • Issue #7: Hold the Cabin",
                locationLabel = "CIVILIAN RESCUE SHUTTLE • PASSENGER SHELTER BAY",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Passenger Shelter Bay",
                        portraitKey = "master_kaku",
                        dialogue = "Stay behind the forward bulkheads, everyone! The airlock seal has been cut—Rangers, guard the cabin!",
                        captionNarration = "CIVILIAN SHUTTLE INTERIOR — WARM AMBER RESCUE BULKHEADS & SHELTER CORRIDOR",
                        accentColor = MorphinGold,
                    ),
                    ComicPanelDef(
                        speakerName = "Dairanger Red",
                        speakerRole = "RyuRanger",
                        portraitKey = EarthPrimeCampaignCatalog.DAIRANGER_RED_ID,
                        dialogue = "Not one step past this bulkhead! Damon, Kendrix—keep the civilians safe while we throw these boarders back out the airlock!",
                        accentColor = RangerCrimson,
                    ),
                    ComicPanelDef(
                        speakerName = "Kendrix Morgan",
                        speakerRole = "Lost Galaxy Phoenix Ranger",
                        portraitKey = EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID,
                        dialogue = "We brought these families off Earth Prime—and we're getting every last one of them to Terra Venture alive!",
                        accentColor = RangerCrimson,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m7_outro",
                title = "Airlock Sealed — Dreadnought Closing!",
                locationLabel = "CIVILIAN RESCUE SHUTTLE • VIEWPORT",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Damon Henderson",
                        speakerRole = "Lost Galaxy Green Ranger",
                        portraitKey = EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID,
                        dialogue = "Last boarder is down and the airlock is sealed! Wait—look through the viewport! The Dark Fortress Dreadnought is lining up its main cannon while our ships are still rebooting!",
                        accentColor = DragonEmerald,
                    ),
                ),
            ),
            rewardCoins = 890,
            rewardCrystals = 96,
            rewardKeys = 2,
            rewardPassXp = 88,
            rewardAlloys = 11,
            rewardCores = 7,
        ),

        // MISSION 3-8: Beat 7 — In Space Silver Surprise Entrance Piloting Mega Winger
        ActMissionDef(
            id = ACT_3_M8,
            actId = ACT_3_ID,
            missionCode = "3-8",
            missionIndex = 7,
            title = "Silver Wing in the Void",
            subtitle = "In Space Silver streaks into the sector piloting the Mega Winger! Break the Dark Fortress Dreadnought's cannon lock and shatter the enemy flagship!",
            storyBeatLabel = "BEAT 7 • MEGA WINGER ARRIVAL",
            recommendedPower = 2000,
            recommendedLevel = 35,
            targetTurns = 7,
            isStoryZordMission = true,
            forcedTrialRangerId = IN_SPACE_SILVER_ID,
            forcedStoryZordId = MEGA_WINGER_ZORD_ID,
            customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
            environmentCue = "ACT3_OPEN_SPACE",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "dark_fortress_dreadnought_climax",
                name = "Dark Fortress Dreadnought",
                tier = OpponentTier.GIANT_BOSS,
                faction = "United Alliance of Evil",
                hp = 5200,
                atk = 274,
                def = 144,
                spd = 116,
                color = ShadowViolet,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m8_intro",
                title = "Act III • Issue #8: Silver Flash!",
                locationLabel = "DEEP SPACE • DREADNOUGHT FIRING LINE",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Zhane",
                        speakerRole = "In Space Silver Ranger • Mega Winger",
                        portraitKey = IN_SPACE_SILVER_ID,
                        dialogue = "Hope I'm not late to the party, Ashley! Picked up your EMP spike from three sectors over—Mega Winger, full burn!",
                        captionNarration = "A BLAZING SILVER STREAK INTERCEPTS THE DREADNOUGHT'S MAIN BATTERY!",
                        accentColor = Color(0xFFE2E8F0),
                    ),
                    ComicPanelDef(
                        speakerName = "Ashley Hammond",
                        speakerRole = "In Space Yellow Ranger",
                        portraitKey = IN_SPACE_YELLOW_ID,
                        dialogue = "Zhane?! You made it just in time! Astro Megaship reboot is at seventy percent—keep that Dreadnought off the shuttle!",
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m8_outro",
                title = "Dreadnought Shattered!",
                locationLabel = "DEEP SPACE • DEBRIS FIELD",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Zhane",
                        speakerRole = "In Space Silver Ranger",
                        portraitKey = IN_SPACE_SILVER_ID,
                        dialogue = "Direct hit to the Dreadnought's reactor! The flagship is breaking apart—wait... what is opening right above the wreckage?!",
                        captionNarration = "A COLOSSAL CRIMSON-VIOLET MORPHIN GRID PORTAL RIPS OPEN OVER THE SHATTERED WARSHIP!",
                        accentColor = ShadowViolet,
                        highlightGridPortal = true,
                    ),
                ),
            ),
            rewardCoins = 940,
            rewardCrystals = 102,
            rewardKeys = 3,
            rewardPassXp = 94,
            rewardAlloys = 12,
            rewardCores = 8,
        ),

        // MISSION 3-9: Beat 8 — Grid Portal Mutation over Dreadnought Wreckage
        ActMissionDef(
            id = ACT_3_M9,
            actId = ACT_3_ID,
            missionCode = "3-9",
            missionIndex = 8,
            title = "Rift of the Shattered Hull",
            subtitle = "A Morphin Grid Portal mutates the Dreadnought's wreckage into a gigantic war-colossus! Hold the mutated vanguard with Mega Winger while the Astro Megaship completes reboot!",
            storyBeatLabel = "BEAT 8 • GRID PORTAL MUTATION",
            recommendedPower = 2070,
            recommendedLevel = 36,
            targetTurns = 7,
            isStoryZordMission = true,
            forcedTrialRangerId = IN_SPACE_SILVER_ID,
            forcedStoryZordId = MEGA_WINGER_ZORD_ID,
            customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
            environmentCue = "ACT3_GRID_MUTATION",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "mutated_dreadnought_awakening",
                name = "Grid-Mutated Dreadnought Vanguard",
                tier = OpponentTier.GIANT_BOSS,
                faction = "Grid Anomaly Force",
                hp = 5600,
                atk = 286,
                def = 150,
                spd = 118,
                color = RangerCrimson,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m9_intro",
                title = "Act III • Issue #9: Wreckage Reborn",
                locationLabel = "DEEP SPACE • GRID PORTAL EPICENTER",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = "mutated_dreadnought_titan",
                        dialogue = "Arcs of unstable Morphin Grid lightning slam into the shattered Dark Fortress hull, dragging jagged armor plates and cannons together into a roaring mechanical colossus!",
                        captionNarration = "GRID PORTAL MUTATION — THE DREADNOUGHT WRECKAGE REFORMS INTO A TITANIC MONSTER!",
                        accentColor = RangerCrimson,
                        highlightGridPortal = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Zhane",
                        speakerRole = "In Space Silver Ranger",
                        portraitKey = IN_SPACE_SILVER_ID,
                        dialogue = "That portal just turned a wrecked battleship into a monster! Astro Megaship, tell me your reboot is nearly done!",
                        accentColor = Color(0xFFE2E8F0),
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m9_outro",
                title = "Astro Megazord Online!",
                locationLabel = "DEEP SPACE • GRID PORTAL EPICENTER",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Ashley & Cassie",
                        speakerRole = "In Space Yellow & Pink • Astro Megazord",
                        portraitKey = ASTRO_MEGAZORD_ID,
                        dialogue = "Astro Megaship reboot at 100%! Shuttle docking sequence complete—ASTRO MEGAZORD, ONLINE! Zhane, let's finish this thing together!",
                        captionNarration = "RESTORED ASTRO MEGAZORD LOCKS INTO MULTI-ZORD FORMATION WITH MEGA WINGER!",
                        accentColor = RangerBlue,
                    ),
                ),
            ),
            rewardCoins = 1000,
            rewardCrystals = 110,
            rewardKeys = 3,
            rewardPassXp = 100,
            rewardAlloys = 12,
            rewardCores = 8,
        ),

        // MISSION 3-10: Beat 9 & Beat 10 — Final Multi-Zord Climax (Astro Megazord + Mega Winger) & Conclusion
        ActMissionDef(
            id = ACT_3_M10,
            actId = ACT_3_ID,
            missionCode = "3-10",
            missionIndex = 9,
            title = "Voyage to Terra Venture",
            subtitle = "Command the restored Astro Megazord and Mega Winger in a climactic Multi-Zord battle to destroy the Grid-Mutated Dreadnought Colossus and permanently unlock Astro Megazord!",
            storyBeatLabel = "BEAT 9–10 • ACT III FINALE",
            recommendedPower = 2150,
            recommendedLevel = 38,
            targetTurns = 8,
            isActFinale = true,
            isStoryZordMission = true,
            allowMultiZordDeployment = true,
            forcedTrialRangerIds = listOf(IN_SPACE_YELLOW_ID, IN_SPACE_PINK_ID, IN_SPACE_SILVER_ID),
            forcedStoryZordId = ASTRO_MEGAZORD_ID,
            forcedStoryZordIds = listOf(ASTRO_MEGAZORD_ID, MEGA_WINGER_ZORD_ID),
            customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
            environmentCue = "ACT3_GRID_MUTATION",
            opponents = emptyList(),
            giantBoss = CampaignOpponentDef(
                id = "mutated_dreadnought_titan",
                name = "Grid-Mutated Dreadnought Colossus",
                tier = OpponentTier.GIANT_BOSS,
                faction = "Grid Anomaly Force",
                hp = 6800,
                atk = 305,
                def = 160,
                spd = 120,
                color = ShadowViolet,
            ),
            introScene = ComicSceneDef(
                id = "scene_act3_m10_intro",
                title = "Act III • Issue #10: Titans of the Starfield",
                locationLabel = "DEEP SPACE • TERRA VENTURE APPROACH",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Alpha 5",
                        speakerRole = "Morphin Grid Guide",
                        portraitKey = "alpha_5",
                        dialogue = "Ai-yi-yi! The Astro Megazord is back online alongside Mega Winger! Unleash their Multi-Zord synergy to shatter that Grid-Mutated Dreadnought Colossus!",
                        captionNarration = "FINAL MULTI-ZORD SHOWDOWN — ASTRO MEGAZORD & MEGA WINGER DEPLOYED!",
                        accentColor = MorphinGold,
                        isAlpha5Guide = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Ashley, Cassie & Zhane",
                        speakerRole = "In Space Squadron",
                        portraitKey = ASTRO_MEGAZORD_ID,
                        dialogue = "Astro Megazord Saber and Mega Winger Cannon—full power! Clear the way to Terra Venture!",
                        accentColor = CyberCyan,
                    ),
                ),
            ),
            outroScene = ComicSceneDef(
                id = "scene_act3_m10_outro",
                title = "Act III Finale: Course Set for Terra Venture",
                locationLabel = "DEEP SPACE • TERRA VENTURE HORIZON",
                panels = listOf(
                    ComicPanelDef(
                        speakerName = "Narrator",
                        speakerRole = "Earth Prime Chronicle",
                        portraitKey = ASTRO_MEGAZORD_ID,
                        dialogue = "In a twin burst of cobalt saber-light and silver plasma, the Grid-Mutated Dreadnought Colossus erupts into fading sparks and the overhead Grid Portal snaps shut.",
                        captionNarration = "THE MUTATED COLOSSUS IS DESTROYED — THE TRANSIT CORRIDOR IS CLEAR!",
                        accentColor = CyberCyan,
                    ),
                    ComicPanelDef(
                        speakerName = "Master Kaku",
                        speakerRole = "Aboard Civilian Rescue Shuttle",
                        portraitKey = "civilian_rescue_shuttle",
                        dialogue = "Every civilian is unharmed, and Dairanger Red, Damon, and Kendrix are ready for whatever awaits ahead. Thank you, Rangers of Space!",
                        accentColor = MorphinGold,
                        isTerraVentureComms = true,
                    ),
                    ComicPanelDef(
                        speakerName = "Ashley Hammond & Cassie Chan",
                        speakerRole = "In Space Yellow & Pink Rangers",
                        portraitKey = IN_SPACE_PINK_ID,
                        dialogue = "Astro Megaship is fully operational, Zhane's flying wing, and Terra Venture's docking beacons are dead ahead. Let's bring these people home!",
                        captionNarration = "END OF ACT III — ASTRO MEGAZORD PERMANENTLY UNLOCKED & ASTRO STARLIGHT SPIRE TOWER OPEN!",
                        accentColor = Color(0xFFF472B6),
                        isCutToBlack = true,
                    ),
                ),
            ),
            rewardCoins = 1150,
            rewardCrystals = 130,
            rewardKeys = 4,
            rewardPassXp = 115,
            rewardAlloys = 14,
            rewardCores = 10,
            rewardGridCreds = 40,
        ),
    )

    val milestones: List<ActStarMilestoneDef> = listOf(
        ActStarMilestoneDef("ms_act3_25", ACT_3_ID, 25, "25% Act III Orbital Cache", 750, 75, 2, 7, CyberCyan),
        ActStarMilestoneDef("ms_act3_50", ACT_3_ID, 50, "50% Act III Megaship Vault", 1200, 125, 3, 10, RangerBlue),
        ActStarMilestoneDef("ms_act3_75", ACT_3_ID, 75, "75% Act III Starlight Reliquary", 1850, 195, 5, 14, ShadowViolet),
        ActStarMilestoneDef("ms_act3_100", ACT_3_ID, 100, "100% Act III Astro Sovereign Chest", 3000, 340, 8, 22, MorphinGold),
    )

    val challenges: List<ActChallengeDef> = listOf(
        ActChallengeDef(
            id = CHALLENGE_ACT3_SHUTTLE_ESCORT,
            actId = ACT_3_ID,
            title = "Guardian of the Rescue Shuttle",
            description = "Clear Mission 3-1 (Ascent Through the Clouds) and Mission 3-2 (Breaking the Stratosphere).",
            category = ActChallengeCategory.STORY,
            rewardCoins = 550,
            rewardCrystals = 55,
            rewardCores = 5,
            isCompleted = { profile ->
                listOf(ACT_3_M1, ACT_3_M2).all { EarthPrimeCampaignCatalog.isMissionCleared(profile, it) }
            },
            progressLabel = { profile ->
                val done = listOf(ACT_3_M1, ACT_3_M2).count { EarthPrimeCampaignCatalog.isMissionCleared(profile, it) }
                "$done / 2 Escort Stages"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT3_BOARDING_DEFENSE,
            actId = ACT_3_ID,
            title = "Twin Hull Defenders",
            description = "Repel enemy boarders in both Mission 3-6 (Astro Megaship) and Mission 3-7 (Civilian Shuttle).",
            category = ActChallengeCategory.ACT_SPECIFIC,
            rewardCoins = 650,
            rewardCrystals = 65,
            rewardCores = 5,
            isCompleted = { profile ->
                listOf(ACT_3_M6, ACT_3_M7).all { EarthPrimeCampaignCatalog.isMissionCleared(profile, it) }
            },
            progressLabel = { profile ->
                val done = listOf(ACT_3_M6, ACT_3_M7).count { EarthPrimeCampaignCatalog.isMissionCleared(profile, it) }
                "$done / 2 Boarding Defenses"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT3_MULTI_ZORD_SPACE,
            actId = ACT_3_ID,
            title = "Starfield Armada Commander",
            description = "Win both Act III Multi-Zord space battles (3-4 Wings Over the Void & 3-10 Voyage to Terra Venture).",
            category = ActChallengeCategory.COMBAT,
            rewardCoins = 750,
            rewardCrystals = 80,
            rewardCores = 6,
            isCompleted = { profile ->
                listOf(ACT_3_M4, ACT_3_M10).all { EarthPrimeCampaignCatalog.isMissionCleared(profile, it) }
            },
            progressLabel = { profile ->
                val done = listOf(ACT_3_M4, ACT_3_M10).count { EarthPrimeCampaignCatalog.isMissionCleared(profile, it) }
                "$done / 2 Multi-Zord Battles"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT3_HARD_VOYAGER,
            actId = ACT_3_ID,
            title = "Astro Corridor Veteran",
            description = "Complete at least 5 Act III missions on Hard difficulty or higher.",
            category = ActChallengeCategory.DIFFICULTY,
            rewardCoins = 850,
            rewardCrystals = 90,
            rewardCores = 6,
            isCompleted = { profile ->
                EarthPrimeCampaignCatalog.countMissionsClearedAtDifficultyOrHigher(
                    profile,
                    ACT_3_ID,
                    StoryDifficulty.HARD,
                ) >= 5
            },
            progressLabel = { profile ->
                val c = EarthPrimeCampaignCatalog.countMissionsClearedAtDifficultyOrHigher(
                    profile,
                    ACT_3_ID,
                    StoryDifficulty.HARD,
                ).coerceAtMost(5)
                "$c / 5 Hard+ Clears"
            },
        ),
        ActChallengeDef(
            id = CHALLENGE_ACT3_NIGHTMARE_COLOSSUS,
            actId = ACT_3_ID,
            title = "Colossus Breaker",
            description = "Complete any Act III mission on Nightmare difficulty.",
            category = ActChallengeCategory.DIFFICULTY,
            rewardCoins = 1100,
            rewardCrystals = 125,
            rewardCores = 8,
            isCompleted = { profile ->
                EarthPrimeCampaignCatalog.countMissionsClearedAtDifficultyOrHigher(
                    profile,
                    ACT_3_ID,
                    StoryDifficulty.NIGHTMARE,
                ) >= 1
            },
            progressLabel = { profile ->
                val c = EarthPrimeCampaignCatalog.countMissionsClearedAtDifficultyOrHigher(
                    profile,
                    ACT_3_ID,
                    StoryDifficulty.NIGHTMARE,
                ).coerceAtMost(1)
                "$c / 1 Nightmare Clear"
            },
        ),
    )

    val act3: CampaignActDef = CampaignActDef(
        id = ACT_3_ID,
        actNumber = 3,
        actNumeral = "ACT III",
        title = "Voyage to Terra Venture",
        subtitle = "Civilian Shuttle Escort • Astro Megazord • In Space Yellow, Pink & Silver",
        synopsis = "Escaping Earth Prime aboard the Terra Venture civilian rescue shuttle with Master Kaku and the rescued civilians, Dairanger Red, Damon, and Kendrix are escorted by the Astro Megaship through the upper atmosphere and into deep space. Survive the Dark Fortress Dreadnought's EMP strike, repel dual boarding assaults, rally behind In Space Silver's Mega Winger, and destroy the Grid-Mutated Dreadnought Colossus!",
        featuredRangerId = IN_SPACE_YELLOW_ID,
        posterRes = R.drawable.img_bg_act3_deep_space_transit,
        accentColor = CyberCyan,
        secondaryColor = Color(0xFFF472B6),
        missions = missions,
        completionPackage = ActCompletionRewardPackage(
            actId = ACT_3_ID,
            permanentRangerId = "",
            permanentZordId = ASTRO_MEGAZORD_ID,
            unlocksPermanentEventId = ASTRO_SPACE_TOWER_EVENT_ID,
            powerCoins = 2000,
            morphinCrystals = 240,
            supplyKeys = 6,
            upgradeCores = 12,
            summaryText = "Permanently unlocks Astro Megazord (Base Rank 1), Unrestricted Act III Replay, and the dedicated Astro Starlight Spire Ranger Tower featuring In Space Yellow (Rank 150) & In Space Pink (Rank 200)!",
        ),
        milestones = milestones,
        challenges = challenges,
        mastery = ActMasteryDef(
            actId = ACT_3_ID,
            title = "Act III Mastery: Starlight Vanguard",
            description = "Optional Mastery State: Earn 75%+ of Act III's total Stars across difficulties and complete at least 4 Act III Challenges.",
            requiredStarPercent = 75,
            requiredCompletedChallenges = 4,
            rewardCoins = 2600,
            rewardCrystals = 300,
            rewardSupplyKeys = 8,
            rewardTitleBadge = "Voyager of Terra Venture",
        ),
    )
}
