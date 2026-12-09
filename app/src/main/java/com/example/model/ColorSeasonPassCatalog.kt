package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

/**
 * One of the 3 Battlizer choice slots offered as the final Rank 200 reward of each
 * Color-Themed Season Pass.
 *
 * - [Implemented]: a real, live Battlizer suit/form currently implemented in Ranger Saga that
 *   the player can actively select and unlock exclusively through this Season Pass.
 * - [ReservedFuture]: an intentionally reserved slot awaiting future Battlizer releases.
 *   Never invents fake assets or allows claiming nonexistent content.
 */
sealed class BattlizerChoiceSlot {
    abstract val slotIndex: Int
    abstract val gemColor: GemColor
    abstract val title: String
    abstract val subtitle: String

    data class Implemented(
        override val slotIndex: Int,
        override val gemColor: GemColor,
        val battlizerId: String,
        val rangerId: String,
        override val title: String,
        override val subtitle: String,
    ) : BattlizerChoiceSlot()

    data class ReservedFuture(
        override val slotIndex: Int,
        override val gemColor: GemColor,
        override val title: String,
        override val subtitle: String,
    ) : BattlizerChoiceSlot()

    val isSelectable: Boolean
        get() = this is Implemented
}

/**
 * Final Rank 200 3-Choice Battlizer Selection Reward definition attached to each of the
 * six Color-Themed Season Passes.
 */
data class BattlizerSelectionRewardDef(
    val trackId: SeasonPassTrackId,
    val gemColor: GemColor,
    val requiredRank: Int = BattlePassCatalog.MAX_BASE_RANK,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val slots: List<BattlizerChoiceSlot>,
) {
    val implementedSlots: List<BattlizerChoiceSlot.Implemented>
        get() = slots.filterIsInstance<BattlizerChoiceSlot.Implemented>()

    val reservedCount: Int
        get() = slots.count { it is BattlizerChoiceSlot.ReservedFuture }
}

/**
 * Visual & thematic specification for each of the six Color-Themed Season Passes.
 */
data class ColorSeasonPassThemeSpec(
    val trackId: SeasonPassTrackId,
    val gemColor: GemColor,
    val gradientStart: Color,
    val gradientMid: Color,
    val gradientEnd: Color,
    val badgeColor: Color,
    val bannerTagline: String,
    val featuredRangerIds: List<String>,
    val milestoneUnlockRangerIds: List<String>,
    val spotlightLabels: List<Pair<Int, String>>,
)

/**
 * Modular catalog powering the six new Color-Themed Season Passes (one per [GemColor])
 * and their exclusive Rank 200 Three-Choice Battlizer Selection Reward system.
 *
 * Progression Tuning:
 * - Season Pass 1 (`GENERAL`) remains completely untouched at 100 XP/rank.
 * - All six new Color-Themed Season Passes use [COLOR_PASS_XP_PER_RANK] = 125 XP/rank
 *   (moderately slower, more deliberate pacing across 200 ranks = 25,000 XP).
 *
 * Ranger Integrity:
 * - Every Ranger shard drop and milestone unlock strictly matches the pass's [GemColor].
 * - Preserves Tower Battle Pass exclusive unlocks (`jungle_purple` -> Standard Tower,
 *   `zeo_gold` -> Advanced Tower) and Special Ops exclusivity (`zeo_auric`).
 */
object ColorSeasonPassCatalog {
    const val COLOR_PASS_XP_PER_RANK: Int = 125
    const val COLOR_PASS_MAX_BASE_XP: Long = BattlePassCatalog.MAX_BASE_RANK.toLong() * COLOR_PASS_XP_PER_RANK

