package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt

/**
 * Qualitative resistance categories displayed in Combat and the Combat Codex.
 * Raw resistance percentages are intentionally never exposed in the UI.
 *
 * Resistances scale status EFFECTIVENESS (DoT damage, shred magnitude, debuff potency),
 * NEVER status duration, and NEVER grant automatic 0% immunity.
 */
enum class ResistanceCategory(
    val displayLabel: String,
    val effectivenessMultiplier: Float,
    val accentColor: Color,
) {
    LOW("Low", 1.15f, DragonEmerald),
    MODERATE("Moderate", 0.90f, CyberCyan),
    HIGH("High", 0.68f, MorphinGold),
    VERY_HIGH("Very High", 0.48f, RangerCrimson);

    fun shiftBy(steps: Int): ResistanceCategory {
        val nextIdx = (ordinal + steps).coerceIn(0, entries.lastIndex)
        return entries[nextIdx]
    }
}

/**
 * Distinct enemy visual and tactical classification hierarchy.
 */
enum class EnemyVisualTier(
    val displayLabel: String,
    val shortBadge: String,
    val accentColor: Color,
    val abilitySlotsCap: Int,
) {
    STANDARD("Standard Unit", "STD", MetallicSilver, 0),
    LESSER_ELITE("Lesser Elite", "ELITE", CyberCyan, 1),
    MAJOR_ELITE("Major Elite", "MAJOR", MorphinGold, 2),
    BOSS("Boss", "BOSS", RangerCrimson, 3);

    companion object {
        fun fromOpponentTier(tier: OpponentTier?, enemyId: String = ""): EnemyVisualTier {
            val idLower = enemyId.lowercase()
            return when (tier) {
                OpponentTier.BOSS, OpponentTier.GIANT_BOSS -> BOSS
                OpponentTier.MAJOR -> {
                    if (idLower.contains("psycho") || idLower.contains("slayer") ||
                        idLower.contains("zeltrax") || idLower.contains("scorpina") ||
                        idLower.contains("morgana") || idLower.contains("finster") ||
                        idLower.contains("guard")
                    ) {
                        MAJOR_ELITE
                    } else {
                        LESSER_ELITE
                    }
                }
                OpponentTier.MINOR, null -> {
                    if (idLower.contains("elite") || idLower.contains("commando") || idLower.contains("sentinel")) {
                        LESSER_ELITE
                    } else {
                        STANDARD
                    }
                }
            }
        }
    }
}

enum class EnemyFaction(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val accentColor: Color,
) {
    RITAS_ARMADA("ritas_armada", "Rita's Lunar Armada", "Lunar Armada", RangerCrimson),
    ZEDDS_EMPIRE("zedds_empire", "Lord Zedd's Empire", "Zedd's Empire", MorphinGold),
    MESOGOG_LAB("mesogog_lab", "Mesogog's Dino Lab", "Mesogog Lab", Color(0xFF7209B7)),
    TROOBIAN_ARMADA("troobian_armada", "Troobian Empire", "Troobian", RangerBlue),
    DRAKKON_REGIME("drakkon_regime", "Lord Drakkon's Regime", "Drakkon Regime", DragonEmerald),
    MACHINE_EMPIRE("machine_empire", "King Mondo's Machine Empire", "Machine Empire", MorphinGold),
    GRID_ANOMALIES("grid_anomalies", "Morphin Grid Anomalies", "Anomalies", ShadowViolet),
}

enum class EnemyAbilityTargetMode {
    SINGLE_RANGER,
    ALL_RANGERS,
    SELF,
    ALL_ALLIES,
    HIGHEST_ENERGY_RANGER,
    LOWEST_HP_ALLY,
}

/**
 * Curated enemy abilities assigned ONLY to Lesser Elites, Major Elites, Bosses,
 * and Special Faction commanders. Ordinary [EnemyVisualTier.STANDARD] units remain
 * straightforward and do not carry complex ability kits.
 */
data class EnemyAbilityDef(
    val id: String,
    val name: String,
    val description: String,
    val multiplier: Float,
    val cooldownTurns: Int,
    val targetMode: EnemyAbilityTargetMode,
    val statusEffect: StatusEffectType? = null,
    val statusDuration: Int = 2,
    val secondaryStatusEffect: StatusEffectType? = null,
    val secondaryStatusDuration: Int = 2,
    val selfBarrierPercent: Float = 0f,
    val allyHealPercent: Float = 0f,
    val epDrainAmount: Int = 0,
    val isEnemyExclusiveMechanic: Boolean = false,
)

/**
 * Permanent intelligence profile for an enemy class in the Combat Codex.
 */
data class EnemyCodexProfile(
    val enemyKey: String,
    val displayName: String,
    val faction: EnemyFaction,
    val visualTier: EnemyVisualTier,
    val archetypeProfile: ArchetypeProfile,
    val baseResistances: Map<StatusEffectType, ResistanceCategory>,
    val hiddenWeaknesses: List<StatusEffectType>,
    val abilities: List<EnemyAbilityDef>,
    val attackPatterns: List<String>,
    val specialMechanics: List<String>,
    val observedBehaviorSummary: String,
    val tacticalNotes: String,
    val isRecurringBoss: Boolean = false,
    val color: Color = MetallicSilver,
)

/**
 * Story Mission Difficulty Tiers.
 * Normal preserves 100% of original enemy formations, counts, stats, pacing, and balance.
 * Hard, Expert, and Nightmare use Hybrid Non-Player-Scaled progression and strategic formations.
 */
enum class StoryDifficulty(
    val id: String,
    val label: String,
    val shortLabel: String,
    val accentColor: Color,
    val hpBaseline: Float,
    val atkBaseline: Float,
    val defBaseline: Float,
    val spdBaseline: Float,
    val resistanceStepShift: Int,
    val rewardMultiplier: Float,
    val powerMultiplier: Float,
    val tacticalSummary: String,
) {
    NORMAL(
        id = "NORMAL",
        label = "Normal",
        shortLabel = "NRM",
        accentColor = DragonEmerald,
        hpBaseline = 1.00f,
        atkBaseline = 1.00f,
        defBaseline = 1.00f,
        spdBaseline = 1.00f,
        resistanceStepShift = 0,
        rewardMultiplier = 1.00f,
        powerMultiplier = 1.00f,
        tacticalSummary = "Original campaign balance, formations, and pacing.",
    ),
    HARD(
        id = "HARD",
        label = "Hard",
        shortLabel = "HRD",
        accentColor = CyberCyan,
        hpBaseline = 1.38f,
        atkBaseline = 1.24f,
        defBaseline = 1.22f,
        spdBaseline = 1.06f,
        resistanceStepShift = 1,
        rewardMultiplier = 1.45f,
        powerMultiplier = 1.35f,
        tacticalSummary = "Reinforced squads, coordinated enemy roles, and higher status resistance.",
    ),
    EXPERT(
        id = "EXPERT",
        label = "Expert",
        shortLabel = "EXP",
        accentColor = MorphinGold,
        hpBaseline = 1.82f,
        atkBaseline = 1.52f,
        defBaseline = 1.46f,
        spdBaseline = 1.12f,
        resistanceStepShift = 1,
        rewardMultiplier = 1.95f,
        powerMultiplier = 1.75f,
        tacticalSummary = "Elite tactical formations, active disruption threats, and precision targeting.",
    ),
    NIGHTMARE(
        id = "NIGHTMARE",
        label = "Nightmare",
        shortLabel = "NGT",
        accentColor = RangerCrimson,
        hpBaseline = 2.35f,
        atkBaseline = 1.84f,
        defBaseline = 1.72f,
        spdBaseline = 1.18f,
        resistanceStepShift = 2,
        rewardMultiplier = 2.60f,
        powerMultiplier = 2.25f,
        tacticalSummary = "Apex enemy synergy, elevated resistances, and high-stakes tactical combat.",
    );

    companion object {
        fun fromId(raw: String?): StoryDifficulty =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: NORMAL
    }
}

data class DifficultyRewardPreview(
    val difficulty: StoryDifficulty,
    val coins: Int,
    val crystals: Int,
    val keys: Int,
    val passXp: Int,
    val alloys: Int,
    val cores: Int,
    val shardAmount: Int,
    val shardTargetId: String,
    val isZordShard: Boolean,
    val firstClearBonusCoins: Int,
    val firstClearBonusCrystals: Int,
    val firstClearBonusCores: Int,
    val isFirstClearAvailable: Boolean,
)

/**
 * Resolves mission unlocks, Hybrid Enemy Scaling (strictly independent of player team stats),
 * strategic formations on Hard/Expert/Nightmare, and reward previews.
 *
 * CRITICAL GUARANTEE:
 * - [StoryDifficulty.NORMAL] returns the original [MissionDef] 100% untouched.
 * - Hard/Expert/Nightmare NEVER read or scale from player Ranger level, rank, weapon level, or power.
 * - Boss encounters preserve their core mechanics across difficulties (no extra automatic phases/attacks).
 */
object StoryDifficultyEngine {

    fun clearKey(missionId: String, difficulty: StoryDifficulty): String =
        "${missionId}:${difficulty.id}"

    fun isDifficultyCleared(
        missionId: String,
        difficulty: StoryDifficulty,
        missionStars: Map<String, Long>,
        difficultyClears: List<String>,
    ): Boolean {
        if (difficulty == StoryDifficulty.NORMAL) {
            return (missionStars[missionId] ?: 0L) >= 1L || clearKey(missionId, StoryDifficulty.NORMAL) in difficultyClears
        }
        return clearKey(missionId, difficulty) in difficultyClears
    }

    /**
     * Sequential per-mission unlock progression:
     * Normal -> Hard -> Expert -> Nightmare.
     * Existing Normal completions in [missionStars] seamlessly unlock Hard.
     */
    fun isDifficultyUnlocked(
        missionId: String,
        difficulty: StoryDifficulty,
        missionStars: Map<String, Long>,
        difficultyClears: List<String>,
    ): Boolean = when (difficulty) {
        StoryDifficulty.NORMAL -> true
        StoryDifficulty.HARD -> isDifficultyCleared(missionId, StoryDifficulty.NORMAL, missionStars, difficultyClears)
        StoryDifficulty.EXPERT -> isDifficultyCleared(missionId, StoryDifficulty.HARD, missionStars, difficultyClears)
        StoryDifficulty.NIGHTMARE -> isDifficultyCleared(missionId, StoryDifficulty.EXPERT, missionStars, difficultyClears)
    }

    fun selectedDifficultyFor(
        missionId: String,
        savedSelections: Map<String, String>,
        missionStars: Map<String, Long>,
        difficultyClears: List<String>,
    ): StoryDifficulty {
        val saved = StoryDifficulty.fromId(savedSelections[missionId])
        return if (isDifficultyUnlocked(missionId, saved, missionStars, difficultyClears)) {
            saved
        } else {
            StoryDifficulty.NORMAL
        }
    }

    /**
     * Additive Static Enemy Scaling formula:
     *   finalStat = baseStat * (1 + difficultyDelta + missionDelta + roleDelta + tierDelta)
     * Strictly uses static mission/enemy properties and difficulty tier — ZERO player stat inputs.
     */
    private fun missionDeltaFor(missionId: String): Float = when {
        missionId.contains("ch1") -> 0.00f
        missionId.contains("ch2") -> 0.06f
        missionId.contains("ch3") -> 0.12f
        missionId.contains("ch4") -> 0.18f
        else -> 0.08f
    }

