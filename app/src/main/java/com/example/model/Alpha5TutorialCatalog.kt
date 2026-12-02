package com.example.model

enum class TutorialSectionId(
    val id: String,
    val title: String,
    val iconName: String,
    val description: String,
    val requiredCommandRank: Int = 1,
) {
    COMMAND_HQ("cmd_hq", "Command Headquarters", "home", "Master base navigation, Command Rank progression, player stats, currencies, and main menus.", 1),
    RANGER_MANAGEMENT("ranger_mgmt", "Ranger Management", "shield", "Recruit Rangers, unlock shards, level up stats, upgrade combat moves, and build your elite squad.", 1),
    ZORD_SYSTEMS("zord_sys", "Zord Systems", "bolt", "Hangar acquisition, Zord upgrades, energy generation, elemental interactions, and Megazord fusions.", 2),
    COMBAT_TRAINING("combat_train", "Combat Training", "swords", "Turn-based tactics, Grid Power, move cards, status effects, weaknesses, and Ultimate finishers.", 1),
    CAMPAIGN("campaign", "Earth Prime Campaign", "map", "Navigate Acts & missions across Earth Prime, select difficulty, and earn Campaign stars.", 1),
    TERRA_VENTURE("terra_venture", "Terra Venture", "star", "Coordinating orbital exploration, expedition convoys, and Terra Venture mentorship features.", 3),
    GRID_DUNGEONS("grid_dungeons", "grid_dungeons", "Grid Dungeons", "Conquer Machine Empire dungeon floors, navigate rooms, defeat bosses, and collect modified weapons.", 4),
    SPECIAL_OPS("special_ops", "special_ops", "Special Ops", "Dispatch rotating tactical operations, engage multi-Zord threats, and earn elite rewards.", 3),
    TOWERS_ARENA("towers_arena", "towers_arena", "Towers & Arena", "Ascend Battle Towers against Zedd's forces, climb Arena leaderboards, and face solo challenges.", 3),
    MORPHIN_MASTERS("morphin_masters", "morphin_masters", "Morphin Masters", "Pledge allegiance to Masters, complete 50 challenges, unlock Mastered weapons, and earn cosmetic VFX.", 5),
    RESOURCES_SHOPS("resources_shops", "resources_shops", "Resources & Shops", "Manage Power Coins, Morphin Crystals, Color Crystals, upgrade cores, and spend in Grid shops.", 1);

    companion object {
        fun fromId(id: String): TutorialSectionId? = entries.find { it.id == id }
    }
}

data class TutorialPanel(
    val speaker: String = "Alpha 5",
    val expression: String = "enthusiastic",
    val message: String,
    val practicalTip: String = "",
)

data class TutorialMessageDef(
    val id: String,
    val sectionId: TutorialSectionId,
    val title: String,
    val requiredCommandRank: Int = 1,
    val panels: List<TutorialPanel>,
)

object Alpha5TutorialCatalog {