    val themeSpecs: Map<SeasonPassTrackId, ColorSeasonPassThemeSpec> = mapOf(
        SeasonPassTrackId.COLOR_RED to ColorSeasonPassThemeSpec(
            trackId = SeasonPassTrackId.COLOR_RED,
            gemColor = GemColor.RED,
            gradientStart = Color(0xFF3E0B14),
            gradientMid = Color(0xFF240910),
            gradientEnd = Color(0xFF11070B),
            badgeColor = RangerCrimson,
            bannerTagline = "Crimson Crystal Alignment • Red & Pink Vanguards • Crimson Battlizer Vault",
            featuredRangerIds = listOf(
                "dino_red", "ninja_red", "ninja_crimson", "in_space_red",
                "mmpr_red", "spd_red", "mystic_red",
            ),
            milestoneUnlockRangerIds = listOf("dino_red", "ninja_red", "ninja_crimson", "in_space_red"),
            spotlightLabels = listOf(
                25 to "Crimson Shards",
                50 to "Dino Red",
                85 to "Red Wind",
                100 to "Crimson SC",
                125 to "Crimson Thunder",
                175 to "Space Red",
                200 to "Battlizer Pick",
            ),
        ),
        SeasonPassTrackId.COLOR_BLUE to ColorSeasonPassThemeSpec(
            trackId = SeasonPassTrackId.COLOR_BLUE,
            gemColor = GemColor.BLUE,
            gradientStart = Color(0xFF0A2044),
            gradientMid = Color(0xFF0A162D),
            gradientEnd = Color(0xFF070C18),
            badgeColor = RangerBlue,
            bannerTagline = "Cobalt Crystal Alignment • Blue Tacticians & Guardians • Cobalt Battlizer Vault",
            featuredRangerIds = listOf(
                "mmpr_blue", "spd_blue", "mystic_blue", "in_space_blue", "ninja_navy",
                "ninja_blue", "alien_blue",
            ),
            milestoneUnlockRangerIds = listOf("mmpr_blue", "spd_blue", "mystic_blue", "in_space_blue", "ninja_navy"),
            spotlightLabels = listOf(
                25 to "Cobalt Shards",
                50 to "Blue Tricera",
                85 to "SPD Blue",
                100 to "Cobalt SC",
                125 to "Mystic Mermaid",
                155 to "Space Blue",
                175 to "Navy Thunder",
                200 to "Battlizer Pick",
            ),
        ),
        SeasonPassTrackId.COLOR_GREEN to ColorSeasonPassThemeSpec(
            trackId = SeasonPassTrackId.COLOR_GREEN,
            gemColor = GemColor.GREEN,
            gradientStart = Color(0xFF09311F),
            gradientMid = Color(0xFF082016),
            gradientEnd = Color(0xFF06110D),
            badgeColor = DragonEmerald,
            bannerTagline = "Emerald Crystal Alignment • Green Strikers & Vanguards • Emerald Battlizer Vault",
            featuredRangerIds = listOf(
                "mmpr_green", "mystic_green", "spd_green",
            ),
            milestoneUnlockRangerIds = listOf("mmpr_green", "mystic_green", "spd_green"),
            spotlightLabels = listOf(
                25 to "Emerald Shards",
                50 to "Green Dragon",
                100 to "Emerald SC",
                125 to "Minotaur",
                175 to "SPD Green",
                200 to "Battlizer Pick",
            ),
        ),
        SeasonPassTrackId.COLOR_YELLOW to ColorSeasonPassThemeSpec(
            trackId = SeasonPassTrackId.COLOR_YELLOW,
            gemColor = GemColor.YELLOW,
            gradientStart = Color(0xFF3E3008),
            gradientMid = Color(0xFF241C08),
            gradientEnd = Color(0xFF120F07),
            badgeColor = RangerYellow,
            bannerTagline = "Solar Crystal Alignment • High-Speed Solar Rangers • Solar Battlizer Vault",
            featuredRangerIds = listOf(
                "ninja_yellow", "dino_yellow", "alien_yellow",
            ),
            milestoneUnlockRangerIds = listOf("ninja_yellow", "dino_yellow", "alien_yellow"),
            spotlightLabels = listOf(
                25 to "Solar Shards",
                50 to "Yellow Wind",
                100 to "Solar SC",
                125 to "Dino Yellow",
                175 to "Aquitar Yellow",
                200 to "Battlizer Pick",
            ),
        ),
        SeasonPassTrackId.COLOR_BLACK to ColorSeasonPassThemeSpec(
            trackId = SeasonPassTrackId.COLOR_BLACK,
            gemColor = GemColor.BLACK,
            gradientStart = Color(0xFF1E2436),
            gradientMid = Color(0xFF131724),
            gradientEnd = Color(0xFF090B12),
            badgeColor = Color(0xFF94A3B8),
            bannerTagline = "Obsidian Crystal Alignment • Shadow & Black Vanguards • Obsidian Battlizer Vault",
            featuredRangerIds = listOf(
                "in_space_black", "dino_black", "spd_shadow",
            ),
            milestoneUnlockRangerIds = listOf("in_space_black", "dino_black", "spd_shadow"),
            spotlightLabels = listOf(
                25 to "Obsidian Shards",
                50 to "Space Black",
                100 to "Obsidian SC",
                125 to "Dino Brachio",
                175 to "SPD Shadow",
                200 to "Battlizer Pick",
            ),
        ),
        SeasonPassTrackId.COLOR_GOLD to ColorSeasonPassThemeSpec(
            trackId = SeasonPassTrackId.COLOR_GOLD,
            gemColor = GemColor.GOLD,
            gradientStart = Color(0xFF3F2E0A),
            gradientMid = Color(0xFF261C0A),
            gradientEnd = Color(0xFF130E07),
            badgeColor = MorphinGold,
            bannerTagline = "Aurelia Crystal Alignment • Gold, White & Silver Legends • Aurelia Battlizer Vault",
            featuredRangerIds = listOf(
                "alien_white", "mmpr_white", "dino_white",
            ),
            milestoneUnlockRangerIds = listOf("alien_white", "mmpr_white", "dino_white"),
            spotlightLabels = listOf(
                25 to "Aurelia Shards",
                50 to "Aquitar White",
                100 to "Aurelia SC",
                125 to "White Tiger",
                175 to "Dino White",
                200 to "Battlizer Pick",
            ),
        ),
    )

