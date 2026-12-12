package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlack
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Color-alignment crystal categories for upgrading Ranger moves.
 */
enum class GemColor(
    val key: String,
    val label: String,
    val accent: Color,
) {
    RED("red", "Crimson", RangerCrimson),
    BLUE("blue", "Cobalt", RangerBlue),
    GREEN("green", "Emerald", DragonEmerald),
    YELLOW("yellow", "Solar", RangerYellow),
    BLACK("black", "Obsidian", Color(0xFF8B9BB4)),
    GOLD("gold", "Aurelia", MorphinGold);

    fun crystalKey(tier: GemTier): String = "${key}_${tier.key}"
}

/**
 * Four crystal purity tiers earned from earmarked Color Crystal Trial missions in the Events tab.
 */
enum class GemTier(
    val key: String,
    val label: String,
    val shortLabel: String,
    val tierIndex: Int,
) {
    SMALL("small", "Small Crystal", "SM", 1),
    MEDIUM("medium", "Medium Crystal", "MD", 2),
    LARGE("large", "Large Crystal", "LG", 3),
    SUPER_CHARGED("super_charged", "Super Charged Crystal", "SC", 4),
}

data class MoveUpgradeCost(
    val targetRank: Int,
    val powerCoins: Long,
    val gemTier: GemTier,
    val gemAmount: Long,
)

object MoveProgressionCatalog {
    const val MAX_MOVE_RANK: Int = 20

    /**
     * Rank 1 -> Rank 20 upgrade cost curve using Power Coins and color-aligned Crystals:
     * Ranks 2..5: Small Crystals
     * Ranks 6..10: Medium Crystals
     * Ranks 11..15: Large Crystals
     * Ranks 16..20: Super Charged Crystals
     */
    fun costForNextRank(currentRank: Int): MoveUpgradeCost? {
        if (currentRank < 1 || currentRank >= MAX_MOVE_RANK) return null
        val target = currentRank + 1
        return when (target) {
            in 2..5 -> MoveUpgradeCost(
                targetRank = target,
                powerCoins = 180L + (target - 2) * 90L,
                gemTier = GemTier.SMALL,
                gemAmount = 2L + (target - 2) / 2L,
            )
            in 6..10 -> MoveUpgradeCost(
                targetRank = target,
                powerCoins = 520L + (target - 6) * 140L,
                gemTier = GemTier.MEDIUM,
                gemAmount = 2L + (target - 6) / 2L,
            )
            in 11..15 -> MoveUpgradeCost(
                targetRank = target,
                powerCoins = 1250L + (target - 11) * 210L,
                gemTier = GemTier.LARGE,
                gemAmount = 2L + (target - 11) / 2L,
            )
            else -> MoveUpgradeCost(
                targetRank = target,
                powerCoins = 2400L + (target - 16) * 320L,
                gemTier = GemTier.SUPER_CHARGED,
                gemAmount = 2L + (target - 16) / 2L,
            )
        }
    }

    /**
     * Smooth damage/potency multiplier from individual move ranking
     * (Rank 1 = 1.00x, Rank 5 = 1.32x, Rank 10 = 1.72x, Rank 15 = 2.12x, Rank 20 = 2.52x).
     */
    fun rankMultiplier(rank: Int): Float {
        val clamped = rank.coerceIn(1, MAX_MOVE_RANK)
        return 1.00f + (clamped - 1) * 0.08f
    }

    fun moveRank(owned: OwnedRanger?, moveSlot: Int): Int =
        (owned?.moveRanks?.get(moveSlot.toString())?.toInt() ?: 1).coerceIn(1, MAX_MOVE_RANK)

    fun gemCount(profile: PlayerProfile, color: GemColor, tier: GemTier): Long =
        profile.colorGems[color.crystalKey(tier)] ?: 0L

    fun starterColorGems(): Map<String, Long> = mapOf(
        GemColor.RED.crystalKey(GemTier.SMALL) to 4L,
        GemColor.GREEN.crystalKey(GemTier.SMALL) to 4L,
        GemColor.BLUE.crystalKey(GemTier.SMALL) to 4L,
        GemColor.GOLD.crystalKey(GemTier.SMALL) to 2L,
        GemColor.BLACK.crystalKey(GemTier.SMALL) to 2L,
        GemColor.YELLOW.crystalKey(GemTier.SMALL) to 2L,
    )
}