    private fun roleDeltaFor(enemy: EnemyTemplate): Triple<Float, Float, Float> {
        // Returns additive (hpDelta, offenseDelta, defenseDelta)
        val role = ArchetypeCatalog.profileForEnemy(enemy.id, enemy.name, enemy.tier).primary
        return when (role) {
            CombatArchetype.VANGUARD -> Triple(0.06f, 0.08f, 0.04f)
            CombatArchetype.CONDUIT -> Triple(0.02f, 0.08f, 0.02f)
            CombatArchetype.MARKSMAN -> Triple(-0.04f, 0.10f, -0.02f)
            CombatArchetype.INFILTRATOR -> Triple(-0.04f, 0.08f, -0.02f)
            CombatArchetype.SENTINEL -> Triple(0.10f, 0.00f, 0.12f)
            CombatArchetype.ENGINEER -> Triple(0.12f, 0.02f, 0.10f)
        }
    }

    private fun scaleEnemy(
        enemy: EnemyTemplate,
        missionId: String,
        difficulty: StoryDifficulty,
    ): EnemyTemplate {
        if (difficulty == StoryDifficulty.NORMAL) return enemy
        val missionDelta = missionDeltaFor(missionId)
        val (hpRoleDelta, atkRoleDelta, defRoleDelta) = roleDeltaFor(enemy)
        val tierDelta = if (enemy.tier == OpponentTier.BOSS || enemy.tier == OpponentTier.GIANT_BOSS) -0.04f else 0.0f
        val hpTotal = (1f + (difficulty.hpBaseline - 1f) + missionDelta + hpRoleDelta + tierDelta).coerceAtLeast(1.05f)
        val atkTotal = (1f + (difficulty.atkBaseline - 1f) + missionDelta + atkRoleDelta).coerceAtLeast(1.05f)
        val defTotal = (1f + (difficulty.defBaseline - 1f) + missionDelta + defRoleDelta).coerceAtLeast(1.05f)
        val spdTotal = (1f + (difficulty.spdBaseline - 1f)).coerceAtLeast(1.0f)
        return enemy.copy(
            hp = (enemy.hp * hpTotal).roundToInt().coerceAtLeast(enemy.hp + 1),
            atk = (enemy.atk * atkTotal).roundToInt().coerceAtLeast(enemy.atk + 1),
            def = (enemy.def * defTotal).roundToInt().coerceAtLeast(enemy.def + 1),
            spd = (enemy.spd * spdTotal).roundToInt().coerceAtLeast(enemy.spd),
        )
    }

    /**
     * Builds the playable [MissionDef] for a chosen [StoryDifficulty].
     * NORMAL strictly returns [baseMission] unchanged.
     * HARD / EXPERT / NIGHTMARE apply Hybrid Scaling and strategic role-balanced formations
     * without altering boss core phase mechanics.
     */
    fun buildMissionForDifficulty(
        baseMission: MissionDef,
        difficulty: StoryDifficulty,
    ): MissionDef {
        if (difficulty == StoryDifficulty.NORMAL) return baseMission

        val scaledBaseEnemies = baseMission.enemies.mapIndexed { idx, enemy ->
            // On Expert and Nightmare, promote one standard frontline trooper in skirmish missions
            // into a coordinated tactical escort without bloating boss phases.
            val promoted = if (
                (difficulty == StoryDifficulty.EXPERT || difficulty == StoryDifficulty.NIGHTMARE) &&
                idx == 0 &&
                enemy.tier == OpponentTier.MINOR &&
                !baseMission.isZordMission
            ) {
                enemy.copy(
                    name = "${enemy.name} Vanguard",
                    tier = OpponentTier.MAJOR,
                    hp = (enemy.hp * 1.12f).roundToInt(),
                    def = (enemy.def * 1.10f).roundToInt(),
                )
            } else {
                enemy
            }
            scaleEnemy(promoted, baseMission.id, difficulty)
        }

        // Strategic formation addition on Hard+ when the base squad has fewer than 3 enemies
        val formationEnemies = if (!baseMission.isZordMission && scaledBaseEnemies.size in 1..2) {
            val lead = scaledBaseEnemies.last()
            val tacticalSupport = EnemyTemplate(
                id = "${baseMission.id}_conduit_escort",
                name = when {
                    baseMission.id.contains("ch1") -> "Tenga Disruption Scout"
                    baseMission.id.contains("ch2") -> "Z-Putty Grid Jammer"
                    baseMission.id.contains("ch3") -> "Krybot Tactical Conduit"
                    else -> "Sentry Grid Disrupter"
                },
                isGiant = false,
                hp = (lead.hp * 0.78f).roundToInt(),
                atk = (lead.atk * 0.92f).roundToInt(),
                def = (lead.def * 0.90f).roundToInt(),
                spd = (lead.spd * 1.06f).roundToInt(),
                color = CyberCyan,
                tier = if (difficulty == StoryDifficulty.NIGHTMARE) OpponentTier.MAJOR else OpponentTier.MINOR,
            )
            scaledBaseEnemies + tacticalSupport
        } else {
            scaledBaseEnemies
        }

        val scaledGiantBoss = baseMission.giantBoss?.let { scaleEnemy(it, baseMission.id, difficulty) }
        val preview = previewRewards(
            baseMission = baseMission,
            difficulty = difficulty,
            alreadyClearedDifficulty = true,
        )

        val levelOffset = when (difficulty) {
            StoryDifficulty.NORMAL -> 0
            StoryDifficulty.HARD -> 8
            StoryDifficulty.EXPERT -> 16
            StoryDifficulty.NIGHTMARE -> 26
        }
        return baseMission.copy(
            recommendedPower = (baseMission.recommendedPower * difficulty.powerMultiplier).roundToInt(),
            recommendedLevel = (baseMission.recommendedLevel + levelOffset).coerceIn(1, 100),
            enemies = formationEnemies,
            giantBoss = scaledGiantBoss,
            rewardCoins = preview.coins,
            rewardCrystals = preview.crystals,
            rewardKeys = preview.keys,
            rewardPassXp = preview.passXp,
            rewardAlloys = preview.alloys,
            rewardCores = preview.cores,
            rewardShardAmount = preview.shardAmount,
        )
    }

    fun previewRewards(
        baseMission: MissionDef,
        difficulty: StoryDifficulty,
        alreadyClearedDifficulty: Boolean,
    ): DifficultyRewardPreview {
        val m = difficulty.rewardMultiplier
        val coins = (baseMission.rewardCoins * m).roundToInt()
        val crystals = (baseMission.rewardCrystals * m).roundToInt()
        val keys = baseMission.rewardKeys + when (difficulty) {
            StoryDifficulty.NORMAL -> 0
            StoryDifficulty.HARD -> 0
            StoryDifficulty.EXPERT -> 1
            StoryDifficulty.NIGHTMARE -> 1
        }
        val passXp = (baseMission.rewardPassXp * (1f + (m - 1f) * 0.35f)).roundToInt()
        val alloys = (baseMission.rewardAlloys * m).roundToInt().coerceAtLeast(baseMission.rewardAlloys)
        val cores = (baseMission.rewardCores * m).roundToInt().coerceAtLeast(baseMission.rewardCores)
        val shards = baseMission.rewardShardAmount + when (difficulty) {
            StoryDifficulty.NORMAL -> 0
            StoryDifficulty.HARD -> 1
            StoryDifficulty.EXPERT -> 2
            StoryDifficulty.NIGHTMARE -> 4
        }

        val firstClearAvailable = !alreadyClearedDifficulty && difficulty != StoryDifficulty.NORMAL
        val firstCoins = when (difficulty) {
            StoryDifficulty.NORMAL -> 0
            StoryDifficulty.HARD -> 240
            StoryDifficulty.EXPERT -> 420
            StoryDifficulty.NIGHTMARE -> 700
        }
        val firstCrystals = when (difficulty) {
            StoryDifficulty.NORMAL -> 0
            StoryDifficulty.HARD -> 35
            StoryDifficulty.EXPERT -> 65
            StoryDifficulty.NIGHTMARE -> 110
        }
        val firstCores = when (difficulty) {
            StoryDifficulty.NORMAL -> 0
            StoryDifficulty.HARD -> 3
            StoryDifficulty.EXPERT -> 5
            StoryDifficulty.NIGHTMARE -> 8
        }

        return DifficultyRewardPreview(
            difficulty = difficulty,
            coins = coins,
            crystals = crystals,
            keys = keys,
            passXp = passXp,
            alloys = alloys,
            cores = cores,
            shardAmount = shards,
            shardTargetId = baseMission.rewardShardTargetId,
            isZordShard = baseMission.isZordShardReward,
            firstClearBonusCoins = firstCoins,
            firstClearBonusCrystals = firstCrystals,
            firstClearBonusCores = firstCores,
            isFirstClearAvailable = firstClearAvailable,
        )
    }
}

/**
 * Curated database of all enemies for Combat Resistances, Curated Enemy Abilities,
 * and the Combat Codex.
 */
object CombatCodexCatalog {

    val trackedResistanceStatuses: List<StatusEffectType> = listOf(
        StatusEffectType.BURN,
        StatusEffectType.POISON,
        StatusEffectType.STUN,
        StatusEffectType.SLEEP,
        StatusEffectType.ARMOR_BREAK,
        StatusEffectType.WEAKEN,
        StatusEffectType.ACCURACY_DOWN,
        StatusEffectType.ENERGY_DISRUPTION,
    )

