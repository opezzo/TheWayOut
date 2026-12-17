package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.combat.ActiveStatus
import com.example.combat.BattleLaunchConfig
import com.example.combat.BattleMode
import com.example.combat.BattleResultSummary
import com.example.combat.BattleState
import com.example.combat.BossPhaseAlertState
import com.example.combat.CarrierBattleEngine
import com.example.combat.CombatUnit
import com.example.model.CarrierZordCatalog
import com.example.model.CarrierZordMode
import com.example.combat.CombatVfxState
import com.example.combat.TurnQueueEntry
import com.example.combat.UltimateCinematicState
import com.example.combat.VfxKind
import com.example.combat.VictoryDifficultyTier
import com.example.combat.VictoryFormationPattern
import com.example.combat.VictoryPresentationSpec
import com.example.combat.BossDamagePhaseState
import com.example.combat.CogSpecialistRole
import com.example.combat.EnemyAnimStateCue
import com.example.combat.MachineBossCombatState
import com.example.combat.MachineBossEncounterId
import com.example.combat.MachineMoonBaseBossSystem
import com.example.combat.MachineMoonBaseEnemyAiEngine
import com.example.combat.MachineMoonBasePhase4Engine
import com.example.combat.MachineMoonBaseSecurityEngine
import com.example.combat.Prompt3AnimEventRecord
import com.example.combat.Prompt3CombatAnimHook
import com.example.combat.ReinforcementMode
import com.example.combat.RoomEncounterObjectiveType
import com.example.combat.TurretLifecycleState
import com.example.model.Ability
import com.example.model.AbilityEffectType
import com.example.model.ArchetypeCatalog
import com.example.model.ArchetypeMatchupEngine
import com.example.model.AttackCategory
import com.example.model.AuricConquerorRules
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.BossAdaptationMemory
import com.example.model.BossTransitionTrigger
import com.example.model.CampaignCatalog
import com.example.model.Clan
import com.example.model.CodexEnemyRecord
import com.example.model.CombatCodexCatalog
import com.example.model.ComboAttackDef
import com.example.model.EnemyAbilityTargetMode
import com.example.model.EnemyActionType
import com.example.model.EnemyAiSnapshotUnit
import com.example.model.EnemyTacticalAiEngine
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.model.GemTier
import com.example.model.GridUnitSlotInfo
import com.example.model.InBattleAdaptationState
import com.example.model.MatchupResolution
import com.example.model.MatchupVerdict
import com.example.model.MissionDef
import com.example.model.MoveProgressionCatalog
import com.example.model.MoveRange
import com.example.model.MoveStyle
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.PvpProfile
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerStats
import com.example.model.SignatureWeaponCatalog
import com.example.model.SquadSynergySummary
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.model.StoryDifficultyEngine
import com.example.model.SupportAffixEngine
import com.example.model.SupportKind
import com.example.model.TacticalGridEngine
import com.example.model.TeamSynergyEngine
import com.example.model.UltimateEnergyEngine
import com.example.model.WeaponOverhaulCatalog
import com.example.combat.ProtectedAllyUnit
import com.example.combat.WeaknessDiscoveryNotification
import com.example.combat.ZordClashResolution
import com.example.model.ActivityRatingType
import com.example.model.BattleComponentState
import com.example.model.ComponentCondition
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.EnemyZordCombatCatalog
import com.example.model.EnemyZordMoveDef
import com.example.model.MegazordActionCategory
import com.example.model.PerformanceRatingConfig
import com.example.model.PerformanceRatingEngine
import com.example.model.StatusEffectEngine
import com.example.model.StoryScoringInput
import com.example.model.ZordArenaHazardCatalog
import com.example.model.ZordAttackType
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordComputedStats
import com.example.model.ZordDef
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordMatchupEngine
import com.example.model.ZordMatchupOutcome
import com.example.model.ZordModeChangeCatalog
import com.example.model.ZordMoveClassification
import com.example.model.ZordMoveSlotRole
import com.example.model.ZordTransformationCatalog
import com.example.model.AdditiveStatModifiers
import com.example.model.AdditiveStatPipeline
import com.example.model.TerraVentureCatalog
import com.example.model.CombatStats
import com.example.model.DamageCategory
import com.example.model.DamageFormulaEngine
import com.example.model.EnemyNineStatResolver
import com.example.model.EnemyTemplate
import com.example.model.RangerNineStatCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsMissionDef
import com.example.model.ZordNineStatCatalog
import com.example.model.ZordPassiveBonus
import com.example.model.ZordSynergyCatalog
import com.example.model.MultiZordComboDef
import com.example.model.MultiZordTeamBonus
import com.example.model.ZordDeploymentPolicy
import com.example.model.ZordFusionCatalog
import com.example.model.ZordFusionSpec
import com.example.model.ZordTeamBonusEngine
import com.example.combat.DungeonBattleEnvObject
import com.example.model.DungeonEnvObjectKind
import com.example.model.DungeonRoomEnvObjectDef
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class BattleCompletionEvent(
    val battleInstanceId: String,
    val summary: BattleResultSummary,
    val config: BattleLaunchConfig,
    val raidDamageTotal: Long,
)

class CombatViewModel : ViewModel() {

    companion object {
        const val DEFAULT_TURN_TIMER_SECONDS: Int = 15
    }

    private val _battleState = MutableStateFlow<BattleState?>(null)
    val battleState: StateFlow<BattleState?> = _battleState.asStateFlow()

    private val _completionEvent = MutableStateFlow<BattleCompletionEvent?>(null)
    val completionEvent: StateFlow<BattleCompletionEvent?> = _completionEvent.asStateFlow()

    private var activeBattleConfig: BattleLaunchConfig? = null
    private var activeZordId: String = "zord_dino_megazord"
    private var activeCombinedZordId: String = ""
    private var activeMultiZordIds: List<String> = emptyList()
    private var activeEnforceStoryZord: Boolean = false
    private var activeTrialZordLevel: Long = 12L
    private var activeStoryZordFormId: String? = null
    private var activeOwnedZord: OwnedZord? = null
    private var activeOwnedZords: List<OwnedZord> = emptyList()
    private var activeOwnedRangers: List<OwnedRanger> = emptyList()
    private var activeProfileSnapshot: PlayerProfile? = null
    private var activeDeployedZordDef: ZordDef? = null
    private var activeSquadIds: List<String> = emptyList()
    private var activeEquippedSuits: Map<String, String> = emptyMap()
    private var vfxCounter = 1L
    private var rangerPhaseSurviving: Int? = null
    private var rangerPhaseTotal: Int? = null
    private var rangerPhaseAvgHp: Float? = null

    private var battleUnitedAttacksUsed = 0
    private var battleSpecialAttacksUsed = 0
    private var battleStatusAppliedCount = 0
    private var battleSupportMovesUsed = 0
    private var battleTotalPlayerActions = 0
    private var battleTacticalActionsUsed = 0
    private var battleZeroDamageTurns = 0
    private var battleConsecutiveHealOrGuardTurns = 0
    private var battleRepetitiveBasicTurns = 0
    private var battleTotalEnemyMaxHp = 0
    private var battleModeChangeUsed = false
    private var battleBaselineBestStars = 0
    private var battleBaselineBestScore = 0
    private var battleHadOwnedFeaturedRangerAtStart = false
    private var activeTowerFirstClearEligible = false
    private var currentBattleInstanceId: String = "battle_${java.util.UUID.randomUUID()}"

    // Combat Overhaul battle-scoped trackers (reset cleanly at the start of every battle)
    private var inBattleAdaptation = InBattleAdaptationState()
    private var battleCodexObservations = mutableMapOf<String, CodexEnemyRecord>()
    private var existingCodexSnapshot: Map<String, String> = emptyMap()
    private var loadedBossAdaptationMemory: Map<String, String> = emptyMap()
    private var newlyDiscoveredWeaknesses = mutableListOf<String>()
    private var notificationCounter = 1L
    private var pendingEnemyZordMove: EnemyZordMoveDef? = null
    private var lastEnemyZordMoveId: String? = null
    private var battleSprocketBombRedirected = false
    private var battleArcherinaPrismBroken = false

    private fun resetBattleTelemetry(
        existingCodex: Map<String, String> = emptyMap(),
        bossMemory: Map<String, String> = emptyMap(),
        explicitBattleInstanceId: String? = null,
    ) {
        battleUnitedAttacksUsed = 0
        battleSpecialAttacksUsed = 0
        battleStatusAppliedCount = 0
        battleSupportMovesUsed = 0
        battleTotalPlayerActions = 0
        battleTacticalActionsUsed = 0
        battleZeroDamageTurns = 0
        battleConsecutiveHealOrGuardTurns = 0
        battleRepetitiveBasicTurns = 0
        battleTotalEnemyMaxHp = 0
        battleModeChangeUsed = false
        battleBaselineBestStars = 0
        battleBaselineBestScore = 0
        battleHadOwnedFeaturedRangerAtStart = false
        inBattleAdaptation = InBattleAdaptationState()
        battleCodexObservations = mutableMapOf()
        existingCodexSnapshot = existingCodex
        loadedBossAdaptationMemory = bossMemory
        newlyDiscoveredWeaknesses = mutableListOf()
        dismissedWeaknessNotificationIds = mutableSetOf()
        pendingEnemyZordMove = null
        lastEnemyZordMoveId = null
        battleSprocketBombRedirected = false
        battleArcherinaPrismBroken = false
        currentBattleInstanceId = explicitBattleInstanceId?.takeIf { it.isNotBlank() }
            ?: "battle_${java.util.UUID.randomUUID()}"
    }

    private var dismissedWeaknessNotificationIds: MutableSet<Long> = mutableSetOf()

    private fun buildWeaknessNotification(
        enemyKey: String,
        enemyName: String,
        weakness: StatusEffectType,
    ): WeaknessDiscoveryNotification = WeaknessDiscoveryNotification(
        id = ++notificationCounter,
        enemyKey = enemyKey,
        enemyName = enemyName,
        weakness = weakness,
        message = "WEAKNESS DISCOVERED! $enemyName is vulnerable to ${weakness.label}!",
    )

    private fun enqueueWeaknessNotifications(
        existing: List<WeaknessDiscoveryNotification>,
        additions: List<WeaknessDiscoveryNotification>,
    ): List<WeaknessDiscoveryNotification> {
        val latestQueue = _battleState.value?.weaknessNotifications ?: existing
        return com.example.combat.WeaknessNotificationQueue.enqueue(
            existing = latestQueue,
            additions = additions,
            dismissedIds = dismissedWeaknessNotificationIds,
        )
    }

    private fun syncTransientUiFieldsFromLatest(candidate: BattleState): BattleState {
        val latest = _battleState.value ?: return candidate
        val liveQueue = com.example.combat.WeaknessNotificationQueue.enqueue(
            existing = latest.weaknessNotifications,
            additions = emptyList(),
            dismissedIds = dismissedWeaknessNotificationIds,
        )
        return candidate.copy(
            weaknessNotifications = liveQueue,
            autoBattle = latest.autoBattle,
            combatSpeedMultiplier = latest.combatSpeedMultiplier,
        )
    }

    private fun recordEnemyCodexEvent(
        enemyKey: String,
        encounterInc: Int = 0,
        defeatInc: Int = 0,
        weakness: StatusEffectType? = null,
        abilityId: String? = null,
        pattern: String? = null,
        mechanic: String? = null,
        behaviorVerified: Boolean = false,
    ): Boolean {
        if (enemyKey.isBlank()) return false
        val current = battleCodexObservations[enemyKey] ?: CodexEnemyRecord(enemyKey)
        val merged = CodexEnemyRecord(
            enemyKey = enemyKey,
            encounters = current.encounters + encounterInc,
            defeats = current.defeats + defeatInc,
            discoveredWeaknesses = if (weakness != null) current.discoveredWeaknesses + weakness else current.discoveredWeaknesses,
            observedAbilityIds = if (!abilityId.isNullOrBlank()) current.observedAbilityIds + abilityId else current.observedAbilityIds,
            observedPatterns = if (!pattern.isNullOrBlank()) current.observedPatterns + pattern else current.observedPatterns,
            observedMechanics = if (!mechanic.isNullOrBlank()) current.observedMechanics + mechanic else current.observedMechanics,
            behaviorVerified = current.behaviorVerified || behaviorVerified,
        )
        battleCodexObservations[enemyKey] = merged

        if (weakness != null) {
            val prevRecord = CodexEnemyRecord.decode(enemyKey, existingCodexSnapshot[enemyKey])
            if (weakness !in prevRecord.discoveredWeaknesses) {
                val profile = CombatCodexCatalog.profileForKey(enemyKey)
                val label = "${profile.displayName} weak to ${weakness.label}!"
                if (label !in newlyDiscoveredWeaknesses) {
                    newlyDiscoveredWeaknesses.add(label)
                    return true
                }
            }
        }
        return false
    }

    fun consumeCompletionEvent() {
        _completionEvent.value = null
    }

    /**
     * Evaluates all tiered same-season combos (Duo/Trio/Quad/Full-Team) and classic pair combos
     * unlocked by [activePartyRangerIds].
     */
    fun checkValidComboAttacks(activePartyRangerIds: List<String>): List<ComboAttackDef> {
        val cleanIds = activePartyRangerIds.map { it.trim() }.filter { it.isNotEmpty() }
        return TeamSynergyEngine.evaluateSquad(cleanIds).unlockedCombos
    }

    /**
     * Checks valid combo attacks for the currently alive Rangers in the active battle party.
     */
    fun checkValidComboAttacks(): List<ComboAttackDef> {
        val allies = _battleState.value?.allies.orEmpty()
        val aliveIds = allies.filter { it.isAlive && !it.isZord }.map { it.id }
        return checkValidComboAttacks(aliveIds)
    }

    fun resolveUsableRangerCombos(activePartyRangerIds: List<String>): List<ComboAttackDef> {
        val unlocked = checkValidComboAttacks(activePartyRangerIds)
        return unlocked.ifEmpty { listOf(GameCatalog.fallbackCombo) }
    }

    fun resolveUsableZordCombos(
        zordUnits: List<CombatUnit>,
        fusedCombinationId: String? = null,
    ): List<MultiZordComboDef> {
        val aliveIds = zordUnits.filter { it.isAlive }.map { it.id }
        return ZordTeamBonusEngine.availableCombosForTeam(aliveIds, fusedCombinationId)
    }

    fun isComboAttackValid(combo: ComboAttackDef, activePartyIds: Collection<String>): Boolean {
        val tier = combo.comboTier
        val season = combo.season
        if (tier != null && season != null) {
            val seasonCount = activePartyIds.distinct().count { id ->
                GameCatalog.getRanger(id)?.season == season
            }
            val seasonAvailable = GameCatalog.rangers.count { it.season == season }
            return seasonCount >= tier.minMembers ||
                (tier.minMembers >= 5 && seasonCount >= 4 && seasonCount == seasonAvailable && activePartyIds.distinct().size >= 5)
        }
        if (combo.rangerAId.isBlank() || combo.rangerBId.isBlank()) return false
        return combo.rangerAId in activePartyIds && combo.rangerBId in activePartyIds
    }

    /**
     * Resolves the [Ability] metadata (including [Ability.animationResourceName]) matching a Ranger attack.
     */
    fun resolveAbilityForAttack(rangerId: String, category: AttackCategory): Ability? {
        val def = GameCatalog.getRanger(rangerId) ?: return null
        return GameCatalog.abilitiesForRanger(def).firstOrNull { it.categoryEnum() == category }
    }

    /**
     * Builds the ordered list of upcoming unit turns for the 90s Turn-Indicator HUD.
     */
    fun computeTurnOrderQueue(state: BattleState): List<TurnQueueEntry> {
        val aliveAllies = state.allies.withIndex().filter { it.value.isAlive }
        val aliveEnemies = state.enemies.filter { it.isAlive }.sortedByDescending { it.spd }

        return if (state.isPlayerTurn) {
            val activeUnit = state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
                ?: aliveAllies.firstOrNull()?.value
            val remainingAllies = aliveAllies
                .filter { it.index != state.activeAllyIndex && it.index !in state.actedAllyIndicesThisRound }
                .map { it.value }

            val allyEntries = buildList {
                if (activeUnit != null) {
                    add(
                        TurnQueueEntry(
                            unitId = activeUnit.id,
                            name = activeUnit.name,
                            isAlly = true,
                            isZord = activeUnit.isZord,
                            isActingNow = true,
                            accentColor = activeUnit.primaryColor,
                            suitFormId = activeUnit.suitFormId,
                            zordFormId = activeUnit.zordFormId,
                        ),
                    )
                }
                remainingAllies.forEach { ally ->
                    add(
                        TurnQueueEntry(
                            unitId = ally.id,
                            name = ally.name,
                            isAlly = true,
                            isZord = ally.isZord,
                            isActingNow = false,
                            accentColor = ally.primaryColor,
                            suitFormId = ally.suitFormId,
                            zordFormId = ally.zordFormId,
                        ),
                    )
                }
            }
            val enemyEntries = aliveEnemies.map { enemy ->
                TurnQueueEntry(
                    unitId = enemy.id,
                    name = enemy.name,
                    isAlly = false,
                    isZord = enemy.isZord || enemy.isGiant,
                    isActingNow = false,
                    accentColor = enemy.primaryColor,
                    suitFormId = enemy.suitFormId,
                    zordFormId = enemy.zordFormId,
                )
            }
            allyEntries + enemyEntries
        } else {
            val activeAttackerId = state.activeVfx?.attackerId
            val orderedEnemies = if (activeAttackerId != null) {
                val activeEnemy = aliveEnemies.firstOrNull { it.id == activeAttackerId }
                if (activeEnemy != null) {
                    listOf(activeEnemy) + aliveEnemies.filter { it.id != activeAttackerId }
                } else {
                    aliveEnemies
                }
            } else {
                aliveEnemies
            }
            val enemyEntries = orderedEnemies.mapIndexed { idx, enemy ->
                TurnQueueEntry(
                    unitId = enemy.id,
                    name = enemy.name,
                    isAlly = false,
                    isZord = enemy.isZord || enemy.isGiant,
                    isActingNow = idx == 0,
                    accentColor = enemy.primaryColor,
                    suitFormId = enemy.suitFormId,
                    zordFormId = enemy.zordFormId,
                )
            }
            val nextAllies = aliveAllies.map { (_, ally) ->
                TurnQueueEntry(
                    unitId = ally.id,
                    name = ally.name,
                    isAlly = true,
                    isZord = ally.isZord,
                    isActingNow = false,
                    accentColor = ally.primaryColor,
                    suitFormId = ally.suitFormId,
                    zordFormId = ally.zordFormId,
                )
            }
            enemyEntries + nextAllies
        }
    }

    /**
     * Calculates combat damage from attacker offense stats and target defense, accounting for
     * skill multiplier, critical strikes, Armor Break shred, and active Shield mitigation.
     */
    fun calculateDamage(
        attackerAtk: Int,
        targetDef: Int,
        skillMultiplier: Float = 1.0f,
        isCrit: Boolean = false,
        critMultiplier: Float = 1.45f,
        defenseMitigationFactor: Float = 0.42f,
        targetHasArmorBreak: Boolean = false,
        targetHasShield: Boolean = false,
        minimumDamage: Int = 35,
    ): Int {
        val effectiveDef = if (targetHasArmorBreak) (targetDef * 0.6f).roundToInt() else targetDef
        val raw = (attackerAtk * skillMultiplier - effectiveDef * defenseMitigationFactor).roundToInt()
        val base = max(minimumDamage, raw)
        val afterCrit = if (isCrit) (base * critMultiplier).roundToInt() else base
        return if (targetHasShield) max(1, (afterCrit * 0.6f).roundToInt()) else afterCrit
    }

    /**
     * Evaluates the live archetype matchup between two units using the centralized universal engine.
     */
    fun evaluateUnitMatchup(attacker: CombatUnit, defender: CombatUnit): MatchupResolution =
        ArchetypeMatchupEngine.evaluate(attacker.archetypeProfile, defender.archetypeProfile)

    /**
     * Convenience overload calculating damage directly from [CombatUnit] instances using the
     * Nine-Stat System's three independent damage categories ([DamageCategory.MELEE],
     * [DamageCategory.RANGED], [DamageCategory.SPECIAL_GRID]) and strictly additive modifiers.
     */
    fun calculateDamage(
        attacker: CombatUnit,
        target: CombatUnit,
        skillMultiplier: Float = 1.0f,
        isCrit: Boolean = false,
        critMultiplier: Float = 1.40f,
        defenseMitigationFactor: Float = 0.42f,
        minimumDamage: Int = 28,
        useArchetypeMatchup: Boolean = true,
        damageCategory: DamageCategory = DamageCategory.MELEE,
        additiveExtraDamageDelta: Float = 0f,
    ): Int {
        val armorBreakStatus = target.statuses.firstOrNull { it.type == StatusEffectType.ARMOR_BREAK }
        val hasShield = target.statuses.any { it.type == StatusEffectType.SHIELD }
        val hasAtkUp = attacker.statuses.any { it.type == StatusEffectType.ATK_UP }
        val weakenStatus = attacker.statuses.firstOrNull { it.type == StatusEffectType.WEAKEN }
        val hasMorphDisrupt = attacker.statuses.any { it.type == StatusEffectType.MORPH_DISRUPTION }
        val hasDefUp = target.statuses.any { it.type == StatusEffectType.DEF_UP }

        // Resistance scales debuff effectiveness (potency), NEVER duration.
        // Strictly additive offense modifier sum (never multiplicative stacking).
        val weakenPenalty = weakenStatus?.let { (0.22f * it.effectiveness).coerceIn(0.08f, 0.32f) } ?: 0f
        val morphPenalty = if (hasMorphDisrupt) 0.14f else 0f
        val additiveOffenseDelta = (if (hasAtkUp) 0.22f else 0f) - weakenPenalty - morphPenalty

        // Strictly additive defense modifier sum (never multiplicative stacking).
        val armorShred = armorBreakStatus?.let { (0.35f * it.effectiveness).coerceIn(0.15f, 0.48f) } ?: 0f
        val guardDelta = if (target.isGuarding) 0.28f else 0f
        val effectiveArmorPierce = attacker.armorPiercePct + (if (target.isMarked) MachineMoonBasePhase4Engine.MARKED_ARMOR_PIERCE_BONUS_PCT else 0f)
        val additiveDefenseDelta = (if (hasDefUp) 0.22f else 0f) + guardDelta - armorShred - effectiveArmorPierce

        val matchupDelta = if (useArchetypeMatchup) {
            evaluateUnitMatchup(attacker, target).additiveDamageDelta
        } else {
            0f
        }
        val shieldDelta = if (hasShield) -0.30f else 0f
        val extraCritDelta = if (isCrit) {
            val baseCrit = DamageFormulaEngine.configFor(damageCategory).critBonusPct
            ((critMultiplier - 1f).coerceAtLeast(0.25f) - baseCrit).coerceAtLeast(0f)
        } else 0f
        val exposedDelta = if (target.isExposed) MachineMoonBasePhase4Engine.EXPOSED_INCOMING_DAMAGE_BONUS_PCT else 0f
        val markedBonus = if (target.isMarked) 0.15f else 0f
        val incomingReduction = target.incomingDamageReductionPct.coerceIn(0f, 0.45f)
        val totalAdditiveDamageDelta = attacker.bonusDamagePct + matchupDelta + shieldDelta + additiveExtraDamageDelta + extraCritDelta + exposedDelta + markedBonus - incomingReduction

        return DamageFormulaEngine.calculateDamage(
            category = damageCategory,
            attackerStats = attacker.nineStats,
            defenderStats = target.nineStats,
            skillMultiplier = skillMultiplier,
            additiveOffenseDeltaPct = additiveOffenseDelta,
            additiveDefenseDeltaPct = additiveDefenseDelta,
            additiveDamageDeltaPct = totalAdditiveDamageDelta,
            isCrit = isCrit,
        ).coerceAtLeast(minimumDamage)
    }

    private fun effectiveRangerHealMultiplier(ally: CombatUnit, state: BattleState?): Float {
        val corruptionMod = if (ally.statuses.any { it.type == StatusEffectType.CORRUPTION }) 0.55f else 1.0f
        val challengeHealReduction = if (state?.isGridDungeonChallengeMode == true && !ally.isZord) {
            state.challengeModifierIds
                .mapNotNull { com.example.model.GridDungeonChallengeCatalog.modifierById(it) }
                .sumOf { it.playerHealingReductionPct.toDouble() }
                .toFloat()
                .coerceIn(0f, 0.85f)
        } else {
            0f
        }
        return (corruptionMod * (1f - challengeHealReduction)).coerceIn(0.15f, 1.0f)
    }

    private fun rollAttackHit(attacker: CombatUnit, target: CombatUnit, matchup: MatchupResolution): Boolean {
        val accDownStatus = attacker.statuses.firstOrNull { it.type == StatusEffectType.ACCURACY_DOWN }
        val accPenalty = accDownStatus?.let { (16f * it.effectiveness).roundToInt() } ?: 0
        val evasionStatusBonus = if (target.statuses.any { it.type == StatusEffectType.EVASION_UP }) 14 else 0
        val phantomCloakBonus = when {
            target.phantomCloakTurns > 0 -> 55
            target.suitFormId == "suit_phantom_invisible" -> 22
            else -> 0
        }
        val additiveHitDelta = matchup.accuracyDeltaPct +
            attacker.accuracyBuffPct -
            accPenalty -
            target.evasionBuffPct -
            evasionStatusBonus -
            phantomCloakBonus
        val effectiveHitChance = DamageFormulaEngine.computeHitProbability(
            attackerAccuracy = attacker.accuracy,
            defenderSpeed = target.spd,
            additiveHitDeltaPct = additiveHitDelta / 100f,
        )
        return (0..99).random() < (effectiveHitChance * 100f).roundToInt()
    }

    private fun rollStatusInflict(matchup: MatchupResolution, baseChancePct: Int = 88): Boolean {
        val effective = (baseChancePct + matchup.statusChanceDeltaPct).coerceIn(40, 100)
        return (0..99).random() < effective
    }

    private fun applyDamageWithBarrier(unit: CombatUnit, incomingDmg: Int): CombatUnit {
        // Mandatory Universal Boss Invulnerability Guard (Machine Moon Base Prompt 3):
        // No attack, ability, Grid Power, Ultimate, Combo, or Zord strike can deal HP loss while invulnerable.
        if (!unit.isAlly && unit.isBossInvulnerable) return unit
        if (incomingDmg <= 0) return unit
        if (unit.barrierShieldHp > 0) {
            val absorbed = min(unit.barrierShieldHp, incomingDmg)
            val overflow = incomingDmg - absorbed
            return unit.copy(
                barrierShieldHp = unit.barrierShieldHp - absorbed,
                hp = max(0, unit.hp - overflow),
            )
        }
        return unit.copy(hp = max(0, unit.hp - incomingDmg))
    }

    private fun isMachineBossUnit(unit: CombatUnit): Boolean =
        unit.enemyTier == OpponentTier.BOSS ||
            unit.enemyTier == OpponentTier.GIANT_BOSS ||
            (unit.id.startsWith("boss_machine_") && !unit.id.contains("cog")) ||
            unit.id == "giant_king_mondo"

    private fun isEnemyCurrentlyInvulnerable(
        unit: CombatUnit,
        bossState: MachineBossCombatState?,
    ): Boolean {
        if (unit.isAlly) return false
        if (unit.isBossInvulnerable) return true
        return bossState != null && bossState.isBossInvulnerable && isMachineBossUnit(unit)
    }

    private fun syncEnemiesWithBossState(
        enemies: List<CombatUnit>,
        bossState: MachineBossCombatState?,
    ): List<CombatUnit> {
        if (bossState == null) return enemies
        return enemies.map { e ->
            if (isMachineBossUnit(e) && e.isBossInvulnerable != bossState.isBossInvulnerable) {
                e.copy(isBossInvulnerable = bossState.isBossInvulnerable)
            } else {
                e
            }
        }
    }

    private data class GuardedEnemyDamageOutcome(
        val updatedEnemy: CombatUnit,
        val effectiveDamage: Int,
        val wasBlockedByInvulnerability: Boolean,
        val updatedBossState: MachineBossCombatState?,
        val logs: List<String>,
        val animEvents: List<Prompt3AnimEventRecord>,
    )

    private fun applyEnemyDamageWithBossGuard(
        enemy: CombatUnit,
        rawIncomingDmg: Int,
        bossState: MachineBossCombatState?,
        allies: List<CombatUnit>,
        turnNumber: Int,
    ): GuardedEnemyDamageOutcome {
        if (rawIncomingDmg <= 0) {
            return GuardedEnemyDamageOutcome(
                updatedEnemy = enemy,
                effectiveDamage = 0,
                wasBlockedByInvulnerability = false,
                updatedBossState = bossState,
                logs = emptyList(),
                animEvents = emptyList(),
            )
        }
        if (isEnemyCurrentlyInvulnerable(enemy, bossState)) {
            val syncedEnemy = if (!enemy.isBossInvulnerable) enemy.copy(isBossInvulnerable = true) else enemy
            if (bossState != null && isMachineBossUnit(enemy)) {
                val effectiveState = if (bossState.isBossInvulnerable) {
                    bossState
                } else {
                    bossState.copy(damagePhaseState = BossDamagePhaseState.INVULNERABLE)
                }
                val guarded = MachineMoonBaseBossSystem.applyBossGuardedDamage(
                    bossUnit = syncedEnemy,
                    rawIncomingDamage = rawIncomingDmg,
                    bossState = effectiveState,
                    allies = allies,
                    turnNumber = turnNumber,
                )
                return GuardedEnemyDamageOutcome(
                    updatedEnemy = guarded.updatedBossUnit.copy(isBossInvulnerable = true),
                    effectiveDamage = 0,
                    wasBlockedByInvulnerability = true,
                    updatedBossState = guarded.updatedBossState,
                    logs = guarded.logMessages,
                    animEvents = guarded.animEvents,
                )
            }
            return GuardedEnemyDamageOutcome(
                updatedEnemy = syncedEnemy,
                effectiveDamage = 0,
                wasBlockedByInvulnerability = true,
                updatedBossState = bossState,
                logs = listOf("INVULNERABLE! ${enemy.name} blocked all damage (0 DMG)!"),
                animEvents = listOf(
                    Prompt3AnimEventRecord(Prompt3CombatAnimHook.BOSS_INVULNERABLE_BLOCK, enemy.id, null, "Blocked $rawIncomingDmg DMG", turnNumber),
                ),
            )
        }
        if (bossState != null && isMachineBossUnit(enemy)) {
            val guarded = MachineMoonBaseBossSystem.applyBossGuardedDamage(
                bossUnit = enemy,
                rawIncomingDamage = rawIncomingDmg,
                bossState = bossState,
                allies = allies,
                turnNumber = turnNumber,
            )
            return GuardedEnemyDamageOutcome(
                updatedEnemy = guarded.updatedBossUnit,
                effectiveDamage = guarded.effectiveDamageApplied,
                wasBlockedByInvulnerability = guarded.wasBlockedByInvulnerability,
                updatedBossState = guarded.updatedBossState,
                logs = guarded.logMessages,
                animEvents = guarded.animEvents,
            )
        }
        val preTotal = enemy.hp + enemy.barrierShieldHp
        val after = applyDamageWithBarrier(enemy, rawIncomingDmg)
        val postTotal = after.hp + after.barrierShieldHp
        return GuardedEnemyDamageOutcome(
            updatedEnemy = after,
            effectiveDamage = (preTotal - postTotal).coerceAtLeast(0),
            wasBlockedByInvulnerability = false,
            updatedBossState = bossState,
            logs = emptyList(),
            animEvents = emptyList(),
        )
    }

    /**
     * Convenience overload calculating damage from Firestore [RangerStats] against target defense.
     */
    fun calculateDamage(
        attackerStats: RangerStats,
        targetDefense: Int,
        skillMultiplier: Float = 1.0f,
        isCrit: Boolean = false,
        targetHasArmorBreak: Boolean = false,
        targetHasShield: Boolean = false,
        minimumDamage: Int = 35,
    ): Int = calculateDamage(
        attackerAtk = attackerStats.attack.toInt(),
        targetDef = targetDefense,
        skillMultiplier = skillMultiplier,
        isCrit = isCrit,
        targetHasArmorBreak = targetHasArmorBreak,
        targetHasShield = targetHasShield,
        minimumDamage = minimumDamage,
    )

    fun startMissionBattle(
        mission: MissionDef,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
        zordOptionOverride: com.example.model.CampaignZordDeployOption? = null,
    ) {
        // Normal preserves 100% of original mission formations, stats, pacing, and balance untouched.
        // Hard / Expert / Nightmare apply Hybrid Non-Player-Scaled enemy stats & formations.
        val resolvedMission = StoryDifficultyEngine.buildMissionForDifficulty(mission, difficulty)
        val actMission = EarthPrimeCampaignCatalog.missionById(mission.id)
        val canUseEquippedZord = EarthPrimeCampaignCatalog.isEquippedZordUnlockedForCampaign(profile)
        val selectedZordOption = zordOptionOverride ?: EarthPrimeCampaignCatalog.zordOptionForMission(mission.id)
        val forcedRangerList = resolvedMission.forcedTrialRangerIds.ifEmpty {
            listOfNotNull(resolvedMission.forcedTrialRangerId)
        }
        val enforceTrialRanger = forcedRangerList.isNotEmpty() &&
            (actMission == null || EarthPrimeCampaignCatalog.requiresForcedTrialRanger(profile, actMission))
        val forcedZordList = resolvedMission.forcedStoryZordIds.ifEmpty {
            listOfNotNull(resolvedMission.forcedStoryZordId)
        }
        val enforceStoryZord = forcedZordList.isNotEmpty() &&
            if (actMission != null) {
                EarthPrimeCampaignCatalog.requiresForcedStoryZord(profile, actMission, selectedZordOption)
            } else {
                !canUseEquippedZord || selectedZordOption == com.example.model.CampaignZordDeployOption.STORY_OR_STANDARD
            }

        activeBattleConfig = BattleLaunchConfig.Mission(resolvedMission, difficulty)
        val cleanSquadIds = if (enforceTrialRanger) {
            forcedRangerList.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        } else {
            profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
                .ifEmpty { listOf("mmpr_red") }
        }
        val fallbackSafeZordId = resolvedMission.forcedStoryZordId
            ?.takeIf { enforceStoryZord }
            ?: AuricConquerorRules.sanitizeActiveZordForFormation(
                requestedZordId = profile.activeZordId,
                activeSquadIds = cleanSquadIds,
                ownedZords = ownedZords,
            )
        val deployedZordIds = if (enforceStoryZord) {
            forcedZordList.distinct().take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
        } else {
            ZordDeploymentPolicy.resolveDeployedZordIds(
                mission = resolvedMission,
                profile = profile,
                ownedZords = ownedZords,
                fallbackActiveZordId = fallbackSafeZordId,
                enforceStoryZord = false,
            )
        }
        val safeZordId = deployedZordIds.firstOrNull() ?: fallbackSafeZordId
        val trialLevel = ((actMission?.recommendedLevel ?: 1) + difficulty.ordinal * 3).toLong().coerceAtLeast(1L)

        activeZordId = safeZordId
        activeCombinedZordId = if (enforceStoryZord) "" else profile.activeCombinedZordId
        activeMultiZordIds = deployedZordIds
        activeEnforceStoryZord = enforceStoryZord
        activeTrialZordLevel = trialLevel.coerceAtLeast(12L)
        activeStoryZordFormId = resolvedMission.forcedStoryZordFormId
        activeOwnedZords = ownedZords
        activeOwnedRangers = ownedRangers
        activeProfileSnapshot = profile
        activeOwnedZord = if (enforceStoryZord) null else ownedZords.find { it.zordId == safeZordId }
        rangerPhaseSurviving = null
        rangerPhaseTotal = null
        rangerPhaseAvgHp = null
        activeTowerFirstClearEligible = false
        resetBattleTelemetry(
            existingCodex = profile.codexDiscoveries,
            bossMemory = profile.bossAdaptationMemory,
        )
        val recordKey = PerformanceRatingConfig.storyRecordKey(mission.id, difficulty)
        battleBaselineBestStars = (profile.activityBestStars[recordKey] ?: 0L).toInt()
        battleBaselineBestScore = (profile.activityBestScores[recordKey] ?: 0L).toInt()
        val featuredUnlockRangerId = actMission?.let {
            EarthPrimeCampaignCatalog.actById(it.actId)?.completionPackage?.permanentRangerId?.takeIf { id -> id.isNotBlank() }
        }
        battleHadOwnedFeaturedRangerAtStart = featuredUnlockRangerId != null && ownedRangers.any {
            it.rangerId == featuredUnlockRangerId && it.unlocked
        }
        _completionEvent.value = null

        activeSquadIds = cleanSquadIds
        activeEquippedSuits = if (enforceTrialRanger) emptyMap() else profile.equippedSuits
        val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
        val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
        val squadRangers = cleanSquadIds
            .map { id ->
                val isForcedTrialUnit = enforceTrialRanger && id in forcedRangerList
                val existingOwned = ownedRangers.find { it.rangerId == id }
                val owned = if (isForcedTrialUnit) {
                    val isAdvancedAct = actMission?.actId == EarthPrimeCampaignCatalog.ACT_2_ID ||
                        actMission?.actId == EarthPrimeCampaignCatalog.ACT_3_ID
                    val minTrialStars = if (isAdvancedAct) 3L else 2L
                    val minTrialWeapon = if (isAdvancedAct) 5L else 3L
                    (existingOwned ?: OwnedRanger(rangerId = id, unlocked = true)).copy(
                        unlocked = true,
                        level = max(existingOwned?.level ?: 1L, trialLevel),
                        stars = max(existingOwned?.stars ?: 1L, minTrialStars),
                        weaponRank = max(existingOwned?.weaponRank ?: 1L, minTrialWeapon),
                    )
                } else {
                    existingOwned
                }
                buildRangerUnit(
                    rangerId = id,
                    owned = owned,
                    isAlly = true,
                    gridSlot = formationMap[id] ?: 0,
                    synergy = synergy,
                    suitFormId = activeEquippedSuits[id],
                    profile = profile,
                ).copy(isTrialStoryUnit = isForcedTrialUnit)
            }

        val zordBundle = buildMultiOrSingleZordDeployment(
            deployedIds = deployedZordIds,
            enforceStoryZords = enforceStoryZord,
            trialLevel = activeTrialZordLevel,
            forcedFormId = resolvedMission.forcedStoryZordFormId,
            combinedZordId = activeCombinedZordId,
            ownedZords = ownedZords,
            squadIds = cleanSquadIds,
        )
        val activeZord = zordBundle.units.first()
        val deployedZordDef = zordBundle.primaryDef
        val zordPassive = zordBundle.primaryPassive
        activeDeployedZordDef = deployedZordDef

        val protectedAllyUnit = resolvedMission.protectedAlly?.let { pa ->
            ProtectedAllyUnit(
                id = pa.id,
                name = pa.name,
                title = pa.title,
                hp = pa.maxHp,
                maxHp = pa.maxHp,
                downedSpriteRes = pa.downedSpriteRes,
                accentColor = pa.accentColor,
                enemyTargetChancePct = pa.enemyTargetChancePct,
            )
        }

        val activeCombo = synergy.primaryCombo
        val diffTag = if (difficulty != StoryDifficulty.NORMAL) " [${difficulty.label.uppercase()}]" else ""

        val forceDirectZordCombat = false
        val synthesizedGiantBoss = resolvedMission.giantBoss ?: if (forceDirectZordCombat) {
            val leadEnemy = resolvedMission.enemies.maxByOrNull { it.hp }
            EnemyTemplate(
                id = leadEnemy?.id ?: "ep_colossus_${resolvedMission.id}",
                name = "Colossal ${leadEnemy?.name ?: resolvedMission.title}",
                isGiant = true,
                hp = resolvedMission.enemies.sumOf { it.hp }.coerceAtLeast(1800),
                atk = ((resolvedMission.enemies.maxOfOrNull { it.atk } ?: 140) + 45),
                def = ((resolvedMission.enemies.maxOfOrNull { it.def } ?: 70) + 24),
                spd = (resolvedMission.enemies.maxOfOrNull { it.spd } ?: 100),
                color = leadEnemy?.color ?: MorphinGold,
                tier = OpponentTier.GIANT_BOSS,
            )
        } else null

        if ((resolvedMission.isZordMission || forceDirectZordCombat) && synthesizedGiantBoss != null) {
            val boss = synthesizedGiantBoss
            val isMultiZord = zordBundle.units.size > 1
            val enemyTemplates = if (resolvedMission.isZordMission && resolvedMission.enemies.isNotEmpty()) {
                (listOf(boss) + resolvedMission.enemies.map { it.copy(isGiant = true) })
                    .take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
            } else {
                ZordDeploymentPolicy.buildOpposingMultiZordWave(
                    primaryBoss = boss,
                    isMultiZord = isMultiZord,
                )
            }
            val enemyUnits = enemyTemplates.mapIndexed { idx, eTemplate ->
                val eCodexKey = CombatCodexCatalog.normalizeCodexKey(eTemplate.id, eTemplate.name)
                recordEnemyCodexEvent(eCodexKey, encounterInc = 1)
                buildEnemyUnit(
                    enemy = eTemplate,
                    gridSlot = idx,
                    isGiant = true,
                    codexKey = eCodexKey,
                    accentColor = if (idx == 0) MorphinGold else eTemplate.color,
                    visualTier = EnemyVisualTier.BOSS,
                )
            }
            battleTotalEnemyMaxHp = enemyUnits.sumOf { it.maxHp }
            val initialHazard = ZordArenaHazardCatalog.activeHazardForTurn(difficulty, 1)
            val deployedNames = zordBundle.units.joinToString(" + ") { it.name }
            val profileNote = if (isMultiZord) {
                "${zordBundle.units.size}-Zord Squadron • ${zordBundle.teamBonus.title.ifBlank { "Multi-Zord Sync" }}"
            } else if (activeZord.isMegazord) {
                "Megazord 120 EN • 4 Moves (Quick/Heavy/Guard)"
            } else {
                "Zord 80 EN • 3 Moves (${activeZord.allowedClassifications.joinToString("/") { it.shortLabel }})"
            }
            val trialTag = if (enforceStoryZord) " [STORY TRIAL SUMMON]" else " [EQUIPPED ZORD]"
            val opponentSummary = if (enemyUnits.size > 1) "${enemyUnits.size} Giant Foes led by ${boss.name}" else boss.name
            val zordLog = if (zordPassive.isAnyActive && !isMultiZord) {
                "ZORD DEPLOYED!$diffTag$trialTag $deployedNames ($profileNote • ${zordPassive.title}) engages $opponentSummary!"
            } else {
                "ZORD DEPLOYED!$diffTag$trialTag $deployedNames ($profileNote) engages $opponentSummary!"
            }
            _battleState.value = BattleState(
                mode = BattleMode.MISSION,
                title = "${resolvedMission.title}$diffTag",
                inZordPhase = true,
                isMultiZordBattle = isMultiZord,
                allies = zordBundle.units,
                enemies = enemyUnits,
                activeCombo = activeCombo,
                activePassives = synergy.activePassives,
                zordPassive = zordPassive,
                activeZordId = deployedZordDef.id,
                enemyZordId = boss.id,
                participatingSquadIds = cleanSquadIds,
                equippedZordCosmeticId = profile.equippedZordCosmeticId,
                equippedAbilityVfxId = profile.equippedAbilityVfxId,
                equippedRangerVfx = profile.equippedRangerVfx,
                equippedZordAuras = profile.equippedZordAuras,
                storyDifficulty = difficulty,
                knownCodexDiscoveries = profile.codexDiscoveries,
                activeArenaHazard = initialHazard,
                protectedAlly = protectedAllyUnit,
                multiZordTeamBonusSummary = zordBundle.teamBonus.summary,
                multiZordComboDef = zordBundle.teamBonus.combinationAttack,
                availableCombos = emptyList(),
                availableZordCombos = resolveUsableZordCombos(zordBundle.units, null),
                campaignZordOptionEnabled = canUseEquippedZord,
                actedAllyIndicesThisRound = emptySet(),
                customBackdropResId = resolvedMission.customBackdropResId,
                environmentCue = resolvedMission.environmentCue,
                combatSpeedMultiplier = persistedCombatSpeedMultiplier,
                combatLog = listOf(zordLog),
            )
        } else {
            val cappedEnemies = resolvedMission.enemies.take(TacticalGridEngine.TOTAL_SLOTS)
            val enemySlots = TacticalGridEngine.assignEnemySlots(cappedEnemies.size)
            val enemyUnits = cappedEnemies.mapIndexed { idx, e ->
                val codexKey = CombatCodexCatalog.normalizeCodexKey(e.id, e.name)
                recordEnemyCodexEvent(codexKey, encounterInc = 1)
                val visualTier = EnemyVisualTier.fromOpponentTier(e.tier, e.id)
                buildEnemyUnit(
                    enemy = e,
                    gridSlot = enemySlots.getOrElse(idx) { idx },
                    isGiant = false,
                    codexKey = codexKey,
                    accentColor = visualTier.accentColor,
                    visualTier = visualTier,
                )
            }
            battleTotalEnemyMaxHp = enemyUnits.sumOf { it.maxHp } + (resolvedMission.giantBoss?.hp ?: 0)
            val passiveNote = if (synergy.activePassives.isNotEmpty()) {
                " • ${synergy.activePassives.size} Team Passive${if (synergy.activePassives.size > 1) "s" else ""} Active!"
            } else ""
            val trialNote = if (enforceTrialRanger) " [FEATURED STORY TRIAL]" else ""
            val protectNote = if (protectedAllyUnit != null) " • PROTECT ${protectedAllyUnit.name.uppercase()}!" else ""
            val zordSupportActive = canUseEquippedZord &&
                selectedZordOption != com.example.model.CampaignZordDeployOption.STORY_OR_STANDARD
            val zordNote = if (zordSupportActive) " • EQUIPPED ZORD (${deployedZordDef.name}) READY!" else ""
            _battleState.value = BattleState(
                mode = BattleMode.MISSION,
                title = "${resolvedMission.title}$diffTag",
                inZordPhase = false,
                isMultiZordBattle = zordBundle.units.size > 1,
                allies = squadRangers,
                enemies = enemyUnits,
                zordGauge = if (zordSupportActive) 100 else 25,
                activeCombo = activeCombo,
                activePassives = synergy.activePassives,
                zordPassive = zordPassive,
                activeZordId = safeZordId,
                enemyZordId = resolvedMission.giantBoss?.id,
                participatingSquadIds = cleanSquadIds,
                equippedZordCosmeticId = profile.equippedZordCosmeticId,
                equippedAbilityVfxId = profile.equippedAbilityVfxId,
                equippedRangerVfx = profile.equippedRangerVfx,
                equippedZordAuras = profile.equippedZordAuras,
                storyDifficulty = difficulty,
                knownCodexDiscoveries = profile.codexDiscoveries,
                protectedAlly = protectedAllyUnit,
                multiZordTeamBonusSummary = zordBundle.teamBonus.summary,
                multiZordComboDef = zordBundle.teamBonus.combinationAttack,
                availableCombos = resolveUsableRangerCombos(squadRangers.map { it.id }),
                availableZordCombos = emptyList(),
                campaignZordOptionEnabled = zordSupportActive,
                customBackdropResId = resolvedMission.customBackdropResId,
                environmentCue = resolvedMission.environmentCue,
                combatSpeedMultiplier = persistedCombatSpeedMultiplier,
                combatLog = listOf("IT'S MORPHIN TIME!$diffTag$trialNote ${squadRangers.size}v${enemyUnits.size} Tactical Grid engaged$passiveNote$protectNote$zordNote"),
            )
        }
        initializeLivingEnvironmentForCurrentBattle()
    }

    /**
     * Launches a weekly rotating Special Ops mission (Destiny Nightfall-inspired high-challenge mode)
     * with strictly non-player-scaled 9-stat encounter balance and Spec Ops Crystal rewards.
     */
    fun startSpecialOpsBattle(
        operation: SpecialOpsMissionDef,
        difficulty: SpecialOpsDifficulty,
        weekKey: String,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ) {
        val clearKey = SpecialOpsCatalog.difficultyClearKey(weekKey, operation.id, difficulty)
        val isFirstClear = (profile.specOpsDifficultyClears[clearKey] ?: 0L) == 0L
        val playableMission = SpecialOpsCatalog.buildPlayableMission(operation, difficulty, weekKey)
        // Special Ops Master Difficulty weekly debuff (STRICTLY Special Ops rotating missions only — NEVER Expeditions!)
        val activeMasterDebuff = if (difficulty == SpecialOpsDifficulty.MASTER &&
            operation.arenaMode == com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION
        ) {
            SpecialOpsCatalog.weeklyMasterDebuffFor(operation.id, weekKey)
        } else {
            null
        }
        activeOwnedRangers = ownedRangers
        activeProfileSnapshot = profile
        activeBattleConfig = BattleLaunchConfig.SpecialOps(
            operation = operation,
            difficulty = difficulty,
            weekKey = weekKey,
            mission = playableMission,
            isFirstClear = isFirstClear,
            masterDebuff = activeMasterDebuff,
        )
        val maxRangersForMode = operation.maxDeployedRangers.coerceIn(1, TacticalGridEngine.MAX_SQUAD_SIZE)
        val cleanSquadIds = profile.squadIds.distinct().take(maxRangersForMode)
            .ifEmpty { listOf("mmpr_red") }
        val fallbackSafeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = profile.activeZordId,
            activeSquadIds = cleanSquadIds,
            ownedZords = ownedZords,
        )
        val deployedZordIds = if (!operation.allowZords || operation.arenaMode == com.example.model.SpecialOpsArenaMode.APEX_ARENA) {
            emptyList()
        } else {
            ZordDeploymentPolicy.resolveDeployedZordIds(
                mission = playableMission,
                profile = profile,
                ownedZords = ownedZords,
                fallbackActiveZordId = fallbackSafeZordId,
                enforceStoryZord = false,
            )
        }
        val safeZordId = deployedZordIds.firstOrNull() ?: fallbackSafeZordId
        activeZordId = safeZordId
        activeCombinedZordId = if (!operation.allowZords) "" else profile.activeCombinedZordId
        activeMultiZordIds = deployedZordIds
        activeEnforceStoryZord = false
        activeOwnedZords = ownedZords
        activeOwnedZord = ownedZords.find { it.zordId == safeZordId }
        rangerPhaseSurviving = null
        rangerPhaseTotal = null
        rangerPhaseAvgHp = null
        activeTowerFirstClearEligible = false
        resetBattleTelemetry(
            existingCodex = profile.codexDiscoveries,
            bossMemory = profile.bossAdaptationMemory,
        )
        _completionEvent.value = null

        activeSquadIds = cleanSquadIds
        activeEquippedSuits = profile.equippedSuits
        val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
        val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
        val squadRangers = cleanSquadIds.map { id ->
            buildRangerUnit(
                rangerId = id,
                owned = ownedRangers.find { it.rangerId == id },
                isAlly = true,
                gridSlot = formationMap[id] ?: 0,
                synergy = synergy,
                suitFormId = profile.equippedSuits[id],
                profile = profile,
            )
        }
        val zordBundle = buildMultiOrSingleZordDeployment(
            deployedIds = deployedZordIds.ifEmpty { listOf(safeZordId) },
            enforceStoryZords = false,
            trialLevel = 15L,
            forcedFormId = null,
            combinedZordId = activeCombinedZordId,
            ownedZords = ownedZords,
            squadIds = cleanSquadIds,
        )
        val activeZord = zordBundle.units.first()
        val deployedZordDef = zordBundle.primaryDef
        val zordPassive = zordBundle.primaryPassive
        activeDeployedZordDef = deployedZordDef
        val mappedStoryDiff = when (difficulty) {
            SpecialOpsDifficulty.OPERATIVE -> StoryDifficulty.NORMAL
            SpecialOpsDifficulty.VETERAN -> StoryDifficulty.HARD
            SpecialOpsDifficulty.HEROIC -> StoryDifficulty.EXPERT
            SpecialOpsDifficulty.NIGHTFALL -> StoryDifficulty.NIGHTMARE
            SpecialOpsDifficulty.MASTER -> StoryDifficulty.NIGHTMARE
        }
        val debuffBanner = activeMasterDebuff?.let { " • WEEKLY MASTER DEBUFF: ${it.title}" }.orEmpty()
        val blackTigerActive = zordBundle.units.any { it.isBlackTigerMegazord }

        if (operation.allowZords && playableMission.isZordMission && playableMission.giantBoss != null) {
            val boss = playableMission.giantBoss
            val initialHazard = ZordArenaHazardCatalog.activeHazardForTurn(mappedStoryDiff, 1)
            val isMultiZord = zordBundle.units.size > 1
            val enemyTemplates = ZordDeploymentPolicy.buildOpposingMultiZordWave(
                primaryBoss = boss,
                isMultiZord = isMultiZord,
            )
            val enemyUnits = enemyTemplates.mapIndexed { idx, eTemplate ->
                val eCodexKey = CombatCodexCatalog.normalizeCodexKey(eTemplate.id, eTemplate.name)
                recordEnemyCodexEvent(eCodexKey, encounterInc = 1)
                buildEnemyUnit(
                    enemy = eTemplate,
                    gridSlot = idx,
                    isGiant = true,
                    codexKey = eCodexKey,
                    accentColor = if (idx == 0) MorphinGold else eTemplate.color,
                    visualTier = EnemyVisualTier.BOSS,
                )
            }
            val deployedNames = zordBundle.units.joinToString(" + ") { it.name }
            val blackTigerLog = if (blackTigerActive) {
                listOf("BLACK SABA RESONANCE! White Tiger Megazord automatically transformed into BLACK TIGER MEGAZORD!")
            } else {
                emptyList()
            }
            _battleState.value = BattleState(
                mode = BattleMode.SPECIAL_OPS,
                title = "${operation.title} [${difficulty.label.uppercase()}]",
                inZordPhase = true,
                isMultiZordBattle = isMultiZord,
                allies = zordBundle.units,
                enemies = enemyUnits,
                activeCombo = synergy.primaryCombo,
                activePassives = synergy.activePassives,
                zordPassive = zordPassive,
                activeZordId = deployedZordDef.id,
                enemyZordId = boss.id,
                participatingSquadIds = cleanSquadIds,
                equippedZordCosmeticId = profile.equippedZordCosmeticId,
                equippedAbilityVfxId = profile.equippedAbilityVfxId,
                equippedRangerVfx = profile.equippedRangerVfx,
                equippedZordAuras = profile.equippedZordAuras,
                storyDifficulty = mappedStoryDiff,
                knownCodexDiscoveries = profile.codexDiscoveries,
                activeArenaHazard = initialHazard,
                activeMasterDebuff = activeMasterDebuff,
                blackTigerTransformActive = blackTigerActive,
                multiZordTeamBonusSummary = zordBundle.teamBonus.summary,
                multiZordComboDef = zordBundle.teamBonus.combinationAttack,
                availableCombos = emptyList(),
                availableZordCombos = resolveUsableZordCombos(zordBundle.units, null),
                actedAllyIndicesThisRound = emptySet(),
                customBackdropResId = operation.customBackdropResId,
                environmentCue = operation.environmentCue,
                combatSpeedMultiplier = persistedCombatSpeedMultiplier,
                combatLog = blackTigerLog + listOf(
                    "SPECIAL OPS TITAN ALERT! ${operation.codeName} (${difficulty.label})$debuffBanner • $deployedNames intercepts ${if (enemyUnits.size > 1) "${enemyUnits.size} Giant Foes" else boss.name}!",
                ),
            )
            initializeLivingEnvironmentForCurrentBattle()
            return
        }

        val cappedEnemies = playableMission.enemies.take(TacticalGridEngine.TOTAL_SLOTS)
        val enemySlots = TacticalGridEngine.assignEnemySlots(cappedEnemies.size)
        val enemyUnits = cappedEnemies.mapIndexed { idx, e ->
            val codexKey = CombatCodexCatalog.normalizeCodexKey(e.id, e.name)
            recordEnemyCodexEvent(codexKey, encounterInc = 1)
            val visualTier = EnemyVisualTier.fromOpponentTier(e.tier, e.id)
            val baseEnemy = buildEnemyUnit(
                enemy = e,
                gridSlot = enemySlots.getOrElse(idx) { idx },
                isGiant = false,
                codexKey = codexKey,
                accentColor = visualTier.accentColor,
                visualTier = visualTier,
            )
            if (activeMasterDebuff != null) {
                baseEnemy.copy(
                    critBonusPct = baseEnemy.critBonusPct + activeMasterDebuff.enemyCritBonusPct,
                    bonusDamagePct = baseEnemy.bonusDamagePct + activeMasterDebuff.enemyDamageBonusPct,
                )
            } else {
                baseEnemy
            }
        }
        _battleState.value = BattleState(
            mode = BattleMode.SPECIAL_OPS,
            title = "${operation.title} [${difficulty.label.uppercase()}]",
            inZordPhase = false,
            allies = squadRangers,
            enemies = enemyUnits,
            activeCombo = synergy.primaryCombo,
            availableCombos = resolveUsableRangerCombos(squadRangers.map { it.id }),
            activePassives = synergy.activePassives,
            activeMasterDebuff = activeMasterDebuff,
            blackTigerTransformActive = blackTigerActive,
            zordPassive = zordPassive,
            activeZordId = deployedZordDef.id,
            enemyZordId = playableMission.giantBoss?.id,
            participatingSquadIds = cleanSquadIds,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            equippedRangerVfx = profile.equippedRangerVfx,
            equippedZordAuras = profile.equippedZordAuras,
            storyDifficulty = mappedStoryDiff,
            knownCodexDiscoveries = profile.codexDiscoveries,
            customBackdropResId = operation.customBackdropResId,
            environmentCue = operation.environmentCue,
            combatSpeedMultiplier = persistedCombatSpeedMultiplier,
            combatLog = listOf(
                "SPECIAL OPS DEPLOYED! ${operation.codeName} (${difficulty.label}) • Hazard: ${operation.hazardTitle}",
            ),
        )
        initializeLivingEnvironmentForCurrentBattle()
    }

    fun startBattleTowerFloor(
        cfg: BattleLaunchConfig.BattleTower,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ) {
        activeBattleConfig = cfg
        val cleanSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
            .ifEmpty { listOf("mmpr_red") }
        val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = profile.activeZordId,
            activeSquadIds = cleanSquadIds,
            ownedZords = ownedZords,
        )
        activeZordId = safeZordId
        activeCombinedZordId = profile.activeCombinedZordId
        activeOwnedZords = ownedZords
        activeOwnedRangers = ownedRangers
        activeProfileSnapshot = profile
        activeOwnedZord = ownedZords.find { it.zordId == safeZordId }
        rangerPhaseSurviving = null
        rangerPhaseTotal = null
        rangerPhaseAvgHp = null
        activeTowerFirstClearEligible = BattleTowerCatalog.milestoneFor(cfg.towerId, cfg.floor)
            ?.milestoneKey
            ?.let { it !in profile.claimedTowerMilestones } == true
        resetBattleTelemetry()
        _completionEvent.value = null

        activeSquadIds = cleanSquadIds
        activeEquippedSuits = profile.equippedSuits
        val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
        val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
        val squadRangers = cleanSquadIds.map { id ->
            val owned = ownedRangers.find { it.rangerId == id }
            buildRangerUnit(
                rangerId = id,
                owned = owned,
                isAlly = true,
                gridSlot = formationMap[id] ?: 0,
                synergy = synergy,
                suitFormId = profile.equippedSuits[id],
                profile = profile,
            )
        }
        val (_, deployedTowerZordDef, zordPassive) = buildActiveZordDeployment(
            zordId = safeZordId,
            combinedZordId = profile.activeCombinedZordId,
            ownedZords = ownedZords,
            squadIds = cleanSquadIds,
        )
        val cappedEnemies = cfg.mission.enemies.take(TacticalGridEngine.TOTAL_SLOTS)
        val enemySlots = TacticalGridEngine.assignEnemySlots(cappedEnemies.size)
        val enemyUnits = cappedEnemies.mapIndexed { idx, e ->
            val codexKey = CombatCodexCatalog.normalizeCodexKey(e.id, e.name)
            val visualTier = EnemyVisualTier.fromOpponentTier(e.tier, e.id)
            buildEnemyUnit(
                enemy = e,
                gridSlot = enemySlots.getOrElse(idx) { idx },
                isGiant = false,
                codexKey = codexKey,
                accentColor = visualTier.accentColor,
                visualTier = visualTier,
            )
        }
        val modNote = if (cfg.activeModifierIds.isNotEmpty()) {
            " • ${cfg.activeModifierIds.size}/3 Modifiers Active"
        } else ""
        val hiddenWarning = if (cfg.towerId == BattleTowerId.EXPERT_LORD_ZEDD &&
            cfg.floor == 50 &&
            cfg.allThreeModifiersLocked
        ) {
            " • EMPEROR TRIAL: Hidden 2nd-Stage Zord Anomaly Detected!"
        } else ""
        _battleState.value = BattleState(
            mode = BattleMode.BATTLE_TOWER,
            title = "${cfg.towerId.title} • FL ${cfg.floor}",
            inZordPhase = false,
            allies = squadRangers,
            enemies = enemyUnits,
            activeCombo = synergy.primaryCombo,
            availableCombos = resolveUsableRangerCombos(squadRangers.map { it.id }),
            activePassives = synergy.activePassives,
            zordPassive = zordPassive,
            activeZordId = deployedTowerZordDef.id,
            participatingSquadIds = cleanSquadIds,
            activeModifierIds = cfg.activeModifierIds,
            towerId = cfg.towerId,
            towerFloor = cfg.floor,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            equippedRangerVfx = profile.equippedRangerVfx,
            equippedZordAuras = profile.equippedZordAuras,
            combatSpeedMultiplier = persistedCombatSpeedMultiplier,
            combatLog = listOf("BATTLE TOWER FLOOR ${cfg.floor}!${modNote}$hiddenWarning"),
        )
        initializeLivingEnvironmentForCurrentBattle()
    }

    fun startPvpBattle(
        opponent: PvpProfile,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord> = activeOwnedZords,
    ) {
        activeBattleConfig = BattleLaunchConfig.Pvp(opponent)
        val cleanSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
            .ifEmpty { listOf("mmpr_red") }
        val safePvpZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = profile.activeZordId,
            activeSquadIds = cleanSquadIds,
            ownedZords = ownedZords,
        )
        activeZordId = safePvpZordId
        activeOwnedZords = ownedZords
        activeOwnedRangers = ownedRangers
        activeProfileSnapshot = profile
        activeOwnedZord = ownedZords.find { it.zordId == safePvpZordId }
        activeTowerFirstClearEligible = false
        resetBattleTelemetry()
        _completionEvent.value = null

        activeSquadIds = cleanSquadIds
        activeEquippedSuits = profile.equippedSuits
        val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
        val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
        val allies = cleanSquadIds
            .map { id ->
                buildRangerUnit(
                    rangerId = id,
                    owned = ownedRangers.find { it.rangerId == id },
                    isAlly = true,
                    gridSlot = formationMap[id] ?: 0,
                    synergy = synergy,
                    suitFormId = profile.equippedSuits[id],
                    profile = profile,
                )
            }

        val rivalLvl = opponent.level.toInt().coerceAtLeast(1)
        val rivalIds = opponent.squadIds.ifEmpty { listOf("mmpr_red", "spd_shadow") }.take(TacticalGridEngine.TOTAL_SLOTS)
        val enemySlots = TacticalGridEngine.assignEnemySlots(rivalIds.size)
        val enemies = rivalIds.mapIndexed { idx, rid ->
            val def = GameCatalog.getRanger(rid) ?: GameCatalog.rangers.first()
            val rivalStats = AdditiveStatPipeline.computeRangerStats(
                rangerDef = def,
                owned = OwnedRanger(rangerId = def.id, unlocked = true, level = rivalLvl.toLong(), stars = 2L, weaponRank = 3L),
                synergy = null,
                suitFormId = null,
            )
            CombatUnit(
                id = "pvp_${def.id}_${opponent.userId.take(4)}_$idx",
                name = "${def.name} (Rival)",
                isAlly = false,
                isZord = false,
                isGiant = false,
                hp = rivalStats.hp,
                maxHp = rivalStats.hp,
                ep = 30,
                maxEp = 100,
                atk = rivalStats.attack,
                def = rivalStats.defense,
                spd = rivalStats.speed,
                accuracy = rivalStats.accuracy,
                rangedAtk = rivalStats.rangedAttack,
                rangedDef = rivalStats.rangedDefense,
                specialAtk = rivalStats.specialAttack,
                specialDef = rivalStats.specialDefense,
                primaryColor = def.color,
                accentColor = def.visorColor,
                gridSlot = enemySlots.getOrElse(idx) { idx },
                archetypeProfile = ArchetypeCatalog.profileForRanger(def.id),
            )
        }

        val activeCombo = synergy.primaryCombo

        _battleState.value = BattleState(
            mode = BattleMode.PVP,
            title = "PvP vs ${opponent.callsign}",
            inZordPhase = false,
            allies = allies,
            enemies = enemies,
            activeCombo = activeCombo,
            availableCombos = resolveUsableRangerCombos(allies.map { it.id }),
            activePassives = synergy.activePassives,
            activeZordId = safePvpZordId,
            enemyZordId = opponent.activeZordId,
            participatingSquadIds = cleanSquadIds,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            equippedRangerVfx = profile.equippedRangerVfx,
            equippedZordAuras = profile.equippedZordAuras,
            combatSpeedMultiplier = persistedCombatSpeedMultiplier,
            combatLog = listOf("ARENA DUEL! ${opponent.callsign} (${opponent.pvpRating} MMR) challenges your squad!"),
        )
        initializeLivingEnvironmentForCurrentBattle()
    }

    fun startClanRaidBattle(
        clan: Clan,
        profile: PlayerProfile,
        ownedZords: List<OwnedZord>,
    ): Boolean {
        if (clan.raidBossHp <= 0L) return false
        activeBattleConfig = BattleLaunchConfig.ClanRaid(
            clanId = clan.id,
            bossName = clan.raidBossName,
            bossLevel = clan.raidBossLevel,
            bossHp = clan.raidBossHp,
            bossMaxHp = clan.raidBossMaxHp,
        )
        val cleanSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
            .ifEmpty { listOf("mmpr_red") }
        val safeRaidZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = profile.activeZordId,
            activeSquadIds = cleanSquadIds,
            ownedZords = ownedZords,
        )
        activeZordId = safeRaidZordId
        activeCombinedZordId = profile.activeCombinedZordId
        activeOwnedZords = ownedZords
        activeProfileSnapshot = profile
        activeOwnedZord = ownedZords.find { it.zordId == safeRaidZordId }
        activeSquadIds = cleanSquadIds
        activeEquippedSuits = profile.equippedSuits
        activeTowerFirstClearEligible = false
        resetBattleTelemetry()
        _completionEvent.value = null

        val (activeZord, deployedZordDef, zordPassive) = buildActiveZordDeployment(
            zordId = safeRaidZordId,
            combinedZordId = profile.activeCombinedZordId,
            ownedZords = ownedZords,
            squadIds = activeSquadIds,
        )
        activeDeployedZordDef = deployedZordDef
        val bossHp = clan.raidBossHp.toInt().coerceAtLeast(100)
        val bossAtk = 205 + (clan.raidBossLevel.toInt() - 1) * 30
        val raidTemplate = EnemyTemplate(
            id = "clan_raid_boss",
            name = clan.raidBossName,
            isGiant = true,
            hp = bossHp,
            atk = bossAtk,
            def = 105,
            spd = 92,
            color = RangerCrimson,
            tier = OpponentTier.GIANT_BOSS,
        )
        val raidStats = AdditiveStatPipeline.computeEnemyStats(raidTemplate)
        _battleState.value = BattleState(
            mode = BattleMode.CLAN_RAID,
            title = "Clan Raid: ${clan.raidBossName}",
            inZordPhase = true,
            allies = listOf(activeZord),
            enemies = listOf(
                CombatUnit(
                    id = "clan_raid_boss",
                    name = clan.raidBossName,
                    isAlly = false,
                    isZord = false,
                    isGiant = true,
                    hp = bossHp,
                    maxHp = clan.raidBossMaxHp.toInt().coerceAtLeast(bossHp),
                    ep = 0,
                    maxEp = 100,
                    atk = raidStats.attack,
                    def = raidStats.defense,
                    spd = raidStats.speed,
                    accuracy = raidStats.accuracy,
                    rangedAtk = raidStats.rangedAttack,
                    rangedDef = raidStats.rangedDefense,
                    specialAtk = raidStats.specialAttack,
                    specialDef = raidStats.specialDefense,
                    primaryColor = RangerCrimson,
                    accentColor = MorphinGold,
                    enemyTier = OpponentTier.GIANT_BOSS,
                    archetypeProfile = ArchetypeCatalog.profileForEnemy("drakkon_titan", clan.raidBossName, OpponentTier.GIANT_BOSS),
                ),
            ),
            activeCombo = GameCatalog.fallbackCombo,
            zordPassive = zordPassive,
            activeZordId = deployedZordDef.id,
            enemyZordId = "clan_raid_boss",
            zordTurnsRemaining = 8,
            participatingSquadIds = activeSquadIds,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            equippedRangerVfx = profile.equippedRangerVfx,
            equippedZordAuras = profile.equippedZordAuras,
            activeArenaHazard = null,
            combatSpeedMultiplier = persistedCombatSpeedMultiplier,
            combatLog = listOf("CLAN ZORD RAID! Pilot ${activeZord.name} for 8 tactical turns!"),
        )
        initializeLivingEnvironmentForCurrentBattle()
        return true
    }

    /**
     * Launches a continuous, endless roguelite survival run in either:
     * - [com.example.model.EndlessArenaKind.SOLO_APEX] (1 Ranger, strictly NO Zords; exclusive Black Saba drop channel)
     * - [com.example.model.EndlessArenaKind.TRIO_STANDARD] (3 Rangers; general Spec Ops weapon drop channel)
     *
     * Enemy waves teleport directly into the same combat instance upon clearing each group,
     * preserving Ranger HP, EP, Ultimate Energy, statuses, and accumulated roguelite perks.
     */
    fun startEndlessArenaBattle(
        arenaKind: com.example.model.EndlessArenaKind,
        weekKey: String,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ) {
        val runId = "arena_${arenaKind.key}_${System.currentTimeMillis()}"
        val cleanSquadIds = profile.squadIds.distinct().take(arenaKind.maxRangers)
            .ifEmpty { listOf("mmpr_red") }
        activeOwnedRangers = ownedRangers
        activeOwnedZords = ownedZords
        activeProfileSnapshot = profile
        activeBattleConfig = BattleLaunchConfig.EndlessArena(
            runId = runId,
            arenaKind = arenaKind,
            weekKey = weekKey,
            deployedSquadIds = cleanSquadIds,
        )
        activeZordId = if (arenaKind.allowZords) profile.activeZordId else ""
        activeCombinedZordId = ""
        activeMultiZordIds = emptyList()
        activeEnforceStoryZord = false
        rangerPhaseSurviving = null
        rangerPhaseTotal = null
        rangerPhaseAvgHp = null
        activeTowerFirstClearEligible = false
        resetBattleTelemetry(
            existingCodex = profile.codexDiscoveries,
            bossMemory = profile.bossAdaptationMemory,
        )
        _completionEvent.value = null

        activeSquadIds = cleanSquadIds
        activeEquippedSuits = profile.equippedSuits
        val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
        val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
        val squadRangers = cleanSquadIds.map { id ->
            buildRangerUnit(
                rangerId = id,
                owned = ownedRangers.find { it.rangerId == id },
                isAlly = true,
                gridSlot = formationMap[id] ?: 0,
                synergy = synergy,
                suitFormId = profile.equippedSuits[id],
                profile = profile,
            )
        }
        val wave1 = com.example.model.EndlessArenaCatalog.generateWave(arenaKind, 1, weekKey)
        val enemySlots = TacticalGridEngine.assignEnemySlots(wave1.enemies.size)
        val wave1Units = wave1.enemies.mapIndexed { idx, e ->
            val codexKey = CombatCodexCatalog.normalizeCodexKey(e.id, e.name)
            recordEnemyCodexEvent(codexKey, encounterInc = 1)
            val visualTier = EnemyVisualTier.fromOpponentTier(e.tier, e.id)
            buildEnemyUnit(
                enemy = e,
                gridSlot = enemySlots.getOrElse(idx) { idx },
                isGiant = false,
                codexKey = codexKey,
                accentColor = visualTier.accentColor,
                visualTier = visualTier,
            )
        }
        _battleState.value = BattleState(
            mode = BattleMode.SPECIAL_OPS,
            title = "${arenaKind.title} • Wave 1",
            inZordPhase = false,
            allies = squadRangers,
            enemies = wave1Units,
            activeCombo = synergy.primaryCombo,
            availableCombos = resolveUsableRangerCombos(squadRangers.map { it.id }),
            activePassives = synergy.activePassives,
            activeZordId = activeZordId,
            participatingSquadIds = cleanSquadIds,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            equippedRangerVfx = profile.equippedRangerVfx,
            equippedZordAuras = profile.equippedZordAuras,
            storyDifficulty = StoryDifficulty.HARD,
            knownCodexDiscoveries = profile.codexDiscoveries,
            endlessArenaKind = arenaKind,
            endlessRunId = runId,
            endlessWaveNumber = 1,
            endlessWavesCleared = 0,
            endlessWaveTitle = "${wave1.title} (${wave1.targetPowerRating} PR)",
            endlessActivePerkIds = emptyList(),
            endlessPendingPerkChoices = emptyList(),
            endlessEarnedWeaponIds = emptyList(),
            combatSpeedMultiplier = persistedCombatSpeedMultiplier,
            combatLog = listOf(
                "ENDLESS SURVIVAL INITIATED: ${arenaKind.title} • ${wave1.title} (PR ${wave1.targetPowerRating}) teleported in!",
            ),
        )
        initializeLivingEnvironmentForCurrentBattle()
    }

    /**
     * Player chooses one of the 3 randomized roguelite perks at an Endless Arena milestone.
     * Applies the perk immediately to the active squad, persists it for the remainder of the run,
     * and teleports the next enemy wave directly into the SAME combat instance.
     */
    fun selectEndlessArenaPerk(perkId: String) {
        val state = _battleState.value ?: return
        val cfg = activeBattleConfig as? BattleLaunchConfig.EndlessArena ?: return
        val chosen = state.endlessPendingPerkChoices.firstOrNull { it.id == perkId }
            ?: com.example.model.EndlessArenaCatalog.perkById(perkId)
            ?: return
        val updatedPerks = state.endlessActivePerkIds + chosen.id
        val buffedAllies = state.allies.map { ally ->
            if (!ally.isAlive) {
                ally
            } else {
                val atkFactor = 1f + chosen.atkBonusPct
                val defFactor = 1f + chosen.defBonusPct
                val newMaxHp = (ally.maxHp * (1f + chosen.maxHpBonusPct)).roundToInt().coerceAtLeast(ally.maxHp)
                val hpGain = (newMaxHp - ally.maxHp) + (newMaxHp * chosen.instantHealPct).roundToInt()
                val shieldGain = (newMaxHp * chosen.shieldPct).roundToInt()
                ally.copy(
                    maxHp = newMaxHp,
                    hp = (ally.hp + hpGain).coerceIn(1, newMaxHp),
                    atk = (ally.atk * atkFactor).roundToInt().coerceAtLeast(1),
                    rangedAtk = (ally.rangedAtk * atkFactor).roundToInt().coerceAtLeast(1),
                    specialAtk = (ally.specialAtk * atkFactor).roundToInt().coerceAtLeast(1),
                    def = (ally.def * defFactor).roundToInt().coerceAtLeast(1),
                    rangedDef = (ally.rangedDef * defFactor).roundToInt().coerceAtLeast(1),
                    specialDef = (ally.specialDef * defFactor).roundToInt().coerceAtLeast(1),
                    spd = (ally.spd + chosen.spdBonus).coerceAtLeast(1),
                    critBonusPct = ally.critBonusPct + chosen.critBonusPct,
                    armorPiercePct = (ally.armorPiercePct + chosen.armorPiercePct).coerceAtMost(0.85f),
                    lifestealPct = (ally.lifestealPct + chosen.lifestealPct).coerceAtMost(0.55f),
                    turnEpRegen = ally.turnEpRegen + chosen.epPerTurnBonus,
                    barrierShieldHp = ally.barrierShieldHp + shieldGain,
                    ep = (ally.ep + chosen.epPerTurnBonus * 2).coerceIn(0, ally.maxEp),
                )
            }
        }
        val nextWaveNum = state.endlessWaveNumber + 1
        spawnEndlessArenaWave(
            baseState = state.copy(
                allies = buffedAllies,
                endlessActivePerkIds = updatedPerks,
                endlessPendingPerkChoices = emptyList(),
                comboGauge = (state.comboGauge + chosen.comboGaugeOnWaveClear).coerceIn(0, 100),
                combatLog = listOf("PERK ACTIVATED: ${chosen.name} — ${chosen.summary}") + state.combatLog,
            ),
            cfg = cfg,
            nextWaveNumber = nextWaveNum,
        )
    }

    /** Ends an Endless Arena survival run cleanly and finalizes depth-scaled rewards once. */
    fun retreatFromEndlessArena() {
        val cfg = activeBattleConfig as? BattleLaunchConfig.EndlessArena ?: return
        val state = _battleState.value ?: return
        if (state.result != null) return
        finishBattle(victory = state.endlessWavesCleared > 0)
    }

    private fun spawnEndlessArenaWave(
        baseState: BattleState,
        cfg: BattleLaunchConfig.EndlessArena,
        nextWaveNumber: Int,
    ) {
        val nextWave = com.example.model.EndlessArenaCatalog.generateWave(
            kind = cfg.arenaKind,
            waveNumber = nextWaveNumber,
            weekKey = cfg.weekKey,
        )
        val enemySlots = TacticalGridEngine.assignEnemySlots(nextWave.enemies.size)
        val enemyUnits = nextWave.enemies.mapIndexed { idx, e ->
            val codexKey = CombatCodexCatalog.normalizeCodexKey(e.id, e.name)
            recordEnemyCodexEvent(codexKey, encounterInc = 1)
            val visualTier = EnemyVisualTier.fromOpponentTier(e.tier, e.id)
            buildEnemyUnit(
                enemy = e,
                gridSlot = enemySlots.getOrElse(idx) { idx },
                isGiant = false,
                codexKey = codexKey,
                accentColor = visualTier.accentColor,
                visualTier = visualTier,
            )
        }
        val firstAlive = baseState.allies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        val milestonePrefix = when {
            nextWave.isBossMilestone -> "BOSS WAVE TELEPORT! "
            nextWave.isEliteMilestone -> "ELITE SQUAD TELEPORT! "
            else -> "NEXT WAVE TELEPORTED! "
        }
        val aliveRangerIds = baseState.allies.filter { it.isAlive && !it.isZord }.map { it.id }
        val usableCombos = resolveUsableRangerCombos(aliveRangerIds)
        _battleState.value = baseState.copy(
            title = "${cfg.arenaKind.title} • Wave $nextWaveNumber",
            enemies = enemyUnits,
            activeAllyIndex = firstAlive,
            selectedTargetIndex = 0,
            activeCombo = usableCombos.firstOrNull() ?: GameCatalog.fallbackCombo,
            availableCombos = usableCombos,
            isPlayerTurn = true,
            isAnimating = false,
            activeVfx = null,
            endlessWaveNumber = nextWaveNumber,
            endlessWaveTitle = "${nextWave.title} (${nextWave.targetPowerRating} PR)",
            combatLog = listOf("$milestonePrefix${nextWave.title} (PR ${nextWave.targetPowerRating}) enters the arena!") + baseState.combatLog,
        )
    }

    fun startGridDungeonBattle(
        dungeonId: String,
        floorNumber: Int,
        roomId: String,
        bossId: String?,
        mission: MissionDef,
        isFirstWeeklyClear: Boolean,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        guaranteedRewardBundle: com.example.model.GridDungeonRewardBundle? = null,
        roomCoordLabel: String = "",
        backdropResId: Int? = null,
        backdropTintHex: Long? = null,
        envObjects: List<DungeonRoomEnvObjectDef> = emptyList(),
        isChallengeMode: Boolean = false,
        selectedChallengeModifierIds: List<String> = emptyList(),
        activePuzzleEffects: Set<String> = emptySet(),
        bossTriggerAdvantageActive: Boolean = false,
    ) {
        val cleanChallengeMods = if (isChallengeMode) {
            selectedChallengeModifierIds
                .distinct()
                .filter { com.example.model.GridDungeonChallengeCatalog.modifierById(it) != null }
                .take(com.example.model.GridDungeonChallengeCatalog.MAX_SELECTED_MODIFIERS)
        } else {
            emptyList()
        }
        val resolvedPuzzleEffects = activePuzzleEffects.ifEmpty {
            com.example.model.GridDungeonProgressionEngine.activePuzzleEffects(profile)
        }
        val floorRoom = MachineMoonBaseFloorCatalog.getFloor(floorNumber).rooms.values.find { it.id == roomId }
        val isBossEncounter = bossId != null ||
            mission.giantBoss != null ||
            mission.enemies.any { it.tier == OpponentTier.BOSS || it.tier == OpponentTier.GIANT_BOSS }
        val effectiveMission = if (isChallengeMode) {
            com.example.model.GridDungeonChallengeCatalog.buildChallengeMission(
                baseMission = mission,
                dungeonId = dungeonId,
                floorNumber = floorNumber,
                roomOrder = floorRoom?.let { (it.coordinate.col + it.coordinate.row).coerceAtLeast(0) } ?: 0,
                isBoss = isBossEncounter,
                selectedModifierIds = cleanChallengeMods,
            )
        } else {
            mission
        }
        val resolvedCoordLabel = roomCoordLabel.ifBlank { floorRoom?.coordLabel.orEmpty() }
        val resolvedBackdropResId = backdropResId ?: floorRoom?.backdropResId ?: com.example.R.drawable.img_dungeon_moon_foundry
        val resolvedBackdropTintHex = backdropTintHex ?: floorRoom?.backdropTintHex ?: 0L
        val resolvedEnvDefs = envObjects.ifEmpty { floorRoom?.environmentalObjects.orEmpty() }
        val m4c2HazardWeakened = roomId == "M4_C2" &&
            com.example.model.GridDungeonPuzzleEngine.PUZZLE_EFFECT_F4_M4C2_HAZARD_WEAKENED in resolvedPuzzleEffects
        val battleEnvObjects = resolvedEnvDefs.map { def ->
            val adjustedMaxHp = if (m4c2HazardWeakened &&
                (def.kind == DungeonEnvObjectKind.CEILING_TURRET || def.kind == DungeonEnvObjectKind.HAZARD_VENT)
            ) {
                (def.maxHp * 0.60f).roundToInt().coerceAtLeast(1)
            } else {
                def.maxHp
            }
            DungeonBattleEnvObject(
                id = def.id,
                name = def.name,
                kind = def.kind,
                description = def.description,
                hp = adjustedMaxHp,
                maxHp = adjustedMaxHp,
                slotPosition = def.slotPosition,
                blockedSwitchId = def.blockedSwitchId,
                unlockedByPanelId = def.unlockedByPanelId,
                isUnlocked = def.unlockedByPanelId == null || bossTriggerAdvantageActive,
                isActivated = false,
                effectSummary = def.effectSummary,
                actionId = def.actionId,
            )
        }
        activeOwnedRangers = ownedRangers
        activeProfileSnapshot = profile
        activeBattleConfig = BattleLaunchConfig.GridDungeon(
            dungeonId = dungeonId,
            floorNumber = floorNumber,
            roomId = roomId,
            roomCoordLabel = resolvedCoordLabel,
            bossId = bossId,
            mission = effectiveMission,
            isFirstWeeklyClear = isFirstWeeklyClear,
            guaranteedRewardBundle = guaranteedRewardBundle,
            backdropResId = resolvedBackdropResId,
            backdropTintHex = resolvedBackdropTintHex,
            envObjects = resolvedEnvDefs,
            isChallengeMode = isChallengeMode,
            selectedChallengeModifierIds = cleanChallengeMods,
            activePuzzleEffects = resolvedPuzzleEffects,
            bossTriggerAdvantageActive = bossTriggerAdvantageActive,
        )
        val cleanSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
            .ifEmpty { listOf("mmpr_red") }
        val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = profile.activeZordId,
            activeSquadIds = cleanSquadIds,
            ownedZords = ownedZords,
        )
        activeZordId = safeZordId
        activeCombinedZordId = profile.activeCombinedZordId
        activeMultiZordIds = ZordDeploymentPolicy.resolveDeployedZordIds(
            mission = effectiveMission,
            profile = profile,
            ownedZords = ownedZords,
            fallbackActiveZordId = safeZordId,
            enforceStoryZord = false,
        )
        activeEnforceStoryZord = false
        activeOwnedZords = ownedZords
        activeOwnedZord = ownedZords.find { it.zordId == safeZordId }
        rangerPhaseSurviving = null
        rangerPhaseTotal = null
        rangerPhaseAvgHp = null
        activeTowerFirstClearEligible = false
        resetBattleTelemetry(
            existingCodex = profile.codexDiscoveries,
            bossMemory = profile.bossAdaptationMemory,
        )
        _completionEvent.value = null

        activeSquadIds = cleanSquadIds
        activeEquippedSuits = profile.equippedSuits
        val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
        val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
        val activeChallengeModDefs = cleanChallengeMods.mapNotNull {
            com.example.model.GridDungeonChallengeCatalog.modifierById(it)
        }
        val startEpDrain = activeChallengeModDefs.sumOf { it.allyStartEpReduction }
        val accDrain = activeChallengeModDefs.sumOf { it.allyAccuracyPenaltyPct }

        val m1c2SteamVented = com.example.model.GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_M1C2_NO_INITIAL_HEAT in resolvedPuzzleEffects ||
            com.example.model.GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_STEAM_VENTED in resolvedPuzzleEffects
        val initialM1c2HeatStacks = if (roomId == "M1_C2" && !m1c2SteamVented) 1 else 0
        val f2ShieldWeakenActive = floorNumber == 2 &&
            com.example.model.GridDungeonPuzzleEngine.PUZZLE_EFFECT_F2_AUX_RELAY_SHIELD_WEAKEN in resolvedPuzzleEffects
        val f3AmbushDisabled = com.example.model.GridDungeonPuzzleEngine.PUZZLE_EFFECT_F3_AMBUSH_DISABLED in resolvedPuzzleEffects
        val f3MarkedAmbushActive = floorNumber == 3 && !f3AmbushDisabled && roomId != "M3_A1" && roomId != "M3_B2"

        val allies = cleanSquadIds.mapIndexed { idx, id ->
            val existingOwned = ownedRangers.find { it.rangerId == id }
            val built = buildRangerUnit(
                rangerId = id,
                owned = existingOwned,
                isAlly = true,
                gridSlot = formationMap[id] ?: 0,
                synergy = synergy,
                suitFormId = activeEquippedSuits[id],
                profile = profile,
            )
            val persistedHp = com.example.model.GridDungeonFoundationEngine.getPersistedRangerHp(
                profile = profile,
                rangerId = id,
                maxHp = built.maxHp,
            )
            var adjusted = built.copy(hp = persistedHp)
            if (isChallengeMode && (startEpDrain > 0 || accDrain > 0)) {
                adjusted = adjusted.copy(
                    ep = (adjusted.ep - startEpDrain).coerceAtLeast(0),
                    accuracy = (adjusted.accuracy - accDrain).coerceAtLeast(50),
                )
            }
            if (initialM1c2HeatStacks > 0) {
                adjusted = adjusted.copy(
                    statuses = StatusEffectEngine.applyStatus(adjusted.statuses, StatusEffectType.BURN, 2),
                )
            }
            if (f3MarkedAmbushActive && idx == 0) {
                adjusted = adjusted.copy(
                    statuses = StatusEffectEngine.applyStatus(adjusted.statuses, StatusEffectType.ARMOR_BREAK, 2),
                )
            }
            if (isBossEncounter && bossTriggerAdvantageActive) {
                val bonusBarrier = (adjusted.maxHp * 0.12f).roundToInt()
                adjusted = adjusted.copy(
                    ep = (adjusted.ep + 15).coerceAtMost(adjusted.maxEp),
                    barrierShieldHp = (adjusted.barrierShieldHp + bonusBarrier).coerceAtMost((adjusted.maxHp * 0.45f).roundToInt()),
                )
            }
            adjusted
        }
        val markedAllyId = if (f3MarkedAmbushActive) allies.firstOrNull()?.id else null

        val cappedEnemies = effectiveMission.enemies.take(TacticalGridEngine.TOTAL_SLOTS)
        val enemySlots = TacticalGridEngine.assignEnemySlots(cappedEnemies.size)
        val enemySpecialAtkMod = if (isChallengeMode) {
            activeChallengeModDefs.sumOf { it.enemySpecialAtkBonusPct.toDouble() }.toFloat()
        } else {
            0f
        }
        val enemies = cappedEnemies.mapIndexed { idx, e ->
            val codexKey = CombatCodexCatalog.normalizeCodexKey(e.id, e.name)
            recordEnemyCodexEvent(codexKey, encounterInc = 1)
            val visualTier = EnemyVisualTier.fromOpponentTier(e.tier, e.id)
            val builtEnemy = buildEnemyUnit(
                enemy = e,
                gridSlot = enemySlots.getOrElse(idx) { idx },
                isGiant = e.isGiant,
                codexKey = codexKey,
                accentColor = e.color,
                visualTier = visualTier,
            )
            var adjustedEnemy = if (enemySpecialAtkMod > 0f) {
                builtEnemy.copy(
                    specialAtk = (builtEnemy.specialAtk * (1f + enemySpecialAtkMod)).roundToInt().coerceAtLeast(builtEnemy.specialAtk),
                )
            } else {
                builtEnemy
            }
            if (f2ShieldWeakenActive) {
                adjustedEnemy = adjustedEnemy.copy(
                    def = (adjustedEnemy.def * 0.70f).roundToInt().coerceAtLeast(1),
                    rangedDef = (adjustedEnemy.rangedDef * 0.70f).roundToInt().coerceAtLeast(1),
                    specialDef = (adjustedEnemy.specialDef * 0.70f).roundToInt().coerceAtLeast(1),
                    barrierShieldHp = (adjustedEnemy.barrierShieldHp * 0.70f).roundToInt(),
                )
            }
            if (isBossEncounter && bossTriggerAdvantageActive) {
                adjustedEnemy = adjustedEnemy.copy(
                    staggerMeter = (adjustedEnemy.maxStagger * 0.15f).roundToInt(),
                    statuses = StatusEffectEngine.applyStatus(adjustedEnemy.statuses, StatusEffectType.ARMOR_BREAK, 1),
                )
            }
            adjustedEnemy
        }
        val phase4Init = MachineMoonBasePhase4Engine.initializeEncounterFormation(
            roomId = roomId,
            floorNumber = floorNumber,
            rawEnemies = enemies,
            rawAllies = allies,
        )
        val roleEnrichedEnemies = MachineMoonBaseEnemyAiEngine.enrichEnemiesWithCogRoles(
            enemies = phase4Init.enemies,
            floorNumber = floorNumber,
            roomId = roomId,
        )
        val initialBossState = if (isBossEncounter) {
            MachineMoonBaseBossSystem.initializeBossState(
                bossId = bossId,
                roomId = roomId,
                floorNumber = floorNumber,
                allies = phase4Init.allies,
                profile = profile,
            )
        } else null
        val resolvedEnemies = syncEnemiesWithBossState(roleEnrichedEnemies, initialBossState)
        val resolvedAllies = phase4Init.allies
        val resolvedBombs = phase4Init.activeBombs
        val resolvedObjective = MachineMoonBasePhase4Engine.initialObjectiveForRoom(roomId)
        val weekKey = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey()
        val initializedEnvObjects = MachineMoonBaseSecurityEngine.initializeRoomTurrets(
            roomId = roomId,
            floorNumber = floorNumber,
            rawObjects = battleEnvObjects,
            allies = resolvedAllies,
            profile = profile,
            weekKey = weekKey,
        )
        val initialReinforcements = MachineMoonBaseEnemyAiEngine.resolveReinforcementStateForRoom(
            roomId = roomId,
            floorNumber = floorNumber,
            profile = profile,
            weekKey = weekKey,
        )
        val initialRoomHazard = MachineMoonBaseSecurityEngine.resolveRoomCombatHazard(
            roomId = roomId,
            floorNumber = floorNumber,
            activePuzzleEffects = resolvedPuzzleEffects,
            profile = profile,
            weekKey = weekKey,
        )

        val coordTag = if (resolvedCoordLabel.isNotBlank()) "[$resolvedCoordLabel] " else ""
        val envHint = if (initializedEnvObjects.isNotEmpty()) " • ${initializedEnvObjects.size} room mech(s) active" else ""
        val challengeHint = if (isChallengeMode) {
            " • CHALLENGE MODE (${effectiveMission.recommendedPower} PR, ${cleanChallengeMods.size} mod(s))"
        } else {
            ""
        }
        val puzzleCombatLogs = buildList {
            if (initialBossState != null) {
                add(initialBossState.lastFeedbackMessage)
            }
            if (initialRoomHazard != null && !initialRoomHazard.isDisabled) {
                add("SECTOR HAZARD DETECTED: ${initialRoomHazard.name} [${initialRoomHazard.state.label.uppercase()}]")
            }
            if (initialReinforcements.mode != ReinforcementMode.NONE && !initialReinforcements.isSystemDisabled) {
                add("REINFORCEMENT ALERT: ${initialReinforcements.playerFeedbackHint}")
            }
            if (roomId == "M1_C2") {
                if (m1c2SteamVented) {
                    add("FOUNDRY STEAM VENTED: Pressure valves equalized — zero initial heat stacks in [C2]!")
                } else {
                    add("SUPERHEATED CHAMBER [C2]: Steam valves unvented — 1 Heat Stack applied (+1 stack/turn)!")
                }
            }
            if (f2ShieldWeakenActive) {
                add("AUXILIARY RELAY OVERLOAD: Sector 2 enemy shields & defenses reduced by 30%!")
            }
            if (floorNumber == 3 && roomId != "M3_A1" && roomId != "M3_B2") {
                if (f3AmbushDisabled) {
                    add("IFF SPOOFING ACTIVE: Defense Grid targeting jammed — Marked ambush fire disabled!")
                } else if (markedAllyId != null) {
                    add("DEFENSE GRID LOCK-ON: ${resolvedAllies.first().name} is Marked for turret ambush fire!")
                }
            }
            if (m4c2HazardWeakened) {
                add("CAPACITOR OVERLOAD ACTIVE: Arena [C2] shock coil hazard weakened by 50%!")
            }
            if (isBossEncounter && bossTriggerAdvantageActive) {
                add("SECTOR TOOL OVERRIDE ADVANTAGE: Squad +15 EP & Barrier • Boss Armor Breached!")
            }
        }
        _battleState.value = BattleState(
            mode = BattleMode.GRID_DUNGEON,
            title = effectiveMission.title,
            inZordPhase = false,
            allies = resolvedAllies,
            enemies = resolvedEnemies,
            activeCombo = synergy.primaryCombo ?: GameCatalog.fallbackCombo,
            availableCombos = resolveUsableRangerCombos(resolvedAllies.map { it.id }),
            zordPassive = null,
            activeZordId = safeZordId,
            enemyZordId = effectiveMission.giantBoss?.id ?: "",
            zordTurnsRemaining = 0,
            participatingSquadIds = cleanSquadIds,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            equippedRangerVfx = profile.equippedRangerVfx,
            equippedZordAuras = profile.equippedZordAuras,
            activeArenaHazard = null,
            combatLog = phase4Init.logs + puzzleCombatLogs + listOf("${coordTag}INFILTRATION ENGAGED: ${effectiveMission.title}$challengeHint$envHint"),
            customBackdropResId = resolvedBackdropResId,
            customBackdropTintHex = resolvedBackdropTintHex,
            dungeonEnvObjects = initializedEnvObjects,
            selectedEnvObjectId = null,
            dungeonFloorNumber = floorNumber,
            dungeonRoomCoord = resolvedCoordLabel,
            dungeonRoomId = roomId,
            activePuzzleEffects = resolvedPuzzleEffects,
            m1c2HeatStacks = initialM1c2HeatStacks,
            m4c2HazardWeakened = m4c2HazardWeakened,
            f3MarkedAmbushActive = f3MarkedAmbushActive,
            f3MarkedAllyId = markedAllyId,
            f2AuxRelayShieldWeaken = f2ShieldWeakenActive,
            bossTriggerAdvantageActive = bossTriggerAdvantageActive,
            isGridDungeonChallengeMode = isChallengeMode,
            challengeModifierIds = cleanChallengeMods,
            activeBombs = resolvedBombs,
            roomObjective = resolvedObjective,
            recentEventCues = phase4Init.eventCues,
            combatSpeedMultiplier = persistedCombatSpeedMultiplier,
            machineBossState = initialBossState,
            reinforcementState = initialReinforcements,
            roomCombatHazard = initialRoomHazard,
        )
        initializeLivingEnvironmentForCurrentBattle()
    }

    fun dismissBossPhaseAlert() {
        val current = _battleState.value ?: return
        if (current.bossPhaseAlert != null) {
            _battleState.value = current.copy(bossPhaseAlert = null)
        }
    }

    fun dismissWeaknessNotification(notificationId: Long) {
        dismissedWeaknessNotificationIds.add(notificationId)
        val current = _battleState.value ?: return
        val filtered = com.example.combat.WeaknessNotificationQueue.dismiss(
            existing = current.weaknessNotifications,
            notificationId = notificationId,
        )
        if (filtered.size != current.weaknessNotifications.size) {
            _battleState.value = current.copy(weaknessNotifications = filtered)
        }
    }

    fun selectEnemyTarget(index: Int) {
        val current = _battleState.value ?: return
        if (index in current.enemies.indices && current.enemies[index].isAlive) {
            _battleState.value = current.copy(
                selectedTargetIndex = index,
                selectedEnvObjectId = null,
            )
        }
    }

    fun selectDungeonEnvObject(objectId: String?) {
        val current = _battleState.value ?: return
        if (objectId == null) {
            _battleState.value = current.copy(selectedEnvObjectId = null)
            return
        }
        val obj = current.dungeonEnvObjects.find { it.id == objectId } ?: return
        if (obj.isTargetable) {
            _battleState.value = current.copy(selectedEnvObjectId = obj.id)
        }
    }

    /**
     * Activates an environmental boss mechanic or ordered Zeo symbol step during a Machine Moon Base boss encounter.
     * Updates boss invulnerability immediately when all required phase conditions are completed.
     */
    fun triggerMachineBossMechanic(
        conditionId: String? = null,
        zeoMechanic: com.example.model.ZeoSignatureMechanic? = null,
        signatureTag: String? = null,
    ) {
        val current = _battleState.value ?: return
        val bossState = current.machineBossState ?: return
        if (!current.isPlayerTurn || current.isAnimating || current.result != null) return

        val attempt = MachineMoonBaseBossSystem.attemptBossCondition(
            state = bossState,
            conditionId = conditionId,
            zeoMechanic = zeoMechanic,
            signatureTag = signatureTag,
            turnNumber = current.turnNumber,
        )
        val activeRangerId = current.allies.getOrNull(current.activeAllyIndex)?.id.orEmpty()
        val nextThreat = if (attempt.succeeded && activeRangerId.isNotBlank()) {
            MachineMoonBaseEnemyAiEngine.recordRangerThreatAction(current.rangerThreatScores, activeRangerId, 20)
        } else {
            current.rangerThreatScores
        }
        val updatedEnemies = current.enemies.map { e ->
            if (isMachineBossUnit(e)) {
                e.copy(
                    isBossInvulnerable = attempt.updatedState.isBossInvulnerable,
                    exposedTurnsRemaining = if (attempt.openedDamagePhase) max(e.exposedTurnsRemaining, 2) else e.exposedTurnsRemaining,
                    enemyAnimCue = if (attempt.openedDamagePhase) EnemyAnimStateCue.VULNERABLE_EXPOSED else e.enemyAnimCue,
                )
            } else {
                e
            }
        }
        val nextEvents = (current.prompt3AnimEvents + Prompt3AnimEventRecord(
            hook = attempt.animHook,
            actorId = activeRangerId.ifBlank { bossState.encounterId.bossId },
            targetId = bossState.encounterId.bossId,
            detail = attempt.logMessage,
            turnNumber = current.turnNumber,
        )).takeLast(24)

        _battleState.value = current.copy(
            enemies = updatedEnemies,
            machineBossState = attempt.updatedState,
            rangerThreatScores = nextThreat,
            prompt3AnimEvents = nextEvents,
            weeklySecurityPersistKeys = current.weeklySecurityPersistKeys + attempt.persistedMondoKeys,
            combatLog = listOf(attempt.logMessage) + current.combatLog,
        )
    }

    /**
     * Player counterplay action against active Clockwork Toy Bombs / Cog Demolition Charges.
     */
    fun defuseOrRedirectBattleBomb(redirect: Boolean = true) {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.isAnimating || current.result != null) return
        val actor = current.allies.getOrNull(current.activeAllyIndex) ?: return
        val syncedInputEnemies = syncEnemiesWithBossState(current.enemies, current.machineBossState)
        val res = if (redirect) {
            MachineMoonBasePhase4Engine.redirectBombToEnemies(
                bombId = null,
                enemies = syncedInputEnemies,
                activeBombs = current.activeBombs,
                roomObjective = current.roomObjective,
                actorName = actor.name,
            )
        } else {
            MachineMoonBasePhase4Engine.defuseBomb(
                bombId = null,
                enemies = syncedInputEnemies,
                activeBombs = current.activeBombs,
                actorName = actor.name,
            )
        } ?: return

        // Respect universal boss invulnerability on HP & barrier even on bomb redirect splash!
        val safeEnemies = res.enemies.mapIndexed { idx, nextE ->
            val prevE = syncedInputEnemies.getOrNull(idx)
            if (prevE != null && isEnemyCurrentlyInvulnerable(prevE, current.machineBossState)) {
                nextE.copy(
                    hp = prevE.hp,
                    barrierShieldHp = prevE.barrierShieldHp,
                    isBossInvulnerable = true,
                )
            } else {
                nextE
            }
        }
        var nextBossState = current.machineBossState
        val extraLogs = mutableListOf(res.logMessage)
        if (nextBossState != null && nextBossState.encounterId == MachineBossEncounterId.SPROCKET) {
            battleSprocketBombRedirected = true
            val attempt = MachineMoonBaseBossSystem.attemptBossCondition(
                state = nextBossState,
                signatureTag = "TOY_BOMB",
                turnNumber = current.turnNumber,
            )
            nextBossState = attempt.updatedState
            extraLogs += attempt.logMessage
        }
        val finalEnemies = syncEnemiesWithBossState(safeEnemies, nextBossState)

        _battleState.value = current.copy(
            enemies = finalEnemies,
            activeBombs = res.activeBombs,
            roomObjective = res.roomObjective ?: current.roomObjective,
            machineBossState = nextBossState,
            rangerThreatScores = MachineMoonBaseEnemyAiEngine.recordRangerThreatAction(current.rangerThreatScores, actor.id, 18),
            combatLog = extraLogs.reversed() + current.combatLog,
        )
    }

    fun selectAllyTarget(index: Int) {
        val current = _battleState.value ?: return
        if (index in current.allies.indices && current.allies[index].isAlive) {
            _battleState.value = current.copy(selectedAllyTargetIndex = index)
        }
    }

    fun selectMovePreview(moveIndex: Int) {
        val current = _battleState.value ?: return
        _battleState.value = current.copy(selectedMoveIndex = moveIndex.coerceIn(0, 4))
    }

    private var persistedCombatSpeedMultiplier: Int = 1

    fun toggleAutoBattle() {
        val current = _battleState.value ?: return
        _battleState.value = current.copy(autoBattle = !current.autoBattle)
    }

    fun cycleCombatSpeed() {
        val current = _battleState.value
        val currentMult = current?.combatSpeedMultiplier ?: persistedCombatSpeedMultiplier
        val nextMult = when (currentMult) {
            1 -> 2
            2 -> 3
            else -> 1
        }
        setCombatSpeedMultiplier(nextMult)
    }

    fun setCombatSpeedMultiplier(multiplier: Int) {
        val clamped = multiplier.coerceIn(1, 3)
        persistedCombatSpeedMultiplier = clamped
        val current = _battleState.value ?: return
        _battleState.value = current.copy(combatSpeedMultiplier = clamped)
    }

    private suspend fun combatDelay(baseMs: Long) {
        val mult = (_battleState.value?.combatSpeedMultiplier ?: persistedCombatSpeedMultiplier).coerceIn(1, 3)
        val scaledMs = com.example.combat.CombatPacing.scaleDelayMs(baseMs, mult, minMs = 110L)
        kotlinx.coroutines.delay(scaledMs)
    }

    private fun initializeLivingEnvironmentForCurrentBattle() {
        val current = _battleState.value ?: return
        val env = com.example.combat.battlefield.BattlefieldEnvironmentRegistry.resolveForBattleState(current)
        val runtime = com.example.combat.battlefield.living.LivingEnvironmentProfileRegistry.createInitialRuntimeState(env.id)
        _battleState.value = current.copy(livingEnvState = runtime)
    }

    /**
     * Executes a contextual Ranger interaction with an eligible Living Environment Object.
     * Strictly honors actor rules, EP cost, cooldowns, max uses, turn order, and PixelVfxEngine cues.
     */
    fun interactWithLivingEnvObject(objectId: String) {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null || state.inZordPhase) return
        val living = state.livingEnvState ?: return
        val activeIdx = state.activeAllyIndex.takeIf { it in state.allies.indices && state.allies[it].isAlive }
            ?: state.allies.indexOfFirst { it.isAlive }.takeIf { it >= 0 }
            ?: return
        val activeRanger = state.allies[activeIdx]

        val resolved = com.example.combat.battlefield.living.EnvInteractionResolver.resolveInteraction(
            runtimeState = living,
            objectId = objectId,
            actorSide = com.example.combat.battlefield.living.EnvActorSide.RANGER,
            actorName = activeRanger.name,
            actorEp = activeRanger.ep,
            trigger = com.example.combat.battlefield.living.EnvInteractionTrigger.COMBAT_ACTION,
            isEnemyAiRequest = false,
            allies = state.allies,
            enemies = state.enemies,
        )
        if (!resolved.executed) return

        val finalAllies = resolved.updatedAllies.mapIndexed { idx, unit ->
            if (idx == activeIdx) {
                unit.copy(ep = (unit.ep + resolved.actorEpDelta).coerceIn(0, unit.maxEp))
            } else {
                unit
            }
        }
        val updatedState = state.copy(
            allies = finalAllies,
            enemies = resolved.updatedEnemies,
            livingEnvState = resolved.updatedRuntime,
            isAnimating = resolved.consumesTurn,
            combatLog = listOf(resolved.logMessage) + state.combatLog,
        )
        _battleState.value = updatedState
        if (resolved.consumesTurn) {
            viewModelScope.launch {
                combatDelay(520L)
                val latest = _battleState.value ?: return@launch
                if (latest.result == null) {
                    _battleState.value = latest.copy(isAnimating = false)
                    advanceAfterPlayerAction()
                }
            }
        }
    }

    /**
     * Scripted encounter hook for advancing authorized environmental destruction states
     * (never invoked automatically by ordinary attacks).
     */
    fun triggerScriptedEnvironmentEvent(objectId: String, scriptedEventId: String, steps: Int = 1): Boolean {
        val state = _battleState.value ?: return false
        val living = state.livingEnvState ?: return false
        val res = com.example.combat.battlefield.living.ScriptedDestructionResolver.attemptDestruction(
            runtimeState = living,
            objectId = objectId,
            source = com.example.combat.battlefield.living.DestructionTriggerSource.SCRIPTED_ENCOUNTER_EVENT,
            attackOrEventId = scriptedEventId,
            stepsToAdvance = steps,
        )
        if (res !is com.example.combat.battlefield.living.DestructionAttemptResult.Transitioned) return false
        _battleState.value = state.copy(
            livingEnvState = res.updatedState,
            combatLog = listOf(res.logMessage) + state.combatLog,
        )
        return true
    }

    fun exitBattle() {
        _battleState.value = null
        activeBattleConfig = null
        activeOwnedZord = null
        activeOwnedZords = emptyList()
        activeOwnedRangers = emptyList()
        activeProfileSnapshot = null
        activeDeployedZordDef = null
    }

    /**
     * Triggered when the header turn countdown expires on a player's turn.
     * Automatically executes the 0-EP default Slot-0 Move so combat never stalls.
     */
    fun performTimeoutDefaultAction(): Boolean {
        val state = _battleState.value ?: return false
        if (!state.isPlayerTurn || state.isAnimating || state.result != null) return false
        if (state.inZordPhase) {
            val activeZord = state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
                ?: state.allies.firstOrNull { it.isAlive }
            val zordName = activeZord?.name ?: "Megazord"
            _battleState.value = state.copy(
                combatLog = listOf("TIME EXPIRED! $zordName executes default Physical Strike!") + state.combatLog,
            )
            performZordAttack(ZordAttackType.PHYSICAL_STRIKE)
        } else {
            val activeName = state.allies.getOrNull(state.activeAllyIndex)?.name ?: "Ranger"
            _battleState.value = state.copy(
                combatLog = listOf("TIME EXPIRED! $activeName executes default Basic Move!") + state.combatLog,
            )
            performRangerMove(0)
        }
        return true
    }

    /**
     * Executes one of the active Ranger's 4 tactical grid moves (slots 0..3), applying
     * shard star-rank unlock checks, move-rank multipliers, 6v6 MoveRange targeting,
     * multi-hit damage splitting, and status effects (including Sleep wake-on-hit & Poison).
     */
    fun performRangerMove(moveIndex: Int) {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null || state.inZordPhase) return
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        val def = GameCatalog.getRanger(attacker.id) ?: return
        val moves = attacker.moves.ifEmpty { def.moves }
        val move = moves.getOrNull(moveIndex) ?: return
        if (attacker.unlockedStars < move.unlockStars) return
        if (attacker.ep < move.epCost) return
        // Combat Lockdown blocks Grid Power attacks (slot 2) until cleansed or expired
        if (move.isGridPower && attacker.statuses.any { it.type == StatusEffectType.COMBAT_LOCKDOWN }) {
            _battleState.value = state.copy(
                combatLog = listOf("${attacker.name}'s Grid Power is locked by Combat Lockdown!") + state.combatLog,
            )
            return
        }

        val moveRank = attacker.moveRanks[moveIndex] ?: 1
        val effectiveMultiplier = move.multiplier * MoveProgressionCatalog.rankMultiplier(moveRank)
        val mappedCategory = when {
            move.isGridPower -> AttackCategory.SPECIAL
            moveIndex == 0 -> AttackCategory.PHYSICAL
            else -> AttackCategory.MELEE
        }
        battleTotalPlayerActions += 1
        if (move.isSupport || move.isGridPower || move.epCost > 0 || move.statusEffect != null || move.teamBuffStatus != null) {
            battleTacticalActionsUsed += 1
        }
        if (move.isSupport) {
            battleSupportMovesUsed += 1
            battleConsecutiveHealOrGuardTurns += 1
            battleZeroDamageTurns += 1
        } else {
            battleConsecutiveHealOrGuardTurns = 0
        }
        if (!move.isSupport && !move.isGridPower && move.epCost == 0 && attacker.lastBasicMoveSlot == moveIndex && attacker.consecutiveBasicUses >= 1) {
            battleRepetitiveBasicTurns += 1
        }
        if (move.isGridPower || (moveIndex >= 2 && move.epCost >= 30)) {
            battleSpecialAttacksUsed += 1
        }

        viewModelScope.launch {
            val isOffensiveAction = !move.isSupport || move.supportKind == SupportKind.ENEMY_DEBUFF
            val targetedEnv = if (isOffensiveAction && state.selectedEnvObjectId != null) {
                state.dungeonEnvObjects.find { it.id == state.selectedEnvObjectId && it.isTargetable }
            } else {
                null
            }
            if (targetedEnv != null) {
                val envDamage = max(75, (attacker.atk * effectiveMultiplier).roundToInt())
                resolveDungeonEnvObjectInteraction(
                    state = state,
                    attacker = attacker,
                    targetObj = targetedEnv,
                    actionName = move.name,
                    epCost = move.epCost,
                    epGain = move.epGain,
                    rawDamage = envDamage,
                    moveIndex = moveIndex,
                    weaponAbilityCooldown = null,
                    consumeUltimate = false,
                )
                return@launch
            }

            val enemies = state.enemies.toMutableList()
            val allies = state.allies.toMutableList()

            // Dedicated 3-Layer Support Move execution:
            // Layer 1: Universal base support (targets ANY valid ally or enemy)
            // Layer 2: Priority Archetype enhancement (additive)
            // Layer 3: Rank-unlocked Team-Alignment Affix bonuses (additive)
            if (move.isSupport) {
                val rankNote = if (moveRank > 1) " [R$moveRank]" else ""
                val archLayer = ArchetypeMatchupEngine.evaluateSupportArchetypeLayer(
                    casterProfile = attacker.archetypeProfile,
                    supportKind = move.supportKind ?: SupportKind.ALLY_BUFF,
                )
                if (move.supportKind == SupportKind.ALLY_BUFF || move.range.isAllyTargeting) {
                    val targetAllyIndices = if (move.range == MoveRange.ALLY_ALL) {
                        allies.indices.filter { allies[it].isAlive }
                    } else {
                        val chosen = state.selectedAllyTargetIndex
                            .takeIf { it in allies.indices && allies[it].isAlive }
                            ?: state.activeAllyIndex
                        listOf(chosen)
                    }
                    if (targetAllyIndices.isEmpty()) return@launch

                    var totalHealed = 0
                    var alignedTriggerCount = 0
                    targetAllyIndices.forEach { aIdx ->
                        val ally = allies[aIdx]
                        val allySeasons = GameCatalog.getRanger(ally.id)?.allSeasons
                            ?: listOfNotNull(ally.season)
                        val bonus = SupportAffixEngine.evaluateSupportBonus(
                            move = move,
                            moveRank = moveRank,
                            casterSeasons = def.allSeasons,
                            targetSeasons = allySeasons,
                        )
                        if (bonus.isTeamAligned && bonus.triggeredAffixes.isNotEmpty()) {
                            alignedTriggerCount += 1
                        }
                        val healMod = effectiveRangerHealMultiplier(ally, state)
                        val healPct = (move.healTeamPercent * bonus.totalPotencyMultiplier) + bonus.extraHealPct
                        val healAmt = (ally.maxHp * healPct * healMod).roundToInt().coerceAtLeast(0)
                        totalHealed += healAmt
                        var nextStatuses = ally.statuses
                        val duration = (move.statusDuration + bonus.extraDurationTurns).coerceAtLeast(1)
                        if (move.statusEffect != null) {
                            nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, move.statusEffect, duration)
                            battleStatusAppliedCount += 1
                        }
                        if (bonus.extraShield) {
                            nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, StatusEffectType.SHIELD, 2)
                            battleStatusAppliedCount += 1
                        }
                        val epDeltaRaw = bonus.extraEpGain + archLayer.bonusEpTransfer.coerceAtLeast(0)
                        val epDelta = if (ally.statuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }) {
                            (epDeltaRaw * 0.55f).roundToInt()
                        } else epDeltaRaw
                        val addedBarrier = if (archLayer.bonusShieldPercent > 0f) {
                            (ally.maxHp * archLayer.bonusShieldPercent).roundToInt()
                        } else 0
                        allies[aIdx] = ally.copy(
                            hp = min(ally.maxHp, ally.hp + healAmt),
                            ep = (ally.ep + epDelta).coerceIn(0, ally.maxEp),
                            statuses = nextStatuses,
                            barrierShieldHp = (ally.barrierShieldHp + addedBarrier).coerceAtMost((ally.maxHp * 0.35f).roundToInt()),
                            accuracyBuffPct = (ally.accuracyBuffPct + archLayer.accuracyDeltaPct).coerceIn(-20, 25),
                            evasionBuffPct = (ally.evasionBuffPct + archLayer.evasionDeltaPct).coerceIn(-20, 25),
                            critTempBonusPct = (ally.critTempBonusPct + archLayer.critBonusPct).coerceIn(0, 25),
                        )
                    }
                    val updatedCaster = allies[state.activeAllyIndex]
                    val casterEpGain = if (updatedCaster.statuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }) {
                        (move.epGain * 0.55f).roundToInt()
                    } else move.epGain
                    val activatesPhantomCloak = updatedCaster.id == "ranger_phantom" &&
                        (move.id == "ranger_phantom_m4" || move.name.contains("Stealth", ignoreCase = true))
                    allies[state.activeAllyIndex] = addModeChangeCharge(
                        updatedCaster.copy(
                            ep = (updatedCaster.ep - move.epCost + casterEpGain).coerceIn(0, updatedCaster.maxEp),
                            suitFormId = if (activatesPhantomCloak) "suit_phantom_invisible" else updatedCaster.suitFormId,
                            phantomCloakTurns = if (activatesPhantomCloak) max(updatedCaster.phantomCloakTurns, 2) else updatedCaster.phantomCloakTurns,
                        ),
                        com.example.model.RangerModeChangeCatalog.CHARGE_ON_GRID_POWER,
                    )
                    val affixTag = if (alignedTriggerCount > 0) " • ${def.season.badgeCode} Team Affix x$alignedTriggerCount!" else ""
                    val healTag = if (totalHealed > 0) " (+$totalHealed HP)" else ""
                    _battleState.value = state.copy(
                        allies = allies,
                        selectedMoveIndex = moveIndex,
                        comboGauge = min(100, state.comboGauge + 28),
                        zordGauge = min(100, state.zordGauge + 24),
                        isAnimating = true,
                        lastAttackCategory = AttackCategory.SPECIAL,
                        combatLog = listOf("SUPPORT BUFF! ${attacker.name} cast ${move.name}$rankNote$healTag • ${archLayer.badgeTitle}$affixTag") + state.combatLog,
                        activeVfx = CombatVfxState(
                            id = ++vfxCounter,
                            kind = VfxKind.SPECIAL,
                            attackerId = attacker.id,
                            targetIds = targetAllyIndices.map { allies[it].id },
                            primaryColor = attacker.primaryColor,
                            secondaryColor = attacker.accentColor,
                            bannerTitle = "SUPPORT: ${move.name}!",
                            animationResourceName = "vfx_${def.id}_special_burst",
                            abilityName = move.name,
                            abilityEffectType = if (totalHealed > 0) AbilityEffectType.HEAL else AbilityEffectType.SHIELD,
                            damageNumbers = emptyMap(),
                            hitCount = 1,
                            archetype = attacker.archetypeProfile.primary,
                            statusEffectsApplied = listOfNotNull(move.teamBuffStatus, move.statusEffect).distinct(),
                        ),
                    )
                    combatDelay(1120L)
                    advanceAfterPlayerAction()
                    return@launch
                } else {
                    // Support Enemy Debuff — targets ANY valid enemy; Layer 2 Archetype + Layer 3 Team Affix stack additively!
                    val enemySlotInfos = enemies.mapIndexed { idx, unit ->
                        GridUnitSlotInfo(index = idx, gridSlot = unit.gridSlot, isAlive = unit.isAlive)
                    }
                    val targets = TacticalGridEngine.affectedTargetIndices(
                        range = move.range,
                        selectedIndex = state.selectedTargetIndex,
                        enemies = enemySlotInfos,
                    )
                    if (targets.isEmpty()) return@launch

                    val dmgMap = mutableMapOf<String, Int>()
                    val perHitMap = mutableMapOf<String, List<Int>>()
                    var alignedHits = 0
                    var bonusCasterEp = 0
                    var lastMatchup: MatchupResolution? = null
                    var workingBossState = state.machineBossState
                    val bossGuardLogs = mutableListOf<String>()
                    val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()

                    targets.forEach { eIdx ->
                        val e = enemies[eIdx]
                        val enemySeason = e.season ?: SupportAffixEngine.inferEnemySeason(e.id, e.name)
                        val bonus = SupportAffixEngine.evaluateSupportBonus(
                            move = move,
                            moveRank = moveRank,
                            casterSeasons = def.allSeasons,
                            targetSeasons = listOfNotNull(enemySeason),
                        )
                        val matchup = evaluateUnitMatchup(attacker, e)
                        lastMatchup = matchup
                        if (bonus.isTeamAligned && bonus.triggeredAffixes.isNotEmpty()) {
                            alignedHits += 1
                            bonusCasterEp = max(bonusCasterEp, bonus.extraEpGain)
                        }
                        val disruptDmg = calculateDamage(
                            attacker = attacker,
                            target = e,
                            skillMultiplier = move.multiplier,
                            isCrit = false,
                            minimumDamage = 26,
                            damageCategory = DamageCategory.SPECIAL_GRID,
                            additiveExtraDamageDelta = (bonus.totalPotencyMultiplier - 1f),
                        )
                        val guardedOutcome = applyEnemyDamageWithBossGuard(
                            enemy = e,
                            rawIncomingDmg = disruptDmg,
                            bossState = workingBossState,
                            allies = allies,
                            turnNumber = state.turnNumber,
                        )
                        workingBossState = guardedOutcome.updatedBossState
                        bossGuardLogs += guardedOutcome.logs
                        bossGuardEvents += guardedOutcome.animEvents
                        dmgMap[e.id] = guardedOutcome.effectiveDamage
                        perHitMap[e.id] = listOf(guardedOutcome.effectiveDamage)

                        var nextStatuses = if (guardedOutcome.wasBlockedByInvulnerability) {
                            e.statuses
                        } else {
                            StatusEffectEngine.wakeFromDamage(e.statuses)
                        }
                        val duration = (move.statusDuration + bonus.extraDurationTurns).coerceAtLeast(1)
                        if (move.statusEffect != null) {
                            val enemyProfile = CombatCodexCatalog.profileForEnemy(e.id, e.name)
                            val eff = CombatCodexCatalog.statusEffectivenessMultiplier(enemyProfile, move.statusEffect, state.storyDifficulty)
                            nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, move.statusEffect, duration, eff)
                            battleStatusAppliedCount += 1
                        }
                        if (archLayer.bonusArmorBreak) {
                            nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, StatusEffectType.ARMOR_BREAK, 2)
                            battleStatusAppliedCount += 1
                        }
                        val epDrain = if (guardedOutcome.wasBlockedByInvulnerability) 0 else (-archLayer.bonusEpTransfer).coerceAtLeast(0)
                        enemies[eIdx] = guardedOutcome.updatedEnemy.copy(
                            ep = max(0, e.ep - epDrain),
                            statuses = nextStatuses,
                            accuracyBuffPct = (e.accuracyBuffPct + archLayer.accuracyDeltaPct).coerceIn(-20, 25),
                            evasionBuffPct = (e.evasionBuffPct + archLayer.evasionDeltaPct).coerceIn(-20, 25),
                        )
                    }
                    val debuffEpGain = if (attacker.statuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }) {
                        ((move.epGain + bonusCasterEp) * 0.55f).roundToInt()
                    } else move.epGain + bonusCasterEp
                    allies[state.activeAllyIndex] = addModeChangeCharge(
                        attacker.copy(
                            ep = (attacker.ep - move.epCost + debuffEpGain).coerceIn(0, attacker.maxEp),
                        ),
                        com.example.model.RangerModeChangeCatalog.CHARGE_ON_GRID_POWER,
                    )
                    val affixTag = if (alignedHits > 0) " • ${def.season.badgeCode} Counter-Affix x$alignedHits!" else ""
                    _battleState.value = state.copy(
                        allies = allies,
                        enemies = enemies,
                        machineBossState = workingBossState,
                        prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                        selectedMoveIndex = moveIndex,
                        comboGauge = min(100, state.comboGauge + 28),
                        zordGauge = min(100, state.zordGauge + 24),
                        isAnimating = true,
                        lastAttackCategory = AttackCategory.SPECIAL,
                        lastMatchup = lastMatchup,
                        combatLog = bossGuardLogs.reversed() +
                            listOf("SUPPORT DEBUFF! ${attacker.name} cast ${move.name}$rankNote (${dmgMap.values.sum()} DMG) • ${archLayer.badgeTitle}$affixTag") +
                            state.combatLog,
                        activeVfx = CombatVfxState(
                            id = ++vfxCounter,
                            kind = VfxKind.SPECIAL,
                            attackerId = attacker.id,
                            targetIds = targets.map { enemies[it].id },
                            primaryColor = attacker.primaryColor,
                            secondaryColor = attacker.accentColor,
                            bannerTitle = "SUPPORT: ${move.name}!",
                            animationResourceName = "vfx_${def.id}_special_burst",
                            abilityName = move.name,
                            abilityEffectType = AbilityEffectType.ARMOR_BREAK,
                            damageNumbers = dmgMap,
                            hitCount = 1,
                            perHitDamages = perHitMap,
                            archetype = attacker.archetypeProfile.primary,
                            statusEffectsApplied = listOfNotNull(move.statusEffect),
                        ),
                    )
                    combatDelay(1120L)
                    advanceAfterPlayerAction()
                    return@launch
                }
            }

            val enemySlotInfos = enemies.mapIndexed { idx, unit ->
                GridUnitSlotInfo(index = idx, gridSlot = unit.gridSlot, isAlive = unit.isAlive)
            }
            val targets = TacticalGridEngine.affectedTargetIndices(
                range = move.range,
                selectedIndex = state.selectedTargetIndex,
                enemies = enemySlotInfos,
            )
            if (targets.isEmpty()) return@launch

            val dmgMap = mutableMapOf<String, Int>()
            val perHitMap = mutableMapOf<String, List<Int>>()
            val evadedIds = mutableSetOf<String>()
            var critHit = false
            var primaryMatchup: MatchupResolution? = null
            var landedAnyStatus = false
            val discoveredNotifications = mutableListOf<WeaknessDiscoveryNotification>()

            val effectiveAttacker = if (move.armorIgnorePct > 0f) {
                attacker.copy(armorPiercePct = (attacker.armorPiercePct + move.armorIgnorePct).coerceAtMost(0.65f))
            } else attacker

            var workingBossState = state.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()
            var blockedByInvulnTargets = 0

            targets.forEach { eIdx ->
                val e = enemies[eIdx]
                val matchup = evaluateUnitMatchup(effectiveAttacker, e)
                if (primaryMatchup == null) primaryMatchup = matchup
                val didHit = rollAttackHit(effectiveAttacker, e, matchup)
                if (!didHit) {
                    evadedIds += e.id
                    dmgMap[e.id] = 0
                    perHitMap[e.id] = listOf(0)
                    return@forEach
                }
                val morphCritPenalty = if (attacker.statuses.any { it.type == StatusEffectType.MORPH_DISRUPTION }) 10 else 0
                val critChance = (22 + attacker.critBonusPct + attacker.critTempBonusPct + move.critBonusPct + matchup.critChanceDeltaPct - morphCritPenalty).coerceIn(5, 80)
                val isCrit = (0..99).random() < critChance
                if (isCrit) critHit = true
                val moveDamageCategory = DamageFormulaEngine.categoryForRangerMove(move)
                val totalTargetDmg = calculateDamage(
                    attacker = effectiveAttacker,
                    target = e,
                    skillMultiplier = move.multiplier,
                    isCrit = isCrit,
                    critMultiplier = 1.40f,
                    minimumDamage = 28,
                    damageCategory = moveDamageCategory,
                    additiveExtraDamageDelta = (MoveProgressionCatalog.rankMultiplier(moveRank) - 1f),
                )
                val hits = TacticalGridEngine.splitMultiHitDamage(totalTargetDmg, move.hitCount)
                val resolvedDmg = hits.sum()
                val guardedOutcome = applyEnemyDamageWithBossGuard(
                    enemy = e,
                    rawIncomingDmg = resolvedDmg,
                    bossState = workingBossState,
                    allies = allies,
                    turnNumber = state.turnNumber,
                )
                workingBossState = guardedOutcome.updatedBossState
                bossGuardLogs += guardedOutcome.logs
                bossGuardEvents += guardedOutcome.animEvents
                if (guardedOutcome.wasBlockedByInvulnerability) {
                    blockedByInvulnTargets += 1
                    dmgMap[e.id] = 0
                    perHitMap[e.id] = List(move.hitCount.coerceAtLeast(1)) { 0 }
                    enemies[eIdx] = guardedOutcome.updatedEnemy
                    return@forEach
                }

                val effectiveDmg = guardedOutcome.effectiveDamage
                dmgMap[e.id] = effectiveDmg
                perHitMap[e.id] = if (effectiveDmg == resolvedDmg) {
                    hits
                } else {
                    TacticalGridEngine.splitMultiHitDamage(effectiveDmg, move.hitCount)
                }

                // Damage wakes sleeping targets before applying any fresh status from this move
                var newStatuses = StatusEffectEngine.wakeFromDamage(guardedOutcome.updatedEnemy.statuses)
                if (move.statusEffect != null && !move.statusEffect.isBeneficial) {
                    if (rollStatusInflict(matchup)) {
                        val enemyCodexProfile = CombatCodexCatalog.profileForEnemy(e.id, e.name)
                        val effectiveness = CombatCodexCatalog.statusEffectivenessMultiplier(
                            profile = enemyCodexProfile,
                            status = move.statusEffect,
                            difficulty = state.storyDifficulty,
                        )
                        newStatuses = StatusEffectEngine.applyStatus(
                            existing = newStatuses,
                            type = move.statusEffect,
                            duration = move.statusDuration,
                            effectiveness = effectiveness,
                        )
                        battleStatusAppliedCount += 1
                        landedAnyStatus = true

                        if (move.statusEffect in enemyCodexProfile.hiddenWeaknesses) {
                            val isNew = recordEnemyCodexEvent(
                                enemyKey = enemyCodexProfile.enemyKey,
                                weakness = move.statusEffect,
                            )
                            if (isNew) {
                                discoveredNotifications += buildWeaknessNotification(
                                    enemyKey = enemyCodexProfile.enemyKey,
                                    enemyName = enemyCodexProfile.displayName,
                                    weakness = move.statusEffect,
                                )
                            }
                        }
                    }
                }
                val afterDmg = guardedOutcome.updatedEnemy.copy(
                    ep = (guardedOutcome.updatedEnemy.ep - move.enemyEpDrain).coerceAtLeast(0),
                    statuses = newStatuses,
                )
                if (e.isAlive && !afterDmg.isAlive) {
                    val key = e.codexKey.ifBlank { CombatCodexCatalog.normalizeCodexKey(e.id, e.name) }
                    recordEnemyCodexEvent(key, defeatInc = 1, behaviorVerified = true)
                }
                enemies[eIdx] = afterDmg
            }

            val totalDmg = dmgMap.values.sum()
            val casterHealMod = effectiveRangerHealMultiplier(attacker, state)
            val lifestealHeal = if (attacker.lifestealPct > 0f && totalDmg > 0) {
                (totalDmg * attacker.lifestealPct * casterHealMod).roundToInt()
            } else 0
            val postSpecialHeal = if (move.isGridPower && attacker.postSpecialHealPct > 0f && totalDmg > 0) {
                (attacker.maxHp * attacker.postSpecialHealPct * casterHealMod).roundToInt()
            } else 0
            val hasEnergyDisrupt = attacker.statuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }
            val actualEpGain = if (hasEnergyDisrupt) (move.epGain * 0.55f).roundToInt() else move.epGain
            val updatedEp = (attacker.ep - move.epCost + actualEpGain).coerceIn(0, attacker.maxEp)
            var attackerStatuses = attacker.statuses
            if (move.statusEffect != null && move.statusEffect.isBeneficial) {
                val blockedShield = move.statusEffect == StatusEffectType.SHIELD &&
                    attacker.statuses.any { it.type == StatusEffectType.GRID_SUPPRESSION }
                if (!blockedShield) {
                    attackerStatuses = StatusEffectEngine.applyStatus(attackerStatuses, move.statusEffect, move.statusDuration)
                }
            }

            // Ultimate Energy contribution-weighted gain with anti-farming basic-repeat decay
            val isBasicMove = !move.isGridPower && move.epCost == 0
            val nextConsecutiveBasics = if (isBasicMove && attacker.lastBasicMoveSlot == moveIndex) {
                attacker.consecutiveBasicUses + 1
            } else if (isBasicMove) {
                1
            } else {
                0
            }
            val hasGridSuppression = attacker.statuses.any { it.type == StatusEffectType.GRID_SUPPRESSION }
            val ultGain = UltimateEnergyEngine.gainFromCoreMove(
                move = move,
                archetype = attacker.archetypeProfile.primary,
                totalDamageDealt = totalDmg,
                effectiveHealOrBarrierAmount = if (move.healTeamPercent > 0f || move.teamBarrierPercent > 0f) {
                    (attacker.maxHp * (move.healTeamPercent + move.teamBarrierPercent)).roundToInt()
                } else 0,
                statusAppliedCount = if (landedAnyStatus) 1 else 0,
                exploitedWeakness = discoveredNotifications.isNotEmpty(),
                consecutiveSameBasicUses = (nextConsecutiveBasics - 1).coerceAtLeast(0),
                isGridSuppressed = hasGridSuppression,
            )

            val coreChargeDelta = if (move.isGridPower) {
                com.example.model.RangerModeChangeCatalog.CHARGE_ON_GRID_POWER
            } else {
                com.example.model.RangerModeChangeCatalog.CHARGE_ON_CORE_MOVE
            }
            val activatesPhantomCloak = attacker.id == "ranger_phantom" &&
                (move.id == "ranger_phantom_m1" || move.name.contains("Optical Cloak", ignoreCase = true))
            val finalAttackerStatuses = if (activatesPhantomCloak) {
                val withEvade = StatusEffectEngine.applyStatus(attackerStatuses, StatusEffectType.EVASION_UP, 2)
                StatusEffectEngine.applyStatus(withEvade, StatusEffectType.ATK_UP, 2)
            } else {
                attackerStatuses
            }
            allies[state.activeAllyIndex] = addModeChangeCharge(
                attacker.copy(
                    hp = min(attacker.maxHp, attacker.hp + lifestealHeal + postSpecialHeal),
                    ep = updatedEp,
                    statuses = finalAttackerStatuses,
                    suitFormId = if (activatesPhantomCloak) "suit_phantom_invisible" else attacker.suitFormId,
                    phantomCloakTurns = if (activatesPhantomCloak) max(attacker.phantomCloakTurns, 2) else attacker.phantomCloakTurns,
                    ultimateEnergy = (attacker.ultimateEnergy + ultGain).coerceAtMost(UltimateEnergyEngine.MAX_ULT_ENERGY),
                    lastBasicMoveSlot = if (isBasicMove) moveIndex else null,
                    consecutiveBasicUses = nextConsecutiveBasics,
                ),
                coreChargeDelta,
            )

            // Apply Grid Power / Move team benefits (heals, barriers, buffs, EP, debuff cleanse)
            if (move.healTeamPercent > 0f || move.teamBuffStatus != null || move.teamBarrierPercent > 0f ||
                move.teamEpBonus > 0 || move.cleanseTeamDebuffs
            ) {
                allies.indices.forEach { aIdx ->
                    val a = allies[aIdx]
                    if (a.isAlive) {
                        val healMod = effectiveRangerHealMultiplier(a, state)
                        val heal = (a.maxHp * move.healTeamPercent * healMod).roundToInt()
                        var nextAStatuses = a.statuses
                        if (move.cleanseTeamDebuffs) {
                            nextAStatuses = nextAStatuses.filterNot { it.type.isHarmful }
                        }
                        if (move.teamBuffStatus != null) {
                            val blockedShield = move.teamBuffStatus == StatusEffectType.SHIELD &&
                                nextAStatuses.any { it.type == StatusEffectType.GRID_SUPPRESSION }
                            if (!blockedShield) {
                                nextAStatuses = StatusEffectEngine.applyStatus(nextAStatuses, move.teamBuffStatus, move.teamBuffDuration)
                            }
                        }
                        val barrierAdd = if (move.teamBarrierPercent > 0f &&
                            nextAStatuses.none { it.type == StatusEffectType.GRID_SUPPRESSION }
                        ) {
                            (a.maxHp * move.teamBarrierPercent).roundToInt()
                        } else 0
                        val teamEpDelta = if (nextAStatuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }) {
                            (move.teamEpBonus * 0.55f).roundToInt()
                        } else move.teamEpBonus
                        allies[aIdx] = a.copy(
                            hp = min(a.maxHp, a.hp + heal),
                            ep = (a.ep + teamEpDelta).coerceIn(0, a.maxEp),
                            barrierShieldHp = (a.barrierShieldHp + barrierAdd).coerceAtMost((a.maxHp * 0.40f).roundToInt()),
                            statuses = nextAStatuses,
                        )
                    }
                }
            }

            // Record action in battle-local Enemy AI Adaptation tracker
            inBattleAdaptation = inBattleAdaptation.recordPlayerAction(
                moveKey = "${attacker.id}_slot$moveIndex",
                isGridPower = move.isGridPower,
                isSupportOrHeal = move.isSupport || move.healTeamPercent > 0f,
                appliedStatus = landedAnyStatus,
                isUltimate = false,
            )

            val vfxKind = when {
                move.isGridPower -> VfxKind.GRID_POWER
                move.style == MoveStyle.MELEE -> VfxKind.MELEE
                else -> VfxKind.PHYSICAL
            }
            val newCombo = min(
                100,
                state.comboGauge + when {
                    move.isGridPower -> 34
                    moveIndex == 1 -> 26
                    else -> 20
                },
            )
            val newZord = min(100, state.zordGauge + 22)
            val animRes = when {
                move.isGridPower -> "vfx_${def.id}_grid_power"
                move.style == MoveStyle.MELEE -> "vfx_${def.id}_melee_slash"
                else -> "vfx_${def.id}_physical_strike"
            }
            val effectType = when (move.statusEffect) {
                StatusEffectType.BURN, StatusEffectType.CORRUPTION -> AbilityEffectType.BURN
                StatusEffectType.STUN, StatusEffectType.COMBAT_LOCKDOWN -> AbilityEffectType.STUN
                StatusEffectType.ARMOR_BREAK, StatusEffectType.WEAKEN, StatusEffectType.ACCURACY_DOWN,
                StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.GRID_SUPPRESSION,
                StatusEffectType.MORPH_DISRUPTION, StatusEffectType.ENERGY_DRAIN -> AbilityEffectType.ARMOR_BREAK
                StatusEffectType.SHIELD, StatusEffectType.ATK_UP, StatusEffectType.DEF_UP,
                StatusEffectType.EVASION_UP -> AbilityEffectType.SHIELD
                StatusEffectType.SLEEP -> AbilityEffectType.SLEEP
                StatusEffectType.POISON -> AbilityEffectType.POISON
                null -> if (move.healTeamPercent > 0f) AbilityEffectType.HEAL else AbilityEffectType.DAMAGE
            }
            val hitNote = if (move.hitCount > 1) " (${move.hitCount}x HIT)" else ""
            val rankNote = if (moveRank > 1) " [R$moveRank]" else ""
            val gridTag = if (move.isGridPower) " [GRID POWER]" else ""
            val matchupTag = primaryMatchup?.takeIf { it.verdict != MatchupVerdict.NEUTRAL }?.let {
                " [${it.verdict.compactSymbol} ${it.verdict.badgeText}]"
            }.orEmpty()
            val logMessage = when {
                evadedIds.size == targets.size ->
                    "${attacker.name}'s ${move.name}$gridTag$rankNote was EVADED!$matchupTag"
                blockedByInvulnTargets == targets.size && totalDmg == 0 ->
                    "${attacker.name}'s ${move.name}$gridTag$rankNote was BLOCKED by INVULNERABILITY (0 DMG)!$matchupTag"
                else ->
                    "${attacker.name} used ${move.name}$gridTag$rankNote$hitNote for $totalDmg DMG!$matchupTag"
            }

            _battleState.value = state.copy(
                allies = allies,
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                selectedMoveIndex = moveIndex,
                comboGauge = newCombo,
                zordGauge = newZord,
                isAnimating = true,
                lastAttackCategory = mappedCategory,
                lastMatchup = primaryMatchup,
                weaknessNotifications = enqueueWeaknessNotifications(state.weaknessNotifications, discoveredNotifications),
                combatLog = bossGuardLogs.reversed() + listOf(logMessage) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = vfxKind,
                    gridPowerStyle = move.gridPowerVfxStyle,
                    attackerId = attacker.id,
                    targetIds = targets.map { enemies[it].id },
                    primaryColor = attacker.primaryColor,
                    secondaryColor = attacker.accentColor,
                    bannerTitle = if (move.isGridPower || move.hitCount >= 3) "${attacker.name}: ${move.name}!" else null,
                    animationResourceName = animRes,
                    abilityName = move.name,
                    abilityEffectType = effectType,
                    damageNumbers = dmgMap,
                    hitCount = move.hitCount,
                    perHitDamages = perHitMap,
                    isCrit = critHit,
                    archetype = attacker.archetypeProfile.primary,
                    evadedTargetIds = evadedIds,
                    statusEffectsApplied = listOfNotNull(move.statusEffect, move.teamBuffStatus).distinct(),
                    equippedAlternateWeaponId = attacker.equippedAlternateWeaponId.takeIf { it.isNotBlank() },
                    suitFormId = attacker.suitFormId,
                ),
            )
            combatDelay(
                when {
                    move.isGridPower -> 1440L
                    move.hitCount > 1 -> 1240L
                    else -> 1100L
                },
            )
            advanceAfterPlayerAction()
        }
    }

    /**
     * Executes the active Ranger's Independent Signature Weapon Ability (unlocked at Weapon Lv. 5,
     * scaling at Lv. 20 and Lv. 40, separate cooldown from core moves).
     */
    fun performWeaponAbility() {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null || state.inZordPhase) return
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        if (!WeaponOverhaulCatalog.isWeaponAbilityUnlocked(attacker.weaponLevel)) return
        if (attacker.weaponAbilityCooldown > 0) return
        if (attacker.statuses.any { it.type == StatusEffectType.COMBAT_LOCKDOWN }) {
            _battleState.value = state.copy(
                combatLog = listOf("${attacker.name}'s Weapon Ability is suppressed by Combat Lockdown!") + state.combatLog,
            )
            return
        }
        battleTotalPlayerActions += 1
        battleTacticalActionsUsed += 1
        battleConsecutiveHealOrGuardTurns = 0
        val ability = WeaponOverhaulCatalog.weaponAbilityFor(
            rangerId = attacker.id,
            equippedAlternateWeaponId = attacker.equippedAlternateWeaponId.ifBlank { null },
            suitFormId = attacker.suitFormId,
        )
        val tier = ability.tierLabel(attacker.weaponLevel)
        val scaledMult = ability.multiplier * ability.potencyScale(attacker.weaponLevel)

        viewModelScope.launch {
            val targetedEnv = if (scaledMult > 0f && state.selectedEnvObjectId != null) {
                state.dungeonEnvObjects.find { it.id == state.selectedEnvObjectId && it.isTargetable }
            } else {
                null
            }
            if (targetedEnv != null) {
                val envDmg = max(95, (attacker.atk * scaledMult).roundToInt())
                resolveDungeonEnvObjectInteraction(
                    state = state,
                    attacker = attacker,
                    targetObj = targetedEnv,
                    actionName = ability.name,
                    epCost = 0,
                    epGain = 10,
                    rawDamage = envDmg,
                    moveIndex = null,
                    weaponAbilityCooldown = ability.cooldownTurns,
                    consumeUltimate = false,
                )
                return@launch
            }

            val enemies = state.enemies.toMutableList()
            val allies = state.allies.toMutableList()
            val enemySlotInfos = enemies.mapIndexed { idx, u -> GridUnitSlotInfo(idx, u.gridSlot, u.isAlive) }
            val targets = TacticalGridEngine.affectedTargetIndices(ability.range, state.selectedTargetIndex, enemySlotInfos)

            val dmgMap = mutableMapOf<String, Int>()
            val perHitMap = mutableMapOf<String, List<Int>>()
            val discoveredNotifications = mutableListOf<WeaknessDiscoveryNotification>()
            var landedStatus = false

            var workingBossState = state.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()

            if (scaledMult > 0f && targets.isNotEmpty()) {
                targets.forEach { eIdx ->
                    val e = enemies[eIdx]
                    val matchup = evaluateUnitMatchup(attacker, e)
                    val morphCritPenalty = if (attacker.statuses.any { it.type == StatusEffectType.MORPH_DISRUPTION }) 10 else 0
                    val isCrit = (0..99).random() < (28 + attacker.critBonusPct + matchup.critChanceDeltaPct - morphCritPenalty).coerceIn(10, 80)
                    val weaponCategory = DamageFormulaEngine.categoryForWeaponAbility(ability)
                    val dmg = calculateDamage(
                        attacker = attacker,
                        target = e,
                        skillMultiplier = ability.multiplier,
                        isCrit = isCrit,
                        minimumDamage = 45,
                        damageCategory = weaponCategory,
                        additiveExtraDamageDelta = (ability.potencyScale(attacker.weaponLevel) - 1f),
                    )
                    val hits = TacticalGridEngine.splitMultiHitDamage(dmg, ability.hitCount)
                    val total = hits.sum()
                    val guardedOutcome = applyEnemyDamageWithBossGuard(
                        enemy = e,
                        rawIncomingDmg = total,
                        bossState = workingBossState,
                        allies = allies,
                        turnNumber = state.turnNumber,
                    )
                    workingBossState = guardedOutcome.updatedBossState
                    bossGuardLogs += guardedOutcome.logs
                    bossGuardEvents += guardedOutcome.animEvents
                    if (guardedOutcome.wasBlockedByInvulnerability) {
                        dmgMap[e.id] = 0
                        perHitMap[e.id] = List(ability.hitCount.coerceAtLeast(1)) { 0 }
                        enemies[eIdx] = guardedOutcome.updatedEnemy
                        return@forEach
                    }

                    val effectiveDmg = guardedOutcome.effectiveDamage
                    dmgMap[e.id] = effectiveDmg
                    perHitMap[e.id] = if (effectiveDmg == total) {
                        hits
                    } else {
                        TacticalGridEngine.splitMultiHitDamage(effectiveDmg, ability.hitCount)
                    }

                    var newStatuses = StatusEffectEngine.wakeFromDamage(guardedOutcome.updatedEnemy.statuses)
                    if (ability.statusEffect != null && !ability.statusEffect.isBeneficial) {
                        val profile = CombatCodexCatalog.profileForEnemy(e.id, e.name)
                        val eff = CombatCodexCatalog.statusEffectivenessMultiplier(profile, ability.statusEffect, state.storyDifficulty)
                        newStatuses = StatusEffectEngine.applyStatus(newStatuses, ability.statusEffect, ability.statusDuration, eff)
                        battleStatusAppliedCount += 1
                        landedStatus = true
                        if (ability.statusEffect in profile.hiddenWeaknesses) {
                            if (recordEnemyCodexEvent(profile.enemyKey, weakness = ability.statusEffect)) {
                                discoveredNotifications += buildWeaknessNotification(profile.enemyKey, profile.displayName, ability.statusEffect)
                            }
                        }
                    }
                    val updatedE = guardedOutcome.updatedEnemy.copy(statuses = newStatuses)
                    if (e.isAlive && !updatedE.isAlive) {
                        val key = e.codexKey.ifBlank { CombatCodexCatalog.normalizeCodexKey(e.id, e.name) }
                        recordEnemyCodexEvent(key, defeatInc = 1, behaviorVerified = true)
                    }
                    enemies[eIdx] = updatedE
                }
            }

            // Team heal / barrier / EP bonus / cleanse / buff from weapon ability
            if (ability.teamHealPercent > 0f || ability.teamBarrierPercent > 0f || ability.teamEpBonus > 0 ||
                ability.cleanseTeamDebuffs || ability.teamBuffStatus != null ||
                (ability.statusEffect != null && ability.statusEffect.isBeneficial)
            ) {
                allies.indices.forEach { aIdx ->
                    val a = allies[aIdx]
                    if (a.isAlive) {
                        val healMod = effectiveRangerHealMultiplier(a, state)
                        val heal = (a.maxHp * ability.teamHealPercent * healMod).roundToInt()
                        val barrier = if (a.statuses.none { it.type == StatusEffectType.GRID_SUPPRESSION }) {
                            (a.maxHp * ability.teamBarrierPercent).roundToInt()
                        } else 0
                        var nextS = a.statuses
                        if (ability.cleanseTeamDebuffs) {
                            nextS = nextS.filterNot { it.type.isHarmful }
                        }
                        if (ability.teamBuffStatus != null) {
                            val blockedShield = ability.teamBuffStatus == StatusEffectType.SHIELD &&
                                nextS.any { it.type == StatusEffectType.GRID_SUPPRESSION }
                            if (!blockedShield) {
                                nextS = StatusEffectEngine.applyStatus(nextS, ability.teamBuffStatus, ability.teamBuffDuration.coerceAtLeast(1))
                            }
                        }
                        if (ability.statusEffect != null && ability.statusEffect.isBeneficial) {
                            nextS = StatusEffectEngine.applyStatus(nextS, ability.statusEffect, ability.statusDuration.coerceAtLeast(1))
                        }
                        val teamEpDelta = if (nextS.any { it.type == StatusEffectType.ENERGY_DISRUPTION }) {
                            (ability.teamEpBonus * 0.55f).roundToInt()
                        } else ability.teamEpBonus
                        allies[aIdx] = a.copy(
                            hp = min(a.maxHp, a.hp + heal),
                            ep = (a.ep + teamEpDelta).coerceIn(0, a.maxEp),
                            barrierShieldHp = (a.barrierShieldHp + barrier).coerceAtMost((a.maxHp * 0.40f).roundToInt()),
                            statuses = nextS,
                        )
                    }
                }
            }

            val suppressed = attacker.statuses.any { it.type == StatusEffectType.GRID_SUPPRESSION }
            val ultGain = UltimateEnergyEngine.gainFromWeaponAbility(
                ability = ability,
                statusAppliedCount = if (landedStatus) 1 else 0,
                exploitedWeakness = discoveredNotifications.isNotEmpty(),
                isGridSuppressed = suppressed,
            )
            val caster = allies[state.activeAllyIndex]
            allies[state.activeAllyIndex] = addModeChangeCharge(
                caster.copy(
                    weaponAbilityCooldown = ability.cooldownTurns,
                    ultimateEnergy = (caster.ultimateEnergy + ultGain).coerceAtMost(UltimateEnergyEngine.MAX_ULT_ENERGY),
                    consecutiveBasicUses = 0,
                    lastBasicMoveSlot = null,
                ),
                com.example.model.RangerModeChangeCatalog.CHARGE_ON_WEAPON_ABILITY,
            )

            inBattleAdaptation = inBattleAdaptation.recordPlayerAction(
                moveKey = "weapon_${ability.id}",
                isGridPower = false,
                isSupportOrHeal = ability.teamHealPercent > 0f || ability.teamBarrierPercent > 0f,
                appliedStatus = landedStatus,
                isUltimate = false,
            )

            val totalDmg = dmgMap.values.sum()
            val logLine = when {
                totalDmg > 0 -> "${attacker.name} triggered ${ability.name} ($tier) for $totalDmg DMG!"
                bossGuardLogs.isNotEmpty() -> "${attacker.name} triggered ${ability.name} ($tier) — BLOCKED by INVULNERABILITY (0 DMG)!"
                else -> "${attacker.name} activated ${ability.name} ($tier)!"
            }

            _battleState.value = state.copy(
                allies = allies,
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                comboGauge = min(100, state.comboGauge + 28),
                zordGauge = min(100, state.zordGauge + 24),
                isAnimating = true,
                weaknessNotifications = enqueueWeaknessNotifications(state.weaknessNotifications, discoveredNotifications),
                combatLog = bossGuardLogs.reversed() + listOf(logLine) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.WEAPON_ABILITY,
                    attackerId = attacker.id,
                    targetIds = targets.map { enemies[it].id }.ifEmpty { listOf(attacker.id) },
                    primaryColor = MorphinGold,
                    secondaryColor = attacker.primaryColor,
                    bannerTitle = "WEAPON ABILITY: ${ability.name}!",
                    abilityName = ability.name,
                    damageNumbers = dmgMap,
                    hitCount = ability.hitCount,
                    perHitDamages = perHitMap,
                    isCrit = totalDmg > 0,
                    archetype = attacker.archetypeProfile.primary,
                    statusEffectsApplied = listOfNotNull(ability.statusEffect, ability.teamBuffStatus).distinct(),
                    equippedAlternateWeaponId = attacker.equippedAlternateWeaponId.takeIf { it.isNotBlank() },
                    suitFormId = attacker.suitFormId,
                ),
            )
            combatDelay(1280L)
            advanceAfterPlayerAction()
        }
    }

    /**
     * Unleashes the active Ranger's Level 50 Ultimate Attack with a full-screen cinematic animation!
     * Requires Weapon Level 50 and 100 Ultimate Energy.
     */
    fun performRangerUltimate() {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null || state.inZordPhase) return
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        if (!WeaponOverhaulCatalog.isUltimateUnlocked(attacker.weaponLevel)) return
        if (attacker.ultimateEnergy < UltimateEnergyEngine.MAX_ULT_ENERGY) return

        battleTotalPlayerActions += 1
        battleTacticalActionsUsed += 1
        battleConsecutiveHealOrGuardTurns = 0
        val ult = WeaponOverhaulCatalog.ultimateFor(
            rangerId = attacker.id,
            equippedAlternateWeaponId = attacker.equippedAlternateWeaponId.ifBlank { null },
            suitFormId = attacker.suitFormId,
        )
        val weapon = SignatureWeaponCatalog.weaponFor(
            rangerId = attacker.id,
            equippedAlternateWeaponId = attacker.equippedAlternateWeaponId.ifBlank { null },
        )

        viewModelScope.launch {
            // Phase 1: Full-screen Ultimate Cinematic takeover!
            _battleState.value = state.copy(
                isAnimating = true,
                activeUltimateCinematic = UltimateCinematicState(
                    id = ++vfxCounter,
                    rangerId = attacker.id,
                    rangerName = attacker.name,
                    weaponName = weapon.name,
                    ultimateName = ult.name,
                    tagline = ult.tagline,
                    role = ult.role,
                    cinematicStyle = ult.cinematicStyle,
                    primaryColor = attacker.primaryColor,
                    accentColor = attacker.accentColor,
                    suitFormId = attacker.suitFormId,
                    equippedAlternateWeaponId = attacker.equippedAlternateWeaponId.ifBlank { null },
                ),
            )
            combatDelay(1920L)

            val postCinematic = _battleState.value ?: return@launch
            val targetedEnv = if (ult.multiplier > 0f && postCinematic.selectedEnvObjectId != null) {
                postCinematic.dungeonEnvObjects.find { it.id == postCinematic.selectedEnvObjectId && it.isTargetable }
            } else {
                null
            }
            if (targetedEnv != null) {
                val envDmg = max(180, (attacker.atk * ult.multiplier).roundToInt())
                resolveDungeonEnvObjectInteraction(
                    state = postCinematic.copy(activeUltimateCinematic = null),
                    attacker = attacker,
                    targetObj = targetedEnv,
                    actionName = ult.name,
                    epCost = 0,
                    epGain = 0,
                    rawDamage = envDmg,
                    moveIndex = null,
                    weaponAbilityCooldown = null,
                    consumeUltimate = true,
                )
                return@launch
            }

            val enemies = postCinematic.enemies.toMutableList()
            val allies = postCinematic.allies.toMutableList()
            val enemySlotInfos = enemies.mapIndexed { idx, u -> GridUnitSlotInfo(idx, u.gridSlot, u.isAlive) }
            val targets = TacticalGridEngine.affectedTargetIndices(ult.range, postCinematic.selectedTargetIndex, enemySlotInfos)

            val dmgMap = mutableMapOf<String, Int>()
            val perHitMap = mutableMapOf<String, List<Int>>()
            val discoveredNotifications = mutableListOf<WeaknessDiscoveryNotification>()
            var landedStatus = false

            var workingBossState = postCinematic.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()

            if (ult.multiplier > 0f && targets.isNotEmpty()) {
                val ultAttacker = attacker.copy(armorPiercePct = (attacker.armorPiercePct + 0.20f).coerceAtMost(0.60f))
                targets.forEach { eIdx ->
                    val e = enemies[eIdx]
                    val dmg = calculateDamage(
                        attacker = ultAttacker,
                        target = e,
                        skillMultiplier = ult.multiplier,
                        isCrit = true,
                        critMultiplier = 1.42f,
                        minimumDamage = 140,
                        damageCategory = DamageCategory.SPECIAL_GRID,
                    )
                    val hits = TacticalGridEngine.splitMultiHitDamage(dmg, ult.hitCount)
                    val total = hits.sum()
                    val guardedOutcome = applyEnemyDamageWithBossGuard(
                        enemy = e,
                        rawIncomingDmg = total,
                        bossState = workingBossState,
                        allies = allies,
                        turnNumber = postCinematic.turnNumber,
                    )
                    workingBossState = guardedOutcome.updatedBossState
                    bossGuardLogs += guardedOutcome.logs
                    bossGuardEvents += guardedOutcome.animEvents
                    if (guardedOutcome.wasBlockedByInvulnerability) {
                        dmgMap[e.id] = 0
                        perHitMap[e.id] = List(ult.hitCount.coerceAtLeast(1)) { 0 }
                        enemies[eIdx] = guardedOutcome.updatedEnemy
                        return@forEach
                    }

                    val effectiveDmg = guardedOutcome.effectiveDamage
                    dmgMap[e.id] = effectiveDmg
                    perHitMap[e.id] = if (effectiveDmg == total) {
                        hits
                    } else {
                        TacticalGridEngine.splitMultiHitDamage(effectiveDmg, ult.hitCount)
                    }

                    var newStatuses = StatusEffectEngine.wakeFromDamage(guardedOutcome.updatedEnemy.statuses)
                    val profile = CombatCodexCatalog.profileForEnemy(e.id, e.name)
                    ult.statusEffect?.let { st ->
                        if (!st.isBeneficial) {
                            val eff = CombatCodexCatalog.statusEffectivenessMultiplier(profile, st, postCinematic.storyDifficulty)
                            newStatuses = StatusEffectEngine.applyStatus(newStatuses, st, ult.statusDuration.coerceAtLeast(1), eff)
                            battleStatusAppliedCount += 1
                            landedStatus = true
                            if (st in profile.hiddenWeaknesses) {
                                if (recordEnemyCodexEvent(profile.enemyKey, weakness = st)) {
                                    discoveredNotifications += buildWeaknessNotification(profile.enemyKey, profile.displayName, st)
                                }
                            }
                        }
                    }
                    val updatedE = guardedOutcome.updatedEnemy.copy(statuses = newStatuses)
                    if (e.isAlive && !updatedE.isAlive) {
                        val key = e.codexKey.ifBlank { CombatCodexCatalog.normalizeCodexKey(e.id, e.name) }
                        recordEnemyCodexEvent(key, defeatInc = 1, behaviorVerified = true)
                    }
                    enemies[eIdx] = updatedE
                }
            }

            // Team sanctuary / buff / cleanse / EP effects from Ultimate
            if (ult.teamHealPercent > 0f || ult.teamBarrierPercent > 0f || ult.teamBuffStatus != null ||
                ult.cleanseTeamDebuffs || ult.teamEpRestore > 0
            ) {
                allies.indices.forEach { aIdx ->
                    val a = allies[aIdx]
                    if (a.isAlive) {
                        var nextS = a.statuses
                        if (ult.cleanseTeamDebuffs) {
                            nextS = nextS.filterNot { it.type.isHarmful }
                        }
                        if (ult.teamBuffStatus != null) {
                            nextS = StatusEffectEngine.applyStatus(nextS, ult.teamBuffStatus, ult.teamBuffDuration.coerceAtLeast(1))
                        }
                        val healMod = effectiveRangerHealMultiplier(a, postCinematic)
                        val heal = (a.maxHp * ult.teamHealPercent * healMod).roundToInt()
                        val barrier = (a.maxHp * ult.teamBarrierPercent).roundToInt()
                        val epBonus = if (nextS.any { it.type == StatusEffectType.ENERGY_DISRUPTION }) {
                            (ult.teamEpRestore * 0.55f).roundToInt()
                        } else ult.teamEpRestore
                        allies[aIdx] = a.copy(
                            hp = min(a.maxHp, a.hp + heal),
                            ep = (a.ep + epBonus).coerceIn(0, a.maxEp),
                            barrierShieldHp = (a.barrierShieldHp + barrier).coerceAtMost((a.maxHp * 0.45f).roundToInt()),
                            statuses = nextS,
                        )
                    }
                }
            }

            // Consume Ultimate Energy
            val caster = allies[postCinematic.activeAllyIndex]
            val ultPostSpecialHeal = if (ult.multiplier > 0f && caster.postSpecialHealPct > 0f && dmgMap.values.sum() > 0) {
                (caster.maxHp * caster.postSpecialHealPct * effectiveRangerHealMultiplier(caster, postCinematic)).roundToInt()
            } else 0
            allies[postCinematic.activeAllyIndex] = caster.copy(
                hp = min(caster.maxHp, caster.hp + ultPostSpecialHeal),
                ultimateEnergy = 0,
                ultimateUsedCount = caster.ultimateUsedCount + 1,
                consecutiveBasicUses = 0,
                lastBasicMoveSlot = null,
            )

            inBattleAdaptation = inBattleAdaptation.recordPlayerAction(
                moveKey = "ultimate_${ult.id}",
                isGridPower = true,
                isSupportOrHeal = ult.teamHealPercent > 0f || ult.teamBarrierPercent > 0f,
                appliedStatus = landedStatus,
                isUltimate = true,
            )
            battleSpecialAttacksUsed += 1

            val totalDmg = dmgMap.values.sum()
            val logLine = when {
                totalDmg > 0 -> "ULTIMATE UNLEASHED! ${attacker.name} executed ${ult.name} for $totalDmg DMG!"
                bossGuardLogs.isNotEmpty() -> "ULTIMATE BLOCKED! ${attacker.name}'s ${ult.name} dealt 0 DMG against INVULNERABILITY!"
                else -> "ULTIMATE UNLEASHED! ${attacker.name} invoked ${ult.name}!"
            }

            _battleState.value = postCinematic.copy(
                allies = allies,
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (postCinematic.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                activeUltimateCinematic = null,
                isAnimating = true,
                weaknessNotifications = enqueueWeaknessNotifications(postCinematic.weaknessNotifications, discoveredNotifications),
                combatLog = bossGuardLogs.reversed() + listOf(logLine) + postCinematic.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.ULTIMATE,
                    attackerId = attacker.id,
                    targetIds = targets.map { enemies[it].id }.ifEmpty { listOf(attacker.id) },
                    primaryColor = attacker.primaryColor,
                    secondaryColor = MorphinGold,
                    bannerTitle = "ULTIMATE: ${ult.name}!",
                    abilityName = ult.name,
                    damageNumbers = dmgMap,
                    hitCount = ult.hitCount,
                    perHitDamages = perHitMap,
                    isCrit = true,
                    archetype = attacker.archetypeProfile.primary,
                    equippedAlternateWeaponId = attacker.equippedAlternateWeaponId.takeIf { it.isNotBlank() },
                    suitFormId = attacker.suitFormId,
                ),
            )
            combatDelay(1480L)
            advanceAfterPlayerAction()
        }
    }

    private suspend fun resolveDungeonEnvObjectInteraction(
        state: BattleState,
        attacker: CombatUnit,
        targetObj: DungeonBattleEnvObject,
        actionName: String,
        epCost: Int,
        epGain: Int,
        rawDamage: Int,
        moveIndex: Int?,
        weaponAbilityCooldown: Int?,
        consumeUltimate: Boolean,
    ) {
        val allies = state.allies.toMutableList()
        var enemies = state.enemies.toList()
        var objects = state.dungeonEnvObjects.toMutableList()

        val hasEnergyDisrupt = attacker.statuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }
        val actualEpGain = if (hasEnergyDisrupt) (epGain * 0.55f).roundToInt() else epGain
        val updatedCaster = attacker.copy(
            ep = (attacker.ep - epCost + actualEpGain).coerceIn(0, attacker.maxEp),
            weaponAbilityCooldown = weaponAbilityCooldown ?: attacker.weaponAbilityCooldown,
            ultimateEnergy = if (consumeUltimate) 0 else min(100, attacker.ultimateEnergy + 12),
            ultimateUsedCount = if (consumeUltimate) attacker.ultimateUsedCount + 1 else attacker.ultimateUsedCount,
        )
        allies[state.activeAllyIndex] = addModeChangeCharge(
            updatedCaster,
            com.example.model.RangerModeChangeCatalog.CHARGE_ON_CORE_MOVE,
        )

        var logLine: String
        var bannerTitle: String? = null
        var vfxDamage = emptyMap<String, Int>()
        var nextSelectedEnvId = state.selectedEnvObjectId
        var nextHeatStacks = state.m1c2HeatStacks
        var nextF3MarkedAmbush = state.f3MarkedAmbushActive
        var nextF3MarkedAllyId = state.f3MarkedAllyId
        var nextActiveBombs = state.activeBombs
        var nextRoomObjective = state.roomObjective

        var workingBossState = state.machineBossState
        enemies = syncEnemiesWithBossState(enemies, workingBossState)
        val envGuardLogs = mutableListOf<String>()
        val envGuardEvents = mutableListOf<Prompt3AnimEventRecord>()

        if (targetObj.kind == DungeonEnvObjectKind.ENV_SWITCH) {
            objects = objects.map { obj ->
                when {
                    obj.id == targetObj.id -> obj.copy(isActivated = true)
                    obj.kind == DungeonEnvObjectKind.CEILING_TURRET || obj.kind == DungeonEnvObjectKind.HAZARD_VENT ->
                        obj.copy(hp = 0)
                    else -> obj
                }
            }.toMutableList()

            val switchDamageMap = mutableMapOf<String, Int>()
            when (targetObj.actionId.uppercase()) {
                "VENT_PLASMA" -> {
                    enemies = enemies.map { e ->
                        if (!e.isAlive) {
                            e
                        } else if (isEnemyCurrentlyInvulnerable(e, workingBossState)) {
                            val plasmaDmg = max(110, (e.maxHp * 0.14f).roundToInt())
                            val guarded = applyEnemyDamageWithBossGuard(e, plasmaDmg, workingBossState, allies, state.turnNumber)
                            workingBossState = guarded.updatedBossState
                            envGuardLogs += guarded.logs
                            envGuardEvents += guarded.animEvents
                            switchDamageMap[e.id] = 0
                            guarded.updatedEnemy
                        } else {
                            val plasmaDmg = max(110, (e.maxHp * 0.14f).roundToInt())
                            var nextS = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.BURN, 2)
                            nextS = StatusEffectEngine.applyStatus(nextS, StatusEffectType.ARMOR_BREAK, 2)
                            val guarded = applyEnemyDamageWithBossGuard(e.copy(barrierShieldHp = 0), plasmaDmg, workingBossState, allies, state.turnNumber)
                            workingBossState = guarded.updatedBossState
                            envGuardLogs += guarded.logs
                            envGuardEvents += guarded.animEvents
                            switchDamageMap[e.id] = guarded.effectiveDamage
                            guarded.updatedEnemy.copy(statuses = nextS)
                        }
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            allies[aIdx] = a.copy(ep = (a.ep + 15).coerceIn(0, a.maxEp))
                        }
                    }
                    vfxDamage = switchDamageMap
                    bannerTitle = "PLASMA BACKDRAFT: ${targetObj.name}!"
                    logLine = "VENT PLASMA! ${attacker.name} triggered ${targetObj.name} — plasma backdraft scorched enemies (${switchDamageMap.values.sum()} total DMG + Burn + Armor Break) & squad +15 EP!"
                }
                "COOLANT_FLOOD" -> {
                    nextHeatStacks = 0
                    enemies = enemies.map { e ->
                        if (!e.isAlive) {
                            e
                        } else {
                            e.copy(statuses = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.WEAKEN, 2))
                        }
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            val cleansed = a.statuses.filterNot { it.type == StatusEffectType.BURN }
                            val shielded = if (cleansed.none { it.type == StatusEffectType.GRID_SUPPRESSION }) {
                                StatusEffectEngine.applyStatus(cleansed, StatusEffectType.SHIELD, 2)
                            } else {
                                cleansed
                            }
                            val healAmt = (a.maxHp * 0.12f * effectiveRangerHealMultiplier(a, state)).roundToInt()
                            allies[aIdx] = a.copy(
                                hp = min(a.maxHp, a.hp + healAmt),
                                ep = (a.ep + 15).coerceIn(0, a.maxEp),
                                statuses = shielded,
                            )
                        }
                    }
                    bannerTitle = "COOLANT FLOOD: ${targetObj.name}!"
                    logLine = "COOLANT FLOOD! ${attacker.name} activated ${targetObj.name} — Heat Stacks purged, Burn cleansed, squad healed +12% HP + Shield, and enemies Slowed!"
                }
                "CIRCUIT_BREAKER" -> {
                    enemies = enemies.map { e ->
                        if (!e.isAlive) {
                            e
                        } else if (isEnemyCurrentlyInvulnerable(e, workingBossState)) {
                            e
                        } else {
                            var nextS = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.STUN, 1)
                            nextS = StatusEffectEngine.applyStatus(nextS, StatusEffectType.ARMOR_BREAK, 2)
                            e.copy(
                                barrierShieldHp = 0,
                                statuses = nextS,
                            )
                        }
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            allies[aIdx] = a.copy(ep = (a.ep + 20).coerceIn(0, a.maxEp))
                        }
                    }
                    bannerTitle = "CIRCUIT BREAKER: ${targetObj.name}!"
                    logLine = "CIRCUIT BREAKER! ${attacker.name} tripped ${targetObj.name} — enemy barriers collapsed, Stun + Armor Break applied, & squad +20 EP!"
                }
                "SPROCKET_BOMB_REDIRECT" -> {
                    val redirectRes = MachineMoonBasePhase4Engine.redirectBombToEnemies(
                        bombId = null,
                        enemies = enemies,
                        activeBombs = nextActiveBombs,
                        roomObjective = nextRoomObjective,
                        actorName = attacker.name,
                    )
                    if (redirectRes != null) {
                        enemies = redirectRes.enemies.mapIndexed { idx, nextE ->
                            val prevE = enemies.getOrNull(idx)
                            if (prevE != null && isEnemyCurrentlyInvulnerable(prevE, workingBossState)) {
                                nextE.copy(hp = prevE.hp, barrierShieldHp = prevE.barrierShieldHp, isBossInvulnerable = true)
                            } else {
                                nextE
                            }
                        }
                        nextActiveBombs = redirectRes.activeBombs
                        nextRoomObjective = redirectRes.roomObjective ?: nextRoomObjective
                        vfxDamage = redirectRes.vfxDamageMap
                        battleSprocketBombRedirected = true
                        bannerTitle = "TOY BOMB REDIRECTED!"
                        logLine = redirectRes.logMessage
                    } else {
                        enemies = enemies.map { e ->
                            if (!e.isAlive) {
                                e
                            } else if (isEnemyCurrentlyInvulnerable(e, workingBossState)) {
                                val blastDmg = max(160, (e.maxHp * 0.18f).roundToInt())
                                val guarded = applyEnemyDamageWithBossGuard(e, blastDmg, workingBossState, allies, state.turnNumber)
                                workingBossState = guarded.updatedBossState
                                envGuardLogs += guarded.logs
                                envGuardEvents += guarded.animEvents
                                switchDamageMap[e.id] = 0
                                guarded.updatedEnemy.copy(
                                    activeIntent = null,
                                    exposedTurnsRemaining = max(e.exposedTurnsRemaining, 1),
                                    enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                                )
                            } else {
                                val blastDmg = max(160, (e.maxHp * 0.18f).roundToInt())
                                var nextS = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.ARMOR_BREAK, 2)
                                nextS = StatusEffectEngine.applyStatus(nextS, StatusEffectType.BURN, 2)
                                val guarded = applyEnemyDamageWithBossGuard(e.copy(barrierShieldHp = 0), blastDmg, workingBossState, allies, state.turnNumber)
                                workingBossState = guarded.updatedBossState
                                envGuardLogs += guarded.logs
                                envGuardEvents += guarded.animEvents
                                switchDamageMap[e.id] = guarded.effectiveDamage
                                guarded.updatedEnemy.copy(
                                    statuses = nextS,
                                    activeIntent = null,
                                    exposedTurnsRemaining = max(guarded.updatedEnemy.exposedTurnsRemaining, 1),
                                    enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                                )
                            }
                        }
                        if (state.dungeonRoomId == "M2_D2" || enemies.any { it.id.contains("sprocket", ignoreCase = true) }) {
                            battleSprocketBombRedirected = true
                        }
                        vfxDamage = switchDamageMap
                        bannerTitle = "TOY BOMB REDIRECTED!"
                        logLine = "BOMB REDIRECT! ${attacker.name} kicked Sprocket's Toy Bomb back into the enemy line (${switchDamageMap.values.sum()} DMG + EXPOSED)!"
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            allies[aIdx] = a.copy(ep = (a.ep + 18).coerceIn(0, a.maxEp))
                        }
                    }
                }
                "PRISM_REFRACT" -> {
                    nextF3MarkedAmbush = false
                    nextF3MarkedAllyId = null
                    var brokeArcherina = false
                    enemies = enemies.map { e ->
                        if (!e.isAlive) {
                            e
                        } else {
                            val isArcherina = e.id.contains("archerina", ignoreCase = true) ||
                                e.name.contains("Archerina", ignoreCase = true)
                            val laserDmg = max(125, (e.maxHp * 0.15f).roundToInt())
                            var nextS = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.WEAKEN, 2)
                            nextS = StatusEffectEngine.applyStatus(nextS, StatusEffectType.ARMOR_BREAK, 2)
                            val isInvuln = isEnemyCurrentlyInvulnerable(e, workingBossState)
                            val guarded = if (isInvuln) {
                                applyEnemyDamageWithBossGuard(e, laserDmg, workingBossState, allies, state.turnNumber)
                            } else {
                                applyEnemyDamageWithBossGuard(e.copy(barrierShieldHp = 0), laserDmg, workingBossState, allies, state.turnNumber)
                            }
                            workingBossState = guarded.updatedBossState
                            envGuardLogs += guarded.logs
                            envGuardEvents += guarded.animEvents
                            switchDamageMap[e.id] = guarded.effectiveDamage
                            val hitUnit = guarded.updatedEnemy
                            if (isArcherina || state.dungeonRoomId == "M3_D2") {
                                if (isArcherina) brokeArcherina = true
                                val nextStagger = (hitUnit.staggerMeter + 35).coerceAtMost(hitUnit.maxStagger)
                                hitUnit.copy(
                                    statuses = nextS,
                                    activeIntent = null,
                                    exposedTurnsRemaining = max(hitUnit.exposedTurnsRemaining, 2),
                                    staggerMeter = nextStagger,
                                    isStaggered = true,
                                    enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                                )
                            } else {
                                hitUnit.copy(statuses = nextS)
                            }
                        }
                    }
                    if (brokeArcherina || state.dungeonRoomId == "M3_D2") {
                        battleArcherinaPrismBroken = true
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            val boostedStatuses = if (a.statuses.none { it.type == StatusEffectType.GRID_SUPPRESSION }) {
                                StatusEffectEngine.applyStatus(a.statuses, StatusEffectType.SHIELD, 2)
                            } else a.statuses
                            allies[aIdx] = a.copy(
                                ep = (a.ep + 15).coerceIn(0, a.maxEp),
                                statuses = boostedStatuses,
                            )
                        }
                    }
                    vfxDamage = switchDamageMap
                    bannerTitle = if (brokeArcherina) "PRISM REFRACT BREAK: ARCHERINA EXPOSED!" else "PRISM REFRACT: ${targetObj.name}!"
                    logLine = if (brokeArcherina) {
                        "PRISM REFRACT BREAK! ${attacker.name} shattered Archerina's Prism veil (${switchDamageMap.values.sum()} DMG, Staggered & EXPOSED) & cleared Marked lock!"
                    } else {
                        "PRISM REFRACT! ${attacker.name} aligned ${targetObj.name} — turrets redirected onto enemies (${switchDamageMap.values.sum()} DMG + Weaken) & Marked lock cleared!"
                    }
                }
                "DEFENSE_DAMPENER" -> {
                    enemies = enemies.map { e ->
                        if (!e.isAlive) {
                            e
                        } else if (isEnemyCurrentlyInvulnerable(e, workingBossState)) {
                            e
                        } else {
                            val stripped = e.statuses.filterNot { it.type == StatusEffectType.SHIELD || it.type == StatusEffectType.ATK_UP }
                            var nextS = StatusEffectEngine.applyStatus(stripped, StatusEffectType.ARMOR_BREAK, 3)
                            nextS = StatusEffectEngine.applyStatus(nextS, StatusEffectType.WEAKEN, 2)
                            e.copy(
                                barrierShieldHp = 0,
                                statuses = nextS,
                            )
                        }
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            val bonusBarrier = (a.maxHp * 0.15f).roundToInt()
                            val boostedStatuses = if (a.statuses.none { it.type == StatusEffectType.GRID_SUPPRESSION }) {
                                StatusEffectEngine.applyStatus(a.statuses, StatusEffectType.SHIELD, 2)
                            } else a.statuses
                            allies[aIdx] = a.copy(
                                ep = (a.ep + 18).coerceIn(0, a.maxEp),
                                barrierShieldHp = (a.barrierShieldHp + bonusBarrier).coerceAtMost((a.maxHp * 0.45f).roundToInt()),
                                statuses = boostedStatuses,
                            )
                        }
                    }
                    bannerTitle = "DEFENSE DAMPENER: ${targetObj.name}!"
                    logLine = "DEFENSE DAMPENER! ${attacker.name} overrode ${targetObj.name} — Royal Guard barriers & buffs purged, 3-turn Armor Break applied, & squad fortified!"
                }
                "DAMOCLES_CONDUIT" -> {
                    enemies = enemies.map { e ->
                        if (!e.isAlive) {
                            e
                        } else {
                            val surgeDmg = max(140, (e.maxHp * 0.16f).roundToInt())
                            val nextS = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.ARMOR_BREAK, 2)
                            val nextStagger = (e.staggerMeter + 25).coerceAtMost(e.maxStagger)
                            val isInvuln = isEnemyCurrentlyInvulnerable(e, workingBossState)
                            val guarded = if (isInvuln) {
                                applyEnemyDamageWithBossGuard(e, surgeDmg, workingBossState, allies, state.turnNumber)
                            } else {
                                applyEnemyDamageWithBossGuard(e.copy(barrierShieldHp = 0), surgeDmg, workingBossState, allies, state.turnNumber)
                            }
                            workingBossState = guarded.updatedBossState
                            envGuardLogs += guarded.logs
                            envGuardEvents += guarded.animEvents
                            switchDamageMap[e.id] = guarded.effectiveDamage
                            guarded.updatedEnemy.copy(
                                statuses = nextS,
                                staggerMeter = nextStagger,
                                isStaggered = guarded.updatedEnemy.isStaggered || nextStagger >= guarded.updatedEnemy.maxStagger,
                            )
                        }
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            val boostedStatuses = if (a.statuses.none { it.type == StatusEffectType.GRID_SUPPRESSION }) {
                                val s1 = StatusEffectEngine.applyStatus(a.statuses, StatusEffectType.SHIELD, 2)
                                StatusEffectEngine.applyStatus(s1, StatusEffectType.ATK_UP, 2)
                            } else a.statuses
                            allies[aIdx] = a.copy(
                                ep = (a.ep + 25).coerceIn(0, a.maxEp),
                                ultimateEnergy = (a.ultimateEnergy + 15).coerceAtMost(UltimateEnergyEngine.MAX_ULT_ENERGY),
                                statuses = boostedStatuses,
                            )
                        }
                    }
                    vfxDamage = switchDamageMap
                    bannerTitle = "DAMOCLES CONDUIT: ${targetObj.name}!"
                    logLine = "DAMOCLES CONDUIT! ${attacker.name} discharged ${targetObj.name} — Imperial surge struck enemies (${switchDamageMap.values.sum()} DMG + +25 Stagger) & squad +25 EP / +15 Ult!"
                }
                else -> {
                    enemies = enemies.map { e ->
                        if (!e.isAlive || isEnemyCurrentlyInvulnerable(e, workingBossState)) {
                            e
                        } else {
                            e.copy(
                                barrierShieldHp = 0,
                                statuses = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.ARMOR_BREAK, 2),
                            )
                        }
                    }
                    allies.indices.forEach { aIdx ->
                        val a = allies[aIdx]
                        if (a.isAlive) {
                            val boostedStatuses = if (a.statuses.none { it.type == StatusEffectType.GRID_SUPPRESSION }) {
                                StatusEffectEngine.applyStatus(a.statuses, StatusEffectType.SHIELD, 2)
                            } else a.statuses
                            allies[aIdx] = a.copy(
                                ep = (a.ep + 15).coerceIn(0, a.maxEp),
                                statuses = boostedStatuses,
                            )
                        }
                    }
                    bannerTitle = "SWITCH ACTIVATED: ${targetObj.name}!"
                    logLine = "SWITCH ACTIVATED! ${attacker.name} triggered ${targetObj.name} with $actionName — turrets shut down, enemy barriers stripped & squad +15 EP!"
                }
            }
            nextSelectedEnvId = null
        } else {
            val nextHp = (targetObj.hp - rawDamage).coerceAtLeast(0)
            var unlockedSwitchName: String? = null
            objects = objects.map { obj ->
                when {
                    obj.id == targetObj.id -> if (nextHp <= 0 && obj.kind == DungeonEnvObjectKind.CEILING_TURRET) {
                        MachineMoonBaseSecurityEngine.interruptTurret(
                            turret = obj,
                            destroyed = true,
                            reason = "Destroyed by ${attacker.name}",
                        )
                    } else {
                        obj.copy(hp = nextHp)
                    }
                    targetObj.kind == DungeonEnvObjectKind.BREAKABLE_PANEL &&
                        nextHp <= 0 &&
                        (obj.id == targetObj.blockedSwitchId || obj.unlockedByPanelId == targetObj.id) -> {
                        unlockedSwitchName = obj.name
                        obj.copy(isUnlocked = true)
                    }
                    else -> obj
                }
            }.toMutableList()
            if (nextHp <= 0) {
                nextSelectedEnvId = null
            }
            vfxDamage = mapOf(targetObj.id to rawDamage)
            logLine = when {
                targetObj.kind == DungeonEnvObjectKind.BREAKABLE_PANEL && nextHp <= 0 -> {
                    bannerTitle = "WALL PANEL BREACHED!"
                    val suffix = unlockedSwitchName?.let { " — $it is now accessible!" } ?: "!"
                    "BREACH! ${attacker.name} shattered ${targetObj.name} ($rawDamage DMG)$suffix"
                }
                nextHp <= 0 -> {
                    bannerTitle = "${targetObj.name.uppercase()} DESTROYED!"
                    "NEUTRALIZED! ${attacker.name} destroyed ${targetObj.name} ($rawDamage DMG — charge interrupted)!"
                }
                else -> "${attacker.name} used $actionName on ${targetObj.name} for $rawDamage DMG ($nextHp/${targetObj.maxHp} HP)!"
            }
        }

        // Prompt 3 Security & Boss Integration: record Ranger threat, weekly destroyed turret keys, & boss mechanics
        var nextThreatScores = MachineMoonBaseEnemyAiEngine.recordRangerThreatAction(
            currentThreatScores = state.rangerThreatScores,
            rangerId = attacker.id,
            threatWeight = if (targetObj.kind == DungeonEnvObjectKind.ENV_SWITCH) 25 else 15,
        )
        val newSecurityKeys = state.weeklySecurityPersistKeys.toMutableSet()
        val newAnimEvents = (state.prompt3AnimEvents + envGuardEvents).toMutableList()
        if (targetObj.kind == DungeonEnvObjectKind.CEILING_TURRET && objects.any { it.id == targetObj.id && it.isDestroyed }) {
            newSecurityKeys += MachineMoonBaseSecurityEngine.turretDestroyedWeeklyKey(state.dungeonRoomId, targetObj.id)
            newAnimEvents += Prompt3AnimEventRecord(Prompt3CombatAnimHook.TURRET_DESTROYED, targetObj.id, attacker.id, "Interrupted & destroyed", state.turnNumber)
        }
        var nextBossState = workingBossState
        val extraBossLogs = envGuardLogs.toMutableList()
        if (targetObj.kind == DungeonEnvObjectKind.ENV_SWITCH) {
            objects = objects.map { obj ->
                if (obj.kind == DungeonEnvObjectKind.CEILING_TURRET && !obj.isDestroyed) {
                    MachineMoonBaseSecurityEngine.interruptTurret(obj, destroyed = false, reason = "Disabled by ${targetObj.name}")
                } else obj
            }.toMutableList()
            if (nextBossState != null && nextBossState.isBossInvulnerable) {
                val mappedAttempt = when (targetObj.actionId.uppercase()) {
                    "COOLANT_FLOOD" -> MachineMoonBaseBossSystem.attemptBossCondition(
                        nextBossState, zeoMechanic = com.example.model.ZeoSignatureMechanic.PINK_STEAM_VALVES, turnNumber = state.turnNumber,
                    )
                    "CIRCUIT_BREAKER" -> MachineMoonBaseBossSystem.attemptBossCondition(
                        nextBossState, zeoMechanic = com.example.model.ZeoSignatureMechanic.YELLOW_POWER_ROUTING, turnNumber = state.turnNumber,
                    )
                    "SPROCKET_BOMB_REDIRECT" -> MachineMoonBaseBossSystem.attemptBossCondition(
                        nextBossState, signatureTag = "TOY_BOMB", turnNumber = state.turnNumber,
                    )
                    "PRISM_REFRACT" -> MachineMoonBaseBossSystem.attemptBossCondition(
                        nextBossState, signatureTag = "PRISM_REFRACT", turnNumber = state.turnNumber,
                    )
                    "DAMOCLES_CONDUIT" -> {
                        val nextCond = nextBossState.nextRequiredCondition
                        if (nextCond != null) {
                            MachineMoonBaseBossSystem.attemptBossCondition(nextBossState, conditionId = nextCond.id, turnNumber = state.turnNumber)
                        } else null
                    }
                    else -> {
                        val nextCond = nextBossState.nextRequiredCondition
                        if (nextCond != null && !nextBossState.activePhase.requireStrictOrder) {
                            MachineMoonBaseBossSystem.attemptBossCondition(nextBossState, conditionId = nextCond.id, turnNumber = state.turnNumber)
                        } else null
                    }
                }
                if (mappedAttempt != null) {
                    nextBossState = mappedAttempt.updatedState
                    newSecurityKeys += mappedAttempt.persistedMondoKeys
                    extraBossLogs += mappedAttempt.logMessage
                    newAnimEvents += Prompt3AnimEventRecord(mappedAttempt.animHook, attacker.id, nextBossState.encounterId.bossId, mappedAttempt.logMessage, state.turnNumber)
                    enemies = syncEnemiesWithBossState(enemies, nextBossState)
                }
            }
        }

        _battleState.value = state.copy(
            allies = allies,
            enemies = enemies,
            dungeonEnvObjects = objects,
            selectedEnvObjectId = nextSelectedEnvId,
            m1c2HeatStacks = nextHeatStacks,
            f3MarkedAmbushActive = nextF3MarkedAmbush,
            f3MarkedAllyId = nextF3MarkedAllyId,
            activeBombs = nextActiveBombs,
            roomObjective = nextRoomObjective,
            machineBossState = nextBossState,
            rangerThreatScores = nextThreatScores,
            weeklySecurityPersistKeys = newSecurityKeys,
            prompt3AnimEvents = newAnimEvents.takeLast(24),
            selectedMoveIndex = moveIndex ?: state.selectedMoveIndex,
            comboGauge = min(100, state.comboGauge + MachineMoonBasePhase4Engine.ENV_INTERACTION_COMBO_GAUGE_GAIN),
            zordGauge = min(100, state.zordGauge + MachineMoonBasePhase4Engine.ENV_INTERACTION_ZORD_GAUGE_GAIN),
            isAnimating = true,
            combatLog = extraBossLogs.reversed() + listOf(logLine) + state.combatLog,
            activeVfx = CombatVfxState(
                id = ++vfxCounter,
                kind = VfxKind.SPECIAL,
                attackerId = attacker.id,
                targetIds = if (vfxDamage.isNotEmpty()) vfxDamage.keys.toList() else listOf(targetObj.id),
                primaryColor = if (targetObj.kind == DungeonEnvObjectKind.ENV_SWITCH) DragonEmerald else MorphinGold,
                secondaryColor = attacker.primaryColor,
                bannerTitle = bannerTitle,
                abilityName = actionName,
                abilityEffectType = if (targetObj.kind == DungeonEnvObjectKind.ENV_SWITCH) AbilityEffectType.SHIELD else AbilityEffectType.DAMAGE,
                damageNumbers = vfxDamage,
                hitCount = 1,
                isCrit = false,
                archetype = attacker.archetypeProfile.primary,
            ),
        )
        combatDelay(1060L)
        advanceAfterPlayerAction()
    }

    /**
     * Executes the active Ranger's in-battle Mode Change transformation (Super Samurai Mode or Super Dino Mode).
     * Requires 100% Mode Change charge.
     * Plays the Ranger's bespoke transformation animation and sound aura, shifts their live battle sprite
     * to transformedSuitFormId, applies 9-stat combat shift + instant barrier & EP restore, and swaps
     * core moves without consuming the player's turn!
     */
    fun performModeChange() = performModeChange(null)

    fun performModeChange(targetFormId: String?) {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null) return
        val activeAlly = state.allies.getOrNull(state.activeAllyIndex) ?: return

        if (state.inZordPhase) {
            val zordSpec = ZordModeChangeCatalog.specFor(activeAlly.id) ?: return
            if (activeAlly.modeChangeCharge < zordSpec.maxCharge) return
            // Carriers cannot freely mode-change while their deployed Zord is on the field
            if (activeAlly.isCarrierZord && activeAlly.carrierDeployedChildUnitId != null) return
            viewModelScope.launch {
                val allies = state.allies.toMutableList()
                val rawCurrentForm = activeAlly.zordFormId.ifBlank { zordSpec.baseFormId }
                val isCurrentlyMaxCarrier = rawCurrentForm == CarrierZordMode.MAX_CARRIER.formId ||
                    rawCurrentForm == CarrierBattleEngine.TOR_MAX_CARRIER_BLACK_TIGER_FORM_ID
                val currentFormId = if (isCurrentlyMaxCarrier) zordSpec.baseFormId else rawCurrentForm
                val validExplicitTarget = targetFormId?.takeIf { candidate ->
                    !candidate.equals(currentFormId, ignoreCase = true) &&
                        zordSpec.allFormIds().any { it.equals(candidate, ignoreCase = true) }
                }
                val candidateNext = validExplicitTarget ?: zordSpec.nextFormId(currentFormId)
                // Returning from Warrior Mode to Carrier restores Max Carrier visual ONLY if configured pre-battle
                val nextFormId = if (activeAlly.isCarrierZord &&
                    activeAlly.carrierFormationBonusApplied &&
                    candidateNext.equals(zordSpec.baseFormId, ignoreCase = true)
                ) {
                    val blackTigerCarried = activeAlly.id == CarrierZordCatalog.TOR_ID &&
                        com.example.model.SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                            zordId = "zord_white_tiger_megazord",
                            squadIds = activeSquadIds,
                            ownedRangers = activeOwnedRangers,
                            profile = activeProfileSnapshot,
                        )
                    CarrierBattleEngine.resolveLoadedMaxCarrierFormId(activeAlly.id, blackTigerCarried)
                } else {
                    candidateNext
                }
                val prevMods = ZordTransformationCatalog.formModifiersFor(zordSpec.zordId, currentFormId)
                val nextMods = ZordTransformationCatalog.formModifiersFor(zordSpec.zordId, candidateNext)
                fun scalePctStat(value: Int, prevPct: Float, nextPct: Float): Int =
                    ((value.toFloat() / (1f + prevPct).coerceAtLeast(0.4f)) * (1f + nextPct).coerceAtLeast(0.4f))
                        .roundToInt()
                        .coerceAtLeast(1)

                val baseDef = GameCatalog.getZord(zordSpec.zordId)
                val isBlackTigerForm = activeAlly.isBlackTigerMegazord ||
                    com.example.model.SpecialOpsWeaponCatalog.isBlackTigerFormId(nextFormId)
                val nextFormDef = ZordTransformationCatalog.specFor(zordSpec.zordId)?.resolveForm(candidateNext)
                val nextProfile = ZordCombatReworkCatalog.profileFor(zordSpec.zordId, candidateNext)
                val nextMoves = ZordModeChangeCatalog.movesForActiveForm(zordSpec.zordId, nextFormId)
                    ?: nextProfile.moves
                val bonusBarrier = (activeAlly.maxHp * zordSpec.instantBarrierPctMaxHp).roundToInt()
                val newBarrier = (activeAlly.barrierShieldHp + bonusBarrier).coerceAtMost((activeAlly.maxHp * 0.55f).roundToInt())
                val newMaxEn = nextProfile.maxEnergy
                val newEn = (activeAlly.ep + zordSpec.instantEnRestore).coerceIn(0, newMaxEn)
                val (calloutTitle, calloutLine) = zordSpec.calloutForTarget(nextFormId)
                val nextTitle = when {
                    isBlackTigerForm -> if (com.example.model.SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(nextFormId)) {
                        "Black Tigerzord (WARRIOR MODE)"
                    } else {
                        "Black Tigerzord (TIGER MODE)"
                    }
                    baseDef != null && nextFormDef != null -> "${baseDef.name} (${nextFormDef.shortLabel})"
                    baseDef != null -> baseDef.name
                    else -> activeAlly.name
                }

                val battleStartingFormId = if (isBlackTigerForm) {
                    com.example.model.SpecialOpsWeaponCatalog.BLACK_TIGER_MEGAZORD_FORM_ID
                } else {
                    ZordTransformationCatalog.battleStartFormIdFor(
                        zordSpec.zordId,
                        zordSpec.baseFormId,
                    ) ?: zordSpec.baseFormId
                }
                val transformedZord = activeAlly.copy(
                    name = nextTitle,
                    zordFormId = nextFormId,
                    isModeChanged = !nextFormId.equals(battleStartingFormId, ignoreCase = true),
                    isBlackTigerMegazord = isBlackTigerForm,
                    modeChangeCharge = 0,
                    atk = scalePctStat(activeAlly.atk, prevMods.attackPct, nextMods.attackPct),
                    def = scalePctStat(activeAlly.def, prevMods.defensePct, nextMods.defensePct),
                    rangedAtk = scalePctStat(activeAlly.rangedAtk, prevMods.rangedAttackPct, nextMods.rangedAttackPct),
                    rangedDef = scalePctStat(activeAlly.rangedDef, prevMods.rangedDefensePct, nextMods.rangedDefensePct),
                    specialAtk = scalePctStat(activeAlly.specialAtk, prevMods.specialAttackPct, nextMods.specialAttackPct),
                    specialDef = scalePctStat(activeAlly.specialDef, prevMods.specialDefensePct, nextMods.specialDefensePct),
                    spd = scalePctStat(activeAlly.spd, prevMods.speedPct, nextMods.speedPct),
                    barrierShieldHp = newBarrier,
                    ep = newEn,
                    maxEp = newMaxEn,
                    isMegazord = nextProfile.isMegazord,
                    zordMoves = nextMoves,
                    allowedClassifications = nextMoves.map { it.classification }.toSet(),
                )
                allies[state.activeAllyIndex] = transformedZord
                battleModeChangeUsed = true
                val logMessage = "ZORD MODE CHANGE! $calloutLine (+$bonusBarrier Shield, +${zordSpec.instantEnRestore} EN)"
                _battleState.value = state.copy(
                    allies = allies,
                    isAnimating = true,
                    combatLog = listOf(logMessage) + state.combatLog,
                    activeVfx = CombatVfxState(
                        id = ++vfxCounter,
                        kind = VfxKind.MODE_CHANGE,
                        attackerId = activeAlly.id,
                        targetIds = listOf(activeAlly.id),
                        primaryColor = if (isBlackTigerForm) Color(0xFFDC143C) else zordSpec.primaryAuraColor,
                        secondaryColor = if (isBlackTigerForm) MorphinGold else zordSpec.secondaryAuraColor,
                        bannerTitle = calloutTitle,
                        abilityName = nextFormDef?.shortLabel ?: zordSpec.shortBadgeLabel,
                        vfxEffectId = "vfx_summon_power_activation",
                        archetype = activeAlly.archetypeProfile.primary,
                        isZordSummon = true,
                    ),
                )
                combatDelay(1150L)
                val refreshed = _battleState.value ?: return@launch
                _battleState.value = refreshed.copy(
                    isAnimating = false,
                    activeVfx = null,
                    isPlayerTurn = true,
                )
            }
            return
        }

        val catalogSpecs = com.example.model.RangerModeChangeCatalog.specsFor(activeAlly.id)
        if (catalogSpecs.isEmpty()) return
        val unlockedSpecs = if (activeAlly.unlockedModeChangeSuitIds.isNotEmpty()) {
            catalogSpecs.filter { spec ->
                activeAlly.unlockedModeChangeSuitIds.any { it.equals(spec.transformedSuitFormId, ignoreCase = true) }
            }
        } else if (activeAlly.modeChangeUnlocked) {
            val profileUnlocked = com.example.model.RangerModeChangeCatalog.unlockedSpecsFor(activeAlly.id, activeProfileSnapshot)
            profileUnlocked.ifEmpty { catalogSpecs }
        } else {
            emptyList()
        }
        val spec = if (!targetFormId.isNullOrBlank()) {
            unlockedSpecs.firstOrNull { it.transformedSuitFormId.equals(targetFormId, ignoreCase = true) }
        } else {
            unlockedSpecs.firstOrNull()
        } ?: return
        if (!activeAlly.modeChangeUnlocked || activeAlly.isModeChanged || activeAlly.modeChangeCharge < spec.maxCharge) return

        viewModelScope.launch {
            val allies = state.allies.toMutableList()
            val bonusBarrier = (activeAlly.maxHp * spec.instantBarrierPctMaxHp).roundToInt()
            val newBarrier = (activeAlly.barrierShieldHp + bonusBarrier).coerceAtMost((activeAlly.maxHp * 0.50f).roundToInt())
            val newEp = (activeAlly.ep + spec.instantEpRestore).coerceIn(0, activeAlly.maxEp)

            val transformed = activeAlly.copy(
                isModeChanged = true,
                modeChangeCharge = 100,
                suitFormId = spec.transformedSuitFormId,
                atk = (activeAlly.atk * spec.atkMultiplier).roundToInt(),
                def = (activeAlly.def * spec.defMultiplier).roundToInt(),
                rangedAtk = (activeAlly.rangedAtk * spec.rangedAtkMultiplier).roundToInt(),
                rangedDef = (activeAlly.rangedDef * spec.rangedDefMultiplier).roundToInt(),
                specialAtk = (activeAlly.specialAtk * spec.specialAtkMultiplier).roundToInt(),
                specialDef = (activeAlly.specialDef * spec.specialDefMultiplier).roundToInt(),
                spd = (activeAlly.spd + spec.speedDelta).coerceAtLeast(1),
                accuracy = (activeAlly.accuracy + spec.accuracyDelta).coerceIn(50, 150),
                critBonusPct = (activeAlly.critBonusPct + spec.critBonusDeltaPct).coerceIn(0, 80),
                evasionBuffPct = (activeAlly.evasionBuffPct + spec.evasionBonusDeltaPct).coerceIn(-30, 45),
                barrierShieldHp = newBarrier,
                ep = newEp,
                moves = spec.alternateMoves,
            )
            allies[state.activeAllyIndex] = transformed
            battleModeChangeUsed = true

            val logMessage = "MODE CHANGE! ${activeAlly.name} transformed into ${spec.modeName}! (${spec.transformationCallout}) ${spec.statSummaryLabel}"
            _battleState.value = state.copy(
                allies = allies,
                isAnimating = true,
                combatLog = listOf(logMessage) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.MODE_CHANGE,
                    attackerId = activeAlly.id,
                    targetIds = listOf(activeAlly.id),
                    primaryColor = spec.primaryAuraColor,
                    secondaryColor = spec.secondaryAuraColor,
                    bannerTitle = spec.transformationTitle,
                    abilityName = spec.modeName,
                    vfxEffectId = "vfx_summon_power_activation",
                    archetype = activeAlly.archetypeProfile.primary,
                ),
            )
            combatDelay(1150L)
            // After transformation animation finishes, player keeps their turn on the SAME Ranger to attack!
            val refreshedState = _battleState.value ?: return@launch
            _battleState.value = refreshedState.copy(
                isAnimating = false,
                activeVfx = null,
                isPlayerTurn = true,
            )
        }
    }

    private fun addModeChangeCharge(unit: CombatUnit, delta: Int): CombatUnit {
        if (!unit.isAlly) return unit
        if (unit.isZord) {
            if (!ZordModeChangeCatalog.hasModeChange(unit.id)) return unit
            val newCharge = (unit.modeChangeCharge + delta).coerceIn(0, ZordModeChangeCatalog.MAX_CHARGE)
            return unit.copy(modeChangeCharge = newCharge)
        }
        if (unit.isModeChanged || !unit.modeChangeUnlocked) return unit
        if (!com.example.model.RangerModeChangeCatalog.hasModeChange(unit.id)) return unit
        val newCharge = (unit.modeChangeCharge + delta).coerceIn(0, 100)
        return unit.copy(modeChangeCharge = newCharge)
    }

    fun performRangerAttack(category: AttackCategory) {
        val state = _battleState.value ?: return
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        val moves = attacker.moves.ifEmpty { GameCatalog.getRanger(attacker.id)?.moves.orEmpty() }
        val targetSlot = when (category) {
            AttackCategory.PHYSICAL -> 0
            AttackCategory.MELEE -> 1
            AttackCategory.SPECIAL -> {
                val gridSlot = moves.getOrNull(2)
                if (gridSlot != null && attacker.ep >= gridSlot.epCost) 2 else 1
            }
        }
        performRangerMove(targetSlot)
    }

    fun unleashComboAttack() = unleashComboById(null)

    fun unleashComboById(comboId: String?) {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.comboGauge < 100 || state.inZordPhase) return
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        val alivePartyIds = state.allies.filter { it.isAlive && !it.isZord }.map { it.id }
        val usableCombos = resolveUsableRangerCombos(alivePartyIds)
        val requestedCombo = comboId?.takeIf { it.isNotBlank() }?.let { requestedId ->
            usableCombos.firstOrNull { it.id == requestedId }
        }
        val combo = requestedCombo
            ?: if (isComboAttackValid(state.activeCombo, alivePartyIds)) {
                state.activeCombo
            } else {
                usableCombos.firstOrNull() ?: GameCatalog.fallbackCombo
            }
        battleUnitedAttacksUsed += 1
        battleTotalPlayerActions += 1
        battleTacticalActionsUsed += 1
        battleConsecutiveHealOrGuardTurns = 0

        // Refined Combo System: gentle anti-farm scaling so combos complement (not overshadow) Lv.50 Ultimates
        val comboDecayScale = when (state.comboUseCount) {
            0 -> 1.00f
            1 -> 0.90f
            else -> 0.80f
        }

        viewModelScope.launch {
            val enemies = state.enemies.toMutableList()
            val allies = state.allies.toMutableList()
            val enemySlotInfos = enemies.mapIndexed { idx, unit ->
                GridUnitSlotInfo(index = idx, gridSlot = unit.gridSlot, isAlive = unit.isAlive)
            }
            val targets = TacticalGridEngine.affectedTargetIndices(
                range = combo.range,
                selectedIndex = state.selectedTargetIndex,
                enemies = enemySlotInfos,
            )
            if (targets.isEmpty()) return@launch

            val aliveAllies = allies.filter { it.isAlive }
            val avgSpecialAtk = aliveAllies.map { it.specialAtk }.average().toInt().coerceAtLeast(attacker.specialAtk)
            val avgPeakStats = attacker.nineStats.copy(specialAttack = avgSpecialAtk)
            val dmgMap = mutableMapOf<String, Int>()
            val perHitMap = mutableMapOf<String, List<Int>>()
            val discoveredNotifications = mutableListOf<WeaknessDiscoveryNotification>()

            var workingBossState = state.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()

            targets.forEach { eIdx ->
                val e = enemies[eIdx]
                val hasBreak = e.statuses.any { it.type == StatusEffectType.ARMOR_BREAK }
                val hasShield = e.statuses.any { it.type == StatusEffectType.SHIELD }
                val dmg = DamageFormulaEngine.calculateDamage(
                    category = DamageCategory.SPECIAL_GRID,
                    attackerStats = avgPeakStats,
                    defenderStats = e.nineStats,
                    skillMultiplier = combo.multiplier,
                    additiveOffenseDeltaPct = 0f,
                    additiveDefenseDeltaPct = if (hasBreak) -0.32f else 0f,
                    additiveDamageDeltaPct = (comboDecayScale - 1f) + (if (hasShield) -0.30f else 0f),
                    isCrit = false,
                ).coerceAtLeast(95)
                val hits = TacticalGridEngine.splitMultiHitDamage(dmg, combo.hitCount)
                val resolvedDmg = hits.sum()
                val guardedOutcome = applyEnemyDamageWithBossGuard(
                    enemy = e,
                    rawIncomingDmg = resolvedDmg,
                    bossState = workingBossState,
                    allies = allies,
                    turnNumber = state.turnNumber,
                )
                workingBossState = guardedOutcome.updatedBossState
                bossGuardLogs += guardedOutcome.logs
                bossGuardEvents += guardedOutcome.animEvents
                if (guardedOutcome.wasBlockedByInvulnerability) {
                    dmgMap[e.id] = 0
                    perHitMap[e.id] = List(combo.hitCount.coerceAtLeast(1)) { 0 }
                    enemies[eIdx] = guardedOutcome.updatedEnemy
                    return@forEach
                }

                val effectiveDmg = guardedOutcome.effectiveDamage
                dmgMap[e.id] = effectiveDmg
                perHitMap[e.id] = if (effectiveDmg == resolvedDmg) {
                    hits
                } else {
                    TacticalGridEngine.splitMultiHitDamage(effectiveDmg, combo.hitCount)
                }

                var newStatuses = StatusEffectEngine.wakeFromDamage(guardedOutcome.updatedEnemy.statuses)
                if (combo.statusEffect != null) {
                    val profile = CombatCodexCatalog.profileForEnemy(e.id, e.name)
                    val eff = CombatCodexCatalog.statusEffectivenessMultiplier(profile, combo.statusEffect, state.storyDifficulty)
                    newStatuses = StatusEffectEngine.applyStatus(newStatuses, combo.statusEffect, combo.statusDuration, eff)
                    if (combo.statusEffect in profile.hiddenWeaknesses) {
                        if (recordEnemyCodexEvent(profile.enemyKey, weakness = combo.statusEffect)) {
                            discoveredNotifications += buildWeaknessNotification(profile.enemyKey, profile.displayName, combo.statusEffect)
                        }
                    }
                }
                val updatedE = guardedOutcome.updatedEnemy.copy(statuses = newStatuses)
                if (e.isAlive && !updatedE.isAlive) {
                    val key = e.codexKey.ifBlank { CombatCodexCatalog.normalizeCodexKey(e.id, e.name) }
                    recordEnemyCodexEvent(key, defeatInc = 1, behaviorVerified = true)
                }
                enemies[eIdx] = updatedE
            }

            // Grant combo heal/shield + modest +8 Ultimate Energy to living participating Rangers
            allies.indices.forEach { aIdx ->
                val a = allies[aIdx]
                if (a.isAlive) {
                    val healMod = effectiveRangerHealMultiplier(a, state)
                    val healed = if (combo.healTeamPercent > 0f) min(a.maxHp, a.hp + (a.maxHp * combo.healTeamPercent * healMod).roundToInt()) else a.hp
                    val statuses = if (combo.grantShield && a.statuses.none { it.type == StatusEffectType.GRID_SUPPRESSION }) {
                        StatusEffectEngine.applyStatus(a.statuses, StatusEffectType.SHIELD, 2)
                    } else a.statuses
                    val suppressed = a.statuses.any { it.type == StatusEffectType.GRID_SUPPRESSION }
                    val ultBonus = UltimateEnergyEngine.gainFromComboParticipation(suppressed)
                    allies[aIdx] = a.copy(
                        hp = healed,
                        statuses = statuses,
                        ultimateEnergy = (a.ultimateEnergy + ultBonus).coerceAtMost(UltimateEnergyEngine.MAX_ULT_ENERGY),
                    )
                }
            }

            val comboAbility = GameCatalog.toAbility(combo)
            val hitNote = if (combo.hitCount > 1) " (${combo.hitCount}x HIT)" else ""
            _battleState.value = state.copy(
                allies = allies,
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                comboGauge = 0,
                comboUseCount = state.comboUseCount + 1,
                activeCombo = combo,
                isAnimating = true,
                weaknessNotifications = enqueueWeaknessNotifications(state.weaknessNotifications, discoveredNotifications),
                combatLog = bossGuardLogs.reversed() +
                    listOf("COMBO UNLEASHED! ${combo.name}$hitNote dealt ${dmgMap.values.sum()} DMG (+Ult Energy)!") +
                    state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.COMBO,
                    comboStyle = combo.vfxStyle,
                    attackerId = attacker.id,
                    targetIds = targets.map { enemies[it].id },
                    primaryColor = combo.primaryColor,
                    secondaryColor = combo.secondaryColor,
                    bannerTitle = "COMBO: ${combo.name}!",
                    animationResourceName = comboAbility.animationResourceName,
                    abilityName = comboAbility.name,
                    abilityEffectType = comboAbility.effectTypeEnum(),
                    damageNumbers = dmgMap,
                    hitCount = combo.hitCount,
                    perHitDamages = perHitMap,
                    isCrit = true,
                ),
            )
            combatDelay(1680L)
            advanceAfterPlayerAction()
        }
    }

    fun callPvpZordStrike() {
        val state = _battleState.value ?: return
        val allowedMode = state.mode == BattleMode.PVP ||
            (state.mode == BattleMode.MISSION && state.campaignZordOptionEnabled)
        if (!state.isPlayerTurn || state.isAnimating || state.zordGauge < 100 || !allowedMode) return
        val safePvpZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = state.activeZordId,
            activeSquadIds = state.participatingSquadIds,
            ownedZords = activeOwnedZords,
        )
        val zordDef = GameCatalog.getZord(safePvpZordId) ?: GameCatalog.zords.first()
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        val ownedZord = activeOwnedZords.find { it.zordId == zordDef.id }
        val zordEffectiveStats = buildZordUnit(zordDef.id, ownedZord, isAlly = true).nineStats

        viewModelScope.launch {
            val enemies = state.enemies.toMutableList()
            val dmgMap = mutableMapOf<String, Int>()
            var workingBossState = state.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()
            val aliveTargets = enemies.indices.filter { enemies[it].isAlive }
            aliveTargets.forEach { eIdx ->
                val e = enemies[eIdx]
                val hasBreak = e.statuses.any { it.type == StatusEffectType.ARMOR_BREAK }
                val hasShield = e.statuses.any { it.type == StatusEffectType.SHIELD }
                val dmg = DamageFormulaEngine.calculateDamage(
                    category = DamageCategory.SPECIAL_GRID,
                    attackerStats = zordEffectiveStats,
                    defenderStats = e.nineStats,
                    skillMultiplier = 0.95f,
                    additiveDefenseDeltaPct = if (hasBreak) -0.30f else 0f,
                    additiveDamageDeltaPct = if (hasShield) -0.30f else 0f,
                    isCrit = false,
                ).coerceAtLeast(135)
                val guardedOutcome = applyEnemyDamageWithBossGuard(
                    enemy = e,
                    rawIncomingDmg = dmg,
                    bossState = workingBossState,
                    allies = state.allies,
                    turnNumber = state.turnNumber,
                )
                workingBossState = guardedOutcome.updatedBossState
                bossGuardLogs += guardedOutcome.logs
                bossGuardEvents += guardedOutcome.animEvents
                dmgMap[e.id] = guardedOutcome.effectiveDamage
                val updatedE = if (guardedOutcome.wasBlockedByInvulnerability) {
                    guardedOutcome.updatedEnemy
                } else {
                    guardedOutcome.updatedEnemy.copy(
                        statuses = StatusEffectEngine.applyStatus(
                            existing = StatusEffectEngine.wakeFromDamage(guardedOutcome.updatedEnemy.statuses),
                            type = StatusEffectType.BURN,
                            duration = 2,
                        ),
                    )
                }
                if (e.isAlive && !updatedE.isAlive) {
                    val key = e.codexKey.ifBlank { CombatCodexCatalog.normalizeCodexKey(e.id, e.name) }
                    recordEnemyCodexEvent(key, defeatInc = 1, behaviorVerified = true)
                }
                enemies[eIdx] = updatedE
            }

            _battleState.value = state.copy(
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                zordGauge = 0,
                isAnimating = true,
                combatLog = bossGuardLogs.reversed() +
                    listOf("EQUIPPED ZORD SUPPORT! ${zordDef.name} fired ${zordDef.beamCannon.name} (${dmgMap.values.sum()} DMG)!") +
                    state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.ZORD_BEAM,
                    attackerId = attacker.id,
                    targetIds = aliveTargets.map { enemies[it].id },
                    primaryColor = zordDef.color,
                    secondaryColor = zordDef.accentColor,
                    bannerTitle = "ZORD SUPPORT: ${zordDef.name}!",
                    abilityName = zordDef.beamCannon.name,
                    damageNumbers = dmgMap,
                    isCrit = true,
                ),
            )
            combatDelay(1260L)
            advanceAfterPlayerAction()
        }
    }

    /**
     * Activates an interactive battlefield object when present on Expert / Nightmare hazards
     * (never present on StoryDifficulty.NORMAL).
     */
    fun activateZordArenaObject() {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null || !state.inZordPhase) return
        val hazard = state.activeArenaHazard ?: return
        if (!hazard.hasInteractiveObject || state.hazardInteractiveUsedThisTurn) return
        val zordUnit = state.allies.firstOrNull() ?: return
        val enemies = state.enemies.toMutableList()
        val targetIdx = resolveTargetIndex(enemies, state.selectedTargetIndex)
        val boss = enemies.getOrNull(targetIdx) ?: return

        val repairedAllies = state.allies.map { zUnit ->
            val repairedComponents = zUnit.battleComponents.map { comp ->
                comp.copy(integrity = (comp.integrity + 28).coerceAtMost(100))
            }
            zUnit.copy(battleComponents = repairedComponents)
        }
        val isOrbitalRelay = "plasma" in hazard.id
        val relayDamage = if (isOrbitalRelay) max(65, (boss.maxHp * 0.08f).roundToInt()) else 0
        val staggerBonus = if (isOrbitalRelay) 36 else 24
        val guardedOutcome = applyEnemyDamageWithBossGuard(
            enemy = boss,
            rawIncomingDmg = relayDamage,
            bossState = state.machineBossState,
            allies = repairedAllies,
            turnNumber = state.turnNumber,
        )
        val effectiveRelayDmg = guardedOutcome.effectiveDamage
        val nextStagger = (guardedOutcome.updatedEnemy.staggerMeter + staggerBonus).coerceAtMost(guardedOutcome.updatedEnemy.maxStagger)
        val triggersStagger = nextStagger >= guardedOutcome.updatedEnemy.maxStagger
        val updatedBoss = guardedOutcome.updatedEnemy.copy(
            staggerMeter = nextStagger,
            isStaggered = guardedOutcome.updatedEnemy.isStaggered || triggersStagger,
        )
        enemies[targetIdx] = updatedBoss
        val logMsg = if (isOrbitalRelay) {
            "ORBITAL RELAY OVERLOAD! Redirected ${hazard.name} onto ${boss.name} for $effectiveRelayDmg DMG (+$staggerBonus Stagger)!"
        } else {
            "COOLANT PYLON ACTIVATED! Restored battle component integrity (+28%) & rattled ${boss.name} (+$staggerBonus Stagger)!"
        }
        _battleState.value = state.copy(
            allies = repairedAllies,
            enemies = enemies,
            machineBossState = guardedOutcome.updatedBossState,
            prompt3AnimEvents = (state.prompt3AnimEvents + guardedOutcome.animEvents).takeLast(24),
            hazardInteractiveUsedThisTurn = true,
            combatLog = guardedOutcome.logs.reversed() + listOf(logMsg) + state.combatLog,
        )
    }

    /**
     * Switches the active deployed Zord during a Multi-Zord battle.
     */
    fun selectActiveZordAlly(index: Int) {
        val state = _battleState.value ?: return
        if (!state.inZordPhase || !state.isPlayerTurn || state.isAnimating || state.result != null) return
        if (index in state.allies.indices && state.allies[index].isAlive) {
            _battleState.value = state.copy(activeAllyIndex = index)
        }
    }

    /**
     * Combines compatible deployed Zords (strictly <= 3 components; 5-component Megazords excluded)
     * when the Zord Fusion Meter reaches 100%.
     */
    fun triggerZordFusion() {
        val state = _battleState.value ?: return
        if (!state.inZordPhase || !state.isPlayerTurn || state.isAnimating || state.result != null) return
        if (state.fusedCombinationId != null || state.zordFusionMeter < ZordFusionCatalog.MAX_FUSION_METER) return
        val spec = ZordFusionCatalog.findAvailableFusion(state.allies) ?: return

        val componentsToFuse = state.allies.filter { it.isAlive && it.id in spec.componentZordIds }
        if (componentsToFuse.size < 2 || componentsToFuse.size > ZordFusionCatalog.MAX_FUSION_COMPONENTS) return
        val remainingAllies = state.allies.filterNot { it.id in spec.componentZordIds }

        viewModelScope.launch {
            val avgHpRatio = componentsToFuse
                .map { it.hp.toFloat() / it.maxHp.coerceAtLeast(1).toFloat() }
                .average()
                .toFloat()
                .coerceIn(0.15f, 1.0f)
            val combinedMaxHp = (componentsToFuse.sumOf { it.maxHp } * spec.multiplierHp).roundToInt().coerceAtLeast(500)
            val combinedHp = (combinedMaxHp * avgHpRatio).roundToInt().coerceIn(1, combinedMaxHp)
            val combinedAtk = (componentsToFuse.maxOf { it.atk } * spec.multiplierAtk).roundToInt()
            val combinedDef = (componentsToFuse.maxOf { it.def } * spec.multiplierDef).roundToInt()
            val combinedRangedAtk = (componentsToFuse.maxOf { it.rangedAtk } * spec.multiplierAtk).roundToInt()
            val combinedRangedDef = (componentsToFuse.maxOf { it.rangedDef } * spec.multiplierDef).roundToInt()
            val combinedSpecialAtk = (componentsToFuse.maxOf { it.specialAtk } * spec.multiplierAtk).roundToInt()
            val combinedSpecialDef = (componentsToFuse.maxOf { it.specialDef } * spec.multiplierDef).roundToInt()
            val combinedSpd = componentsToFuse.maxOf { it.spd } + spec.speedBonus
            val combinedProfile = ZordCombatReworkCatalog.profileFor(spec.visualUnitId)
            val pooledEp = (componentsToFuse.sumOf { it.ep } + 25).coerceIn(0, combinedProfile.maxEnergy)
            val bonusShield = (combinedMaxHp * 0.16f).roundToInt()

            val fusedUnit = CombatUnit(
                id = spec.visualUnitId,
                name = spec.displayName,
                isAlly = true,
                isZord = true,
                isGiant = true,
                hp = combinedHp,
                maxHp = combinedMaxHp,
                ep = pooledEp,
                maxEp = combinedProfile.maxEnergy,
                atk = combinedAtk,
                def = combinedDef,
                spd = combinedSpd,
                accuracy = componentsToFuse.maxOf { it.accuracy },
                rangedAtk = combinedRangedAtk,
                rangedDef = combinedRangedDef,
                specialAtk = combinedSpecialAtk,
                specialDef = combinedSpecialDef,
                primaryColor = spec.primaryColor,
                accentColor = spec.accentColor,
                season = componentsToFuse.first().season,
                zordFinisherBonusPct = componentsToFuse.maxOf { it.zordFinisherBonusPct } + 0.15f,
                zordPassiveChargePerTurn = componentsToFuse.maxOf { it.zordPassiveChargePerTurn } + 6,
                archetypeProfile = ArchetypeCatalog.profileForZord(spec.visualUnitId),
                isMegazord = true,
                zordMoves = combinedProfile.moves,
                allowedClassifications = combinedProfile.availableClassifications,
                battleComponents = ZordComponentCatalog.freshBattleComponents(spec.visualUnitId),
                barrierShieldHp = componentsToFuse.sumOf { it.barrierShieldHp } + bonusShield,
                equippedAuraId = activeProfileSnapshot?.let {
                    com.example.model.ProfileCatalog.effectiveAuraForZord(it, spec.visualUnitId)
                }.orEmpty(),
                gridSlot = 0,
            )

            // Zord Fusion / Separation NEVER locks or flags Ranger Mode Change telemetry
            val nextAllies = (listOf(fusedUnit) + remainingAllies)
                .mapIndexed { idx, unit -> unit.copy(gridSlot = idx.coerceIn(0, 2)) }
            val updatedZordCombos = resolveUsableZordCombos(nextAllies, spec.fusionId)
            val logMsg = "ZORD FUSION ENGAGED! ${componentsToFuse.joinToString(" + ") { it.name }} combined into ${spec.displayName}!"
            _battleState.value = state.copy(
                allies = nextAllies,
                activeAllyIndex = 0,
                zordFusionMeter = 0,
                fusedComponentZords = componentsToFuse,
                fusedCombinationId = spec.fusionId,
                multiZordComboDef = updatedZordCombos.firstOrNull() ?: state.multiZordComboDef,
                availableZordCombos = updatedZordCombos,
                isAnimating = true,
                combatLog = listOf(logMsg) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.MODE_CHANGE,
                    attackerId = fusedUnit.id,
                    targetIds = listOf(fusedUnit.id),
                    primaryColor = spec.primaryColor,
                    secondaryColor = spec.accentColor,
                    bannerTitle = "ZORD FUSION: ${spec.displayName.uppercase()}!",
                    abilityName = spec.displayName,
                    vfxEffectId = "vfx_summon_power_activation",
                    archetype = fusedUnit.archetypeProfile.primary,
                    isZordSummon = true,
                ),
            )
            combatDelay(1150L)
            val refreshed = _battleState.value ?: return@launch
            _battleState.value = refreshed.copy(
                isAnimating = false,
                activeVfx = null,
                isPlayerTurn = true,
            )
        }
    }

    /**
     * Separates an active fused Zord back into its individual component Zords during combat,
     * applying representative proportional damage sustained while fused.
     */
    fun separateFusedZord(onDefeatSeparation: Boolean = false) {
        val state = _battleState.value ?: return
        if (!state.inZordPhase || state.fusedCombinationId == null || state.fusedComponentZords.isEmpty()) return
        val fusedSpec = ZordFusionCatalog.allFusionSpecs.find { it.fusionId == state.fusedCombinationId }
        val fusedIdx = state.allies.indexOfFirst { u ->
            u.id == fusedSpec?.visualUnitId || ZordCombinationCatalog.getCombination(u.id) != null
        }.let { if (it >= 0) it else 0 }
        val fusedUnit = state.allies.getOrNull(fusedIdx) ?: return
        val sep = ZordFusionCatalog.separateWithRepresentativeDamage(
            fusedUnit = fusedUnit,
            preservedComponents = state.fusedComponentZords,
            onDefeatSeparation = onDefeatSeparation,
        )
        val restoredAllies = (
            state.allies.take(fusedIdx) +
                sep.restoredComponents +
                state.allies.drop(fusedIdx + 1)
            ).mapIndexed { idx, unit -> unit.copy(gridSlot = idx.coerceIn(0, 2)) }
        val restoredZordCombos = resolveUsableZordCombos(restoredAllies, null)
        val compSummary = sep.restoredComponents.joinToString(", ") { "${it.name} (${it.hp}/${it.maxHp} HP)" }
        val logMsg = if (onDefeatSeparation) {
            "FUSION OVERLOAD! ${fusedUnit.name} forced to separate -> $compSummary!"
        } else {
            "ZORD SEPARATION! ${fusedUnit.name} split back into $compSummary!"
        }
        _battleState.value = state.copy(
            allies = restoredAllies,
            activeAllyIndex = 0,
            zordFusionMeter = 0,
            fusedComponentZords = emptyList(),
            fusedCombinationId = null,
            multiZordComboDef = restoredZordCombos.firstOrNull(),
            availableZordCombos = restoredZordCombos,
            combatLog = listOf(logMsg) + state.combatLog,
        )
    }

    /**
     * Deploys a Carrier Zord's approved Megazord/Zord into battle once its Carrier Deployment Meter
     * reaches 100% with a complete pre-battle Carrier formation.
     * - Applies the Carrier's predefined formation bonus strictly ONCE to the deployed Zord.
     * - Switches Carrier sprite to its open/empty Max Carrier bay form.
     * - Both Carrier and deployed Zord act independently and are independently targetable.
     */
    fun deployCarrierZord() {
        val state = _battleState.value ?: return
        if (!state.inZordPhase || !state.isPlayerTurn || state.isAnimating || state.result != null) return
        val carrierIdx = state.activeAllyIndex
            .takeIf { it in state.allies.indices && CarrierBattleEngine.canDeployFromCarrier(state.allies[it]) }
            ?: state.allies.indexOfFirst { CarrierBattleEngine.canDeployFromCarrier(it) }
        if (carrierIdx < 0) return
        val carrier = state.allies[carrierIdx]
        val spec = CarrierZordCatalog.specFor(carrier.id) ?: return
        val deployableId = carrier.carrierDeployableZordId ?: return
        val configs = CarrierZordCatalog.loadAllConfigurations(activeProfileSnapshot?.carrierConfigurations.orEmpty())
        val bonus = CarrierZordCatalog.activeBonusFor(carrier.id, configs, activeOwnedZords)
            ?: spec.formationBonuses.lastOrNull { it.isCompleteFormation }

        val deployDef = GameCatalog.getZord(deployableId) ?: return
        val ownedDeploy = activeOwnedZords.find { it.zordId == deployableId }
        val cockpitPassive = ZordSynergyCatalog.evaluatePassive(deployDef, activeSquadIds)
        val builtRaw = buildZordUnit(
            zordId = deployableId,
            owned = ownedDeploy,
            isAlly = true,
            passive = cockpitPassive,
        )
        val builtWithBonus = if (bonus != null) {
            CarrierBattleEngine.applyFormationBonusOnce(builtRaw, bonus)
        } else {
            builtRaw
        }.copy(
            gridSlot = state.allies.size.coerceIn(0, 2),
            deployedFromCarrierId = carrier.id,
            carrierRetreatAvailable = true,
            ep = 40.coerceAtMost(builtRaw.maxEp),
        )

        val updatedCarrier = carrier.copy(
            zordFormId = CarrierBattleEngine.MAX_CARRIER_EMPTY_FORM_ID,
            carrierDeploymentMeter = 0,
            carrierDeployedChildUnitId = builtWithBonus.id,
            name = "${spec.displayName} (MAX CARRIER)",
        )
        val nextAllies = state.allies.toMutableList()
        nextAllies[carrierIdx] = updatedCarrier
        nextAllies.add(builtWithBonus)
        val refreshedZordCombos = resolveUsableZordCombos(nextAllies, state.fusedCombinationId)
        val bonusNote = bonus?.let { " [${it.title}: ${it.summaryText}]" }.orEmpty()
        val logMsg = "MAX CARRIER DEPLOYMENT! ${spec.displayName} launches ${builtWithBonus.name} into battle!$bonusNote"

        viewModelScope.launch {
            _battleState.value = state.copy(
                allies = nextAllies,
                activeAllyIndex = nextAllies.lastIndex,
                availableZordCombos = refreshedZordCombos,
                multiZordComboDef = refreshedZordCombos.firstOrNull(),
                isAnimating = true,
                combatLog = listOf(logMsg) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.MODE_CHANGE,
                    attackerId = carrier.id,
                    targetIds = listOf(builtWithBonus.id),
                    primaryColor = spec.accentColor,
                    secondaryColor = spec.secondaryColor,
                    bannerTitle = "MAX CARRIER DEPLOY: ${builtWithBonus.name}!",
                    abilityName = bonus?.title ?: "Carrier Deployment",
                    vfxEffectId = "vfx_summon_power_activation",
                    isZordSummon = true,
                ),
            )
            combatDelay(1100L)
            val refreshed = _battleState.value ?: return@launch
            _battleState.value = refreshed.copy(
                isAnimating = false,
                activeVfx = null,
                isPlayerTurn = true,
            )
        }
    }

    /**
     * Recalls/retreats a Carrier-deployed Zord cleanly back into its Carrier bay.
     * The Carrier's predefined formation bonus remains active for the remainder of the battle
     * and is NEVER applied twice on future re-deployments.
     */
    fun retreatCarrierDeployedZord() {
        val state = _battleState.value ?: return
        if (!state.inZordPhase || !state.isPlayerTurn || state.isAnimating || state.result != null) return
        val childIdx = state.activeAllyIndex
            .takeIf { it in state.allies.indices && CarrierBattleEngine.canRetreatDeployedZord(state.allies, state.allies[it]) }
            ?: state.allies.indexOfFirst { CarrierBattleEngine.canRetreatDeployedZord(state.allies, it) }
        if (childIdx < 0) return
        val child = state.allies[childIdx]
        val parentCarrierId = child.deployedFromCarrierId ?: return
        val spec = CarrierZordCatalog.specFor(parentCarrierId)
        val blackTigerCarried = parentCarrierId == CarrierZordCatalog.TOR_ID &&
            com.example.model.SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = "zord_white_tiger_megazord",
                squadIds = activeSquadIds,
                ownedRangers = activeOwnedRangers,
                profile = activeProfileSnapshot,
            )

        val remainingAllies = state.allies
            .filterIndexed { idx, _ -> idx != childIdx }
            .mapIndexed { idx, unit ->
                val updated = if (unit.id == parentCarrierId) {
                    unit.copy(
                        carrierDeployedChildUnitId = null,
                        zordFormId = CarrierBattleEngine.resolveLoadedMaxCarrierFormId(parentCarrierId, blackTigerCarried),
                        name = "${spec?.displayName ?: unit.name} (MAX CARRIER)",
                    )
                } else {
                    unit
                }
                updated.copy(gridSlot = idx.coerceIn(0, 2))
            }
        val parentNewIdx = remainingAllies.indexOfFirst { it.id == parentCarrierId && it.isAlive }
            .takeIf { it >= 0 }
            ?: remainingAllies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        val remappedActed = state.actedAllyIndicesThisRound
            .filter { it != childIdx }
            .map { if (it > childIdx) it - 1 else it }
            .filter { it in remainingAllies.indices }
            .toSet()
        val refreshedZordCombos = resolveUsableZordCombos(remainingAllies, state.fusedCombinationId)
        val logMsg = "CARRIER RECALL! ${child.name} docks back inside ${spec?.displayName ?: "Carrier"} (Formation Bonus remains active)."

        _battleState.value = state.copy(
            allies = remainingAllies,
            activeAllyIndex = parentNewIdx,
            actedAllyIndicesThisRound = remappedActed,
            availableZordCombos = refreshedZordCombos,
            multiZordComboDef = refreshedZordCombos.firstOrNull(),
            combatLog = listOf(logMsg) + state.combatLog,
        )
    }

    /**
     * Executes the dedicated Carrier-Assisted Ultimate available ONLY while a Carrier and its
     * approved deployed Zord are both alive on the field. Added alongside (never replacing) both
     * units' own individual Ultimates/Finishers.
     */
    fun performCarrierAssistedUltimate() {
        val state = _battleState.value ?: return
        if (!state.inZordPhase || !state.isPlayerTurn || state.isAnimating || state.result != null) return
        val activeIdx = state.activeAllyIndex.takeIf { it in state.allies.indices && state.allies[it].isAlive }
            ?: state.allies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        val activeZord = state.allies.getOrNull(activeIdx) ?: return
        val ctx = CarrierBattleEngine.activeCarrierUltContext(state.allies, activeZord) ?: return
        val (carrier, child, spec) = ctx
        val ult = spec.carrierAssistedUltimate
        if (activeZord.ep < ult.energyCost) return

        battleUnitedAttacksUsed += 1
        battleTotalPlayerActions += 1
        battleTacticalActionsUsed += 1
        battleConsecutiveHealOrGuardTurns = 0

        viewModelScope.launch {
            val enemies = state.enemies.toMutableList()
            val aliveTargetIndices = enemies.indices.filter { enemies[it].isAlive }
            if (aliveTargetIndices.isEmpty()) return@launch

            val combinedSpecialAtk = ((carrier.specialAtk + child.specialAtk) * 0.62f).roundToInt()
                .coerceAtLeast(maxOf(carrier.specialAtk, child.specialAtk))
            val combinedStats = activeZord.nineStats.copy(
                attack = maxOf(carrier.atk, child.atk),
                specialAttack = combinedSpecialAtk,
            )
            val dmgMap = mutableMapOf<String, Int>()
            var workingBossState = state.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()

            aliveTargetIndices.forEach { eIdx ->
                val e = enemies[eIdx]
                val matchup = evaluateUnitMatchup(activeZord, e)
                val rawDmg = DamageFormulaEngine.calculateDamage(
                    category = DamageCategory.SPECIAL_GRID,
                    attackerStats = combinedStats,
                    defenderStats = e.nineStats,
                    skillMultiplier = ult.multiplier,
                    additiveOffenseDeltaPct = 0.14f,
                    additiveDefenseDeltaPct = -(ult.armorPiercePct + if (ult.breaksGuard) 0.25f else 0f),
                    additiveDamageDeltaPct = activeZord.zordFinisherBonusPct + matchup.additiveDamageDelta,
                    isCrit = true,
                ).coerceAtLeast(180)
                val guarded = applyEnemyDamageWithBossGuard(
                    enemy = e,
                    rawIncomingDmg = rawDmg,
                    bossState = workingBossState,
                    allies = state.allies,
                    turnNumber = state.turnNumber,
                )
                workingBossState = guarded.updatedBossState
                bossGuardLogs += guarded.logs
                bossGuardEvents += guarded.animEvents
                val effDmg = guarded.effectiveDamage
                dmgMap[e.id] = effDmg
                if (guarded.wasBlockedByInvulnerability) {
                    enemies[eIdx] = guarded.updatedEnemy
                } else {
                    var nextStatuses = StatusEffectEngine.wakeFromDamage(guarded.updatedEnemy.statuses)
                    if (ult.inflictsBurn) {
                        nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, StatusEffectType.BURN, 2)
                    }
                    if (ult.breaksGuard) {
                        nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, StatusEffectType.ARMOR_BREAK, 2)
                    }
                    val nextStagger = (guarded.updatedEnemy.staggerMeter + 34).coerceAtMost(guarded.updatedEnemy.maxStagger)
                    enemies[eIdx] = guarded.updatedEnemy.copy(
                        statuses = nextStatuses,
                        staggerMeter = nextStagger,
                        isStaggered = nextStagger >= guarded.updatedEnemy.maxStagger,
                    )
                }
            }

            val updatedAllies = state.allies.toMutableList()
            updatedAllies[activeIdx] = activeZord.copy(
                ep = (activeZord.ep - ult.energyCost).coerceAtLeast(0),
            )
            val totalDmg = dmgMap.values.sum()
            val logMsg = "CARRIER-ASSISTED ULTIMATE! ${carrier.name} & ${child.name} unleash ${ult.name} for $totalDmg TOTAL DMG!"
            _battleState.value = state.copy(
                allies = updatedAllies,
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                raidDamageTotal = state.raidDamageTotal + totalDmg,
                carrierAssistedUltUsedCount = state.carrierAssistedUltUsedCount + 1,
                arenaDestructionLevel = (state.arenaDestructionLevel + 1).coerceAtMost(3),
                isAnimating = true,
                combatLog = bossGuardLogs.reversed() + listOf(logMsg) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.ZORD_FINISHER,
                    attackerId = carrier.id,
                    targetIds = aliveTargetIndices.map { enemies[it].id },
                    primaryColor = ult.primaryColor,
                    secondaryColor = ult.secondaryColor,
                    bannerTitle = "CARRIER ULTIMATE: ${ult.name}",
                    abilityName = ult.name,
                    damageNumbers = dmgMap,
                    isCrit = true,
                    isMegazordAttack = true,
                ),
            )
            combatDelay(1850L)
            advanceAfterPlayerAction()
        }
    }

    /**
     * Executes the Multi-Zord Team Combination Attack when 2+ compatible Zords (or a fused Zord)
     * are deployed and the active Zord has at least 25 Energy.
     */
    fun performMultiZordCombo() = performMultiZordComboById(null)

    fun performMultiZordComboById(comboId: String?) {
        val state = _battleState.value ?: return
        if (!state.inZordPhase || !state.isPlayerTurn || state.isAnimating || state.result != null) return
        val usableCombos = state.availableZordCombos.ifEmpty {
            resolveUsableZordCombos(state.allies, state.fusedCombinationId)
        }
        val combo = comboId?.takeIf { it.isNotBlank() }?.let { reqId ->
            usableCombos.firstOrNull { it.id == reqId }
        } ?: state.multiZordComboDef ?: usableCombos.firstOrNull() ?: return
        val aliveZords = state.allies.filter { it.isAlive }
        if (aliveZords.size < 2 && state.fusedCombinationId == null) return
        val activeIdx = state.activeAllyIndex.takeIf { it in state.allies.indices && state.allies[it].isAlive }
            ?: state.allies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        val activeZord = state.allies.getOrNull(activeIdx) ?: return
        val energyCost = 25
        if (activeZord.ep < energyCost) return

        battleUnitedAttacksUsed += 1
        battleTotalPlayerActions += 1
        battleTacticalActionsUsed += 1
        battleConsecutiveHealOrGuardTurns = 0

        viewModelScope.launch {
            val enemies = state.enemies.toMutableList()
            val aliveTargetIndices = enemies.indices.filter { enemies[it].isAlive }
            if (aliveTargetIndices.isEmpty()) return@launch
            val leadTargetIdx = resolveTargetIndex(enemies, state.selectedTargetIndex)
            val leadBoss = enemies[leadTargetIdx]

            val avgSpecialAtk = aliveZords.map { it.specialAtk }.average().toInt().coerceAtLeast(activeZord.specialAtk)
            val peakStats = activeZord.nineStats.copy(specialAttack = avgSpecialAtk)
            val dmgMap = mutableMapOf<String, Int>()
            var workingBossState = state.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()
            aliveTargetIndices.forEach { eIdx ->
                val e = enemies[eIdx]
                val dmg = DamageFormulaEngine.calculateDamage(
                    category = DamageCategory.SPECIAL_GRID,
                    attackerStats = peakStats,
                    defenderStats = e.nineStats,
                    skillMultiplier = combo.multiplier,
                    additiveOffenseDeltaPct = 0.14f,
                    additiveDefenseDeltaPct = if (combo.breaksGuard) -0.32f else 0f,
                    additiveDamageDeltaPct = if (e.isStaggered) 0.25f else 0f,
                    isCrit = true,
                ).coerceAtLeast(180)
                val guardedOutcome = applyEnemyDamageWithBossGuard(
                    enemy = e,
                    rawIncomingDmg = dmg,
                    bossState = workingBossState,
                    allies = state.allies,
                    turnNumber = state.turnNumber,
                )
                workingBossState = guardedOutcome.updatedBossState
                bossGuardLogs += guardedOutcome.logs
                bossGuardEvents += guardedOutcome.animEvents
                dmgMap[e.id] = guardedOutcome.effectiveDamage

                if (guardedOutcome.wasBlockedByInvulnerability) {
                    enemies[eIdx] = guardedOutcome.updatedEnemy
                    return@forEach
                }

                var nextStatuses = StatusEffectEngine.wakeFromDamage(guardedOutcome.updatedEnemy.statuses)
                if (combo.inflictsBurn) {
                    nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, StatusEffectType.BURN, 2)
                    battleStatusAppliedCount += 1
                }
                if (combo.breaksGuard) {
                    nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, StatusEffectType.ARMOR_BREAK, 2)
                    battleStatusAppliedCount += 1
                }
                val nextStagger = if (guardedOutcome.updatedEnemy.isStaggered) 0 else (guardedOutcome.updatedEnemy.staggerMeter + 34).coerceAtMost(guardedOutcome.updatedEnemy.maxStagger)
                val triggersStagger = !guardedOutcome.updatedEnemy.isStaggered && nextStagger >= guardedOutcome.updatedEnemy.maxStagger
                enemies[eIdx] = guardedOutcome.updatedEnemy.copy(
                    statuses = nextStatuses,
                    staggerMeter = nextStagger,
                    isStaggered = triggersStagger,
                )
            }
            val totalDmg = dmgMap.values.sum()

            val updatedAllies = state.allies.mapIndexed { idx, zUnit ->
                if (!zUnit.isAlive) {
                    zUnit
                } else {
                    val heal = (zUnit.maxHp * combo.healSquadPct).roundToInt()
                    val shield = (zUnit.maxHp * combo.shieldSquadPct).roundToInt()
                    val nextEp = if (idx == activeIdx) (zUnit.ep - energyCost).coerceAtLeast(0) else zUnit.ep
                    zUnit.copy(
                        hp = min(zUnit.maxHp, zUnit.hp + heal),
                        ep = nextEp,
                        barrierShieldHp = (zUnit.barrierShieldHp + shield).coerceAtMost((zUnit.maxHp * 0.50f).roundToInt()),
                    )
                }
            }
            val nextFusion = if (state.fusedCombinationId == null && ZordFusionCatalog.findAvailableFusion(updatedAllies) != null) {
                (state.zordFusionMeter + ZordFusionCatalog.METER_ON_ACTION).coerceAtMost(ZordFusionCatalog.MAX_FUSION_METER)
            } else {
                state.zordFusionMeter
            }

            _battleState.value = state.copy(
                allies = updatedAllies,
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                zordFusionMeter = nextFusion,
                raidDamageTotal = state.raidDamageTotal + totalDmg,
                isAnimating = true,
                arenaDestructionLevel = (state.arenaDestructionLevel + 1).coerceAtMost(3),
                combatLog = bossGuardLogs.reversed() +
                    listOf("MULTI-ZORD COMBO! ${combo.name} dealt $totalDmg DMG (+Squad Shield & Heal)!") +
                    state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.ZORD_FINISHER,
                    attackerId = activeZord.id,
                    targetIds = aliveTargetIndices.map { enemies[it].id }.ifEmpty { listOf(leadBoss.id) },
                    primaryColor = combo.primaryColor,
                    secondaryColor = combo.secondaryColor,
                    bannerTitle = "MULTI-ZORD COMBO: ${combo.name.uppercase()}",
                    abilityName = combo.name,
                    damageNumbers = dmgMap,
                    isCrit = true,
                    isMegazordAttack = true,
                ),
            )
            combatDelay(1650L)
            advanceAfterPlayerAction()
        }
    }

    /**
     * Legacy entry point preserved for timeout/auto-battle callers, forwarding cleanly to [performZordAction].
     */
    fun performZordAttack(attackType: ZordAttackType) {
        val state = _battleState.value ?: return
        val activeIdx = state.activeAllyIndex.takeIf { it in state.allies.indices && state.allies[it].isAlive }
            ?: state.allies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        val zordUnit = state.allies.getOrNull(activeIdx) ?: return
        val usesMegazordKeys = zordUnit.zordMoves.any { it.actionKey == "physical" } ||
            (zordUnit.zordMoves.isEmpty() && zordUnit.isMegazord)
        val actionKey = if (usesMegazordKeys) {
            when (attackType) {
                ZordAttackType.PHYSICAL_STRIKE -> "physical"
                ZordAttackType.BEAM_CANNON -> "special"
                ZordAttackType.MEGAZORD_FINISHER -> "finisher"
            }
        } else {
            when (attackType) {
                ZordAttackType.PHYSICAL_STRIKE -> "primary"
                ZordAttackType.BEAM_CANNON -> "secondary"
                ZordAttackType.MEGAZORD_FINISHER -> "signature"
            }
        }
        performZordAction(actionKey)
    }

    /**
     * Executes Zord / Megazord actions under the Quick / Heavy / Guard Tactical Move System:
     * - Individual Zords: strictly 3 moves ("primary", "secondary", "signature"), 2 of 3 classifications, 80 EN cap.
     * - Megazords & Rank-100 Combos: strictly 4 moves ("physical", "special", "defense", "finisher"), all 3 classifications, 120 EN cap.
     * - Enemy move classification is determined strictly at resolution time (never telegraphed in advance).
     */
    fun performZordAction(actionKey: String) {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null || !state.inZordPhase) return
        val activeIdx = state.activeAllyIndex.takeIf { it in state.allies.indices && state.allies[it].isAlive }
            ?: state.allies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        val zordUnit = state.allies.getOrNull(activeIdx) ?: return
        if (zordUnit.statuses.any { it.type == StatusEffectType.STUN || it.type == StatusEffectType.SLEEP }) return
        val profile = ZordCombatReworkCatalog.profileFor(zordUnit.id, zordUnit.zordFormId)
        val moveDef = zordUnit.zordMoves.find { it.actionKey == actionKey }
            ?: profile.moveForActionKey(actionKey)
            ?: return
        if (zordUnit.ep < moveDef.energyCost) return
        battleTotalPlayerActions += 1
        if (moveDef.role != ZordMoveSlotRole.STANDARD || moveDef.energyCost > 0) {
            battleTacticalActionsUsed += 1
        }
        if (moveDef.role == ZordMoveSlotRole.DEFENSE) {
            battleConsecutiveHealOrGuardTurns += 1
            battleZeroDamageTurns += 1
        } else {
            battleConsecutiveHealOrGuardTurns = 0
        }

        val enemies = state.enemies.toMutableList()
        val targetIdx = resolveTargetIndex(enemies, state.selectedTargetIndex)
        val boss = enemies[targetIdx]

        // Hidden Enemy Move selected strictly at resolution time (zero advance telegraphing)
        val enemyMove = EnemyZordCombatCatalog.pickMoveForResolution(
            enemyId = boss.id,
            enemyName = boss.name,
            turnNumber = state.turnNumber,
            difficulty = state.storyDifficulty,
            lastEnemyMoveId = lastEnemyZordMoveId,
        )
        pendingEnemyZordMove = enemyMove
        lastEnemyZordMoveId = enemyMove.id

        val clashOutcome = ZordMatchupEngine.evaluate(moveDef.classification, enemyMove.classification)
        val impairments = ZordComponentCatalog.evaluateImpairments(zordUnit.battleComponents)
        val isFinisher = moveDef.role == ZordMoveSlotRole.FINISHER || moveDef.megazordCategory == MegazordActionCategory.FINISHER
        val isDefenseMove = moveDef.role == ZordMoveSlotRole.DEFENSE || moveDef.megazordCategory == MegazordActionCategory.DEFENSE
        val vfxKind = when {
            isFinisher -> VfxKind.ZORD_FINISHER
            moveDef.damageCategory == DamageCategory.SPECIAL_GRID ||
                moveDef.damageCategory == DamageCategory.RANGED ||
                moveDef.role == ZordMoveSlotRole.SIGNATURE ||
                moveDef.role == ZordMoveSlotRole.SPECIAL -> VfxKind.ZORD_BEAM
            else -> VfxKind.ZORD_PHYSICAL
        }

        viewModelScope.launch {
            val archetypeMatchup = evaluateUnitMatchup(zordUnit, boss)
            var finalDmg = 0
            var nextBossStatuses = boss.statuses
            var nextBossStagger = boss.staggerMeter
            var bossIsStaggered = boss.isStaggered
            var workingBossState = state.machineBossState
            val bossGuardLogs = mutableListOf<String>()
            val bossGuardEvents = mutableListOf<Prompt3AnimEventRecord>()
            var blockedByInvuln = false

            val shieldGain = if (moveDef.shieldPercent > 0f) {
                max(80, (zordUnit.maxHp * moveDef.shieldPercent * impairments.defenseShieldScale).roundToInt())
            } else {
                0
            }

            if (!isDefenseMove) {
                val morphCritPenalty = if (zordUnit.statuses.any { it.type == StatusEffectType.MORPH_DISRUPTION }) 10 else 0
                val critChance = (
                    20 +
                        archetypeMatchup.critChanceDeltaPct +
                        (if (clashOutcome == ZordMatchupOutcome.ADVANTAGE) 12 else 0) -
                        morphCritPenalty
                    ).coerceIn(5, 75)
                val isCrit = isFinisher || (0..99).random() < critChance

                val hasAtkUp = zordUnit.statuses.any { it.type == StatusEffectType.ATK_UP }
                val weakenPenalty = zordUnit.statuses.firstOrNull { it.type == StatusEffectType.WEAKEN }
                    ?.let { (0.22f * it.effectiveness).coerceIn(0.08f, 0.32f) } ?: 0f
                val morphPenalty = if (zordUnit.statuses.any { it.type == StatusEffectType.MORPH_DISRUPTION }) 0.14f else 0f
                val additiveZordOffenseDelta =
                    (if (hasAtkUp) 0.22f else 0f) -
                        weakenPenalty -
                        morphPenalty +
                        (impairments.attackMultiplier - 1f)

                val additiveZordDamageDelta =
                    (if (isFinisher) zordUnit.zordFinisherBonusPct else 0f) +
                        (clashOutcome.damageMultiplier - 1f) +
                        (if (boss.isStaggered) 0.28f else 0f) +
                        archetypeMatchup.additiveDamageDelta +
                        (if (boss.statuses.any { it.type == StatusEffectType.SHIELD }) -0.30f else 0f)

                val bossArmorBreak = boss.statuses.firstOrNull { it.type == StatusEffectType.ARMOR_BREAK }
                    ?.let { (0.35f * it.effectiveness).coerceIn(0.15f, 0.48f) } ?: 0f
                val bossHasDefUp = boss.statuses.any { it.type == StatusEffectType.DEF_UP }
                val additiveBossDefDelta =
                    (if (bossHasDefUp) 0.22f else 0f) +
                        (if (moveDef.breaksGuard) -0.30f else 0f) -
                        bossArmorBreak -
                        moveDef.armorPiercePct

                val rawZordDmg = DamageFormulaEngine.calculateDamage(
                    category = moveDef.damageCategory,
                    attackerStats = zordUnit.nineStats,
                    defenderStats = boss.nineStats,
                    skillMultiplier = moveDef.multiplier,
                    additiveOffenseDeltaPct = additiveZordOffenseDelta,
                    additiveDefenseDeltaPct = additiveBossDefDelta,
                    additiveDamageDeltaPct = additiveZordDamageDelta,
                    isCrit = isCrit,
                ).coerceAtLeast(85)

                val guardedOutcome = applyEnemyDamageWithBossGuard(
                    enemy = boss,
                    rawIncomingDmg = rawZordDmg,
                    bossState = workingBossState,
                    allies = state.allies,
                    turnNumber = state.turnNumber,
                )
                workingBossState = guardedOutcome.updatedBossState
                bossGuardLogs += guardedOutcome.logs
                bossGuardEvents += guardedOutcome.animEvents
                blockedByInvuln = guardedOutcome.wasBlockedByInvulnerability
                finalDmg = guardedOutcome.effectiveDamage

                if (blockedByInvuln) {
                    enemies[targetIdx] = guardedOutcome.updatedEnemy
                } else {
                    nextBossStatuses = StatusEffectEngine.wakeFromDamage(guardedOutcome.updatedEnemy.statuses)
                    val bossCodexProfile = CombatCodexCatalog.profileForEnemy(boss.id, boss.name)
                    if (moveDef.inflictsBurn && rollStatusInflict(archetypeMatchup)) {
                        val eff = CombatCodexCatalog.statusEffectivenessMultiplier(
                            bossCodexProfile,
                            StatusEffectType.BURN,
                            state.storyDifficulty,
                        )
                        nextBossStatuses = StatusEffectEngine.applyStatus(nextBossStatuses, StatusEffectType.BURN, 2, eff)
                        battleStatusAppliedCount += 1
                    }
                    if (moveDef.breaksGuard && rollStatusInflict(archetypeMatchup)) {
                        val eff = CombatCodexCatalog.statusEffectivenessMultiplier(
                            bossCodexProfile,
                            StatusEffectType.ARMOR_BREAK,
                            state.storyDifficulty,
                        )
                        nextBossStatuses = StatusEffectEngine.applyStatus(nextBossStatuses, StatusEffectType.ARMOR_BREAK, 2, eff)
                        battleStatusAppliedCount += 1
                    }

                    val baseMoveStagger = clashOutcome.staggerGain + (if (isFinisher) 28 else if (moveDef.energyCost > 0) 14 else 6)
                    val moveStagger = (baseMoveStagger * impairments.staggerMultiplier).roundToInt().coerceAtLeast(4)
                    if (guardedOutcome.updatedEnemy.isStaggered) {
                        nextBossStagger = 0
                        bossIsStaggered = false
                    } else {
                        nextBossStagger = (guardedOutcome.updatedEnemy.staggerMeter + moveStagger).coerceAtMost(guardedOutcome.updatedEnemy.maxStagger)
                        bossIsStaggered = nextBossStagger >= guardedOutcome.updatedEnemy.maxStagger
                    }
                    enemies[targetIdx] = guardedOutcome.updatedEnemy.copy(
                        statuses = nextBossStatuses,
                        staggerMeter = nextBossStagger,
                        isStaggered = bossIsStaggered,
                    )
                }
            }

            // Energy generation scaled by clash outcome, Reactor Integrity impairment, & Energy Disruption
            val preImpairEnergyGain = when {
                isDefenseMove -> moveDef.baseEnergyGain + if (clashOutcome == ZordMatchupOutcome.ADVANTAGE) 6 else 0
                clashOutcome == ZordMatchupOutcome.ADVANTAGE -> moveDef.baseEnergyGain + clashOutcome.energyGainBonus + (state.zordPassive?.bonusChargePerTurn ?: 0)
                clashOutcome == ZordMatchupOutcome.NEUTRAL -> moveDef.baseEnergyGain + (state.zordPassive?.bonusChargePerTurn ?: 0) / 2
                else -> 0
            }
            val energyDisrupted = zordUnit.statuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }
            val energyGainMod = impairments.energyGainMultiplier * (if (energyDisrupted) 0.55f else 1.0f)
            val rawEnergyGain = (preImpairEnergyGain * energyGainMod).roundToInt().coerceAtLeast(0)
            val nextEnergy = (zordUnit.ep - moveDef.energyCost + rawEnergyGain).coerceIn(0, zordUnit.maxEp)

            val stabilizedComponents = if (moveDef.stabilizesComponent && zordUnit.battleComponents.isNotEmpty()) {
                val lowestIdx = zordUnit.battleComponents.indices.minByOrNull { zordUnit.battleComponents[it].integrity } ?: 0
                zordUnit.battleComponents.mapIndexed { idx, c ->
                    if (idx == lowestIdx) c.copy(integrity = (c.integrity + 30).coerceAtMost(100)) else c
                }
            } else {
                zordUnit.battleComponents
            }

            val isSigOrFin = moveDef.role == ZordMoveSlotRole.SIGNATURE || moveDef.role == ZordMoveSlotRole.FINISHER
            val zordChargeDelta = if (isSigOrFin) {
                ZordModeChangeCatalog.CHARGE_ON_SIGNATURE
            } else {
                ZordModeChangeCatalog.CHARGE_ON_ACTION
            }
            val updatedZord = CarrierBattleEngine.chargeCarrierMeter(
                unit = addModeChangeCharge(
                    zordUnit.copy(
                        ep = nextEnergy,
                        barrierShieldHp = if (shieldGain > 0) zordUnit.barrierShieldHp + shieldGain else zordUnit.barrierShieldHp,
                        isBracing = isDefenseMove,
                        lastZordMoveClass = moveDef.classification,
                        battleComponents = stabilizedComponents,
                    ),
                    zordChargeDelta,
                ),
                isSignatureOrFinisher = isSigOrFin,
            )

            val clashResolution = ZordClashResolution(
                turnNumber = state.turnNumber,
                playerMoveName = moveDef.name,
                playerClassification = moveDef.classification,
                enemyMoveName = enemyMove.name,
                enemyClassification = enemyMove.classification,
                outcome = clashOutcome,
            )

            val nextDestruction = if (isFinisher || (!isDefenseMove && (moveDef.energyCost > 0 || clashOutcome == ZordMatchupOutcome.ADVANTAGE))) {
                (state.arenaDestructionLevel + 1).coerceAtMost(3)
            } else {
                state.arenaDestructionLevel
            }
            val staggerNote = if (bossIsStaggered && !boss.isStaggered) " • BOSS STAGGERED!" else ""
            val energyNote = if (rawEnergyGain > 0) " (+$rawEnergyGain EN)" else if (moveDef.energyCost == 0) " (0 EN: Countered)" else ""
            val actionLog = if (isDefenseMove) {
                "${zordUnit.name} activated ${moveDef.name} [${moveDef.classification.shortLabel} vs ${enemyMove.classification.shortLabel} • ${clashOutcome.shortBadge}] (+$shieldGain Shield)!$energyNote"
            } else if (blockedByInvuln) {
                "${zordUnit.name} used ${moveDef.name} [${moveDef.classification.shortLabel} vs ${enemyMove.classification.shortLabel} • ${clashOutcome.shortBadge}] — BLOCKED by INVULNERABILITY (0 DMG)!$energyNote"
            } else {
                "${zordUnit.name} used ${moveDef.name} [${moveDef.classification.shortLabel} vs ${enemyMove.classification.shortLabel} • ${clashOutcome.shortBadge}] for $finalDmg DMG$energyNote$staggerNote"
            }

            val legacyAttackType = when {
                isFinisher -> ZordAttackType.MEGAZORD_FINISHER
                moveDef.energyCost > 0 -> ZordAttackType.BEAM_CANNON
                else -> ZordAttackType.PHYSICAL_STRIKE
            }

            val updatedAllies = state.allies.toMutableList()
            updatedAllies[activeIdx] = updatedZord
            val nextFusionMeter = if (state.isMultiZordBattle &&
                state.fusedCombinationId == null &&
                ZordFusionCatalog.findAvailableFusion(updatedAllies) != null
            ) {
                (state.zordFusionMeter + ZordFusionCatalog.METER_ON_ACTION).coerceAtMost(ZordFusionCatalog.MAX_FUSION_METER)
            } else {
                state.zordFusionMeter
            }

            _battleState.value = state.copy(
                allies = updatedAllies,
                enemies = enemies,
                machineBossState = workingBossState,
                prompt3AnimEvents = (state.prompt3AnimEvents + bossGuardEvents).takeLast(24),
                zordFusionMeter = nextFusionMeter,
                raidDamageTotal = state.raidDamageTotal + finalDmg,
                isAnimating = true,
                lastZordAttackType = legacyAttackType,
                lastZordClash = clashResolution,
                lastMatchup = archetypeMatchup,
                arenaDestructionLevel = nextDestruction,
                combatLog = bossGuardLogs.reversed() + listOf(actionLog) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = vfxKind,
                    attackerId = zordUnit.id,
                    targetIds = listOf(if (isDefenseMove) zordUnit.id else boss.id),
                    primaryColor = if (zordUnit.isBlackTigerMegazord) Color(0xFFDC143C) else zordUnit.primaryColor,
                    secondaryColor = if (zordUnit.isBlackTigerMegazord) MorphinGold else zordUnit.accentColor,
                    bannerTitle = if (isFinisher) "MEGAZORD FINISHER: ${moveDef.name}!" else moveDef.name,
                    abilityName = moveDef.name,
                    damageNumbers = if (isDefenseMove) emptyMap() else mapOf(boss.id to finalDmg),
                    isCrit = isFinisher || clashOutcome == ZordMatchupOutcome.ADVANTAGE,
                    archetype = zordUnit.archetypeProfile.primary,
                    isMegazordAttack = profile.isMegazord,
                ),
            )
            combatDelay(
                when {
                    isFinisher -> 1820L
                    profile.isMegazord -> 1420L
                    else -> 1180L
                },
            )
            advanceAfterPlayerAction()
        }
    }

    /**
     * Checks curated Special Bosses for Archetype Phase Transitions (HP threshold or scripted turn).
     * Ordinary bosses and standard enemies NEVER trigger phase transitions.
     */
    private suspend fun checkAndApplyBossPhaseTransitions(
        triggerFilter: BossTransitionTrigger,
    ) {
        val current = _battleState.value ?: return
        val updatedEnemies = current.enemies.toMutableList()
        var triggeredAlert: BossPhaseAlertState? = null
        var triggeredBossId: String? = null
        var triggeredBossCodexKey: String? = null
        val newLogs = mutableListOf<String>()

        for (i in updatedEnemies.indices) {
            val unit = updatedEnemies[i]
            if (!unit.isAlive) continue
            val transitions = ArchetypeCatalog.phaseTransitionsForBoss(unit.id, unit.name)
            if (transitions.isEmpty()) continue
            val nextTransition = transitions.firstOrNull { tr ->
                tr.phaseIndex > unit.activeBossPhaseIndex && tr.trigger == triggerFilter && when (tr.trigger) {
                    BossTransitionTrigger.HEALTH_THRESHOLD -> {
                        val hpFrac = unit.hp.toFloat() / unit.maxHp.coerceAtLeast(1)
                        hpFrac <= tr.hpThresholdFraction
                    }
                    BossTransitionTrigger.SCRIPTED_TURN -> current.turnNumber >= tr.triggerTurnNumber
                    BossTransitionTrigger.SCRIPTED_EVENT -> true
                }
            } ?: continue

            updatedEnemies[i] = unit.copy(
                archetypeProfile = nextTransition.newProfile,
                activeBossPhaseIndex = nextTransition.phaseIndex,
            )
            triggeredBossId = unit.id
            triggeredBossCodexKey = unit.codexKey.ifBlank {
                CombatCodexCatalog.normalizeCodexKey(unit.id, unit.name)
            }
            triggeredAlert = BossPhaseAlertState(
                id = ++vfxCounter,
                bossName = unit.name,
                phaseTitle = nextTransition.phaseTitle,
                newProfile = nextTransition.newProfile,
                announcement = nextTransition.announcement,
                accentColor = nextTransition.vfxAccentColor,
            )
            newLogs += "BOSS PHASE SHIFT! ${nextTransition.announcement}"
            break
        }

        if (triggeredAlert != null && triggeredBossId != null) {
            _battleState.value = current.copy(
                enemies = updatedEnemies,
                bossPhaseAlert = triggeredAlert,
                isAnimating = true,
                combatLog = newLogs + current.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.BOSS_PHASE_SHIFT,
                    attackerId = triggeredBossId,
                    targetIds = listOf(triggeredBossId),
                    primaryColor = triggeredAlert.accentColor,
                    secondaryColor = MorphinGold,
                    abilityName = triggeredAlert.phaseTitle,
                    bannerTitle = "PHASE SHIFT: ${triggeredAlert.phaseTitle}!",
                    archetype = triggeredAlert.newProfile.primary,
                    enemyCodexKey = triggeredBossCodexKey,
                ),
            )
            combatDelay(1380L)
        }
    }

    private fun reconcileMachineBossThresholdsAndRoles() {
        val current = _battleState.value ?: return
        var nextEnemies = current.enemies.toMutableList()
        var nextBossState = current.machineBossState
        val extraLogs = mutableListOf<String>()
        val extraEvents = mutableListOf<Prompt3AnimEventRecord>()

        // Reconcile dead specialist Cog roles immediately (e.g., clears Commander focus-fire if Commander fell)
        val (roleCleaned, nextDirective) = MachineMoonBaseEnemyAiEngine.reconcileRolesAfterUnitChange(
            enemies = nextEnemies,
            currentDirectiveTargetAllyId = current.commanderDirectiveTargetAllyId,
        )
        nextEnemies = roleCleaned.toMutableList()

        // Enforce Machine Moon Base boss HP transition stops (e.g., Orbus 50% enlargement) & return to INVULNERABLE
        if (nextBossState != null && !nextBossState.isBossInvulnerable) {
            val bossIdx = nextEnemies.indexOfFirst { isMachineBossUnit(it) }
            if (bossIdx >= 0) {
                val boss = nextEnemies[bossIdx]
                val stopFrac = nextBossState.activePhase.hpThresholdStopFraction
                val stopHp = if (stopFrac > 0f && nextBossState.currentPhaseIndex < nextBossState.phases.lastIndex) {
                    max(1, (boss.maxHp * stopFrac).roundToInt())
                } else 0
                if (stopHp > 0 && boss.hp <= stopHp) {
                    val res = MachineMoonBaseBossSystem.applyBossGuardedDamage(
                        bossUnit = boss.copy(hp = stopHp + 1),
                        rawIncomingDamage = 1,
                        bossState = nextBossState,
                        allies = current.allies,
                        turnNumber = current.turnNumber,
                    )
                    nextEnemies[bossIdx] = res.updatedBossUnit
                    nextBossState = res.updatedBossState
                    extraLogs += res.logMessages
                    extraEvents += res.animEvents
                }
            }
        }
        val syncedEnemies = syncEnemiesWithBossState(nextEnemies, nextBossState)

        if (nextDirective != current.commanderDirectiveTargetAllyId ||
            extraLogs.isNotEmpty() ||
            nextBossState != current.machineBossState ||
            syncedEnemies != current.enemies
        ) {
            _battleState.value = current.copy(
                enemies = syncedEnemies,
                machineBossState = nextBossState,
                commanderDirectiveTargetAllyId = nextDirective,
                combatLog = extraLogs.reversed() + current.combatLog,
                prompt3AnimEvents = (current.prompt3AnimEvents + extraEvents).takeLast(24),
            )
        }
    }

    private suspend fun advanceAfterPlayerAction() {
        reconcileMachineBossThresholdsAndRoles()
        checkAndApplyBossPhaseTransitions(BossTransitionTrigger.HEALTH_THRESHOLD)
        val state = _battleState.value ?: return

        if (state.enemies.none { it.isAlive }) {
            val cfg = activeBattleConfig
            val pendingGiantBoss = when (cfg) {
                is BattleLaunchConfig.Mission -> cfg.mission.giantBoss
                is BattleLaunchConfig.SpecialOps -> if (cfg.operation.allowZords && cfg.operation.arenaMode != com.example.model.SpecialOpsArenaMode.APEX_ARENA) cfg.mission.giantBoss else null
                is BattleLaunchConfig.GridDungeon -> cfg.mission.giantBoss
                else -> null
            }
            if (!state.inZordPhase && pendingGiantBoss != null) {
                rangerPhaseTotal = state.allies.size
                rangerPhaseSurviving = state.allies.count { it.isAlive }
                rangerPhaseAvgHp = if (state.allies.isNotEmpty()) {
                    state.allies.map { it.hp.toFloat() / it.maxHp.coerceAtLeast(1) }.average().toFloat()
                } else 1f
                val deployedIds = activeMultiZordIds.ifEmpty { listOf(activeZordId) }
                val zordBundle = buildMultiOrSingleZordDeployment(
                    deployedIds = deployedIds,
                    enforceStoryZords = activeEnforceStoryZord,
                    trialLevel = activeTrialZordLevel,
                    forcedFormId = activeStoryZordFormId,
                    combinedZordId = activeCombinedZordId,
                    ownedZords = activeOwnedZords,
                    squadIds = activeSquadIds,
                )
                val activeZord = zordBundle.units.first()
                val deployedZordDef = zordBundle.primaryDef
                val zordPassive = zordBundle.primaryPassive
                activeDeployedZordDef = deployedZordDef
                pendingEnemyZordMove = null
                lastEnemyZordMoveId = null
                val boss = pendingGiantBoss
                val isMultiZord = zordBundle.units.size > 1
                val enemyTemplates = ZordDeploymentPolicy.buildOpposingMultiZordWave(
                    primaryBoss = boss,
                    isMultiZord = isMultiZord,
                )
                val giantSpecialAtkMod = if (state.isGridDungeonChallengeMode) {
                    state.challengeModifierIds
                        .mapNotNull { com.example.model.GridDungeonChallengeCatalog.modifierById(it) }
                        .sumOf { it.enemySpecialAtkBonusPct.toDouble() }
                        .toFloat()
                } else {
                    0f
                }
                val isGiantMondoBattle = boss.id == "giant_king_mondo" || state.mode == BattleMode.GRID_DUNGEON
                val giantBossState = if (isGiantMondoBattle && boss.id == "giant_king_mondo") {
                    MachineMoonBaseBossSystem.enterGiantKingMondoStage(state.machineBossState)
                } else null
                val enemyUnits = enemyTemplates.mapIndexed { idx, eTemplate ->
                    val eCodexKey = CombatCodexCatalog.normalizeCodexKey(eTemplate.id, eTemplate.name)
                    recordEnemyCodexEvent(eCodexKey, encounterInc = 1)
                    val isBossTemplate = eTemplate.id == "giant_king_mondo" ||
                        eTemplate.tier == OpponentTier.GIANT_BOSS ||
                        eTemplate.tier == OpponentTier.BOSS
                    val builtGiant = buildEnemyUnit(
                        enemy = eTemplate,
                        gridSlot = idx,
                        isGiant = true,
                        codexKey = eCodexKey,
                        accentColor = if (isBossTemplate) MorphinGold else eTemplate.color,
                        visualTier = if (isBossTemplate) {
                            EnemyVisualTier.BOSS
                        } else {
                            EnemyVisualTier.fromOpponentTier(eTemplate.tier, eTemplate.id)
                        },
                    )
                    val withSpecialMod = if (giantSpecialAtkMod > 0f) {
                        builtGiant.copy(
                            specialAtk = (builtGiant.specialAtk * (1f + giantSpecialAtkMod)).roundToInt().coerceAtLeast(builtGiant.specialAtk),
                        )
                    } else {
                        builtGiant
                    }
                    if (giantBossState != null && isMachineBossUnit(withSpecialMod)) {
                        withSpecialMod.copy(isBossInvulnerable = giantBossState.isBossInvulnerable)
                    } else {
                        withSpecialMod
                    }
                }
                val deployedLabel = zordBundle.units.joinToString(" + ") { it.name }
                val opponentSummary = if (enemyUnits.size > 1) "${enemyUnits.size} Giant Foes led by ${boss.name}" else boss.name
                _battleState.value = state.copy(
                    inZordPhase = true,
                    isMultiZordBattle = isMultiZord,
                    allies = zordBundle.units,
                    enemies = enemyUnits,
                    zordPassive = zordPassive,
                    activeZordId = deployedZordDef.id,
                    activeAllyIndex = 0,
                    selectedTargetIndex = 0,
                    machineBossState = giantBossState ?: state.machineBossState,
                    isPlayerTurn = true,
                    isAnimating = false,
                    activeVfx = null,
                    lastZordClash = null,
                    activeArenaHazard = ZordArenaHazardCatalog.activeHazardForTurn(state.storyDifficulty, state.turnNumber),
                    hazardInteractiveUsedThisTurn = false,
                    multiZordTeamBonusSummary = zordBundle.teamBonus.summary,
                    multiZordComboDef = zordBundle.teamBonus.combinationAttack,
                    availableCombos = emptyList(),
                    availableZordCombos = resolveUsableZordCombos(zordBundle.units, null),
                    actedAllyIndicesThisRound = emptySet(),
                    combatLog = listOf("GIANT MONSTER ALERT! Summoning $deployedLabel (${zordBundle.teamBonus.title.ifBlank { zordPassive.title }}) vs $opponentSummary!") + state.combatLog,
                )
                return
            }

            if (!state.inZordPhase &&
                cfg is BattleLaunchConfig.BattleTower &&
                cfg.towerId == BattleTowerId.EXPERT_LORD_ZEDD &&
                cfg.floor == 50 &&
                cfg.allThreeModifiersLocked &&
                cfg.activeModifierIds.size == BattleTowerCatalog.MAX_ACTIVE_MODIFIERS
            ) {
                rangerPhaseTotal = state.allies.size
                rangerPhaseSurviving = state.allies.count { it.isAlive }
                rangerPhaseAvgHp = if (state.allies.isNotEmpty()) {
                    state.allies.map { it.hp.toFloat() / it.maxHp.coerceAtLeast(1) }.average().toFloat()
                } else 1f
                val (activeZord, deployedZordDef, zordPassive) = buildActiveZordDeployment(
                    zordId = activeZordId,
                    combinedZordId = activeCombinedZordId,
                    ownedZords = activeOwnedZords,
                    squadIds = activeSquadIds,
                )
                activeDeployedZordDef = deployedZordDef
                pendingEnemyZordMove = null
                lastEnemyZordMoveId = null
                val hiddenBoss = BattleTowerCatalog.buildExpertHiddenZordBoss(cfg.activeModifierIds)
                val hiddenCodexKey = CombatCodexCatalog.normalizeCodexKey(hiddenBoss.id, hiddenBoss.name)
                _battleState.value = state.copy(
                    inZordPhase = true,
                    isExpertHiddenZordPhase = true,
                    hiddenZordTriggered = true,
                    allies = listOf(activeZord),
                    enemies = listOf(
                        buildEnemyUnit(
                            enemy = hiddenBoss,
                            gridSlot = 1,
                            isGiant = true,
                            codexKey = hiddenCodexKey,
                            accentColor = MorphinGold,
                            visualTier = EnemyVisualTier.BOSS,
                        ),
                    ),
                    zordPassive = zordPassive,
                    activeZordId = deployedZordDef.id,
                    enemyZordId = hiddenBoss.id,
                    activeAllyIndex = 0,
                    selectedTargetIndex = 0,
                    isPlayerTurn = true,
                    isAnimating = false,
                    activeVfx = null,
                    lastZordClash = null,
                    activeArenaHazard = ZordArenaHazardCatalog.activeHazardForTurn(StoryDifficulty.EXPERT, state.turnNumber),
                    hazardInteractiveUsedThisTurn = false,
                    combatLog = listOf("HIDDEN ZORD AWAKENED! ${activeZord.name} deploys vs ${hiddenBoss.name}!") + state.combatLog,
                )
                return
            }

            if (state.isExpertHiddenZordPhase) {
                val zordUnit = state.allies.firstOrNull()
                val zordName = zordUnit?.name ?: "MEGAZORD"
                val bossId = state.enemies.firstOrNull()?.id ?: BattleTowerCatalog.EXPERT_HIDDEN_ZORD_BOSS_ID
                _battleState.value = state.copy(
                    isAnimating = true,
                    cinematicFinisherTitle = "$zordName • ECLIPSE OVERDRIVE FINISHER!",
                    combatLog = listOf("CINEMATIC FINISHER! $zordName shatters Serpentera Eclipse Titan!") + state.combatLog,
                    activeVfx = CombatVfxState(
                        id = ++vfxCounter,
                        kind = VfxKind.ZORD_FINISHER,
                        attackerId = zordUnit?.id ?: state.activeZordId,
                        targetIds = listOf(bossId),
                        primaryColor = MorphinGold,
                        secondaryColor = CyberCyan,
                        bannerTitle = "CINEMATIC MEGAZORD FINISHER!",
                        damageNumbers = mapOf(bossId to 9999),
                        isCrit = true,
                        isMegazordAttack = zordUnit?.isMegazord ?: true,
                    ),
                )
                combatDelay(1850L)
                _battleState.value = _battleState.value?.copy(cinematicFinisherTitle = null)
            }

            // Continuous Endless Roguelite Survival Arena wave transition (NEVER resets run!)
            if (cfg is BattleLaunchConfig.EndlessArena) {
                val clearedWave = state.endlessWaveNumber.coerceAtLeast(1)
                val totalCleared = state.endlessWavesCleared + 1
                val activePerks = state.endlessActivePerkIds.mapNotNull {
                    com.example.model.EndlessArenaCatalog.perkById(it)
                }
                val waveClearComboGain = activePerks.sumOf { it.comboGaugeOnWaveClear }
                val waveClearHealPct = activePerks.sumOf { it.instantHealPct.toDouble() }.toFloat().coerceAtMost(0.35f) * 0.40f
                val refreshedAllies = state.allies.map { ally ->
                    if (!ally.isAlive) ally
                    else {
                        val heal = (ally.maxHp * (0.06f + waveClearHealPct)).roundToInt()
                        ally.copy(
                            hp = (ally.hp + heal).coerceIn(1, ally.maxHp),
                            ep = (ally.ep + 12).coerceIn(0, ally.maxEp),
                        )
                    }
                }
                val alreadyOwnedWeapons = (activeProfileSnapshot?.unlockedMachineWeaponIds.orEmpty() + state.endlessEarnedWeaponIds).toSet()
                val newDrops = mutableListOf<String>()
                var dropLog = ""
                if (com.example.model.EndlessArenaCatalog.isWeaponDropMilestoneWave(totalCleared)) {
                    val dropped = com.example.model.EndlessArenaCatalog.rollMilestoneWeaponDrops(
                        kind = cfg.arenaKind,
                        clearedWave = totalCleared,
                        alreadyOwnedOrDroppedIds = alreadyOwnedWeapons,
                    )
                    if (dropped.isNotEmpty()) {
                        newDrops.addAll(dropped)
                        val names = dropped.mapNotNull { com.example.model.SpecialOpsWeaponCatalog.weaponById(it)?.name }
                        dropLog = " • EXCLUSIVE SPEC OPS DROP: ${names.joinToString(", ")}!"
                    }
                }
                val nextEarnedWeapons = (state.endlessEarnedWeaponIds + newDrops).distinct()
                val updatedState = state.copy(
                    allies = refreshedAllies,
                    endlessWavesCleared = totalCleared,
                    endlessEarnedWeaponIds = nextEarnedWeapons,
                    comboGauge = (state.comboGauge + 10 + waveClearComboGain).coerceIn(0, 100),
                    combatLog = listOf("WAVE $clearedWave CLEARED!$dropLog") + state.combatLog,
                )
                if (com.example.model.EndlessArenaCatalog.isPerkMilestoneWave(totalCleared)) {
                    val choices = com.example.model.EndlessArenaCatalog.rollThreePerkChoices(
                        kind = cfg.arenaKind,
                        alreadyChosenPerkIds = state.endlessActivePerkIds,
                    )
                    _battleState.value = updatedState.copy(
                        isPlayerTurn = false,
                        isAnimating = false,
                        activeVfx = null,
                        endlessPendingPerkChoices = choices,
                        combatLog = listOf("MILESTONE REACHED (Wave $totalCleared)! Choose 1 of 3 Roguelite Perks to continue!") + updatedState.combatLog,
                    )
                } else {
                    spawnEndlessArenaWave(
                        baseState = updatedState,
                        cfg = cfg,
                        nextWaveNumber = clearedWave + 1,
                    )
                }
                return
            }

            finishBattle(victory = true)
            return
        }

        val updatedActedSet = state.actedAllyIndicesThisRound + state.activeAllyIndex
        val nextAliveAlly = state.allies.indices.firstOrNull { idx ->
            idx !in updatedActedSet && state.allies[idx].isAlive
        }
        _battleState.value = state.copy(actedAllyIndicesThisRound = updatedActedSet)
        if (nextAliveAlly != null) {
            beginTurnForAlly(nextAliveAlly)
        } else {
            _battleState.value = (_battleState.value ?: state).copy(isPlayerTurn = false, isAnimating = false, activeVfx = null)
            runEnemyTurn()
        }
    }

    /**
     * Resolves symmetric turn-start DoTs, Energy Drain, and Stun/Sleep checks for an ally
     * (Ranger or Zord), advancing cleanly across remaining unacted allies if defeated or incapacitated.
     */
    private suspend fun beginTurnForAlly(startIndex: Int) {
        var idx: Int? = startIndex.takeIf { it >= 0 }
        while (idx != null) {
            val current = _battleState.value ?: return
            if (idx !in current.allies.indices) break
            val ally = current.allies[idx]
            if (!ally.isAlive) {
                val nextActed = current.actedAllyIndicesThisRound + idx
                _battleState.value = current.copy(actedAllyIndicesThisRound = nextActed)
                idx = current.allies.indices.firstOrNull { it !in nextActed && current.allies[it].isAlive }
                continue
            }

            val resolution = StatusEffectEngine.resolveTurnStart(ally)
            val afterTick = addModeChangeCharge(
                resolution.updatedUnit.copy(
                    statuses = StatusEffectEngine.decrementAtTurnEnd(resolution.updatedUnit.statuses),
                ),
                com.example.model.RangerModeChangeCatalog.CHARGE_ON_TURN_START,
            )
            val updatedAllies = current.allies.toMutableList()
            updatedAllies[idx] = afterTick

            val logs = mutableListOf<String>()
            logs.addAll(resolution.logMessages)
            if (!afterTick.isAlive) {
                logs += "${ally.name} fell to status affliction!"
            } else if (resolution.skipTurn) {
                val reasonWord = resolution.skipReason ?: "STUNNED"
                logs += "${ally.name} is $reasonWord and skips its turn!"
            }

            if (logs.isNotEmpty() || afterTick != ally) {
                _battleState.value = current.copy(
                    allies = updatedAllies,
                    combatLog = if (logs.isNotEmpty()) logs.reversed() + current.combatLog else current.combatLog,
                )
            }

            if (!afterTick.isAlive || resolution.skipTurn) {
                combatDelay(520L)
                val postSkip = _battleState.value ?: return
                val nextActed = postSkip.actedAllyIndicesThisRound + idx
                _battleState.value = postSkip.copy(actedAllyIndicesThisRound = nextActed)
                idx = postSkip.allies.indices.firstOrNull { it !in nextActed && postSkip.allies[it].isAlive }
                continue
            }

            val refreshed = _battleState.value ?: return
            _battleState.value = refreshed.copy(
                activeAllyIndex = idx,
                selectedTargetIndex = resolveTargetIndex(refreshed.enemies, refreshed.selectedTargetIndex),
                selectedAllyTargetIndex = resolveTargetIndex(refreshed.allies, refreshed.selectedAllyTargetIndex),
                isPlayerTurn = true,
                isAnimating = false,
                activeVfx = null,
            )
            return
        }

        val afterLoop = _battleState.value ?: return
        if (afterLoop.allies.none { it.isAlive }) {
            finishBattle(victory = afterLoop.mode == BattleMode.CLAN_RAID)
            return
        }
        _battleState.value = afterLoop.copy(isPlayerTurn = false, isAnimating = false, activeVfx = null)
        runEnemyTurn()
    }

    private suspend fun runEnemyTurn() {
        checkAndApplyBossPhaseTransitions(BossTransitionTrigger.SCRIPTED_TURN)
        var current = _battleState.value ?: return
        val enemies = current.enemies.toMutableList()
        val allies = current.allies.toMutableList()

        combatDelay(260L)
        for (eIdx in enemies.indices) {
            val rawEnemy = enemies[eIdx]
            if (!rawEnemy.isAlive) continue
            val enemy = if (current.machineBossState != null && isMachineBossUnit(rawEnemy)) {
                rawEnemy.copy(isBossInvulnerable = current.machineBossState!!.isBossInvulnerable)
            } else {
                rawEnemy
            }

            val turnStart = StatusEffectEngine.resolveTurnStart(enemy)
            val tickedEnemy = turnStart.updatedUnit.copy(
                statuses = StatusEffectEngine.decrementAtTurnEnd(turnStart.updatedUnit.statuses),
            )
            enemies[eIdx] = tickedEnemy

            if (turnStart.logMessages.isNotEmpty() || !tickedEnemy.isAlive || turnStart.skipTurn) {
                val statusLogs = mutableListOf<String>()
                statusLogs.addAll(turnStart.logMessages)
                if (!tickedEnemy.isAlive) {
                    statusLogs += "${enemy.name} succumbed to status affliction!"
                } else if (turnStart.skipTurn) {
                    val statusWord = turnStart.skipReason ?: "STUNNED"
                    statusLogs += "${enemy.name} is $statusWord and skips its turn!"
                }
                current = syncTransientUiFieldsFromLatest(
                    current.copy(
                        enemies = enemies.toList(),
                        combatLog = if (statusLogs.isNotEmpty()) statusLogs.reversed() + current.combatLog else current.combatLog,
                    ),
                )
                _battleState.value = current
            }

            if (!tickedEnemy.isAlive) continue
            if (turnStart.skipTurn) {
                combatDelay(560L)
                continue
            }

            val enemyAttacker = enemies[eIdx]
            val protectedTarget = current.protectedAlly
            if (!current.inZordPhase && protectedTarget != null && protectedTarget.isAlive &&
                (0..99).random() < protectedTarget.enemyTargetChancePct
            ) {
                val pDmg = ((enemyAttacker.atk * 1.15f) - 24f).roundToInt().coerceIn(55, 165)
                val nextHp = (protectedTarget.hp - pDmg).coerceAtLeast(0)
                val updatedProtected = protectedTarget.copy(hp = nextHp, isHit = true)
                val protectLog = "${enemy.name} strikes injured ${protectedTarget.name} for $pDmg DMG! (HP: $nextHp/${protectedTarget.maxHp})"
                val protectPres = resolveEnemyAttackPresentation(
                    enemy = enemyAttacker,
                    inZordPhase = false,
                    enemyZordMove = null,
                    turnNumber = current.turnNumber,
                )
                current = syncTransientUiFieldsFromLatest(
                    current.copy(
                        enemies = enemies.toList(),
                        protectedAlly = updatedProtected,
                        isAnimating = true,
                        combatLog = listOf(protectLog) + current.combatLog,
                        activeVfx = CombatVfxState(
                            id = ++vfxCounter,
                            kind = protectPres.kind,
                            attackerId = enemy.id,
                            targetIds = listOf(protectedTarget.id),
                            primaryColor = enemy.primaryColor,
                            secondaryColor = protectPres.secondaryColor,
                            abilityName = protectPres.abilityName,
                            damageNumbers = mapOf(protectedTarget.id to pDmg),
                            enemyCodexKey = protectPres.codexKey,
                        ),
                    ),
                )
                _battleState.value = current
                combatDelay(900L)
                if (nextHp <= 0) {
                    val fallenState = (_battleState.value ?: current).copy(
                        combatLog = listOf("CRITICAL DEFEAT! ${protectedTarget.name} has fallen!") + (_battleState.value?.combatLog ?: current.combatLog),
                    )
                    _battleState.value = fallenState
                    finishBattle(victory = false)
                    return
                }
                continue
            }

            val aliveAllies = allies.indices.filter { allies[it].isAlive }
            if (aliveAllies.isEmpty()) break

            // Prompt 3 Machine Moon Base Specialist Cog AI (Technician -> Operator -> Commander & Necromancer Mini-Boss)
            if (!current.inZordPhase &&
                current.mode == BattleMode.GRID_DUNGEON &&
                enemyAttacker.enemyTier != OpponentTier.BOSS &&
                enemyAttacker.enemyTier != OpponentTier.GIANT_BOSS &&
                (enemyAttacker.cogRole != CogSpecialistRole.BASIC || "necromancer" in enemyAttacker.id.lowercase())
            ) {
                val aiDecision = MachineMoonBaseEnemyAiEngine.executeCogSpecialistTurn(
                    actorIndex = eIdx,
                    enemies = enemies,
                    allies = allies,
                    envObjects = current.dungeonEnvObjects,
                    hazard = current.roomCombatHazard,
                    commanderDirectiveTargetId = current.commanderDirectiveTargetAllyId,
                    rangerThreatScores = current.rangerThreatScores,
                    roomId = current.dungeonRoomId,
                )
                if (aiDecision != null && aiDecision.damageDealtToAlly == 0) {
                    enemies.clear()
                    enemies.addAll(aiDecision.updatedEnemies)
                    current = syncTransientUiFieldsFromLatest(
                        current.copy(
                            enemies = enemies.toList(),
                            dungeonEnvObjects = aiDecision.updatedEnvObjects,
                            roomCombatHazard = aiDecision.updatedHazard,
                            commanderDirectiveTargetAllyId = aiDecision.updatedDirectiveTargetAllyId,
                            combatLog = listOf(aiDecision.logMessage) + current.combatLog,
                            prompt3AnimEvents = (current.prompt3AnimEvents + Prompt3AnimEventRecord(
                                hook = aiDecision.animHook,
                                actorId = enemyAttacker.id,
                                targetId = aiDecision.targetEnemyId ?: aiDecision.targetObjectId ?: aiDecision.targetAllyId,
                                detail = aiDecision.logMessage,
                                turnNumber = current.turnNumber,
                            )).takeLast(24),
                        ),
                    )
                    _battleState.value = current
                    combatDelay(760L)
                    continue
                }
            }

            // Adaptive targeting: honor Commander focus-fire directive & Ranger threat scores in Machine Moon Base
            val adaptiveTargetId = if (!current.inZordPhase && current.mode == BattleMode.GRID_DUNGEON) {
                MachineMoonBaseEnemyAiEngine.selectAdaptiveTargetAlly(
                    allies = allies,
                    enemies = enemies,
                    commanderDirectiveTargetId = current.commanderDirectiveTargetAllyId,
                    rangerThreatScores = current.rangerThreatScores,
                )?.id
            } else null
            val adaptiveIdx = adaptiveTargetId?.let { tid -> aliveAllies.firstOrNull { allies[it].id == tid } }
            val frontAllies = aliveAllies.filter { TacticalGridEngine.isFrontSlot(allies[it].gridSlot) }
            val targetIdx = adaptiveIdx ?: if (frontAllies.isNotEmpty() && (0..99).random() < 75) {
                frontAllies.random()
            } else {
                aliveAllies.random()
            }
            if (current.inZordPhase && enemyAttacker.isStaggered) {
                enemies[eIdx] = enemyAttacker.copy(staggerMeter = 0, isStaggered = false)
                current = syncTransientUiFieldsFromLatest(
                    current.copy(
                        enemies = enemies.toList(),
                        combatLog = listOf("${enemy.name} is STAGGERED and loses its Colossus attack!") + current.combatLog,
                    ),
                )
                _battleState.value = current
                combatDelay(620L)
                continue
            }

            val target = allies[targetIdx]
            val matchup = evaluateUnitMatchup(enemyAttacker, target)
            val enemyZordMove = if (current.inZordPhase) {
                (pendingEnemyZordMove ?: EnemyZordCombatCatalog.pickMoveForResolution(
                    enemyId = enemyAttacker.id,
                    enemyName = enemyAttacker.name,
                    turnNumber = current.turnNumber,
                    difficulty = current.storyDifficulty,
                    lastEnemyMoveId = lastEnemyZordMoveId,
                )).also {
                    pendingEnemyZordMove = null
                    lastEnemyZordMoveId = it.id
                }
            } else {
                null
            }
            val playerZordClass = target.lastZordMoveClass
                ?: current.lastZordClash?.playerClassification
                ?: ZordCombatReworkCatalog.profileFor(target.id).moves.first().classification
            val clashOutcome = if (current.inZordPhase && enemyZordMove != null) {
                ZordMatchupEngine.evaluate(playerZordClass, enemyZordMove.classification)
            } else {
                ZordMatchupOutcome.NEUTRAL
            }
            val zordImpairments = if (current.inZordPhase) {
                ZordComponentCatalog.evaluateImpairments(target.battleComponents)
            } else {
                ZordComponentCatalog.evaluateImpairments(emptyList())
            }

            val enemyHit = if (current.inZordPhase) true else rollAttackHit(enemyAttacker, target, matchup)
            val enemyMorphCritPenalty = if (enemyAttacker.statuses.any { it.type == StatusEffectType.MORPH_DISRUPTION }) 10 else 0
            val enemyCritChance = (14 + matchup.critChanceDeltaPct - enemyMorphCritPenalty).coerceIn(5, 42)
            val isEnemyCrit = enemyHit && (0..99).random() < enemyCritChance
            val enemyCategory = if (current.inZordPhase && enemyZordMove != null) {
                val zordMoveText = "${enemyZordMove.name.lowercase()} ${enemyZordMove.description.lowercase()}"
                when {
                    "beam" in zordMoveText || "breath" in zordMoveText || "pulse" in zordMoveText ||
                        "plasma" in zordMoveText || "orb" in zordMoveText || "nova" in zordMoveText ||
                        "dark" in zordMoveText || "laser" in zordMoveText || "lightning" in zordMoveText ||
                        "grid" in zordMoveText || "missile" in zordMoveText -> DamageCategory.SPECIAL_GRID
                    enemyZordMove.classification == ZordMoveClassification.HEAVY ->
                        EnemyNineStatResolver.attackCategoryForEnemy(enemyAttacker.id, enemyAttacker.name)
                    else -> DamageCategory.MELEE
                }
            } else {
                EnemyNineStatResolver.attackCategoryForEnemy(enemyAttacker.id, enemyAttacker.name)
            }
            // Support enemy Zord AoE attacks hitting Carrier AND deployed Zord independently
            val isEnemyZordAoe = current.inZordPhase && enemyZordMove?.isAoe == true && aliveAllies.size > 1
            val aoeTargetIndices = if (isEnemyZordAoe) aliveAllies else listOf(targetIdx)
            val aoeDamageMap = mutableMapOf<String, Int>()
            val aoeEvadedSet = mutableSetOf<String>()
            var lastFinalDmg = 0
            var lastEnemyHit = enemyHit
            var lastIsEnemyCrit = isEnemyCrit
            var lastInflictedNote = ""
            var lastStressLog = ""

            aoeTargetIndices.forEach { tIdx ->
                val tUnit = allies[tIdx]
                val tMatchup = if (tIdx == targetIdx) matchup else evaluateUnitMatchup(enemyAttacker, tUnit)
                val tHit = if (current.inZordPhase) true else rollAttackHit(enemyAttacker, tUnit, tMatchup)
                val tCrit = if (tIdx == targetIdx) isEnemyCrit else (tHit && (0..99).random() < enemyCritChance)
                val tImpairments = if (current.inZordPhase) {
                    ZordComponentCatalog.evaluateImpairments(tUnit.battleComponents)
                } else {
                    ZordComponentCatalog.evaluateImpairments(emptyList())
                }
                val tAdditiveZordDelta = if (current.inZordPhase) {
                    (clashOutcome.incomingDamageMultiplier - 1f) +
                        (tImpairments.incomingDamageMultiplier - 1f) +
                        (if (tUnit.isBracing) -0.40f else 0f)
                } else 0f
                val aoeMultScale = if (isEnemyZordAoe) 0.84f else 1.0f
                val tDmg = if (tHit) {
                    calculateDamage(
                        attacker = enemyAttacker,
                        target = tUnit,
                        skillMultiplier = (enemyZordMove?.multiplier ?: 1.02f) * aoeMultScale,
                        isCrit = tCrit,
                        critMultiplier = 1.38f,
                        minimumDamage = 26,
                        damageCategory = enemyCategory,
                        additiveExtraDamageDelta = tAdditiveZordDelta,
                    )
                } else {
                    0
                }

                var updatedT = applyDamageWithBarrier(tUnit, tDmg)
                if (tHit && tDmg > 0 && updatedT.isAlive) {
                    updatedT = updatedT.copy(
                        statuses = StatusEffectEngine.wakeFromDamage(updatedT.statuses),
                    )
                }
                if (current.inZordPhase && tHit && updatedT.isAlive && enemyZordMove?.inflictsStatus != null) {
                    if ((0..99).random() < 70) {
                        val infType = enemyZordMove.inflictsStatus
                        updatedT = updatedT.copy(
                            statuses = StatusEffectEngine.applyStatus(updatedT.statuses, infType, 2),
                        )
                        if (tIdx == targetIdx) lastInflictedNote = " + ${infType.label}"
                    }
                }
                if (current.inZordPhase && tHit && updatedT.battleComponents.isNotEmpty() &&
                    (clashOutcome.componentStressRisk > 0 || tCrit)
                ) {
                    val stressAmount = when {
                        clashOutcome == ZordMatchupOutcome.DISADVANTAGE -> 24
                        tCrit -> 18
                        else -> 12
                    }
                    val compIdx = (current.turnNumber + eIdx) % updatedT.battleComponents.size
                    val stressedList = updatedT.battleComponents.mapIndexed { idx, c ->
                        if (idx == compIdx) c.copy(integrity = (c.integrity - stressAmount).coerceAtLeast(10)) else c
                    }
                    val stressedComp = stressedList[compIdx]
                    updatedT = updatedT.copy(battleComponents = stressedList)
                    if (tIdx == targetIdx) lastStressLog = " (${stressedComp.name} -> ${stressedComp.condition.label})"
                }
                if (tUnit.isAlly && tHit && tDmg > 0) {
                    updatedT = addModeChangeCharge(updatedT, com.example.model.RangerModeChangeCatalog.CHARGE_ON_DAMAGE_TAKEN)
                }
                allies[tIdx] = updatedT
                aoeDamageMap[tUnit.id] = tDmg
                if (!tHit) aoeEvadedSet.add(tUnit.id)
                if (tIdx == targetIdx) {
                    lastFinalDmg = tDmg
                    lastEnemyHit = tHit
                    lastIsEnemyCrit = tCrit
                }
            }

            // Reconcile Carrier parent/child links cleanly if either Carrier or deployed Zord fell
            if (current.inZordPhase) {
                val reconciled = CarrierBattleEngine.reconcileAfterDefeat(allies.toList())
                allies.clear()
                allies.addAll(reconciled)
            }

            val updatedTarget = allies[targetIdx]
            val finalDmg = lastFinalDmg
            var nextFusionComps = current.fusedComponentZords
            var nextFusionId = current.fusedCombinationId
            var nextFusionMeter = if (current.inZordPhase &&
                current.isMultiZordBattle &&
                current.fusedCombinationId == null &&
                lastEnemyHit &&
                finalDmg > 0 &&
                ZordFusionCatalog.findAvailableFusion(allies) != null
            ) {
                (current.zordFusionMeter + ZordFusionCatalog.METER_ON_DAMAGE_TAKEN).coerceAtMost(ZordFusionCatalog.MAX_FUSION_METER)
            } else {
                current.zordFusionMeter
            }
            var fusionSeparationLog: String? = null
            val activeFusionSpec = current.fusedCombinationId?.let { fId ->
                ZordFusionCatalog.allFusionSpecs.find { it.fusionId == fId }
            }
            val isDefeatedFusedUnit = current.inZordPhase &&
                current.fusedCombinationId != null &&
                current.fusedComponentZords.isNotEmpty() &&
                !updatedTarget.isAlive &&
                (updatedTarget.id == activeFusionSpec?.visualUnitId ||
                    ZordCombinationCatalog.getCombination(updatedTarget.id) != null ||
                    targetIdx == 0)
            if (isDefeatedFusedUnit) {
                val sep = ZordFusionCatalog.separateWithRepresentativeDamage(
                    fusedUnit = updatedTarget,
                    preservedComponents = current.fusedComponentZords,
                    onDefeatSeparation = true,
                )
                val before = allies.take(targetIdx)
                val after = allies.drop(targetIdx + 1)
                val rebuilt = (before + sep.restoredComponents + after)
                    .mapIndexed { idx, unit -> unit.copy(gridSlot = idx.coerceIn(0, 2)) }
                allies.clear()
                allies.addAll(rebuilt)
                nextFusionComps = emptyList()
                nextFusionId = null
                nextFusionMeter = 0
                val compSummary = sep.restoredComponents.joinToString(", ") { "${it.name} (${it.hp}/${it.maxHp} HP)" }
                fusionSeparationLog = "FUSION SHATTERED! ${target.name} separated into $compSummary!"
            }

            val matchupTag = matchup.takeIf { it.verdict != MatchupVerdict.NEUTRAL }?.let {
                " [${it.verdict.compactSymbol}]"
            }.orEmpty()
            val enemyLog = if (!lastEnemyHit && !isEnemyZordAoe) {
                "${target.name} EVADED ${enemy.name}'s attack!$matchupTag"
            } else if (isEnemyZordAoe && enemyZordMove != null) {
                val totalAoe = aoeDamageMap.values.sum()
                "${enemy.name} unleashed AoE ${enemyZordMove.name} [${enemyZordMove.classification.shortLabel}] hitting ${aoeTargetIndices.size} Zords for $totalAoe TOTAL DMG!$lastInflictedNote"
            } else if (current.inZordPhase && enemyZordMove != null) {
                "${enemy.name} executed ${enemyZordMove.name} [${enemyZordMove.classification.shortLabel}] on ${target.name} for $finalDmg DMG${if (lastIsEnemyCrit) " (CRIT!)" else ""}$lastInflictedNote!$lastStressLog"
            } else {
                "${enemy.name} attacked ${target.name} for $finalDmg DMG${if (lastIsEnemyCrit) " (CRIT!)" else ""}!$matchupTag"
            }
            val addedLogs = listOfNotNull(fusionSeparationLog, enemyLog)
            val refreshedZordCombos = if (current.inZordPhase) {
                resolveUsableZordCombos(allies.toList(), nextFusionId)
            } else {
                current.availableZordCombos
            }
            val mainEnemyPres = resolveEnemyAttackPresentation(
                enemy = enemyAttacker,
                inZordPhase = current.inZordPhase,
                enemyZordMove = enemyZordMove,
                turnNumber = current.turnNumber,
            )
            current = syncTransientUiFieldsFromLatest(
                current.copy(
                    allies = allies.toList(),
                    enemies = enemies.toList(),
                    zordFusionMeter = nextFusionMeter,
                    fusedComponentZords = nextFusionComps,
                    fusedCombinationId = nextFusionId,
                    availableZordCombos = refreshedZordCombos,
                    multiZordComboDef = if (current.inZordPhase) refreshedZordCombos.firstOrNull() else current.multiZordComboDef,
                    isAnimating = true,
                    lastMatchup = matchup,
                    arenaDestructionLevel = if (current.inZordPhase) (current.arenaDestructionLevel + 1).coerceAtMost(3) else current.arenaDestructionLevel,
                    combatLog = addedLogs + current.combatLog,
                    activeVfx = CombatVfxState(
                        id = ++vfxCounter,
                        kind = mainEnemyPres.kind,
                        attackerId = enemy.id,
                        targetIds = aoeTargetIndices.map { allies[it].id },
                        primaryColor = enemy.primaryColor,
                        secondaryColor = mainEnemyPres.secondaryColor,
                        abilityName = mainEnemyPres.abilityName,
                        damageNumbers = aoeDamageMap,
                        isCrit = lastIsEnemyCrit,
                        archetype = enemyAttacker.archetypeProfile.primary,
                        evadedTargetIds = aoeEvadedSet,
                        enemyCodexKey = mainEnemyPres.codexKey,
                    ),
                ),
            )
            _battleState.value = current
            combatDelay(if (current.inZordPhase) 1320L else 1100L)
        }

        // Active Grid Dungeon Room Turrets (Track -> Charge -> Fire / Interruptible on Destruction or Disable)
        val turretState = _battleState.value ?: return
        val hasAnyTurret = turretState.dungeonEnvObjects.any { it.kind == DungeonEnvObjectKind.CEILING_TURRET && !it.isDestroyed && !it.isDisabled }
        if (!turretState.inZordPhase &&
            hasAnyTurret &&
            turretState.allies.any { it.isAlive } &&
            turretState.enemies.any { it.isAlive }
        ) {
            val turretStep = MachineMoonBaseSecurityEngine.resolveTurretsEnemyPhase(
                envObjects = turretState.dungeonEnvObjects,
                allies = turretState.allies,
                floorNumber = turretState.dungeonFloorNumber,
                isChallengeMode = turretState.isGridDungeonChallengeMode,
                challengeModifierIds = turretState.challengeModifierIds,
                f3MarkedAmbushActive = turretState.f3MarkedAmbushActive,
                f3MarkedAllyId = turretState.f3MarkedAllyId,
                m4c2HazardWeakened = turretState.m4c2HazardWeakened,
                turnNumber = turretState.turnNumber,
            )
            // Present each turret shot sequentially so multiple turrets never create confusing overlapping bursts
            if (turretStep.shotsFired.isNotEmpty()) {
                for (shot in turretStep.shotsFired) {
                    val stNow = _battleState.value ?: return
                    _battleState.value = stNow.copy(
                        allies = turretStep.updatedAllies,
                        dungeonEnvObjects = turretStep.updatedEnvObjects,
                        isAnimating = true,
                        combatLog = listOf(shot.logMessage) + stNow.combatLog,
                        prompt3AnimEvents = (stNow.prompt3AnimEvents + turretStep.animEvents).takeLast(24),
                        activeVfx = CombatVfxState(
                            id = ++vfxCounter,
                            kind = VfxKind.ENEMY_ABILITY,
                            attackerId = shot.turretId,
                            targetIds = listOf(shot.targetAllyId),
                            primaryColor = RangerCrimson,
                            secondaryColor = CyberCyan,
                            abilityName = shot.turretName,
                            damageNumbers = mapOf(shot.targetAllyId to shot.damageDealt),
                            enemyCodexKey = "machine_cog",
                        ),
                    )
                    combatDelay(820L)
                }
            } else if (turretStep.logs.isNotEmpty()) {
                _battleState.value = turretState.copy(
                    dungeonEnvObjects = turretStep.updatedEnvObjects,
                    combatLog = turretStep.logs.reversed() + turretState.combatLog,
                    prompt3AnimEvents = (turretState.prompt3AnimEvents + turretStep.animEvents).takeLast(24),
                )
            }
        }

        // Prompt 3 Floor-Specific Combat Hazard State Transitions & Encounter-Dependent Reinforcements
        val postTurret = _battleState.value ?: return
        if (postTurret.mode == BattleMode.GRID_DUNGEON &&
            postTurret.allies.any { it.isAlive } &&
            postTurret.enemies.any { it.isAlive }
        ) {
            var nextSt = postTurret
            val roomHaz = nextSt.roomCombatHazard
            if (!nextSt.inZordPhase && roomHaz != null && !roomHaz.isDisabled) {
                val hazTick = MachineMoonBaseSecurityEngine.tickCombatHazard(roomHaz, nextSt.allies, nextSt.turnNumber)
                nextSt = nextSt.copy(
                    allies = hazTick.updatedAllies,
                    roomCombatHazard = hazTick.updatedHazard,
                    combatLog = if (hazTick.logMessage != null) listOf(hazTick.logMessage) + nextSt.combatLog else nextSt.combatLog,
                    prompt3AnimEvents = if (hazTick.animEvent != null) (nextSt.prompt3AnimEvents + hazTick.animEvent).takeLast(24) else nextSt.prompt3AnimEvents,
                )
            }
            if (!nextSt.inZordPhase && nextSt.reinforcementState.mode != ReinforcementMode.NONE) {
                val reinfTick = MachineMoonBaseEnemyAiEngine.tickReinforcements(
                    state = nextSt.reinforcementState,
                    currentEnemies = nextSt.enemies,
                    envObjects = nextSt.dungeonEnvObjects,
                    roomId = nextSt.dungeonRoomId,
                    floorNumber = nextSt.dungeonFloorNumber,
                    turnNumber = nextSt.turnNumber,
                )
                val updatedEnemies = if (reinfTick.spawnedEnemy != null) {
                    nextSt.enemies + reinfTick.spawnedEnemy
                } else nextSt.enemies
                val updatedSecKeys = if (reinfTick.newlyDisabledWeeklyKey != null) {
                    nextSt.weeklySecurityPersistKeys + reinfTick.newlyDisabledWeeklyKey
                } else nextSt.weeklySecurityPersistKeys
                nextSt = nextSt.copy(
                    enemies = updatedEnemies,
                    reinforcementState = reinfTick.updatedState,
                    weeklySecurityPersistKeys = updatedSecKeys,
                    combatLog = if (reinfTick.logMessage != null) listOf(reinfTick.logMessage) + nextSt.combatLog else nextSt.combatLog,
                )
            }
            // Tick active Boss Damage Phase window; re-arm INVULNERABLE when window closes
            val bState = nextSt.machineBossState
            if (bState != null && bState.damagePhaseState == BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE) {
                val bIdx = nextSt.enemies.indexOfFirst { e ->
                    e.isAlive && isMachineBossUnit(e)
                }
                if (bIdx >= 0) {
                    val (updatedBUnit, updatedBState, bLogs) = MachineMoonBaseBossSystem.tickDamagePhaseAtRoundEnd(
                        bossUnit = nextSt.enemies[bIdx],
                        bossState = bState,
                        allies = nextSt.allies,
                        turnNumber = nextSt.turnNumber,
                    )
                    val bEnemies = nextSt.enemies.toMutableList()
                    bEnemies[bIdx] = updatedBUnit
                    nextSt = nextSt.copy(
                        enemies = bEnemies,
                        machineBossState = updatedBState,
                        combatLog = if (bLogs.isNotEmpty()) bLogs.reversed() + nextSt.combatLog else nextSt.combatLog,
                    )
                }
            }
            // Preserve legacy M1_C2 smelter heat escalation compatibility
            val steamVented = com.example.model.GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_M1C2_NO_INITIAL_HEAT in nextSt.activePuzzleEffects ||
                com.example.model.GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_STEAM_VENTED in nextSt.activePuzzleEffects
            if (!nextSt.inZordPhase && nextSt.dungeonRoomId == "M1_C2" && !steamVented && nextSt.m1c2HeatStacks > 0) {
                val nextStacks = (nextSt.m1c2HeatStacks + 1).coerceAtMost(5)
                val heatDmg = 30 * nextStacks
                val heatedAllies = nextSt.allies.map { a ->
                    if (!a.isAlive) a else applyDamageWithBarrier(a, heatDmg).copy(
                        statuses = StatusEffectEngine.applyStatus(a.statuses, StatusEffectType.BURN, 2),
                    )
                }
                nextSt = nextSt.copy(
                    allies = heatedAllies,
                    m1c2HeatStacks = nextStacks,
                    combatLog = listOf("SMELTER HEAT SURGE [C2]: Heat Stacks escalated to ${nextStacks}x ($heatDmg DMG + Burn)!") + nextSt.combatLog,
                )
            }
            _battleState.value = nextSt
        }

        // Difficulty-gated environmental hazards in Zord phase (NEVER active on StoryDifficulty.NORMAL)
        val hazardAfterEnemy = _battleState.value ?: return
        var hazardAllies = hazardAfterEnemy.allies.toMutableList()
        var hazardEnemies = hazardAfterEnemy.enemies.toMutableList()
        val hazardLogs = mutableListOf<String>()
        val activeHazard = hazardAfterEnemy.activeArenaHazard
        if (hazardAfterEnemy.inZordPhase &&
            activeHazard != null &&
            hazardAfterEnemy.storyDifficulty != StoryDifficulty.NORMAL &&
            hazardAllies.any { it.isAlive } &&
            hazardEnemies.any { it.isAlive }
        ) {
            var leadHazardDmg = 0
            hazardAllies.indices.forEach { aIdx ->
                val zord = hazardAllies[aIdx]
                if (zord.isAlive) {
                    val zordMitigation = when {
                        hazardAfterEnemy.hazardInteractiveUsedThisTurn -> 0.25f
                        zord.lastZordMoveClass == ZordMoveClassification.GUARD || zord.isBracing -> 0.45f
                        else -> 1.0f
                    }
                    val zordHazardDmg = max(25, (zord.maxHp * activeHazard.damagePercentMaxHp * zordMitigation).roundToInt())
                    if (leadHazardDmg == 0) leadHazardDmg = zordHazardDmg
                    hazardAllies[aIdx] = applyDamageWithBarrier(zord, zordHazardDmg)
                }
            }

            var workingHazardBossState = hazardAfterEnemy.machineBossState
            if (activeHazard.affectsEnemyToo) {
                hazardEnemies = hazardEnemies.map { e ->
                    if (!e.isAlive) {
                        e
                    } else {
                        val hazDmg = max(35, (e.maxHp * activeHazard.damagePercentMaxHp).roundToInt())
                        val guarded = applyEnemyDamageWithBossGuard(
                            enemy = e,
                            rawIncomingDmg = hazDmg,
                            bossState = workingHazardBossState,
                            allies = hazardAllies,
                            turnNumber = hazardAfterEnemy.turnNumber,
                        )
                        workingHazardBossState = guarded.updatedBossState
                        guarded.updatedEnemy
                    }
                }.toMutableList()
            }
            val allyHazardTarget = if (hazardAllies.count { it.isAlive } > 1) "Allied Zords" else hazardAllies.first().name
            hazardLogs += "${activeHazard.name} struck the arena! ($allyHazardTarget -$leadHazardDmg HP & Giant Kaiju scorched too!)"
            _battleState.value = hazardAfterEnemy.copy(
                allies = hazardAllies,
                enemies = hazardEnemies,
                machineBossState = workingHazardBossState,
                combatLog = hazardLogs + hazardAfterEnemy.combatLog,
            )
            delay(520L)
        }

        // Living Battlefield Environment end-of-round cooldown tick & tactical hazard resolution
        val preLivingEnv = _battleState.value ?: return
        val livingRuntime = preLivingEnv.livingEnvState
        if (livingRuntime != null &&
            !preLivingEnv.inZordPhase &&
            preLivingEnv.allies.any { it.isAlive } &&
            preLivingEnv.enemies.any { it.isAlive }
        ) {
            val hazardStep = com.example.combat.battlefield.living.EnvHazardResolver.advanceTurnAndResolveHazards(
                runtimeState = livingRuntime,
                turnNumber = preLivingEnv.turnNumber + 1,
                allies = preLivingEnv.allies,
                enemies = syncEnemiesWithBossState(preLivingEnv.enemies, preLivingEnv.machineBossState),
                storyDifficulty = preLivingEnv.storyDifficulty,
                isGridDungeonChallengeMode = preLivingEnv.isGridDungeonChallengeMode,
                inZordPhase = preLivingEnv.inZordPhase,
            )
            _battleState.value = preLivingEnv.copy(
                allies = hazardStep.updatedAllies,
                enemies = hazardStep.updatedEnemies,
                livingEnvState = hazardStep.updatedRuntime,
                combatLog = if (hazardStep.logs.isNotEmpty()) hazardStep.logs + preLivingEnv.combatLog else preLivingEnv.combatLog,
            )
            if (hazardStep.triggeredHazardIds.isNotEmpty()) {
                combatDelay(480L)
            }
        }

        val postEnemy = _battleState.value ?: return
        if (postEnemy.enemies.none { it.isAlive }) {
            advanceAfterPlayerAction()
            return
        }
        if (postEnemy.allies.none { it.isAlive }) {
            if (postEnemy.mode == BattleMode.CLAN_RAID) {
                finishBattle(victory = true)
            } else {
                finishBattle(victory = false)
            }
            return
        }

        val nextTurnsLeft = if (postEnemy.mode == BattleMode.CLAN_RAID) postEnemy.zordTurnsRemaining - 1 else postEnemy.zordTurnsRemaining
        if (postEnemy.mode == BattleMode.CLAN_RAID && nextTurnsLeft <= 0) {
            finishBattle(victory = true)
            return
        }

        val firstAlive = postEnemy.allies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        val updatedProtected = postEnemy.protectedAlly?.copy(isHit = false)
        val masterDebuffEpPenalty = postEnemy.activeMasterDebuff?.allyEpGainReduction ?: 0
        val updatedAllies = postEnemy.allies.map { a ->
            val disrupted = a.statuses.any { it.type == StatusEffectType.ENERGY_DISRUPTION }
            val epRegenGain = if (!postEnemy.inZordPhase && a.isAlive) {
                val baseGain = if (disrupted) (a.turnEpRegen * 0.55f).roundToInt() else a.turnEpRegen
                (baseGain - masterDebuffEpPenalty).coerceAtLeast(0)
            } else 0
            val nextCloakTurns = if (!postEnemy.inZordPhase && a.isAlive && a.phantomCloakTurns > 0) {
                (a.phantomCloakTurns - 1).coerceAtLeast(0)
            } else {
                a.phantomCloakTurns
            }
            val nextSuitFormId = if (a.phantomCloakTurns > 0 && nextCloakTurns == 0 && !a.isModeChanged && a.suitFormId == "suit_phantom_invisible") {
                null
            } else {
                a.suitFormId
            }
            a.copy(
                ep = if (!postEnemy.inZordPhase && a.isAlive) (a.ep + epRegenGain).coerceIn(0, a.maxEp) else a.ep,
                isBracing = false,
                phantomCloakTurns = nextCloakTurns,
                suitFormId = nextSuitFormId,
            )
        }
        // Apply Machine Moon Base Challenge Mode enemy end-turn regen modifier if active (AI behavior untouched)
        val challengeEndTurnRegenPct = if (postEnemy.isGridDungeonChallengeMode) {
            postEnemy.challengeModifierIds
                .mapNotNull { com.example.model.GridDungeonChallengeCatalog.modifierById(it) }
                .sumOf { it.enemyEndTurnRegenPct.toDouble() }
                .toFloat()
        } else {
            0f
        }
        val updatedEnemies = if (challengeEndTurnRegenPct > 0f) {
            postEnemy.enemies.map { e ->
                if (e.isAlive) {
                    val regenHp = (e.maxHp * challengeEndTurnRegenPct).roundToInt().coerceAtLeast(1)
                    e.copy(hp = (e.hp + regenHp).coerceAtMost(e.maxHp))
                } else e
            }
        } else {
            postEnemy.enemies
        }
        val aliveIds = updatedAllies.filter { it.isAlive && !it.isZord }.map { it.id }
        val refreshedAvailableCombos = if (postEnemy.inZordPhase) {
            emptyList()
        } else {
            resolveUsableRangerCombos(aliveIds)
        }
        val refreshedCombo = if (postEnemy.inZordPhase) {
            postEnemy.activeCombo
        } else {
            if (isComboAttackValid(postEnemy.activeCombo, aliveIds)) {
                postEnemy.activeCombo
            } else {
                refreshedAvailableCombos.firstOrNull() ?: GameCatalog.fallbackCombo
            }
        }
        val refreshedZordCombos = if (postEnemy.inZordPhase) {
            resolveUsableZordCombos(updatedAllies, postEnemy.fusedCombinationId)
        } else {
            postEnemy.availableZordCombos
        }
        val refreshedMultiZordCombo = if (postEnemy.inZordPhase) {
            refreshedZordCombos.firstOrNull()
        } else {
            postEnemy.multiZordComboDef
        }
        val nextTurnNum = postEnemy.turnNumber + 1
        val nextHazard = if (postEnemy.inZordPhase) {
            ZordArenaHazardCatalog.activeHazardForTurn(postEnemy.storyDifficulty, nextTurnNum)
        } else {
            null
        }
        val nextTurnFusionMeter = if (postEnemy.inZordPhase &&
            postEnemy.isMultiZordBattle &&
            postEnemy.fusedCombinationId == null &&
            ZordFusionCatalog.findAvailableFusion(updatedAllies) != null
        ) {
            (postEnemy.zordFusionMeter + ZordFusionCatalog.METER_ON_TURN_START).coerceAtMost(ZordFusionCatalog.MAX_FUSION_METER)
        } else {
            postEnemy.zordFusionMeter
        }

        _battleState.value = postEnemy.copy(
            allies = updatedAllies,
            enemies = updatedEnemies,
            protectedAlly = updatedProtected,
            activeAllyIndex = firstAlive,
            selectedTargetIndex = resolveTargetIndex(updatedEnemies, postEnemy.selectedTargetIndex),
            selectedAllyTargetIndex = resolveTargetIndex(updatedAllies, postEnemy.selectedAllyTargetIndex),
            activeCombo = refreshedCombo,
            availableCombos = refreshedAvailableCombos,
            multiZordComboDef = refreshedMultiZordCombo,
            availableZordCombos = refreshedZordCombos,
            zordFusionMeter = nextTurnFusionMeter,
            actedAllyIndicesThisRound = emptySet(),
            isPlayerTurn = true,
            isAnimating = false,
            activeVfx = null,
            turnNumber = nextTurnNum,
            zordTurnsRemaining = nextTurnsLeft,
            activeArenaHazard = nextHazard,
            hazardInteractiveUsedThisTurn = false,
        )
        beginTurnForAlly(firstAlive)
    }

    /**
     * Builds the Victory Presentation specification strictly from the Rangers who actually
     * participated in the mission (never the player's entire roster), scaling duration &
     * formation style by mission difficulty and team synergy.
     */
    fun buildVictoryPresentationSpec(
        participatingIds: List<String>,
        cfg: BattleLaunchConfig,
        equippedSuits: Map<String, String> = activeEquippedSuits,
        equippedAlternateWeapons: Map<String, String> = emptyMap(),
    ): VictoryPresentationSpec {
        val cleanIds = participatingIds
            .map { it.trim() }
            .filter {
                it.isNotBlank() &&
                    !it.startsWith("zord_", ignoreCase = true) &&
                    !it.startsWith("combo_", ignoreCase = true)
            }
            .distinct()
        val defs = cleanIds.mapNotNull { GameCatalog.getRangerOrStoryTemplate(it) }
        val names = defs.map { it.name }
        val bySeason = defs.groupBy { it.season }
        val dominantEntry = bySeason.maxByOrNull { it.value.size }
        val hasNinjorAlienAlliance = "mmpr_ninjor" in cleanIds &&
            defs.count { it.season == com.example.model.RangerSeason.ALIEN } >= 2
        val specialTeamTitle = when {
            hasNinjorAlienAlliance -> "NINJOR & AQUITAR ALLIANCE"
            dominantEntry != null && dominantEntry.value.size >= 3 ->
                "${dominantEntry.key.label.uppercase()} FORMATION"
            else -> null
        }
        val formationPattern = when {
            hasNinjorAlienAlliance -> VictoryFormationPattern.NINJOR_AQUITAR_ALLIANCE
            dominantEntry != null && dominantEntry.value.size >= 3 -> when (dominantEntry.key) {
                com.example.model.RangerSeason.MMPR -> VictoryFormationPattern.MMPR_DIAMOND
                com.example.model.RangerSeason.DINO_THUNDER -> VictoryFormationPattern.DINO_CHEVRON
                com.example.model.RangerSeason.SPD -> VictoryFormationPattern.SPD_TACTICAL
                com.example.model.RangerSeason.NINJA_STORM -> VictoryFormationPattern.NINJA_CYCLONE
                com.example.model.RangerSeason.MYSTIC_FORCE -> VictoryFormationPattern.MYSTIC_ARC
                com.example.model.RangerSeason.IN_SPACE -> VictoryFormationPattern.IN_SPACE_WING
                com.example.model.RangerSeason.ALIEN -> VictoryFormationPattern.ALIEN_WAVE
                com.example.model.RangerSeason.TURBO -> VictoryFormationPattern.TURBO_GRID
                com.example.model.RangerSeason.DAIRANGER -> VictoryFormationPattern.FULL_SQUAD_WEDGE
                com.example.model.RangerSeason.LIGHTSPEED_RESCUE -> VictoryFormationPattern.FULL_SQUAD_WEDGE
                else -> VictoryFormationPattern.FULL_SQUAD_WEDGE
            }
            cleanIds.size == 1 -> VictoryFormationPattern.SOLO_SPOTLIGHT
            cleanIds.size == 2 -> VictoryFormationPattern.DUO_CROSS
            cleanIds.size == 3 -> VictoryFormationPattern.TRIO_V
            else -> VictoryFormationPattern.FULL_SQUAD_WEDGE
        }
        val formationLabel = when {
            specialTeamTitle != null -> specialTeamTitle
            cleanIds.isEmpty() -> "MISSION VICTORY"
            cleanIds.size == 1 -> "SOLO HERO SPOTLIGHT"
            cleanIds.size == 2 -> "DUO STRIKE FORMATION"
            cleanIds.size == 3 -> "TRIAD V-FORMATION"
            else -> "${cleanIds.size}-RANGER FULL SQUAD FORMATION"
        }
        val isBoss = when (cfg) {
            is BattleLaunchConfig.Mission -> cfg.mission.giantBoss != null ||
                cfg.mission.enemies.any { it.tier == OpponentTier.BOSS || it.tier == OpponentTier.GIANT_BOSS }
            is BattleLaunchConfig.SpecialOps -> true
            is BattleLaunchConfig.EndlessArena -> (_battleState.value?.endlessWavesCleared ?: 0) >= 3
            is BattleLaunchConfig.BattleTower -> cfg.floor == cfg.towerId.maxFloor || cfg.floor % 10 == 0
            is BattleLaunchConfig.ClanRaid -> true
            is BattleLaunchConfig.Pvp -> false
            is BattleLaunchConfig.GridDungeon -> cfg.bossId != null
        }
        val isElite = cfg is BattleLaunchConfig.Mission &&
            (cfg.mission.recommendedPower >= 900 || cfg.mission.enemies.any { it.tier == OpponentTier.MAJOR })
        val difficultyTier = when {
            specialTeamTitle != null -> VictoryDifficultyTier.SPECIAL_TEAM
            isBoss -> VictoryDifficultyTier.BOSS
            isElite -> VictoryDifficultyTier.ELITE
            else -> VictoryDifficultyTier.NORMAL
        }
        return VictoryPresentationSpec(
            participatingRangerIds = cleanIds,
            participatingNames = names,
            formationLabel = formationLabel,
            specialTeamTitle = specialTeamTitle,
            difficultyTier = difficultyTier,
            isBossVictory = isBoss,
            equippedSuits = equippedSuits,
            equippedAlternateWeapons = equippedAlternateWeapons,
            formationPattern = formationPattern,
        )
    }

    private fun finishBattle(victory: Boolean) {
        val state = _battleState.value ?: return
        val cfg = activeBattleConfig ?: return
        val victoryPresentation = if (victory) {
            val participatingRangerIds = buildList {
                state.participatingSquadIds.forEach { id ->
                    if (id.isNotBlank() && !id.startsWith("zord_", ignoreCase = true) && !id.startsWith("combo_", ignoreCase = true)) {
                        add(id)
                    }
                }
                state.allies
                    .filter { !it.isZord && !it.isMegazord }
                    .forEach { ally -> if (ally.id.isNotBlank()) add(ally.id) }
                if (isEmpty()) {
                    activeSquadIds.forEach { id ->
                        if (id.isNotBlank() && !id.startsWith("zord_", ignoreCase = true) && !id.startsWith("combo_", ignoreCase = true)) {
                            add(id)
                        }
                    }
                }
            }.distinct()
            val liveEquippedSuits = buildMap {
                putAll(activeEquippedSuits)
                state.allies.forEach { ally ->
                    val liveForm = ally.suitFormId?.takeIf { it.isNotBlank() }
                    if (liveForm != null) {
                        put(ally.id, liveForm)
                    }
                }
            }
            val liveEquippedAltWeapons = buildMap {
                state.allies.forEach { ally ->
                    val altWpn = ally.equippedAlternateWeaponId.takeIf { it.isNotBlank() }
                    if (altWpn != null) {
                        put(ally.id, altWpn)
                    }
                }
            }
            buildVictoryPresentationSpec(
                participatingIds = participatingRangerIds,
                cfg = cfg,
                equippedSuits = liveEquippedSuits,
                equippedAlternateWeapons = liveEquippedAltWeapons,
            )
        } else null

        val hadSynergy = state.activePassives.isNotEmpty()
        val usedZord = state.inZordPhase
        val bossesKilled = if (victory) {
            state.enemies.count { it.isGiant || it.enemyTier == OpponentTier.BOSS || it.enemyTier == OpponentTier.GIANT_BOSS }
                .coerceAtLeast(if (state.hiddenZordTriggered || state.inZordPhase) 1 else 0)
        } else 0

        val summary = when (cfg) {
            is BattleLaunchConfig.Mission -> {
                val m = cfg.mission
                val isActMission = EarthPrimeCampaignCatalog.isActMissionId(m.id)
                val shardName = if (m.isZordShardReward) {
                    GameCatalog.getZord(m.rewardShardTargetId)?.name
                } else {
                    GameCatalog.getRanger(m.rewardShardTargetId)?.name
                }
                val secondaryShardName = m.secondaryRewardShardTargetId?.takeIf { it.isNotBlank() && m.secondaryRewardShardAmount > 0 }?.let { targetId ->
                    if (m.secondaryIsZordShardReward) {
                        GameCatalog.getZord(targetId)?.name
                    } else {
                        GameCatalog.getRanger(targetId)?.name
                    }
                }
                val currentAvgHp = if (state.allies.isNotEmpty()) {
                    state.allies.map { it.hp.toFloat() / it.maxHp.coerceAtLeast(1) }.average().toFloat()
                } else 0f
                val finalSurviving = rangerPhaseSurviving ?: state.allies.count { it.isAlive }
                val finalTotal = rangerPhaseTotal ?: state.allies.size
                val combinedHp = rangerPhaseAvgHp?.let { (it + currentAvgHp) / 2f } ?: currentAvgHp
                val protectedAlive = state.protectedAlly?.isAlive ?: true
                val effectiveVictory = victory && protectedAlive
                val breakdown = PerformanceRatingEngine.evaluateStoryMission(
                    StoryScoringInput(
                        activityType = when {
                            com.example.model.SpecialCampaignCatalog.isPermanentPostActMissionId(m.id) ->
                                ActivityRatingType.PERMANENT_EVENT
                            com.example.model.SpecialCampaignCatalog.isLimitedRotatingEventMissionId(m.id) ||
                                com.example.model.MaterialFarmingCatalog.isDailyLimitedFarmingMission(m.id) ->
                                ActivityRatingType.LIMITED_EVENT
                            m.isZordMission -> ActivityRatingType.ZORD_BATTLE
                            m.enemies.any { it.tier == OpponentTier.BOSS } -> ActivityRatingType.STORY_BOSS
                            else -> ActivityRatingType.STORY_MISSION
                        },
                        victory = effectiveVictory,
                        difficulty = cfg.difficulty,
                        turnsTaken = state.turnNumber,
                        targetTurns = m.targetTurns.coerceAtLeast(4),
                        survivingAllies = finalSurviving,
                        totalAllies = finalTotal,
                        avgAllyHpPct = combinedHp,
                        totalDamageDealt = if (effectiveVictory) battleTotalEnemyMaxHp.coerceAtLeast(1) else {
                            state.enemies.sumOf { (it.maxHp - it.hp).coerceAtLeast(0) }
                        },
                        totalEnemyMaxHp = battleTotalEnemyMaxHp.coerceAtLeast(state.enemies.sumOf { it.maxHp }.coerceAtLeast(1)),
                        tacticalActionsUsed = battleTacticalActionsUsed.coerceAtLeast(1),
                        totalPlayerActions = battleTotalPlayerActions.coerceAtLeast(1),
                        statusOrAdvantageHits = battleStatusAppliedCount,
                        unitedOrZordUsed = usedZord || battleUnitedAttacksUsed > 0,
                        modeChangeUsed = battleModeChangeUsed,
                        isProtectObjective = state.protectedAlly != null,
                        protectedAllyHpPct = state.protectedAlly?.hpFraction,
                        protectedAllyAlive = protectedAlive,
                        isRescueObjective = m.isRescueObjective,
                        rescuedCiviliansRatio = if (m.isRescueObjective && effectiveVictory) 1f else 0f,
                        zeroDamageTurns = battleZeroDamageTurns,
                        consecutiveHealOrGuardTurns = battleConsecutiveHealOrGuardTurns,
                        repetitiveBasicOnlyTurns = battleRepetitiveBasicTurns,
                    ),
                )
                if (effectiveVictory) {
                    val starsEarned = breakdown.stars
                    val mult = PerformanceRatingConfig.storyRewardMultiplierForStars(starsEarned)
                    val isNewRecord = starsEarned > battleBaselineBestStars || breakdown.totalScore > battleBaselineBestScore
                    val actMissionDef = EarthPrimeCampaignCatalog.missionById(m.id)
                    val isActFinale = actMissionDef?.isActFinale == true
                    val completedActDef = actMissionDef?.let { EarthPrimeCampaignCatalog.actById(it.actId) }
                    val actTitleLabel = completedActDef?.actNumeral ?: "ACT I"
                    val featuredRangerUnlockId = completedActDef?.completionPackage?.permanentRangerId?.takeIf { it.isNotBlank() }
                    val gemRewardText = if (m.rewardGemColor != null && m.rewardGemTier != null && m.rewardGemAmount > 0) {
                        val lowerTier = when (m.rewardGemTier) {
                            GemTier.SMALL -> null
                            GemTier.MEDIUM -> GemTier.SMALL
                            GemTier.LARGE -> GemTier.MEDIUM
                            GemTier.SUPER_CHARGED -> GemTier.LARGE
                        }
                        if (lowerTier != null && m.bonusLowerTierGemAmount > 0) {
                            "+${m.rewardGemAmount} ${m.rewardGemColor.label} ${m.rewardGemTier.shortLabel} & +${m.bonusLowerTierGemAmount} ${lowerTier.shortLabel} Crystals"
                        } else {
                            "+${m.rewardGemAmount} ${m.rewardGemColor.label} ${m.rewardGemTier.label} Crystals"
                        }
                    } else null
                    BattleResultSummary(
                        victory = true,
                        mode = BattleMode.MISSION,
                        title = if (isActFinale) "$actTitleLabel COMPLETED!" else "MISSION COMPLETE!",
                        subtitle = m.title,
                        coinsEarned = (m.rewardCoins * mult).roundToInt(),
                        crystalsEarned = m.rewardCrystals,
                        keysEarned = m.rewardKeys,
                        passXpEarned = (m.rewardPassXp * mult).roundToInt(),
                        alloysEarned = m.rewardAlloys,
                        coresEarned = m.rewardCores,
                        gridCredsEarned = m.rewardGridCreds,
                        materialXEarned = m.rewardMaterialX,
                        materialYEarned = m.rewardMaterialY,
                        materialZEarned = m.rewardMaterialZ,
                        playerXpEarned = 110,
                        shardTargetName = shardName,
                        shardAmount = m.rewardShardAmount,
                        secondaryShardTargetName = secondaryShardName,
                        secondaryShardAmount = m.secondaryRewardShardAmount,
                        gemRewardText = gemRewardText,
                        starsEarned = starsEarned,
                        starCriteriaText = breakdown.summaryLabel,
                        victoryPresentation = victoryPresentation,
                        unitedAttacksUsed = battleUnitedAttacksUsed,
                        specialAttacksUsed = battleSpecialAttacksUsed,
                        statusAppliedCount = battleStatusAppliedCount,
                        supportMovesUsed = battleSupportMovesUsed,
                        hadActiveSynergy = hadSynergy,
                        usedZordPhase = usedZord,
                        bossesDefeatedCount = bossesKilled,
                        performanceBreakdown = breakdown,
                        previousBestStars = battleBaselineBestStars,
                        previousBestScore = battleBaselineBestScore,
                        isNewRecord = isNewRecord,
                        protectedAllyHpPct = state.protectedAlly?.hpFraction,
                        usedModeChange = battleModeChangeUsed,
                        isEarthPrimeActMission = isActMission,
                        actFinaleCompleted = isActFinale,
                        newlyUnlockedRangerId = if (isActFinale && featuredRangerUnlockId != null && !battleHadOwnedFeaturedRangerAtStart) {
                            featuredRangerUnlockId
                        } else {
                            null
                        },
                    )
                } else {
                    val defeatSubtitle = if (!protectedAlive && state.protectedAlly != null) {
                        "${state.protectedAlly.name} fell in combat — keep them safe at all costs!"
                    } else {
                        "Upgrade your Rangers or Zord in the Hangar and try again!"
                    }
                    BattleResultSummary(
                        victory = false,
                        mode = BattleMode.MISSION,
                        title = if (!protectedAlive) "MISSION FAILED • ALLY FALLEN" else "RETREAT TO COMMAND",
                        subtitle = defeatSubtitle,
                        coinsEarned = 40,
                        passXpEarned = 20,
                        starsEarned = 0,
                        starCriteriaText = breakdown.summaryLabel,
                        unitedAttacksUsed = battleUnitedAttacksUsed,
                        specialAttacksUsed = battleSpecialAttacksUsed,
                        statusAppliedCount = battleStatusAppliedCount,
                        supportMovesUsed = battleSupportMovesUsed,
                        performanceBreakdown = breakdown,
                        previousBestStars = battleBaselineBestStars,
                        previousBestScore = battleBaselineBestScore,
                        protectedAllyHpPct = state.protectedAlly?.hpFraction,
                        usedModeChange = battleModeChangeUsed,
                        isEarthPrimeActMission = isActMission,
                    )
                }
            }
            is BattleLaunchConfig.SpecialOps -> {
                val arenaBonus = when (cfg.operation.arenaMode) {
                    com.example.model.SpecialOpsArenaMode.STANDARD_ARENA ->
                        if (cfg.isFirstClear) SpecialOpsCatalog.activeStandardArenaModifier(cfg.weekKey).crystalBonus else 10L
                    com.example.model.SpecialOpsArenaMode.APEX_ARENA ->
                        if (cfg.isFirstClear) SpecialOpsCatalog.activeApexArenaModifier(cfg.weekKey).crystalBonus else 15L
                    com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION -> 0L
                }
                val crystalsEarned = (if (cfg.isFirstClear) {
                    cfg.difficulty.firstClearCrystals
                } else {
                    cfg.difficulty.repeatClearCrystals
                }) + arenaBonus
                val shardCount = cfg.operation.rewardShardAmount + cfg.difficulty.ordinal
                val shardTargetName = if (cfg.operation.isZordShardReward) {
                    GameCatalog.getZord(cfg.operation.rewardShardTargetId)?.name
                } else {
                    GameCatalog.getRanger(cfg.operation.rewardShardTargetId)?.name
                }
                if (victory) {
                    BattleResultSummary(
                        victory = true,
                        mode = BattleMode.SPECIAL_OPS,
                        title = if (cfg.isFirstClear) "SPEC OPS FIRST CLEAR!" else "SPEC OPS CLEARED!",
                        subtitle = "${cfg.operation.title} • ${cfg.difficulty.label} (${cfg.weekKey})",
                        coinsEarned = cfg.difficulty.bonusCoins,
                        alloysEarned = cfg.difficulty.bonusAlloys,
                        coresEarned = cfg.difficulty.bonusCores,
                        passXpEarned = 110 + cfg.difficulty.ordinal * 45,
                        playerXpEarned = 145,
                        shardTargetName = shardTargetName,
                        shardAmount = shardCount,
                        specOpsCrystalsEarned = crystalsEarned,
                        specialOpsOperationId = cfg.operation.id,
                        specialOpsDifficultyKey = cfg.difficulty.key,
                        specialOpsFirstClear = cfg.isFirstClear,
                        victoryPresentation = victoryPresentation,
                        unitedAttacksUsed = battleUnitedAttacksUsed,
                        specialAttacksUsed = battleSpecialAttacksUsed,
                        statusAppliedCount = battleStatusAppliedCount,
                        supportMovesUsed = battleSupportMovesUsed,
                        hadActiveSynergy = hadSynergy,
                        usedZordPhase = usedZord,
                        bossesDefeatedCount = bossesKilled.coerceAtLeast(1),
                    )
                } else {
                    BattleResultSummary(
                        victory = false,
                        mode = BattleMode.SPECIAL_OPS,
                        title = "SPECIAL OPS FAILED",
                        subtitle = "${cfg.operation.title} (${cfg.difficulty.label}) — Adjust archetype counters & try again!",
                        coinsEarned = 55,
                        passXpEarned = 25,
                        specialOpsOperationId = cfg.operation.id,
                        specialOpsDifficultyKey = cfg.difficulty.key,
                        unitedAttacksUsed = battleUnitedAttacksUsed,
                        specialAttacksUsed = battleSpecialAttacksUsed,
                        statusAppliedCount = battleStatusAppliedCount,
                        supportMovesUsed = battleSupportMovesUsed,
                    )
                }
            }
            is BattleLaunchConfig.BattleTower -> {
                val hiddenCleared = victory && state.hiddenZordTriggered && state.isExpertHiddenZordPhase
                if (victory) {
                    val rewards = BattleTowerCatalog.previewFloorRewards(
                        towerId = cfg.towerId,
                        floor = cfg.floor,
                        activeModifierIds = cfg.activeModifierIds,
                        isFirstClearOfMilestone = activeTowerFirstClearEligible,
                        hiddenZordCleared = hiddenCleared,
                    )
                    val shardName = rewards.featuredShardRangerId?.let { GameCatalog.getRanger(it)?.name }
                    val gemText = if (rewards.gemColor != null && rewards.gemTier != null && rewards.gemAmount > 0) {
                        "+${rewards.gemAmount} ${rewards.gemColor.label} ${rewards.gemTier.shortLabel} Crystals"
                    } else null
                    val cosmeticLabel = if (rewards.unlockedCosmeticId == BattleTowerCatalog.EXPERT_HIDDEN_ZORD_REWARD_COSMETIC) {
                        "Serpentera Eclipse Plate Unlocked"
                    } else null
                    BattleResultSummary(
                        victory = true,
                        mode = BattleMode.BATTLE_TOWER,
                        title = if (hiddenCleared) "ECLIPSE TITAN VANQUISHED!" else "FLOOR ${cfg.floor} CLEARED!",
                        subtitle = rewards.specialSummary.ifBlank { "${cfg.towerId.title} • Advancing to Floor ${(cfg.floor + 1).coerceAtMost(cfg.towerId.maxFloor)}" },
                        coinsEarned = rewards.coins,
                        crystalsEarned = rewards.morphinCrystals,
                        passXpEarned = rewards.passXp,
                        alloysEarned = rewards.xazordAlloys,
                        coresEarned = rewards.upgradeCores,
                        playerXpEarned = 140,
                        shardTargetName = shardName,
                        shardAmount = rewards.featuredShardAmount,
                        gemRewardText = gemText,
                        victoryPresentation = victoryPresentation,
                        unitedAttacksUsed = battleUnitedAttacksUsed,
                        specialAttacksUsed = battleSpecialAttacksUsed,
                        statusAppliedCount = battleStatusAppliedCount,
                        supportMovesUsed = battleSupportMovesUsed,
                        hadActiveSynergy = hadSynergy,
                        usedZordPhase = usedZord,
                        bossesDefeatedCount = bossesKilled + if (hiddenCleared) 1 else 0,
                        towerHiddenZordTriggered = state.hiddenZordTriggered,
                        towerHiddenZordDefeated = hiddenCleared,
                        gridCredsEarned = rewards.gridCreds,
                        materialXEarned = rewards.materialX,
                        materialYEarned = rewards.materialY,
                        materialZEarned = rewards.materialZ,
                        unlockedCosmeticLabel = cosmeticLabel,
                        towerId = cfg.towerId,
                        completedTowerFloor = cfg.floor,
                        maxTowerFloor = cfg.towerId.maxFloor,
                        activeModifierIds = cfg.activeModifierIds,
                    )
                } else {
                    val defeatSubtitle = if (cfg.towerId.checkpointInterval <= 0) {
                        "Standard Tower has zero checkpoints — run resets to Floor 1."
                    } else {
                        "Defeated — returning to your saved Floor-${cfg.towerId.checkpointInterval} checkpoint."
                    }
                    BattleResultSummary(
                        victory = false,
                        mode = BattleMode.BATTLE_TOWER,
                        title = "TOWER RUN HALTED",
                        subtitle = defeatSubtitle,
                        unitedAttacksUsed = battleUnitedAttacksUsed,
                        specialAttacksUsed = battleSpecialAttacksUsed,
                        statusAppliedCount = battleStatusAppliedCount,
                        supportMovesUsed = battleSupportMovesUsed,
                        towerHiddenZordTriggered = state.hiddenZordTriggered,
                        towerHiddenZordDefeated = false,
                        towerId = cfg.towerId,
                        completedTowerFloor = cfg.floor,
                        maxTowerFloor = cfg.towerId.maxFloor,
                        activeModifierIds = cfg.activeModifierIds,
                    )
                }
            }
            is BattleLaunchConfig.Pvp -> {
                val delta = if (victory) 28 else -12
                BattleResultSummary(
                    victory = victory,
                    mode = BattleMode.PVP,
                    title = if (victory) "ARENA VICTORY!" else "ARENA DEFEAT",
                    subtitle = "Match vs ${cfg.opponent.callsign}",
                    coinsEarned = if (victory) 240 else 90,
                    crystalsEarned = if (victory) 25 else 5,
                    passXpEarned = if (victory) 80 else 35,
                    ratingDelta = delta,
                    victoryPresentation = victoryPresentation,
                    unitedAttacksUsed = battleUnitedAttacksUsed,
                    specialAttacksUsed = battleSpecialAttacksUsed,
                    statusAppliedCount = battleStatusAppliedCount,
                    supportMovesUsed = battleSupportMovesUsed,
                    hadActiveSynergy = hadSynergy,
                )
            }
            is BattleLaunchConfig.ClanRaid -> {
                val dmg = state.raidDamageTotal.coerceAtLeast(100L)
                BattleResultSummary(
                    victory = true,
                    mode = BattleMode.CLAN_RAID,
                    title = "ZORD RAID COMPLETE!",
                    subtitle = "${cfg.bossName} took $dmg damage!",
                    coinsEarned = 180,
                    alloysEarned = 2,
                    passXpEarned = 60,
                    raidDamageDealt = dmg,
                    victoryPresentation = victoryPresentation,
                    usedZordPhase = true,
                )
            }
            is BattleLaunchConfig.EndlessArena -> {
                val wavesCleared = state.endlessWavesCleared.coerceAtLeast(0)
                val finalRewards = com.example.model.EndlessArenaCatalog.computeFinalRewards(
                    kind = cfg.arenaKind,
                    wavesCleared = wavesCleared,
                    earnedWeaponIds = state.endlessEarnedWeaponIds,
                )
                val dropSummary = if (finalRewards.earnedWeaponIds.isNotEmpty()) {
                    val names = finalRewards.earnedWeaponIds.mapNotNull {
                        com.example.model.SpecialOpsWeaponCatalog.weaponById(it)?.name
                    }
                    " • Drops: ${names.joinToString(", ")}"
                } else ""
                BattleResultSummary(
                    victory = wavesCleared > 0,
                    mode = BattleMode.SPECIAL_OPS,
                    title = if (wavesCleared > 0) "${cfg.arenaKind.shortLabel} RUN COMPLETE!" else "${cfg.arenaKind.shortLabel} RUN ENDED",
                    subtitle = "Cleared $wavesCleared Endless Wave(s) • ${state.endlessActivePerkIds.size} Perk(s)$dropSummary",
                    coinsEarned = finalRewards.powerCoins.toInt(),
                    alloysEarned = finalRewards.zordAlloys.toInt(),
                    coresEarned = finalRewards.upgradeCores.toInt(),
                    passXpEarned = finalRewards.passXp.toInt(),
                    playerXpEarned = (40 + wavesCleared * 18),
                    specOpsCrystalsEarned = finalRewards.specOpsCrystals,
                    victoryPresentation = if (wavesCleared > 0) victoryPresentation else null,
                    unitedAttacksUsed = battleUnitedAttacksUsed,
                    specialAttacksUsed = battleSpecialAttacksUsed,
                    statusAppliedCount = battleStatusAppliedCount,
                    supportMovesUsed = battleSupportMovesUsed,
                    hadActiveSynergy = hadSynergy,
                    droppedWeaponIds = finalRewards.earnedWeaponIds,
                    endlessArenaKind = cfg.arenaKind,
                    endlessRunId = cfg.runId,
                    endlessWavesCleared = wavesCleared,
                    endlessPerksChosen = state.endlessActivePerkIds,
                )
            }
            is BattleLaunchConfig.GridDungeon -> {
                val baseCoins = if (victory) 250 else 0
                val basePassXp = if (victory) 50 else 0
                val scaledCoins = com.example.model.GridDungeonChallengeCatalog.scaleChallengeRewardInt(
                    baseValue = baseCoins,
                    isChallengeMode = victory && cfg.isChallengeMode,
                    dungeonId = cfg.dungeonId,
                    selectedModifierIds = cfg.selectedChallengeModifierIds,
                )
                val scaledPassXp = com.example.model.GridDungeonChallengeCatalog.scaleChallengeRewardInt(
                    baseValue = basePassXp,
                    isChallengeMode = victory && cfg.isChallengeMode,
                    dungeonId = cfg.dungeonId,
                    selectedModifierIds = cfg.selectedChallengeModifierIds,
                )
                val earnedTriumphs = if (victory) {
                    buildList {
                        val sprocketObjDone = state.roomObjective?.type == RoomEncounterObjectiveType.M2_D2_SPROCKET_BOMB_REDIRECT &&
                            state.roomObjective.isCompleted
                        if ((cfg.roomId == "M2_D2" || cfg.bossId == "boss_machine_sprocket" || cfg.bossId == "boss_prince_sprocket") &&
                            (battleSprocketBombRedirected || sprocketObjDone)
                        ) {
                            add(com.example.model.MachineMoonBaseTriumphCatalog.TRIUMPH_SPROCKET_BOMB_REDIRECT)
                        }
                        if ((cfg.roomId == "M3_D2" || cfg.bossId == "boss_machine_archerina" || cfg.bossId == "boss_princess_archerina") &&
                            battleArcherinaPrismBroken
                        ) {
                            add(com.example.model.MachineMoonBaseTriumphCatalog.TRIUMPH_ARCHERINA_PRISM_BREAK)
                        }
                        if (cfg.roomId == "M4_E4") {
                            add(com.example.model.MachineMoonBaseTriumphCatalog.TRIUMPH_M4_E4_SUDDEN_DEATH)
                        }
                        if (cfg.roomId == "M6_E2") {
                            add(com.example.model.MachineMoonBaseTriumphCatalog.TRIUMPH_M6_E2_APEX_REACTOR)
                        }
                    }
                } else {
                    emptyList()
                }
                BattleResultSummary(
                    victory = victory,
                    mode = BattleMode.GRID_DUNGEON,
                    title = if (victory) {
                        when {
                            cfg.isChallengeMode && cfg.bossId != null -> "CHALLENGE MODE BOSS CONQUERED!"
                            cfg.isChallengeMode -> "CHALLENGE SECTOR CLEARED!"
                            cfg.bossId != null -> "MACHINE EMPIRE BOSS DEFEATED!"
                            else -> "SECTOR ENCOUNTER CLEARED!"
                        }
                    } else "DEFEATED IN GRID DUNGEON",
                    subtitle = if (victory) {
                        val modTag = if (cfg.isChallengeMode) " [Challenge • ${cfg.selectedChallengeModifierIds.size} Mod(s)]" else ""
                        if (cfg.bossId != null) "Sector ${cfg.floorNumber} Boss neutralized.$modTag" else "Room ${cfg.roomId} secured.$modTag"
                    } else "Rangers evacuated to safe zone.",
                    coinsEarned = scaledCoins,
                    passXpEarned = scaledPassXp,
                    victoryPresentation = victoryPresentation,
                    unitedAttacksUsed = battleUnitedAttacksUsed,
                    specialAttacksUsed = battleSpecialAttacksUsed,
                    statusAppliedCount = battleStatusAppliedCount,
                    supportMovesUsed = battleSupportMovesUsed,
                    hadActiveSynergy = hadSynergy,
                    bossesDefeatedCount = if (victory && cfg.bossId != null) 1 else 0,
                    isGridDungeonChallengeMode = cfg.isChallengeMode,
                    challengeModifierIds = cfg.selectedChallengeModifierIds,
                    earnedMachineMoonBaseTriumphIds = earnedTriumphs,
                    postBattleRangerHp = state.allies.associate { it.id to it.hp.coerceAtLeast(0) },
                    postBattleRangerMaxHp = state.allies.associate { it.id to it.maxHp.coerceAtLeast(1) },
                    weeklySecurityPersistKeys = buildSet {
                        addAll(state.weeklySecurityPersistKeys)
                        state.machineBossState?.let { bossSt ->
                            addAll(MachineMoonBaseBossSystem.mondoMultiRoomPersistKeys(bossSt))
                        }
                    },
                )
            }
        }

        // Package Combat Codex battle observations + recurring-boss-only adaptation memory
        val encodedCodexDelta = battleCodexObservations.mapValues { (_, rec) -> rec.encode() }
        val bossUpdates = mutableMapOf<String, String>()
        battleCodexObservations.keys.forEach { key ->
            val p = CombatCodexCatalog.profileForKey(key)
            if (p.isRecurringBoss) {
                val prev = BossAdaptationMemory.decode(key, loadedBossAdaptationMemory[key])
                val updated = BossAdaptationMemory(
                    bossKey = key,
                    lastCounteredPattern = inBattleAdaptation.dominantPlayerPattern,
                    encountersObserved = prev.encountersObserved + 1,
                )
                bossUpdates[key] = updated.encode()
            }
        }
        val stableBattleId = currentBattleInstanceId.ifBlank {
            state.battleInstanceId.ifBlank { "battle_${java.util.UUID.randomUUID()}" }
        }
        currentBattleInstanceId = stableBattleId
        val enrichedSummary = summary.copy(
            storyDifficulty = state.storyDifficulty,
            newlyDiscoveredWeaknesses = newlyDiscoveredWeaknesses.toList(),
            codexObservations = encodedCodexDelta,
            bossAdaptationUpdates = bossUpdates,
            battleInstanceId = stableBattleId,
        )

        _battleState.value = state.copy(
            isAnimating = false,
            activeVfx = null,
            activeUltimateCinematic = null,
            bossPhaseAlert = null,
            result = enrichedSummary,
            battleInstanceId = stableBattleId,
        )
        _completionEvent.value = BattleCompletionEvent(
            battleInstanceId = stableBattleId,
            summary = enrichedSummary,
            config = cfg,
            raidDamageTotal = state.raidDamageTotal,
        )
    }

    fun updateRaidOutcomeBanner(bossDefeated: Boolean, bossName: String, damageDealt: Long) {
        val state = _battleState.value ?: return
        val existing = state.result ?: return
        if (existing.mode != BattleMode.CLAN_RAID || !bossDefeated) return
        _battleState.value = state.copy(
            result = existing.copy(
                title = "RAID BOSS SHATTERED!",
                subtitle = "$bossName took $damageDealt damage!",
                coinsEarned = 450,
                alloysEarned = 5,
                passXpEarned = 120,
            ),
        )
    }

    private fun resolveTargetIndex(enemies: List<CombatUnit>, current: Int): Int {
        if (current in enemies.indices && enemies[current].isAlive) return current
        return enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
    }

    private fun buildEnemyUnit(
        enemy: EnemyTemplate,
        gridSlot: Int,
        isGiant: Boolean,
        codexKey: String,
        accentColor: Color,
        visualTier: EnemyVisualTier,
    ): CombatUnit {
        val stats = AdditiveStatPipeline.computeEnemyStats(enemy)
        return CombatUnit(
            id = enemy.id,
            name = enemy.name,
            isAlly = false,
            isZord = false,
            isGiant = isGiant,
            hp = stats.hp,
            maxHp = stats.hp,
            ep = 0,
            maxEp = 100,
            atk = stats.attack,
            def = stats.defense,
            spd = stats.speed,
            accuracy = stats.accuracy,
            rangedAtk = stats.rangedAttack,
            rangedDef = stats.rangedDefense,
            specialAtk = stats.specialAttack,
            specialDef = stats.specialDefense,
            primaryColor = enemy.color,
            accentColor = accentColor,
            enemyTier = enemy.tier,
            enemyVisualTier = visualTier,
            codexKey = codexKey,
            gridSlot = gridSlot,
            archetypeProfile = ArchetypeCatalog.profileForEnemy(enemy.id, enemy.name, enemy.tier),
        )
    }

    private fun buildRangerUnit(
        rangerId: String,
        owned: OwnedRanger?,
        isAlly: Boolean,
        gridSlot: Int = 0,
        synergy: SquadSynergySummary? = null,
        suitFormId: String? = null,
        profile: PlayerProfile? = null,
    ): CombatUnit {
        val def = GameCatalog.getRanger(rangerId) ?: GameCatalog.rangers.first()
        val lvl = (owned?.level ?: 1L).toInt().coerceIn(1, RangerMasteryCatalog.MAX_RANGER_LEVEL)
        val starPrestige = com.example.model.RangerStarAndPrestigeCatalog.evaluateBonuses(owned)
        val stars = starPrestige.stars
        val weaponRank = (owned?.weaponRank ?: 1L).toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
        val equippedAltWeaponId = com.example.model.WeaponEquipmentResolver.resolveEquippedAlternateWeaponId(
            rangerId = def.id,
            owned = owned,
            profile = profile,
        )
        val selectedPassiveId = com.example.model.WeaponEquipmentResolver.resolveSelectedPassiveId(
            alternateWeaponId = equippedAltWeaponId,
            owned = owned,
            profile = profile,
        )
        val weaponDef = SignatureWeaponCatalog.weaponFor(
            rangerId = def.id,
            equippedAlternateWeaponId = equippedAltWeaponId.ifBlank { null },
            selectedMachinePassiveId = selectedPassiveId.ifBlank { null },
        )
        val weaponStats = SignatureWeaponCatalog.computeStats(weaponDef, weaponRank)
        val mastery = RangerMasteryCatalog.evaluate(def.id, lvl)
        val masterBonuses = if (isAlly && profile != null) {
            TerraVentureCatalog.evaluateCombatBonuses(profile)
        } else {
            null
        }

        // MMB Challenge Weapon 3 selectable perks + STRICTLY Machine Moon Base ONLY unique passive
        val challengeWeapon = com.example.model.GridDungeonChallengeCatalog.challengeWeaponById(equippedAltWeaponId)
        val activeChallengePerks = if (challengeWeapon != null) {
            val savedPerkIds = profile?.selectedChallengeWeaponPerks?.get(challengeWeapon.id).orEmpty()
            challengeWeapon.activePerksFor(savedPerkIds)
        } else {
            emptyList()
        }
        val currentCfg = activeBattleConfig
        val isMachineMoonBaseDungeon = currentCfg is BattleLaunchConfig.GridDungeon &&
            (currentCfg.dungeonId == com.example.model.MachineWeaponCatalog.MACHINE_MOON_BASE_DUNGEON_ID ||
                currentCfg.dungeonId.contains("machine_moon_base", ignoreCase = true))
        val activeMmbPassive = com.example.model.GridDungeonChallengeCatalog.activeMmbPassiveFor(
            weaponId = equippedAltWeaponId,
            isInMachineMoonBase = isMachineMoonBaseDungeon,
        )
        val selectedMachinePassive = if (challengeWeapon == null && equippedAltWeaponId.isNotBlank()) {
            val altWeapon = com.example.model.MachineWeaponCatalog.weaponById(equippedAltWeaponId)
                ?: com.example.model.InnateLoadoutWeaponCatalog.weaponById(equippedAltWeaponId)
            altWeapon?.passiveForId(selectedPassiveId.ifBlank { null })
        } else {
            null
        }
        val activeSpecOpsDebuff = (currentCfg as? BattleLaunchConfig.SpecialOps)?.masterDebuff

        val machineBaseAtkPct = selectedMachinePassive?.let {
            com.example.model.StatRebalanceRules.floorAdditivePct(it.baseAtkBonusPct)
        } ?: 0f
        val machineBaseDefPct = selectedMachinePassive?.let {
            com.example.model.StatRebalanceRules.floorAdditivePct(it.baseDefBonusPct)
        } ?: 0f
        val machineBaseArmorPiercePct = selectedMachinePassive?.let {
            com.example.model.StatRebalanceRules.floorAdditivePct(it.baseArmorPiercePct)
        } ?: 0f
        val machineMmbDamagePct = if (isMachineMoonBaseDungeon && selectedMachinePassive != null) {
            com.example.model.StatRebalanceRules.floorAdditivePct(selectedMachinePassive.moonBaseExtraDamagePct)
        } else {
            0f
        }
        val machineMmbDamageReductionPct = if (isMachineMoonBaseDungeon && selectedMachinePassive != null) {
            com.example.model.StatRebalanceRules.floorAdditivePct(selectedMachinePassive.moonBaseDamageReductionPct)
        } else {
            0f
        }
        val machineMmbExtraEp = if (isMachineMoonBaseDungeon && selectedMachinePassive != null) {
            com.example.model.StatRebalanceRules.floorAdditiveInt(selectedMachinePassive.moonBaseExtraEpGain)
        } else {
            0
        }
        val machineMmbBossShredPct = if (isMachineMoonBaseDungeon && selectedMachinePassive != null) {
            com.example.model.StatRebalanceRules.floorAdditivePct(selectedMachinePassive.moonBaseBossShieldShredPct)
        } else {
            0f
        }

        val challengePerkAtkPct = activeChallengePerks.sumOf { it.atkBonusPct.toDouble() }.toFloat()
        val challengePerkDefPct = activeChallengePerks.sumOf { it.defBonusPct.toDouble() }.toFloat()
        val challengeExtraMods = AdditiveStatModifiers(
            hpFlat = activeChallengePerks.sumOf { it.effectiveHpBonus },
            speedPct = activeMmbPassive?.effectiveSpeedPct ?: 0f,
            attackPct = challengePerkAtkPct + machineBaseAtkPct + (activeMmbPassive?.effectiveAttackPct ?: 0f),
            rangedAttackPct = challengePerkAtkPct + machineBaseAtkPct,
            specialAttackPct = challengePerkAtkPct + machineBaseAtkPct + (activeMmbPassive?.effectiveSpecialAttackPct ?: 0f),
            defensePct = challengePerkDefPct + machineBaseDefPct,
            rangedDefensePct = challengePerkDefPct + machineBaseDefPct,
            specialDefensePct = challengePerkDefPct + machineBaseDefPct,
            speedFlat = activeChallengePerks.sumOf { it.spdBonus },
        )

        val effectiveSuit = suitFormId?.takeUnless { com.example.model.RangerModeChangeCatalog.isModeChangeSuitForm(it) }

        // Single unified additive 9-stat calculation pipeline (1:1 parity with Ranger Detail UI)
        val rawComputedStats = AdditiveStatPipeline.computeRangerStats(
            rangerDef = def,
            owned = owned,
            synergy = synergy,
            suitFormId = effectiveSuit,
            extraModifiers = masterBonuses?.statModifiers ?: AdditiveStatModifiers.ZERO,
            preFlooredExtraModifiers = challengeExtraMods,
        )
        // Apply Special Ops Master weekly debuff ONLY to allies in Master Special Ops
        val computedStats = if (isAlly && activeSpecOpsDebuff != null) {
            val atkScale = (1f - activeSpecOpsDebuff.allyAtkPenaltyPct).coerceAtLeast(0.5f)
            val defScale = (1f - activeSpecOpsDebuff.allyDefPenaltyPct).coerceAtLeast(0.5f)
            rawComputedStats.copy(
                attack = (rawComputedStats.attack * atkScale).roundToInt().coerceAtLeast(1),
                rangedAttack = (rawComputedStats.rangedAttack * atkScale).roundToInt().coerceAtLeast(1),
                specialAttack = (rawComputedStats.specialAttack * atkScale).roundToInt().coerceAtLeast(1),
                defense = (rawComputedStats.defense * defScale).roundToInt().coerceAtLeast(1),
                rangedDefense = (rawComputedStats.rangedDefense * defScale).roundToInt().coerceAtLeast(1),
                specialDefense = (rawComputedStats.specialDefense * defScale).roundToInt().coerceAtLeast(1),
            )
        } else {
            rawComputedStats
        }

        // Individual additive combat bonuses floored via StatRebalanceRules BEFORE combining
        val maxEpCap = 100 + com.example.model.StatRebalanceRules.floorAdditiveInt(masterBonuses?.maxEpBonus ?: 0)
        val startEpBonusTotal = com.example.model.StatRebalanceRules.floorAdditiveInt(weaponStats.startEpBonus) +
            com.example.model.StatRebalanceRules.floorAdditiveInt(synergy?.totalStartEpBonus ?: 0) +
            com.example.model.StatRebalanceRules.floorAdditiveInt(mastery.totalStartEpBonus) +
            com.example.model.StatRebalanceRules.floorAdditiveInt(masterBonuses?.startEpBonus ?: 0) +
            activeChallengePerks.sumOf { it.effectiveStartEp } +
            (activeMmbPassive?.effectiveStartEpBonus ?: 0) -
            (if (isAlly) (activeSpecOpsDebuff?.startBattleEpDrain ?: 0) else 0)
        val startEp = (30 + startEpBonusTotal).coerceIn(0, maxEpCap)
        val critBonus = com.example.model.StatRebalanceRules.floorAdditiveInt(weaponStats.critBonusPercent) +
            com.example.model.StatRebalanceRules.floorAdditiveInt(synergy?.totalCritBonusPct ?: 0) +
            com.example.model.StatRebalanceRules.floorAdditiveInt(mastery.totalCritBonusPct) +
            com.example.model.StatRebalanceRules.floorAdditiveInt(masterBonuses?.critBonusPct ?: 0) +
            activeChallengePerks.sumOf { it.effectiveCritPct } +
            (activeMmbPassive?.effectiveCritBonusPct ?: 0)
        val openingStatuses = if (mastery.grantOpeningShield) {
            listOf(ActiveStatus(StatusEffectType.SHIELD, 2))
        } else {
            emptyList()
        }

        val equippedEnhancements = owned?.equippedWeaponEnhancements.orEmpty()
        val equippedEnhancementDefs = WeaponOverhaulCatalog.equippedEnhancementsFor(
            rangerId = def.id,
            weaponLevel = weaponRank,
            equippedIds = equippedEnhancements,
        )
        val epCostReduce = com.example.model.StatRebalanceRules.floorAdditiveInt(masterBonuses?.epCostReduction ?: 0)
        val enhancedMoves = def.moves.map { baseMove ->
            val weapMove = WeaponOverhaulCatalog.applyEnhancementsToMove(
                move = baseMove,
                equipped = equippedEnhancementDefs,
            )
            if (epCostReduce > 0 && weapMove.epCost > 0) {
                weapMove.copy(epCost = (weapMove.epCost - epCostReduce).coerceAtLeast(1))
            } else {
                weapMove
            }
        }
        val ranks = enhancedMoves.indices.associateWith { slot ->
            MoveProgressionCatalog.moveRank(owned, slot)
        }
        val armorPierce = com.example.model.StatRebalanceRules.floorAdditivePct(mastery.armorPiercePct) +
            com.example.model.StatRebalanceRules.floorAdditivePct(masterBonuses?.armorPiercePct ?: 0f) +
            machineBaseArmorPiercePct +
            machineMmbBossShredPct +
            activeChallengePerks.sumOf { it.effectiveArmorPiercePct.toDouble() }.toFloat() +
            (activeMmbPassive?.effectiveArmorPiercePct ?: 0f)
        val turnEp = com.example.model.StatRebalanceRules.floorAdditiveInt(mastery.turnEpRegen) +
            machineMmbExtraEp
        val bonusDmg = com.example.model.StatRebalanceRules.floorAdditivePct(mastery.bonusDamagePct) +
            com.example.model.StatRebalanceRules.floorAdditivePct(masterBonuses?.comboDamageBonusPct ?: 0f) +
            machineMmbDamagePct
        val lifesteal = com.example.model.StatRebalanceRules.floorAdditivePct(mastery.lifestealPct) +
            activeChallengePerks.sumOf { it.effectiveLifestealPct.toDouble() }.toFloat()
        return CombatUnit(
            id = if (isAlly) def.id else "enemy_${def.id}",
            name = def.name,
            isAlly = isAlly,
            isZord = false,
            isGiant = false,
            hp = computedStats.hp,
            maxHp = computedStats.hp,
            ep = startEp,
            maxEp = maxEpCap,
            atk = computedStats.attack,
            def = computedStats.defense,
            spd = computedStats.speed,
            accuracy = computedStats.accuracy,
            rangedAtk = computedStats.rangedAttack,
            rangedDef = computedStats.rangedDefense,
            specialAtk = computedStats.specialAttack,
            specialDef = computedStats.specialDefense,
            primaryColor = def.color,
            accentColor = def.visorColor,
            statuses = openingStatuses,
            gridSlot = gridSlot.coerceIn(0, TacticalGridEngine.TOTAL_SLOTS - 1),
            moves = enhancedMoves,
            moveRanks = ranks,
            unlockedStars = stars,
            critBonusPct = critBonus,
            season = def.season,
            armorPiercePct = armorPierce,
            lifestealPct = lifesteal,
            turnEpRegen = turnEp,
            bonusDamagePct = bonusDmg,
            incomingDamageReductionPct = machineMmbDamageReductionPct,
            postSpecialHealPct = activeMmbPassive?.effectivePostSpecialHealPct ?: 0f,
            archetypeProfile = def.archetypeProfile,
            suitFormId = effectiveSuit,
            weaponLevel = weaponRank,
            equippedEnhancementIds = equippedEnhancements,
            ultimateEnergy = 0, // Strictly resets at the start of every battle!
            modeChangeCharge = 0,
            isModeChanged = false,
            modeChangeUnlocked = if (isAlly) {
                com.example.model.RangerModeChangeCatalog.isModeChangeUnlocked(def.id, profile)
            } else {
                false
            },
            unlockedModeChangeSuitIds = if (isAlly) {
                com.example.model.RangerModeChangeCatalog.unlockedSpecsFor(def.id, profile).map { it.transformedSuitFormId }
            } else {
                emptyList()
            },
            equippedAlternateWeaponId = equippedAltWeaponId,
            equippedAuraId = if (isAlly && profile != null) com.example.model.ProfileCatalog.effectiveVfxForRanger(profile, def.id) else "",
        )
    }

    private data class MultiZordDeploymentBundle(
        val units: List<CombatUnit>,
        val primaryDef: ZordDef,
        val primaryPassive: ZordPassiveBonus,
        val teamBonus: MultiZordTeamBonus,
    )

    private fun buildMultiOrSingleZordDeployment(
        deployedIds: List<String>,
        enforceStoryZords: Boolean,
        trialLevel: Long,
        forcedFormId: String?,
        combinedZordId: String,
        ownedZords: List<OwnedZord>,
        squadIds: List<String>,
    ): MultiZordDeploymentBundle {
        val cleanIds = deployedIds.distinct().take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
            .ifEmpty { listOf("zord_dino_megazord") }
        val teamBonus = ZordTeamBonusEngine.evaluateTeam(cleanIds)
        if (cleanIds.size == 1) {
            val zId = cleanIds.first()
            val (unit, def, passive) = if (enforceStoryZords) {
                val rawDefaultForm = forcedFormId
                    ?: ZordTransformationCatalog.specFor(zId)?.defaultFormId
                    ?: "megazord"
                val defaultForm = ZordTransformationCatalog.battleStartFormIdFor(zId, rawDefaultForm) ?: rawDefaultForm
                val existingZord = ownedZords.find { it.zordId == zId && it.unlocked }
                val trialZord = OwnedZord(
                    zordId = zId,
                    unlocked = true,
                    level = max(existingZord?.level ?: 1L, trialLevel.coerceAtLeast(12L)),
                    stars = max(existingZord?.stars ?: 1L, 2L),
                    selectedFormId = defaultForm,
                )
                val zDef = GameCatalog.getZord(zId) ?: GameCatalog.zords.first()
                val pas = ZordSynergyCatalog.evaluatePassive(zDef, squadIds)
                val built = buildZordUnit(zId, trialZord, isAlly = true, passive = pas).copy(isTrialStoryUnit = true)
                Triple(built, zDef, pas)
            } else {
                val existingOwned = ownedZords.find { it.zordId == zId }
                val fallbackForm = ZordTransformationCatalog.battleStartFormIdFor(
                    zId,
                    ZordTransformationCatalog.specFor(zId)?.defaultFormId,
                ) ?: "megazord"
                val effectiveOwnedZords = if (existingOwned != null && existingOwned.level < trialLevel) {
                    ownedZords.map { oz ->
                        if (oz.zordId == zId) oz.copy(level = max(oz.level, trialLevel), unlocked = true) else oz
                    }
                } else if (existingOwned == null) {
                    ownedZords + OwnedZord(
                        zordId = zId,
                        unlocked = true,
                        level = trialLevel.coerceAtLeast(12L),
                        stars = 2L,
                        selectedFormId = fallbackForm,
                    )
                } else {
                    ownedZords
                }
                buildActiveZordDeployment(
                    zordId = zId,
                    combinedZordId = combinedZordId,
                    ownedZords = effectiveOwnedZords,
                    squadIds = squadIds,
                )
            }
            return MultiZordDeploymentBundle(
                units = listOf(unit),
                primaryDef = def,
                primaryPassive = passive,
                teamBonus = teamBonus,
            )
        }

        val unitsWithDefs = cleanIds.mapIndexed { idx, zId ->
            val combo = ZordCombinationCatalog.getCombination(zId)
            val (rawUnit, unitDef, unitPassive) = if (combo != null &&
                (enforceStoryZords || ZordCombinationCatalog.isCombinationEligible(combo, ownedZords))
            ) {
                buildCombinedZordCombatUnit(
                    combo = combo,
                    ownedZords = ownedZords,
                    squadIds = squadIds,
                    gridSlot = idx,
                    isTrialStoryUnit = enforceStoryZords,
                )
            } else {
                val zDef = GameCatalog.getZord(zId) ?: GameCatalog.zords.first()
                val pas = ZordSynergyCatalog.evaluatePassive(zDef, squadIds)
                val existingOwned = ownedZords.find { it.zordId == zId }
                val rawDefaultForm = if (idx == 0 && !forcedFormId.isNullOrBlank()) {
                    forcedFormId
                } else {
                    existingOwned?.selectedFormId?.takeIf { it.isNotBlank() }
                        ?: ZordTransformationCatalog.specFor(zId)?.defaultFormId
                        ?: "megazord"
                }
                val defaultForm = ZordTransformationCatalog.battleStartFormIdFor(zId, rawDefaultForm) ?: rawDefaultForm
                val owned = if (enforceStoryZords) {
                    OwnedZord(
                        zordId = zId,
                        unlocked = true,
                        level = max(existingOwned?.level ?: 1L, trialLevel.coerceAtLeast(12L)),
                        stars = max(existingOwned?.stars ?: 1L, 2L),
                        selectedFormId = defaultForm,
                    )
                } else {
                    (existingOwned ?: OwnedZord(zordId = zId, unlocked = true)).copy(
                        unlocked = true,
                        level = max(existingOwned?.level ?: 1L, trialLevel.coerceAtLeast(12L)),
                        stars = max(existingOwned?.stars ?: 1L, 2L),
                        selectedFormId = defaultForm,
                    )
                }
                val built = buildZordUnit(zDef.id, owned, isAlly = true, passive = pas)
                    .copy(isTrialStoryUnit = enforceStoryZords, gridSlot = idx.coerceIn(0, 2))
                Triple(built, zDef, pas)
            }
            val boostedUnit = rawUnit.copy(
                atk = (rawUnit.atk * (1f + teamBonus.atkBonusPct)).roundToInt(),
                def = (rawUnit.def * (1f + teamBonus.defBonusPct)).roundToInt(),
                rangedAtk = (rawUnit.rangedAtk * (1f + teamBonus.atkBonusPct)).roundToInt(),
                rangedDef = (rawUnit.rangedDef * (1f + teamBonus.defBonusPct)).roundToInt(),
                specialAtk = (rawUnit.specialAtk * (1f + teamBonus.atkBonusPct)).roundToInt(),
                specialDef = (rawUnit.specialDef * (1f + teamBonus.defBonusPct)).roundToInt(),
                spd = rawUnit.spd + teamBonus.spdBonus,
                zordPassiveChargePerTurn = rawUnit.zordPassiveChargePerTurn + teamBonus.bonusChargePerTurn,
            )
            Triple(boostedUnit, unitDef, unitPassive)
        }
        val units = unitsWithDefs.map { it.first }
        val firstDef = unitsWithDefs.firstOrNull()?.second ?: GameCatalog.zords.first()
        val firstPassive = unitsWithDefs.firstOrNull()?.third
            ?: ZordSynergyCatalog.evaluatePassive(firstDef, squadIds)
        return MultiZordDeploymentBundle(
            units = units,
            primaryDef = firstDef,
            primaryPassive = firstPassive,
            teamBonus = teamBonus,
        )
    }

    private fun buildCombinedZordCombatUnit(
        combo: com.example.model.ZordCombinationDef,
        ownedZords: List<OwnedZord>,
        squadIds: List<String>,
        gridSlot: Int = 0,
        isTrialStoryUnit: Boolean = false,
    ): Triple<CombatUnit, ZordDef, ZordPassiveBonus> {
        val (syntheticDef, combinedStats) = ZordCombinationCatalog.buildCombinedStats(combo, ownedZords, squadIds)
        val combinedPassiveTotals = combo.requiredZordIds.map { reqId ->
            ZordMasteryCatalog.evaluatePassives(reqId, ownedZords.find { it.zordId == reqId })
        }
        val avgFinisherBonus = combinedPassiveTotals.map { it.finisherBonusPct }.average().toFloat()
        val extraCharge = combo.bonusChargePerTurn + combinedPassiveTotals.maxOfOrNull { it.chargePerTurn }.orZero()
        val seasonPilots = squadIds.filter { GameCatalog.getRanger(it)?.season == combo.season }
        val passive = ZordPassiveBonus(
            zordId = combo.id,
            title = "${combo.name} Combined Sync",
            summary = combo.subtitle,
            assignedPilotsActive = seasonPilots,
            seasonTeamCount = seasonPilots.size,
            isPilotBonusActive = true,
            isTeamBonusActive = seasonPilots.size >= 2,
            hpBonusPct = combo.combinedHpMultiplier - 1f,
            atkBonusPct = combo.combinedAtkMultiplier - 1f,
            defBonusPct = combo.combinedDefMultiplier - 1f,
            spdBonus = combo.bonusSpd,
            bonusChargePerTurn = extraCharge,
        )
        val combatProfile = ZordCombatReworkCatalog.profileFor(syntheticDef.id)
        val unit = CombatUnit(
            id = syntheticDef.id,
            name = syntheticDef.name,
            isAlly = true,
            isZord = true,
            isGiant = true,
            hp = combinedStats.hp,
            maxHp = combinedStats.hp,
            ep = 0, // Separate Zord Energy resets to 0 every battle
            maxEp = combatProfile.maxEnergy, // 120 for Combined Megazords
            atk = combinedStats.atk,
            def = combinedStats.def,
            spd = combinedStats.spd,
            accuracy = combinedStats.accuracy,
            rangedAtk = combinedStats.rangedAtk,
            rangedDef = combinedStats.rangedDef,
            specialAtk = combinedStats.specialAtk,
            specialDef = combinedStats.specialDef,
            primaryColor = syntheticDef.color,
            accentColor = syntheticDef.accentColor,
            season = syntheticDef.season,
            zordFinisherBonusPct = avgFinisherBonus,
            zordPassiveChargePerTurn = extraCharge,
            archetypeProfile = ArchetypeCatalog.profileForZord(syntheticDef.id),
            isMegazord = combatProfile.isMegazord,
            zordMoves = combatProfile.moves,
            allowedClassifications = combatProfile.availableClassifications,
            battleComponents = ZordComponentCatalog.freshBattleComponents(syntheticDef.id),
            gridSlot = gridSlot.coerceIn(0, 2),
            isTrialStoryUnit = isTrialStoryUnit,
            equippedAuraId = activeProfileSnapshot?.let {
                com.example.model.ProfileCatalog.effectiveAuraForZord(it, syntheticDef.id)
            }.orEmpty(),
        )
        return Triple(unit, syntheticDef, passive)
    }

    private fun buildActiveZordDeployment(
        zordId: String,
        combinedZordId: String,
        ownedZords: List<OwnedZord>,
        squadIds: List<String>,
    ): Triple<CombatUnit, ZordDef, ZordPassiveBonus> {
        val directCombo = ZordCombinationCatalog.getCombination(zordId)
        val legacyCombo = combinedZordId.takeIf { it.isNotBlank() }?.let { ZordCombinationCatalog.getCombination(it) }
        val combo = directCombo ?: legacyCombo
        if (combo != null && ZordCombinationCatalog.isCombinationEligible(combo, ownedZords)) {
            return buildCombinedZordCombatUnit(combo, ownedZords, squadIds, gridSlot = 0)
        }

        val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = zordId,
            activeSquadIds = squadIds,
            ownedZords = ownedZords,
        )
        val def = GameCatalog.getZord(safeZordId) ?: GameCatalog.zords.first()
        val owned = ownedZords.find { it.zordId == def.id }
        val cockpitPassive = ZordSynergyCatalog.evaluatePassive(def, squadIds)
        val unit = buildZordUnit(def.id, owned, isAlly = true, passive = cockpitPassive)
        return Triple(unit, def, cockpitPassive)
    }

    private fun Int?.orZero(): Int = this ?: 0

    private fun buildZordUnit(
        zordId: String,
        owned: OwnedZord?,
        isAlly: Boolean,
        passive: ZordPassiveBonus? = null,
    ): CombatUnit {
        val def = GameCatalog.getZord(zordId) ?: GameCatalog.zords.first()
        val isGalactabeast = ZordTransformationCatalog.isGalactabeast(def.id)
        val battleStartFormId = ZordTransformationCatalog.battleStartFormIdFor(def.id, owned?.selectedFormId)
        val effectiveOwned = when {
            !isGalactabeast -> owned
            owned != null -> owned.copy(
                selectedFormId = battleStartFormId ?: ZordTransformationCatalog.GALACTABEAST_FORM_ID,
            )
            else -> OwnedZord(
                zordId = def.id,
                unlocked = true,
                selectedFormId = battleStartFormId ?: ZordTransformationCatalog.GALACTABEAST_FORM_ID,
            )
        }
        val computed = ZordSynergyCatalog.computeStats(def, effectiveOwned, passive)
        val passiveTotals = ZordMasteryCatalog.evaluatePassives(def.id, effectiveOwned)
        val activeForm = ZordTransformationCatalog.activeFormFor(def.id, effectiveOwned)
        // Secret Black Tiger transformation when MMPR White is in team formation with Black Saba equipped
        // and White Tigerzord is deployed (shares stats & progression, unlocks Black Tiger sprites/moveset/VFX).
        val isBlackTiger = isAlly && com.example.model.SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
            zordId = def.id,
            squadIds = activeSquadIds,
            ownedRangers = activeOwnedRangers,
            profile = activeProfileSnapshot,
        )
        val resolvedFormId = if (isBlackTiger) {
            com.example.model.SpecialOpsWeaponCatalog.resolveBlackTigerFormId(activeForm?.formId)
        } else {
            activeForm?.formId.orEmpty()
        }
        val combatProfile = ZordCombatReworkCatalog.profileFor(def.id, resolvedFormId.ifBlank { activeForm?.formId })
        val initialFormMoves = ZordModeChangeCatalog.movesForActiveForm(def.id, resolvedFormId.ifBlank { activeForm?.formId })
            ?: combatProfile.moves
        val modeSpec = ZordModeChangeCatalog.specFor(def.id)
        val startsInAlternate = !isGalactabeast &&
            modeSpec != null &&
            (activeForm?.formId.equals(modeSpec.alternateFormId, ignoreCase = true) ||
                com.example.model.SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(resolvedFormId))
        val displayName = when {
            isBlackTiger -> if (com.example.model.SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(resolvedFormId)) {
                "Black Tigerzord (WARRIOR MODE)"
            } else {
                "Black Tigerzord (TIGER MODE)"
            }
            activeForm != null -> "${def.name} (${activeForm.shortLabel})"
            else -> def.name
        }
        val isCarrier = isAlly && CarrierZordCatalog.isCarrier(def.id)
        val carrierConfigs = if (isCarrier) {
            CarrierZordCatalog.loadAllConfigurations(activeProfileSnapshot?.carrierConfigurations.orEmpty())
        } else {
            emptyMap()
        }
        val carrierBonus = if (isCarrier) {
            CarrierZordCatalog.activeBonusFor(def.id, carrierConfigs, activeOwnedZords)
        } else {
            null
        }
        val carrierDeployableId = if (isCarrier) {
            CarrierZordCatalog.deployableZordFor(def.id, carrierConfigs, activeOwnedZords)
        } else {
            null
        }
        val blackTigerCarried = isCarrier && def.id == CarrierZordCatalog.TOR_ID &&
            com.example.model.SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = "zord_white_tiger_megazord",
                squadIds = activeSquadIds,
                ownedRangers = activeOwnedRangers,
                profile = activeProfileSnapshot,
            )
        val effectiveCarrierFormId = if (isCarrier && carrierBonus != null) {
            CarrierBattleEngine.resolveLoadedMaxCarrierFormId(def.id, blackTigerCarried)
        } else {
            resolvedFormId
        }
        val effectiveDisplayName = if (isCarrier && carrierBonus != null) {
            "${def.name} (MAX CARRIER)"
        } else {
            displayName
        }
        val baseUnit = CombatUnit(
            id = def.id,
            name = effectiveDisplayName,
            isAlly = isAlly,
            isZord = true,
            isGiant = true,
            hp = computed.hp,
            maxHp = computed.hp,
            ep = 0, // Separate Zord Energy resets cleanly to 0 between battles
            maxEp = combatProfile.maxEnergy, // 80 for Individual Zords / Base Carrier, 120 for Megazords / Battle Mode
            atk = computed.atk,
            def = computed.def,
            spd = computed.spd,
            accuracy = computed.accuracy,
            rangedAtk = computed.rangedAtk,
            rangedDef = computed.rangedDef,
            specialAtk = computed.specialAtk,
            specialDef = computed.specialDef,
            primaryColor = if (isBlackTiger) Color(0xFFDC143C) else def.color,
            accentColor = if (isBlackTiger) MorphinGold else def.accentColor,
            season = def.season,
            zordFinisherBonusPct = com.example.model.StatRebalanceRules.floorAdditivePct(passiveTotals.finisherBonusPct),
            zordPassiveChargePerTurn = com.example.model.StatRebalanceRules.floorAdditiveInt(passiveTotals.chargePerTurn),
            archetypeProfile = ArchetypeCatalog.profileForZord(def.id),
            isMegazord = combatProfile.isMegazord,
            zordMoves = initialFormMoves,
            allowedClassifications = initialFormMoves.map { it.classification }.toSet(),
            battleComponents = ZordComponentCatalog.freshBattleComponents(def.id),
            zordFormId = effectiveCarrierFormId,
            isModeChanged = startsInAlternate,
            isBlackTigerMegazord = isBlackTiger,
            equippedAuraId = if (isAlly) {
                activeProfileSnapshot?.let {
                    com.example.model.ProfileCatalog.effectiveAuraForZord(it, def.id)
                }.orEmpty()
            } else "",
            isCarrierZord = isCarrier,
            carrierDeploymentMeter = 0,
            carrierHasCompleteFormation = carrierBonus?.isCompleteFormation == true,
            carrierDeployableZordId = carrierDeployableId,
        )
        return if (carrierBonus != null) {
            CarrierBattleEngine.applyFormationBonusOnce(baseUnit, carrierBonus)
        } else {
            baseUnit
        }
    }

    private data class EnemyAttackVfxPresentation(
        val kind: VfxKind,
        val abilityName: String,
        val secondaryColor: Color,
        val codexKey: String,
    )

    private fun resolveEnemyAttackPresentation(
        enemy: CombatUnit,
        inZordPhase: Boolean,
        enemyZordMove: EnemyZordMoveDef?,
        turnNumber: Int,
    ): EnemyAttackVfxPresentation {
        val resolvedCodexKey = enemy.codexKey.ifBlank {
            CombatCodexCatalog.normalizeCodexKey(enemy.id, enemy.name)
        }
        val who = "${enemy.id.lowercase()} ${enemy.name.lowercase()} $resolvedCodexKey"

        val secondaryAccent = when {
            "zedd" in who -> Color(0xFFE2E8F0)
            "serpentera" in who || "goldar" in who -> MorphinGold
            "pirantis" in who || "mondo" in who || "cyclopsis" in who -> CyberCyan
            "saliguana" in who -> Color(0xFFFACC15)
            "scorpina" in who -> Color(0xFF2DD4BF)
            "snizzard" in who || "tyranno" in who || "zeltrax" in who || "mesogog" in who || "trakeena" in who -> DragonEmerald
            "gruumm" in who || "krybot" in who || "quantron" in who -> CyberCyan
            "archerina" in who || "morgana" in who || "astronema" in who || "slayer" in who -> Color(0xFFEC4899)
            "drakkon" in who -> Color(0xFF7C3AED)
            else -> enemy.accentColor
        }

        if (inZordPhase && enemyZordMove != null) {
            val moveLower = enemyZordMove.name.lowercase()
            val isSignatureBeam = enemyZordMove.classification == ZordMoveClassification.HEAVY ||
                enemyZordMove.inflictsStatus != null ||
                listOf("breath", "beam", "laser", "pulse", "wave", "overload", "roar").any { it in moveLower }
            return EnemyAttackVfxPresentation(
                kind = if (isSignatureBeam) VfxKind.ENEMY_ABILITY else VfxKind.ENEMY_STRIKE,
                abilityName = enemyZordMove.name,
                secondaryColor = secondaryAccent,
                codexKey = resolvedCodexKey,
            )
        }

        val namedSubPatterns: List<String>? = when {
            "ecliptor" in who -> listOf("Dark Sabre Sever", "Cyber Optic Beam")
            "darkonda" in who -> listOf("Venomous Ambush", "Treachery Blade")
            "astronema" in who -> listOf("Wrath Staff Decree", "Dark Specter Pulse")
            "quantron" in who -> listOf("Curved Blade Volley", "Electro-Blaster Bolt")
            "villamax" in who -> listOf("Villamax Vanguard March", "Honor Saber Cleave")
            "stingwinger" in who -> listOf("Stingwinger Barrage", "Stinger Dive")
            "koragg" in who -> listOf("Dark Magic Wolf Slash", "Shield of Darkness Pulse")
            "necrolai" in who || "morticon" in who || "styxoid" in who -> listOf("Underworld Dark Surge", "Shadow Wing Cleave")
            "camille" in who -> listOf("Camille Venom Strike", "Chameleon Lash")
            "rinshi" in who -> listOf("Rinshi Swarm Ambush", "Phantom Spear Thrust")
            "rito" in who -> listOf("Rito Bone Axe Cleave", "Orb of Doom Hex")
            "mesogog" in who -> listOf("Telepathic Mutagen Wave", "Bio-Claw Slash")
            else -> null
        }

        val pool = namedSubPatterns ?: CombatCodexCatalog.profileForKey(resolvedCodexKey).attackPatterns
            .ifEmpty { listOf("${enemy.name} Strike") }
        val idx = kotlin.math.abs(turnNumber + enemy.id.hashCode()) % pool.size
        val chosenMove = pool[idx]
        val moveLower = chosenMove.lowercase()
        val isAbility = listOf(
            "bolt", "beam", "optic", "siphon", "flute", "flame", "breath", "laser", "pulse",
            "decree", "hex", "ribbon", "synthesis", "eruption", "snipe", "roar", "venom",
            "rift", "singularity", "rupture", "overload", "wave", "matrix", "lockdown",
            "barrage", "sabotage", "growth", "gearquake", "whip", "buffet", "gravity",
        ).any { it in moveLower }

        return EnemyAttackVfxPresentation(
            kind = if (isAbility) VfxKind.ENEMY_ABILITY else VfxKind.ENEMY_STRIKE,
            abilityName = chosenMove,
            secondaryColor = secondaryAccent,
            codexKey = resolvedCodexKey,
        )
    }
}
