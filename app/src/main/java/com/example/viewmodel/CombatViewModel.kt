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
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.TurnQueueEntry
import com.example.combat.VfxKind
import com.example.combat.VictoryDifficultyTier
import com.example.combat.VictoryPresentationSpec
import com.example.model.Ability
import com.example.model.AbilityEffectType
import com.example.model.ArchetypeCatalog
import com.example.model.ArchetypeMatchupEngine
import com.example.model.AttackCategory
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.BossTransitionTrigger
import com.example.model.CampaignCatalog
import com.example.model.Clan
import com.example.model.ComboAttackDef
import com.example.model.GameCatalog
import com.example.model.GemTier
import com.example.model.GridUnitSlotInfo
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
import com.example.model.SupportAffixEngine
import com.example.model.SupportKind
import com.example.model.TacticalGridEngine
import com.example.model.TeamSynergyEngine
import com.example.model.ZordAttackType
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComputedStats
import com.example.model.ZordDef
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordPassiveBonus
import com.example.model.ZordSynergyCatalog
import com.example.ui.theme.CyberCyan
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
    private var activeOwnedZord: OwnedZord? = null
    private var activeOwnedZords: List<OwnedZord> = emptyList()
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
    private var activeTowerFirstClearEligible = false
    private var battleInstanceCounter = 1L
    private var currentBattleInstanceId: String = "battle_0"

    private fun resetBattleTelemetry() {
        battleUnitedAttacksUsed = 0
        battleSpecialAttacksUsed = 0
        battleStatusAppliedCount = 0
        battleSupportMovesUsed = 0
        currentBattleInstanceId = "battle_${System.currentTimeMillis()}_${++battleInstanceCounter}"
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
                .filter { it.index > state.activeAllyIndex }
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
     * Convenience overload calculating damage directly from [CombatUnit] instances, their active statuses,
     * and the universal archetype matchup modifiers (applied identically to player, enemy, and boss attacks).
     */
    fun calculateDamage(
        attacker: CombatUnit,
        target: CombatUnit,
        skillMultiplier: Float = 1.0f,
        isCrit: Boolean = false,
        critMultiplier: Float = 1.45f,
        defenseMitigationFactor: Float = 0.42f,
        minimumDamage: Int = 35,
        useArchetypeMatchup: Boolean = true,
    ): Int {
        val hasArmorBreak = target.statuses.any { it.type == StatusEffectType.ARMOR_BREAK }
        val hasShield = target.statuses.any { it.type == StatusEffectType.SHIELD }
        val hasAtkUp = attacker.statuses.any { it.type == StatusEffectType.ATK_UP }
        val hasWeaken = attacker.statuses.any { it.type == StatusEffectType.WEAKEN }
        val hasDefUp = target.statuses.any { it.type == StatusEffectType.DEF_UP }

        val atkStatusScale = (if (hasAtkUp) 1.25f else 1.0f) * (if (hasWeaken) 0.75f else 1.0f)
        val effectiveAtk = (attacker.atk * atkStatusScale).roundToInt().coerceAtLeast(1)
        val defStatusScale = (if (hasDefUp) 1.25f else 1.0f) * (1f - attacker.armorPiercePct).coerceIn(0.45f, 1.0f)
        val effectiveTargetDef = (target.def * defStatusScale).roundToInt().coerceAtLeast(0)
        val boostedMultiplier = skillMultiplier * (1f + attacker.bonusDamagePct)

        val baseDmg = calculateDamage(
            attackerAtk = effectiveAtk,
            targetDef = effectiveTargetDef,
            skillMultiplier = boostedMultiplier,
            isCrit = isCrit,
            critMultiplier = critMultiplier,
            defenseMitigationFactor = defenseMitigationFactor,
            targetHasArmorBreak = hasArmorBreak,
            targetHasShield = hasShield,
            minimumDamage = minimumDamage,
        )
        if (!useArchetypeMatchup) return baseDmg
        val matchup = evaluateUnitMatchup(attacker, target)
        return max(1, (baseDmg * matchup.combinedDamageMultiplier).roundToInt())
    }

    private fun rollAttackHit(attacker: CombatUnit, target: CombatUnit, matchup: MatchupResolution): Boolean {
        val baseAccuracy = 92
        val effectiveAccuracy = (
            baseAccuracy +
                matchup.accuracyDeltaPct +
                attacker.accuracyBuffPct -
                target.evasionBuffPct
            ).coerceIn(75, 100)
        return (0..99).random() < effectiveAccuracy
    }

    private fun rollStatusInflict(matchup: MatchupResolution, baseChancePct: Int = 88): Boolean {
        val effective = (baseChancePct + matchup.statusChanceDeltaPct).coerceIn(40, 100)
        return (0..99).random() < effective
    }

    private fun applyDamageWithBarrier(unit: CombatUnit, incomingDmg: Int): CombatUnit {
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
    ) {
        activeBattleConfig = BattleLaunchConfig.Mission(mission)
        activeZordId = profile.activeZordId
        activeCombinedZordId = profile.activeCombinedZordId
        activeOwnedZords = ownedZords
        activeOwnedZord = ownedZords.find { it.zordId == profile.activeZordId }
        rangerPhaseSurviving = null
        rangerPhaseTotal = null
        rangerPhaseAvgHp = null
        activeTowerFirstClearEligible = false
        resetBattleTelemetry()
        _completionEvent.value = null

        val cleanSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
            .ifEmpty { listOf("mmpr_red") }
        activeSquadIds = cleanSquadIds
        activeEquippedSuits = profile.equippedSuits
        val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
        val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
        val squadRangers = cleanSquadIds
            .map { id ->
                val owned = ownedRangers.find { it.rangerId == id }
                buildRangerUnit(
                    rangerId = id,
                    owned = owned,
                    isAlly = true,
                    gridSlot = formationMap[id] ?: 0,
                    synergy = synergy,
                    suitFormId = profile.equippedSuits[id],
                )
            }

        val (activeZord, deployedZordDef, zordPassive) = buildActiveZordDeployment(
            zordId = profile.activeZordId,
            combinedZordId = profile.activeCombinedZordId,
            ownedZords = ownedZords,
            squadIds = cleanSquadIds,
        )
        activeDeployedZordDef = deployedZordDef

        val activeCombo = synergy.primaryCombo

        if (mission.isZordMission && mission.giantBoss != null) {
            val boss = mission.giantBoss
            val zordLog = if (zordPassive.isAnyActive) {
                "ZORD DEPLOYED! ${activeZord.name} (${zordPassive.title}) engages ${boss.name}!"
            } else {
                "ZORD DEPLOYED! ${activeZord.name} engages ${boss.name}!"
            }
            _battleState.value = BattleState(
                mode = BattleMode.MISSION,
                title = mission.title,
                inZordPhase = true,
                allies = listOf(activeZord),
                enemies = listOf(
                    CombatUnit(
                        id = boss.id,
                        name = boss.name,
                        isAlly = false,
                        isZord = false,
                        isGiant = true,
                        hp = boss.hp,
                        maxHp = boss.hp,
                        ep = 0,
                        maxEp = 100,
                        atk = boss.atk,
                        def = boss.def,
                        spd = boss.spd,
                        primaryColor = boss.color,
                        accentColor = MorphinGold,
                        enemyTier = boss.tier,
                        gridSlot = 1,
                        archetypeProfile = ArchetypeCatalog.profileForEnemy(boss.id, boss.name, boss.tier),
                    ),
                ),
                activeCombo = activeCombo,
                activePassives = synergy.activePassives,
                zordPassive = zordPassive,
                activeZordId = deployedZordDef.id,
                enemyZordId = boss.id,
                participatingSquadIds = cleanSquadIds,
                combatLog = listOf(zordLog),
            )
        } else {
            val cappedEnemies = mission.enemies.take(TacticalGridEngine.TOTAL_SLOTS)
            val enemySlots = TacticalGridEngine.assignEnemySlots(cappedEnemies.size)
            val enemyUnits = cappedEnemies.mapIndexed { idx, e ->
                CombatUnit(
                    id = e.id,
                    name = e.name,
                    isAlly = false,
                    isZord = false,
                    isGiant = false,
                    hp = e.hp,
                    maxHp = e.hp,
                    ep = 0,
                    maxEp = 100,
                    atk = e.atk,
                    def = e.def,
                    spd = e.spd,
                    primaryColor = e.color,
                    accentColor = Color.White,
                    enemyTier = e.tier,
                    gridSlot = enemySlots.getOrElse(idx) { idx },
                    archetypeProfile = ArchetypeCatalog.profileForEnemy(e.id, e.name, e.tier),
                )
            }
            val passiveNote = if (synergy.activePassives.isNotEmpty()) {
                " • ${synergy.activePassives.size} Team Passive${if (synergy.activePassives.size > 1) "s" else ""} Active!"
            } else ""
            _battleState.value = BattleState(
                mode = BattleMode.MISSION,
                title = mission.title,
                inZordPhase = false,
                allies = squadRangers,
                enemies = enemyUnits,
                activeCombo = activeCombo,
                activePassives = synergy.activePassives,
                zordPassive = zordPassive,
                activeZordId = profile.activeZordId,
                enemyZordId = mission.giantBoss?.id,
                participatingSquadIds = cleanSquadIds,
                equippedZordCosmeticId = profile.equippedZordCosmeticId,
                equippedAbilityVfxId = profile.equippedAbilityVfxId,
                combatLog = listOf("IT'S MORPHIN TIME! ${squadRangers.size}v${enemyUnits.size} Tactical Grid engaged$passiveNote"),
            )
        }
    }

    fun startBattleTowerFloor(
        cfg: BattleLaunchConfig.BattleTower,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ) {
        activeBattleConfig = cfg
        activeZordId = profile.activeZordId
        activeCombinedZordId = profile.activeCombinedZordId
        activeOwnedZords = ownedZords
        activeOwnedZord = ownedZords.find { it.zordId == profile.activeZordId }
        rangerPhaseSurviving = null
        rangerPhaseTotal = null
        rangerPhaseAvgHp = null
        activeTowerFirstClearEligible = BattleTowerCatalog.milestoneFor(cfg.towerId, cfg.floor)
            ?.milestoneKey
            ?.let { it !in profile.claimedTowerMilestones } == true
        resetBattleTelemetry()
        _completionEvent.value = null

        val cleanSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
            .ifEmpty { listOf("mmpr_red") }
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
            )
        }
        val (_, _, zordPassive) = buildActiveZordDeployment(
            zordId = profile.activeZordId,
            combinedZordId = profile.activeCombinedZordId,
            ownedZords = ownedZords,
            squadIds = cleanSquadIds,
        )
        val cappedEnemies = cfg.mission.enemies.take(TacticalGridEngine.TOTAL_SLOTS)
        val enemySlots = TacticalGridEngine.assignEnemySlots(cappedEnemies.size)
        val enemyUnits = cappedEnemies.mapIndexed { idx, e ->
            CombatUnit(
                id = e.id,
                name = e.name,
                isAlly = false,
                isZord = false,
                isGiant = false,
                hp = e.hp,
                maxHp = e.hp,
                ep = 0,
                maxEp = 100,
                atk = e.atk,
                def = e.def,
                spd = e.spd,
                primaryColor = e.color,
                accentColor = Color.White,
                enemyTier = e.tier,
                gridSlot = enemySlots.getOrElse(idx) { idx },
                archetypeProfile = ArchetypeCatalog.profileForEnemy(e.id, e.name, e.tier),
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
            activePassives = synergy.activePassives,
            zordPassive = zordPassive,
            activeZordId = profile.activeZordId,
            participatingSquadIds = cleanSquadIds,
            activeModifierIds = cfg.activeModifierIds,
            towerId = cfg.towerId,
            towerFloor = cfg.floor,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            combatLog = listOf("BATTLE TOWER FLOOR ${cfg.floor}!${modNote}$hiddenWarning"),
        )
    }

    fun startPvpBattle(
        opponent: PvpProfile,
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
    ) {
        activeBattleConfig = BattleLaunchConfig.Pvp(opponent)
        activeZordId = profile.activeZordId
        activeOwnedZord = null
        activeTowerFirstClearEligible = false
        resetBattleTelemetry()
        _completionEvent.value = null

        val cleanSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
            .ifEmpty { listOf("mmpr_red") }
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
                )
            }

        val scale = (opponent.level.toInt().coerceAtLeast(1) - 1) * 0.08f + 1f
        val rivalIds = opponent.squadIds.ifEmpty { listOf("mmpr_red", "spd_shadow") }.take(TacticalGridEngine.TOTAL_SLOTS)
        val enemySlots = TacticalGridEngine.assignEnemySlots(rivalIds.size)
        val enemies = rivalIds.mapIndexed { idx, rid ->
            val def = GameCatalog.getRanger(rid) ?: GameCatalog.rangers.first()
            val hp = (def.baseHp * scale).roundToInt()
            CombatUnit(
                id = "pvp_${def.id}_${opponent.userId.take(4)}_$idx",
                name = "${def.name} (Rival)",
                isAlly = false,
                isZord = false,
                isGiant = false,
                hp = hp,
                maxHp = hp,
                ep = 30,
                maxEp = 100,
                atk = (def.baseAtk * scale).roundToInt(),
                def = (def.baseDef * scale).roundToInt(),
                spd = def.baseSpd,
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
            activePassives = synergy.activePassives,
            activeZordId = profile.activeZordId,
            enemyZordId = opponent.activeZordId,
            participatingSquadIds = cleanSquadIds,
            combatLog = listOf("ARENA DUEL! ${opponent.callsign} (${opponent.pvpRating} MMR) challenges your squad!"),
        )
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
        activeZordId = profile.activeZordId
        activeCombinedZordId = profile.activeCombinedZordId
        activeOwnedZords = ownedZords
        activeOwnedZord = ownedZords.find { it.zordId == profile.activeZordId }
        activeSquadIds = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        activeEquippedSuits = profile.equippedSuits
        activeTowerFirstClearEligible = false
        resetBattleTelemetry()
        _completionEvent.value = null

        val (activeZord, deployedZordDef, zordPassive) = buildActiveZordDeployment(
            zordId = profile.activeZordId,
            combinedZordId = profile.activeCombinedZordId,
            ownedZords = ownedZords,
            squadIds = activeSquadIds,
        )
        activeDeployedZordDef = deployedZordDef
        val bossHp = clan.raidBossHp.toInt().coerceAtLeast(100)
        val bossAtk = 180 + (clan.raidBossLevel.toInt() - 1) * 28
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
                    atk = bossAtk,
                    def = 85,
                    spd = 92,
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
            combatLog = listOf("CLAN ZORD RAID! Pilot ${activeZord.name} for 8 tactical turns!"),
        )
        return true
    }

    fun dismissBossPhaseAlert() {
        val current = _battleState.value ?: return
        if (current.bossPhaseAlert != null) {
            _battleState.value = current.copy(bossPhaseAlert = null)
        }
    }

    fun selectEnemyTarget(index: Int) {
        val current = _battleState.value ?: return
        if (index in current.enemies.indices && current.enemies[index].isAlive) {
            _battleState.value = current.copy(selectedTargetIndex = index)
        }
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

    fun toggleAutoBattle() {
        val current = _battleState.value ?: return
        _battleState.value = current.copy(autoBattle = !current.autoBattle)
    }

    fun exitBattle() {
        _battleState.value = null
        activeBattleConfig = null
        activeOwnedZord = null
        activeOwnedZords = emptyList()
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
            val zordName = state.allies.firstOrNull()?.name ?: "Megazord"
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

        val moveRank = attacker.moveRanks[moveIndex] ?: 1
        val effectiveMultiplier = move.multiplier * MoveProgressionCatalog.rankMultiplier(moveRank)
        val mappedCategory = when {
            moveIndex == 0 -> AttackCategory.PHYSICAL
            moveIndex >= 3 -> AttackCategory.SPECIAL
            else -> AttackCategory.MELEE
        }
        if (move.isSupport) {
            battleSupportMovesUsed += 1
        }
        if (moveIndex >= 3 && move.epCost >= 30) {
            battleSpecialAttacksUsed += 1
        }

        viewModelScope.launch {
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
                        val bonus = SupportAffixEngine.evaluateSupportBonus(
                            move = move,
                            moveRank = moveRank,
                            casterSeason = def.season,
                            targetSeason = ally.season,
                        )
                        if (bonus.isTeamAligned && bonus.triggeredAffixes.isNotEmpty()) {
                            alignedTriggerCount += 1
                        }
                        val healPct = (move.healTeamPercent * bonus.totalPotencyMultiplier) + bonus.extraHealPct
                        val healAmt = (ally.maxHp * healPct).roundToInt().coerceAtLeast(0)
                        totalHealed += healAmt
                        val nextStatuses = ally.statuses.toMutableList()
                        val duration = (move.statusDuration + bonus.extraDurationTurns).coerceAtLeast(1)
                        if (move.statusEffect != null) {
                            nextStatuses.removeAll { it.type == move.statusEffect }
                            nextStatuses.add(ActiveStatus(move.statusEffect, duration))
                            battleStatusAppliedCount += 1
                        }
                        if (bonus.extraShield) {
                            nextStatuses.removeAll { it.type == StatusEffectType.SHIELD }
                            nextStatuses.add(ActiveStatus(StatusEffectType.SHIELD, 2))
                            battleStatusAppliedCount += 1
                        }
                        val epDelta = bonus.extraEpGain + archLayer.bonusEpTransfer.coerceAtLeast(0)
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
                    allies[state.activeAllyIndex] = updatedCaster.copy(
                        ep = (updatedCaster.ep - move.epCost + move.epGain).coerceIn(0, updatedCaster.maxEp),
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
                        ),
                    )
                    delay(920L)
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

                    targets.forEach { eIdx ->
                        val e = enemies[eIdx]
                        val enemySeason = e.season ?: SupportAffixEngine.inferEnemySeason(e.id, e.name)
                        val bonus = SupportAffixEngine.evaluateSupportBonus(
                            move = move,
                            moveRank = moveRank,
                            casterSeason = def.season,
                            targetSeason = enemySeason,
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
                            skillMultiplier = move.multiplier * bonus.totalPotencyMultiplier,
                            isCrit = false,
                            defenseMitigationFactor = 0.35f,
                            minimumDamage = 30,
                        )
                        dmgMap[e.id] = disruptDmg
                        perHitMap[e.id] = listOf(disruptDmg)
                        val nextStatuses = e.statuses.filterNot { it.type == StatusEffectType.SLEEP }.toMutableList()
                        val duration = (move.statusDuration + bonus.extraDurationTurns).coerceAtLeast(1)
                        if (move.statusEffect != null) {
                            nextStatuses.removeAll { it.type == move.statusEffect }
                            nextStatuses.add(ActiveStatus(move.statusEffect, duration))
                            battleStatusAppliedCount += 1
                        }
                        if (archLayer.bonusArmorBreak) {
                            nextStatuses.removeAll { it.type == StatusEffectType.ARMOR_BREAK }
                            nextStatuses.add(ActiveStatus(StatusEffectType.ARMOR_BREAK, 2))
                            battleStatusAppliedCount += 1
                        }
                        val epDrain = (-archLayer.bonusEpTransfer).coerceAtLeast(0)
                        enemies[eIdx] = applyDamageWithBarrier(e, disruptDmg).copy(
                            ep = max(0, e.ep - epDrain),
                            statuses = nextStatuses,
                            accuracyBuffPct = (e.accuracyBuffPct + archLayer.accuracyDeltaPct).coerceIn(-20, 25),
                            evasionBuffPct = (e.evasionBuffPct + archLayer.evasionDeltaPct).coerceIn(-20, 25),
                        )
                    }
                    allies[state.activeAllyIndex] = attacker.copy(
                        ep = (attacker.ep - move.epCost + move.epGain + bonusCasterEp).coerceIn(0, attacker.maxEp),
                    )
                    val affixTag = if (alignedHits > 0) " • ${def.season.badgeCode} Counter-Affix x$alignedHits!" else ""
                    _battleState.value = state.copy(
                        allies = allies,
                        enemies = enemies,
                        selectedMoveIndex = moveIndex,
                        comboGauge = min(100, state.comboGauge + 28),
                        zordGauge = min(100, state.zordGauge + 24),
                        isAnimating = true,
                        lastAttackCategory = AttackCategory.SPECIAL,
                        lastMatchup = lastMatchup,
                        combatLog = listOf("SUPPORT DEBUFF! ${attacker.name} cast ${move.name}$rankNote (${dmgMap.values.sum()} DMG) • ${archLayer.badgeTitle}$affixTag") + state.combatLog,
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
                        ),
                    )
                    delay(920L)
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

            targets.forEach { eIdx ->
                val e = enemies[eIdx]
                val matchup = evaluateUnitMatchup(attacker, e)
                if (primaryMatchup == null) primaryMatchup = matchup
                val didHit = rollAttackHit(attacker, e, matchup)
                if (!didHit) {
                    evadedIds += e.id
                    dmgMap[e.id] = 0
                    perHitMap[e.id] = listOf(0)
                    return@forEach
                }
                val critChance = (22 + attacker.critBonusPct + attacker.critTempBonusPct + matchup.critChanceDeltaPct).coerceIn(5, 75)
                val isCrit = (0..99).random() < critChance
                if (isCrit) critHit = true
                val totalTargetDmg = calculateDamage(
                    attacker = attacker,
                    target = e,
                    skillMultiplier = effectiveMultiplier,
                    isCrit = isCrit,
                    critMultiplier = 1.45f,
                    defenseMitigationFactor = 0.42f,
                    minimumDamage = 35,
                )
                val hits = TacticalGridEngine.splitMultiHitDamage(totalTargetDmg, move.hitCount)
                val resolvedDmg = hits.sum()
                dmgMap[e.id] = resolvedDmg
                perHitMap[e.id] = hits

                // Damage wakes sleeping targets before applying any fresh status from this move
                val newStatuses = e.statuses.filterNot { it.type == StatusEffectType.SLEEP }.toMutableList()
                if (move.statusEffect != null && move.statusEffect != StatusEffectType.SHIELD) {
                    if (rollStatusInflict(matchup)) {
                        newStatuses.removeAll { it.type == move.statusEffect }
                        newStatuses.add(ActiveStatus(move.statusEffect, move.statusDuration))
                        battleStatusAppliedCount += 1
                    }
                }
                enemies[eIdx] = applyDamageWithBarrier(e, resolvedDmg).copy(
                    statuses = newStatuses,
                )
            }

            val totalDmg = dmgMap.values.sum()
            val lifestealHeal = if (attacker.lifestealPct > 0f && totalDmg > 0) {
                (totalDmg * attacker.lifestealPct).roundToInt()
            } else 0
            val updatedEp = (attacker.ep - move.epCost + move.epGain).coerceIn(0, attacker.maxEp)
            val attackerStatuses = attacker.statuses.toMutableList()
            if (move.statusEffect == StatusEffectType.SHIELD) {
                attackerStatuses.removeAll { it.type == StatusEffectType.SHIELD }
                attackerStatuses.add(ActiveStatus(StatusEffectType.SHIELD, move.statusDuration))
            }
            allies[state.activeAllyIndex] = attacker.copy(
                hp = min(attacker.maxHp, attacker.hp + lifestealHeal),
                ep = updatedEp,
                statuses = attackerStatuses,
            )

            if (move.healTeamPercent > 0f) {
                allies.indices.forEach { aIdx ->
                    val a = allies[aIdx]
                    if (a.isAlive) {
                        val heal = (a.maxHp * move.healTeamPercent).roundToInt()
                        allies[aIdx] = a.copy(hp = min(a.maxHp, a.hp + heal))
                    }
                }
            }

            val vfxKind = when {
                moveIndex >= 3 -> VfxKind.SPECIAL
                move.style == MoveStyle.MELEE -> VfxKind.MELEE
                else -> VfxKind.PHYSICAL
            }
            val newCombo = min(
                100,
                state.comboGauge + when (moveIndex) {
                    0 -> 20
                    1 -> 25
                    2 -> 30
                    else -> 40
                },
            )
            val newZord = min(100, state.zordGauge + 22)
            val animRes = when {
                moveIndex >= 3 -> "vfx_${def.id}_special_burst"
                move.style == MoveStyle.MELEE -> "vfx_${def.id}_melee_slash"
                else -> "vfx_${def.id}_physical_strike"
            }
            val effectType = when (move.statusEffect) {
                StatusEffectType.BURN -> AbilityEffectType.BURN
                StatusEffectType.STUN -> AbilityEffectType.STUN
                StatusEffectType.ARMOR_BREAK, StatusEffectType.WEAKEN -> AbilityEffectType.ARMOR_BREAK
                StatusEffectType.SHIELD, StatusEffectType.ATK_UP, StatusEffectType.DEF_UP -> AbilityEffectType.SHIELD
                StatusEffectType.SLEEP -> AbilityEffectType.SLEEP
                StatusEffectType.POISON -> AbilityEffectType.POISON
                null -> if (move.healTeamPercent > 0f) AbilityEffectType.HEAL else AbilityEffectType.DAMAGE
            }
            val hitNote = if (move.hitCount > 1) " (${move.hitCount}x HIT)" else ""
            val rankNote = if (moveRank > 1) " [R$moveRank]" else ""
            val matchupTag = primaryMatchup?.takeIf { it.verdict != MatchupVerdict.NEUTRAL }?.let {
                " [${it.verdict.compactSymbol} ${it.verdict.badgeText}]"
            }.orEmpty()
            val logMessage = if (evadedIds.size == targets.size) {
                "${attacker.name}'s ${move.name}$rankNote was EVADED!$matchupTag"
            } else {
                "${attacker.name} used ${move.name}$rankNote$hitNote for $totalDmg DMG!$matchupTag"
            }

            _battleState.value = state.copy(
                allies = allies,
                enemies = enemies,
                selectedMoveIndex = moveIndex,
                comboGauge = newCombo,
                zordGauge = newZord,
                isAnimating = true,
                lastAttackCategory = mappedCategory,
                lastMatchup = primaryMatchup,
                combatLog = listOf(logMessage) + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = vfxKind,
                    attackerId = attacker.id,
                    targetIds = targets.map { enemies[it].id },
                    primaryColor = attacker.primaryColor,
                    secondaryColor = attacker.accentColor,
                    bannerTitle = if (moveIndex >= 3 || move.hitCount >= 3) "${attacker.name}: ${move.name}!" else null,
                    animationResourceName = animRes,
                    abilityName = move.name,
                    abilityEffectType = effectType,
                    damageNumbers = dmgMap,
                    hitCount = move.hitCount,
                    perHitDamages = perHitMap,
                    isCrit = critHit,
                    archetype = attacker.archetypeProfile.primary,
                    evadedTargetIds = evadedIds,
                ),
            )
            delay(if (moveIndex >= 3) 1100L else if (move.hitCount > 1) 900L else 760L)
            advanceAfterPlayerAction()
        }
    }

    fun performRangerAttack(category: AttackCategory) {
        val state = _battleState.value ?: return
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        val moves = attacker.moves.ifEmpty { GameCatalog.getRanger(attacker.id)?.moves.orEmpty() }
        val targetSlot = when (category) {
            AttackCategory.PHYSICAL -> 0
            AttackCategory.MELEE -> 1
            AttackCategory.SPECIAL -> {
                val slot3 = moves.getOrNull(3)
                val slot2 = moves.getOrNull(2)
                when {
                    slot3 != null && attacker.unlockedStars >= slot3.unlockStars && attacker.ep >= slot3.epCost -> 3
                    slot2 != null && attacker.unlockedStars >= slot2.unlockStars && attacker.ep >= slot2.epCost -> 2
                    else -> 1
                }
            }
        }
        performRangerMove(targetSlot)
    }

    fun unleashComboAttack() {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.comboGauge < 100 || state.inZordPhase) return
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return
        val alivePartyIds = state.allies.filter { it.isAlive && !it.isZord }.map { it.id }
        val combo = if (isComboAttackValid(state.activeCombo, alivePartyIds)) {
            state.activeCombo
        } else {
            checkValidComboAttacks(alivePartyIds).firstOrNull() ?: GameCatalog.fallbackCombo
        }
        battleUnitedAttacksUsed += 1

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

            val avgAtk = allies.filter { it.isAlive }.map { it.atk }.average().toInt().coerceAtLeast(attacker.atk)
            val dmgMap = mutableMapOf<String, Int>()
            val perHitMap = mutableMapOf<String, List<Int>>()
            targets.forEach { eIdx ->
                val e = enemies[eIdx]
                val dmg = calculateDamage(
                    attackerAtk = avgAtk,
                    targetDef = e.def,
                    skillMultiplier = combo.multiplier,
                    isCrit = false,
                    defenseMitigationFactor = 0.30f,
                    targetHasArmorBreak = e.statuses.any { it.type == StatusEffectType.ARMOR_BREAK },
                    targetHasShield = e.statuses.any { it.type == StatusEffectType.SHIELD },
                    minimumDamage = 120,
                )
                val hits = TacticalGridEngine.splitMultiHitDamage(dmg, combo.hitCount)
                val resolvedDmg = hits.sum()
                dmgMap[e.id] = resolvedDmg
                perHitMap[e.id] = hits

                val newStatuses = e.statuses.filterNot { it.type == StatusEffectType.SLEEP }.toMutableList()
                if (combo.statusEffect != null) {
                    newStatuses.removeAll { it.type == combo.statusEffect }
                    newStatuses.add(ActiveStatus(combo.statusEffect, combo.statusDuration))
                }
                enemies[eIdx] = e.copy(hp = max(0, e.hp - resolvedDmg), statuses = newStatuses)
            }

            if (combo.healTeamPercent > 0f || combo.grantShield) {
                allies.indices.forEach { aIdx ->
                    val a = allies[aIdx]
                    if (a.isAlive) {
                        val healed = if (combo.healTeamPercent > 0f) min(a.maxHp, a.hp + (a.maxHp * combo.healTeamPercent).roundToInt()) else a.hp
                        val statuses = if (combo.grantShield) a.statuses + ActiveStatus(StatusEffectType.SHIELD, 2) else a.statuses
                        allies[aIdx] = a.copy(hp = healed, statuses = statuses)
                    }
                }
            }

            val comboAbility = GameCatalog.toAbility(combo)
            val hitNote = if (combo.hitCount > 1) " (${combo.hitCount}x HIT)" else ""
            _battleState.value = state.copy(
                allies = allies,
                enemies = enemies,
                comboGauge = 0,
                activeCombo = combo,
                isAnimating = true,
                combatLog = listOf("COMBO UNLEASHED! ${combo.name}$hitNote dealt ${dmgMap.values.sum()} DMG!") + state.combatLog,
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
            delay(1420L)
            advanceAfterPlayerAction()
        }
    }

    fun callPvpZordStrike() {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.zordGauge < 100 || state.mode != BattleMode.PVP) return
        val zordDef = GameCatalog.getZord(state.activeZordId) ?: GameCatalog.zords.first()
        val attacker = state.allies.getOrNull(state.activeAllyIndex) ?: return

        viewModelScope.launch {
            val enemies = state.enemies.toMutableList()
            val dmgMap = mutableMapOf<String, Int>()
            val aliveTargets = enemies.indices.filter { enemies[it].isAlive }
            aliveTargets.forEach { eIdx ->
                val e = enemies[eIdx]
                val dmg = calculateDamage(
                    attackerAtk = zordDef.baseAtk,
                    targetDef = e.def,
                    skillMultiplier = 0.9f,
                    isCrit = false,
                    defenseMitigationFactor = 0.25f,
                    targetHasArmorBreak = e.statuses.any { it.type == StatusEffectType.ARMOR_BREAK },
                    targetHasShield = e.statuses.any { it.type == StatusEffectType.SHIELD },
                    minimumDamage = 140,
                )
                dmgMap[e.id] = dmg
                enemies[eIdx] = e.copy(
                    hp = max(0, e.hp - dmg),
                    statuses = e.statuses + ActiveStatus(StatusEffectType.BURN, 2),
                )
            }

            _battleState.value = state.copy(
                enemies = enemies,
                zordGauge = 0,
                isAnimating = true,
                combatLog = listOf("${zordDef.name} fired ${zordDef.beamCannon.name} across the Arena!") + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.ZORD_BEAM,
                    attackerId = attacker.id,
                    targetIds = aliveTargets.map { enemies[it].id },
                    primaryColor = zordDef.color,
                    secondaryColor = zordDef.accentColor,
                    bannerTitle = "ZORD SUPPORT: ${zordDef.name}!",
                    damageNumbers = dmgMap,
                    isCrit = true,
                ),
            )
            delay(1050L)
            advanceAfterPlayerAction()
        }
    }

    fun performZordAttack(attackType: ZordAttackType) {
        val state = _battleState.value ?: return
        if (!state.isPlayerTurn || state.isAnimating || state.result != null || !state.inZordPhase) return
        val zordUnit = state.allies.firstOrNull() ?: return
        val zordDef = activeDeployedZordDef ?: GameCatalog.getZord(zordUnit.id) ?: GameCatalog.zords.first()
        val skill = when (attackType) {
            ZordAttackType.PHYSICAL_STRIKE -> zordDef.physicalStrike
            ZordAttackType.BEAM_CANNON -> zordDef.beamCannon
            ZordAttackType.MEGAZORD_FINISHER -> zordDef.finisher
        }
        if (zordUnit.ep < skill.chargeCost) return

        viewModelScope.launch {
            val enemies = state.enemies.toMutableList()
            val targetIdx = resolveTargetIndex(enemies, state.selectedTargetIndex)
            val boss = enemies[targetIdx]

            val matchup = evaluateUnitMatchup(zordUnit, boss)
            val critChance = (25 + matchup.critChanceDeltaPct).coerceIn(10, 75)
            val isCrit = attackType == ZordAttackType.MEGAZORD_FINISHER || (0..99).random() < critChance
            val effectiveDef = if (skill.breaksGuard) (boss.def * 0.55f).roundToInt() else boss.def
            val finisherBoost = if (attackType == ZordAttackType.MEGAZORD_FINISHER) (1f + zordUnit.zordFinisherBonusPct) else 1f
            val baseDmg = calculateDamage(
                attackerAtk = zordUnit.atk,
                targetDef = effectiveDef,
                skillMultiplier = skill.multiplier * finisherBoost,
                isCrit = isCrit,
                critMultiplier = 1.35f,
                defenseMitigationFactor = 0.35f,
                targetHasArmorBreak = false,
                targetHasShield = boss.statuses.any { it.type == StatusEffectType.SHIELD },
                minimumDamage = 90,
            )
            val finalDmg = max(1, (baseDmg * matchup.combinedDamageMultiplier).roundToInt())

            val newStatuses = boss.statuses.toMutableList()
            if (skill.inflictsBurn && rollStatusInflict(matchup)) {
                newStatuses.removeAll { it.type == StatusEffectType.BURN }
                newStatuses.add(ActiveStatus(StatusEffectType.BURN, 2))
            }
            if (skill.breaksGuard && rollStatusInflict(matchup)) {
                newStatuses.removeAll { it.type == StatusEffectType.ARMOR_BREAK }
                newStatuses.add(ActiveStatus(StatusEffectType.ARMOR_BREAK, 2))
            }

            enemies[targetIdx] = applyDamageWithBarrier(boss, finalDmg).copy(statuses = newStatuses)
            val passiveCharge = (state.zordPassive?.bonusChargePerTurn ?: 0) + zordUnit.zordPassiveChargePerTurn
            val nextCharge = (zordUnit.ep - skill.chargeCost + skill.chargeGain + passiveCharge).coerceIn(0, zordUnit.maxEp)
            val updatedZord = zordUnit.copy(ep = nextCharge)

            val vfxKind = when (attackType) {
                ZordAttackType.PHYSICAL_STRIKE -> VfxKind.ZORD_PHYSICAL
                ZordAttackType.BEAM_CANNON -> VfxKind.ZORD_BEAM
                ZordAttackType.MEGAZORD_FINISHER -> VfxKind.ZORD_FINISHER
            }
            val matchupTag = matchup.takeIf { it.verdict != MatchupVerdict.NEUTRAL }?.let {
                " [${it.verdict.compactSymbol} ${it.verdict.badgeText}]"
            }.orEmpty()

            _battleState.value = state.copy(
                allies = listOf(updatedZord),
                enemies = enemies,
                raidDamageTotal = state.raidDamageTotal + finalDmg,
                isAnimating = true,
                lastZordAttackType = attackType,
                lastMatchup = matchup,
                combatLog = listOf("${zordUnit.name} unleashed ${skill.name} for $finalDmg DMG!$matchupTag") + state.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = vfxKind,
                    attackerId = zordUnit.id,
                    targetIds = listOf(boss.id),
                    primaryColor = zordUnit.primaryColor,
                    secondaryColor = zordUnit.accentColor,
                    bannerTitle = if (attackType == ZordAttackType.MEGAZORD_FINISHER) "MEGAZORD FINISHER: ${skill.name}!" else skill.name,
                    damageNumbers = mapOf(boss.id to finalDmg),
                    isCrit = isCrit,
                    archetype = zordUnit.archetypeProfile.primary,
                ),
            )
            delay(if (attackType == ZordAttackType.MEGAZORD_FINISHER) 1340L else 960L)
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
                    bannerTitle = "PHASE SHIFT: ${triggeredAlert.phaseTitle}!",
                    archetype = triggeredAlert.newProfile.primary,
                ),
            )
            delay(1150L)
        }
    }

    private suspend fun advanceAfterPlayerAction() {
        checkAndApplyBossPhaseTransitions(BossTransitionTrigger.HEALTH_THRESHOLD)
        val state = _battleState.value ?: return

        if (state.enemies.none { it.isAlive }) {
            val cfg = activeBattleConfig
            if (!state.inZordPhase && cfg is BattleLaunchConfig.Mission && cfg.mission.giantBoss != null) {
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
                val boss = cfg.mission.giantBoss
                _battleState.value = state.copy(
                    inZordPhase = true,
                    allies = listOf(activeZord),
                    enemies = listOf(
                        CombatUnit(
                            id = boss.id,
                            name = boss.name,
                            isAlly = false,
                            isZord = false,
                            isGiant = true,
                            hp = boss.hp,
                            maxHp = boss.hp,
                            ep = 0,
                            maxEp = 100,
                            atk = boss.atk,
                            def = boss.def,
                            spd = boss.spd,
                            primaryColor = boss.color,
                            accentColor = MorphinGold,
                            enemyTier = boss.tier,
                            archetypeProfile = ArchetypeCatalog.profileForEnemy(boss.id, boss.name, boss.tier),
                        ),
                    ),
                    zordPassive = zordPassive,
                    activeZordId = deployedZordDef.id,
                    activeAllyIndex = 0,
                    selectedTargetIndex = 0,
                    isPlayerTurn = true,
                    isAnimating = false,
                    activeVfx = null,
                    combatLog = listOf("GIANT MONSTER ALERT! Summoning ${activeZord.name} (${zordPassive.title})!") + state.combatLog,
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
                val hiddenBoss = BattleTowerCatalog.buildExpertHiddenZordBoss(cfg.activeModifierIds)
                _battleState.value = state.copy(
                    inZordPhase = true,
                    isExpertHiddenZordPhase = true,
                    hiddenZordTriggered = true,
                    allies = listOf(activeZord),
                    enemies = listOf(
                        CombatUnit(
                            id = hiddenBoss.id,
                            name = hiddenBoss.name,
                            isAlly = false,
                            isZord = false,
                            isGiant = true,
                            hp = hiddenBoss.hp,
                            maxHp = hiddenBoss.hp,
                            ep = 0,
                            maxEp = 100,
                            atk = hiddenBoss.atk,
                            def = hiddenBoss.def,
                            spd = hiddenBoss.spd,
                            primaryColor = hiddenBoss.color,
                            accentColor = MorphinGold,
                            enemyTier = hiddenBoss.tier,
                            archetypeProfile = ArchetypeCatalog.profileForEnemy(hiddenBoss.id, hiddenBoss.name, hiddenBoss.tier),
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
                    ),
                )
                delay(1850L)
                _battleState.value = _battleState.value?.copy(cinematicFinisherTitle = null)
            }

            finishBattle(victory = true)
            return
        }

        val nextAliveAlly = ((state.activeAllyIndex + 1) until state.allies.size).firstOrNull { state.allies[it].isAlive }
        if (!state.inZordPhase && nextAliveAlly != null) {
            _battleState.value = state.copy(
                activeAllyIndex = nextAliveAlly,
                selectedTargetIndex = resolveTargetIndex(state.enemies, state.selectedTargetIndex),
                isAnimating = false,
                activeVfx = null,
            )
        } else {
            _battleState.value = state.copy(isPlayerTurn = false, isAnimating = false, activeVfx = null)
            runEnemyTurn()
        }
    }

    private suspend fun runEnemyTurn() {
        checkAndApplyBossPhaseTransitions(BossTransitionTrigger.SCRIPTED_TURN)
        var current = _battleState.value ?: return
        val enemies = current.enemies.toMutableList()
        val allies = current.allies.toMutableList()

        delay(260L)
        for (eIdx in enemies.indices) {
            val enemy = enemies[eIdx]
            if (!enemy.isAlive) continue

            val hasBurn = enemy.statuses.any { it.type == StatusEffectType.BURN }
            if (hasBurn) {
                val burnDmg = max(30, (enemy.maxHp * 0.05f).roundToInt())
                enemies[eIdx] = enemies[eIdx].copy(hp = max(0, enemies[eIdx].hp - burnDmg))
                if (enemies[eIdx].hp <= 0) continue
            }

            val hasPoison = enemies[eIdx].statuses.any { it.type == StatusEffectType.POISON }
            if (hasPoison) {
                val poisonDmg = max(35, (enemies[eIdx].maxHp * 0.06f).roundToInt())
                enemies[eIdx] = enemies[eIdx].copy(hp = max(0, enemies[eIdx].hp - poisonDmg))
                if (enemies[eIdx].hp <= 0) continue
            }

            val isStunned = enemies[eIdx].statuses.any { it.type == StatusEffectType.STUN }
            val isAsleep = enemies[eIdx].statuses.any { it.type == StatusEffectType.SLEEP }
            val decrementedStatuses = enemies[eIdx].statuses
                .map { it.copy(turnsRemaining = it.turnsRemaining - 1) }
                .filter { it.turnsRemaining > 0 }
            enemies[eIdx] = enemies[eIdx].copy(statuses = decrementedStatuses)

            if (isStunned || isAsleep) {
                val statusWord = if (isAsleep) "ASLEEP" else "STUNNED"
                current = current.copy(
                    enemies = enemies.toList(),
                    combatLog = listOf("${enemy.name} is $statusWord and skips its turn!") + current.combatLog,
                )
                _battleState.value = current
                delay(580L)
                continue
            }

            val aliveAllies = allies.indices.filter { allies[it].isAlive }
            if (aliveAllies.isEmpty()) break
            // Formation defense: enemies prioritize Frontline Rangers (slots 0..2) 75% of the time when standing
            val frontAllies = aliveAllies.filter { TacticalGridEngine.isFrontSlot(allies[it].gridSlot) }
            val targetIdx = if (frontAllies.isNotEmpty() && (0..99).random() < 75) {
                frontAllies.random()
            } else {
                aliveAllies.random()
            }
            val target = allies[targetIdx]
            val enemyAttacker = enemies[eIdx]
            val matchup = evaluateUnitMatchup(enemyAttacker, target)
            val enemyHit = rollAttackHit(enemyAttacker, target, matchup)
            val enemyCritChance = (12 + matchup.critChanceDeltaPct).coerceIn(4, 40)
            val isEnemyCrit = enemyHit && (0..99).random() < enemyCritChance
            val finalDmg = if (enemyHit) {
                calculateDamage(
                    attacker = enemyAttacker,
                    target = target,
                    skillMultiplier = 0.95f,
                    isCrit = isEnemyCrit,
                    defenseMitigationFactor = 0.35f,
                    minimumDamage = 25,
                )
            } else {
                0
            }

            allies[targetIdx] = applyDamageWithBarrier(target, finalDmg)
            val matchupTag = matchup.takeIf { it.verdict != MatchupVerdict.NEUTRAL }?.let {
                " [${it.verdict.compactSymbol}]"
            }.orEmpty()
            val enemyLog = if (!enemyHit) {
                "${target.name} EVADED ${enemy.name}'s attack!$matchupTag"
            } else {
                "${enemy.name} attacked ${target.name} for $finalDmg DMG${if (isEnemyCrit) " (CRIT!)" else ""}!$matchupTag"
            }
            current = current.copy(
                allies = allies.toList(),
                enemies = enemies.toList(),
                isAnimating = true,
                lastMatchup = matchup,
                combatLog = listOf(enemyLog) + current.combatLog,
                activeVfx = CombatVfxState(
                    id = ++vfxCounter,
                    kind = VfxKind.ENEMY_STRIKE,
                    attackerId = enemy.id,
                    targetIds = listOf(target.id),
                    primaryColor = enemy.primaryColor,
                    secondaryColor = Color.White,
                    damageNumbers = mapOf(target.id to finalDmg),
                    isCrit = isEnemyCrit,
                    archetype = enemyAttacker.archetypeProfile.primary,
                    evadedTargetIds = if (!enemyHit) setOf(target.id) else emptySet(),
                ),
            )
            _battleState.value = current
            delay(780L)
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
        val updatedAllies = postEnemy.allies.map { a ->
            a.copy(
                ep = if (a.isAlive) (a.ep + a.turnEpRegen).coerceIn(0, a.maxEp) else a.ep,
                statuses = a.statuses.map { it.copy(turnsRemaining = it.turnsRemaining - 1) }.filter { it.turnsRemaining > 0 },
            )
        }
        val aliveIds = updatedAllies.filter { it.isAlive && !it.isZord }.map { it.id }
        val refreshedCombo = if (postEnemy.inZordPhase) {
            postEnemy.activeCombo
        } else {
            checkValidComboAttacks(aliveIds).firstOrNull() ?: GameCatalog.fallbackCombo
        }

        _battleState.value = postEnemy.copy(
            allies = updatedAllies,
            activeAllyIndex = firstAlive,
            selectedTargetIndex = resolveTargetIndex(postEnemy.enemies, postEnemy.selectedTargetIndex),
            selectedAllyTargetIndex = resolveTargetIndex(updatedAllies, postEnemy.selectedAllyTargetIndex),
            activeCombo = refreshedCombo,
            isPlayerTurn = true,
            isAnimating = false,
            activeVfx = null,
            turnNumber = postEnemy.turnNumber + 1,
            zordTurnsRemaining = nextTurnsLeft,
        )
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
    ): VictoryPresentationSpec {
        val cleanIds = participatingIds.distinct().ifEmpty { listOf("mmpr_red") }
        val defs = cleanIds.mapNotNull { GameCatalog.getRanger(it) }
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
        val formationLabel = when {
            specialTeamTitle != null -> specialTeamTitle
            cleanIds.size == 1 -> "SOLO HERO SPOTLIGHT"
            cleanIds.size == 2 -> "DUO STRIKE FORMATION"
            cleanIds.size == 3 -> "TRIAD V-FORMATION"
            else -> "${cleanIds.size}-RANGER FULL SQUAD FORMATION"
        }
        val isBoss = when (cfg) {
            is BattleLaunchConfig.Mission -> cfg.mission.giantBoss != null ||
                cfg.mission.enemies.any { it.tier == OpponentTier.BOSS || it.tier == OpponentTier.GIANT_BOSS }
            is BattleLaunchConfig.BattleTower -> cfg.floor == cfg.towerId.maxFloor || cfg.floor % 10 == 0
            is BattleLaunchConfig.ClanRaid -> true
            is BattleLaunchConfig.Pvp -> false
        }
        val isElite = cfg is BattleLaunchConfig.Mission &&
            (cfg.mission.recommendedPower >= 400 || cfg.mission.enemies.any { it.tier == OpponentTier.MAJOR })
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
        )
    }

    private fun finishBattle(victory: Boolean) {
        val state = _battleState.value ?: return
        val cfg = activeBattleConfig ?: return
        val victoryPresentation = if (victory) {
            buildVictoryPresentationSpec(
                participatingIds = state.participatingSquadIds.ifEmpty { activeSquadIds },
                cfg = cfg,
                equippedSuits = activeEquippedSuits,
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
                val shardName = if (m.isZordShardReward) {
                    GameCatalog.getZord(m.rewardShardTargetId)?.name
                } else {
                    GameCatalog.getRanger(m.rewardShardTargetId)?.name
                }
                if (victory) {
                    val currentAvgHp = if (state.allies.isNotEmpty()) {
                        state.allies.map { it.hp.toFloat() / it.maxHp.coerceAtLeast(1) }.average().toFloat()
                    } else 1f
                    val finalSurviving = rangerPhaseSurviving ?: state.allies.count { it.isAlive }
                    val finalTotal = rangerPhaseTotal ?: state.allies.size
                    val combinedHp = rangerPhaseAvgHp?.let { (it + currentAvgHp) / 2f } ?: currentAvgHp
                    val starsEarned = CampaignCatalog.calculateBattleStars(
                        victory = true,
                        survivingAllies = finalSurviving,
                        totalAllies = finalTotal,
                        avgHpPercent = combinedHp,
                        turnsTaken = state.turnNumber,
                    )
                    val mult = CampaignCatalog.starRewardMultiplier(starsEarned)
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
                        title = "MISSION COMPLETE!",
                        subtitle = m.title,
                        coinsEarned = (m.rewardCoins * mult).roundToInt(),
                        crystalsEarned = m.rewardCrystals,
                        keysEarned = m.rewardKeys,
                        passXpEarned = (m.rewardPassXp * mult).roundToInt(),
                        alloysEarned = m.rewardAlloys,
                        coresEarned = m.rewardCores,
                        playerXpEarned = 110,
                        shardTargetName = shardName,
                        shardAmount = m.rewardShardAmount,
                        gemRewardText = gemRewardText,
                        starsEarned = starsEarned,
                        starCriteriaText = CampaignCatalog.starCriteriaSummary(starsEarned),
                        victoryPresentation = victoryPresentation,
                        unitedAttacksUsed = battleUnitedAttacksUsed,
                        specialAttacksUsed = battleSpecialAttacksUsed,
                        statusAppliedCount = battleStatusAppliedCount,
                        supportMovesUsed = battleSupportMovesUsed,
                        hadActiveSynergy = hadSynergy,
                        usedZordPhase = usedZord,
                        bossesDefeatedCount = bossesKilled,
                    )
                } else {
                    BattleResultSummary(
                        victory = false,
                        mode = BattleMode.MISSION,
                        title = "RETREAT TO COMMAND",
                        subtitle = "Upgrade your Rangers or Zord in the Hangar and try again!",
                        coinsEarned = 40,
                        passXpEarned = 20,
                        starsEarned = 0,
                        starCriteriaText = CampaignCatalog.starCriteriaSummary(0),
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
        }

        _battleState.value = state.copy(isAnimating = false, activeVfx = null, bossPhaseAlert = null, result = summary)
        _completionEvent.value = BattleCompletionEvent(
            battleInstanceId = currentBattleInstanceId,
            summary = summary,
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

    private fun buildRangerUnit(
        rangerId: String,
        owned: OwnedRanger?,
        isAlly: Boolean,
        gridSlot: Int = 0,
        synergy: SquadSynergySummary? = null,
        suitFormId: String? = null,
    ): CombatUnit {
        val def = GameCatalog.getRanger(rangerId) ?: GameCatalog.rangers.first()
        val lvl = (owned?.level ?: 1L).toInt().coerceIn(1, RangerMasteryCatalog.MAX_RANGER_LEVEL)
        val stars = (owned?.stars ?: 1L).toInt()
        val gear = (owned?.gearTier ?: 1L).toInt()
        val weaponRank = (owned?.weaponRank ?: 1L).toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
        val weaponStats = SignatureWeaponCatalog.computeStats(SignatureWeaponCatalog.weaponFor(def.id), weaponRank)
        val mastery = RangerMasteryCatalog.evaluate(def.id, lvl)
        val mult = 1f + (lvl - 1) * 0.08f + (stars - 1) * 0.16f + (gear - 1) * 0.10f

        val baseHp = (def.baseHp * mult).roundToInt() + weaponStats.hpBonus
        val baseAtk = (def.baseAtk * mult).roundToInt() + weaponStats.atkBonus
        val baseDef = (def.baseDef * mult).roundToInt() + weaponStats.defBonus
        val baseSpd = def.baseSpd + weaponStats.spdBonus + mastery.totalSpdBonus

        val hp = (baseHp * (1f + (synergy?.totalHpBonusPct ?: 0f) + mastery.totalHpBonusPct)).roundToInt()
        val atk = (baseAtk * (1f + (synergy?.totalAtkBonusPct ?: 0f) + mastery.totalAtkBonusPct)).roundToInt()
        val defVal = (baseDef * (1f + (synergy?.totalDefBonusPct ?: 0f) + mastery.totalDefBonusPct)).roundToInt()
        val spd = baseSpd + (synergy?.totalSpdBonus ?: 0)
        val startEp = (30 + weaponStats.startEpBonus + (synergy?.totalStartEpBonus ?: 0) + mastery.totalStartEpBonus).coerceIn(0, 100)
        val critBonus = weaponStats.critBonusPercent + (synergy?.totalCritBonusPct ?: 0) + mastery.totalCritBonusPct
        val openingStatuses = if (mastery.grantOpeningShield) {
            listOf(ActiveStatus(StatusEffectType.SHIELD, 2))
        } else {
            emptyList()
        }

        val ranks = def.moves.indices.associateWith { slot ->
            MoveProgressionCatalog.moveRank(owned, slot)
        }
        return CombatUnit(
            id = if (isAlly) def.id else "enemy_${def.id}",
            name = def.name,
            isAlly = isAlly,
            isZord = false,
            isGiant = false,
            hp = hp,
            maxHp = hp,
            ep = startEp,
            maxEp = 100,
            atk = atk,
            def = defVal,
            spd = spd,
            primaryColor = def.color,
            accentColor = def.visorColor,
            statuses = openingStatuses,
            gridSlot = gridSlot.coerceIn(0, TacticalGridEngine.TOTAL_SLOTS - 1),
            moves = def.moves,
            moveRanks = ranks,
            unlockedStars = stars,
            critBonusPct = critBonus,
            season = def.season,
            armorPiercePct = mastery.armorPiercePct,
            lifestealPct = mastery.lifestealPct,
            turnEpRegen = mastery.turnEpRegen,
            bonusDamagePct = mastery.bonusDamagePct,
            archetypeProfile = def.archetypeProfile,
            suitFormId = suitFormId,
        )
    }

    private fun buildActiveZordDeployment(
        zordId: String,
        combinedZordId: String,
        ownedZords: List<OwnedZord>,
        squadIds: List<String>,
    ): Triple<CombatUnit, ZordDef, ZordPassiveBonus> {
        val combo = combinedZordId.takeIf { it.isNotBlank() }?.let { ZordCombinationCatalog.getCombination(it) }
        if (combo != null && ZordCombinationCatalog.isCombinationEligible(combo, ownedZords)) {
            val (syntheticDef, combinedStats) = ZordCombinationCatalog.buildCombinedStats(combo, ownedZords, squadIds)
            val combinedPassiveTotals = combo.requiredZordIds.map { reqId ->
                ZordMasteryCatalog.evaluatePassives(reqId, ownedZords.find { it.zordId == reqId })
            }
            val avgFinisherBonus = combinedPassiveTotals.map { it.finisherBonusPct }.average().toFloat()
            val extraCharge = combo.bonusChargePerTurn + combinedPassiveTotals.maxOfOrNull { it.chargePerTurn }.orZero()
            val seasonPilots = squadIds.filter { GameCatalog.getRanger(it)?.season == combo.season }
            val passive = ZordPassiveBonus(
                zordId = combo.id,
                title = "${combo.name} Rank 100 Sync",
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
            val unit = CombatUnit(
                id = syntheticDef.id,
                name = syntheticDef.name,
                isAlly = true,
                isZord = true,
                isGiant = true,
                hp = combinedStats.hp,
                maxHp = combinedStats.hp,
                ep = (30 + extraCharge).coerceIn(0, 100),
                maxEp = 100,
                atk = combinedStats.atk,
                def = combinedStats.def,
                spd = combinedStats.spd,
                primaryColor = syntheticDef.color,
                accentColor = syntheticDef.accentColor,
                season = syntheticDef.season,
                zordFinisherBonusPct = avgFinisherBonus,
                zordPassiveChargePerTurn = extraCharge,
                archetypeProfile = ArchetypeCatalog.profileForZord(syntheticDef.id),
            )
            return Triple(unit, syntheticDef, passive)
        }

        val def = GameCatalog.getZord(zordId) ?: GameCatalog.zords.first()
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
        val computed = ZordSynergyCatalog.computeStats(def, owned, passive)
        val passiveTotals = ZordMasteryCatalog.evaluatePassives(def.id, owned)
        return CombatUnit(
            id = def.id,
            name = def.name,
            isAlly = isAlly,
            isZord = true,
            isGiant = true,
            hp = computed.hp,
            maxHp = computed.hp,
            ep = (25 + (passive?.bonusChargePerTurn ?: 0) + passiveTotals.chargePerTurn).coerceIn(0, 100),
            maxEp = 100,
            atk = computed.atk,
            def = computed.def,
            spd = computed.spd,
            primaryColor = def.color,
            accentColor = def.accentColor,
            season = def.season,
            zordFinisherBonusPct = passiveTotals.finisherBonusPct,
            zordPassiveChargePerTurn = passiveTotals.chargePerTurn,
            archetypeProfile = ArchetypeCatalog.profileForZord(def.id),
        )
    }
}
