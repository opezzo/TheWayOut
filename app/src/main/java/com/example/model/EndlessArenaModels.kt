package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Endless Roguelite Survival Arena Engine for BOTH:
 * 1. Solo Arena (`APEX_ARENA` — 1 Ranger, NO Zords)
 * 2. Three-Ranger Arena (`STANDARD_ARENA` — 3 Rangers)
 *
 * Continuous single-run survival:
 * - Defeating an enemy group teleports/deploys the next wave directly into the SAME combat instance.
 * - Preserves active HP, EP, buffs, Ultimate energy, and accumulated roguelite perks across waves.
 * - Pauses at regular perk milestones (every 2 cleared waves) to present 3 randomized perks from
 *   distinct Solo vs Three-Ranger perk pools.
 * - Rolls percentage-based drops from the ENTIRE eligible Spec Ops weapon collection at qualifying
 *   perk milestones (Wave 4, 6, 8, ...), scaling drop chance deeper in the run.
 * - Black Saba drops ONLY in Solo Arena via its own independent percentage drop chance.
 * - Finalizes scaled survival rewards once when the run ends via [SecureRewardClaimEngine].
 */
enum class EndlessArenaKind(val key: String, val title: String, val maxRangers: Int, val allowZords: Boolean) {
    SOLO("solo", "Solo Spec Ops Arena", 1, false),
    THREE_RANGER("trio", "Three-Ranger Spec Ops Arena", 3, true);

    val shortLabel: String
        get() = if (this == SOLO) "SOLO ARENA" else "TRIO ARENA"
}

enum class ArenaPerkCategory(val label: String, val accent: Color) {
    SUSTAIN("SUSTAIN", DragonEmerald),
    DEFENSE("DEFENSE", CyberCyan),
    OFFENSE("OFFENSE", RangerCrimson),
    UTILITY("UTILITY", MorphinGold),
    TEAM_SYNERGY("SYNERGY", ShadowViolet),
    TACTICAL_SWITCH("TACTICAL", CyberCyan),
}

data class ArenaRoguelitePerkDef(
    val id: String,
    val arenaKind: EndlessArenaKind,
    val name: String,
    val category: ArenaPerkCategory,
    val description: String,
    val rawAtkBonusPct: Float = 0f,
    val rawDefBonusPct: Float = 0f,
    val rawMaxHpBonusPct: Float = 0f,
    val rawSpdBonusFlat: Int = 0,
    val rawCritBonusPct: Int = 0,
    val rawLifestealPct: Float = 0f,
    val rawArmorPiercePct: Float = 0f,
    val rawTurnEpRegen: Int = 0,
    val rawWaveEndHealPct: Float = 0f,
    val rawWaveStartShieldPct: Float = 0f,
    val rawComboGaugeBonus: Int = 0,
) {
    /** Every individual additive stat perk strictly obeys FLOOR(original * 0.75). */
    val effectiveAtkPct: Float get() = StatRebalanceRules.floorAdditivePct(rawAtkBonusPct)
    val effectiveDefPct: Float get() = StatRebalanceRules.floorAdditivePct(rawDefBonusPct)
    val effectiveMaxHpPct: Float get() = StatRebalanceRules.floorAdditivePct(rawMaxHpBonusPct)
    val effectiveSpdFlat: Int get() = StatRebalanceRules.floorAdditiveInt(rawSpdBonusFlat)
    val effectiveCritPct: Int get() = StatRebalanceRules.floorAdditiveInt(rawCritBonusPct)
    val effectiveLifestealPct: Float get() = StatRebalanceRules.floorAdditivePct(rawLifestealPct)
    val effectiveArmorPiercePct: Float get() = StatRebalanceRules.floorAdditivePct(rawArmorPiercePct)
    val effectiveTurnEpRegen: Int get() = StatRebalanceRules.floorAdditiveInt(rawTurnEpRegen)
    val effectiveWaveEndHealPct: Float get() = StatRebalanceRules.floorAdditivePct(rawWaveEndHealPct)
    val effectiveWaveStartShieldPct: Float get() = StatRebalanceRules.floorAdditivePct(rawWaveStartShieldPct)
    val effectiveComboGaugeBonus: Int get() = StatRebalanceRules.floorAdditiveInt(rawComboGaugeBonus)

    // UI & CombatViewModel convenience aliases (always backed by rebalanced effective values)
    val accentColor: Color get() = category.accent
    val summary: String get() = description
    val atkBonusPct: Float get() = effectiveAtkPct
    val defBonusPct: Float get() = effectiveDefPct
    val maxHpBonusPct: Float get() = effectiveMaxHpPct
    val spdBonus: Int get() = effectiveSpdFlat
    val critBonusPct: Int get() = effectiveCritPct
    val lifestealPct: Float get() = effectiveLifestealPct
    val armorPiercePct: Float get() = effectiveArmorPiercePct
    val epPerTurnBonus: Int get() = effectiveTurnEpRegen
    val instantHealPct: Float get() = effectiveWaveEndHealPct
    val shieldPct: Float get() = effectiveWaveStartShieldPct
    val comboGaugeOnWaveClear: Int get() = effectiveComboGaugeBonus
}