    // Curated Elite & Boss Abilities (NOT assigned to Standard units)
    private val abilArmorBreak = EnemyAbilityDef(
        id = "enemy_armor_sunder",
        name = "Armor Sunder",
        description = "Heavy breach strike that cracks a Ranger's armor for 2 turns.",
        multiplier = 1.24f,
        cooldownTurns = 3,
        targetMode = EnemyAbilityTargetMode.SINGLE_RANGER,
        statusEffect = StatusEffectType.ARMOR_BREAK,
        statusDuration = 2,
    )
    private val abilEnergyDisrupt = EnemyAbilityDef(
        id = "enemy_energy_disruption",
        name = "Grid Static Pulse",
        description = "Disrupts a high-energy Ranger's EP flow and reduces accuracy.",
        multiplier = 1.12f,
        cooldownTurns = 3,
        targetMode = EnemyAbilityTargetMode.HIGHEST_ENERGY_RANGER,
        statusEffect = StatusEffectType.ENERGY_DISRUPTION,
        statusDuration = 2,
        epDrainAmount = 14,
    )
    private val abilGridSuppression = EnemyAbilityDef(
        id = "enemy_grid_suppression",
        name = "Morphin Grid Suppression",
        description = "Suppresses a Ranger's Morphin connection, slowing Ultimate Energy and blocking shields.",
        multiplier = 1.18f,
        cooldownTurns = 4,
        targetMode = EnemyAbilityTargetMode.HIGHEST_ENERGY_RANGER,
        statusEffect = StatusEffectType.GRID_SUPPRESSION,
        statusDuration = 2,
        isEnemyExclusiveMechanic = true,
    )
    private val abilMorphDisruption = EnemyAbilityDef(
        id = "enemy_morph_disruption",
        name = "Morphin Frequency Jam",
        description = "Destabilizes a Ranger's Morphin signature, weakening offensive output and disrupting Grid Power.",
        multiplier = 1.15f,
        cooldownTurns = 4,
        targetMode = EnemyAbilityTargetMode.SINGLE_RANGER,
        statusEffect = StatusEffectType.MORPH_DISRUPTION,
        statusDuration = 2,
        isEnemyExclusiveMechanic = true,
    )
    private val abilEnergyDrain = EnemyAbilityDef(
        id = "enemy_siphon_surge",
        name = "Grid Siphon Surge",
        description = "Siphons EP from a Ranger across 2 turns and fortifies the caster.",
        multiplier = 1.16f,
        cooldownTurns = 3,
        targetMode = EnemyAbilityTargetMode.HIGHEST_ENERGY_RANGER,
        statusEffect = StatusEffectType.ENERGY_DRAIN,
        statusDuration = 2,
        epDrainAmount = 16,
        selfBarrierPercent = 0.12f,
        isEnemyExclusiveMechanic = true,
    )
    private val abilCombatLockdown = EnemyAbilityDef(
        id = "enemy_combat_lockdown",
        name = "Tactical Lockdown",
        description = "Suppresses a Ranger's Weapon Ability and Grid Power circuits for 2 turns.",
        multiplier = 1.14f,
        cooldownTurns = 4,
        targetMode = EnemyAbilityTargetMode.HIGHEST_ENERGY_RANGER,
        statusEffect = StatusEffectType.COMBAT_LOCKDOWN,
        statusDuration = 2,
        isEnemyExclusiveMechanic = true,
    )
    private val abilCorruption = EnemyAbilityDef(
        id = "enemy_grid_corruption",
        name = "Shattered Corruption",
        description = "Inflicts dark Grid Corruption dealing recurring damage and reducing healing received.",
        multiplier = 1.22f,
        cooldownTurns = 3,
        targetMode = EnemyAbilityTargetMode.SINGLE_RANGER,
        statusEffect = StatusEffectType.CORRUPTION,
        statusDuration = 2,
        isEnemyExclusiveMechanic = true,
    )
    private val abilSquadRally = EnemyAbilityDef(
        id = "enemy_squad_rally",
        name = "Vanguard Phalanx",
        description = "Reinforces allied defenses with a Grid Shield and restores wounded allies.",
        multiplier = 0.0f,
        cooldownTurns = 4,
        targetMode = EnemyAbilityTargetMode.ALL_ALLIES,
        statusEffect = StatusEffectType.SHIELD,
        statusDuration = 2,
        selfBarrierPercent = 0.16f,
        allyHealPercent = 0.12f,
    )
    private val abilCoordinatedBarrage = EnemyAbilityDef(
        id = "enemy_coordinated_barrage",
        name = "Coordinated Firestorm",
        description = "Sweeps the Ranger squad with scorching plasma that inflicts Burn.",
        multiplier = 1.08f,
        cooldownTurns = 3,
        targetMode = EnemyAbilityTargetMode.ALL_RANGERS,
        statusEffect = StatusEffectType.BURN,
        statusDuration = 2,
    )
    private val abilVenomLash = EnemyAbilityDef(
        id = "enemy_venom_lash",
        name = "Venomous Lash",
        description = "Corrosive lash that inflicts Poison and weakens Ranger accuracy.",
        multiplier = 1.20f,
        cooldownTurns = 3,
        targetMode = EnemyAbilityTargetMode.SINGLE_RANGER,
        statusEffect = StatusEffectType.POISON,
        statusDuration = 2,
        secondaryStatusEffect = StatusEffectType.ACCURACY_DOWN,
        secondaryStatusDuration = 2,
    )

    private fun resMap(
        burn: ResistanceCategory = ResistanceCategory.MODERATE,
        poison: ResistanceCategory = ResistanceCategory.MODERATE,
        stun: ResistanceCategory = ResistanceCategory.MODERATE,
        sleep: ResistanceCategory = ResistanceCategory.MODERATE,
        armorBreak: ResistanceCategory = ResistanceCategory.MODERATE,
        atkDown: ResistanceCategory = ResistanceCategory.MODERATE,
        accDown: ResistanceCategory = ResistanceCategory.MODERATE,
        energyDisrupt: ResistanceCategory = ResistanceCategory.MODERATE,
    ): Map<StatusEffectType, ResistanceCategory> = mapOf(
        StatusEffectType.BURN to burn,
        StatusEffectType.POISON to poison,
        StatusEffectType.STUN to stun,
        StatusEffectType.SLEEP to sleep,
        StatusEffectType.ARMOR_BREAK to armorBreak,
        StatusEffectType.WEAKEN to atkDown,
        StatusEffectType.ACCURACY_DOWN to accDown,
        StatusEffectType.ENERGY_DISRUPTION to energyDisrupt,
    )