enum class MoveStyle(val label: String, val shortLabel: String) {
    MELEE("Melee", "MELEE"),
    RANGED("Ranged", "RANGED"),
    SUPPORT("Support", "SUPP"),
}

/**
 * Tactical grid reach rules on the 6v6 (3x2 per side) battlefield.
 * Slots 0, 1, 2 = Front Column (Top, Mid, Bot).
 * Slots 3, 4, 5 = Back Column (Top, Mid, Bot).
 */
enum class MoveRange(
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    MELEE_FRONT(
        label = "Front Row",
        shortLabel = "FRONT",
        description = "Strikes Frontline targets (reaches Backline once Frontline is broken).",
    ),
    MELEE_PIERCE(
        label = "Row Pierce",
        shortLabel = "PIERCE",
        description = "Strikes target and pierces through to the enemy directly behind them.",
    ),
    RANGED_ANY(
        label = "Any Tile",
        shortLabel = "ANY",
        description = "Targets any Frontline or Backline enemy anywhere on the 6-slot grid.",
    ),
    RANGED_ROW(
        label = "Full Lane",
        shortLabel = "LANE",
        description = "Blasts both Front and Back slots along the target's horizontal lane.",
    ),
    RANGED_COLUMN(
        label = "Full Column",
        shortLabel = "COL",
        description = "Sweeps all 3 enemies in the target's Front or Back column.",
    ),
    ALL_ENEMIES(
        label = "All Grid",
        shortLabel = "ALL 6",
        description = "Overwhelms every living opponent across the entire 6-tile formation.",
    ),
    ALLY_SINGLE(
        label = "Any Ally",
        shortLabel = "ALLY",
        description = "Enhances any living ally regardless of team alignment (extra bonus on same-team allies).",
    ),
    ALLY_ALL(
        label = "All Allies",
        shortLabel = "SQUAD",
        description = "Enhances every living ally on the grid (extra bonus on same-team allies).",
    );

    val isAllyTargeting: Boolean
        get() = this == ALLY_SINGLE || this == ALLY_ALL
}

/**
 * Distinct visual choreography profiles for each Ranger's unique Grid Power attack.
 */
enum class GridPowerVfxStyle(val label: String) {
    TYRANNO_FLARE("Tyranno Flare"),
    DRAGON_RESONANCE("Dragon Resonance"),
    TRICERA_ARC("Tricera Ion Arc"),
    TEMPLE_GALE("Temple Gale"),
    WHITE_TIGER_BEAM("White Tiger Surge"),
    PTERA_VOLLEY("Ptera Aero Volley"),
    TRIASSIC_ERUPTION("Tyranno Eruption"),
    BRACHIO_QUAKE("Brachio Quake"),
    SONIC_SCREAM("Sonic Scream"),
    DRAGO_QUILLS("Drago Quill Barrage"),
    DELTA_ENFORCER("Delta Enforcer"),
    JUDGMENT_EXECUTION("Judgment Execution"),
    AEGIS_CONTAINMENT("Aegis Containment"),
    PSYCHOMETRIC_PULSE("Psychometric Pulse"),
    FIRESTORM_CYCLONE("Wind Hawk Cyclone"),
    DOLPHIN_TIDAL_VORTEX("Dolphin Tidal Vortex"),
    CRIMSON_BEETLE_HORN("Crimson Beetle Horn"),
    MEGAVOLT_SURGE("Megavolt Surge"),
    LION_FISSURE("Lion Fissure"),
    SAMURAI_SHREDDER("Samurai Shredder"),
    PHOENIX_INFERNO("Phoenix Inferno"),
    SOLARIS_SANCTUARY("Solaris Sanctuary"),
    VERDANT_WRATH("Verdant Wrath"),
    TIDAL_DELUGE("Tidal Deluge"),
    ASTRO_OVERDRIVE("Astro Overdrive"),
    SPIRAL_VORTEX("Spiral Vortex"),
    LUNAR_PHALANX("Lunar Phalanx"),
    SUPER_SILVER_NOVA("Super Silver Nova"),
    AQUITAR_TIDE("Aquitar Tide"),
    SHOGUN_BLAZE("Shogun Blaze"),
    HYDRO_MATRIX("Hydro Matrix"),
    PRISM_LANCE("Prism Lance"),
    ABYSSAL_MIRAGE("Abyssal Mirage"),
    WOLF_SPIRIT_HOWL("Wolf Spirit Howl"),
    ZEO_SOVEREIGN("Zeo Sovereign"),
    AURIC_CONQUEROR_SLASH("Conqueror's Seal"),
    TURBO_IGNITION("Turbo Ignition"),
    MOUNTAIN_DRIFT("Mountain Drift"),
    DESERT_SIEGE("Desert Siege"),
    DUNE_OVERDRIVE("Dune Overdrive"),
    SLIPSTREAM_GALE("Slipstream Gale"),
    CENTURION_DECREE("Centurion Decree"),
    TURTLE_JADE_FORTRESS("Tectonic Jade Fortress"),
    HEAVENLY_FIRE_DRAGON("Heavenly Fire Dragon Wave"),
    STAR_SLINGER_ORBIT("Star Slinger Orbit"),
    SATELLITE_TELEMETRY_NOVA("Satellite Telemetry Nova"),
    ORION_CONDOR_GALE("Orion Condor Gale"),
    TITANIUM_SOLAR_LASER("Titanium Solar Laser"),
    TIME_STRIKE("Time Strike"),
    POWER_RUBY_BEAM("Power Ruby Beam"),
    MAGNA_BLASTER_CANNON("Magna Blaster Final Shot"),
}