    val tutorials: List<TutorialMessageDef> = listOf(
        // 1. Command Headquarters
        TutorialMessageDef(
            id = "tut_cmd_hq",
            sectionId = TutorialSectionId.COMMAND_HQ,
            title = "Welcome to Command Headquarters",
            requiredCommandRank = 1,
            panels = listOf(
                TutorialPanel(
                    message = "Aye-yi-yi-yi-yi! Welcome to Command Headquarters, Commander! I'm Alpha 5, your faithful robotic assistant, and I'll help you navigate our base operations.",
                    practicalTip = "Tap the top status bar anytime to inspect your Power Coins, Morphin Crystals, and Command Rank progress.",
                ),
                TutorialPanel(
                    message = "From this central command deck, you can access your roster, hangar, campaigns, and training arenas. Everything you need to defend Earth is right at your fingertips!",
                    practicalTip = "Keep an eye on daily missions and operational updates flashing on your tactical display.",
                ),
            ),
        ),

        // 2. Ranger Management
        TutorialMessageDef(
            id = "tut_ranger_mgmt",
            sectionId = TutorialSectionId.RANGER_MANAGEMENT,
            title = "Ranger Roster & Squad Deployment",
            requiredCommandRank = 1,
            panels = listOf(
                TutorialPanel(
                    message = "Ready to assemble the ultimate team? In Ranger Management, you can recruit new heroes, spend Shards to star up your Rangers, and level up their combat prowess!",
                    practicalTip = "Assign your 3 primary Rangers to your active combat squad and configure their Grid formation for tactical bonuses.",
                ),
                TutorialPanel(
                    message = "Each Ranger belongs to an archetype like Vanguard, Marksman, or Conduit. Upgrade their individual combat moves to unlock devastating combo multipliers.",
                    practicalTip = "Equip Signature Weapons and modified weapon options to supercharge your Rangers in battle.",
                ),
            ),
        ),

        // 3. Zord Systems
        TutorialMessageDef(
            id = "tut_zord_sys",
            sectionId = TutorialSectionId.ZORD_SYSTEMS,
            title = "Zord Bay & Megazord Hangar",
            requiredCommandRank = 2,
            panels = listOf(
                TutorialPanel(
                    message = "It's time to call upon colossal power! In the Zord Bay, you can deploy individual Zords, combine them into Megazords, and trigger in-combat mode changes.",
                    practicalTip = "Zord Alloy and Zord Materials harvested from Expeditions and Towers are used to upgrade your Zord star ranks.",
                ),
                TutorialPanel(
                    message = "Pay close attention to Zord elemental types and pilot synergy bonuses! Matching the right Rangers to their respective Zords unlocks devastating passive boosts.",
                    practicalTip = "Deploy your active Zord during heavy campaign battles to turn the tide against monster attacks.",
                ),
            ),
        ),

        // 4. Combat Training
        TutorialMessageDef(
            id = "tut_combat_train",
            sectionId = TutorialSectionId.COMBAT_TRAINING,
            title = "Turn-Based Tactical Combat",
            requiredCommandRank = 1,
            panels = listOf(
                TutorialPanel(
                    message = "Combat in Ranger Saga is turn-based and tactical! Choose your moves wisely using Grid Power energy, exploit enemy elemental weaknesses, and raise shields when under fire.",
                    practicalTip = "Tap and hold any move button during combat to inspect detailed stat breakdowns and status effect probabilities.",
                ),
                TutorialPanel(
                    message = "Fill your Ultimate meter by dealing damage and executing team synergies, then unleash cinematic finisher strikes to obliterate boss units!",
                    practicalTip = "Keep your team health high and watch turn order indicators at the top of the battlefield.",
                ),
            ),
        ),

        // 5. Earth Prime Campaign
        TutorialMessageDef(
            id = "tut_campaign",
            sectionId = TutorialSectionId.CAMPAIGN,
            title = "Earth Prime Campaign Sagas",
            requiredCommandRank = 1,
            panels = listOf(
                TutorialPanel(
                    message = "Earth Prime is under siege by Rita Repulsa, Lord Zedd, and the Machine Empire! Deploy across chronological acts and missions to push back the forces of evil.",
                    practicalTip = "Earn 3 stars on missions by winning with high squad integrity and completing tactical challenges.",
                ),
                TutorialPanel(
                    message = "Missions offer Normal, Hard, Expert, and Nightmare difficulties. Replay completed missions to farm upgrade resources and rare shards.",
                    practicalTip = "Always check the recommended Power Rating before launching into higher difficulties.",
                ),
            ),
        ),

        // 6. Terra Venture
        TutorialMessageDef(
            id = "tut_terra_venture",
            sectionId = TutorialSectionId.TERRA_VENTURE,
            title = "Terra Venture Orbital Hub",
            requiredCommandRank = 3,
            panels = listOf(
                TutorialPanel(
                    message = "Welcome aboard Terra Venture! This orbital sector coordinates deep-space exploration, Turbo Expeditions, and Mentor Sanctuaries.",
                    practicalTip = "Dispatch Turbo Expeditions regularly to gather alloy caches, crystal bundles, and rare deployment supplies.",
                ),
            ),
        ),

        // 7. Grid Dungeons
        TutorialMessageDef(
            id = "tut_grid_dungeons",
            sectionId = TutorialSectionId.GRID_DUNGEONS,
            title = "Machine Empire Grid Dungeons",
            requiredCommandRank = 4,
            panels = listOf(
                TutorialPanel(
                    message = "Grid Dungeons present procedurally mapped multi-floor gauntlets inside enemy fortresses like the Machine Moon Base! Explore rooms, solve puzzles, and battle elite sentinels.",
                    practicalTip = "Defeat Dungeon Bosses like King Mondo to claim unique modified weapons and Grid Dungeon Credits.",
                ),
            ),
        ),

        // 8. Special Ops
        TutorialMessageDef(
            id = "tut_special_ops",
            sectionId = TutorialSectionId.SPECIAL_OPS,
            title = "Special Ops Tactical Dispatches",
            requiredCommandRank = 3,
            panels = listOf(
                TutorialPanel(
                    message = "Special Ops offers six rotating tactical missions with restricted rosters and multi-Zord encounter conditions. Perfect for testing specialized strike teams!",
                    practicalTip = "Higher difficulty Special Ops yield abundant Special Ops crystals and exclusive shard bundles.",
                ),
            ),
        ),

        // 9. Towers and Arena
        TutorialMessageDef(
            id = "tut_towers_arena",
            sectionId = TutorialSectionId.TOWERS_ARENA,
            title = "Battle Towers & PvP Arena",
            requiredCommandRank = 3,
            panels = listOf(
                TutorialPanel(
                    message = "Test your mettle in Battle Towers! Ascend through floors filled with combat modifiers, hidden Zord triggers, and legendary bosses like Serpentera.",
                    practicalTip = "Climb the PvP Arena ladder and weekly solo challenges to earn prestigious medals and top-tier currency rewards.",
                ),
            ),
        ),

        // 10. Morphin Masters
        TutorialMessageDef(
            id = "tut_morphin_masters",
            sectionId = TutorialSectionId.MORPHIN_MASTERS,
            title = "Morphin Master Sanctuaries",
            requiredCommandRank = 5,
            panels = listOf(
                TutorialPanel(
                    message = "Pledge your allegiance to legendary Morphin Masters like Zordon, Gosei, or Master Kaku! Complete 50 permanent challenges per master to earn XP and climb 100 milestone levels.",
                    practicalTip = "Reach milestone levels 25, 55, and 85 to claim 'Mastered' weapons, and level 90 for a unique cosmetic Ability VFX!",
                ),
            ),
        ),

        // 11. Resources and Shops
        TutorialMessageDef(
            id = "tut_resources_shops",
            sectionId = TutorialSectionId.RESOURCES_SHOPS,
            title = "Grid Economy & Shops",
            requiredCommandRank = 1,
            panels = listOf(
                TutorialPanel(
                    message = "Managing your economy is key to victory. Power Coins fund upgrades, Morphin Crystals unlock premium rewards, and Color Crystals fuel elemental attunements.",
                    practicalTip = "Visit the Grid Shops regularly to inspect rotating shard exchanges and material bundles.",
                ),
            ),
        ),
    )

    fun tutorialForSection(sectionId: TutorialSectionId): TutorialMessageDef? =
        tutorials.find { it.sectionId == sectionId }

    fun tutorialForId(id: String): TutorialMessageDef? =
        tutorials.find { it.id == id }
}