    val profiles: List<EnemyCodexProfile> = listOf(
        // === RITA'S LUNAR ARMADA ===
        EnemyCodexProfile(
            enemyKey = "putty_patroller",
            displayName = "Putty Patroller",
            faction = EnemyFaction.RITAS_ARMADA,
            visualTier = EnemyVisualTier.STANDARD,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(burn = ResistanceCategory.LOW, stun = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.STUN, StatusEffectType.ARMOR_BREAK),
            abilities = emptyList(),
            attackPatterns = listOf("Frontline Swarm Rush", "Clay Flurry Strike"),
            specialMechanics = listOf("Clay Body: Fractures under Armor Break and Stun pressure."),
            observedBehaviorSummary = "Standard lunar foot soldiers that press the frontline in packs to shield stronger monsters.",
            tacticalNotes = "Break their guard early before elite allies act; Stun halts their coordinated rushes.",
            color = Color(0xFF7D8597),
        ),
        EnemyCodexProfile(
            enemyKey = "tenga_warrior",
            displayName = "Tenga Warrior",
            faction = EnemyFaction.RITAS_ARMADA,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR),
            baseResistances = resMap(burn = ResistanceCategory.LOW, poison = ResistanceCategory.MODERATE, accDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.BURN, StatusEffectType.ACCURACY_DOWN),
            abilities = listOf(abilEnergyDisrupt),
            attackPatterns = listOf("Diving Talon Flank", "Wing Buffet Disruption"),
            specialMechanics = listOf("Aerial Flanker: Prioritizes exposed or wounded Rangers."),
            observedBehaviorSummary = "Fast winged skirmishers that harass high-energy Rangers and punish exposed backlines.",
            tacticalNotes = "Thermal Burns and Accuracy Down heavily undercut their dive-strike precision.",
            color = Color(0xFF5A189A),
        ),
        EnemyCodexProfile(
            enemyKey = "eye_guy",
            displayName = "Eye Guy",
            faction = EnemyFaction.RITAS_ARMADA,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(energyDisrupt = ResistanceCategory.HIGH, sleep = ResistanceCategory.LOW, accDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ACCURACY_DOWN, StatusEffectType.SLEEP),
            abilities = listOf(abilEnergyDrain),
            attackPatterns = listOf("Optical Beam Focus", "Pylon Energy Siphon"),
            specialMechanics = listOf("Energy Siphon: Drains Ranger EP to build protective barriers."),
            observedBehaviorSummary = "Optical Conduit monster that targets high-EP Rangers with draining beams.",
            tacticalNotes = "Blinding Accuracy Down and Sleep interrupt its optical siphon rhythm.",
            color = Color(0xFFE09F3E),
        ),
        EnemyCodexProfile(
            enemyKey = "snizzard",
            displayName = "Snizzard",
            faction = EnemyFaction.RITAS_ARMADA,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.MARKSMAN),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, burn = ResistanceCategory.LOW, stun = ResistanceCategory.MODERATE),
            hiddenWeaknesses = listOf(StatusEffectType.BURN, StatusEffectType.WEAKEN),
            abilities = listOf(abilVenomLash),
            attackPatterns = listOf("Serpent Arrow Volley", "Venomous Lash"),
            specialMechanics = listOf("Venom Arsenal: Pairs Poison with Accuracy suppression."),
            observedBehaviorSummary = "Long-range reptilian marksman that pressures supports with toxic arrows.",
            tacticalNotes = "Resistant to Poison, but highly vulnerable to Burn and Attack Down.",
            color = Color(0xFF2B9348),
        ),
        EnemyCodexProfile(
            enemyKey = "goldar",
            displayName = "Goldar",
            faction = EnemyFaction.RITAS_ARMADA,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(stun = ResistanceCategory.HIGH, burn = ResistanceCategory.MODERATE, armorBreak = ResistanceCategory.LOW, atkDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.WEAKEN),
            abilities = listOf(abilArmorBreak, abilGridSuppression, abilSquadRally),
            attackPatterns = listOf("Golden Saber Cleave", "Commanding Phalanx", "Spire Suppression"),
            specialMechanics = listOf("Archetype Phase Shift at 50% HP", "Recurring Boss Adaptation"),
            observedBehaviorSummary = "Rita's armored warlord; opens defensively with vanguard strikes before unleashing Grid Suppression.",
            tacticalNotes = "Shatter his golden plate with Armor Break and keep Attack Down active through his phase shift.",
            isRecurringBoss = true,
            color = MorphinGold,
        ),
        EnemyCodexProfile(
            enemyKey = "giant_goldar_titan",
            displayName = "Giant Goldar Titan",
            faction = EnemyFaction.RITAS_ARMADA,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(stun = ResistanceCategory.HIGH, sleep = ResistanceCategory.VERY_HIGH, armorBreak = ResistanceCategory.LOW, burn = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.BURN),
            abilities = listOf(abilArmorBreak, abilCoordinatedBarrage),
            attackPatterns = listOf("Colossal Blade Smash", "Lunar Tremor Wave"),
            specialMechanics = listOf("Megazord Scale Combatant: Massive armor plating."),
            observedBehaviorSummary = "Grown to skyscraper scale by Rita's staff; relies on devastating heavy swings.",
            tacticalNotes = "Chain Megazord Armor Break into Beam and Finisher attacks.",
            isRecurringBoss = true,
            color = Color(0xFFB8860B),
        ),

        // === LORD ZEDD'S EMPIRE ===
        EnemyCodexProfile(
            enemyKey = "zputty_patroller",
            displayName = "Z-Putty Patroller",
            faction = EnemyFaction.ZEDDS_EMPIRE,
            visualTier = EnemyVisualTier.STANDARD,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(burn = ResistanceCategory.MODERATE, armorBreak = ResistanceCategory.LOW, energyDisrupt = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.ENERGY_DISRUPTION),
            abilities = emptyList(),
            attackPatterns = listOf("Z-Crest Charge", "Armored Shoulder Check"),
            specialMechanics = listOf("Z-Emblem Core: Cracking their chest crest drops defense sharply."),
            observedBehaviorSummary = "Reinforced Z-Putty troopers built to absorb frontline punishment.",
            tacticalNotes = "Focus Armor Break or Energy Disruption to crack their Z-crest plating quickly.",
            color = Color(0xFF9E2A2B),
        ),
        EnemyCodexProfile(
            enemyKey = "zputty_captain",
            displayName = "Z-Putty Captain",
            faction = EnemyFaction.ZEDDS_EMPIRE,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(stun = ResistanceCategory.HIGH, armorBreak = ResistanceCategory.LOW, poison = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.POISON, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilSquadRally),
            attackPatterns = listOf("Z-Phalanx Command", "Heavy Breaker Blow"),
            specialMechanics = listOf("Squad Protector: Shields weaker Z-Putty allies when wounded."),
            observedBehaviorSummary = "Commands Z-Putty squads with defensive barriers and steady frontline pressure.",
            tacticalNotes = "Poison bypasses its heavy defense while Armor Break collapses its phalanx.",
            color = Color(0xFFB5179E),
        ),
        EnemyCodexProfile(
            enemyKey = "pirantishead",
            displayName = "Pirantishead",
            faction = EnemyFaction.ZEDDS_EMPIRE,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(sleep = ResistanceCategory.HIGH, stun = ResistanceCategory.LOW, energyDisrupt = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.STUN, StatusEffectType.ENERGY_DISRUPTION),
            abilities = listOf(abilMorphDisruption),
            attackPatterns = listOf("Sonic Flute Jam", "Aquatic Whip Strike"),
            specialMechanics = listOf("Morphin Frequency Jam: Disrupts Ranger Grid Power resonance."),
            observedBehaviorSummary = "Disrupts Ranger energy channels with sonic flute frequencies.",
            tacticalNotes = "Stun and Energy Disruption silence its Morphin jamming cadence.",
            color = Color(0xFF0096C7),
        ),
        EnemyCodexProfile(
            enemyKey = "saliguana",
            displayName = "Saliguana",
            faction = EnemyFaction.ZEDDS_EMPIRE,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.MARKSMAN),
            baseResistances = resMap(burn = ResistanceCategory.VERY_HIGH, poison = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.POISON, StatusEffectType.STUN),
            abilities = listOf(abilCoordinatedBarrage),
            attackPatterns = listOf("Flame Breath Sweep", "Incendiary Tail Lash"),
            specialMechanics = listOf("Thermal Hide: High resistance to Burn effects."),
            observedBehaviorSummary = "Flame-breathing artillery monster that blankets Ranger formations in fire.",
            tacticalNotes = "Avoid relying on Burn; neutralize with Stun or Poison DoTs.",
            color = Color(0xFFE85D04),
        ),
        EnemyCodexProfile(
            enemyKey = "scorpina",
            displayName = "Scorpina",
            faction = EnemyFaction.ZEDDS_EMPIRE,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, burn = ResistanceCategory.LOW, accDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.BURN, StatusEffectType.ACCURACY_DOWN),
            abilities = listOf(abilVenomLash, abilCombatLockdown),
            attackPatterns = listOf("Boomerang Sabre Strike", "Venomous Lockdown"),
            specialMechanics = listOf("Precision Assassin: Hunts debuffed or low-HP Rangers."),
            observedBehaviorSummary = "Deadly lieutenant combining venom pressure with tactical lockdown strikes.",
            tacticalNotes = "Inflict Accuracy Down to force misses on her lethal strikes and pressure with Burn.",
            color = Color(0xFFCA6702),
        ),
        EnemyCodexProfile(
            enemyKey = "lord_zedd",
            displayName = "Lord Zedd",
            faction = EnemyFaction.ZEDDS_EMPIRE,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD, CombatStatType.SPECIAL_ATTACK, CombatStatType.ATTACK),
            baseResistances = resMap(stun = ResistanceCategory.HIGH, sleep = ResistanceCategory.HIGH, burn = ResistanceCategory.MODERATE, energyDisrupt = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilMorphDisruption, abilEnergyDrain, abilCoordinatedBarrage),
            attackPatterns = listOf("Z-Staff Crimson Bolt", "Emperor's Grid Siphon", "Dark Throne Eruption"),
            specialMechanics = listOf("Phase Shift at 55% HP", "Recurring Boss Adaptation"),
            observedBehaviorSummary = "Emperor of Evil; drains Ranger energy and disrupts Morphin circuits with Z-Staff lightning.",
            tacticalNotes = "Energy Disruption counter-jams his Z-Staff while Armor Break opens burst windows.",
            isRecurringBoss = true,
            color = Color(0xFFD90429),
        ),
        EnemyCodexProfile(
            enemyKey = "serpentera",
            displayName = "Serpentera Dreadnought",
            faction = EnemyFaction.ZEDDS_EMPIRE,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.VANGUARD, CombatStatType.RANGED_ATTACK, CombatStatType.ATTACK),
            baseResistances = resMap(burn = ResistanceCategory.HIGH, stun = ResistanceCategory.HIGH, energyDisrupt = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilCoordinatedBarrage, abilEnergyDrain),
            attackPatterns = listOf("Dragon Maw Annihilator", "Reactor Drain Sweep"),
            specialMechanics = listOf("High-Drain Reactor: Vulnerable to Energy Disruption."),
            observedBehaviorSummary = "Zedd's colossal war-dragon zord with terrifying beam output.",
            tacticalNotes = "Exploit its reactor instability with Energy Disruption and Armor Break.",
            isRecurringBoss = true,
            color = Color(0xFF9D0208),
        ),

        // === MESOGOG'S DINO LAB ===
        EnemyCodexProfile(
            enemyKey = "tyrannodrone",
            displayName = "Tyrannodrone",
            faction = EnemyFaction.MESOGOG_LAB,
            visualTier = EnemyVisualTier.STANDARD,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR),
            baseResistances = resMap(poison = ResistanceCategory.MODERATE, burn = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.BURN, StatusEffectType.STUN),
            abilities = emptyList(),
            attackPatterns = listOf("Feral Claw Rush", "Pack Takedown"),
            specialMechanics = listOf("Pack Aggression: Targets wounded Rangers."),
            observedBehaviorSummary = "Bio-engineered reptilian drones that attack relentlessly in packs.",
            tacticalNotes = "Burn wears down their packs quickly and Stun breaks their momentum.",
            color = Color(0xFF4F5D75),
        ),
        EnemyCodexProfile(
            enemyKey = "zeltrax",
            displayName = "Zeltrax",
            faction = EnemyFaction.MESOGOG_LAB,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.MARKSMAN, CombatStatType.SPEED, CombatStatType.RANGED_ATTACK),
            baseResistances = resMap(burn = ResistanceCategory.HIGH, atkDown = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.WEAKEN, StatusEffectType.STUN),
            abilities = listOf(abilArmorBreak, abilCombatLockdown),
            attackPatterns = listOf("Cyborg Axe Cleave", "Lockdown Plasma Shot"),
            specialMechanics = listOf("Ruthless Duelist: Locks down high-threat Rangers before bursting."),
            observedBehaviorSummary = "Armored cyborg commander combining heavy axe cleaves with Combat Lockdown.",
            tacticalNotes = "Attack Down blunts his lethal burst; Stun interrupts his lockdown combo.",
            isRecurringBoss = true,
            color = Color(0xFF7209B7),
        ),

        // === TROOBIAN ARMADA ===
        EnemyCodexProfile(
            enemyKey = "krybot_trooper",
            displayName = "Krybot Trooper",
            faction = EnemyFaction.TROOBIAN_ARMADA,
            visualTier = EnemyVisualTier.STANDARD,
            archetypeProfile = ArchetypeProfile(CombatArchetype.MARKSMAN),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, energyDisrupt = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.STUN),
            abilities = emptyList(),
            attackPatterns = listOf("Laser Carbine Burst", "Suppressive Fire"),
            specialMechanics = listOf("Synthetic Frame: Resistant to biological Poison, vulnerable to EMP disruption."),
            observedBehaviorSummary = "Mechanized Troobian infantry firing coordinated laser volleys.",
            tacticalNotes = "Use Energy Disruption and Stun rather than Poison against robotic Krybots.",
            color = Color(0xFF495057),
        ),
        EnemyCodexProfile(
            enemyKey = "blue_head_krybot",
            displayName = "Blue-Head Krybot",
            faction = EnemyFaction.TROOBIAN_ARMADA,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, energyDisrupt = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilEnergyDisrupt),
            attackPatterns = listOf("Tactical Relay Pulse", "Plasma Carbine"),
            specialMechanics = listOf("Field Commander: Coordinates Krybot fire onto priority targets."),
            observedBehaviorSummary = "Officer-class Krybot disrupting Ranger EP cycles while directing squad fire.",
            tacticalNotes = "Energy Disruption overloads its command processor quickly.",
            color = Color(0xFF1D4ED8),
        ),
        EnemyCodexProfile(
            enemyKey = "orange_head_krybot",
            displayName = "Orange-Head Krybot",
            faction = EnemyFaction.TROOBIAN_ARMADA,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, burn = ResistanceCategory.HIGH, armorBreak = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.STUN),
            abilities = listOf(abilArmorBreak),
            attackPatterns = listOf("Heavy Cannon Bash", "Siege Breacher"),
            specialMechanics = listOf("Heavy Exo-Hull: Resists Poison and thermal damage."),
            observedBehaviorSummary = "Armored siege Krybot built to crack Ranger frontlines.",
            tacticalNotes = "Armor Break strips its plating so precision strikers can eliminate it.",
            color = Color(0xFFF77F00),
        ),
        EnemyCodexProfile(
            enemyKey = "morgana",
            displayName = "Morgana",
            faction = EnemyFaction.TROOBIAN_ARMADA,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(sleep = ResistanceCategory.HIGH, accDown = ResistanceCategory.LOW, energyDisrupt = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ACCURACY_DOWN, StatusEffectType.ENERGY_DISRUPTION),
            abilities = listOf(abilMorphDisruption, abilSquadRally),
            attackPatterns = listOf("Arcane Ribbon Hex", "Troobian Barrier Command"),
            specialMechanics = listOf("Battlefield Support: Shields Troobian elites and disrupts Morphin energy."),
            observedBehaviorSummary = "Cunning Troobian tactician balancing ally shields with Morphin Disruption.",
            tacticalNotes = "Disrupt her energy reserves first to stop her from shielding Emperor Gruumm.",
            color = Color(0xFF9D4EDD),
        ),
        EnemyCodexProfile(
            enemyKey = "emperor_gruumm",
            displayName = "Emperor Gruumm",
            faction = EnemyFaction.TROOBIAN_ARMADA,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.CONDUIT, CombatStatType.RANGED_ATTACK, CombatStatType.SPECIAL_ATTACK),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, stun = ResistanceCategory.HIGH, armorBreak = ResistanceCategory.LOW, atkDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.WEAKEN),
            abilities = listOf(abilGridSuppression, abilCombatLockdown, abilCoordinatedBarrage),
            attackPatterns = listOf("Imperial Scepter Lance", "Orbital Lockdown", "Troobian Decree"),
            specialMechanics = listOf("Bridge Command Phase Shift", "Recurring Boss Adaptation"),
            observedBehaviorSummary = "Supreme Troobian conqueror who punishes over-reliance on buffs with Grid Suppression and Lockdown.",
            tacticalNotes = "Keep Attack Down and Armor Break rolling while cleansing Lockdown before Ultimate turns.",
            isRecurringBoss = true,
            color = Color(0xFF0077B6),
        ),
        EnemyCodexProfile(
            enemyKey = "omni_titan",
            displayName = "Omni-Magnificence Titan",
            faction = EnemyFaction.TROOBIAN_ARMADA,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, sleep = ResistanceCategory.VERY_HIGH, energyDisrupt = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilGridSuppression, abilCoordinatedBarrage),
            attackPatterns = listOf("Magnificence Particle Beam", "Gravity Well Crush"),
            specialMechanics = listOf("Neural Core Titan: Highly susceptible to Energy Disruption."),
            observedBehaviorSummary = "Gruumm's gigantic bio-mechanical flagship entity.",
            tacticalNotes = "Disrupt its neural reactor and unleash full Megazord Finishers.",
            color = Color(0xFF023E8A),
        ),

        // === LORD DRAKKON'S REGIME ===
        EnemyCodexProfile(
            enemyKey = "ranger_sentry",
            displayName = "Ranger Sentry",
            faction = EnemyFaction.DRAKKON_REGIME,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(stun = ResistanceCategory.MODERATE, armorBreak = ResistanceCategory.LOW, sleep = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.SLEEP, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilArmorBreak),
            attackPatterns = listOf("Militarized Grid Formation", "Sentry Breacher Strike"),
            specialMechanics = listOf("Disciplined Doctrine: Coordinates focus fire with fellow Sentries."),
            observedBehaviorSummary = "Drakkon's elite conscripted troopers armed with counterfeit Morphin gear.",
            tacticalNotes = "Sleep breaks their tight formation discipline; Armor Break strips their composite plating.",
            color = Color(0xFFBA181B),
        ),
        EnemyCodexProfile(
            enemyKey = "finster_5",
            displayName = "Finster-5",
            faction = EnemyFaction.DRAKKON_REGIME,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, energyDisrupt = ResistanceCategory.LOW, burn = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.BURN),
            abilities = listOf(abilSquadRally, abilCorruption),
            attackPatterns = listOf("Corrupted Grid Synthesis", "Alchemical Ward"),
            specialMechanics = listOf("Grid Chemist: Reinforces Regime allies while spreading Corruption."),
            observedBehaviorSummary = "Cybernetic alchemist sustaining Drakkon's vanguard with corrupted energy.",
            tacticalNotes = "Eliminate or Energy-Disrupt early so he cannot stack Corruption and Shields.",
            color = Color(0xFF6F42C1),
        ),
        EnemyCodexProfile(
            enemyKey = "psycho_red",
            displayName = "Psycho Red",
            faction = EnemyFaction.DRAKKON_REGIME,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.VANGUARD, CombatStatType.SPEED, CombatStatType.ATTACK),
            baseResistances = resMap(burn = ResistanceCategory.HIGH, stun = ResistanceCategory.HIGH, atkDown = ResistanceCategory.LOW, accDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.WEAKEN, StatusEffectType.ACCURACY_DOWN),
            abilities = listOf(abilCorruption, abilCombatLockdown),
            attackPatterns = listOf("Psycho Sword Frenzy", "Obsessive Hunter Lockdown"),
            specialMechanics = listOf("Hyper-Aggression: Relentlessly pursues high-damage Rangers."),
            observedBehaviorSummary = "Ferocious dark mirror of Red Rangers; applies Corruption and Combat Lockdown.",
            tacticalNotes = "Stack Attack Down and Accuracy Down to survive his berserker turns.",
            color = Color(0xFFE5383B),
        ),
        EnemyCodexProfile(
            enemyKey = "ranger_slayer",
            displayName = "Ranger Slayer",
            faction = EnemyFaction.DRAKKON_REGIME,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.INFILTRATOR, CombatStatType.RANGED_ATTACK, CombatStatType.SPEED),
            baseResistances = resMap(sleep = ResistanceCategory.HIGH, accDown = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ACCURACY_DOWN, StatusEffectType.STUN),
            abilities = listOf(abilArmorBreak, abilMorphDisruption),
            attackPatterns = listOf("Bow of Darkness Snipe", "Shadow Grapple Disruption"),
            specialMechanics = listOf("Deadeye Marksman: Targets fragile supports and disrupts Morphin circuits."),
            observedBehaviorSummary = "Precision bow-wielder capable of shutting down backline Rangers.",
            tacticalNotes = "Accuracy Down severely hampers her sniping; Stun opens her to melee bursts.",
            color = Color(0xFFE056FD),
        ),
        EnemyCodexProfile(
            enemyKey = "lord_drakkon",
            displayName = "Lord Drakkon",
            faction = EnemyFaction.DRAKKON_REGIME,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT, CombatStatType.SPEED, CombatStatType.SPECIAL_ATTACK),
            baseResistances = resMap(
                burn = ResistanceCategory.HIGH,
                poison = ResistanceCategory.HIGH,
                stun = ResistanceCategory.VERY_HIGH,
                sleep = ResistanceCategory.VERY_HIGH,
                armorBreak = ResistanceCategory.LOW,
                energyDisrupt = ResistanceCategory.LOW,
            ),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.ENERGY_DISRUPTION),
            abilities = listOf(abilGridSuppression, abilCorruption, abilCombatLockdown),
            attackPatterns = listOf("Saba-Dragon Twin Sever", "Shattered Grid Decree", "Sovereign Corruption"),
            specialMechanics = listOf("Dual-Morpher Phase Shift", "Recurring Boss Adaptation"),
            observedBehaviorSummary = "Tyrant wielding corrupted Green & White Ranger powers; adapts to repeated Ranger tactics.",
            tacticalNotes = "Rotate tactics to counter his adaptation; Armor Break + Energy Disruption expose his Morpher.",
            isRecurringBoss = true,
            color = Color(0xFF00C853),
        ),
        EnemyCodexProfile(
            enemyKey = "grid_colossus",
            displayName = "Grid Colossus Mk-X",
            faction = EnemyFaction.DRAKKON_REGIME,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT, CombatStatType.ATTACK, CombatStatType.SPECIAL_ATTACK),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, stun = ResistanceCategory.HIGH, energyDisrupt = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilGridSuppression, abilCoordinatedBarrage),
            attackPatterns = listOf("Nexus Annihilation Beam", "Aegis Shatter Stomp"),
            specialMechanics = listOf("Shattered Grid Core: Overloads under sustained Energy Disruption."),
            observedBehaviorSummary = "Drakkon's ultimate war-machine powered by stolen Morphin energy.",
            tacticalNotes = "Strip its armor and disrupt its Grid core before committing Megazord Finishers.",
            isRecurringBoss = true,
            color = CyberCyan,
        ),

        // === KING MONDO'S MACHINE EMPIRE (MACHINE MOON BASE) ===
        EnemyCodexProfile(
            enemyKey = "machine_cog",
            displayName = "Machine Empire Cog",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.STANDARD,
            archetypeProfile = ArchetypeProfile(CombatArchetype.ENGINEER),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, energyDisrupt = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.STUN),
            abilities = emptyList(),
            attackPatterns = listOf("Gear-Blade Rush", "Cyclops Optic Snap"),
            specialMechanics = listOf("Clockwork Chassis: Resistant to biological toxins; vulnerable to EMP surges."),
            observedBehaviorSummary = "Standard mechanized Machine Empire foot-soldiers guarding lunar corridors.",
            tacticalNotes = "Use Energy Disruption and Stun to short-circuit Cog packs rapidly.",
            color = Color(0xFFD97706),
        ),
        EnemyCodexProfile(
            enemyKey = "shock_overseer",
            displayName = "Shock Overseer Automaton",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.LESSER_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.ENGINEER, CombatStatType.SPECIAL_ATTACK, CombatStatType.RANGED_DEFENSE),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, stun = ResistanceCategory.MODERATE, energyDisrupt = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilEnergyDisrupt),
            attackPatterns = listOf("Arc Reactor Pulse", "Containment Overload"),
            specialMechanics = listOf("Relay Capacitor: Amplifies allied Machine Empire charge output."),
            observedBehaviorSummary = "Armored lunar security overseer firing electrostatic disruptions.",
            tacticalNotes = "Energy Disruption bleeds its capacitor; Armor Break cracks its alloy plating.",
            color = Color(0xFF0EA5E9),
        ),
        EnemyCodexProfile(
            enemyKey = "klank_orbus",
            displayName = "Klank & Orbus",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.ENGINEER, CombatArchetype.CONDUIT, CombatStatType.HP, CombatStatType.SPECIAL_ATTACK),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, energyDisrupt = ResistanceCategory.LOW, accDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ACCURACY_DOWN),
            abilities = listOf(abilSquadRally, abilMorphDisruption),
            attackPatterns = listOf("Orbus Growth Volley", "Clockwork Wrench Toss"),
            specialMechanics = listOf("Royal Quartermasters: Shields allied Machine officers and scrambles Morphin frequency."),
            observedBehaviorSummary = "Floor 1 wardens of the Machine Moon Base who shield allies and toss Orbus artillery.",
            tacticalNotes = "Focus Klank before he chains shield rallies with Orbus.",
            color = Color(0xFFF59E0B),
        ),
        EnemyCodexProfile(
            enemyKey = "prince_sprocket",
            displayName = "Prince Sprocket",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.ENGINEER, CombatStatType.SPEED, CombatStatType.RANGED_DEFENSE),
            baseResistances = resMap(sleep = ResistanceCategory.HIGH, atkDown = ResistanceCategory.LOW, stun = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.WEAKEN, StatusEffectType.STUN),
            abilities = listOf(abilCombatLockdown, abilEnergyDisrupt),
            attackPatterns = listOf("Royal Sabotage Trap", "Clockwork Ambush"),
            specialMechanics = listOf("Floor 2 Trapmaker: Inflicts Combat Lockdown on high-EP Rangers."),
            observedBehaviorSummary = "Cunning lunar prince who springs high-voltage ambushes across Floor 2.",
            tacticalNotes = "Apply Attack Down to dampen his ambush bursts and stun before his lockdown turns.",
            color = Color(0xFFFB7185),
        ),
        EnemyCodexProfile(
            enemyKey = "princess_archerina",
            displayName = "Princess Archerina",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.MARKSMAN),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, accDown = ResistanceCategory.LOW, armorBreak = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ACCURACY_DOWN, StatusEffectType.ARMOR_BREAK),
            abilities = listOf(abilArmorBreak, abilCoordinatedBarrage),
            attackPatterns = listOf("Heart-Seeker Laser Arrow", "Royal Volley"),
            specialMechanics = listOf("Precision Marksman: Ignores loose cover and marks backline targets."),
            observedBehaviorSummary = "Deadly lunar sharpshooter commanding Floor 3 with armor-piercing laser arrows.",
            tacticalNotes = "Accuracy Down breaks her lethal crit rhythm while Armor Break cuts down her chassis.",
            color = Color(0xFFEC4899),
        ),
        EnemyCodexProfile(
            enemyKey = "prince_gasket",
            displayName = "Prince Gasket",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR, CombatStatType.ATTACK, CombatStatType.SPEED),
            baseResistances = resMap(burn = ResistanceCategory.HIGH, stun = ResistanceCategory.HIGH, armorBreak = ResistanceCategory.LOW, atkDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.WEAKEN),
            abilities = listOf(abilArmorBreak, abilCombatLockdown),
            attackPatterns = listOf("Arena Duelist Glaive", "Sovereign Counterstance"),
            specialMechanics = listOf("Warlord Duelist: Demands heavy Armor Break to breach his royal alloy."),
            observedBehaviorSummary = "King Mondo's eldest heir guarding Floor 4 with relentless glaive strikes.",
            tacticalNotes = "Strip his heavy vanguard armor first and blunt his counter-strikes with Attack Down.",
            color = Color(0xFF8B5CF6),
        ),
        EnemyCodexProfile(
            enemyKey = "queen_machina",
            displayName = "Queen Machina",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(sleep = ResistanceCategory.VERY_HIGH, energyDisrupt = ResistanceCategory.LOW, burn = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.BURN),
            abilities = listOf(abilGridSuppression, abilSquadRally),
            attackPatterns = listOf("Empress Fan Matrix", "Sovereign Lunar Decree"),
            specialMechanics = listOf("Floor 5 Matriarch: Reinforces royal escorts and suppresses Ultimate gauges."),
            observedBehaviorSummary = "Regal Machine Empire strategist holding the inner sanctum before King Mondo's throne.",
            tacticalNotes = "Interrupt her Grid Suppression cycle with sustained Energy Disruption and Burn.",
            color = Color(0xFFE11D48),
        ),
        EnemyCodexProfile(
            enemyKey = "king_mondo",
            displayName = "King Mondo",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.ENGINEER, CombatStatType.ATTACK, CombatStatType.HP),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, stun = ResistanceCategory.HIGH, sleep = ResistanceCategory.HIGH, armorBreak = ResistanceCategory.LOW, energyDisrupt = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.ENERGY_DISRUPTION),
            abilities = listOf(abilArmorBreak, abilEnergyDrain, abilGridSuppression),
            attackPatterns = listOf("Sword of Damocles Cleave", "Imperial Gearquake", "Lunar Crown Overload"),
            specialMechanics = listOf("Throne Core Phase Shift", "Recurring Boss Adaptation"),
            observedBehaviorSummary = "Ruler of the Machine Empire commanding the Moon Base Vault with the Sword of Damocles.",
            tacticalNotes = "Pair Armor Break with Energy Disruption and reserve Machine-forged passives for Floor 6.",
            isRecurringBoss = true,
            color = MorphinGold,
        ),
        EnemyCodexProfile(
            enemyKey = "giant_king_mondo",
            displayName = "Giant King Mondo",
            faction = EnemyFaction.MACHINE_EMPIRE,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT, CombatStatType.ATTACK, CombatStatType.SPECIAL_ATTACK),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, stun = ResistanceCategory.VERY_HIGH, armorBreak = ResistanceCategory.LOW, energyDisrupt = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.ENERGY_DISRUPTION),
            abilities = listOf(abilArmorBreak, abilCoordinatedBarrage, abilGridSuppression),
            attackPatterns = listOf("Colossal Sword of Damocles", "Moon-Shatter Stomp", "Super Zeo Clash"),
            specialMechanics = listOf("Zord-Scale Emperor: Built to test the Super Zeo Megazord."),
            observedBehaviorSummary = "Overclocked colossal form of King Mondo challenging Megazord squads above the Moon Base.",
            tacticalNotes = "Unleash Super Zeo Megazord finishers after disrupting his chest reactor.",
            isRecurringBoss = true,
            color = Color(0xFFB45309),
        ),

        // === MORPHIN GRID ANOMALIES (Zord Missions / Events / Earth Prime / Battle Towers) ===
        EnemyCodexProfile(
            enemyKey = "dread_general_vexor",
            displayName = "Dread General Vexor",
            faction = EnemyFaction.GRID_ANOMALIES,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT, CombatStatType.ATTACK, CombatStatType.SPECIAL_ATTACK),
            baseResistances = resMap(stun = ResistanceCategory.HIGH, sleep = ResistanceCategory.HIGH, armorBreak = ResistanceCategory.LOW, energyDisrupt = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.ENERGY_DISRUPTION),
            abilities = listOf(abilArmorBreak, abilMorphDisruption, abilCoordinatedBarrage),
            attackPatterns = listOf("Rift Cleaver Assault", "Prime Nexus Rupture", "Sovereign Command Strike"),
            specialMechanics = listOf("Earth Prime Vanguard Boss: Escalates force across Act I encounters."),
            observedBehaviorSummary = "Dimensional warlord spearheading the Earth Prime invasion across Act I.",
            tacticalNotes = "Crack his Vanguard plating early and cleanse Morph Disruption before burst phases.",
            isRecurringBoss = true,
            color = Color(0xFFDC2626),
        ),
        EnemyCodexProfile(
            enemyKey = "archon_malakor",
            displayName = "Archon Malakor",
            faction = EnemyFaction.GRID_ANOMALIES,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.INFILTRATOR, CombatStatType.SPECIAL_ATTACK, CombatStatType.SPEED),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, stun = ResistanceCategory.VERY_HIGH, energyDisrupt = ResistanceCategory.LOW, atkDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.WEAKEN),
            abilities = listOf(abilGridSuppression, abilCorruption, abilCombatLockdown),
            attackPatterns = listOf("Void Singularity Lance", "Act II Eclipse Decree", "Grid Inversion Pulse"),
            specialMechanics = listOf("Act II Sovereign: Chains Corruption with Grid Suppression on Prime squads."),
            observedBehaviorSummary = "Mastermind behind Earth Prime Act II's cosmic rift storm.",
            tacticalNotes = "Keep Attack Down and Energy Disruption active to break his eclipse rotation.",
            isRecurringBoss = true,
            color = ShadowViolet,
        ),
        EnemyCodexProfile(
            enemyKey = "trakeena_sovereign",
            displayName = "Trakeena & Stingwinger Swarm",
            faction = EnemyFaction.GRID_ANOMALIES,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.MARKSMAN, CombatStatType.SPEED, CombatStatType.RANGED_ATTACK),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, burn = ResistanceCategory.LOW, accDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.BURN, StatusEffectType.ACCURACY_DOWN),
            abilities = listOf(abilVenomLash, abilCoordinatedBarrage),
            attackPatterns = listOf("Scorpion Stinger Flurry", "Villamax Vanguard March", "Stingwinger Barrage"),
            specialMechanics = listOf("Tower 4 Apex: Leads Villamax & Stingwingers atop the Stratoforce Tower."),
            observedBehaviorSummary = "Insectoid empress commanding Battle Tower 4 alongside Villamax and Stingwinger Sentinels.",
            tacticalNotes = "Burn cuts through her carapace while Accuracy Down blunts Stingwinger ambushes.",
            isRecurringBoss = true,
            color = Color(0xFF10B981),
        ),
        EnemyCodexProfile(
            enemyKey = "dai_shi_general",
            displayName = "Dai Shi Phantom General",
            faction = EnemyFaction.GRID_ANOMALIES,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.VANGUARD, CombatStatType.SPEED, CombatStatType.ATTACK),
            baseResistances = resMap(sleep = ResistanceCategory.HIGH, stun = ResistanceCategory.LOW, atkDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.STUN, StatusEffectType.WEAKEN),
            abilities = listOf(abilArmorBreak, abilCombatLockdown),
            attackPatterns = listOf("Phantom Beast Roar", "Camille Venom Strike", "Rinshi Swarm Ambush"),
            specialMechanics = listOf("Jungle Tower Warden: Pairs fast Phantom combos with Rinshi & Camille flanks."),
            observedBehaviorSummary = "Phantom lion warlord guarding elite Battle Tower and Jungle Fury challenge tiers.",
            tacticalNotes = "Stun breaks his multi-strike cadence while Attack Down shields squishy supports.",
            isRecurringBoss = true,
            color = Color(0xFF7C3AED),
        ),
        EnemyCodexProfile(
            enemyKey = "master_vile",
            displayName = "Master Vile",
            faction = EnemyFaction.GRID_ANOMALIES,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(poison = ResistanceCategory.HIGH, stun = ResistanceCategory.HIGH, energyDisrupt = ResistanceCategory.LOW, burn = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.BURN),
            abilities = listOf(abilMorphDisruption, abilEnergyDrain),
            attackPatterns = listOf("Orb of Doom Hex", "Skeletal Staff Surge"),
            specialMechanics = listOf("White Falcon Ritualist: Drains Morphin energy across multi-turn sieges."),
            observedBehaviorSummary = "Ancient dark sorcerer encountered in White Falconzord and Lunar Fortress raids.",
            tacticalNotes = "Disrupt his dark Orb channeling early with Energy Disruption and Burn.",
            color = Color(0xFF6D28D9),
        ),
        EnemyCodexProfile(
            enemyKey = "cyclopsis",
            displayName = "Cyclopsis Dreadnought",
            faction = EnemyFaction.GRID_ANOMALIES,
            visualTier = EnemyVisualTier.BOSS,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            baseResistances = resMap(poison = ResistanceCategory.VERY_HIGH, burn = ResistanceCategory.MODERATE, armorBreak = ResistanceCategory.LOW, energyDisrupt = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.ARMOR_BREAK, StatusEffectType.ENERGY_DISRUPTION),
            abilities = listOf(abilArmorBreak, abilEnergyDrain),
            attackPatterns = listOf("Ancient Warzord Cleave", "Cyclops Optic Beam"),
            specialMechanics = listOf("Ancient Chassis: Adapts slowly but hits relentlessly."),
            observedBehaviorSummary = "Goldar's legendary ancient war-machine resurfacing through Grid rifts.",
            tacticalNotes = "Crack its armored hull early and sustain shields through its optic beam.",
            color = RangerCrimson,
        ),
        EnemyCodexProfile(
            enemyKey = "grid_anomaly_guardian",
            displayName = "Grid Anomaly Guardian",
            faction = EnemyFaction.GRID_ANOMALIES,
            visualTier = EnemyVisualTier.MAJOR_ELITE,
            archetypeProfile = ArchetypeProfile(CombatArchetype.CONDUIT),
            baseResistances = resMap(sleep = ResistanceCategory.HIGH, burn = ResistanceCategory.LOW, atkDown = ResistanceCategory.LOW),
            hiddenWeaknesses = listOf(StatusEffectType.BURN, StatusEffectType.WEAKEN),
            abilities = listOf(abilMorphDisruption, abilEnergyDisrupt),
            attackPatterns = listOf("Rift Cascade", "Anomaly Stabilization"),
            specialMechanics = listOf("Tower/Event Construct: Shifts energy between defense and disruption."),
            observedBehaviorSummary = "Dimensional guardian patrolling Battle Towers and special Grid anomalies.",
            tacticalNotes = "Burn and Attack Down steadily dismantle its defensive cadence.",
            color = ShadowViolet,
        ),
    )

    private val byKey: Map<String, EnemyCodexProfile> = profiles.associateBy { it.enemyKey }

    fun profileForKey(enemyKey: String): EnemyCodexProfile =
        byKey[enemyKey] ?: profiles.last()

    /**
     * Maps any concrete enemy instance ID + display name from Campaign, Events, Towers,
     * Machine Moon Base, Earth Prime, or Raids to its canonical Combat Codex profile key.
     */
    fun normalizeCodexKey(enemyId: String, enemyName: String): String {
        val id = enemyId.lowercase()
        val name = enemyName.lowercase()
        val isExplicitNonBossCog = !id.startsWith("boss_") &&
            id != "giant_king_mondo" &&
            (id.contains("cog") || id.contains("conduit_drone") || id.contains("saboteur") || id.contains("royal_guard"))
        return when {
            id.contains("giant_goldar") || name.contains("giant goldar") -> "giant_goldar_titan"
            id.contains("goldar") || name.contains("goldar") -> "goldar"
            isExplicitNonBossCog && (id.contains("shock_overseer") || name.contains("shock overseer")) -> "shock_overseer"
            isExplicitNonBossCog -> "machine_cog"
            id.contains("giant_king_mondo") || name.contains("giant king mondo") -> "giant_king_mondo"
            id.contains("king_mondo") || id.contains("mondo") || name.contains("king mondo") -> "king_mondo"
            id.contains("machina") || name.contains("machina") -> "queen_machina"
            id.contains("gasket") || name.contains("gasket") -> "prince_gasket"
            id.contains("archerina") || name.contains("archerina") -> "princess_archerina"
            id.contains("sprocket") || name.contains("sprocket") -> "prince_sprocket"
            id.contains("klank") || id.contains("orbus") || name.contains("klank") || name.contains("orbus") -> "klank_orbus"
            id.contains("shock_overseer") || name.contains("shock overseer") -> "shock_overseer"
            id.contains("cog") || name.contains("cog ") || name.endsWith(" cog") -> "machine_cog"
            id.contains("zputty_cpt") || name.contains("z-putty captain") -> "zputty_captain"
            id.contains("zputty") || name.contains("z-putty") -> "zputty_patroller"
            id.contains("putty") || name.contains("putty") -> "putty_patroller"
            id.contains("tenga") || id.contains("tengu") || name.contains("tenga") || name.contains("tengu") -> "tenga_warrior"
            id.contains("eye_guy") || name.contains("eye guy") -> "eye_guy"
            id.contains("snizzard") || name.contains("snizzard") -> "snizzard"
            id.contains("pirantis") || name.contains("pirantis") -> "pirantishead"
            id.contains("saliguana") || name.contains("saliguana") -> "saliguana"
            id.contains("scorpina") || name.contains("scorpina") -> "scorpina"
            id.contains("zedd") || name.contains("zedd") -> "lord_zedd"
            id.contains("serpentera") || name.contains("serpentera") -> "serpentera"
            id.contains("tyrannodrone") || name.contains("tyrannodrone") -> "tyrannodrone"
            id.contains("zeltrax") || name.contains("zeltrax") -> "zeltrax"
            id.contains("blue_krybot") || name.contains("blue-head") -> "blue_head_krybot"
            id.contains("orange_krybot") || name.contains("orange-head") -> "orange_head_krybot"
            id.contains("krybot") || name.contains("krybot") -> "krybot_trooper"
            id.contains("morgana") || name.contains("morgana") -> "morgana"
            id.contains("gruumm") || name.contains("gruumm") -> "emperor_gruumm"
            id.contains("omni") || name.contains("omni") -> "omni_titan"
            id.contains("finster") || name.contains("finster") -> "finster_5"
            id.contains("psycho") || name.contains("psycho") -> "psycho_red"
            id.contains("slayer") || name.contains("slayer") -> "ranger_slayer"
            id.contains("drakkon_titan") || id.contains("grid_colossus") || name.contains("colossus") -> "grid_colossus"
            id.contains("drakkon") || name.contains("drakkon") -> "lord_drakkon"
            id.contains("sentry") || name.contains("sentry") || id.contains("drakkon_guard") -> "ranger_sentry"
            id.contains("malakor") || name.contains("malakor") -> "archon_malakor"
            id.contains("vexor") || id.contains("ep_major_foe") || name.contains("vexor") -> "dread_general_vexor"
            id.contains("trakeena") || id.contains("villamax") || id.contains("stingwinger") ||
                name.contains("trakeena") || name.contains("villamax") || name.contains("stingwinger") -> "trakeena_sovereign"
            id.contains("dai_shi") || id.contains("daishi") || id.contains("camille") || id.contains("rinshi") ||
                name.contains("dai shi") || name.contains("camille") || name.contains("rinshi") -> "dai_shi_general"
            id.contains("vile") || id.contains("rito") || name.contains("master vile") || name.contains("rito") -> "master_vile"
            id.contains("cyclopsis") || name.contains("cyclopsis") -> "cyclopsis"
            else -> "grid_anomaly_guardian"
        }
    }

    fun profileForEnemy(enemyId: String, enemyName: String): EnemyCodexProfile =
        profileForKey(normalizeCodexKey(enemyId, enemyName))

    /**
     * Resolves the qualitative [ResistanceCategory] for a specific status effect on an enemy
     * at a given [StoryDifficulty].
     */
    fun resistanceFor(
        profile: EnemyCodexProfile,
        status: StatusEffectType,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    ): ResistanceCategory {
        val base = profile.baseResistances[status] ?: ResistanceCategory.MODERATE
        val isWeakness = status in profile.hiddenWeaknesses
        val shift = when {
            difficulty == StoryDifficulty.NORMAL -> 0
            isWeakness && difficulty == StoryDifficulty.NIGHTMARE -> 1
            isWeakness -> 0
            else -> difficulty.resistanceStepShift
        }
        return base.shiftBy(shift)
    }

    /**
     * Computes status effectiveness multiplier (scaling potency/DoT/shred — NEVER duration,
     * and NEVER returning 0% immunity). Confirmed weaknesses boost effectiveness cleanly.
     */
    fun statusEffectivenessMultiplier(
        profile: EnemyCodexProfile,
        status: StatusEffectType,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    ): Float {
        if (status in profile.hiddenWeaknesses) {
            return when (difficulty) {
                StoryDifficulty.NORMAL -> 1.35f
                StoryDifficulty.HARD -> 1.30f
                StoryDifficulty.EXPERT -> 1.25f
                StoryDifficulty.NIGHTMARE -> 1.18f
            }
        }
        return resistanceFor(profile, status, difficulty).effectivenessMultiplier
    }
}

