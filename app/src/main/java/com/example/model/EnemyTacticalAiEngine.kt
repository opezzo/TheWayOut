package com.example.model

/**
 * Rule-compliant tactical Enemy AI engine.
 *
 * Strictly obeys all combat rules:
 * - Zero hidden player foreknowledge (evaluates only visible battlefield state and past player actions).
 * - Uses only abilities defined in the enemy's own [EnemyCodexProfile] and respects cooldowns & debuffs.
 * - Ordinary [EnemyVisualTier.STANDARD] units remain simple; curated abilities belong to Elites/Bosses.
 * - Anti-stacking cap prevents oppressive enemy-exclusive status spam.
 * - In-battle adaptation tracks repeated player actions and resets cleanly at the start of every battle.
 * - Limited persistent cross-encounter adaptation applies ONLY to designated recurring bosses
 *   ([EnemyCodexProfile.isRecurringBoss] == true).
 */
enum class EnemyActionType {
    BASIC_STRIKE,
    CURATED_ABILITY,
    DEFENSIVE_GUARD,
}

data class EnemyAiSnapshotUnit(
    val id: String,
    val name: String,
    val isAllyToPlayer: Boolean,
    val hp: Int,
    val maxHp: Int,
    val ep: Int,
    val maxEp: Int,
    val atk: Int,
    val def: Int,
    val ultimateEnergy: Int,
    val archetypeProfile: ArchetypeProfile,
    val visualTier: EnemyVisualTier,
    val codexKey: String,
    val activeStatuses: Set<StatusEffectType>,
    val abilityCooldowns: Map<String, Int>,
    val isGuarding: Boolean = false,
) {
    val hpRatio: Float get() = if (maxHp <= 0) 0f else hp.toFloat() / maxHp.toFloat()
    val enemyExclusiveStatusCount: Int get() = activeStatuses.count { it.isEnemyExclusive }
    val hasDebuff: Boolean get() = activeStatuses.any { it.isHarmful }
    val hasShieldOrBuff: Boolean get() = StatusEffectType.SHIELD in activeStatuses || StatusEffectType.EVASION_UP in activeStatuses
}

/**
 * In-battle tactical memory tracking player habits within the current encounter.
 * Always resets to empty when a new battle starts.
 */
data class InBattleAdaptationState(
    val playerBurstAbilityCount: Int = 0,
    val playerGridPowerCount: Int = 0,
    val playerSupportHealCount: Int = 0,
    val playerStatusSpamCount: Int = 0,
    val playerUltimateUses: Int = 0,
    val repeatedMoveKeyCounts: Map<String, Int> = emptyMap(),
) {
    fun recordPlayerAction(
        moveKey: String,
        isGridPower: Boolean,
        isSupportOrHeal: Boolean,
        appliedStatus: Boolean,
        isUltimate: Boolean,
    ): InBattleAdaptationState {
        val nextCounts = repeatedMoveKeyCounts.toMutableMap()
        nextCounts[moveKey] = (nextCounts[moveKey] ?: 0) + 1
        return copy(
            playerBurstAbilityCount = playerBurstAbilityCount + if (isGridPower || isUltimate) 1 else 0,
            playerGridPowerCount = playerGridPowerCount + if (isGridPower) 1 else 0,
            playerSupportHealCount = playerSupportHealCount + if (isSupportOrHeal) 1 else 0,
            playerStatusSpamCount = playerStatusSpamCount + if (appliedStatus) 1 else 0,
            playerUltimateUses = playerUltimateUses + if (isUltimate) 1 else 0,
            repeatedMoveKeyCounts = nextCounts,
        )
    }

    val dominantPlayerPattern: String
        get() = when {
            playerGridPowerCount >= 2 || playerUltimateUses >= 1 -> "GRID_SURGE"
            playerSupportHealCount >= 2 -> "SUPPORT_SUSTAIN"
            playerStatusSpamCount >= 3 -> "STATUS_CONTROL"
            else -> "BALANCED"
        }
}