/**
 * Individual Ranger core move definition (exactly 3 Core Moves per Ranger:
 * 2 bespoke identity moves + 1 unique Grid Power attack in slot 2).
 */
data class RangerMoveDef(
    val id: String,
    val slotIndex: Int,
    val name: String,
    val style: MoveStyle,
    val range: MoveRange,
    val epCost: Int,
    val epGain: Int,
    val multiplier: Float,
    val hitCount: Int = 1,
    val unlockStars: Int = 1,
    val statusEffect: StatusEffectType? = null,
    val statusDuration: Int = 0,
    val healTeamPercent: Float = 0f,
    val supportKind: SupportKind? = null,
    val supportAffixes: List<SupportAffixDef> = emptyList(),
    val description: String,
    val isGridPower: Boolean = false,
    val gridPowerVfxStyle: GridPowerVfxStyle? = null,
    val teamBuffStatus: StatusEffectType? = null,
    val teamBuffDuration: Int = 0,
    val teamBarrierPercent: Float = 0f,
    val teamEpBonus: Int = 0,
    val cleanseTeamDebuffs: Boolean = false,
    val armorIgnorePct: Float = 0f,
    val enemyEpDrain: Int = 0,
    val critBonusPct: Int = 0,
    val bonusUltEnergy: Int = 0,
) {
    val isSupport: Boolean
        get() = style == MoveStyle.SUPPORT

    val isAoe: Boolean
        get() = range == MoveRange.ALL_ENEMIES ||
            range == MoveRange.RANGED_COLUMN ||
            range == MoveRange.RANGED_ROW ||
            range == MoveRange.MELEE_PIERCE ||
            range == MoveRange.ALLY_ALL
}

data class GridUnitSlotInfo(
    val index: Int,
    val gridSlot: Int,
    val isAlive: Boolean,
)

/**
 * Pure deterministic 6v6 tactical grid math for formations, slot placement,
 * melee frontline blocking, ranged sniping, lane/column sweeps, and multi-hit splits.
 */
object TacticalGridEngine {
    const val MAX_SQUAD_SIZE: Int = 6
    const val TOTAL_SLOTS: Int = 6

    fun isFrontSlot(slot: Int): Boolean = slot in 0..2
    fun isBackSlot(slot: Int): Boolean = slot in 3..5
    fun laneRow(slot: Int): Int = slot.coerceIn(0, 5) % 3

    fun slotLabel(slot: Int): String = when (slot.coerceIn(0, 5)) {
        0 -> "Front Top"
        1 -> "Front Mid"
        2 -> "Front Bot"
        3 -> "Back Top"
        4 -> "Back Mid"
        else -> "Back Bot"
    }

    fun slotShortCode(slot: Int): String = when (slot.coerceIn(0, 5)) {
        0 -> "F1"
        1 -> "F2"
        2 -> "F3"
        3 -> "B1"
        4 -> "B2"
        else -> "B3"
    }