/**
 * Per-enemy live Combat Codex observation record persisted compactly in
 * [PlayerProfile.codexDiscoveries].
 */
data class CodexEnemyRecord(
    val enemyKey: String,
    val encounters: Int = 0,
    val defeats: Int = 0,
    val discoveredWeaknesses: Set<StatusEffectType> = emptySet(),
    val observedAbilityIds: Set<String> = emptySet(),
    val observedPatterns: Set<String> = emptySet(),
    val observedMechanics: Set<String> = emptySet(),
    val behaviorVerified: Boolean = false,
) {
    fun encode(): String {
        val w = discoveredWeaknesses.joinToString(",") { it.name }
        val a = observedAbilityIds.joinToString(",")
        val p = observedPatterns.joinToString(",")
        val m = observedMechanics.joinToString(",")
        val v = if (behaviorVerified) "1" else "0"
        return "$encounters|$defeats|$w|$a|$p|$m|$v"
    }

    fun merge(other: CodexEnemyRecord): CodexEnemyRecord = CodexEnemyRecord(
        enemyKey = enemyKey,
        encounters = encounters + other.encounters,
        defeats = defeats + other.defeats,
        discoveredWeaknesses = discoveredWeaknesses + other.discoveredWeaknesses,
        observedAbilityIds = observedAbilityIds + other.observedAbilityIds,
        observedPatterns = observedPatterns + other.observedPatterns,
        observedMechanics = observedMechanics + other.observedMechanics,
        behaviorVerified = behaviorVerified || other.behaviorVerified,
    )

    companion object {
        fun decode(enemyKey: String, raw: String?): CodexEnemyRecord {
            if (raw.isNullOrBlank()) return CodexEnemyRecord(enemyKey)
            val parts = raw.split("|")
            val enc = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val def = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val weak = parts.getOrNull(2).orEmpty().split(",")
                .mapNotNull { token -> StatusEffectType.entries.firstOrNull { it.name == token.trim() } }
                .toSet()
            val abil = parts.getOrNull(3).orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            val pat = parts.getOrNull(4).orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            val mech = parts.getOrNull(5).orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            val ver = parts.getOrNull(6) == "1"
            return CodexEnemyRecord(
                enemyKey = enemyKey,
                encounters = enc,
                defeats = def,
                discoveredWeaknesses = weak,
                observedAbilityIds = abil,
                observedPatterns = pat,
                observedMechanics = mech,
                behaviorVerified = ver,
            )
        }
    }
}