/**
 * Limited persistent cross-encounter adaptation memory restricted ONLY to designated
 * recurring bosses ([EnemyCodexProfile.isRecurringBoss] == true).
 */
data class BossAdaptationMemory(
    val bossKey: String,
    val lastCounteredPattern: String = "BALANCED",
    val encountersObserved: Int = 0,
) {
    fun encode(): String = "$lastCounteredPattern|$encountersObserved"

    companion object {
        fun decode(bossKey: String, raw: String?): BossAdaptationMemory {
            if (raw.isNullOrBlank()) return BossAdaptationMemory(bossKey)
            val parts = raw.split("|")
            return BossAdaptationMemory(
                bossKey = bossKey,
                lastCounteredPattern = parts.getOrNull(0).orEmpty().ifBlank { "BALANCED" },
                encountersObserved = parts.getOrNull(1)?.toIntOrNull() ?: 0,
            )
        }
    }
}

data class EnemyAiDecision(
    val actionType: EnemyActionType,
    val targetUnitId: String,
    val chosenAbility: EnemyAbilityDef? = null,
    val tacticalIntentLabel: String,
    val patternTag: String,
    val triggeredBossAdaptation: Boolean = false,
)

object EnemyTacticalAiEngine {

    /** Maximum concurrent enemy-exclusive debuffs permitted on any single Ranger. */
    const val MAX_EXCLUSIVE_DEBUFFS_PER_RANGER = 2

