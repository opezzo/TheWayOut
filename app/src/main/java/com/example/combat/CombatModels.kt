package com.example.combat

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.model.AbilityEffectType
import com.example.model.ActiveTeamPassive
import com.example.model.ArchetypeProfile
import com.example.model.AttackCategory
import com.example.model.BattleTowerId
import com.example.model.CombatArchetype
import com.example.model.ComboAttackDef
import com.example.model.ComboVfxStyle
import com.example.model.EnemyVisualTier
import com.example.model.GridPowerVfxStyle
import com.example.model.MatchupResolution
import com.example.model.MissionDef
import com.example.model.OpponentTier
import com.example.model.PerformanceBreakdown
import com.example.model.PvpProfile
import com.example.model.RangerMoveDef
import com.example.model.RangerSeason
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.model.UltimateCinematicStyle
import com.example.model.UltimateRole
import com.example.model.BattleComponentState
import com.example.model.ZordArenaHazardDef
import com.example.model.ZordAttackType
import com.example.model.ZordCombatMoveDef
import com.example.model.ZordMatchupOutcome
import com.example.model.ZordMoveClassification
import com.example.model.ZordPassiveBonus

enum class BattleMode {
    MISSION,
    SPECIAL_OPS,
    PVP,
    CLAN_RAID,
    BATTLE_TOWER,
    GRID_DUNGEON,
}

sealed interface BattleLaunchConfig {
    data class Mission(
        val mission: MissionDef,
        val difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    ) : BattleLaunchConfig
    data class SpecialOps(
        val operation: com.example.model.SpecialOpsMissionDef,
        val difficulty: com.example.model.SpecialOpsDifficulty,
        val weekKey: String,
        val mission: MissionDef,
        val isFirstClear: Boolean,
        val masterDebuff: com.example.model.SpecOpsMasterDebuffDef? = null,
    ) : BattleLaunchConfig {
        val operationId: String get() = operation.id
        val isFirstClearEligible: Boolean get() = isFirstClear
        val specOpsCrystalsReward: Long
            get() = if (isFirstClear) difficulty.firstClearCrystals else difficulty.repeatClearCrystals
    }
    data class EndlessArena(
        val runId: String,
        val arenaKind: com.example.model.EndlessArenaKind,
        val weekKey: String,
        val deployedSquadIds: List<String>,
    ) : BattleLaunchConfig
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
    data class GridDungeon(
        val dungeonId: String,
        val floorNumber: Int,
        val roomId: String,
        val roomCoordLabel: String = "",
        val bossId: String? = null,
        val mission: MissionDef,
        val isFirstWeeklyClear: Boolean = false,
        val guaranteedRewardBundle: com.example.model.GridDungeonRewardBundle? = null,
        @param:DrawableRes val backdropResId: Int = com.example.R.drawable.img_dungeon_moon_foundry,
        val backdropTintHex: Long = 0x00000000L,
        val envObjects: List<com.example.model.DungeonRoomEnvObjectDef> = emptyList(),
        val isChallengeMode: Boolean = false,
        val selectedChallengeModifierIds: List<String> = emptyList(),
        val activePuzzleEffects: Set<String> = emptySet(),
        val bossTriggerAdvantageActive: Boolean = false,
    ) : BattleLaunchConfig
}