enum class CodexCompletionFilter(val label: String) {
    ALL("All"),
    UNDISCOVERED("Undiscovered"),
    IN_PROGRESS("In Progress"),
    COMPLETED("100% Verified"),
}

enum class CodexTab(val label: String) {
    DOSSIERS("Enemies"),
    RANGERS("Rangers"),
    ZORDS("Zords"),
    SYSTEMS("Systems"),
    FACTIONS("Factions"),
    MILESTONES("Milestones"),
}

enum class CodexSortOption(val label: String) {
    DEFAULT("Faction Order"),
    THREAT_TIER("Threat Tier"),
    VERIFICATION("Verification %"),
    NAME("Name"),
}

/**
 * Single synchronized Combat Codex session state shared between BOTH access points
 * (Main Navigation and Collection/Roster).
 */
data class CodexSessionState(
    val activeTab: CodexTab = CodexTab.DOSSIERS,
    val selectedEnemyKey: String? = null,
    val searchQuery: String = "",
    val sortOption: CodexSortOption = CodexSortOption.DEFAULT,
    val factionFilter: EnemyFaction? = null,
    val tierFilter: EnemyVisualTier? = null,
    val roleFilter: CombatArchetype? = null,
    val discoveredWeaknessFilter: StatusEffectType? = null,
    val completionFilter: CodexCompletionFilter = CodexCompletionFilter.ALL,
    val scrollIndex: Int = 0,
) {
    val activeFilterCount: Int
        get() = listOfNotNull(
            factionFilter,
            tierFilter,
            roleFilter,
            discoveredWeaknessFilter,
            completionFilter.takeIf { it != CodexCompletionFilter.ALL },
        ).size + if (searchQuery.isNotBlank()) 1 else 0
}