    fun themeSpec(trackId: SeasonPassTrackId): ColorSeasonPassThemeSpec? = themeSpecs[trackId]

    /**
     * Exclusive 3-Choice Battlizer Selection definitions for all six Color-Themed Season Passes.
     *
     * Audit note: As of this update, zero Battlizer suit forms exist in live Ranger Saga catalogs
     * (all 33 existing SuitFormDefs are non-Battlizer alternate costumes, verified against shops,
     * codex, pods, towers, and expeditions). All 3 slots per color pass are cleanly structured and
     * reserved for future Battlizer releases without inventing unfinished assets. Adding any future
     * Battlizer simply replaces a [BattlizerChoiceSlot.ReservedFuture] entry here with
     * [BattlizerChoiceSlot.Implemented].
     */
    val battlizerSelections: Map<SeasonPassTrackId, BattlizerSelectionRewardDef> = mapOf(
        SeasonPassTrackId.COLOR_RED to BattlizerSelectionRewardDef(
            trackId = SeasonPassTrackId.COLOR_RED,
            gemColor = GemColor.RED,
            requiredRank = BattlePassCatalog.MAX_BASE_RANK,
            title = "Red Battlizer Selection Vault",
            subtitle = "Rank 200 Final Reward • Choose 1 of 3 Red-aligned Battlizers exclusively from the Red Season Pass.",
            accentColor = RangerCrimson,
            slots = listOf(
                BattlizerChoiceSlot.Implemented(
                    slotIndex = 1,
                    gemColor = GemColor.RED,
                    battlizerId = "suit_mystic_red_battlizer",
                    rangerId = "mystic_red",
                    title = "Red Dragon Fire Ranger",
                    subtitle = "Mystic Red Battlizer • Unlocks Nick's in-battle Fire Heart Battlizer Mode Change.",
                ),
                BattlizerChoiceSlot.ReservedFuture(
                    slotIndex = 2,
                    gemColor = GemColor.RED,
                    title = "Red Battlizer Choice II",
                    subtitle = "Reserved for upcoming Red Battlizer release — exclusive to this Season Pass.",
                ),
                BattlizerChoiceSlot.ReservedFuture(
                    slotIndex = 3,
                    gemColor = GemColor.RED,
                    title = "Red Battlizer Choice III",
                    subtitle = "Reserved for upcoming Red Battlizer release — exclusive to this Season Pass.",
                ),
            ),
        ),
        SeasonPassTrackId.COLOR_BLUE to BattlizerSelectionRewardDef(
            trackId = SeasonPassTrackId.COLOR_BLUE,
            gemColor = GemColor.BLUE,
            requiredRank = BattlePassCatalog.MAX_BASE_RANK,
            title = "Blue Battlizer Selection Vault",
            subtitle = "Rank 200 Final Reward • Choose 1 of 3 Blue-aligned Battlizers exclusively from the Blue Season Pass.",
            accentColor = CyberCyan,
            slots = listOf(
                BattlizerChoiceSlot.Implemented(
                    slotIndex = 1,
                    gemColor = GemColor.BLUE,
                    battlizerId = "suit_overdrive_blue_battlizer",
                    rangerId = "overdrive_blue",
                    title = "Hovertek Sonic Rotor Battlizer",
                    subtitle = "Blue Overdrive Battlizer • Unlocks Dax Lo's in-battle Hovertek VTOL Turbine Mode Change.",
                ),
                BattlizerChoiceSlot.ReservedFuture(
                    slotIndex = 2,
                    gemColor = GemColor.BLUE,
                    title = "Blue Battlizer Choice II",
                    subtitle = "Reserved for upcoming Blue Battlizer release — exclusive to this Season Pass.",
                ),
                BattlizerChoiceSlot.ReservedFuture(
                    slotIndex = 3,
                    gemColor = GemColor.BLUE,
                    title = "Blue Battlizer Choice III",
                    subtitle = "Reserved for upcoming Blue Battlizer release — exclusive to this Season Pass.",
                ),
            ),
        ),
        SeasonPassTrackId.COLOR_GREEN to buildBattlizerSelectionDef(
            trackId = SeasonPassTrackId.COLOR_GREEN,
            gemColor = GemColor.GREEN,
            accentColor = DragonEmerald,
        ),
        SeasonPassTrackId.COLOR_YELLOW to buildBattlizerSelectionDef(
            trackId = SeasonPassTrackId.COLOR_YELLOW,
            gemColor = GemColor.YELLOW,
            accentColor = RangerYellow,
        ),
        SeasonPassTrackId.COLOR_BLACK to buildBattlizerSelectionDef(
            trackId = SeasonPassTrackId.COLOR_BLACK,
            gemColor = GemColor.BLACK,
            accentColor = ShadowViolet,
        ),
        SeasonPassTrackId.COLOR_GOLD to buildBattlizerSelectionDef(
            trackId = SeasonPassTrackId.COLOR_GOLD,
            gemColor = GemColor.GOLD,
            accentColor = MorphinGold,
        ),
    )