data class EndlessArenaWaveSpec(
    val waveNumber: Int,
    val isEliteWave: Boolean,
    val isBossMilestone: Boolean,
    val targetPowerRating: Int,
    val bannerTitle: String,
    val enemies: List<EnemyTemplate>,
) {
    val title: String get() = bannerTitle
    val isEliteMilestone: Boolean get() = isEliteWave
}

data class EndlessArenaFinalRewards(
    val runId: String,
    val arenaKind: EndlessArenaKind,
    val wavesCleared: Int,
    val bossesDefeated: Int,
    val specOpsCrystals: Long,
    val powerCoins: Int,
    val upgradeCores: Int,
    val zordAlloys: Int,
    val passXp: Int,
    val earnedWeaponIds: List<String>,
)

object EndlessArenaCatalog {

    const val PERK_MILESTONE_INTERVAL: Int = 2
    const val FIRST_WEAPON_DROP_MILESTONE_WAVE: Int = 4

    /** Distinct SOLO Arena Roguelite Perk Pool (Survivability, Self-Sustain, Defense, Individual Damage/Utility). */
    val soloPerkPool: List<ArenaRoguelitePerkDef> = listOf(
        ArenaRoguelitePerkDef("solo_perk_nano_siphon", EndlessArenaKind.SOLO, "Vampiric Morphin Core", ArenaPerkCategory.SUSTAIN, "Restore HP equal to +10% of attack damage dealt (rebalanced +7%).", rawLifestealPct = 0.10f),
        ArenaRoguelitePerkDef("solo_perk_field_mend", EndlessArenaKind.SOLO, "Post-Wave Field Med", ArenaPerkCategory.SUSTAIN, "Recover +20% Max HP immediately after clearing each wave (rebalanced +15%).", rawWaveEndHealPct = 0.20f),
        ArenaRoguelitePerkDef("solo_perk_aegis_cell", EndlessArenaKind.SOLO, "Auto-Barrier Matrix", ArenaPerkCategory.DEFENSE, "Generate a protective Barrier equal to +20% Max HP at every new wave (rebalanced +15%).", rawWaveStartShieldPct = 0.20f),
        ArenaRoguelitePerkDef("solo_perk_titan_plating", EndlessArenaKind.SOLO, "Reinforced Suit Plating", ArenaPerkCategory.DEFENSE, "Increase Defense, Ranged Defense & Special Defense by +20% (rebalanced +15%).", rawDefBonusPct = 0.20f),
        ArenaRoguelitePerkDef("solo_perk_vital_frame", EndlessArenaKind.SOLO, "Endurance Exo-Frame", ArenaPerkCategory.SUSTAIN, "Boost Max HP by +20% (rebalanced +15%) and heal immediately.", rawMaxHpBonusPct = 0.20f),
        ArenaRoguelitePerkDef("solo_perk_duelist_edge", EndlessArenaKind.SOLO, "Lone Wolf Overclock", ArenaPerkCategory.OFFENSE, "Increase Attack, Ranged Attack & Special Attack by +20% (rebalanced +15%).", rawAtkBonusPct = 0.20f),
        ArenaRoguelitePerkDef("solo_perk_precision_optics", EndlessArenaKind.SOLO, "Apex Visor Lock", ArenaPerkCategory.OFFENSE, "Increase Crit Rate by +12% (rebalanced +9%) and Armor Pierce by +10% (rebalanced +7%).", rawCritBonusPct = 12, rawArmorPiercePct = 0.10f),
        ArenaRoguelitePerkDef("solo_perk_kinetic_thrusters", EndlessArenaKind.SOLO, "Kinetic Boosters", ArenaPerkCategory.UTILITY, "Increase Speed by +16 (rebalanced +12) for faster turn cycles.", rawSpdBonusFlat = 16),
        ArenaRoguelitePerkDef("solo_perk_ep_reactor", EndlessArenaKind.SOLO, "Perpetual EP Cell", ArenaPerkCategory.UTILITY, "Regenerate +12 EP every turn (rebalanced +9 EP/turn).", rawTurnEpRegen = 12),
        ArenaRoguelitePerkDef("solo_perk_armor_shred", EndlessArenaKind.SOLO, "Tungsten Breacher Rounds", ArenaPerkCategory.OFFENSE, "Ignore +16% enemy Defense (rebalanced +12%) and +12% Attack (rebalanced +9%).", rawArmorPiercePct = 0.16f, rawAtkBonusPct = 0.12f),
        ArenaRoguelitePerkDef("solo_perk_second_wind", EndlessArenaKind.SOLO, "Emergency Stasis Surge", ArenaPerkCategory.SUSTAIN, "Heal +16% Max HP between waves (rebalanced +12%) and gain +12% Defense (rebalanced +9%).", rawWaveEndHealPct = 0.16f, rawDefBonusPct = 0.12f),
        ArenaRoguelitePerkDef("solo_perk_executioner", EndlessArenaKind.SOLO, "Tactical Executioner", ArenaPerkCategory.OFFENSE, "Gain +16% Attack (rebalanced +12%) and +8% Crit Rate (rebalanced +6%).", rawAtkBonusPct = 0.16f, rawCritBonusPct = 8),
    )