data class ResolvedCodexEntry(
    val profile: EnemyCodexProfile,
    val record: CodexEnemyRecord,
    val completionPercent: Int,
    val discoveredWeaknesses: List<StatusEffectType>,
    val undiscoveredWeaknessCount: Int,
    val isEncountered: Boolean,
    val isFullyVerified: Boolean,
)

data class CodexRewardDef(
    val rewardKey: String,
    val title: String,
    val subtitle: String,
    val requiredPercent: Int = 100,
    val coins: Int = 0,
    val crystals: Int = 0,
    val upgradeCores: Int = 0,
    val zordAlloys: Int = 0,
    val supplyKeys: Int = 0,
    val gemColor: GemColor? = null,
    val gemTier: GemTier? = null,
    val gemAmount: Int = 0,
    val suitFormId: String? = null,
)

enum class CodexRewardSection(val label: String) {
    MILESTONES("Milestones"),
    FACTIONS("Factions"),
    DOSSIERS("Dossiers"),
}

data class CodexResearchSummary(
    val entries: List<ResolvedCodexEntry>,
    val overallPercent: Int,
    val factionPercents: Map<EnemyFaction, Int>,
    val milestones: List<CodexRewardDef>,
    val discoveredWeaknessPool: List<StatusEffectType>,
    val claimableCount: Int,
)

/**
 * Pure engine computing Combat Codex research completion %, search/filtering (strictly
 * never leaking undiscovered weaknesses), and existing-resource reward eligibility.
 * No combat stat bonuses or enemy debuffs are ever granted by Codex rewards.
 */
object CombatCodexEngine {

    val overallMilestones: List<CodexRewardDef> = listOf(
        CodexRewardDef(
            rewardKey = "codex_milestone_25",
            title = "25% Field Intelligence",
            subtitle = "Verify 25% of total Combat Codex entries",
            requiredPercent = 25,
            coins = 450,
            crystals = 45,
            upgradeCores = 4,
            gemColor = GemColor.BLUE,
            gemTier = GemTier.SMALL,
            gemAmount = 6,
            suitFormId = "suit_mystic_green_legend",
        ),
        CodexRewardDef(
            rewardKey = "codex_milestone_50",
            title = "50% Tactical Archive",
            subtitle = "Verify 50% of total Combat Codex entries",
            requiredPercent = 50,
            coins = 850,
            crystals = 85,
            upgradeCores = 8,
            zordAlloys = 4,
            supplyKeys = 2,
            gemColor = GemColor.RED,
            gemTier = GemTier.MEDIUM,
            gemAmount = 5,
            suitFormId = "suit_mystic_blue_legend",
        ),
        CodexRewardDef(
            rewardKey = "codex_milestone_75",
            title = "75% Master Reconnaissance",
            subtitle = "Verify 75% of total Combat Codex entries",
            requiredPercent = 75,
            coins = 1400,
            crystals = 140,
            upgradeCores = 12,
            zordAlloys = 6,
            supplyKeys = 3,
            gemColor = GemColor.GREEN,
            gemTier = GemTier.LARGE,
            gemAmount = 4,
            suitFormId = "suit_mystic_red_legend",
        ),
        CodexRewardDef(
            rewardKey = "codex_milestone_100",
            title = "100% Complete Grid Codex",
            subtitle = "Achieve 100% research verification across all known adversaries",
            requiredPercent = 100,
            coins = 2500,
            crystals = 250,
            upgradeCores = 18,
            zordAlloys = 10,
            supplyKeys = 5,
            gemColor = GemColor.YELLOW,
            gemTier = GemTier.SUPER_CHARGED,
            gemAmount = 3,
            suitFormId = "suit_in_space_silver_megavoyager",
        ),
    )

