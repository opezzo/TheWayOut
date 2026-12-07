package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicAlloy
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

data class ProfileTitleDef(
    val id: String,
    val label: String,
    val unlockHint: String,
    val accentColor: Color,
    val isUnlocked: (ProfileStatsSnapshot) -> Boolean,
)

enum class PlatePatternStyle {
    COMMAND_GRID,
    TYRANNO_FLAME,
    DRAGON_SCALES,
    ASTRO_STARS,
    TEMPLE_SCROLL,
    DELTA_SCANNER,
    SOLARIS_RUNES,
    MORPHIN_CROWN,
    THUNDER_BEETLE,
    MACHINE_MOON_FORGE,
    SUPER_ZEO_PRISM,
    EARTH_PRIME_DRAGON,
    GALAXY_STRATOFORCE,
    PRISMATIC_COLOR_PASS,
    SANCTUARY_MASTERS,
    SHADOW_SIRIUS_BADGE,
    TITANIUM_RESCUE,
}

data class ProfilePlateDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val unlockHint: String,
    val gradientStart: Color,
    val gradientMid: Color,
    val gradientEnd: Color,
    val borderColor: Color,
    val accentColor: Color,
    val pattern: PlatePatternStyle,
    val isUnlocked: (ProfileStatsSnapshot) -> Boolean,
)

enum class InsigniaEmblemStyle {
    LOTUS_SEAL,
    ELTAR_TUBE,
    GUARDIAN_TOTEM,
    ANIMARIUM_CREST,
    LIGHTS_SIREN,
    ORACLE_PRISM,
    MORPHIN_BOLT,
    VALOR_STAR,
    ZORD_WINGS,
    TOWER_CROWN,
    TURBO_WHEEL,
    NINJA_STORM,
    DRAGON_ECLIPSE,
    MACHINE_COG_CROWN,
    SUPER_ZEO_STARS,
    PRIME_DRAGON_CREST,
    STRATOFORCE_WINGS,
    PRISMATIC_CRYSTAL,
    WOLF_MORPHER,
    TITANIUM_VISOR,
    SPD_SHADOW_SIRIUS,
    ZEO_CRYSTAL_MEDALLION,
}

data class ProfileInsigniaDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val sourceLabel: String,
    val unlockHint: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val emblemStyle: InsigniaEmblemStyle,
    val isUnlocked: (ProfileStatsSnapshot) -> Boolean,
)

data class CosmeticFinishDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val unlockHint: String,
    val unlockSourceCategory: String = "Season Pass & Shop",
    val compatibleRangerIds: Set<String> = emptySet(),
    val compatibleZordIds: Set<String> = emptySet(),
    val isUnlockedByStats: ((ProfileStatsSnapshot) -> Boolean)? = null,
) {
    val isUniversalRangerVfx: Boolean
        get() = compatibleRangerIds.isEmpty()

    fun isCompatibleWithRanger(rangerId: String): Boolean =
        compatibleRangerIds.isEmpty() || rangerId in compatibleRangerIds

    val isUniversalZordAura: Boolean
        get() = compatibleZordIds.isEmpty()

    fun isCompatibleWithZord(zordId: String): Boolean =
        compatibleZordIds.isEmpty() || zordId in compatibleZordIds
}

data class ProfileStatsSnapshot(
    val commanderLevel: Int,
    val squadPower: Int,
    val activeZordPower: Int,
    val battlesWon: Int,
    val campaignStars: Int,
    val unlockedRangersCount: Int,
    val totalRangersCount: Int,
    val unlockedZordsCount: Int,
    val totalZordsCount: Int,
    val maxWeaponRank: Int,
    val totalWeaponUpgrades: Int,
    val totalMoveUpgrades: Int,
    val eventRangersUnlocked: Int,
    val hasInSpaceBlue: Boolean,
    val hasNinjor: Boolean,
    val hasPinkMmpr: Boolean = false,
    val totalColorCrystals: Long,
    val highestTowerFloor: Int = 0,
    val towerScore: Long = 0L,
    val unlockedCosmeticIds: Set<String> = emptySet(),
    val hasWindTrio: Boolean = false,
    val hasThunderBrothers: Boolean = false,
    val masterLevels: Map<String, Long> = emptyMap(),
    val completedMasterIds: Set<String> = emptySet(),
    val completedExpeditions: Long = 0L,
    val hasTurboRanger: Boolean = false,
    val machineBossesCleared: Int = 0,
    val hasClearedKingMondo: Boolean = false,
    val unlockedMachineWeaponsCount: Int = 0,
    val hasSuperZeoMegazord: Boolean = false,
    val completedEarthPrimeActsCount: Int = 0,
    val hasAct1Complete: Boolean = false,
    val hasAct2Complete: Boolean = false,
    val galaxyTowerHighestFloor: Int = 0,
    val unlockedSuitFormsCount: Int = 0,
    val completedMastersCount: Int = 0,
    val maxMasterLevel: Int = 0,
    val maxColorPassRank: Int = 0,
    val claimedBattlizerCount: Int = 0,
    val hasJungleWolf: Boolean = false,
    val hasZeoGold: Boolean = false,
    val hasSpdShadow: Boolean = false,
    val hasTitaniumRanger: Boolean = false,
    val hasTurtleRanger: Boolean = false,
    val hasAuric: Boolean = false,
    val gridDungeonChallengeClearsCount: Int = 0,
)

object ProfileCatalog {