    /** Distinct THREE-RANGER Arena Roguelite Perk Pool (Team Synergy, Rotation/Switching, Team Buffs, Team Survivability). */
    val threeRangerPerkPool: List<ArenaRoguelitePerkDef> = listOf(
        ArenaRoguelitePerkDef("trio_perk_united_surge", EndlessArenaKind.THREE_RANGER, "United Grid Surge", ArenaPerkCategory.TEAM_SYNERGY, "Gain +24 Combo Gauge after every wave (rebalanced +18) and +12% Squad Attack (rebalanced +9%).", rawComboGaugeBonus = 24, rawAtkBonusPct = 0.12f),
        ArenaRoguelitePerkDef("trio_perk_squad_aegis", EndlessArenaKind.THREE_RANGER, "Triad Aegis Field", ArenaPerkCategory.TEAM_SYNERGY, "All 3 Rangers receive a +16% Max HP Barrier at the start of every wave (rebalanced +12%).", rawWaveStartShieldPct = 0.16f),
        ArenaRoguelitePerkDef("trio_perk_shared_medbay", EndlessArenaKind.THREE_RANGER, "Squad Med-Pulse", ArenaPerkCategory.SUSTAIN, "All surviving Rangers recover +16% Max HP after each wave (rebalanced +12%).", rawWaveEndHealPct = 0.16f),
        ArenaRoguelitePerkDef("trio_perk_flank_relay", EndlessArenaKind.THREE_RANGER, "Tactical Relay Tempo", ArenaPerkCategory.TACTICAL_SWITCH, "All Rangers gain +12 Speed (rebalanced +9) and +8 EP regeneration/turn (rebalanced +6).", rawSpdBonusFlat = 12, rawTurnEpRegen = 8),
        ArenaRoguelitePerkDef("trio_perk_crossfire", EndlessArenaKind.THREE_RANGER, "Coordinated Crossfire", ArenaPerkCategory.TEAM_SYNERGY, "Squad gains +16% Attack & Special Attack (rebalanced +12%) and +8% Armor Pierce (rebalanced +6%).", rawAtkBonusPct = 0.16f, rawArmorPiercePct = 0.08f),
        ArenaRoguelitePerkDef("trio_perk_phalanx_wall", EndlessArenaKind.THREE_RANGER, "Vanguard Phalanx Link", ArenaPerkCategory.DEFENSE, "Squad gains +20% Defense (rebalanced +15%) and +12% Max HP (rebalanced +9%).", rawDefBonusPct = 0.20f, rawMaxHpBonusPct = 0.12f),
        ArenaRoguelitePerkDef("trio_perk_sync_focus", EndlessArenaKind.THREE_RANGER, "Synchronized Targeting", ArenaPerkCategory.TEAM_SYNERGY, "All Rangers gain +12% Crit Rate (rebalanced +9%) and +16 Combo Gauge per wave (rebalanced +12).", rawCritBonusPct = 12, rawComboGaugeBonus = 16),
        ArenaRoguelitePerkDef("trio_perk_siphon_link", EndlessArenaKind.THREE_RANGER, "Morphin Resonance Drain", ArenaPerkCategory.SUSTAIN, "All Rangers gain +8% Lifesteal (rebalanced +6%) on every strike.", rawLifestealPct = 0.08f),
        ArenaRoguelitePerkDef("trio_perk_breaker_formation", EndlessArenaKind.THREE_RANGER, "Breacher Formation", ArenaPerkCategory.TACTICAL_SWITCH, "All Rangers gain +16% Armor Pierce (rebalanced +12%) and +8 Speed (rebalanced +6).", rawArmorPiercePct = 0.16f, rawSpdBonusFlat = 8),
        ArenaRoguelitePerkDef("trio_perk_overcharge_conduit", EndlessArenaKind.THREE_RANGER, "Tri-Conduit Battery", ArenaPerkCategory.TEAM_SYNERGY, "Squad regenerates +12 EP every turn (rebalanced +9) and starts each wave with +12% Shield (rebalanced +9%).", rawTurnEpRegen = 12, rawWaveStartShieldPct = 0.12f),
        ArenaRoguelitePerkDef("trio_perk_fortitude_oath", EndlessArenaKind.THREE_RANGER, "Ranger Oath Fortitude", ArenaPerkCategory.DEFENSE, "All Rangers gain +20% Max HP (rebalanced +15%) and immediate +12% wave healing (rebalanced +9%).", rawMaxHpBonusPct = 0.20f, rawWaveEndHealPct = 0.12f),
        ArenaRoguelitePerkDef("trio_perk_apex_volley", EndlessArenaKind.THREE_RANGER, "Coordinated Finisher", ArenaPerkCategory.OFFENSE, "All Rangers gain +20% Attack/Ranged/Special (rebalanced +15%).", rawAtkBonusPct = 0.20f),
    )