    fun chooseAction(
        actor: EnemyAiSnapshotUnit,
        alliedEnemies: List<EnemyAiSnapshotUnit>,
        playerRangers: List<EnemyAiSnapshotUnit>,
        difficulty: StoryDifficulty,
        inBattleAdaptation: InBattleAdaptationState,
        bossMemory: BossAdaptationMemory? = null,
        turnNumber: Int = 1,
    ): EnemyAiDecision {
        require(playerRangers.isNotEmpty()) { "Enemy AI requires at least one living player target." }

        val profile = CombatCodexCatalog.profileForKey(actor.codexKey)
        val role = actor.archetypeProfile.primary

        // Check if recurring boss remembers a prior tactical pattern (ONLY recurring bosses!)
        val activeBossPattern = if (profile.isRecurringBoss && bossMemory != null && bossMemory.encountersObserved > 0) {
            bossMemory.lastCounteredPattern
        } else {
            "BALANCED"
        }
        val effectivePattern = if (inBattleAdaptation.dominantPlayerPattern != "BALANCED") {
            inBattleAdaptation.dominantPlayerPattern
        } else {
            activeBossPattern
        }
        val usingPersistentBossMemory =
            profile.isRecurringBoss &&
                inBattleAdaptation.dominantPlayerPattern == "BALANCED" &&
                activeBossPattern != "BALANCED"

        // 1. Evaluate curated abilities ONLY for Lesser Elite / Major Elite / Boss
        val readyAbilities = if (actor.visualTier.abilitySlotsCap > 0) {
            profile.abilities
                .take(actor.visualTier.abilitySlotsCap)
                .filter { abil -> (actor.abilityCooldowns[abil.id] ?: 0) <= 0 }
        } else {
            emptyList()
        }

        // Squad Coordination: if an enemy teammate is low HP and actor has a support/rally ability, use it!
        val woundedAlly = alliedEnemies.firstOrNull { it.hpRatio < 0.55f }
        if (woundedAlly != null && readyAbilities.isNotEmpty()) {
            val rally = readyAbilities.firstOrNull {
                it.targetMode == EnemyAbilityTargetMode.ALL_ALLIES || it.targetMode == EnemyAbilityTargetMode.LOWEST_HP_ALLY
            }
            if (rally != null) {
                return EnemyAiDecision(
                    actionType = EnemyActionType.CURATED_ABILITY,
                    targetUnitId = woundedAlly.id,
                    chosenAbility = rally,
                    tacticalIntentLabel = "Squad Coordination: Reinforcing ${woundedAlly.name}",
                    patternTag = rally.name,
                    triggeredBossAdaptation = usingPersistentBossMemory,
                )
            }
        }

        // Role + Adaptation ability selection (respecting anti-stacking cap on enemy-exclusive effects)
        val prioritizedAbility = pickBestCuratedAbility(
            actor = actor,
            readyAbilities = readyAbilities,
            playerRangers = playerRangers,
            effectivePattern = effectivePattern,
            difficulty = difficulty,
            turnNumber = turnNumber,
        )

        if (prioritizedAbility != null) {
            val target = pickTargetForAbility(
                ability = prioritizedAbility,
                actor = actor,
                playerRangers = playerRangers,
                alliedEnemies = alliedEnemies,
            )
            return EnemyAiDecision(
                actionType = EnemyActionType.CURATED_ABILITY,
                targetUnitId = target.id,
                chosenAbility = prioritizedAbility,
                tacticalIntentLabel = when (effectivePattern) {
                    "GRID_SURGE" -> "Countering Grid Surge: ${prioritizedAbility.name}"
                    "SUPPORT_SUSTAIN" -> "Pressuring Sustain: ${prioritizedAbility.name}"
                    "STATUS_CONTROL" -> "Disrupting Control: ${prioritizedAbility.name}"
                    else -> "${role.displayName} Tactic: ${prioritizedAbility.name}"
                },
                patternTag = prioritizedAbility.name,
                triggeredBossAdaptation = usingPersistentBossMemory,
            )
        }

        // Vanguard defensive stance if critically wounded and teammates need protection (Hard+ or Elites)
        val hasFragileTeammate = alliedEnemies.any {
            it.id != actor.id &&
                (it.archetypeProfile.primary == CombatArchetype.MARKSMAN || it.archetypeProfile.primary == CombatArchetype.CONDUIT)
        }
        if ((role == CombatArchetype.VANGUARD || role == CombatArchetype.SENTINEL) &&
            actor.hpRatio < 0.42f &&
            !actor.isGuarding &&
            hasFragileTeammate &&
            (difficulty != StoryDifficulty.NORMAL || actor.visualTier != EnemyVisualTier.STANDARD)
        ) {
            return EnemyAiDecision(
                actionType = EnemyActionType.DEFENSIVE_GUARD,
                targetUnitId = actor.id,
                chosenAbility = null,
                tacticalIntentLabel = "Vanguard Guard: Holding the line",
                patternTag = "Vanguard Phalanx",
                triggeredBossAdaptation = false,
            )
        }

        // 2. Role-specific tactical target scoring for Basic Strike
        val bestTarget = selectBasicStrikeTarget(
            actor = actor,
            playerRangers = playerRangers,
            effectivePattern = effectivePattern,
        )
        val patternName = profile.attackPatterns.firstOrNull() ?: "Tactical Strike"
        return EnemyAiDecision(
            actionType = EnemyActionType.BASIC_STRIKE,
            targetUnitId = bestTarget.id,
            chosenAbility = null,
            tacticalIntentLabel = "${role.displayName} Focus -> ${bestTarget.name}",
            patternTag = patternName,
            triggeredBossAdaptation = usingPersistentBossMemory,
        )
    }

