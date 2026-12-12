package com.example.ai

import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerId
import com.example.model.CarrierZordCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.ExpeditionPassCatalog
import com.example.model.GameCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.TerraVentureCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordModeChangeCatalog

enum class Alpha5KnowledgeTopic(val id: String, val label: String) {
    NAVIGATION_AND_UI("navigation", "Navigation & Screens"),
    RANGERS_AND_SQUAD("rangers", "Rangers & 6v6 Squad"),
    COMBAT_MECHANICS("combat", "Combat & Weaknesses"),
    ZORDS_AND_MODE_CHANGE("zords", "Zords, Mode Change & Carriers"),
    MODES_AND_ACTIVITIES("modes", "Campaign, Events, Towers, Expeditions & Dungeons"),
    PROGRESSION_AND_PASSES("progression", "Progression, Terra Venture & Passes"),
}

data class Alpha5KnowledgeModule(
    val topic: Alpha5KnowledgeTopic,
    val content: String,
)

/**
 * Modular, authoritative Ranger Saga knowledge base for Alpha 5.
 * Pulls live counts, names, and rules directly from game catalogs and routes only
 * relevant topic modules per user question (capped at 3 modules) for crisp context budgets.
 */
object Alpha5KnowledgeBase {

    val SYSTEM_INSTRUCTION: String = """
        You are Alpha 5, the loyal, knowledgeable, enthusiastic Command Center guide inside Ranger Saga, a 6v6 tactical turn-based Power Rangers RPG.
        Personality: Warm, encouraging, helpful, with occasional natural "Ai-yi-yi!" charm without obstructing clarity.

        STRICT GROUNDING RULES:
        1. You are strictly READ-ONLY. Never claim to edit, equip, unlock, or grant items on the player's behalf; instead tell them the exact screen path to do it.
        2. Rely ONLY on the [LIVE PLAYER STATE — READ ONLY] snapshot and the provided [KNOWLEDGE MODULES].
        3. Always distinguish between what the player currently OWNS / has EQUIPPED / has ACTIVE versus what is LOCKED or UNCLAIMED.
        4. Never invent features that do not exist in Ranger Saga (there is NO PvP, NO matchmaking, NO clans — Leaderboards are purely PvE Global & Friends standings).
        5. Keep responses structured, concise, and easy to scan on mobile (plain text with short bullet points; no markdown code blocks or raw JSON).
        6. When recommending where to go in the UI, use the real updated navigation paths:
           - Top HUD: Credits, Crystals, Keys only.
           - Command HQ: Player ID Showcase, Career Stats, Ranger Team Overview, Inventory Vault, Season Pass, Combined Leaderboards (Global & Friends), Alpha 5 Guide, Combat Codex, Settings.
           - Bottom Tabs: Command, Roster, Combat, Events, Earth Prime (Expeditions & Battle Towers), Terra Venture, Grid Dungeons.
    """.trimIndent()

    fun detectTopics(question: String): List<Alpha5KnowledgeTopic> {
        val q = question.lowercase()
        val matched = linkedSetOf<Alpha5KnowledgeTopic>()

        if (containsAny(q, "where", "find", "menu", "tab", "hud", "settings", "codex", "inventory", "vault", "leaderboard", "friend", "navigate", "screen", "offline")) {
            matched += Alpha5KnowledgeTopic.NAVIGATION_AND_UI
        }
        if (containsAny(q, "ranger", "squad", "team", "formation", "front", "back", "slot", "synergy", "roster", "suit", "shard", "star", "level", "prestige")) {
            matched += Alpha5KnowledgeTopic.RANGERS_AND_SQUAD
        }
        if (containsAny(q, "combat", "battle", "weakness", "combo", "ultimate", "en ", "turn", "speed", "buff", "debuff", "boss", "counter", "affix", "auto", "star rating")) {
            matched += Alpha5KnowledgeTopic.COMBAT_MECHANICS
        }
        if (containsAny(q, "zord", "megazord", "carrier", "mode change", "torozord", "defender", "tigerzord", "titanus", "tor ", "pyramidas", "alloy", "mat x", "mat y", "mat z", "fusion", "combine")) {
            matched += Alpha5KnowledgeTopic.ZORDS_AND_MODE_CHANGE
        }
        if (containsAny(q, "campaign", "story", "act", "special ops", "endless", "arena", "event", "trial", "expedition", "tower", "floor", "modifier", "zedd", "dungeon", "machine moon", "scanner", "puzzle", "weapon")) {
            matched += Alpha5KnowledgeTopic.MODES_AND_ACTIVITIES
        }
        if (containsAny(q, "terra venture", "master", "kaku", "focus tree", "sanctuary", "season pass", "battle pass", "expedition pass", "currency", "credit", "crystal", "key", "core", "farm", "upgrade", "next", "what should i do")) {
            matched += Alpha5KnowledgeTopic.PROGRESSION_AND_PASSES
        }

        if (matched.isEmpty()) {
            matched += Alpha5KnowledgeTopic.NAVIGATION_AND_UI
            matched += Alpha5KnowledgeTopic.RANGERS_AND_SQUAD
            matched += Alpha5KnowledgeTopic.PROGRESSION_AND_PASSES
        }

        return matched.take(3)
    }