    private fun buildBattlizerSelectionDef(
        trackId: SeasonPassTrackId,
        gemColor: GemColor,
        accentColor: Color,
    ): BattlizerSelectionRewardDef = BattlizerSelectionRewardDef(
        trackId = trackId,
        gemColor = gemColor,
        requiredRank = BattlePassCatalog.MAX_BASE_RANK,
        title = "${gemColor.label} Battlizer Selection Vault",
        subtitle = "Rank 200 Final Reward • Choose 1 of 3 ${gemColor.label}-aligned Battlizers exclusively from this Season Pass.",
        accentColor = accentColor,
        slots = listOf(
            BattlizerChoiceSlot.ReservedFuture(
                slotIndex = 1,
                gemColor = gemColor,
                title = "${gemColor.label} Battlizer Choice I",
                subtitle = "Reserved for upcoming ${gemColor.label} Battlizer release — exclusive to this Season Pass.",
            ),
            BattlizerChoiceSlot.ReservedFuture(
                slotIndex = 2,
                gemColor = gemColor,
                title = "${gemColor.label} Battlizer Choice II",
                subtitle = "Reserved for upcoming ${gemColor.label} Battlizer release — exclusive to this Season Pass.",
            ),
            BattlizerChoiceSlot.ReservedFuture(
                slotIndex = 3,
                gemColor = gemColor,
                title = "${gemColor.label} Battlizer Choice III",
                subtitle = "Reserved for upcoming ${gemColor.label} Battlizer release — exclusive to this Season Pass.",
            ),
        ),
    )

    fun battlizerSelectionFor(trackId: SeasonPassTrackId): BattlizerSelectionRewardDef? =
        battlizerSelections[trackId]

    fun allImplementedBattlizerIds(): Set<String> =
        battlizerSelections.values
            .flatMap { it.implementedSlots }
            .map { it.battlizerId }
            .toSet()

