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
    val totalColorCrystals: Long,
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
            unlockHint = "Win 3 battles in Campaigns or Events",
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
            id = "title_legend",
            label = "Morphin Grid Legend",
            unlockHint = "Unlock 12+ Rangers & earn 25+ Campaign Stars",
            accentColor = MorphinGold,
            isUnlocked = { it.unlockedRangersCount >= 12 && it.campaignStars >= 25 },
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
    )

    fun getTitle(id: String): ProfileTitleDef = titles.find { it.id == id } ?: titles.first()
    fun getPlate(id: String): ProfilePlateDef = plates.find { it.id == id } ?: plates.first()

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
        val eventRangersUnlocked = unlockedRangers.count { it.rangerId in SpecialCampaignCatalog.eventRangerIds }

        val battlesWon = maxOf(profile.totalBattlesWon, profile.completedMissions).toInt()
        val campaignStars = profile.missionStars.values.sum().toInt()
        val totalColorCrystals = profile.colorGems.values.sum()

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
            totalColorCrystals = totalColorCrystals,
        )
    }

    fun unlockedTitles(stats: ProfileStatsSnapshot): List<ProfileTitleDef> =
        titles.filter { it.isUnlocked(stats) }

    fun unlockedPlates(stats: ProfileStatsSnapshot): List<ProfilePlateDef> =
        plates.filter { it.isUnlocked(stats) }
}