    fun perkPoolFor(kind: EndlessArenaKind): List<ArenaRoguelitePerkDef> = when (kind) {
        EndlessArenaKind.SOLO -> soloPerkPool
        EndlessArenaKind.THREE_RANGER -> threeRangerPerkPool
    }

    fun perkById(id: String): ArenaRoguelitePerkDef? =
        (soloPerkPool + threeRangerPerkPool).firstOrNull { it.id == id }

    fun rollThreePerkChoices(
        kind: EndlessArenaKind,
        waveNumber: Int,
        seedSalt: Long = System.nanoTime(),
    ): List<ArenaRoguelitePerkDef> {
        val pool = perkPoolFor(kind)
        val rng = Random(seedSalt xor (waveNumber * 7919L))
        return pool.shuffled(rng).take(3)
    }

    fun rollThreePerkChoices(
        kind: EndlessArenaKind,
        alreadyChosenPerkIds: List<String>,
        seedSalt: Long = System.nanoTime(),
    ): List<ArenaRoguelitePerkDef> {
        val pool = perkPoolFor(kind)
        val unchosen = pool.filter { it.id !in alreadyChosenPerkIds }
        val candidates = if (unchosen.size >= 3) unchosen else pool
        val rng = Random(seedSalt xor (alreadyChosenPerkIds.size * 7919L))
        return candidates.shuffled(rng).take(3)
    }

