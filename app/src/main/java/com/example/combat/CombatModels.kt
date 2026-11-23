package com.example.combat

import androidx.compose.ui.graphics.Color
import com.example.model.AbilityEffectType
import com.example.model.ActiveTeamPassive
import com.example.model.ArchetypeProfile
import com.example.model.AttackCategory
import com.example.model.BattleTowerId
import com.example.model.CombatArchetype
import com.example.model.ComboAttackDef
import com.example.model.ComboVfxStyle
import com.example.model.MatchupResolution
import com.example.model.MissionDef
import com.example.model.OpponentTier
import com.example.model.PvpProfile
import com.example.model.RangerMoveDef
import com.example.model.RangerSeason
import com.example.model.StatusEffectType
import com.example.model.ZordAttackType
import com.example.model.ZordPassiveBonus

enum class BattleMode {
    MISSION,
    PVP,
    CLAN_RAID,
    BATTLE_TOWER,
}

sealed interface BattleLaunchConfig {
    data class Mission(val mission: MissionDef) : BattleLaunchConfig
    data class Pvp(val opponent: PvpProfile) : BattleLaunchConfig
    data class ClanRaid(
        val clanId: String,
        val bossName: String,
        val bossLevel: Long,
        val bossHp: Long,
        val bossMaxHp: Long,
    ) : BattleLaunchConfig
    data class BattleTower(
        val towerId: BattleTowerId,
        val floor: Int,
        val mission: MissionDef,
        val activeModifierIds: List<String>,
        val allThreeModifiersLocked: Boolean,
    ) : BattleLaunchConfig
}

data class ActiveStatus(
    val type: StatusEffectType,
    val turnsRemaining: Int,
)

data class CombatUnit(
    val id: String,
    val name: String,
    val isAlly: Boolean,
    val isZord: Boolean,
    val isGiant: Boolean,
    val hp: Int,
    val maxHp: Int,
    val ep: Int,
    val maxEp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val statuses: List<ActiveStatus> = emptyList(),
    val enemyTier: OpponentTier? = null,
    val gridSlot: Int = 0,
    val moves: List<RangerMoveDef> = emptyList(),
    val moveRanks: Map<Int, Int> = emptyMap(),
    val unlockedStars: Int = 1,
    val critBonusPct: Int = 0,
    val season: RangerSeason? = null,
    val armorPiercePct: Float = 0f,
    val lifestealPct: Float = 0f,
    val turnEpRegen: Int = 0,
    val bonusDamagePct: Float = 0f,
    val zordFinisherBonusPct: Float = 0f,
    val zordPassiveChargePerTurn: Int = 0,
    val archetypeProfile: ArchetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
    val activeBossPhaseIndex: Int = 0,
    val accuracyBuffPct: Int = 0,
    val evasionBuffPct: Int = 0,
    val critTempBonusPct: Int = 0,
    val barrierShieldHp: Int = 0,
    val suitFormId: String? = null,
) {
    val isAlive: Boolean get() = hp > 0
}

enum class VfxKind {
    PHYSICAL,
    MELEE,
    SPECIAL,
    COMBO,
    ZORD_PHYSICAL,
    ZORD_BEAM,
    ZORD_FINISHER,
    ENEMY_STRIKE,
    BOSS_PHASE_SHIFT,
}

data class CombatVfxState(
    val id: Long,
    val kind: VfxKind,
    val comboStyle: ComboVfxStyle? = null,
    val attackerId: String,
    val targetIds: List<String>,
    val primaryColor: Color,
    val secondaryColor: Color,
    val bannerTitle: String? = null,
    val animationResourceName: String? = null,
    val abilityName: String? = null,
    val abilityEffectType: AbilityEffectType? = null,
    val damageNumbers: Map<String, Int> = emptyMap(),
    val hitCount: Int = 1,
    val perHitDamages: Map<String, List<Int>> = emptyMap(),
    val isCrit: Boolean = false,
    val archetype: CombatArchetype? = null,
    val evadedTargetIds: Set<String> = emptySet(),
)

data class BossPhaseAlertState(
    val id: Long,
    val bossName: String,
    val phaseTitle: String,
    val newProfile: ArchetypeProfile,
    val announcement: String,
    val accentColor: Color,
)