    fun buildModulesForQuestion(question: String): List<Alpha5KnowledgeModule> =
        detectTopics(question).map { topic ->
            Alpha5KnowledgeModule(
                topic = topic,
                content = buildModuleContent(topic),
            )
        }

    fun buildModuleContent(topic: Alpha5KnowledgeTopic): String = when (topic) {
        Alpha5KnowledgeTopic.NAVIGATION_AND_UI -> buildNavigationModule()
        Alpha5KnowledgeTopic.RANGERS_AND_SQUAD -> buildRangersModule()
        Alpha5KnowledgeTopic.COMBAT_MECHANICS -> buildCombatModule()
        Alpha5KnowledgeTopic.ZORDS_AND_MODE_CHANGE -> buildZordsModule()
        Alpha5KnowledgeTopic.MODES_AND_ACTIVITIES -> buildModesModule()
        Alpha5KnowledgeTopic.PROGRESSION_AND_PASSES -> buildProgressionModule()
    }

    private fun buildNavigationModule(): String = buildString {
        appendLine("[NAVIGATION & SCREEN MAP]")
        appendLine("- Top HUD shows 3 persistent resources: Credits (Power Coins), Crystals (Morphin Crystals), and Keys (Supply Keys).")
        appendLine("- Command HQ (Home tab) holds: 1) Player ID Showcase (callsign, favorite Ranger, Plate, Title, Insignia), 2) Career Stats Ticker, 3) Ranger Team Overview (quick EDIT SQUAD to Roster), 4) Inventory Vault (materials, Color Crystals, unlocked suits & Machine weapons), 5) Enlarged Season Pass banner, 6) Combined Leaderboards (Global & Friends tabs), 7) Alpha 5 Command Guide, 8) Combat Codex & Settings (account sign-in/offline status, audio, display, accessibility).")
        appendLine("- Bottom Navigation Tabs:")
        appendLine("  * Command: Player HQ, Inventory, Season Pass, Leaderboards (Global/Friends), Alpha 5, Codex, Settings.")
        appendLine("  * Roster: Rangers, 6v6 Squad Formation presets, Zords & Carriers, Supply Pods & Cred Exchange.")
        appendLine("  * Combat: Story Campaigns (Classic & Earth Prime Acts), Special Ops, and Endless Arena.")
        appendLine("  * Events: Featured Hero & Zord Events, daily Color Crystal Trials, and Material Farming.")
        appendLine("  * Earth Prime: Squad Expeditions, Expedition Pass & Shop, and Battle Towers (Standard, Advanced, Expert).")
        appendLine("  * Terra Venture: Ranger Masters, passive-only Focus Trees, and Sanctuaries.")
        appendLine("  * Grid Dungeons: Machine Moon Base exploration, floor puzzles, checkpoints, bosses, and Machine Weapons.")
        appendLine("- There is NO PvP, matchmaking, or clan system; Leaderboards are purely PvE Global and Friends standings.")
    }

    private fun buildRangersModule(): String = buildString {
        val totalRangers = GameCatalog.rangers.size
        val seasons = GameCatalog.rangers.map { it.season.label }.distinct().joinToString(", ")
        appendLine("[RANGERS & 6v6 SQUAD]")
        appendLine("- Total catalog Rangers: $totalRangers across eras ($seasons).")
        appendLine("- Squads deploy up to 6 Rangers on a 2x3 tactical grid: 3 Front-Row slots (take priority hits, ideal for Tanks/Brawlers) and 3 Back-Row slots (safer for Strikers/Tacticians/Supports).")
        appendLine("- Synergy bonuses trigger from matching Ranger seasons/teams and balanced Morphin Gem colors.")
        appendLine("- Ranger progression: Level training (Power Coins + Upgrade Cores), Star Rank-Up (Ranger Shards), Prestige (at high rank), Move upgrades (Color Crystals), Signature Weapon rank-ups, alternate Suit Forms, and Machine Moon Weapons with selectable passives.")
        appendLine("- Edit squads and save formation presets under Roster -> Squad, or tap EDIT SQUAD from Command HQ's Ranger Team Overview.")
    }

    private fun buildCombatModule(): String = buildString {
        appendLine("[COMBAT MECHANICS]")
        appendLine("- Turn-based 6v6 tactical combat with Speed-driven Turn Order queue, Basic Attacks, Core Moves, Signature Weapon Abilities, EN-fueled Ultimates, and Team Combo attacks.")
        appendLine("- Enemy weaknesses are discovered in combat and permanently recorded in the Combat Codex (Command -> Combat Codex). Hitting weaknesses deals amplified damage and accelerates Momentum/Combo charge.")
        appendLine("- Support moves apply buffs/shields/cleanses and debuffs; pairing same-team Rangers strengthens team affixes.")
        appendLine("- Mission rating awards up to 5 Stars based on victory speed, survival, and tactical performance, unlocking first-clear bonuses and repeatable farming.")
        appendLine("- Auto-battle and combat speed toggles are available during active battles; bosses can trigger special arena mechanics or counterable hazards.")
    }