    fun isPerkMilestoneWave(clearedWave: Int): Boolean =
        clearedWave > 0 && clearedWave % PERK_MILESTONE_INTERVAL == 0

    fun isQualifyingWeaponDropMilestone(clearedWave: Int): Boolean =
        isPerkMilestoneWave(clearedWave) && clearedWave >= FIRST_WEAPON_DROP_MILESTONE_WAVE

    fun isWeaponDropMilestoneWave(clearedWave: Int): Boolean =
        isQualifyingWeaponDropMilestone(clearedWave)

    /**
     * Percentage drop chance for ANY eligible weapon from the Spec Ops collection
     * at a qualifying perk milestone — increases with survival depth.
     */
    fun generalSpecOpsWeaponDropChancePct(clearedWave: Int): Double {
        if (!isQualifyingWeaponDropMilestone(clearedWave)) return 0.0
        val milestoneIndex = (clearedWave - FIRST_WEAPON_DROP_MILESTONE_WAVE) / PERK_MILESTONE_INTERVAL
        return (6.0 + milestoneIndex * 2.5).coerceAtMost(35.0)
    }

    /**
     * Independent percentage drop chance for BLACK SABA — STRICTLY Solo Arena ONLY!
     * Returns 0.0 for Three-Ranger Arena under all circumstances.
     */
    fun blackSabaDropChancePct(kind: EndlessArenaKind, clearedWave: Int): Double {
        if (kind != EndlessArenaKind.SOLO) return 0.0
        if (!isQualifyingWeaponDropMilestone(clearedWave)) return 0.0
        val milestoneIndex = (clearedWave - FIRST_WEAPON_DROP_MILESTONE_WAVE) / PERK_MILESTONE_INTERVAL
        return (4.0 + milestoneIndex * 2.0).coerceAtMost(22.0)
    }

    /**
     * Rolls milestone Spec Ops weapon drops cleanly:
     * - Both Arenas can roll from the ENTIRE general 18-weapon Spec Ops collection (NOT mission-specific).
     * - ONLY Solo Arena can roll Black Saba on its own independent percentage channel.
     * - Prefers unowned weapons when a drop succeeds.
     */
    fun rollMilestoneWeaponDrops(
        kind: EndlessArenaKind,
        clearedWave: Int,
        alreadyOwnedOrDroppedIds: Set<String>,
        rng: Random = Random.Default,
    ): List<String> {
        if (!isQualifyingWeaponDropMilestone(clearedWave)) return emptyList()
        val drops = mutableListOf<String>()

        // 1. General Spec Ops collection roll (both Solo and Three-Ranger Arena)
        val generalChance = generalSpecOpsWeaponDropChancePct(clearedWave)
        if (rng.nextDouble(100.0) < generalChance) {
            val pool = SpecialOpsWeaponCatalog.arenaGeneralWeaponPool()
            val unowned = pool.filter { it.id !in alreadyOwnedOrDroppedIds }
            val chosen = (unowned.ifEmpty { pool }).random(rng)
            drops += chosen.id
        }

        // 2. Solo Arena ONLY: independent Black Saba drop roll
        if (kind == EndlessArenaKind.SOLO && SpecialOpsWeaponCatalog.BLACK_SABA_ID !in alreadyOwnedOrDroppedIds) {
            val sabaChance = blackSabaDropChancePct(kind, clearedWave)
            if (rng.nextDouble(100.0) < sabaChance) {
                drops += SpecialOpsWeaponCatalog.BLACK_SABA_ID
            }
        }
        return drops.distinct()
    }

    fun rollMilestoneWeaponDrops(
        kind: EndlessArenaKind,
        waveNumber: Int,
        alreadyUnlockedWeaponIds: Set<String>,
        rng: Random = Random.Default,
        @Suppress("UNUSED_PARAMETER") unusedMarker: Boolean = true,
    ): List<String> = rollMilestoneWeaponDrops(
        kind = kind,
        clearedWave = waveNumber,
        alreadyOwnedOrDroppedIds = alreadyUnlockedWeaponIds,
        rng = rng,
    )