enum class VictoryDifficultyTier(val label: String, val showcaseDurationMs: Long) {
    NORMAL("TACTICAL CLEAR", 1500L),
    ELITE("ELITE VICTORY", 2100L),
    BOSS("BOSS VANQUISHED", 2800L),
    SPECIAL_TEAM("LEGENDARY TEAM FORMATION", 3200L),
}

data class VictoryPresentationSpec(
    val participatingRangerIds: List<String>,
    val participatingNames: List<String>,
    val formationLabel: String,
    val specialTeamTitle: String?,
    val difficultyTier: VictoryDifficultyTier,
    val isBossVictory: Boolean,
    val equippedSuits: Map<String, String> = emptyMap(),
)

data class BattleResultSummary(
    val victory: Boolean,
    val mode: BattleMode,
    val title: String,
    val subtitle: String,
    val coinsEarned: Int = 0,
    val crystalsEarned: Int = 0,
    val keysEarned: Int = 0,
    val passXpEarned: Int = 0,
    val alloysEarned: Int = 0,
    val coresEarned: Int = 0,
    val playerXpEarned: Int = 0,
    val shardTargetName: String? = null,
    val shardAmount: Int = 0,
    val gemRewardText: String? = null,
    val raidDamageDealt: Long = 0L,
    val ratingDelta: Int = 0,
    val starsEarned: Int = 0,
    val starCriteriaText: String = "",
    val victoryPresentation: VictoryPresentationSpec? = null,
    val unitedAttacksUsed: Int = 0,
    val specialAttacksUsed: Int = 0,
    val statusAppliedCount: Int = 0,
    val supportMovesUsed: Int = 0,
    val hadActiveSynergy: Boolean = false,
    val usedZordPhase: Boolean = false,
    val bossesDefeatedCount: Int = 0,
    val towerHiddenZordTriggered: Boolean = false,
    val towerHiddenZordDefeated: Boolean = false,
    val gridCredsEarned: Int = 0,
    val materialXEarned: Int = 0,
    val materialYEarned: Int = 0,
    val materialZEarned: Int = 0,
    val unlockedCosmeticLabel: String? = null,
    val towerId: BattleTowerId? = null,
    val completedTowerFloor: Int = 0,
    val maxTowerFloor: Int = 0,
    val activeModifierIds: List<String> = emptyList(),
)

data class TurnQueueEntry(
    val unitId: String,
    val name: String,
    val isAlly: Boolean,
    val isZord: Boolean,
    val isActingNow: Boolean,
    val accentColor: Color,
    val suitFormId: String? = null,
)

data class BattleState(
    val mode: BattleMode,
    val title: String,
    val inZordPhase: Boolean,
    val allies: List<CombatUnit>,
    val enemies: List<CombatUnit>,
    val activeAllyIndex: Int = 0,
    val selectedTargetIndex: Int = 0,
    val selectedAllyTargetIndex: Int = 0,
    val selectedMoveIndex: Int = 0,
    val isPlayerTurn: Boolean = true,
    val comboGauge: Int = 35,
    val zordGauge: Int = 25,
    val turnNumber: Int = 1,
    val activeCombo: ComboAttackDef,
    val combatLog: List<String> = emptyList(),
    val activeVfx: CombatVfxState? = null,
    val isAnimating: Boolean = false,
    val autoBattle: Boolean = false,
    val result: BattleResultSummary? = null,
    val raidDamageTotal: Long = 0L,
    val zordTurnsRemaining: Int = 8,
    val activeZordId: String = "zord_dino_megazord",
    val enemyZordId: String? = null,
    val lastAttackCategory: AttackCategory? = null,
    val lastZordAttackType: ZordAttackType? = null,
    val activePassives: List<ActiveTeamPassive> = emptyList(),
    val zordPassive: ZordPassiveBonus? = null,
    val bossPhaseAlert: BossPhaseAlertState? = null,
    val lastMatchup: MatchupResolution? = null,
    val participatingSquadIds: List<String> = emptyList(),
    val isExpertHiddenZordPhase: Boolean = false,
    val hiddenZordTriggered: Boolean = false,
    val cinematicFinisherTitle: String? = null,
    val activeModifierIds: List<String> = emptyList(),
    val towerId: BattleTowerId? = null,
    val towerFloor: Int = 0,
    val equippedZordCosmeticId: String = "",
    val equippedAbilityVfxId: String = "",
)