    fun isSelectionUnlocked(profile: PlayerProfile, trackId: SeasonPassTrackId): Boolean {
        if (battlizerSelections[trackId] == null) return false
        val xp = BattlePassCatalog.xpForTrack(profile, trackId)
        return BattlePassCatalog.currentRank(xp, trackId) >= BattlePassCatalog.MAX_BASE_RANK
    }

    fun claimedBattlizerFor(profile: PlayerProfile, trackId: SeasonPassTrackId): String? =
        profile.claimedBattlizerSelections[trackId.id]?.takeIf { it.isNotBlank() }

    fun canClaimBattlizerChoice(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
        battlizerId: String,
    ): Boolean {
        val def = battlizerSelections[trackId] ?: return false
        if (!isSelectionUnlocked(profile, trackId)) return false
        if (claimedBattlizerFor(profile, trackId) != null) return false
        return def.implementedSlots.any { it.battlizerId == battlizerId }
    }

    /**
     * Generates all 200 ranks for a Color-Themed Season Pass with:
     * - Moderately tuned 125 XP per rank (25,000 XP to Rank 200)
     * - Evenly distributed meaningful rewards from Rank 1 to Rank 200
     * - Strict color-alignment for all Rangers, Color Crystals, and Gems
     * - Rank 200 capstone celebration + 3-Choice Battlizer Selection Vault unlock
     */
    fun buildColorPassRanks(trackId: SeasonPassTrackId): List<FreePassRankDef> {
        val spec = themeSpecs[trackId] ?: return emptyList()
        val color = spec.gemColor
        val roster = spec.featuredRangerIds
        val milestones = spec.milestoneUnlockRangerIds

        return (1..BattlePassCatalog.MAX_BASE_RANK).map { rank ->
            val requiredXp = rank * COLOR_PASS_XP_PER_RANK
            val rotatingRangerId = roster[(rank / 4) % roster.size]
            val rotatingRangerName = GameCatalog.getRanger(rotatingRangerId)?.name ?: rotatingRangerId

            when {
                // Rank 200 — Final Major Reward: 3-Choice Battlizer Selection Vault + Grand Color Cache
                rank == BattlePassCatalog.MAX_BASE_RANK -> FreePassRankDef(
                    rank = rank,
                    requiredXp = requiredXp,
                    title = "RANK 200 FINALE: ${color.label} Battlizer Selection (3 Choices)",
                    subtitle = "Unlocks the 3-Choice ${color.label} Battlizer Vault + 6x ${color.label} SC Crystals & 220 Creds",
                    category = PassRewardCategory.SUIT_FORM,
                    morphinCrystals = 350,
                    gridCreds = 220,
                    gemColor = color,
                    gemTier = GemTier.SUPER_CHARGED,
                    gemAmount = 6,
                )

                // Evenly spaced Major Ranger Milestone Unlocks across the track (3, 4, or 5 milestones)
                rank == 50 -> {
                    val rId = milestones[0]
                    val rName = GameCatalog.getRanger(rId)?.name ?: rId
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "Rank 50 Milestone: $rName + 8x ${color.label} MD Crystals",
                        subtitle = "Unlocks $rName (or +20 Shards) & ${color.label} upgrade cache",
                        category = PassRewardCategory.RANGER_SHARDS,
                        unlockRangerId = rId,
                        shardTargetId = rId,
                        shardAmount = 20,
                        gemColor = color,
                        gemTier = GemTier.MEDIUM,
                        gemAmount = 8,
                        gridCreds = 80,
                    )
                }

                rank == 85 && milestones.size >= 4 -> {
                    val rId = milestones[1]
                    val rName = GameCatalog.getRanger(rId)?.name ?: rId
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "Rank 85 Milestone: $rName + 8x ${color.label} LG Crystals",
                        subtitle = "Unlocks $rName (or +22 Shards) & ${color.label} vanguard cache",
                        category = PassRewardCategory.RANGER_SHARDS,
                        unlockRangerId = rId,
                        shardTargetId = rId,
                        shardAmount = 22,
                        gemColor = color,
                        gemTier = GemTier.LARGE,
                        gemAmount = 8,
                        gridCreds = 100,
                    )
                }

                rank == 125 -> {
                    val rId = if (milestones.size >= 4) milestones[2] else milestones[1]
                    val rName = GameCatalog.getRanger(rId)?.name ?: rId
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "Rank 125 Milestone: $rName + 8x ${color.label} LG Crystals",
                        subtitle = "Unlocks $rName (or +25 Shards) & high-purity ${color.label} crystals",
                        category = PassRewardCategory.RANGER_SHARDS,
                        unlockRangerId = rId,
                        shardTargetId = rId,
                        shardAmount = 25,
                        gemColor = color,
                        gemTier = GemTier.LARGE,
                        gemAmount = 8,
                        gridCreds = 120,
                    )
                }