    val titles: List<ProfileTitleDef> = listOf(
        ProfileTitleDef(
            id = "title_rookie",
            label = "Grid Initiate",
            unlockHint = "Unlocked by default",
            accentColor = MetallicChrome,
            isUnlocked = { true },
        ),
        ProfileTitleDef(
            id = "title_defender",
            label = "Angel Grove Defender",
            unlockHint = "Win 3 battles in Campaigns, Towers, or Events",
            accentColor = RangerCrimson,
            isUnlocked = { it.battlesWon >= 3 },
        ),
        ProfileTitleDef(
            id = "title_tactician",
            label = "6-Grid Tactician",
            unlockHint = "Earn 12 Campaign Stars",
            accentColor = CyberCyan,
            isUnlocked = { it.campaignStars >= 12 },
        ),
        ProfileTitleDef(
            id = "title_squad_leader",
            label = "Squad Commander",
            unlockHint = "Unlock 6 or more Rangers",
            accentColor = MorphinGold,
            isUnlocked = { it.unlockedRangersCount >= 6 },
        ),
        ProfileTitleDef(
            id = "title_zord_ace",
            label = "Megazord Ace Pilot",
            unlockHint = "Assemble 2 or more Megazords",
            accentColor = DragonEmerald,
            isUnlocked = { it.unlockedZordsCount >= 2 },
        ),
        ProfileTitleDef(
            id = "title_weaponsmith",
            label = "Grid Weaponsmith",
            unlockHint = "Upgrade any Signature Weapon to Rank 3+",
            accentColor = RangerYellow,
            isUnlocked = { it.maxWeaponRank >= 3 },
        ),
        ProfileTitleDef(
            id = "title_move_master",
            label = "Martial Master",
            unlockHint = "Perform 3 or more Move Rank-Ups",
            accentColor = CyberCyan,
            isUnlocked = { it.totalMoveUpgrades >= 3 },
        ),
        ProfileTitleDef(
            id = "title_astro_hero",
            label = "Astro Liberator",
            unlockHint = "Complete the In Space Blue Event Campaign",
            accentColor = RangerBlue,
            isUnlocked = { it.hasInSpaceBlue },
        ),
        ProfileTitleDef(
            id = "title_temple_guardian",
            label = "Temple of Power Ally",
            unlockHint = "Complete the Ninjor Event Campaign",
            accentColor = MorphinGold,
            isUnlocked = { it.hasNinjor },
        ),
        ProfileTitleDef(
            id = "title_ptera_archer",
            label = "Pterodactyl Heart Archer",
            unlockHint = "Complete the MMPR Pink Event Campaign",
            accentColor = Color(0xFFEC4899),
            isUnlocked = { it.hasPinkMmpr },
        ),
        ProfileTitleDef(
            id = "title_tower_challenger",
            label = "Battle Tower Ascendant",
            unlockHint = "Reach Floor 25+ in any Battle Tower",
            accentColor = ShadowViolet,
            isUnlocked = { it.highestTowerFloor >= 25 },
        ),
        ProfileTitleDef(
            id = "title_serpentera_slayer",
            label = "Serpentera Vanquisher",
            unlockHint = "Defeat Expert Tower's Hidden 2nd-Stage Zord Boss",
            accentColor = RangerCrimson,
            isUnlocked = { BattleTowerCatalog.EXPERT_HIDDEN_ZORD_REWARD_COSMETIC in it.unlockedCosmeticIds },
        ),
        ProfileTitleDef(
            id = "title_turbo_accelerator",
            label = "Turbo Accelerator",
            unlockHint = "Reach Lv. 100 on the Expedition Pass",
            accentColor = RangerCrimson,
            isUnlocked = { "title_turbo_accelerator" in it.unlockedCosmeticIds },
        ),
        ProfileTitleDef(
            id = "title_expedition_commander",
            label = "Expedition Commander",
            unlockHint = "Reach Lv. 300 on the Expedition Pass",
            accentColor = CyberCyan,
            isUnlocked = { "title_expedition_commander" in it.unlockedCosmeticIds },
        ),
        ProfileTitleDef(
            id = "title_centurion_prime",
            label = "Centurion Prime",
            unlockHint = "Reach Lv. 500 on the Expedition Pass",
            accentColor = MorphinGold,
            isUnlocked = {
                "title_centurion_prime" in it.unlockedCosmeticIds ||
                    "plate_centurion_prime" in it.unlockedCosmeticIds
            },
        ),
        ProfileTitleDef(
            id = "title_wind_storm",
            label = "Wind Academy Master",
            unlockHint = "Unlock Red Wind, Blue Wind & Yellow Wind Rangers",
            accentColor = Color(0xFF0EA5E9),
            isUnlocked = { it.hasWindTrio },
        ),
        ProfileTitleDef(
            id = "title_thunder_brothers",
            label = "Thunder Academy Vanguard",
            unlockHint = "Unlock both Crimson Thunder & Navy Thunder Rangers",
            accentColor = Color(0xFF991B1B),
            isUnlocked = { it.hasThunderBrothers },
        ),
        ProfileTitleDef(
            id = "title_legend",
            label = "Morphin Grid Legend",
            unlockHint = "Unlock 12+ Rangers & earn 25+ Campaign Stars",
            accentColor = MorphinGold,
            isUnlocked = { it.unlockedRangersCount >= 12 && it.campaignStars >= 25 },
        ),
        // ── TERRA VENTURE MASTERS SANCTUARY LV.20 TITLES ──
        ProfileTitleDef(
            id = "title_disciple_qi",
            label = "Disciple of Qi",
            unlockHint = "Reach Master Kaku Lv. 20 in Terra Venture Sanctuary",
            accentColor = DragonEmerald,
            isUnlocked = {
                "title_disciple_qi" in it.unlockedCosmeticIds ||
                    MasterId.MASTER_KAKU.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.MASTER_KAKU.id] ?: 0L) >= 20L
            },
        ),
        ProfileTitleDef(
            id = "title_eltar_initiate",
            label = "Eltar Initiate",
            unlockHint = "Reach Master Zordon Lv. 20 in Terra Venture Sanctuary",
            accentColor = CyberCyan,
            isUnlocked = {
                "title_eltar_initiate" in it.unlockedCosmeticIds ||
                    MasterId.ZORDON.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.ZORDON.id] ?: it.masterLevels["zordon"] ?: 0L) >= 20L
            },
        ),
        ProfileTitleDef(
            id = "title_earth_defender",
            label = "Earth Defender",
            unlockHint = "Reach Master Gosei Lv. 20 in Terra Venture Sanctuary",
            accentColor = MorphinGold,
            isUnlocked = {
                "title_earth_defender" in it.unlockedCosmeticIds ||
                    MasterId.GOSEI.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.GOSEI.id] ?: it.masterLevels["gosei"] ?: 0L) >= 20L
            },
        ),
        ProfileTitleDef(
            id = "title_animarium_guardian",
            label = "Animarium Guardian",
            unlockHint = "Reach Princess Shayla Lv. 20 in Terra Venture Sanctuary",
            accentColor = Color(0xFF10B981),
            isUnlocked = {
                "title_animarium_guardian" in it.unlockedCosmeticIds ||
                    MasterId.PRINCESS_SHAYLA.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.PRINCESS_SHAYLA.id] ?: it.masterLevels["princess_shayla"] ?: 0L) >= 20L
            },
        ),
        ProfileTitleDef(
            id = "title_lightspeed_specialist",
            label = "Lightspeed Specialist",
            unlockHint = "Reach Captain Mitchell Lv. 20 in Terra Venture Sanctuary",
            accentColor = RangerCrimson,
            isUnlocked = {
                "title_lightspeed_specialist" in it.unlockedCosmeticIds ||
                    MasterId.CAPTAIN_MITCHELL.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.CAPTAIN_MITCHELL.id] ?: it.masterLevels["captain_mitchell"] ?: 0L) >= 20L
            },
        ),
        ProfileTitleDef(
            id = "title_inquiris_seeker",
            label = "Inquiris Seeker",
            unlockHint = "Reach Dimitria Lv. 20 in Terra Venture Sanctuary",
            accentColor = ShadowViolet,
            isUnlocked = {
                "title_inquiris_seeker" in it.unlockedCosmeticIds ||
                    MasterId.DIMITRIA.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.DIMITRIA.id] ?: it.masterLevels["dimitria"] ?: 0L) >= 20L
            },
        ),
        // ── TERRA VENTURE MASTERS SANCTUARY 100% LEGACY CAPSTONE TITLES ──
        ProfileTitleDef(
            id = "legacy_master_kaku",
            label = "Grandmaster of the Morphin Turtle",
            unlockHint = "Achieve 100% Completion with Master Kaku in Terra Venture Sanctuary",
            accentColor = DragonEmerald,
            isUnlocked = {
                "legacy_master_kaku" in it.unlockedCosmeticIds ||
                    MasterId.MASTER_KAKU.id in it.completedMasterIds
            },
        ),
        ProfileTitleDef(
            id = "legacy_zordon",
            label = "Eltar Morphin Sovereign",
            unlockHint = "Achieve 100% Completion with Master Zordon in Terra Venture Sanctuary",
            accentColor = CyberCyan,
            isUnlocked = {
                "legacy_zordon" in it.unlockedCosmeticIds ||
                    MasterId.ZORDON.id in it.completedMasterIds
            },
        ),
        ProfileTitleDef(
            id = "legacy_gosei",
            label = "Earth Guardian Sovereign",
            unlockHint = "Achieve 100% Completion with Master Gosei in Terra Venture Sanctuary",
            accentColor = MorphinGold,
            isUnlocked = {
                "legacy_gosei" in it.unlockedCosmeticIds ||
                    MasterId.GOSEI.id in it.completedMasterIds
            },
        ),
        ProfileTitleDef(
            id = "legacy_shayla",
            label = "Animarium Wild Sovereign",
            unlockHint = "Achieve 100% Completion with Princess Shayla in Terra Venture Sanctuary",
            accentColor = Color(0xFF10B981),
            isUnlocked = {
                "legacy_shayla" in it.unlockedCosmeticIds ||
                    MasterId.PRINCESS_SHAYLA.id in it.completedMasterIds
            },
        ),
        ProfileTitleDef(
            id = "legacy_mitchell",
            label = "Mariner Bay Rescue Commander",
            unlockHint = "Achieve 100% Completion with Captain Mitchell in Terra Venture Sanctuary",
            accentColor = RangerCrimson,
            isUnlocked = {
                "legacy_mitchell" in it.unlockedCosmeticIds ||
                    MasterId.CAPTAIN_MITCHELL.id in it.completedMasterIds
            },
        ),
        ProfileTitleDef(
            id = "legacy_dimitria",
            label = "Oracle of Inquiris Sovereign",
            unlockHint = "Achieve 100% Completion with Dimitria in Terra Venture Sanctuary",
            accentColor = ShadowViolet,
            isUnlocked = {
                "legacy_dimitria" in it.unlockedCosmeticIds ||
                    MasterId.DIMITRIA.id in it.completedMasterIds
            },
        ),
        // ── MACHINE MOON BASE, EARTH PRIME, TOWERS & COLOR PASSES TITLES ──
        ProfileTitleDef(
            id = "title_moon_base_conqueror",
            label = "Moon Base Conqueror",
            unlockHint = "Defeat King Mondo inside the Machine Moon Base Vault",
            accentColor = MorphinGold,
            isUnlocked = { it.hasClearedKingMondo },
        ),
        ProfileTitleDef(
            id = "title_machine_forgemaster",
            label = "Machine Forgemaster",
            unlockHint = "Unlock 2+ Machine Empire Alternate Weapons",
            accentColor = Color(0xFFF59E0B),
            isUnlocked = { it.unlockedMachineWeaponsCount >= 2 },
        ),
        ProfileTitleDef(
            id = "title_super_zeo_sovereign",
            label = "Super Zeo Sovereign",
            unlockHint = "Assemble the Super Zeo Megazord",
            accentColor = RangerCrimson,
            isUnlocked = { it.hasSuperZeoMegazord },
        ),
        ProfileTitleDef(
            id = GridDungeonChallengeCatalog.TITLE_LUNAR_BREAKER,
            label = "Lunar Challenge Breaker",
            unlockHint = "Complete a Grid Dungeon Challenge Mode encounter (15,000+ PR)",
            accentColor = Color(0xFFFF6B35),
            isUnlocked = {
                GridDungeonChallengeCatalog.TITLE_LUNAR_BREAKER in it.unlockedCosmeticIds ||
                    it.gridDungeonChallengeClearsCount >= 1
            },
        ),
        ProfileTitleDef(
            id = GridDungeonChallengeCatalog.TITLE_MACHINE_SOVEREIGN,
            label = "Machine Moon Sovereign",
            unlockHint = "Conquer Machine Moon Base Challenge Mode with 3 Active Modifiers",
            accentColor = MorphinGold,
            isUnlocked = {
                GridDungeonChallengeCatalog.TITLE_MACHINE_SOVEREIGN in it.unlockedCosmeticIds
            },
        ),
        ProfileTitleDef(
            id = "title_dragon_earth_prime",
            label = "Earth Prime Vanguard",
            unlockHint = "Complete Earth Prime Campaign Act I",
            accentColor = RangerCrimson,
            isUnlocked = { it.hasAct1Complete },
        ),
        ProfileTitleDef(
            id = "title_phoenix_stratoforce",
            label = "Galactic Orion Ace",
            unlockHint = "Complete Earth Prime Campaign Act II",
            accentColor = DragonEmerald,
            isUnlocked = { it.hasAct2Complete },
        ),
        ProfileTitleDef(
            id = "title_stratoforce_ace",
            label = "Stratoforce Ascendant",
            unlockHint = "Reach Floor 25+ in Tower 4: Galaxy Stratoforce Spire",
            accentColor = CyberCyan,
            isUnlocked = { it.galaxyTowerHighestFloor >= 25 },
        ),
        ProfileTitleDef(
            id = "title_phantom_wolf",
            label = "Pai Zhuq Wolf Master",
            unlockHint = "Unlock the Jungle Fury Wolf Ranger",
            accentColor = ShadowViolet,
            isUnlocked = { it.hasJungleWolf },
        ),
        ProfileTitleDef(
            id = "title_zeo_gold_sovereign",
            label = "Triforian Gold Sovereign",
            unlockHint = "Unlock the Gold Zeo Ranger",
            accentColor = MorphinGold,
            isUnlocked = { it.hasZeoGold },
        ),
        ProfileTitleDef(
            id = "title_shadow_sirius",
            label = "Sirius Shadow Commander",
            unlockHint = "Unlock the S.P.D. Shadow Ranger",
            accentColor = CyberCyan,
            isUnlocked = { it.hasSpdShadow },
        ),
        ProfileTitleDef(
            id = "title_titanium_rescue",
            label = "Titanium Rescue Ace",
            unlockHint = "Unlock the Lightspeed Titanium Ranger",
            accentColor = MetallicChrome,
            isUnlocked = { it.hasTitaniumRanger },
        ),
        ProfileTitleDef(
            id = "title_tectonic_fortress",
            label = "Turtle Tectonic Warden",
            unlockHint = "Unlock Original Turtle Ranger",
            accentColor = DragonEmerald,
            isUnlocked = { it.hasTurtleRanger },
        ),
        ProfileTitleDef(
            id = "title_ancient_auric",
            label = "Keystone Conqueror",
            unlockHint = "Unlock Auric the Conqueror",
            accentColor = MorphinGold,
            isUnlocked = { it.hasAuric },
        ),
        ProfileTitleDef(
            id = "title_prismatic_vanguard",
            label = "Prismatic Crystal Vanguard",
            unlockHint = "Reach Rank 50+ in any Color-Themed Season Pass",
            accentColor = CyberCyan,
            isUnlocked = { it.maxColorPassRank >= 50 },
        ),
        ProfileTitleDef(
            id = "title_armor_vault_sovereign",
            label = "Sovereign Armor Bearer",
            unlockHint = "Claim a Rank 200 Color Season Pass Sovereign Armor selection",
            accentColor = MorphinGold,
            isUnlocked = { it.claimedBattlizerCount >= 1 },
        ),
    )

    val plates: List<ProfilePlateDef> = listOf(
        ProfilePlateDef(
            id = "plate_command_steel",
            name = "Command Center Steel",
            subtitle = "Standard brushed alloy command banner",
            unlockHint = "Unlocked by default",
            gradientStart = ObsidianVoid,
            gradientMid = MetallicGunmetal,
            gradientEnd = MetallicAlloy,
            borderColor = MetallicChrome,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.COMMAND_GRID,
            isUnlocked = { true },
        ),
        ProfilePlateDef(
            id = "plate_tyranno_flame",
            name = "Tyranno Flame Crest",
            subtitle = "Forged crimson plate with golden lightning trim",
            unlockHint = "Win 3 battles or earn 6 Campaign Stars",
            gradientStart = Color(0xFF2B070B),
            gradientMid = Color(0xFF6B0F1A),
            gradientEnd = Color(0xFF1F0A0D),
            borderColor = RangerCrimson,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.TYRANNO_FLAME,
            isUnlocked = { it.battlesWon >= 3 || it.campaignStars >= 6 },
        ),
        ProfilePlateDef(
            id = "plate_dragon_emerald",
            name = "Dragon Shield Plate",
            subtitle = "Emerald & gold armored plate honoring the Green Dragon",
            unlockHint = "Win 8 battles or reach 1500+ Squad Power",
            gradientStart = Color(0xFF062319),
            gradientMid = Color(0xFF0E4D36),
            gradientEnd = Color(0xFF081B15),
            borderColor = DragonEmerald,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.DRAGON_SCALES,
            isUnlocked = { it.battlesWon >= 8 || it.squadPower >= 1500 },
        ),
        ProfilePlateDef(
            id = "plate_astro_nebula",
            name = "Astro Megaship Nebula",
            subtitle = "Deep-space cobalt banner from the In Space Event",
            unlockHint = "Complete the In Space Blue Event Campaign",
            gradientStart = Color(0xFF050B24),
            gradientMid = Color(0xFF0D2E6E),
            gradientEnd = Color(0xFF08122E),
            borderColor = CyberCyan,
            accentColor = RangerBlue,
            pattern = PlatePatternStyle.ASTRO_STARS,
            isUnlocked = { it.hasInSpaceBlue },
        ),
        ProfilePlateDef(
            id = "plate_ninjor_temple",
            name = "Temple of Power Scroll",
            subtitle = "Ancient crimson-cobalt shinobi plate from the Ninjor Event",
            unlockHint = "Complete the Ninjor Event Campaign",
            gradientStart = Color(0xFF0B1C42),
            gradientMid = Color(0xFF4A1324),
            gradientEnd = Color(0xFF0A142C),
            borderColor = MorphinGold,
            accentColor = CyberCyan,
            pattern = PlatePatternStyle.TEMPLE_SCROLL,
            isUnlocked = { it.hasNinjor },
        ),
        ProfilePlateDef(
            id = "plate_pink_ptera",
            name = "Pterodactyl Power Bow Crest",
            subtitle = "Radiant rose-pink & white diamond banner from the MMPR Pink Event",
            unlockHint = "Complete the MMPR Pink Event Campaign",
            gradientStart = Color(0xFF2E071B),
            gradientMid = Color(0xFF831843),
            gradientEnd = Color(0xFF1F0916),
            borderColor = Color(0xFFEC4899),
            accentColor = Color.White,
            pattern = PlatePatternStyle.COMMAND_GRID,
            isUnlocked = { it.hasPinkMmpr },
        ),
        ProfilePlateDef(
            id = "plate_delta_grid",
            name = "S.P.D. Judgment Plate",
            subtitle = "High-tech cyan scanner badge for veteran commanders",
            unlockHint = "Unlock 6+ Rangers",
            gradientStart = Color(0xFF071626),
            gradientMid = Color(0xFF12375A),
            gradientEnd = Color(0xFF08111D),
            borderColor = CyberCyan,
            accentColor = Color(0xFF80DEEA),
            pattern = PlatePatternStyle.DELTA_SCANNER,
            isUnlocked = { it.unlockedRangersCount >= 6 },
        ),
        ProfilePlateDef(
            id = "plate_solaris_dawn",
            name = "Solaris Forge Plate",
            subtitle = "Arcane twilight violet & gold weaponsmith banner",
            unlockHint = "Upgrade any Signature Weapon to Rank 3+ or unlock 3+ Zords",
            gradientStart = Color(0xFF1D0C33),
            gradientMid = Color(0xFF431D6E),
            gradientEnd = Color(0xFF24160A),
            borderColor = MorphinGold,
            accentColor = ShadowViolet,
            pattern = PlatePatternStyle.SOLARIS_RUNES,
            isUnlocked = { it.maxWeaponRank >= 3 || it.unlockedZordsCount >= 3 },
        ),
        ProfilePlateDef(
            id = "plate_grid_hologram",
            name = "Grid Hologram Plate",
            subtitle = "Cred Shop exclusive animated cyan-gold command frame",
            unlockHint = "Purchase in Season Pass Cred Shop (55 Creds)",
            gradientStart = Color(0xFF071A26),
            gradientMid = Color(0xFF0E455C),
            gradientEnd = Color(0xFF121824),
            borderColor = CyberCyan,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.DELTA_SCANNER,
            isUnlocked = { "plate_grid_hologram" in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_grid_pass_50",
            name = "Morphin Centurion Crest",
            subtitle = "Earned at Rank 50 of the Morphin Wave Season Pass",
            unlockHint = "Reach Rank 50 in Morphin Wave Season Pass",
            gradientStart = Color(0xFF1A1432),
            gradientMid = Color(0xFF43297A),
            gradientEnd = Color(0xFF120C22),
            borderColor = ShadowViolet,
            accentColor = CyberCyan,
            pattern = PlatePatternStyle.SOLARIS_RUNES,
            isUnlocked = { "plate_grid_pass_50" in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_serpentera_eclipse",
            name = "Serpentera Eclipse Plate",
            subtitle = "Mythic trophy for defeating Expert Floor 50 Hidden Zord Boss",
            unlockHint = "Clear Expert Floor 50 Hidden 2nd-Stage Zord Boss with 3 Modifiers",
            gradientStart = Color(0xFF28050A),
            gradientMid = Color(0xFF6B0B1B),
            gradientEnd = Color(0xFF160409),
            borderColor = RangerCrimson,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.DRAGON_SCALES,
            isUnlocked = { BattleTowerCatalog.EXPERT_HIDDEN_ZORD_REWARD_COSMETIC in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_morphin_wave_200",
            name = "Season Wave 200 Crown",
            subtitle = "Capstone banner for reaching Rank 200 on Morphin Wave Pass",
            unlockHint = "Claim Rank 200 on Morphin Wave Season Pass",
            gradientStart = Color(0xFF291D04),
            gradientMid = Color(0xFF7A5912),
            gradientEnd = Color(0xFF1B1406),
            borderColor = MorphinGold,
            accentColor = CyberCyan,
            pattern = PlatePatternStyle.MORPHIN_CROWN,
            isUnlocked = { "plate_morphin_wave_200" in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_turbo_tachometer",
            name = "Turbo Tachometer Crest",
            subtitle = "Crimson-gold speedometer emblem from Expedition Pass Lv. 200",
            unlockHint = "Claim Lv. 200 on the Expedition Pass",
            gradientStart = Color(0xFF28070B),
            gradientMid = Color(0xFF7F1D1D),
            gradientEnd = Color(0xFF141821),
            borderColor = RangerCrimson,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.COMMAND_GRID,
            isUnlocked = { "plate_turbo_tachometer" in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_shift_into_turbo",
            name = "Shift Into Turbo Plaque",
            subtitle = "High-velocity checkered grid banner from Expedition Pass Lv. 400",
            unlockHint = "Claim Lv. 400 on the Expedition Pass",
            gradientStart = Color(0xFF071B2C),
            gradientMid = Color(0xFF1D4ED8),
            gradientEnd = Color(0xFF2B0A12),
            borderColor = CyberCyan,
            accentColor = RangerYellow,
            pattern = PlatePatternStyle.DELTA_SCANNER,
            isUnlocked = { "plate_shift_into_turbo" in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_centurion_prime",
            name = "Centurion Prime Badge",
            subtitle = "Capstone peacekeeping banner from Expedition Pass Lv. 500",
            unlockHint = "Claim Lv. 500 on the Expedition Pass",
            gradientStart = Color(0xFF061630),
            gradientMid = Color(0xFF0E4DA4),
            gradientEnd = Color(0xFF2B2105),
            borderColor = MorphinGold,
            accentColor = CyberCyan,
            pattern = PlatePatternStyle.MORPHIN_CROWN,
            isUnlocked = { "plate_centurion_prime" in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_thunder_beetle",
            name = "Thunder Academy Beetle Crest",
            subtitle = "Crimson & Navy voltage plate forged for the Thunder Brothers",
            unlockHint = "Unlock both Crimson Thunder & Navy Thunder Rangers",
            gradientStart = Color(0xFF2B070B),
            gradientMid = Color(0xFF5A1228),
            gradientEnd = Color(0xFF0A1D4D),
            borderColor = Color(0xFF991B1B),
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.THUNDER_BEETLE,
            isUnlocked = { it.hasThunderBrothers },
        ),
        ProfilePlateDef(
            id = "plate_morphin_gold",
            name = "Master Morphin Crown",
            subtitle = "Prestige gold-forged emblem for master commanders",
            unlockHint = "Earn 24+ Campaign Stars",
            gradientStart = Color(0xFF291D04),
            gradientMid = Color(0xFF6B4F0E),
            gradientEnd = Color(0xFF1B1406),
            borderColor = MorphinGold,
            accentColor = RangerYellow,
            pattern = PlatePatternStyle.MORPHIN_CROWN,
            isUnlocked = { it.campaignStars >= 24 },
        ),
        // ── MACHINE MOON BASE, EARTH PRIME, TOWER 4, SANCTUARY & COLOR PASS PLATES ──
        ProfilePlateDef(
            id = "plate_machine_moon_forge",
            name = "Machine Moon Forge",
            subtitle = "Clockwork lunar alloy plate forged from King Mondo's Vault",
            unlockHint = "Clear 2+ Machine Moon Base bosses or unlock a Machine Weapon",
            gradientStart = Color(0xFF1F1607),
            gradientMid = Color(0xFF573B0B),
            gradientEnd = Color(0xFF171311),
            borderColor = MorphinGold,
            accentColor = Color(0xFFF59E0B),
            pattern = PlatePatternStyle.MACHINE_MOON_FORGE,
            isUnlocked = { it.machineBossesCleared >= 2 || it.unlockedMachineWeaponsCount >= 1 },
        ),
        ProfilePlateDef(
            id = GridDungeonChallengeCatalog.PLATE_LUNAR_OBSIDIAN,
            name = "Lunar Obsidian Challenge Plate",
            subtitle = "Burnished obsidian-brass nameplate earned in Grid Dungeon Challenge Mode",
            unlockHint = "Complete Machine Moon Base Challenge Mode with 1+ Modifier",
            gradientStart = Color(0xFF0E0B14),
            gradientMid = Color(0xFF4C1D24),
            gradientEnd = Color(0xFF1A120A),
            borderColor = Color(0xFFFF6B35),
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.MACHINE_MOON_FORGE,
            isUnlocked = {
                GridDungeonChallengeCatalog.PLATE_LUNAR_OBSIDIAN in it.unlockedCosmeticIds ||
                    it.gridDungeonChallengeClearsCount >= 1
            },
        ),
        ProfilePlateDef(
            id = GridDungeonChallengeCatalog.PLATE_MONDO_BREAKER,
            name = "Mondo Breaker Apex Plate",
            subtitle = "Radiant lunar-forge sovereign banner for 3-Modifier Challenge conquerors",
            unlockHint = "Clear Machine Moon Base Challenge Mode with 3 Active Modifiers",
            gradientStart = Color(0xFF1A080C),
            gradientMid = Color(0xFF7C2D12),
            gradientEnd = Color(0xFF291D04),
            borderColor = MorphinGold,
            accentColor = Color(0xFFFF6B35),
            pattern = PlatePatternStyle.MORPHIN_CROWN,
            isUnlocked = { GridDungeonChallengeCatalog.PLATE_MONDO_BREAKER in it.unlockedCosmeticIds },
        ),
        ProfilePlateDef(
            id = "plate_super_zeo_prism",
            name = "Super Zeo Five-Gem Plate",
            subtitle = "Geometric crimson-gold crest honoring the Super Zeo Megazord",
            unlockHint = "Assemble the Super Zeo Megazord or defeat King Mondo",
            gradientStart = Color(0xFF2B070B),
            gradientMid = Color(0xFF7F1D1D),
            gradientEnd = Color(0xFF221606),
            borderColor = MorphinGold,
            accentColor = CyberCyan,
            pattern = PlatePatternStyle.SUPER_ZEO_PRISM,
            isUnlocked = { it.hasSuperZeoMegazord || it.hasClearedKingMondo },
        ),
        ProfilePlateDef(
            id = "plate_earth_prime_dragon",
            name = "Earth Prime Thunder Dragon",
            subtitle = "Imperial crimson-gold banner of the Earth Prime Act I Vanguard",
            unlockHint = "Complete Earth Prime Campaign Act I",
            gradientStart = Color(0xFF2C0808),
            gradientMid = Color(0xFF881337),
            gradientEnd = Color(0xFF1C1306),
            borderColor = RangerCrimson,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.EARTH_PRIME_DRAGON,
            isUnlocked = { it.hasAct1Complete },
        ),
        ProfilePlateDef(
            id = "plate_galaxy_stratoforce",
            name = "Galaxy Stratoforce Horizon",
            subtitle = "Stratospheric cyan-emerald banner from Tower 4 & Act II",
            unlockHint = "Complete Earth Prime Act II or reach Tower 4 Floor 15+",
            gradientStart = Color(0xFF041D2E),
            gradientMid = Color(0xFF0C4A6E),
            gradientEnd = Color(0xFF062C22),
            borderColor = CyberCyan,
            accentColor = DragonEmerald,
            pattern = PlatePatternStyle.GALAXY_STRATOFORCE,
            isUnlocked = { it.hasAct2Complete || it.galaxyTowerHighestFloor >= 15 },
        ),
        ProfilePlateDef(
            id = "plate_prismatic_color_pass",
            name = "Prismatic Crystal Prism",
            subtitle = "Refracted six-crystal aurora crest from the Color Season Passes",
            unlockHint = "Reach Rank 25+ in any Color Season Pass",
            gradientStart = Color(0xFF180C32),
            gradientMid = Color(0xFF2A1959),
            gradientEnd = Color(0xFF0B253A),
            borderColor = CyberCyan,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.PRISMATIC_COLOR_PASS,
            isUnlocked = { it.maxColorPassRank >= 25 || it.claimedBattlizerCount >= 1 },
        ),
        ProfilePlateDef(
            id = "plate_sanctuary_masters",
            name = "Terra Venture Sanctuary",
            subtitle = "Gilded command pillar honoring the six Terra Venture Masters",
            unlockHint = "Reach Master Lv. 20+ with any Terra Venture Master",
            gradientStart = Color(0xFF0A241E),
            gradientMid = Color(0xFF134E4A),
            gradientEnd = Color(0xFF1C1917),
            borderColor = DragonEmerald,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.SANCTUARY_MASTERS,
            isUnlocked = { it.maxMasterLevel >= 20 || it.completedMastersCount >= 1 },
        ),
        ProfilePlateDef(
            id = "plate_shadow_sirius",
            name = "S.P.D. Shadow Sirius",
            subtitle = "Midnight cobalt commander banner honoring Anubis Cruger",
            unlockHint = "Unlock S.P.D. Shadow Ranger",
            gradientStart = Color(0xFF060C1D),
            gradientMid = Color(0xFF172554),
            gradientEnd = Color(0xFF0F172A),
            borderColor = CyberCyan,
            accentColor = MetallicChrome,
            pattern = PlatePatternStyle.SHADOW_SIRIUS_BADGE,
            isUnlocked = { it.hasSpdShadow },
        ),
        ProfilePlateDef(
            id = "plate_titanium_rescue",
            name = "Mariner Bay Titanium",
            subtitle = "Reinforced silver-gold Lightspeed rescue armor banner",
            unlockHint = "Unlock Lightspeed Titanium Ranger",
            gradientStart = Color(0xFF1E293B),
            gradientMid = Color(0xFF475569),
            gradientEnd = Color(0xFF261215),
            borderColor = MetallicChrome,
            accentColor = MorphinGold,
            pattern = PlatePatternStyle.TITANIUM_RESCUE,
            isUnlocked = { it.hasTitaniumRanger },
        ),
    )

    const val DEFAULT_ABILITY_VFX_ID: String = "vfx_standard_grid"
    const val DEFAULT_ZORD_AURA_ID: String = "vfx_zord_standard_grid"

    val cosmeticFinishes: List<CosmeticFinishDef> = listOf(
        CosmeticFinishDef(
            id = DEFAULT_ZORD_AURA_ID,
            name = "Standard Issue Morphin Grid Resonance",
            subtitle = "Classic 90s arcade Morphin Grid colossal energy pulse and balanced cyan-gold aura rings",
            category = "ZORD_AURA",
            accentColor = MorphinGold,
            secondaryColor = CyberCyan,
            unlockHint = "Standard Issue for all assembled Zords & Megazords",
            unlockSourceCategory = "Standard Issue",
            isUnlockedByStats = { true },
        ),
        CosmeticFinishDef(
            id = "zord_skin_obsidian_gold",
            name = "Obsidian-Gold Colossal Pulse",
            subtitle = "Deep matte obsidian core with radiant Morphin gold crown coronas and heavy mecha shockrings",
            category = "ZORD_AURA",
            accentColor = MorphinGold,
            secondaryColor = Color(0xFF1E293B),
            unlockHint = "Cred Shop (70 Creds) or Zord Loadout Requisition",
            unlockSourceCategory = "Cred Shop & Challenges",
            isUnlockedByStats = { "zord_skin_obsidian_gold" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "zord_skin_prism_overdrive",
            name = "Prismatic Overdrive Mecha Aura",
            subtitle = "Refractive emerald-cyan Morphin Grid lattice and high-voltage prismatic energy discharge",
            category = "ZORD_AURA",
            accentColor = CyberCyan,
            secondaryColor = DragonEmerald,
            unlockHint = "Morphin Wave Pass Rank 150",
            unlockSourceCategory = "Season Pass",
            isUnlockedByStats = { it.maxColorPassRank >= 150 || "zord_skin_prism_overdrive" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_zord_serpentera_eclipse",
            name = "Serpentera Eclipse Dragon Aura",
            subtitle = "Dark crimson-gold sovereign dragon aura forged atop Lord Zedd's Citadel",
            category = "ZORD_AURA",
            accentColor = RangerCrimson,
            secondaryColor = MorphinGold,
            unlockHint = "Battle Tower: Defeat Expert Tower Floor 50 Hidden Boss",
            unlockSourceCategory = "Battle Tower Milestone",
            compatibleZordIds = setOf("zord_serpentera"),
            isUnlockedByStats = { BattleTowerCatalog.EXPERT_HIDDEN_ZORD_REWARD_COSMETIC in it.unlockedCosmeticIds || "plate_serpentera_eclipse" in it.unlockedCosmeticIds || "vfx_zord_serpentera_eclipse" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_zord_moon_forge_overdrive",
            name = "Lunar Forge Overdrive Zord Aura",
            subtitle = "Clockwork solar-brass cog discharge and radiant molten alloy ground shockrings",
            category = "ZORD_AURA",
            accentColor = Color(0xFFFF6B35),
            secondaryColor = MorphinGold,
            unlockHint = "Grid Dungeon: Clear Machine Moon Base Challenge Mode with 2+ Modifiers",
            unlockSourceCategory = "Grid Dungeon Challenge",
            isUnlockedByStats = { GridDungeonChallengeCatalog.VFX_MMB_CHALLENGE_AURA in it.unlockedCosmeticIds || "vfx_zord_moon_forge_overdrive" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_zord_solar_supernova",
            name = "Solaris Titan Nova Wings",
            subtitle = "Ancient mystic sun-rune corona and incandescent golden solar flare wings",
            category = "ZORD_AURA",
            accentColor = MorphinGold,
            secondaryColor = RangerYellow,
            unlockHint = "Zord Bay: Assemble 3+ Zords or Megazords",
            unlockSourceCategory = "Zord Bay Milestones",
            isUnlockedByStats = { it.unlockedZordsCount >= 3 || "vfx_zord_solar_supernova" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_zord_delta_patrol_siren",
            name = "Delta Command High-Voltage Siren",
            subtitle = "Aquabase cyan-crimson tactical patrol beacon waves and sonic vector shockwaves",
            category = "ZORD_AURA",
            accentColor = CyberCyan,
            secondaryColor = RangerCrimson,
            unlockHint = "Zord Bay: Assemble 4+ Zords or Megazords",
            unlockSourceCategory = "Zord Bay Milestones",
            isUnlockedByStats = { it.unlockedZordsCount >= 4 || "vfx_zord_delta_patrol_siren" in it.unlockedCosmeticIds },
        ),
        // ── ABILITY & RANGER VISUAL EFFECTS (VFX) ──
        CosmeticFinishDef(
            id = DEFAULT_ABILITY_VFX_ID,
            name = "Standard Morphin Grid Sparks",
            subtitle = "Classic 90s arcade Morphin Grid impact sparks and clean weapon trails",
            category = "ABILITY_VFX",
            accentColor = MorphinGold,
            secondaryColor = CyberCyan,
            unlockHint = "Unlocked by Default for all Rangers",
            unlockSourceCategory = "Standard Issue",
            isUnlockedByStats = { true },
        ),
        CosmeticFinishDef(
            id = "vfx_prismatic_surge",
            name = "Prismatic Surge Ability VFX",
            subtitle = "Chromatic energy arcs on Ranger strikes and Finishers",
            category = "ABILITY_VFX",
            accentColor = CyberCyan,
            secondaryColor = MorphinGold,
            unlockHint = "Cred Shop (65 Creds) or Reach Rank 50 on any Color Season Pass",
            unlockSourceCategory = "Season Pass & Cred Shop",
            isUnlockedByStats = { it.maxColorPassRank >= 50 || "vfx_prismatic_surge" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_crimson_dragon_flame",
            name = "Crimson Dragon Flame VFX",
            subtitle = "Ember vortex sparks and dragon fire arcs along combo slashes",
            category = "ABILITY_VFX",
            accentColor = RangerCrimson,
            secondaryColor = MorphinGold,
            unlockHint = "Morphin Wave General Pass Rank 100 or Earth Prime Act I Completion",
            unlockSourceCategory = "Season Pass & Campaign",
            isUnlockedByStats = { it.hasAct1Complete || "vfx_crimson_dragon_flame" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_zeo_subcrystal_burst",
            name = "Zeo Sub-Crystal Prism Burst",
            subtitle = "Geometric gold-crimson Zeo crystal refractions on weapon impacts",
            category = "ABILITY_VFX",
            accentColor = MorphinGold,
            secondaryColor = RangerCrimson,
            unlockHint = "Grid Dungeons: Defeat 1+ Machine Moon Base Boss",
            unlockSourceCategory = "Grid Dungeons",
            isUnlockedByStats = { it.machineBossesCleared >= 1 || "vfx_zeo_subcrystal_burst" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_machine_gear_sparks",
            name = "Machine Empire Gear-Spark Overdrive",
            subtitle = "Gilded clockwork lightning and molten alloy sparks from the Moon Forge",
            category = "ABILITY_VFX",
            accentColor = Color(0xFFF59E0B),
            secondaryColor = MetallicChrome,
            unlockHint = "Grid Dungeons: Defeat King Mondo in Machine Moon Base Assault",
            unlockSourceCategory = "Grid Dungeons",
            isUnlockedByStats = { it.hasClearedKingMondo || "vfx_machine_gear_sparks" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_dark_fortress_eclipse",
            name = "Dark Fortress Cyber-Eclipse",
            subtitle = "Neon violet-cyan digital slash matrices from Astronema's Dark Fortress",
            category = "ABILITY_VFX",
            accentColor = ShadowViolet,
            secondaryColor = CyberCyan,
            unlockHint = "Grid Dungeons: Unlock 2+ Machine Empire Alternate Weapons or clear 2+ Dungeon Bosses",
            unlockSourceCategory = "Grid Dungeons",
            isUnlockedByStats = { it.unlockedMachineWeaponsCount >= 2 || it.machineBossesCleared >= 2 || "vfx_dark_fortress_eclipse" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_emerald_samurai_cyclone",
            name = "Samurai Cyclone Wind Slash",
            subtitle = "Razor emerald wind-scroll ribbons and golden shuriken afterimages",
            category = "ABILITY_VFX",
            accentColor = DragonEmerald,
            secondaryColor = MorphinGold,
            unlockHint = "Special Ops: Complete any Special Ops Mission or unlock Green Samurai Ranger",
            unlockSourceCategory = "Special Ops",
            compatibleRangerIds = setOf("ninja_green", "ninja_red", "ninja_blue", "ninja_yellow", "ninja_crimson", "ninja_navy", "mmpr_green", "spd_green", "mystic_green", "lost_galaxy_green", "turbo_green"),
            isUnlockedByStats = { it.battlesWon >= 5 || "vfx_emerald_samurai_cyclone" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_spec_ops_nightfall_flare",
            name = "Special Ops Nightfall Plasma",
            subtitle = "High-voltage tactical cyan-violet plasma tracers forged in Special Ops Arenas",
            category = "ABILITY_VFX",
            accentColor = CyberCyan,
            secondaryColor = ShadowViolet,
            unlockHint = "Special Ops: Win 10+ total battles or purchase in Special Ops / Cred Exchange",
            unlockSourceCategory = "Special Ops & Arena",
            isUnlockedByStats = { it.battlesWon >= 10 || "vfx_spec_ops_nightfall_flare" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_apex_crimson_overdrive",
            name = "Apex Arena Solo Overdrive",
            subtitle = "Focused crimson-gold champion aura burst for solo duelist strikes",
            category = "ABILITY_VFX",
            accentColor = RangerCrimson,
            secondaryColor = Color.White,
            unlockHint = "Special Ops Apex Arena & Challenges: Reach Squad Power 1,800+ or 15+ Battles Won",
            unlockSourceCategory = "Special Ops Apex Arena",
            isUnlockedByStats = { it.squadPower >= 1800 || it.battlesWon >= 15 || "vfx_apex_crimson_overdrive" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_wolf_violet_spirit",
            name = "Pai Zhuq Violet Wolf Spirit",
            subtitle = "Crescent violet animal-spirit slashes from the Standard Battle Tower",
            category = "ABILITY_VFX",
            accentColor = ShadowViolet,
            secondaryColor = Color(0xFFE9D5FF),
            unlockHint = "Battle Towers: Reach Floor 10+ in any Battle Tower or unlock Jungle Fury Wolf Ranger",
            unlockSourceCategory = "Battle Towers & Tower Pass",
            isUnlockedByStats = { it.highestTowerFloor >= 10 || it.hasJungleWolf || "vfx_wolf_violet_spirit" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_triforian_golden_halos",
            name = "Triforian Golden Power Halos",
            subtitle = "Radiant triple-ringed pyramid lightning from the Advanced Battle Tower",
            category = "ABILITY_VFX",
            accentColor = MorphinGold,
            secondaryColor = Color.White,
            unlockHint = "Battle Towers: Reach Floor 25+ in any Battle Tower or unlock Zeo Gold Ranger",
            unlockSourceCategory = "Battle Towers & Tower Pass",
            isUnlockedByStats = { it.highestTowerFloor >= 25 || it.hasZeoGold || "vfx_triforian_golden_halos" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_zedd_dark_lightning",
            name = "Emperor Zedd Crimson Lightning",
            subtitle = "Crackling scarlet-violet throne lightning from Lord Zedd's Citadel",
            category = "ABILITY_VFX",
            accentColor = RangerCrimson,
            secondaryColor = ShadowViolet,
            unlockHint = "Battle Towers: Reach Floor 50+ in any Battle Tower",
            unlockSourceCategory = "Battle Towers",
            isUnlockedByStats = { it.highestTowerFloor >= 50 || "vfx_zedd_dark_lightning" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_aquitar_tidal_vortex",
            name = "Aquitar Hydro-Tidal Vortex",
            subtitle = "Pressurized cerulean waterfall rings and Aquitian hydro-slashes",
            category = "ABILITY_VFX",
            accentColor = RangerBlue,
            secondaryColor = CyberCyan,
            unlockHint = "Aquitar Battle Towers: Reach Floor 15+ or unlock any Alien Ranger",
            unlockSourceCategory = "Battle Towers & Tower Pass",
            compatibleRangerIds = setOf("alien_red", "alien_blue", "alien_yellow", "alien_black", "alien_white", "mmpr_blue", "spd_blue", "ninja_blue", "ninja_navy", "in_space_blue", "mystic_blue", "turbo_blue", "turbo_blue_centurion"),
            isUnlockedByStats = { it.highestTowerFloor >= 15 || "vfx_aquitar_tidal_vortex" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_turbo_slipstream_exhaust",
            name = "Turbo Slipstream Nitro Arcs",
            subtitle = "High-velocity neon cyan-crimson turbocharger trails on dash attacks",
            category = "ABILITY_VFX",
            accentColor = CyberCyan,
            secondaryColor = RangerCrimson,
            unlockHint = "Turbo Expeditions: Complete 1+ Expedition or unlock any Turbo Ranger",
            unlockSourceCategory = "Turbo Expeditions",
            isUnlockedByStats = { it.completedExpeditions >= 1L || it.hasTurboRanger || "vfx_turbo_slipstream_exhaust" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_mirinoi_quasar_starlight",
            name = "Mirinoi Quasar Starlight",
            subtitle = "Transdagger emerald-gold constellation bursts from Earth Prime Act II",
            category = "ABILITY_VFX",
            accentColor = DragonEmerald,
            secondaryColor = MorphinGold,
            unlockHint = "Campaign & Challenges: Complete Earth Prime Act II or earn 20+ Campaign Stars",
            unlockSourceCategory = "Campaign & Challenges",
            isUnlockedByStats = { it.hasAct2Complete || it.campaignStars >= 20 || "vfx_mirinoi_quasar_starlight" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_sanctuary_mentor_aura",
            name = "Terra Venture Master Resonance",
            subtitle = "Sacred Eltarian-Animarium harmonic rings bestowed by the Council of Masters",
            category = "ABILITY_VFX",
            accentColor = MorphinGold,
            secondaryColor = CyberCyan,
            unlockHint = "Terra Venture: Reach Level 10+ with any Mentor in Terra Venture",
            unlockSourceCategory = "Terra Venture Sanctuary",
            isUnlockedByStats = { it.maxMasterLevel >= 10 || it.completedMastersCount >= 1 || "vfx_sanctuary_mentor_aura" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_codex_tactical_matrix",
            name = "Combat Codex Tactical Matrix",
            subtitle = "Precision holographic target-lock reticles and arcade scanline bursts",
            category = "ABILITY_VFX",
            accentColor = CyberCyan,
            secondaryColor = DragonEmerald,
            unlockHint = "Combat Codex & Challenges: Unlock 8+ Rangers or upgrade Moves 5+ times",
            unlockSourceCategory = "Combat Codex & Challenges",
            isUnlockedByStats = { it.unlockedRangersCount >= 8 || it.totalMoveUpgrades >= 5 || "vfx_codex_tactical_matrix" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_solar_supernova_flare",
            name = "Solaris Ancient Mystic Supernova",
            subtitle = "Golden sun-rune flares and Jenji lamp-fire sparks on spell and sword strikes",
            category = "ABILITY_VFX",
            accentColor = MorphinGold,
            secondaryColor = RangerYellow,
            unlockHint = "Color Season Pass & Challenges: Unlock 12+ Rangers or collect 25+ Color Crystals",
            unlockSourceCategory = "Season Pass & Challenges",
            isUnlockedByStats = { it.unlockedRangersCount >= 12 || it.totalColorCrystals >= 25L || "vfx_solar_supernova_flare" in it.unlockedCosmeticIds },
        ),
        // ── UNIQUE MORPHIN MASTER MILESTONE COSMETIC VFX (STRICTLY COSMETIC) ──
        CosmeticFinishDef(
            id = "vfx_master_zordon_eltar_resonance",
            name = "Zordon's Eltarian Plasma Halo",
            subtitle = "Sacred Eltarian command-tube cyan plasma halos and golden warp vectors on every Ranger strike (Strictly Cosmetic)",
            category = "ABILITY_VFX",
            accentColor = CyberCyan,
            secondaryColor = MorphinGold,
            unlockHint = "Terra Venture Milestone: Reach Zordon Level 90 & Claim Milestone Reward",
            unlockSourceCategory = "Morphin Master Milestone",
            isUnlockedByStats = { "vfx_master_zordon_eltar_resonance" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_master_gosei_tectonic_prism",
            name = "Gosei's Guardian Earth Prism",
            subtitle = "Crystalline Gosei Tensouder cards, golden stone runes, and emerald elemental shockwaves (Strictly Cosmetic)",
            category = "ABILITY_VFX",
            accentColor = MorphinGold,
            secondaryColor = DragonEmerald,
            unlockHint = "Terra Venture Milestone: Reach Gosei Level 90 & Claim Milestone Reward",
            unlockSourceCategory = "Morphin Master Milestone",
            isUnlockedByStats = { "vfx_master_gosei_tectonic_prism" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_master_shayla_animarium_bloom",
            name = "Princess Shayla's Animarium Wild Bloom",
            subtitle = "Sacred Spring emerald aura petals, floating golden deer motes, and crescent waterfall trails (Strictly Cosmetic)",
            category = "ABILITY_VFX",
            accentColor = DragonEmerald,
            secondaryColor = CyberCyan,
            unlockHint = "Terra Venture Milestone: Reach Princess Shayla Level 90 & Claim Milestone Reward",
            unlockSourceCategory = "Morphin Master Milestone",
            isUnlockedByStats = { "vfx_master_shayla_animarium_bloom" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_master_kaku_heavenly_qi_lotus",
            name = "Master Kaku's Heavenly Qi Lotus",
            subtitle = "Transcendent Tor-emerald lotus mandalas and gilded Dairanger Qi shockrings on impact (Strictly Cosmetic)",
            category = "ABILITY_VFX",
            accentColor = Color(0xFF0D5C3A),
            secondaryColor = Color(0xFFE5A93C),
            unlockHint = "Terra Venture Milestone: Reach Master Kaku Level 90 & Claim Milestone Reward",
            unlockSourceCategory = "Morphin Master Milestone",
            isUnlockedByStats = { "vfx_master_kaku_heavenly_qi_lotus" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_master_mitchell_lightspeed_siren",
            name = "Captain Mitchell's Lightspeed Solar Siren",
            subtitle = "Aquabase crimson rescue strobes, titanium vector chevrons, and golden solar corona bursts (Strictly Cosmetic)",
            category = "ABILITY_VFX",
            accentColor = RangerCrimson,
            secondaryColor = MorphinGold,
            unlockHint = "Terra Venture Milestone: Reach Captain Mitchell Level 90 & Claim Milestone Reward",
            unlockSourceCategory = "Morphin Master Milestone",
            isUnlockedByStats = { "vfx_master_mitchell_lightspeed_siren" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = "vfx_master_dimitria_inquiris_aurora",
            name = "Dimitria's Inquiris Oracle Aurora",
            subtitle = "Iridescent Inquiris veil ripples, violet-cyan crystalline fractals, and solar harmonic arcs (Strictly Cosmetic)",
            category = "ABILITY_VFX",
            accentColor = ShadowViolet,
            secondaryColor = CyberCyan,
            unlockHint = "Terra Venture Milestone: Reach Dimitria Level 90 & Claim Milestone Reward",
            unlockSourceCategory = "Morphin Master Milestone",
            isUnlockedByStats = { "vfx_master_dimitria_inquiris_aurora" in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = GridDungeonChallengeCatalog.VFX_MMB_CHALLENGE_AURA,
            name = "Machine Moon Challenge Overdrive Aura",
            subtitle = "Crisp HD pixel-art solar-brass & crimson cog-ring discharge exclusive to Grid Dungeon Challenge Mode conquerors",
            category = "ABILITY_VFX",
            accentColor = Color(0xFFFF6B35),
            secondaryColor = MorphinGold,
            unlockHint = "Grid Dungeon Challenge: Clear Machine Moon Base Challenge Mode with 2+ Modifiers",
            unlockSourceCategory = "Grid Dungeon Challenge",
            isUnlockedByStats = { GridDungeonChallengeCatalog.VFX_MMB_CHALLENGE_AURA in it.unlockedCosmeticIds },
        ),
        CosmeticFinishDef(
            id = MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_AURA_COSMETIC_ID,
            name = "Zeo Crystal Aura",
            subtitle = "Six luminous hollow Zeo symbols swirling in harmonic orbit around your Ranger (Strictly Cosmetic)",
            category = "ABILITY_VFX",
            accentColor = MorphinGold,
            secondaryColor = Color(0xFFEC4899),
            unlockHint = "Machine Moon Base Floor 6: Activate all 6 Weapon Pedestals & defeat King Mondo to awaken the Hidden Zeo Resonance Vault",
            unlockSourceCategory = "Machine Moon Base Secret Sanctum",
            isUnlockedByStats = { MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_AURA_COSMETIC_ID in it.unlockedCosmeticIds },
        ),
    )

    val insignias: List<ProfileInsigniaDef> = listOf(
        // ── EARNED SERVICE & MILESTONE INSIGNIAS ──
        ProfileInsigniaDef(
            id = "insignia_morphin_vanguard",
            name = "Morphin Grid Seal",
            subtitle = "Golden Morphin lightning crest honoring active Grid defenders",
            sourceLabel = "GRID SERVICE",
            unlockHint = "Win 1 battle or unlock 3+ Rangers",
            primaryColor = MorphinGold,
            secondaryColor = CyberCyan,
            accentColor = Color.White,
            emblemStyle = InsigniaEmblemStyle.MORPHIN_BOLT,
            isUnlocked = { it.battlesWon >= 1 || it.unlockedRangersCount >= 3 },
        ),
        ProfileInsigniaDef(
            id = "insignia_angel_grove_valor",
            name = "Angel Grove Valor Star",
            subtitle = "Crimson-gold command star forged for campaign tacticians",
            sourceLabel = "CAMPAIGN",
            unlockHint = "Earn 6+ Campaign Stars or win 3 battles",
            primaryColor = RangerCrimson,
            secondaryColor = MorphinGold,
            accentColor = RangerYellow,
            emblemStyle = InsigniaEmblemStyle.VALOR_STAR,
            isUnlocked = { it.campaignStars >= 6 || it.battlesWon >= 3 },
        ),
        ProfileInsigniaDef(
            id = "insignia_zord_commander",
            name = "Megazord Pilot Wings",
            subtitle = "Emerald-cyan flight wings earned by multi-Zord commanders",
            sourceLabel = "ZORD BAY",
            unlockHint = "Assemble 2+ Zords",
            primaryColor = DragonEmerald,
            secondaryColor = CyberCyan,
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.ZORD_WINGS,
            isUnlocked = { it.unlockedZordsCount >= 2 },
        ),
        ProfileInsigniaDef(
            id = "insignia_turbo_overdrive",
            name = "Turbo Wheel Medallion",
            subtitle = "Spoked chrome-crimson emblem of high-velocity Turbo squads",
            sourceLabel = "TURBO & EXPEDITIONS",
            unlockHint = "Complete 1+ Expedition or unlock any Turbo Ranger",
            primaryColor = RangerCrimson,
            secondaryColor = MetallicChrome,
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.TURBO_WHEEL,
            isUnlocked = { it.completedExpeditions >= 1L || it.hasTurboRanger },
        ),
        ProfileInsigniaDef(
            id = "insignia_ninja_elements",
            name = "Ninja Storm Emblem",
            subtitle = "Twin-academy Wind & Thunder crest of Blue Bay Harbor",
            sourceLabel = "NINJA STORM",
            unlockHint = "Unlock the Wind Trio or both Thunder Brothers",
            primaryColor = CyberCyan,
            secondaryColor = Color(0xFF991B1B),
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.NINJA_STORM,
            isUnlocked = { it.hasWindTrio || it.hasThunderBrothers },
        ),
        ProfileInsigniaDef(
            id = "insignia_tower_ascendant",
            name = "Battle Tower Crest",
            subtitle = "Violet-gold ascension crown awarded to fearless climbers",
            sourceLabel = "BATTLE TOWERS",
            unlockHint = "Reach Floor 15+ in any Battle Tower",
            primaryColor = ShadowViolet,
            secondaryColor = MorphinGold,
            accentColor = CyberCyan,
            emblemStyle = InsigniaEmblemStyle.TOWER_CROWN,
            isUnlocked = { it.highestTowerFloor >= 15 },
        ),
        ProfileInsigniaDef(
            id = "insignia_serpentera_eclipse",
            name = "Serpentera Eclipse Sigil",
            subtitle = "Mythic crimson dragon crest claimed atop Lord Zedd's Throne",
            sourceLabel = "EXPERT TOWER",
            unlockHint = "Defeat Expert Tower's Hidden Floor 50 Serpentera Boss",
            primaryColor = RangerCrimson,
            secondaryColor = MorphinGold,
            accentColor = Color(0xFFFF6B6B),
            emblemStyle = InsigniaEmblemStyle.DRAGON_ECLIPSE,
            isUnlocked = { BattleTowerCatalog.EXPERT_HIDDEN_ZORD_REWARD_COSMETIC in it.unlockedCosmeticIds },
        ),
        ProfileInsigniaDef(
            id = MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_INSIGNIA_ID,
            name = "Zeo Crystal Medallion",
            subtitle = "Ancient gilded Zeo medallion bearing the five harmonic sub-crystal glyphs around the central star",
            sourceLabel = "MACHINE MOON BASE",
            unlockHint = "Awaken the Floor 6 Hidden Zeo Resonance Vault after placing all 6 Machine Weapons and defeating King Mondo",
            primaryColor = MorphinGold,
            secondaryColor = Color(0xFFB45309),
            accentColor = Color(0xFFFFF59D),
            emblemStyle = InsigniaEmblemStyle.ZEO_CRYSTAL_MEDALLION,
            isUnlocked = { MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_INSIGNIA_ID in it.unlockedCosmeticIds },
        ),
        // ── MASTER SANCTUARY LEVEL 60 INSIGNIAS ──
        ProfileInsigniaDef(
            id = "insignia_kaku_lotus",
            name = "Master Kaku Lotus",
            subtitle = "Sacred emerald-gold Qi lotus bestowed at Master Kaku Lv. 60",
            sourceLabel = "MASTER KAKU",
            unlockHint = "Reach Master Kaku Lv. 60 & claim Master Insignia",
            primaryColor = DragonEmerald,
            secondaryColor = MorphinGold,
            accentColor = Color(0xFF6EE7B7),
            emblemStyle = InsigniaEmblemStyle.LOTUS_SEAL,
            isUnlocked = {
                "insignia_kaku_lotus" in it.unlockedCosmeticIds ||
                    MasterId.MASTER_KAKU.id in it.completedMasterIds ||
                    (it.masterLevels["master_kaku"] ?: 0L) >= 60L
            },
        ),
        ProfileInsigniaDef(
            id = "insignia_zordon",
            name = "Zordon's Wisdom",
            subtitle = "Radiant Eltarian plasma-column crest from Zordon Lv. 60",
            sourceLabel = "MASTER ZORDON",
            unlockHint = "Reach Master Zordon Lv. 60 & claim Master Insignia",
            primaryColor = CyberCyan,
            secondaryColor = MetallicChrome,
            accentColor = Color(0xFF93C5FD),
            emblemStyle = InsigniaEmblemStyle.ELTAR_TUBE,
            isUnlocked = {
                "insignia_zordon" in it.unlockedCosmeticIds ||
                    MasterId.ZORDON.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.ZORDON.id] ?: it.masterLevels["zordon"] ?: 0L) >= 60L
            },
        ),
        ProfileInsigniaDef(
            id = "insignia_gosei",
            name = "Guardian Head Seal",
            subtitle = "Ancient gilded tiki-guardian crest from Gosei Lv. 60",
            sourceLabel = "MASTER GOSEI",
            unlockHint = "Reach Master Gosei Lv. 60 & claim Master Insignia",
            primaryColor = MorphinGold,
            secondaryColor = Color(0xFF334155),
            accentColor = CyberCyan,
            emblemStyle = InsigniaEmblemStyle.GUARDIAN_TOTEM,
            isUnlocked = {
                "insignia_gosei" in it.unlockedCosmeticIds ||
                    MasterId.GOSEI.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.GOSEI.id] ?: it.masterLevels["gosei"] ?: 0L) >= 60L
            },
        ),
        ProfileInsigniaDef(
            id = "insignia_shayla",
            name = "Sacred Spring Crest",
            subtitle = "Animarium crystal-water seal from Princess Shayla Lv. 60",
            sourceLabel = "PRINCESS SHAYLA",
            unlockHint = "Reach Princess Shayla Lv. 60 & claim Master Insignia",
            primaryColor = Color(0xFF10B981),
            secondaryColor = Color(0xFFF472B6),
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.ANIMARIUM_CREST,
            isUnlocked = {
                "insignia_shayla" in it.unlockedCosmeticIds ||
                    MasterId.PRINCESS_SHAYLA.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.PRINCESS_SHAYLA.id] ?: it.masterLevels["princess_shayla"] ?: 0L) >= 60L
            },
        ),
        ProfileInsigniaDef(
            id = "insignia_mitchell",
            name = "Aquabase Siren",
            subtitle = "Lightspeed Rescue emergency beacon crest from Capt. Mitchell Lv. 60",
            sourceLabel = "CAPT. MITCHELL",
            unlockHint = "Reach Captain Mitchell Lv. 60 & claim Master Insignia",
            primaryColor = RangerBlue,
            secondaryColor = RangerCrimson,
            accentColor = MetallicChrome,
            emblemStyle = InsigniaEmblemStyle.LIGHTS_SIREN,
            isUnlocked = {
                "insignia_mitchell" in it.unlockedCosmeticIds ||
                    MasterId.CAPTAIN_MITCHELL.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.CAPTAIN_MITCHELL.id] ?: it.masterLevels["captain_mitchell"] ?: 0L) >= 60L
            },
        ),
        ProfileInsigniaDef(
            id = "insignia_dimitria",
            name = "Crystalline Oracle",
            subtitle = "Inquiris prismatic starlight seal from Dimitria Lv. 60",
            sourceLabel = "MASTER DIMITRIA",
            unlockHint = "Reach Dimitria Lv. 60 & claim Master Insignia",
            primaryColor = ShadowViolet,
            secondaryColor = CyberCyan,
            accentColor = Color.White,
            emblemStyle = InsigniaEmblemStyle.ORACLE_PRISM,
            isUnlocked = {
                "insignia_dimitria" in it.unlockedCosmeticIds ||
                    MasterId.DIMITRIA.id in it.completedMasterIds ||
                    (it.masterLevels[MasterId.DIMITRIA.id] ?: it.masterLevels["dimitria"] ?: 0L) >= 60L
            },
        ),
        // ── RECENT CAREER BADGES (MACHINE MOON BASE, EARTH PRIME, TOWERS, PASSES & SPECIAL RANGERS) ──
        ProfileInsigniaDef(
            id = "insignia_machine_moon_base",
            name = "Machine Moon Conqueror Badge",
            subtitle = "Riveted brass lunar cog-crown earned inside King Mondo's Grid Dungeon",
            sourceLabel = "CAREER BADGE • MOON BASE",
            unlockHint = "Defeat 2+ Machine Moon Base bosses or forge a Machine Weapon",
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = RangerCrimson,
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.MACHINE_COG_CROWN,
            isUnlocked = { it.machineBossesCleared >= 2 || it.unlockedMachineWeaponsCount >= 1 },
        ),
        ProfileInsigniaDef(
            id = GridDungeonChallengeCatalog.INSIGNIA_MMB_CHALLENGE_CREST,
            name = "Moon Base Challenge Crest",
            subtitle = "Superheated crimson-gold cog crest awarded for Grid Dungeon Challenge victories",
            sourceLabel = "CHALLENGE MODE • MMB",
            unlockHint = "Complete Machine Moon Base Challenge Mode (15,000+ PR)",
            primaryColor = Color(0xFFFF6B35),
            secondaryColor = MorphinGold,
            accentColor = RangerCrimson,
            emblemStyle = InsigniaEmblemStyle.MACHINE_COG_CROWN,
            isUnlocked = {
                GridDungeonChallengeCatalog.INSIGNIA_MMB_CHALLENGE_CREST in it.unlockedCosmeticIds ||
                    it.gridDungeonChallengeClearsCount >= 1
            },
        ),
        ProfileInsigniaDef(
            id = GridDungeonChallengeCatalog.INSIGNIA_LUNAR_APEX_SIGIL,
            name = "Lunar Apex 3-Modifier Sigil",
            subtitle = "Triple-modifier obsidian-gold crown honoring supreme Machine Moon Base masters",
            sourceLabel = "CHALLENGE MODE • APEX",
            unlockHint = "Clear Machine Moon Base Challenge Mode with 3 Active Modifiers",
            primaryColor = MorphinGold,
            secondaryColor = Color(0xFFFF6B35),
            accentColor = CyberCyan,
            emblemStyle = InsigniaEmblemStyle.MACHINE_COG_CROWN,
            isUnlocked = { GridDungeonChallengeCatalog.INSIGNIA_LUNAR_APEX_SIGIL in it.unlockedCosmeticIds },
        ),
        ProfileInsigniaDef(
            id = "insignia_super_zeo_gem",
            name = "Super Zeo Five-Gem Crest",
            subtitle = "Five geometric Zeo power crystals united around the Super Zeo Star",
            sourceLabel = "CAREER BADGE • ZEO VAULT",
            unlockHint = "Assemble the Super Zeo Megazord or clear King Mondo",
            primaryColor = RangerCrimson,
            secondaryColor = MorphinGold,
            accentColor = CyberCyan,
            emblemStyle = InsigniaEmblemStyle.SUPER_ZEO_STARS,
            isUnlocked = { it.hasSuperZeoMegazord || it.hasClearedKingMondo },
        ),
        ProfileInsigniaDef(
            id = "insignia_earth_prime_dragon",
            name = "Earth Prime Dragon Badge",
            subtitle = "Scarlet Thunder Dragon emblem awarded to Earth Prime Act I champions",
            sourceLabel = "CAREER BADGE • EARTH PRIME",
            unlockHint = "Complete Earth Prime Campaign Act I",
            primaryColor = RangerCrimson,
            secondaryColor = MorphinGold,
            accentColor = Color.White,
            emblemStyle = InsigniaEmblemStyle.PRIME_DRAGON_CREST,
            isUnlocked = { it.hasAct1Complete },
        ),
        ProfileInsigniaDef(
            id = "insignia_galaxy_stratoforce",
            name = "Stratoforce Phoenix Badge",
            subtitle = "Twin-wing starship badge from Earth Prime Act II & Battle Tower 4",
            sourceLabel = "CAREER BADGE • TOWER 4",
            unlockHint = "Complete Earth Prime Act II or reach Tower 4 Floor 15+",
            primaryColor = CyberCyan,
            secondaryColor = DragonEmerald,
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.STRATOFORCE_WINGS,
            isUnlocked = { it.hasAct2Complete || it.galaxyTowerHighestFloor >= 15 },
        ),
        ProfileInsigniaDef(
            id = "insignia_color_season_prism",
            name = "Color Alignment Prism Badge",
            subtitle = "Multi-facet Morphin Crystal emblem for Color Season Pass veterans",
            sourceLabel = "CAREER BADGE • COLOR PASS",
            unlockHint = "Reach Rank 25+ in any Color Season Pass or claim Sovereign Armor",
            primaryColor = CyberCyan,
            secondaryColor = ShadowViolet,
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.PRISMATIC_CRYSTAL,
            isUnlocked = { it.maxColorPassRank >= 25 || it.claimedBattlizerCount >= 1 },
        ),
        ProfileInsigniaDef(
            id = "insignia_jungle_wolf",
            name = "Order of the Claw Wolf Badge",
            subtitle = "Violet Pai Zhuq claw-crest honoring the Jungle Fury Wolf Ranger",
            sourceLabel = "CAREER BADGE • STANDARD TOWER",
            unlockHint = "Unlock Wolf Ranger (Jungle Fury)",
            primaryColor = ShadowViolet,
            secondaryColor = MetallicChrome,
            accentColor = CyberCyan,
            emblemStyle = InsigniaEmblemStyle.WOLF_MORPHER,
            isUnlocked = { it.hasJungleWolf },
        ),
        ProfileInsigniaDef(
            id = "insignia_titanium_rescue",
            name = "Lightspeed Titanium Badge",
            subtitle = "Chrome-crimson Mariner Bay rescue crest honoring Ryan Mitchell",
            sourceLabel = "CAREER BADGE • LIGHTSPEED",
            unlockHint = "Unlock Titanium Ranger",
            primaryColor = MetallicChrome,
            secondaryColor = RangerCrimson,
            accentColor = MorphinGold,
            emblemStyle = InsigniaEmblemStyle.TITANIUM_VISOR,
            isUnlocked = { it.hasTitaniumRanger },
        ),
        ProfileInsigniaDef(
            id = "insignia_spd_shadow",
            name = "S.P.D. Shadow Sirius Badge",
            subtitle = "Shadow Saber & Sirius crest honoring Commander Anubis Cruger",
            sourceLabel = "CAREER BADGE • S.P.D.",
            unlockHint = "Unlock S.P.D. Shadow Ranger",
            primaryColor = RangerBlue,
            secondaryColor = CyberCyan,
            accentColor = MetallicChrome,
            emblemStyle = InsigniaEmblemStyle.SPD_SHADOW_SIRIUS,
            isUnlocked = { it.hasSpdShadow },
        ),
    )

    fun getTitle(id: String): ProfileTitleDef = titles.find { it.id == id } ?: titles.first()
    fun getPlate(id: String): ProfilePlateDef = plates.find { it.id == id } ?: plates.first()
    fun getInsignia(id: String): ProfileInsigniaDef? =
        if (id.isBlank()) null else insignias.find { it.id == id }
    fun getCosmetic(id: String): CosmeticFinishDef? = cosmeticFinishes.find { it.id == id }

    val abilityVfxCatalog: List<CosmeticFinishDef>
        get() = cosmeticFinishes.filter { it.category == "ABILITY_VFX" }

    fun isAbilityVfxUnlocked(
        vfx: CosmeticFinishDef,
        profile: PlayerProfile,
        stats: ProfileStatsSnapshot,
    ): Boolean {
        if (vfx.id == DEFAULT_ABILITY_VFX_ID) return true
        if (vfx.id in profile.unlockedCosmeticIds) return true
        return vfx.isUnlockedByStats?.invoke(stats) == true
    }

    fun effectiveVfxForRanger(profile: PlayerProfile, rangerId: String): String {
        val perRanger = profile.equippedRangerVfx[rangerId]?.takeIf { it.isNotBlank() }
        if (perRanger != null) return perRanger
        val global = profile.equippedAbilityVfxId.takeIf { it.isNotBlank() }
        return global ?: DEFAULT_ABILITY_VFX_ID
    }

    val zordAuraCatalog: List<CosmeticFinishDef>
        get() = cosmeticFinishes.filter { it.category == "ZORD_AURA" }

    fun isZordAuraUnlocked(
        aura: CosmeticFinishDef,
        profile: PlayerProfile,
        stats: ProfileStatsSnapshot,
    ): Boolean {
        if (aura.id.isBlank() || aura.id == DEFAULT_ZORD_AURA_ID) return true
        if (aura.id in profile.unlockedCosmeticIds) return true
        return aura.isUnlockedByStats?.invoke(stats) == true
    }

    fun isDefaultOrEmptyAuraId(auraId: String?): Boolean {
        val cleaned = auraId?.trim() ?: return true
        if (cleaned.isEmpty()) return true
        return cleaned.equals("none", ignoreCase = true) ||
            cleaned.equals(DEFAULT_ABILITY_VFX_ID, ignoreCase = true) ||
            cleaned.equals(DEFAULT_ZORD_AURA_ID, ignoreCase = true)
    }

    fun effectiveAuraForZord(profile: PlayerProfile, zordId: String): String {
        val perZord = profile.equippedZordAuras[zordId]?.trim()?.takeIf { it.isNotBlank() }
        val candidateId = when {
            perZord != null -> {
                if (isDefaultOrEmptyAuraId(perZord)) return ""
                perZord
            }
            profile.equippedZordAuras.isEmpty() && zordId == profile.activeZordId -> {
                val legacy = profile.equippedZordCosmeticId.trim()
                if (isDefaultOrEmptyAuraId(legacy)) return ""
                legacy
            }
            else -> return ""
        }
        val def = zordAuraCatalog.find { it.id == candidateId } ?: return ""
        if (def.id == DEFAULT_ZORD_AURA_ID) return ""
        if (!def.isCompatibleWithZord(zordId)) return ""
        return def.id
    }

    fun computeStats(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): ProfileStatsSnapshot {
        val squadPower = profile.squadIds.sumOf { id ->
            val def = GameCatalog.getRanger(id) ?: return@sumOf 0
            val owned = rangers.find { it.rangerId == id }
            GameCatalog.computeRangerPower(def, owned)
        }
        val activeZordDef = GameCatalog.getZord(profile.activeZordId) ?: GameCatalog.zords.first()
        val activeOwnedZord = zords.find { it.zordId == activeZordDef.id }
        val zordPassive = ZordSynergyCatalog.evaluatePassive(activeZordDef, profile.squadIds)
        val activeZordPower = ZordSynergyCatalog.computeStats(activeZordDef, activeOwnedZord, zordPassive).power

        val unlockedRangers = rangers.filter { it.unlocked }
        val unlockedZords = zords.filter { it.unlocked }
        val totalWeaponUpgrades = unlockedRangers.sumOf { (it.weaponRank.toInt() - 1).coerceAtLeast(0) }
        val maxWeaponRank = unlockedRangers.maxOfOrNull { it.weaponRank.toInt().coerceAtLeast(1) } ?: 1
        val totalMoveUpgrades = unlockedRangers.sumOf { r ->
            r.moveRanks.values.sumOf { (it.toInt() - 1).coerceAtLeast(0) }
        }
        val hasInSpaceBlue = unlockedRangers.any { it.rangerId == "in_space_blue" }
        val hasNinjor = unlockedRangers.any { it.rangerId == "mmpr_ninjor" }
        val hasPinkMmpr = unlockedRangers.any { it.rangerId == "mmpr_pink" }
        val eventRangersUnlocked = unlockedRangers.count { it.rangerId in SpecialCampaignCatalog.eventRangerIds }

        val battlesWon = maxOf(profile.totalBattlesWon, profile.completedMissions).toInt()
        val campaignStars = profile.missionStars.values.sum().toInt()
        val totalColorCrystals = profile.colorGems.values.sum()
        val highestTowerFloor = BattleTowerId.entries.maxOfOrNull {
            BattleTowerCatalog.snapshotFor(profile, it).highestFloor
        } ?: 0

        val unlockedIds = unlockedRangers.map { it.rangerId }.toSet()
        val hasWindTrio = "ninja_red" in unlockedIds && "ninja_blue" in unlockedIds && "ninja_yellow" in unlockedIds
        val hasThunderBrothers = "ninja_crimson" in unlockedIds && "ninja_navy" in unlockedIds
        val hasTurboRanger = unlockedIds.any { it.startsWith("turbo_") }
        val completedExpeditions = profile.completedExpeditionCounts.values.sum()

        val machineBossesCleared = profile.gridDungeonBossClears.count { it.value > 0L }
        val hasClearedKingMondo = (profile.gridDungeonBossClears["boss_machine_king_mondo"] ?: 0L) > 0L ||
            profile.gridDungeonBossClears.any { (k, v) -> k.contains("mondo", ignoreCase = true) && v > 0L }
        val unlockedMachineWeaponsCount = profile.unlockedMachineWeaponIds.distinct().size
        val hasSuperZeoMegazord = unlockedZords.any { it.zordId == "zord_super_zeo_megazord" }
        val completedEarthPrimeActsCount = profile.completedCampaignActs.distinct().size
        val hasAct1Complete = EarthPrimeCampaignCatalog.ACT_1_ID in profile.completedCampaignActs
        val hasAct2Complete = EarthPrimeCampaignCatalog.ACT_2_ID in profile.completedCampaignActs
        val galaxyTowerHighestFloor = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.GALAXY_STRATOFORCE).highestFloor
        val unlockedSuitFormsCount = profile.unlockedSuitIds.distinct().size
        val effectiveCompletedMasterIds = TerraVentureCatalog.masters
            .filter { TerraVentureCatalog.isMasterCompleted(it, profile) }
            .map { it.id }
            .toSet()
        val effectiveMasterLevels = profile.masterLevels.toMutableMap().apply {
            TerraVentureCatalog.masters.forEach { master ->
                val effective = TerraVentureCatalog.effectiveMasterLevel(master, profile).toLong()
                val existing = this[master.id] ?: 0L
                if (effective > existing) {
                    this[master.id] = effective
                }
            }
        }
        val completedMastersCount = effectiveCompletedMasterIds.size
        val maxMasterLevel = effectiveMasterLevels.values.maxOrNull()?.toInt() ?: 0
        val maxColorPassRank = SeasonPassTrackId.entries
            .filter { it.systemKind == PassSystemKind.SEASON_PASS && it.gemColor != null }
            .maxOfOrNull { track ->
                val xp = profile.passXpByTrack[track.id] ?: 0L
                val xpPerRank = track.xpPerRank.coerceAtLeast(1)
                (xp / xpPerRank).toInt().coerceAtMost(BattlePassCatalog.MAX_BASE_RANK)
            } ?: 0
        val claimedBattlizerCount = profile.claimedBattlizerSelections.size

        return ProfileStatsSnapshot(
            commanderLevel = profile.level.toInt(),
            squadPower = squadPower,
            activeZordPower = activeZordPower,
            battlesWon = battlesWon,
            campaignStars = campaignStars,
            unlockedRangersCount = unlockedRangers.size,
            totalRangersCount = GameCatalog.rangers.size,
            unlockedZordsCount = unlockedZords.size,
            totalZordsCount = GameCatalog.zords.size,
            maxWeaponRank = maxWeaponRank,
            totalWeaponUpgrades = totalWeaponUpgrades,
            totalMoveUpgrades = totalMoveUpgrades,
            eventRangersUnlocked = eventRangersUnlocked,
            hasInSpaceBlue = hasInSpaceBlue,
            hasNinjor = hasNinjor,
            hasPinkMmpr = hasPinkMmpr,
            totalColorCrystals = totalColorCrystals,
            highestTowerFloor = highestTowerFloor,
            towerScore = BattleTowerCatalog.computeBattleTowerScore(profile),
            unlockedCosmeticIds = profile.unlockedCosmeticIds.toSet(),
            hasWindTrio = hasWindTrio,
            hasThunderBrothers = hasThunderBrothers,
            masterLevels = effectiveMasterLevels,
            completedMasterIds = effectiveCompletedMasterIds,
            completedExpeditions = completedExpeditions,
            hasTurboRanger = hasTurboRanger,
            machineBossesCleared = machineBossesCleared,
            hasClearedKingMondo = hasClearedKingMondo,
            unlockedMachineWeaponsCount = unlockedMachineWeaponsCount,
            hasSuperZeoMegazord = hasSuperZeoMegazord,
            completedEarthPrimeActsCount = completedEarthPrimeActsCount,
            hasAct1Complete = hasAct1Complete,
            hasAct2Complete = hasAct2Complete,
            galaxyTowerHighestFloor = galaxyTowerHighestFloor,
            unlockedSuitFormsCount = unlockedSuitFormsCount,
            completedMastersCount = completedMastersCount,
            maxMasterLevel = maxMasterLevel,
            maxColorPassRank = maxColorPassRank,
            claimedBattlizerCount = claimedBattlizerCount,
            hasJungleWolf = "jungle_purple" in unlockedIds,
            hasZeoGold = "zeo_gold" in unlockedIds,
            hasSpdShadow = "spd_shadow" in unlockedIds,
            hasTitaniumRanger = "ranger_titanium" in unlockedIds,
            hasTurtleRanger = "ranger_turtle" in unlockedIds,
            hasAuric = AuricConquerorRules.RANGER_ID in unlockedIds,
            gridDungeonChallengeClearsCount = profile.gridDungeonChallengeClears.values.sum().toInt(),
        )
    }

    fun unlockedTitles(stats: ProfileStatsSnapshot): List<ProfileTitleDef> =
        titles.filter { it.isUnlocked(stats) }

    fun unlockedPlates(stats: ProfileStatsSnapshot): List<ProfilePlateDef> =
        plates.filter { it.isUnlocked(stats) }

    fun unlockedInsignias(stats: ProfileStatsSnapshot): List<ProfileInsigniaDef> =
        insignias.filter { it.isUnlocked(stats) }
}