    private fun pickBestCuratedAbility(
        actor: EnemyAiSnapshotUnit,
        readyAbilities: List<EnemyAbilityDef>,
        playerRangers: List<EnemyAiSnapshotUnit>,
        effectivePattern: String,
        difficulty: StoryDifficulty,
        turnNumber: Int,
    ): EnemyAbilityDef? {
        if (readyAbilities.isEmpty()) return null
        // On Normal, give players breathing room on Turn 1 before heavy enemy-exclusive debuffs
        val allowExclusive = difficulty != StoryDifficulty.NORMAL || turnNumber >= 2

        val validAbilities = readyAbilities.filter { abil ->
            if (!abil.isEnemyExclusiveMechanic) {
                true
            } else if (!allowExclusive) {
                false
            } else {
                // Respect anti-stacking cap: ensure at least one Ranger can legally receive it
                playerRangers.any { ranger ->
                    ranger.enemyExclusiveStatusCount < MAX_EXCLUSIVE_DEBUFFS_PER_RANGER &&
                        (abil.statusEffect == null || abil.statusEffect !in ranger.activeStatuses)
                }
            }
        }
        if (validAbilities.isEmpty()) return null

        return validAbilities.maxByOrNull { abil ->
            var score = 10
            val status = abil.statusEffect
            // Adaptation-aware scoring
            if (effectivePattern == "GRID_SURGE" &&
                (status == StatusEffectType.GRID_SUPPRESSION ||
                    status == StatusEffectType.ENERGY_DRAIN ||
                    status == StatusEffectType.COMBAT_LOCKDOWN ||
                    status == StatusEffectType.ENERGY_DISRUPTION)
            ) {
                score += 25
            }
            if (effectivePattern == "SUPPORT_SUSTAIN" &&
                (status == StatusEffectType.CORRUPTION ||
                    status == StatusEffectType.ARMOR_BREAK ||
                    status == StatusEffectType.GRID_SUPPRESSION)
            ) {
                score += 22
            }
            if (effectivePattern == "STATUS_CONTROL" &&
                (status == StatusEffectType.MORPH_DISRUPTION ||
                    status == StatusEffectType.COMBAT_LOCKDOWN ||
                    status == StatusEffectType.SHIELD)
            ) {
                score += 20
            }
            // High-energy Ranger pressure
            if (playerRangers.any { it.ep >= 50 || it.ultimateEnergy >= 70 } &&
                (abil.epDrainAmount > 0 || status == StatusEffectType.GRID_SUPPRESSION || status == StatusEffectType.COMBAT_LOCKDOWN)
            ) {
                score += 14
            }
            // AoE value when multiple Rangers stand
            if (abil.targetMode == EnemyAbilityTargetMode.ALL_RANGERS && playerRangers.size >= 2) {
                score += 12
            }
            // Role preference
            when (actor.archetypeProfile.primary) {
                CombatArchetype.CONDUIT -> if (status?.isEnemyExclusive == true || status == StatusEffectType.ENERGY_DISRUPTION) score += 8
                CombatArchetype.VANGUARD -> if (status == StatusEffectType.ARMOR_BREAK || status == StatusEffectType.SHIELD) score += 8
                CombatArchetype.MARKSMAN -> if (abil.multiplier >= 1.15f) score += 8
                CombatArchetype.INFILTRATOR -> if (status == StatusEffectType.POISON || status == StatusEffectType.CORRUPTION || status == StatusEffectType.COMBAT_LOCKDOWN) score += 8
                CombatArchetype.SENTINEL -> if (status == StatusEffectType.SHIELD || status == StatusEffectType.DEF_UP || status == StatusEffectType.WEAKEN) score += 10
                CombatArchetype.ENGINEER -> if (status == StatusEffectType.ENERGY_DISRUPTION || status == StatusEffectType.ACCURACY_DOWN || abil.epDrainAmount > 0) score += 10
            }
            score
        }
    }