    private val standardFodderPool: List<EnemyTemplate> = listOf(
        EnemyTemplate("arena_putty", "Spec Ops Putty Enforcer", false, 1180, 145, 72, 86, Color(0xFF94A3B8), OpponentTier.MINOR),
        EnemyTemplate("arena_cog", "Lunar Cog Trooper", false, 1260, 152, 82, 84, Color(0xFF64748B), OpponentTier.MINOR),
        EnemyTemplate("arena_krybot", "Krybot Suppressor", false, 1220, 158, 76, 92, CyberCyan, OpponentTier.MINOR),
        EnemyTemplate("arena_tyrannodrone", "Tyrannodrone Stalker", false, 1340, 162, 80, 94, Color(0xFFDC2626), OpponentTier.MINOR),
        EnemyTemplate("arena_kelzak", "Kelzak Shadow Scout", false, 1190, 166, 70, 98, ShadowViolet, OpponentTier.MINOR),
        EnemyTemplate("arena_styxoid", "Styxoid Vanguard", false, 1310, 155, 84, 88, DragonEmerald, OpponentTier.MINOR),
    )

    private val eliteEnemyPool: List<EnemyTemplate> = listOf(
        EnemyTemplate("arena_tenga", "Tenga Sky Striker", false, 1980, 210, 108, 104, ShadowViolet, OpponentTier.MAJOR),
        EnemyTemplate("arena_zeltrax", "Zeltrax Vanguard", false, 2240, 232, 118, 106, MorphinGold, OpponentTier.MAJOR),
        EnemyTemplate("arena_koragg", "Koragg Dark Knight", false, 2380, 238, 126, 102, ShadowViolet, OpponentTier.MAJOR),
        EnemyTemplate("arena_necrolai", "Necrolai Night-Blade", false, 2060, 225, 104, 112, Color(0xFFEC4899), OpponentTier.MAJOR),
        EnemyTemplate("arena_gasket", "Prince Gasket Striker", false, 2290, 236, 122, 105, Color(0xFFF59E0B), OpponentTier.MAJOR),
    )

    private val bossEnemyPool: List<EnemyTemplate> = listOf(
        EnemyTemplate("arena_boss_goldar", "Goldar Overlord", false, 3650, 285, 148, 104, MorphinGold, OpponentTier.BOSS),
        EnemyTemplate("arena_boss_mondo", "King Mondo Prime", false, 3950, 298, 162, 98, Color(0xFFF59E0B), OpponentTier.BOSS),
        EnemyTemplate("arena_boss_mesogog", "Mesogog Apex", false, 3780, 305, 150, 108, RangerCrimson, OpponentTier.BOSS),
        EnemyTemplate("arena_boss_morticon", "Morticon Dreadlord", false, 4120, 312, 168, 96, ShadowViolet, OpponentTier.BOSS),
    )