    private val profileSuitRewardsByEnemyKey: Map<String, String> = mapOf(
        "zeltrax" to "suit_dino_red_super",
        "tyrannodrone" to "suit_dino_yellow_super",
        "putty_patroller" to "suit_mmpr_blue_metallic",
        "goldar" to "suit_mmpr_ninjor_battle",
        "krybot_trooper" to "suit_spd_green_swat",
        "morgana" to "suit_spd_blue_swat",
        "scorpina" to "suit_turbo_yellow_overdrive",
        "eye_guy" to "suit_ninja_green_super_samurai",
    )

    private val factionSuitRewardsByFaction: Map<EnemyFaction, String> = mapOf(
        EnemyFaction.MESOGOG_LAB to "suit_dino_white_super",
        EnemyFaction.RITAS_ARMADA to "suit_mmpr_pink_metallic",
        EnemyFaction.ZEDDS_EMPIRE to "suit_mmpr_white_metallic",
        EnemyFaction.TROOBIAN_ARMADA to "suit_spd_red_swat",
        EnemyFaction.DRAKKON_REGIME to "suit_in_space_red_astro",
        EnemyFaction.GRID_ANOMALIES to "suit_ninja_navy_plate",
    )

    fun profileCompletionReward(profile: EnemyCodexProfile): CodexRewardDef = CodexRewardDef(
        rewardKey = "codex_profile_${profile.enemyKey}",
        title = "${profile.displayName} Dossier Complete",
        subtitle = "100% research verified for ${profile.displayName}",
        requiredPercent = 100,
        coins = when (profile.visualTier) {
            EnemyVisualTier.STANDARD -> 160
            EnemyVisualTier.LESSER_ELITE -> 220
            EnemyVisualTier.MAJOR_ELITE -> 300
            EnemyVisualTier.BOSS -> 420
        },
        crystals = when (profile.visualTier) {
            EnemyVisualTier.STANDARD -> 15
            EnemyVisualTier.LESSER_ELITE -> 25
            EnemyVisualTier.MAJOR_ELITE -> 35
            EnemyVisualTier.BOSS -> 50
        },
        upgradeCores = if (profile.visualTier == EnemyVisualTier.BOSS) 4 else 2,
        suitFormId = profileSuitRewardsByEnemyKey[profile.enemyKey],
    )

    fun factionCompletionReward(faction: EnemyFaction): CodexRewardDef = CodexRewardDef(
        rewardKey = "codex_faction_${faction.id}",
        title = "${faction.displayName} Complete",
        subtitle = "100% research verified for all ${faction.displayName} units",
        requiredPercent = 100,
        coins = 650,
        crystals = 75,
        upgradeCores = 6,
        zordAlloys = 3,
        supplyKeys = 1,
        suitFormId = factionSuitRewardsByFaction[faction],
    )

    fun resolveEntry(
        profile: EnemyCodexProfile,
        codexDiscoveries: Map<String, String>,
    ): ResolvedCodexEntry {
        val record = CodexEnemyRecord.decode(profile.enemyKey, codexDiscoveries[profile.enemyKey])
        val discoveredWeaknesses = profile.hiddenWeaknesses.filter { it in record.discoveredWeaknesses }
        val undiscoveredCount = (profile.hiddenWeaknesses.size - discoveredWeaknesses.size).coerceAtLeast(0)

        // Completion checkpoints:
        // 1. Encountered (20%)
        // 2. Defeated at least once (20%)
        // 3. Discovered weaknesses (35%, proportional)
        // 4. Observed abilities / attack patterns / behavior (25%, proportional)
        var pct = 0
        if (record.encounters > 0) pct += 20
        if (record.defeats > 0) pct += 20

        val weakWeight = 35
        pct += if (profile.hiddenWeaknesses.isEmpty()) {
            if (record.encounters > 0) weakWeight else 0
        } else {
            ((discoveredWeaknesses.size.toFloat() / profile.hiddenWeaknesses.size) * weakWeight).roundToInt()
        }

        val intelTotal = (profile.abilities.size + 1).coerceAtLeast(1) // +1 for observed behavior/pattern
        val observedAbils = profile.abilities.count { it.id in record.observedAbilityIds }
        val behaviorUnit = if (record.behaviorVerified || record.observedPatterns.isNotEmpty()) 1 else 0
        val intelObserved = (observedAbils + behaviorUnit).coerceAtMost(intelTotal)
        pct += ((intelObserved.toFloat() / intelTotal) * 25f).roundToInt()

        val clampedPct = pct.coerceIn(0, 100)
        return ResolvedCodexEntry(
            profile = profile,
            record = record,
            completionPercent = clampedPct,
            discoveredWeaknesses = discoveredWeaknesses,
            undiscoveredWeaknessCount = undiscoveredCount,
            isEncountered = record.encounters > 0,
            isFullyVerified = clampedPct >= 100,
        )
    }

    fun buildSummary(
        codexDiscoveries: Map<String, String>,
        claimedCodexRewards: List<String>,
    ): CodexResearchSummary {
        val entries = CombatCodexCatalog.profiles.map { resolveEntry(it, codexDiscoveries) }
        val overallPct = if (entries.isEmpty()) 0 else entries.sumOf { it.completionPercent } / entries.size
        val factionPercents = EnemyFaction.entries.associateWith { faction ->
            val group = entries.filter { it.profile.faction == faction }
            if (group.isEmpty()) 0 else group.sumOf { it.completionPercent } / group.size
        }
        val discoveredPool = entries.flatMap { it.discoveredWeaknesses }.distinct().sortedBy { it.label }

        var claimable = overallMilestones.count { m ->
            overallPct >= m.requiredPercent && m.rewardKey !in claimedCodexRewards
        }
        claimable += entries.count { e ->
            e.isFullyVerified && profileCompletionReward(e.profile).rewardKey !in claimedCodexRewards
        }
        claimable += EnemyFaction.entries.count { f ->
            (factionPercents[f] ?: 0) >= 100 && factionCompletionReward(f).rewardKey !in claimedCodexRewards
        }

        return CodexResearchSummary(
            entries = entries,
            overallPercent = overallPct,
            factionPercents = factionPercents,
            milestones = overallMilestones,
            discoveredWeaknessPool = discoveredPool,
            claimableCount = claimable,
        )
    }

    fun findRewardByKey(rewardKey: String): CodexRewardDef? {
        overallMilestones.firstOrNull { it.rewardKey == rewardKey }?.let { return it }
        CombatCodexCatalog.profiles.forEach { p ->
            val r = profileCompletionReward(p)
            if (r.rewardKey == rewardKey) return r
        }
        EnemyFaction.entries.forEach { f ->
            val r = factionCompletionReward(f)
            if (r.rewardKey == rewardKey) return r
        }
        return null
    }

    fun isRewardEligible(
        rewardKey: String,
        summary: CodexResearchSummary,
        claimedCodexRewards: List<String>,
    ): Boolean {
        if (rewardKey in claimedCodexRewards) return false
        overallMilestones.firstOrNull { it.rewardKey == rewardKey }?.let { m ->
            return summary.overallPercent >= m.requiredPercent
        }
        if (rewardKey.startsWith("codex_profile_")) {
            val key = rewardKey.removePrefix("codex_profile_")
            return summary.entries.firstOrNull { it.profile.enemyKey == key }?.isFullyVerified == true
        }
        if (rewardKey.startsWith("codex_faction_")) {
            val id = rewardKey.removePrefix("codex_faction_")
            val faction = EnemyFaction.entries.firstOrNull { it.id == id } ?: return false
            return (summary.factionPercents[faction] ?: 0) >= 100
        }
        return false
    }

    /**
     * Returns all currently claimable Codex reward keys strictly belonging to a single [CodexRewardSection]
     * so each Codex tab maintains its own independent Claim All action.
     */
    fun claimableRewardKeysForSection(
        summary: CodexResearchSummary,
        claimedCodexRewards: List<String>,
        section: CodexRewardSection,
    ): List<String> {
        val claimedSet = claimedCodexRewards.toSet()
        return when (section) {
            CodexRewardSection.MILESTONES -> overallMilestones
                .filter { summary.overallPercent >= it.requiredPercent && it.rewardKey !in claimedSet }
                .map { it.rewardKey }
            CodexRewardSection.FACTIONS -> EnemyFaction.entries
                .filter { (summary.factionPercents[it] ?: 0) >= 100 }
                .map { factionCompletionReward(it).rewardKey }
                .filter { it !in claimedSet }
            CodexRewardSection.DOSSIERS -> summary.entries
                .filter { it.isFullyVerified }
                .map { profileCompletionReward(it.profile).rewardKey }
                .filter { it !in claimedSet }
        }
    }

    /**
     * Filters and searches Codex entries while STRICTLY NEVER exposing or matching
     * undiscovered weaknesses.
     */
    fun filterAndSearch(
        entries: List<ResolvedCodexEntry>,
        session: CodexSessionState,
    ): List<ResolvedCodexEntry> {
        val query = session.searchQuery.trim().lowercase()
        val filtered = entries.filter { entry ->
            val p = entry.profile
            if (session.factionFilter != null && p.faction != session.factionFilter) return@filter false
            if (session.tierFilter != null && p.visualTier != session.tierFilter) return@filter false
            if (session.roleFilter != null &&
                p.archetypeProfile.primary != session.roleFilter &&
                p.archetypeProfile.secondary != session.roleFilter
            ) return@filter false

            // Weakness filter ONLY matches ALREADY DISCOVERED weaknesses!
            if (session.discoveredWeaknessFilter != null &&
                session.discoveredWeaknessFilter !in entry.discoveredWeaknesses
            ) return@filter false

            when (session.completionFilter) {
                CodexCompletionFilter.ALL -> Unit
                CodexCompletionFilter.UNDISCOVERED -> if (entry.isEncountered) return@filter false
                CodexCompletionFilter.IN_PROGRESS -> if (!entry.isEncountered || entry.isFullyVerified) return@filter false
                CodexCompletionFilter.COMPLETED -> if (!entry.isFullyVerified) return@filter false
            }

            if (query.isNotEmpty()) {
                val searchableFields = buildList {
                    add(p.displayName.lowercase())
                    add(p.faction.displayName.lowercase())
                    add(p.visualTier.displayLabel.lowercase())
                    add(p.archetypeProfile.primary.displayName.lowercase())
                    p.archetypeProfile.secondary?.let { add(it.displayName.lowercase()) }
                    // Strictly include ONLY discovered weaknesses in search corpus!
                    entry.discoveredWeaknesses.forEach { add(it.label.lowercase()) }
                }
                if (searchableFields.none { it.contains(query) }) return@filter false
            }
            true
        }
        return when (session.sortOption) {
            CodexSortOption.DEFAULT -> filtered
            CodexSortOption.THREAT_TIER -> filtered.sortedWith(
                compareByDescending<ResolvedCodexEntry> { it.profile.visualTier.ordinal }
                    .thenBy { it.profile.displayName },
            )
            CodexSortOption.VERIFICATION -> filtered.sortedWith(
                compareByDescending<ResolvedCodexEntry> { it.completionPercent }
                    .thenBy { it.profile.displayName },
            )
            CodexSortOption.NAME -> filtered.sortedBy { it.profile.displayName.lowercase() }
        }
    }
}