    /**
     * Ensures every squad member (up to 6) has a distinct grid slot 0..5 while preserving
     * player-selected positions in [savedFormation].
     */
    fun normalizeFormation(
        squadIds: List<String>,
        savedFormation: Map<String, Int>,
    ): Map<String, Int> {
        val cleanSquad = squadIds.distinct().take(MAX_SQUAD_SIZE)
        val result = linkedMapOf<String, Int>()
        val usedSlots = mutableSetOf<Int>()

        // Pass 1: preserve valid unique player placements
        cleanSquad.forEach { rangerId ->
            val preferred = savedFormation[rangerId]
            if (preferred != null && preferred in 0 until TOTAL_SLOTS && preferred !in usedSlots) {
                result[rangerId] = preferred
                usedSlots.add(preferred)
            }
        }

        // Pass 2: assign remaining members cleanly (Front Mid, Front Top, Front Bot, Back Mid, Back Top, Back Bot)
        val defaultFillOrder = listOf(1, 0, 2, 4, 3, 5)
        cleanSquad.forEach { rangerId ->
            if (rangerId !in result) {
                val nextSlot = defaultFillOrder.firstOrNull { it !in usedSlots } ?: 0
                result[rangerId] = nextSlot
                usedSlots.add(nextSlot)
            }
        }
        return result
    }

    /**
     * Assigns clean tactical enemy slots for 1..6 enemies so bosses/vanguards hold the Frontline
     * and support/ranged enemies occupy the Backline.
     */
    fun assignEnemySlots(count: Int): List<Int> = when (count.coerceIn(0, TOTAL_SLOTS)) {
        0 -> emptyList()
        1 -> listOf(1)
        2 -> listOf(0, 2)
        3 -> listOf(0, 1, 2)
        4 -> listOf(0, 2, 3, 5)
        5 -> listOf(0, 1, 2, 3, 5)
        else -> listOf(0, 1, 2, 3, 4, 5)
    }

    /**
     * Returns indices in [enemies] that are legally selectable for a move with [range].
     * Melee moves must engage the Frontline while any Frontline enemy stands, whereas
     * Ranged & AoE moves can target across the entire 6-slot enemy grid.
     */
    fun validTargetIndices(
        range: MoveRange,
        enemies: List<GridUnitSlotInfo>,
    ): List<Int> {
        val alive = enemies.filter { it.isAlive }
        if (alive.isEmpty()) return emptyList()
        return when (range) {
            MoveRange.MELEE_FRONT, MoveRange.MELEE_PIERCE -> {
                val frontAlive = alive.filter { isFrontSlot(it.gridSlot) }
                if (frontAlive.isNotEmpty()) frontAlive.map { it.index } else alive.map { it.index }
            }
            MoveRange.RANGED_ANY, MoveRange.RANGED_ROW, MoveRange.RANGED_COLUMN, MoveRange.ALL_ENEMIES,
            MoveRange.ALLY_SINGLE, MoveRange.ALLY_ALL,
            -> {
                alive.map { it.index }
            }
        }
    }

    /**
     * Resolves all target indices affected when executing a move of [range] focused on [selectedIndex].
     */
    fun affectedTargetIndices(
        range: MoveRange,
        selectedIndex: Int,
        enemies: List<GridUnitSlotInfo>,
    ): List<Int> {
        val valid = validTargetIndices(range, enemies)
        if (valid.isEmpty()) return emptyList()
        val primaryIdx = if (selectedIndex in valid) selectedIndex else valid.first()
        val primary = enemies.firstOrNull { it.index == primaryIdx } ?: return listOf(primaryIdx)
        val alive = enemies.filter { it.isAlive }

        return when (range) {
            MoveRange.MELEE_FRONT, MoveRange.RANGED_ANY, MoveRange.ALLY_SINGLE -> listOf(primaryIdx)
            MoveRange.MELEE_PIERCE, MoveRange.RANGED_ROW -> {
                val targetLane = laneRow(primary.gridSlot)
                alive.filter { laneRow(it.gridSlot) == targetLane }
                    .sortedBy { it.gridSlot }
                    .map { it.index }
            }
            MoveRange.RANGED_COLUMN -> {
                val targetFront = isFrontSlot(primary.gridSlot)
                alive.filter { isFrontSlot(it.gridSlot) == targetFront }
                    .sortedBy { it.gridSlot }
                    .map { it.index }
            }
            MoveRange.ALL_ENEMIES, MoveRange.ALLY_ALL -> alive.map { it.index }
        }
    }

    /**
     * Splits a multi-hit move's total damage into [hitCount] distinct hit values that sum cleanly
     * to [totalDamage] with a slightly stronger finishing hit for arcade feel.
     */
    fun splitMultiHitDamage(totalDamage: Int, hitCount: Int): List<Int> {
        val hits = hitCount.coerceAtLeast(1)
        if (hits == 1) return listOf(max(1, totalDamage))
        val safeTotal = max(hits, totalDamage)
        val basePerHit = max(1, (safeTotal * 0.92f / hits).roundToInt())
        val leadHits = List(hits - 1) { basePerHit }
        val remainder = (safeTotal - leadHits.sum()).coerceAtLeast(1)
        return leadHits + remainder
    }
}