    private fun pickTargetForAbility(
        ability: EnemyAbilityDef,
        actor: EnemyAiSnapshotUnit,
        playerRangers: List<EnemyAiSnapshotUnit>,
        alliedEnemies: List<EnemyAiSnapshotUnit>,
    ): EnemyAiSnapshotUnit {
        return when (ability.targetMode) {
            EnemyAbilityTargetMode.SELF -> actor
            EnemyAbilityTargetMode.ALL_ALLIES, EnemyAbilityTargetMode.LOWEST_HP_ALLY ->
                alliedEnemies.minByOrNull { it.hpRatio } ?: actor
            EnemyAbilityTargetMode.HIGHEST_ENERGY_RANGER -> {
                val eligible = playerRangers.filter {
                    !ability.isEnemyExclusiveMechanic || it.enemyExclusiveStatusCount < MAX_EXCLUSIVE_DEBUFFS_PER_RANGER
                }.ifEmpty { playerRangers }
                eligible.maxByOrNull { it.ep + it.ultimateEnergy } ?: playerRangers.first()
            }
            EnemyAbilityTargetMode.ALL_RANGERS, EnemyAbilityTargetMode.SINGLE_RANGER -> {
                val eligible = playerRangers.filter {
                    !ability.isEnemyExclusiveMechanic || it.enemyExclusiveStatusCount < MAX_EXCLUSIVE_DEBUFFS_PER_RANGER
                }.ifEmpty { playerRangers }
                selectBasicStrikeTarget(actor, eligible, "BALANCED")
            }
        }
    }

    private fun selectBasicStrikeTarget(
        actor: EnemyAiSnapshotUnit,
        playerRangers: List<EnemyAiSnapshotUnit>,
        effectivePattern: String,
    ): EnemyAiSnapshotUnit {
        return playerRangers.maxByOrNull { target ->
            var score = 0f
            // Archetype matchup advantage (visible to everyone!)
            val matchup = ArchetypeMatchupEngine.evaluate(actor.archetypeProfile, target.archetypeProfile)
            if (matchup.attackerHasAdvantage) score += 18f
            if (matchup.attackerHasDisadvantage) score -= 12f

            // Role-specific targeting discipline
            when (actor.archetypeProfile.primary) {
                CombatArchetype.VANGUARD -> {
                    // Engages frontline / high-DEF tanks or protects squad
                    if (target.archetypeProfile.primary == CombatArchetype.VANGUARD) score += 12f
                    if (target.hasShieldOrBuff) score += 8f
                }
                CombatArchetype.CONDUIT -> {
                    // Pressures high-EP / high-Ultimate threats
                    score += (target.ep * 0.25f) + (target.ultimateEnergy * 0.20f)
                }
                CombatArchetype.MARKSMAN -> {
                    // Finishes low-HP or exposed Rangers
                    score += (1f - target.hpRatio) * 35f
                    if (StatusEffectType.ARMOR_BREAK in target.activeStatuses) score += 16f
                }
                CombatArchetype.INFILTRATOR -> {
                    // Exploits debuffed targets and support/conduit Rangers
                    if (target.hasDebuff) score += 20f
                    if (target.archetypeProfile.primary == CombatArchetype.CONDUIT ||
                        target.archetypeProfile.primary == CombatArchetype.MARKSMAN
                    ) score += 14f
                    score += (1f - target.hpRatio) * 22f
                }
                CombatArchetype.SENTINEL -> {
                    // Anchors against frontline Vanguards and high-attack threats
                    if (target.archetypeProfile.primary == CombatArchetype.VANGUARD ||
                        target.archetypeProfile.primary == CombatArchetype.MARKSMAN
                    ) score += 14f
                    if (target.hasShieldOrBuff) score += 10f
                }
                CombatArchetype.ENGINEER -> {
                    // Disrupts high-EP casters and shielded priority units
                    score += (target.ep * 0.22f)
                    if (target.hasShieldOrBuff) score += 14f
                    if (target.archetypeProfile.primary == CombatArchetype.VANGUARD) score += 10f
                }
            }

            if (effectivePattern == "SUPPORT_SUSTAIN" && target.archetypeProfile.primary == CombatArchetype.CONDUIT) {
                score += 15f
            }
            if (effectivePattern == "GRID_SURGE" && (target.ep >= 40 || target.ultimateEnergy >= 60)) {
                score += 15f
            }

            score
        } ?: playerRangers.first()
    }
}