    /**
     * Generates the next wave seamlessly inside the SAME continuous survival combat instance.
     * Progressive enemy PR, progressive composition difficulty, and elite (every 3 waves)
     * & boss (every 5 waves) milestones.
     */
    fun generateWave(
        kind: EndlessArenaKind,
        waveNumber: Int,
        weekKey: String,
    ): EndlessArenaWaveSpec {
        val safeWave = waveNumber.coerceAtLeast(1)
        val isBoss = safeWave % 5 == 0
        val isElite = !isBoss && safeWave % 3 == 0
        val rng = Random((weekKey.hashCode().toLong() shl 16) xor (safeWave * 31337L) xor kind.ordinal.toLong())

        // Progressive scaling — Solo tunes enemy count & base scaling for 1 Ranger while still demanding mastery
        val basePr = if (kind == EndlessArenaKind.SOLO) 3_600 else 6_800
        val waveMultiplier = 1f + (safeWave - 1) * 0.22f + ((safeWave - 1) / 5) * 0.28f
        val targetPr = (basePr * waveMultiplier * if (isBoss) 1.25f else if (isElite) 1.12f else 1.0f).roundToInt()

        val enemyCount = when {
            kind == EndlessArenaKind.SOLO && isBoss -> 2
            kind == EndlessArenaKind.SOLO -> if (safeWave >= 6) 3 else 2
            isBoss -> 3
            safeWave >= 7 -> 4
            else -> 3
        }

        val templates = mutableListOf<EnemyTemplate>()
        if (isBoss) {
            val boss = bossEnemyPool[(safeWave / 5 - 1) % bossEnemyPool.size]
            templates += boss.copy(id = "${boss.id}_w$safeWave")
            for (i in 1 until enemyCount) {
                val guard = if (safeWave >= 10) eliteEnemyPool.random(rng) else standardFodderPool.random(rng)
                templates += guard.copy(id = "${guard.id}_w${safeWave}_$i")
            }
        } else if (isElite) {
            val eliteCount = if (kind == EndlessArenaKind.SOLO) 1 else (if (safeWave >= 9) 2 else 1)
            for (i in 0 until eliteCount) {
                val elite = eliteEnemyPool.random(rng)
                templates += elite.copy(id = "${elite.id}_w${safeWave}_e$i")
            }
            for (i in eliteCount until enemyCount) {
                val trooper = standardFodderPool.random(rng)
                templates += trooper.copy(id = "${trooper.id}_w${safeWave}_$i")
            }
        } else {
            for (i in 0 until enemyCount) {
                val trooper = if (safeWave >= 8 && i == 0) eliteEnemyPool.random(rng) else standardFodderPool.random(rng)
                templates += trooper.copy(id = "${trooper.id}_w${safeWave}_$i")
            }
        }

        val scale = if (kind == EndlessArenaKind.SOLO) {
            (0.72f + (safeWave - 1) * 0.14f)
        } else {
            (0.95f + (safeWave - 1) * 0.17f)
        }
        val scaledEnemies = templates.map { e ->
            e.copy(
                hp = (e.hp * scale).roundToInt().coerceAtLeast(350),
                atk = (e.atk * scale).roundToInt().coerceAtLeast(75),
                def = (e.def * (0.85f + (safeWave - 1) * 0.10f)).roundToInt().coerceAtLeast(40),
                spd = (e.spd + (safeWave - 1) * 2).coerceAtMost(210),
            )
        }

        val banner = when {
            isBoss -> "WAVE $safeWave • BOSS MILESTONE"
            isElite -> "WAVE $safeWave • ELITE SQUADRON"
            else -> "WAVE $safeWave • TELEPORT INBOUND"
        }

        return EndlessArenaWaveSpec(
            waveNumber = safeWave,
            isEliteWave = isElite,
            isBossMilestone = isBoss,
            targetPowerRating = targetPr,
            bannerTitle = banner,
            enemies = scaledEnemies,
        )
    }

    /**
     * Scales end-of-run rewards cleanly by survival depth and boss milestones cleared.
     * Finalized ONCE when the run terminates through [SecureRewardClaimEngine].
     */
    fun computeFinalRewards(
        kind: EndlessArenaKind,
        wavesCleared: Int,
        earnedWeaponIds: List<String>,
        runId: String = "arena_${kind.key}_${wavesCleared}",
    ): EndlessArenaFinalRewards {
        val safeWaves = wavesCleared.coerceAtLeast(0)
        val bosses = safeWaves / 5
        val soloMult = if (kind == EndlessArenaKind.SOLO) 1.20f else 1.0f
        val crystals = if (safeWaves == 0) 0L else {
            ((safeWaves * 14L + bosses * 35L) * soloMult).roundToInt().toLong()
        }
        val coins = if (safeWaves == 0) 0 else ((safeWaves * 110 + bosses * 260) * soloMult).roundToInt()
        val cores = if (safeWaves < 2) 0 else (safeWaves / 2) + bosses
        val alloys = if (safeWaves < 3) 0 else (safeWaves / 3) + bosses
        val passXp = safeWaves * 32 + bosses * 60
        return EndlessArenaFinalRewards(
            runId = runId,
            arenaKind = kind,
            wavesCleared = safeWaves,
            bossesDefeated = bosses,
            specOpsCrystals = crystals,
            powerCoins = coins,
            upgradeCores = cores,
            zordAlloys = alloys,
            passXp = passXp,
            earnedWeaponIds = earnedWeaponIds.distinct(),
        )
    }
}