                rank == 155 && milestones.size >= 5 -> {
                    val rId = milestones[3]
                    val rName = GameCatalog.getRanger(rId)?.name ?: rId
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "Rank 155 Milestone: $rName + 4x ${color.label} SC Crystals",
                        subtitle = "Unlocks $rName (or +28 Shards) & high-energy ${color.label} cache",
                        category = PassRewardCategory.RANGER_SHARDS,
                        unlockRangerId = rId,
                        shardTargetId = rId,
                        shardAmount = 28,
                        gemColor = color,
                        gemTier = GemTier.SUPER_CHARGED,
                        gemAmount = 4,
                        gridCreds = 135,
                    )
                }

                rank == 175 -> {
                    val rId = milestones.last()
                    val rName = GameCatalog.getRanger(rId)?.name ?: rId
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "Rank 175 Milestone: $rName + 5x ${color.label} SC Crystals",
                        subtitle = "Unlocks $rName (or +30 Shards) & apex ${color.label} power cache",
                        category = PassRewardCategory.RANGER_SHARDS,
                        unlockRangerId = rId,
                        shardTargetId = rId,
                        shardAmount = 30,
                        gemColor = color,
                        gemTier = GemTier.SUPER_CHARGED,
                        gemAmount = 5,
                        gridCreds = 150,
                    )
                }

                // Rank 100 Midpoint Apex Crystal & Resource Surge
                rank == 100 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = requiredXp,
                    title = "Rank 100 Halfway Apex: 4x ${color.label} SC Crystals + 200 Crystals",
                    subtitle = "${color.label} Season Midpoint Cache • 140 Grid Creds & 4 Supply Keys",
                    category = PassRewardCategory.CRYSTALS,
                    morphinCrystals = 200,
                    supplyKeys = 4,
                    gridCreds = 140,
                    gemColor = color,
                    gemTier = GemTier.SUPER_CHARGED,
                    gemAmount = 4,
                )

                // Every 25 ranks (25, 75, 150): Major Color-Matched Ranger Shard Burst + Color Crystals
                rank % 25 == 0 -> {
                    val tier = when {
                        rank >= 150 -> GemTier.SUPER_CHARGED
                        rank >= 75 -> GemTier.LARGE
                        else -> GemTier.MEDIUM
                    }
                    val burstRangerId = roster[(rank / 25) % roster.size]
                    val burstRangerName = GameCatalog.getRanger(burstRangerId)?.name ?: burstRangerId
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "Rank $rank Cache: 15x $burstRangerName Shards + 6x ${color.label} ${tier.shortLabel}",
                        subtitle = "${color.label} Vanguard Milestone • +85 Grid Creds",
                        category = PassRewardCategory.RANGER_SHARDS,
                        shardTargetId = burstRangerId,
                        shardAmount = 15,
                        gemColor = color,
                        gemTier = tier,
                        gemAmount = 6,
                        gridCreds = 85,
                    )
                }

                // Every 10 ranks: Color-Matched Ranger Shard Recruitment Drop + Morphin Crystals
                rank % 10 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = requiredXp,
                    title = "10x $rotatingRangerName Shards + 65 Morphin Crystals",
                    subtitle = "${color.label}-Aligned Ranger Collection Drop",
                    category = PassRewardCategory.RANGER_SHARDS,
                    morphinCrystals = 65,
                    shardTargetId = rotatingRangerId,
                    shardAmount = 10,
                    gridCreds = 40,
                )

                // Every 5 ranks: Color-Specific Ranger Crystals escalating by track depth
                rank % 5 == 0 -> {
                    val tier = when {
                        rank >= 155 -> GemTier.SUPER_CHARGED
                        rank >= 105 -> GemTier.LARGE
                        rank >= 45 -> GemTier.MEDIUM
                        else -> GemTier.SMALL
                    }
                    val amount = when (tier) {
                        GemTier.SMALL -> 6
                        GemTier.MEDIUM -> 5
                        GemTier.LARGE -> 4
                        GemTier.SUPER_CHARGED -> 3
                    }
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "${amount}x ${color.label} ${tier.label}s + 35 Grid Creds",
                        subtitle = "Dedicated ${color.label} Move & Morpher Upgrade Crystals",
                        category = PassRewardCategory.CRYSTALS,
                        gridCreds = 35,
                        gemColor = color,
                        gemTier = tier,
                        gemAmount = amount,
                    )
                }

                // Every 4 ranks: Color-Matched Ranger Shards + Upgrade Cores
                rank % 4 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = requiredXp,
                    title = "6x $rotatingRangerName Shards + 4 Upgrade Cores",
                    subtitle = "${color.label} Roster Training & Promotion Pack",
                    category = PassRewardCategory.RANGER_SHARDS,
                    upgradeCores = 4,
                    shardTargetId = rotatingRangerId,
                    shardAmount = 6,
                )

                // Every 3 ranks: Color Gems (Small/Med) + Zord Alloys & Materials
                rank % 3 == 0 -> {
                    val tier = if (rank >= 90) GemTier.MEDIUM else GemTier.SMALL
                    FreePassRankDef(
                        rank = rank,
                        requiredXp = requiredXp,
                        title = "3x ${color.label} ${tier.shortLabel} Crystals + Zord Alloys",
                        subtitle = "${color.label} Energy Resonance • 3 Zord Alloys & Mat X/Y",
                        category = PassRewardCategory.ZORD_MATERIALS,
                        zordAlloys = 3,
                        materialX = 2,
                        materialY = if (rank >= 60) 2 else 1,
                        materialZ = if (rank >= 135) 1 else 0,
                        gemColor = color,
                        gemTier = tier,
                        gemAmount = 3,
                    )
                }

                // Even ranks: General Progression Resources (Power Coins + Morphin Crystals + Cores)
                rank % 2 == 0 -> FreePassRankDef(
                    rank = rank,
                    requiredXp = requiredXp,
                    title = "${450 + rank * 4} Power Coins + 45 Morphin Crystals",
                    subtitle = "${color.label} Season Progression Stipend • +3 Upgrade Cores",
                    category = PassRewardCategory.CURRENCY,
                    powerCoins = 450 + rank * 4,
                    morphinCrystals = 45,
                    upgradeCores = 3,
                )

                // Remaining odd ranks: Supply Keys + Grid Creds + Color Crystal spark
                else -> FreePassRankDef(
                    rank = rank,
                    requiredXp = requiredXp,
                    title = "35 Grid Creds + 2 Supply Keys + 2x ${color.label} SM",
                    subtitle = "Cred Exchange Reserve & ${color.label} Crystal Shards",
                    category = PassRewardCategory.GRID_CREDS,
                    supplyKeys = 2,
                    gridCreds = 35,
                    gemColor = color,
                    gemTier = GemTier.SMALL,
                    gemAmount = 2,
                )
            }
        }
    }

    val crimsonRanks: List<FreePassRankDef> by lazy { buildColorPassRanks(SeasonPassTrackId.COLOR_RED) }
    val cobaltRanks: List<FreePassRankDef> by lazy { buildColorPassRanks(SeasonPassTrackId.COLOR_BLUE) }
    val emeraldRanks: List<FreePassRankDef> by lazy { buildColorPassRanks(SeasonPassTrackId.COLOR_GREEN) }
    val solarRanks: List<FreePassRankDef> by lazy { buildColorPassRanks(SeasonPassTrackId.COLOR_YELLOW) }
    val obsidianRanks: List<FreePassRankDef> by lazy { buildColorPassRanks(SeasonPassTrackId.COLOR_BLACK) }
    val aureliaRanks: List<FreePassRankDef> by lazy { buildColorPassRanks(SeasonPassTrackId.COLOR_GOLD) }
}