/**
 * Earmarked Color-Aligned Crystal Trial mission hosted inside the Events tab.
 */
data class ColorCrystalTrialDef(
    val id: String,
    val color: GemColor,
    val tier: GemTier,
    val title: String,
    val subtitle: String,
    val primaryGemAmount: Int,
    val bonusLowerTierAmount: Int,
    val missionDef: MissionDef,
)

/**
 * Complete catalog of 24 earmarked Color-Aligned Crystal Trials (6 Colors × 4 Purity Tiers:
 * Small, Medium, Large, Super Charged) rendered in the Events tab.
 */
object ColorCrystalTrialCatalog {

    const val MAX_DAILY_RUNS_PER_TRIAL: Int = 3

    fun runsUsedToday(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Int {
        if (profile.dailyResetKey != todayKey) return 0
        return (profile.dailyCrystalTrialRuns[missionId] ?: 0L).toInt().coerceAtLeast(0)
    }

    fun runsRemainingToday(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Int = (MAX_DAILY_RUNS_PER_TRIAL - runsUsedToday(profile, missionId, todayKey)).coerceAtLeast(0)

    fun canRunToday(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Boolean = runsRemainingToday(profile, missionId, todayKey) > 0

    val allTrials: List<ColorCrystalTrialDef> = GemColor.entries.flatMap { gemColor ->
        listOf(
            buildTrial(gemColor, GemTier.SMALL),
            buildTrial(gemColor, GemTier.MEDIUM),
            buildTrial(gemColor, GemTier.LARGE),
            buildTrial(gemColor, GemTier.SUPER_CHARGED),
        )
    }

    fun trialsForColor(color: GemColor): List<ColorCrystalTrialDef> =
        allTrials.filter { it.color == color }

    fun findByMissionId(missionId: String): ColorCrystalTrialDef? =
        allTrials.find { it.missionDef.id == missionId }

    private fun buildTrial(color: GemColor, tier: GemTier): ColorCrystalTrialDef {
        val missionId = "crystal_trial_${color.key}_${tier.key}"
        val factionName = when (color) {
            GemColor.RED -> "Magma Forge"
            GemColor.BLUE -> "Cobalt Spire"
            GemColor.GREEN -> "Dragon Sanctum"
            GemColor.YELLOW -> "Solar Relay"
            GemColor.BLACK -> "Obsidian Rift"
            GemColor.GOLD -> "Aurelia Vault"
        }
        val (recPower, hpScale, atkScale, defScale, primaryCount, bonusLower, coins, passXp) = when (tier) {
            GemTier.SMALL -> TrialNumbers(260, 1.0f, 1.0f, 1.0f, 4, 0, 160, 50)
            GemTier.MEDIUM -> TrialNumbers(420, 1.45f, 1.28f, 1.25f, 3, 2, 260, 75)
            GemTier.LARGE -> TrialNumbers(620, 1.95f, 1.55f, 1.50f, 3, 2, 380, 105)
            GemTier.SUPER_CHARGED -> TrialNumbers(840, 2.55f, 1.82f, 1.75f, 2, 2, 540, 140)
        }

        val enemies = when (tier) {
            GemTier.SMALL -> listOf(
                makeCrystalEnemy("${missionId}_e1", "${color.label} Putty Guard", hpScale, atkScale, defScale, 420, 62, 28, 82, color.accent, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e2", "${color.label} Shard Sentinel", hpScale, atkScale, defScale, 460, 68, 32, 86, color.accent, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e3", "${color.label} Drone", hpScale, atkScale, defScale, 400, 72, 26, 92, CyberCyan, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e4", "${color.label} Striker", hpScale, atkScale, defScale, 440, 74, 30, 90, color.accent, OpponentTier.MINOR),
            )
            GemTier.MEDIUM -> listOf(
                makeCrystalEnemy("${missionId}_e1", "${color.label} Vanguard A", hpScale, atkScale, defScale, 490, 74, 36, 86, color.accent, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e2", "${color.label} Warden", hpScale, atkScale, defScale, 620, 86, 44, 90, MorphinGold, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e3", "${color.label} Vanguard B", hpScale, atkScale, defScale, 490, 74, 36, 88, color.accent, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e4", "${color.label} Sniper", hpScale, atkScale, defScale, 460, 88, 30, 96, CyberCyan, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e5", "${color.label} Channeler", hpScale, atkScale, defScale, 480, 84, 34, 94, ShadowViolet, OpponentTier.MINOR),
            )
            GemTier.LARGE -> listOf(
                makeCrystalEnemy("${missionId}_e1", "${color.label} Heavy Bulwark", hpScale, atkScale, defScale, 600, 82, 48, 86, color.accent, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e2", "${color.label} Prism Knight", hpScale, atkScale, defScale, 680, 92, 52, 92, MorphinGold, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e3", "${color.label} Heavy Shield", hpScale, atkScale, defScale, 600, 82, 48, 88, color.accent, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e4", "${color.label} Arc Marksman", hpScale, atkScale, defScale, 520, 98, 36, 102, CyberCyan, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e5", "${color.label} Hex Weaver", hpScale, atkScale, defScale, 540, 94, 40, 100, ShadowViolet, OpponentTier.MINOR),
                makeCrystalEnemy("${missionId}_e6", "${color.label} Beam Turret", hpScale, atkScale, defScale, 520, 100, 38, 98, color.accent, OpponentTier.MINOR),
            )
            GemTier.SUPER_CHARGED -> listOf(
                makeCrystalEnemy("${missionId}_e1", "${color.label} Titan Guard A", hpScale, atkScale, defScale, 660, 92, 54, 90, color.accent, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e2", "${color.label} Overlord Core", hpScale, atkScale, defScale, 820, 108, 60, 98, MorphinGold, OpponentTier.BOSS),
                makeCrystalEnemy("${missionId}_e3", "${color.label} Titan Guard B", hpScale, atkScale, defScale, 660, 92, 54, 92, color.accent, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e4", "${color.label} Hyper Sniper", hpScale, atkScale, defScale, 560, 106, 42, 108, CyberCyan, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e5", "${color.label} Morphin Acolyte", hpScale, atkScale, defScale, 580, 104, 44, 105, ShadowViolet, OpponentTier.MAJOR),
                makeCrystalEnemy("${missionId}_e6", "${color.label} Prism Cannon", hpScale, atkScale, defScale, 560, 110, 42, 104, RangerBlack, OpponentTier.MAJOR),
            )
        }

        val missionDef = MissionDef(
            id = missionId,
            title = "${color.label} ${tier.label} Trial",
            subtitle = "$factionName • Earmarked ${color.label} ${tier.shortLabel} Crystal Raid (${enemies.size} Foes)",
            isEvent = true,
            isZordMission = false,
            recommendedPower = recPower,
            enemies = enemies,
            giantBoss = null,
            rewardCoins = coins,
            rewardCrystals = 10 + tier.tierIndex * 5,
            rewardKeys = 0,
            rewardPassXp = passXp,
            rewardAlloys = 0,
            rewardShardTargetId = "",
            rewardShardAmount = 0,
            isZordShardReward = false,
            rewardGemColor = color,
            rewardGemTier = tier,
            rewardGemAmount = primaryCount,
            bonusLowerTierGemAmount = bonusLower,
        )

        return ColorCrystalTrialDef(
            id = missionId,
            color = color,
            tier = tier,
            title = "${tier.label} — $factionName",
            subtitle = "6v6 Grid • ${enemies.size} Enemies • Rec. PWR $recPower",
            primaryGemAmount = primaryCount,
            bonusLowerTierAmount = bonusLower,
            missionDef = missionDef,
        )
    }

    private fun makeCrystalEnemy(
        id: String,
        name: String,
        hpScale: Float,
        atkScale: Float,
        defScale: Float,
        baseHp: Int,
        baseAtk: Int,
        baseDef: Int,
        spd: Int,
        color: Color,
        tier: OpponentTier,
    ): EnemyTemplate = EnemyTemplate(
        id = id,
        name = name,
        isGiant = false,
        hp = (baseHp * hpScale).roundToInt(),
        atk = (baseAtk * atkScale).roundToInt(),
        def = (baseDef * defScale).roundToInt(),
        spd = spd,
        color = color,
        tier = tier,
    )

    private data class TrialNumbers(
        val recPower: Int,
        val hpScale: Float,
        val atkScale: Float,
        val defScale: Float,
        val primaryCount: Int,
        val bonusLower: Int,
        val coins: Int,
        val passXp: Int,
    )
}