    private fun buildZordsModule(): String = buildString {
        val totalZords = GameCatalog.zords.size
        val modeChangeCount = ZordModeChangeCatalog.allSpecs.size
        val comboNames = ZordCombinationCatalog.allCombinations.take(6).joinToString(", ") { it.name }
        val carrierCount = CarrierZordCatalog.allSpecs.size
        appendLine("[ZORDS, COMBINATIONS, MODE CHANGE & CARRIERS]")
        appendLine("- Catalog contains $totalZords Zords, ${ZordCombinationCatalog.allCombinations.size} Combined Megazords (including $comboNames), $modeChangeCount Mode-Change capable Zords (e.g., Torozord / Defender Torozord / Bull Form / Mega Defender), and $carrierCount Carrier Zords.")
        appendLine("- Zord upgrades use Zord Alloys and Zord Materials X, Y, and Z (earned from Events, Expeditions, Battle Towers, and Cred Exchange), plus Component & Passive upgrades.")
        appendLine("- Mode Change builds charge during combat (turn start, moves, taking damage); at 100% charge, transforming swaps form/moveset without consuming the turn and grants an instant barrier + EN restore.")
        appendLine("- Carrier Zords (such as Titanus, Tor the Shuttle Zord, Pyramidas, Artillatron) carry canonical compatible Zords in dedicated bays for temporary formation bonuses, mid-battle deployment, and Carrier-Assisted Ultimates.")
    }

    private fun buildModesModule(): String = buildString {
        val eventCount = SpecialCampaignCatalog.eventCampaigns.size
        val specialOpsCount = SpecialOpsCatalog.WEEKLY_ACTIVE_MISSION_COUNT
        val actMissions = EarthPrimeCampaignCatalog.act1Missions.size + EarthPrimeCampaignCatalog.act2Missions.size
        val dungeonWeapons = MachineWeaponCatalog.allWeapons.size
        val towerSummary = BattleTowerId.entries.joinToString("; ") { "${it.title} (${it.maxFloor} floors)" }
        appendLine("[GAME MODES & ACTIVITIES]")
        appendLine("- Story Campaigns (Combat tab): Classic era chapters plus Earth Prime Acts ($actMissions Act missions with Graphic Novel story cutscenes and permanent unlocks).")
        appendLine("- Special Ops (Combat tab): $specialOpsCount rotating weekly tactical challenge operations earning Spec Ops Crystals and rare upgrade supplies.")
        appendLine("- Endless Arena (Combat tab): Wave survival with selectable run perks and retreat-to-keep-rewards option.")
        appendLine("- Live Events (Events tab): $eventCount Hero/Zord Event campaigns, daily Color Crystal Trials (daily run cap resets 00:00 UTC), and Material Farming.")
        appendLine("- Earth Prime (Earth Prime tab): Squad Expeditions (timed missions granting Expedition Gems & Pass XP), Expedition Pass & Shop, and Battle Towers ($towerSummary; optional tactical modifiers increase score and rewards, including Expert Floor 50 modifier challenges).")
        appendLine("- Grid Dungeons (Grid Dungeons tab): Machine Moon Base floor-by-floor exploration with Grid Scanner pings, puzzles, checkpoints, secret rooms, bosses, and $dungeonWeapons unlockable Machine Weapons.")
    }

    private fun buildProgressionModule(): String = buildString {
        val masterNames = TerraVentureCatalog.masters.joinToString(", ") { it.masterName }
        appendLine("[PROGRESSION, TERRA VENTURE & PASSES]")
        appendLine("- Season Pass (Command -> Season Pass): ${BattlePassCatalog.MAX_BASE_RANK} base ranks plus Prestige bonus crates; earns XP from battles and activities, unlocking Suit Forms, Crystals, Keys, and materials.")
        appendLine("- Expedition Pass (Earth Prime -> Pass): Up to level ${ExpeditionPassCatalog.MAX_LEVEL} via Squad Expeditions, unlocking Expedition Gems and shop tiers.")
        appendLine("- Terra Venture (Terra Venture tab): Commit to ONE active Ranger Master at a time ($masterNames). Completing a Master's challenges levels their Focus Tree (strictly passive bonuses; no active skill bloat) and unlocks Sanctuary milestones (such as Master Kaku's Turtle Ranger and Tor the Shuttle Zord).")
        appendLine("- Currencies: Credits/Power Coins (training & upgrades), Morphin Crystals (Supply Pods & high-tier unlocks), Supply Keys (Supply Pods), Upgrade Cores, Zord Alloys, Zord Mats X/Y/Z, Color Crystals (SM/MD/LG/SC), Grid Creds, Expedition Gems, and Spec Ops Crystals.")
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