data class DungeonBattleEnvObject(
    val id: String,
    val name: String,
    val kind: com.example.model.DungeonEnvObjectKind,
    val description: String,
    val hp: Int,
    val maxHp: Int,
    val slotPosition: String,
    val blockedSwitchId: String? = null,
    val unlockedByPanelId: String? = null,
    val isUnlocked: Boolean = true,
    val isActivated: Boolean = false,
    val effectSummary: String = "",
    val actionId: String = "",
    val turretKind: TurretBehaviorKind? = null,
    val hazardEscalationLevel: Int = 0,
    val isDisabled: Boolean = false,
    val cooldownTurns: Int = 0,
    val intentSummary: String = "",
    val targetAllyId: String? = null,
    // === Machine Moon Base Prompt 3 Turret & Security Lifecycle Fields ===
    val turretState: TurretLifecycleState = TurretLifecycleState.IDLE,
    val chargeProgress: Int = 0,
    val chargeRequiredTurns: Int = 2,
    val barrelAimAngleDeg: Float = 155f,
    val linkedFacilitySystemId: String? = null,
    val isRepairableByTechnician: Boolean = false,
    val isPermanentlyDestroyed: Boolean = false,
) {
    val isDestroyed: Boolean get() = hp <= 0
    val isActiveHazard: Boolean get() = !isDestroyed && !isDisabled && cooldownTurns <= 0
    val isTargetable: Boolean
        get() = when (kind) {
            com.example.model.DungeonEnvObjectKind.ENV_SWITCH -> isUnlocked && !isActivated && !isDestroyed
            else -> !isDestroyed && !isDisabled
        }
    val hpFraction: Float get() = if (maxHp <= 0) 0f else (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
    val chargeFraction: Float get() = if (chargeRequiredTurns <= 0) 0f else (chargeProgress.toFloat() / chargeRequiredTurns.toFloat()).coerceIn(0f, 1f)
}

data class ActiveStatus(
    val type: StatusEffectType,
    val turnsRemaining: Int,
    /**
     * Resistance scales effect potency (DoT damage, armor shred, debuff strength),
     * NEVER status duration and NEVER automatic 0% immunity.
     */
    val effectiveness: Float = 1.0f,
    val stacks: Int = 1,
)

data class WeaknessDiscoveryNotification(
    val id: Long,
    val enemyKey: String,
    val enemyName: String,
    val weakness: StatusEffectType,
    val message: String,
)

data class ZordClashResolution(
    val turnNumber: Int,
    val playerMoveName: String,
    val playerClassification: ZordMoveClassification,
    val enemyMoveName: String,
    val enemyClassification: ZordMoveClassification,
    val outcome: ZordMatchupOutcome,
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
    val accuracy: Int = 100,
    val rangedAtk: Int = atk,
    val rangedDef: Int = def,
    val specialAtk: Int = atk,
    val specialDef: Int = def,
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
    val incomingDamageReductionPct: Float = 0f,
    val postSpecialHealPct: Float = 0f,
    val zordFinisherBonusPct: Float = 0f,
    val zordPassiveChargePerTurn: Int = 0,
    val archetypeProfile: ArchetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
    val activeBossPhaseIndex: Int = 0,
    val accuracyBuffPct: Int = 0,
    val evasionBuffPct: Int = 0,
    val critTempBonusPct: Int = 0,
    val barrierShieldHp: Int = 0,
    val suitFormId: String? = null,
    val zordFormId: String = "",
    // === Combat Overhaul Additions ===
    val weaponLevel: Int = 1,
    val equippedEnhancementIds: List<String> = emptyList(),
    val weaponAbilityCooldown: Int = 0,
    /** Resets to 0 at the start of every battle. Reaches 100 to unlock Lv.50 Ultimate. */
    val ultimateEnergy: Int = 0,
    val ultimateUsedCount: Int = 0,
    val damageTakenUltThisRound: Int = 0,
    val lastBasicMoveSlot: Int? = null,
    val consecutiveBasicUses: Int = 0,
    val enemyVisualTier: EnemyVisualTier = EnemyVisualTier.STANDARD,
    val codexKey: String = "",
    val enemyAbilityCooldowns: Map<String, Int> = emptyMap(),
    val isGuarding: Boolean = false,
    // === Zord & Megazord Combat Overhaul Additions ===
    val isMegazord: Boolean = false,
    val zordMoves: List<ZordCombatMoveDef> = emptyList(),
    val allowedClassifications: Set<ZordMoveClassification> = emptySet(),
    val lastZordMoveClass: ZordMoveClassification? = null,
    val staggerMeter: Int = 0,
    val maxStagger: Int = 100,
    val isStaggered: Boolean = false,
    /** Battle-only ephemeral component integrity; resets 100% every battle with zero repairs/persistence. */
    val battleComponents: List<BattleComponentState> = emptyList(),
    val isBracing: Boolean = false,
    // === In-Battle Mode Change System (Super Samurai Mode / Super Dino Mode / Zord Mode Change) ===
    val modeChangeCharge: Int = 0,
    val isModeChanged: Boolean = false,
    val modeChangeUnlocked: Boolean = true,
    val unlockedModeChangeSuitIds: List<String> = emptyList(),
    /** Remaining turns for Phantom Ranger's Optical Cloak (translucent invisible sprite + stealth evasion). */
    val phantomCloakTurns: Int = 0,
    val isTrialStoryUnit: Boolean = false,
    val equippedAlternateWeaponId: String = "",
    val isBlackTigerMegazord: Boolean = false,
    val equippedAuraId: String = "",
    // === Machine Moon Base Phase 4 Enemy Role AI, Telegraphed Intents & Vulnerability State ===
    val machineRole: MachineEnemyRole = MachineEnemyRole.NONE,
    val activeIntent: EnemyTelegraphIntent? = null,
    val shieldTetherTargetId: String? = null,
    val interceptingForEnemyId: String? = null,
    val exposedTurnsRemaining: Int = 0,
    val markedTurnsRemaining: Int = 0,
    val markedByEnemyId: String? = null,
    val overclockPlatingTurns: Int = 0,
    val enemyAnimCue: EnemyAnimStateCue = EnemyAnimStateCue.ALERT_READY,
    // === Machine Moon Base Prompt 3 Specialist Cog Role & Universal Boss Invulnerability ===
    val cogRole: CogSpecialistRole = CogSpecialistRole.BASIC,
    val isBossInvulnerable: Boolean = false,
    // === Carrier Zord Max Carrier Battle Runtime State ===
    val isCarrierZord: Boolean = false,
    val carrierDeploymentMeter: Int = 0,
    val carrierFormationBonusApplied: Boolean = false,
    val carrierFormationBonusTitle: String = "",
    val carrierHasCompleteFormation: Boolean = false,
    val carrierDeployableZordId: String? = null,
    val carrierDeployedChildUnitId: String? = null,
    val deployedFromCarrierId: String? = null,
    val carrierRetreatAvailable: Boolean = false,
) {
    val isAlive: Boolean get() = hp > 0
    val isExposed: Boolean get() = exposedTurnsRemaining > 0
    val isMarked: Boolean get() = markedTurnsRemaining > 0
    val hasOverclockPlating: Boolean get() = overclockPlatingTurns > 0
    val isIncapacitatedForRole: Boolean
        get() = !isAlive || statuses.any { it.type == StatusEffectType.STUN || it.type == StatusEffectType.SLEEP }

    val nineStats: com.example.model.CombatStats
        get() = com.example.model.CombatStats(
            hp = maxHp,
            speed = spd,
            accuracy = accuracy,
            attack = atk,
            defense = def,
            rangedAttack = rangedAtk,
            rangedDefense = rangedDef,
            specialAttack = specialAtk,
            specialDefense = specialDef,
        )
}

enum class VfxKind {
    PHYSICAL,
    MELEE,
    SPECIAL,
    GRID_POWER,
    WEAPON_ABILITY,
    ULTIMATE,
    COMBO,
    ZORD_PHYSICAL,
    ZORD_BEAM,
    ZORD_FINISHER,
    ENEMY_STRIKE,
    ENEMY_ABILITY,
    BOSS_PHASE_SHIFT,
    MODE_CHANGE,
}

data class CombatVfxState(
    val id: Long,
    val kind: VfxKind,
    val comboStyle: ComboVfxStyle? = null,
    val gridPowerStyle: GridPowerVfxStyle? = null,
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
    // Optional centralized Combat VFX Framework metadata (presentation-only, safe defaults)
    val vfxEffectId: String? = null,
    val statusEffectsApplied: List<StatusEffectType> = emptyList(),
    val isMegazordAttack: Boolean = false,
    val isZordSummon: Boolean = false,
    val enemyCodexKey: String? = null,
    val equippedAlternateWeaponId: String? = null,
    val suitFormId: String? = null,
)

data class UltimateCinematicState(
    val id: Long,
    val rangerId: String,
    val rangerName: String,
    val weaponName: String,
    val ultimateName: String,
    val tagline: String,
    val role: UltimateRole,
    val cinematicStyle: UltimateCinematicStyle,
    val primaryColor: Color,
    val accentColor: Color,
    val suitFormId: String? = null,
    val equippedAlternateWeaponId: String? = null,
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

enum class VictoryFormationPattern(val displayTag: String) {
    MMPR_DIAMOND("DIAMOND VANGUARD"),
    DINO_CHEVRON("DINO CHEVRON"),
    SPD_TACTICAL("DELTA TACTICAL LINE"),
    NINJA_CYCLONE("CYCLONE SHINOBI"),
    MYSTIC_ARC("ARCANE CREST"),
    IN_SPACE_WING("ASTRO ORBITAL WING"),
    ALIEN_WAVE("AQUITAR TIDAL WAVE"),
    TURBO_GRID("TURBO IGNITION GRID"),
    NINJOR_AQUITAR_ALLIANCE("TEMPLE & AQUITAR CREST"),
    SOLO_SPOTLIGHT("HERO SPOTLIGHT"),
    DUO_CROSS("TWIN CROSS-GUARD"),
    TRIO_V("TRIAD APEX"),
    FULL_SQUAD_WEDGE("SENTAI V-WEDGE"),
}

data class VictoryPresentationSpec(
    val participatingRangerIds: List<String>,
    val participatingNames: List<String>,
    val formationLabel: String,
    val specialTeamTitle: String?,
    val difficultyTier: VictoryDifficultyTier,
    val isBossVictory: Boolean,
    val equippedSuits: Map<String, String> = emptyMap(),
    val equippedAlternateWeapons: Map<String, String> = emptyMap(),
    val formationPattern: VictoryFormationPattern = VictoryFormationPattern.FULL_SQUAD_WEDGE,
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
    val secondaryShardTargetName: String? = null,
    val secondaryShardAmount: Int = 0,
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
    val storyDifficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    val newlyDiscoveredWeaknesses: List<String> = emptyList(),
    val codexObservations: Map<String, String> = emptyMap(),
    val bossAdaptationUpdates: Map<String, String> = emptyMap(),
    val specOpsCrystalsEarned: Long = 0L,
    val specialOpsOperationId: String? = null,
    val specialOpsDifficultyKey: String? = null,
    val specialOpsFirstClear: Boolean = false,
    val performanceBreakdown: PerformanceBreakdown? = null,
    val previousBestStars: Int = 0,
    val previousBestScore: Int = 0,
    val isNewRecord: Boolean = false,
    val protectedAllyHpPct: Float? = null,
    val usedModeChange: Boolean = false,
    val newlyUnlockedRangerId: String? = null,
    val isEarthPrimeActMission: Boolean = false,
    val actFinaleCompleted: Boolean = false,
    // === Grid Dungeon Challenge Mode & Endless Arena Result Fields ===
    val isGridDungeonChallengeMode: Boolean = false,
    val challengeModifierIds: List<String> = emptyList(),
    val droppedWeaponIds: List<String> = emptyList(),
    val endlessArenaKind: com.example.model.EndlessArenaKind? = null,
    val endlessRunId: String = "",
    val endlessWavesCleared: Int = 0,
    val endlessPerksChosen: List<String> = emptyList(),
    val earnedMachineMoonBaseTriumphIds: List<String> = emptyList(),
    val postBattleRangerHp: Map<String, Int> = emptyMap(),
    val postBattleRangerMaxHp: Map<String, Int> = emptyMap(),
    val weeklySecurityPersistKeys: Set<String> = emptySet(),
    val battleInstanceId: String = "",
)

data class ProtectedAllyUnit(
    val id: String,
    val name: String,
    val title: String,
    val hp: Int,
    val maxHp: Int,
    @param:DrawableRes val downedSpriteRes: Int,
    val accentColor: Color,
    val enemyTargetChancePct: Int = 36,
    val isHit: Boolean = false,
) {
    val isAlive: Boolean get() = hp > 0
    val hpFraction: Float get() = if (maxHp <= 0) 0f else (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
}

data class TurnQueueEntry(
    val unitId: String,
    val name: String,
    val isAlly: Boolean,
    val isZord: Boolean,
    val isActingNow: Boolean,
    val accentColor: Color,
    val suitFormId: String? = null,
    val zordFormId: String = "",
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
    val equippedRangerVfx: Map<String, String> = emptyMap(),
    val equippedZordAuras: Map<String, String> = emptyMap(),
    // === Combat Overhaul Additions ===
    val storyDifficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    val activeUltimateCinematic: UltimateCinematicState? = null,
    val weaknessNotifications: List<WeaknessDiscoveryNotification> = emptyList(),
    val comboUseCount: Int = 0,
    val knownCodexDiscoveries: Map<String, String> = emptyMap(),
    // === Zord & Megazord Overhaul Arena & Clash State (Never reveals enemy move ahead of time) ===
    val lastZordClash: ZordClashResolution? = null,
    val activeArenaHazard: ZordArenaHazardDef? = null,
    val hazardInteractiveUsedThisTurn: Boolean = false,
    /** Visual city/terrain destruction progression (0..3); cosmetic only on StoryDifficulty.NORMAL. */
    val arenaDestructionLevel: Int = 0,
    val protectedAlly: ProtectedAllyUnit? = null,
    // === Multi-Zord Battle System & Zord Fusion State ===
    val isMultiZordBattle: Boolean = false,
    val zordFusionMeter: Int = 0,
    val fusedComponentZords: List<CombatUnit> = emptyList(),
    val fusedCombinationId: String? = null,
    val multiZordTeamBonusSummary: String = "",
    val multiZordComboDef: com.example.model.MultiZordComboDef? = null,
    val campaignZordOptionEnabled: Boolean = false,
    val actedAllyIndicesThisRound: Set<Int> = emptySet(),
    val availableCombos: List<ComboAttackDef> = emptyList(),
    val availableZordCombos: List<com.example.model.MultiZordComboDef> = emptyList(),
    // === Grid Dungeon Extended Battlefield State ===
    @param:DrawableRes val customBackdropResId: Int? = null,
    val customBackdropTintHex: Long = 0L,
    val environmentCue: String? = null,
    val dungeonEnvObjects: List<DungeonBattleEnvObject> = emptyList(),
    val selectedEnvObjectId: String? = null,
    val dungeonFloorNumber: Int = 0,
    val dungeonRoomCoord: String = "",
    val dungeonRoomId: String = "",
    val activePuzzleEffects: Set<String> = emptySet(),
    val m1c2HeatStacks: Int = 0,
    val m4c2HazardWeakened: Boolean = false,
    val f3MarkedAmbushActive: Boolean = false,
    val f3MarkedAllyId: String? = null,
    val f2AuxRelayShieldWeaken: Boolean = false,
    val bossTriggerAdvantageActive: Boolean = false,
    val activeBombs: List<BattlefieldBombState> = emptyList(),
    val roomObjective: RoomEncounterObjectiveState? = null,
    val recentEventCues: List<Phase4CombatEventCue> = emptyList(),
    // === Master Difficulty, Challenge Mode, Endless Arena & Black Tiger Megazord State ===
    val activeMasterDebuff: com.example.model.SpecOpsMasterDebuffDef? = null,
    val isGridDungeonChallengeMode: Boolean = false,
    val challengeModifierIds: List<String> = emptyList(),
    val endlessArenaKind: com.example.model.EndlessArenaKind? = null,
    val endlessRunId: String = "",
    val endlessWaveNumber: Int = 0,
    val endlessWavesCleared: Int = 0,
    val endlessWaveTitle: String = "",
    val endlessActivePerkIds: List<String> = emptyList(),
    val endlessPendingPerkChoices: List<com.example.model.ArenaRoguelitePerkDef> = emptyList(),
    val endlessEarnedWeaponIds: List<String> = emptyList(),
    val blackTigerTransformActive: Boolean = false,
    val combatSpeedMultiplier: Int = 1,
    val livingEnvState: com.example.combat.battlefield.living.LivingEnvironmentRuntimeState? = null,
    // === Machine Moon Base Prompt 3 Enemies, Security, Hazards, Boss Damage-Phase & Anim Hooks ===
    val machineBossState: MachineBossCombatState? = null,
    val reinforcementState: EncounterReinforcementState = EncounterReinforcementState(),
    val roomCombatHazard: RoomCombatHazardState? = null,
    val commanderDirectiveTargetAllyId: String? = null,
    val rangerThreatScores: Map<String, Int> = emptyMap(),
    val prompt3AnimEvents: List<Prompt3AnimEventRecord> = emptyList(),
    val weeklySecurityPersistKeys: Set<String> = emptySet(),
    // === Machine Moon Base Prompt 4 Presentation Flags (Read-Only Room Lighting) ===
    val isPedestalActivatedRoom: Boolean = false,
    val isZeoCrystalSanctumRoom: Boolean = false,
    // === Carrier Zord Battle Runtime Telemetry ===
    val carrierAssistedUltUsedCount: Int = 0,
    // === Stable Persistent Battle Instance Identity ===
    val battleInstanceId: String = "",
) {
    val activeMasterDebuffName: String get() = activeMasterDebuff?.title.orEmpty()
    val isBlackTigerMegazordActive: Boolean get() = blackTigerTransformActive || allies.any { it.isBlackTigerMegazord }
}
