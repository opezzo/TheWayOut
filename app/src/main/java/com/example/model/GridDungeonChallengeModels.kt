package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Grid Dungeon Challenge Mode & Machine Moon Base Exclusive Challenge Weapons.
 *
 * Strictly separate from Normal Grid Dungeon difficulty:
 * - Starts at 15,000 Enemy Power Rating and preserves existing room/floor progression scaling.
 * - Preserves existing enemy AI behavior (does NOT alter AI intelligence or patterns).
 * - Up to 3 dungeon-themed selectable modifiers before entering.
 * - Independent +25% Challenge Mode reward pool bonus + separate modifier-based reward scaling
 *   (calculated independently from base rewards — never compounded/applied twice).
 * - Exactly 3 rare Challenge variants of existing weapons from the actual Machine Moon Base
 *   drop pool, each with a unique glowing aura, 3 selectable perk slots, and 1 always-on
 *   Machine Moon Base ONLY passive.
 */
enum class GridDungeonMode(val key: String, val label: String) {
    NORMAL("normal", "Normal Difficulty"),
    CHALLENGE("challenge", "Challenge Mode (15,000+ PR)"),
}

enum class ChallengeModifierTier(val label: String, val accent: Color) {
    TIER_I("TIER I", CyberCyan),
    TIER_II("TIER II", MorphinGold),
    TIER_III("TIER III", RangerCrimson),
}

data class GridDungeonChallengeModifierDef(
    val id: String,
    val dungeonId: String,
    val name: String,
    val shortTag: String,
    val description: String,
    val tier: ChallengeModifierTier,
    val rewardBonusPct: Float,
    val enemyAtkBonusPct: Float = 0f,
    val enemyDefBonusPct: Float = 0f,
    val enemySpecialAtkBonusPct: Float = 0f,
    val enemyHpBonusPct: Float = 0f,
    val enemySpeedFlatBonus: Int = 0,
    val enemyBossAllStatBonusPct: Float = 0f,
    val enemyEndTurnHealPct: Float = 0f,
    val playerStartEpPenalty: Int = 0,
    val playerAccuracyPenaltyPct: Int = 0,
    val playerHealingReductionPct: Float = 0f,
) {
    // Compatibility aliases used by CombatViewModel & GridDungeonsScreen
    val allyStartEpReduction: Int get() = playerStartEpPenalty
    val allyAccuracyPenaltyPct: Int get() = playerAccuracyPenaltyPct
    val enemyEndTurnRegenPct: Float get() = enemyEndTurnHealPct
    val rewardBonusFraction: Float get() = rewardBonusPct
    val accentColor: Color get() = tier.accent
    val shortEffect: String get() = description
}

enum class ChallengeWeaponAuraStyle(
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val vfxId: String,
) {
    SOLAR_PLASMA(
        label = "Lunar Plasma Aura",
        primaryColor = Color(0xFFFF3B30),
        secondaryColor = Color(0xFFFFD700),
        vfxId = "vfx_mmb_challenge_solar_plasma",
    ),
    ZEO_CONDUIT(
        label = "Pyramidas Radiant Aura",
        primaryColor = Color(0xFFF59E0B),
        secondaryColor = Color(0xFF22D3EE),
        vfxId = "vfx_mmb_challenge_zeo_conduit",
    ),
    ECLIPSE_VOID(
        label = "Lunar Eclipse Aura",
        primaryColor = Color(0xFFA855F7),
        secondaryColor = Color(0xFF38BDF8),
        vfxId = "vfx_mmb_challenge_eclipse_void",
    ),
}

data class ChallengeWeaponPerkDef(
    val id: String,
    val name: String,
    val shortSummary: String,
    val slotIndex: Int = 1,
    val rawAtkBonus: Int = 0,
    val rawDefBonus: Int = 0,
    val rawHpBonus: Int = 0,
    val rawSpdBonus: Int = 0,
    val rawCritPct: Int = 0,
    val rawStartEp: Int = 0,
    val rawArmorPiercePct: Float = 0f,
    val rawLifestealPct: Float = 0f,
) {
    /** Every individual additive perk stat is reduced by 25% via FLOOR(original * 0.75). */
    val effectiveAtkBonus: Int get() = StatRebalanceRules.floorAdditiveInt(rawAtkBonus)
    val effectiveDefBonus: Int get() = StatRebalanceRules.floorAdditiveInt(rawDefBonus)
    val effectiveHpBonus: Int get() = StatRebalanceRules.floorAdditiveInt(rawHpBonus)
    val effectiveSpdBonus: Int get() = StatRebalanceRules.floorAdditiveInt(rawSpdBonus)
    val effectiveCritPct: Int get() = StatRebalanceRules.floorAdditiveInt(rawCritPct)
    val effectiveStartEp: Int get() = StatRebalanceRules.floorAdditiveInt(rawStartEp)
    val effectiveArmorPiercePct: Float get() = StatRebalanceRules.floorAdditivePct(rawArmorPiercePct)
    val effectiveLifestealPct: Float get() = StatRebalanceRules.floorAdditivePct(rawLifestealPct)

    // UI & CombatViewModel aliases (strictly backed by FLOOR(original * 0.75) effective fields)
    val description: String get() = shortSummary
    val atkBonusPct: Float get() = effectiveAtkBonus / 1000f
    val defBonusPct: Float get() = effectiveDefBonus / 1000f
    val spdBonus: Int get() = effectiveSpdBonus
    val critBonusPct: Int get() = effectiveCritPct
    val armorPiercePct: Float get() = effectiveArmorPiercePct
    val epOnHit: Int get() = effectiveStartEp
}

/**
 * Unique always-on Machine Moon Base passive for Challenge Weapons.
 * Strictly gated to activate ONLY inside Machine Moon Base (`dungeon_machine_moon_base`).
 */
data class MachineMoonBaseOnlyPassiveDef(
    val id: String,
    val name: String,
    val description: String,
    val rawAttackPct: Float = 0f,
    val rawSpecialAttackPct: Float = 0f,
    val rawSpeedPct: Float = 0f,
    val rawArmorPiercePct: Float = 0f,
    val rawCritBonusPct: Int = 0,
    val rawStartEpBonus: Int = 0,
    val rawPostSpecialHealPct: Float = 0f,
) {
    val effectiveAttackPct: Float get() = StatRebalanceRules.floorAdditivePct(rawAttackPct)
    val effectiveSpecialAttackPct: Float get() = StatRebalanceRules.floorAdditivePct(rawSpecialAttackPct)
    val effectiveSpeedPct: Float get() = StatRebalanceRules.floorAdditivePct(rawSpeedPct)
    val effectiveArmorPiercePct: Float get() = StatRebalanceRules.floorAdditivePct(rawArmorPiercePct)
    val effectiveCritBonusPct: Int get() = StatRebalanceRules.floorAdditiveInt(rawCritBonusPct)
    val effectiveStartEpBonus: Int get() = StatRebalanceRules.floorAdditiveInt(rawStartEpBonus)
    val effectivePostSpecialHealPct: Float get() = StatRebalanceRules.floorAdditivePct(rawPostSpecialHealPct)

    // CombatViewModel aliases
    val mmbBonusDamagePct: Float
        get() = maxOf(effectiveAttackPct, effectiveSpecialAttackPct)
    val mmbDamageReductionPct: Float get() = 0f
    val mmbBossArmorShredPct: Float get() = effectiveArmorPiercePct
    val mmbExtraEpPerTurn: Int get() = effectiveStartEpBonus
}

data class GridDungeonChallengeWeaponDef(
    val id: String,
    val baseMachineWeaponId: String,
    val rangerId: String,
    val name: String,
    val subtitle: String,
    val originalWeaponName: String,
    val dungeonId: String,
    val auraStyle: ChallengeWeaponAuraStyle,
    val selectablePerkPool: List<ChallengeWeaponPerkDef>,
    val defaultSelectedPerkIds: List<String>,
    val mmbExclusivePassive: MachineMoonBaseOnlyPassiveDef,
    val weaponAbility: WeaponActiveAbilityDef,
    val ultimate: RangerUltimateDef,
    val dropChancePct: Int = 18,
) {
    val auraPrimaryColor: Color get() = auraStyle.primaryColor
    val selectablePerks: List<ChallengeWeaponPerkDef> get() = selectablePerkPool
    val machineMoonBasePassive: MachineMoonBaseOnlyPassiveDef get() = mmbExclusivePassive

    fun activePerksFor(savedIds: List<String>): List<ChallengeWeaponPerkDef> {
        val valid = savedIds.distinct().filter { id -> selectablePerkPool.any { it.id == id } }
        val chosen = if (valid.isNotEmpty()) valid.take(3) else defaultSelectedPerkIds
        return selectablePerkPool.filter { it.id in chosen }.take(3)
    }

    fun toMachineAlternateWeaponDef(): MachineAlternateWeaponDef {
        val base = MachineWeaponCatalog.weaponById(baseMachineWeaponId)
        val perk1 = selectablePerkPool.getOrNull(0)
        val perk2 = selectablePerkPool.getOrNull(1)
        val option1 = MachineWeaponPassiveOptionDef(
            id = perk1?.id ?: "${id}_p1",
            weaponId = id,
            optionSlot = 1,
            name = perk1?.name ?: "Challenge Forge Perk I",
            themeTag = auraStyle.label,
            baseDescription = perk1?.shortSummary ?: "Active selectable Challenge perk.",
            moonBaseBonusDescription = "MMB Exclusive Passive: ${mmbExclusivePassive.description}",
            baseAtkBonusPct = 0f,
            baseDefBonusPct = 0f,
            baseSpdBonus = 0, // Applied cleanly once via activeChallengePerks in CombatViewModel
            baseEpBonusOnHit = 0, // Applied cleanly once via activeChallengePerks in CombatViewModel
            baseArmorPiercePct = 0f,
            moonBaseExtraDamagePct = 0f, // Strictly gated in CombatViewModel via activeMmbPassiveFor!
            moonBaseDamageReductionPct = 0f,
            moonBaseExtraEpGain = 0,
            moonBaseBossShieldShredPct = 0f,
        )
        val option2 = MachineWeaponPassiveOptionDef(
            id = perk2?.id ?: "${id}_p2",
            weaponId = id,
            optionSlot = 2,
            name = perk2?.name ?: "Challenge Forge Perk II",
            themeTag = auraStyle.label,
            baseDescription = perk2?.shortSummary ?: "Active selectable Challenge perk.",
            moonBaseBonusDescription = "MMB Exclusive Passive: ${mmbExclusivePassive.description}",
            baseAtkBonusPct = 0f,
            baseDefBonusPct = 0f,
            baseSpdBonus = 0,
            baseEpBonusOnHit = 0,
            baseArmorPiercePct = 0f,
            moonBaseExtraDamagePct = 0f,
            moonBaseDamageReductionPct = 0f,
            moonBaseExtraEpGain = 0,
            moonBaseBossShieldShredPct = 0f,
        )
        return MachineAlternateWeaponDef(
            id = id,
            baseWeaponId = baseMachineWeaponId,
            rangerId = rangerId,
            name = name,
            baseWeaponName = originalWeaponName,
            subtitle = subtitle,
            attachmentSummary = "Machine Moon Base Challenge Mode Exclusive Variant • Glowing ${auraStyle.label} • 3 Selectable Perks + Always-On MMB Passive (${mmbExclusivePassive.name}).",
            spriteResId = base?.spriteResId ?: R.drawable.img_weapon_machine_mmpr_red_option_b,
            primaryColor = auraStyle.primaryColor,
            accentColor = auraStyle.secondaryColor,
            baseAtkBonus = (base?.baseAtkBonus ?: 34) + 10,
            baseHpBonus = (base?.baseHpBonus ?: 115) + 45,
            baseDefBonus = (base?.baseDefBonus ?: 18) + 6,
            baseSpdBonus = (base?.baseSpdBonus ?: 6) + 2,
            critRateBonusPercent = (base?.critRateBonusPercent ?: 10) + 3,
            startEpBonus = (base?.startEpBonus ?: 12) + 2,
            passiveOption1 = option1,
            passiveOption2 = option2,
            replacementWeaponAbility = weaponAbility,
            replacementUltimate = ultimate,
            shopCreditCost = 0L, // Strictly Grid Dungeon Challenge Mode drop exclusive
        )
    }
}

data class ChallengeAchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardCosmeticId: String,
    val rewardCosmeticLabel: String,
    val isUnlocked: (PlayerProfile) -> Boolean,
)

object GridDungeonChallengeCatalog {

    const val MACHINE_MOON_BASE_ID = "grid_dungeon_machine_moon_base"
    const val CHALLENGE_BASE_POWER_RATING: Int = 15_000
    const val CHALLENGE_BASELINE_POWER: Int = CHALLENGE_BASE_POWER_RATING
    const val CHALLENGE_REWARD_POOL_BONUS_PCT: Float = 0.25f
    const val MAX_SELECTABLE_MODIFIERS: Int = 3
    const val MAX_SELECTED_MODIFIERS: Int = MAX_SELECTABLE_MODIFIERS
    const val SELECTABLE_PERK_SLOTS: Int = 3

    // Exclusive Challenge Mode Presentation IDs
    const val TITLE_LUNAR_BREAKER = "title_lunar_breaker"
    const val TITLE_MACHINE_SOVEREIGN = "title_machine_sovereign"
    const val PLATE_LUNAR_OBSIDIAN = "plate_lunar_obsidian"
    const val PLATE_MONDO_BREAKER = "plate_mondo_breaker"
    const val INSIGNIA_MMB_CHALLENGE_CREST = "insignia_mmb_challenge_crest"
    const val INSIGNIA_LUNAR_APEX_SIGIL = "insignia_lunar_apex_sigil"
    const val VFX_MMB_CHALLENGE_AURA = "vfx_mmb_challenge_aura"

    val machineMoonBaseModifiers: List<GridDungeonChallengeModifierDef> = listOf(
        GridDungeonChallengeModifierDef(
            id = "mod_mmb_orbital_overclock",
            dungeonId = MACHINE_MOON_BASE_ID,
            name = "Orbital Overclock",
            shortTag = "OVERCLOCK",
            description = "Moon Base servos run hot: Machine enemies gain +12 SPD and +10% Attack.",
            tier = ChallengeModifierTier.TIER_I,
            rewardBonusPct = 0.15f,
            enemyAtkBonusPct = 0.10f,
            enemySpeedFlatBonus = 12,
        ),
        GridDungeonChallengeModifierDef(
            id = "mod_mmb_cog_plating",
            dungeonId = MACHINE_MOON_BASE_ID,
            name = "Cog-Alloy Plating",
            shortTag = "PLATING",
            description = "Reinforced lunar hulls grant Machine enemies +18% Defense & Ranged Defense.",
            tier = ChallengeModifierTier.TIER_I,
            rewardBonusPct = 0.15f,
            enemyDefBonusPct = 0.18f,
        ),
        GridDungeonChallengeModifierDef(
            id = "mod_mmb_lunar_emp",
            dungeonId = MACHINE_MOON_BASE_ID,
            name = "Lunar EMP Interference",
            shortTag = "EMP JAM",
            description = "Foundry EMP fields drain -15 Starting EP and -10% Accuracy from deployed Rangers.",
            tier = ChallengeModifierTier.TIER_II,
            rewardBonusPct = 0.22f,
            playerStartEpPenalty = 15,
            playerAccuracyPenaltyPct = 10,
        ),
        GridDungeonChallengeModifierDef(
            id = "mod_mmb_mondo_overdrive",
            dungeonId = MACHINE_MOON_BASE_ID,
            name = "King Mondo's Overdrive",
            shortTag = "OVERDRIVE",
            description = "Royal reactor surge grants enemies +18% Special Attack and +10% Max HP.",
            tier = ChallengeModifierTier.TIER_II,
            rewardBonusPct = 0.25f,
            enemySpecialAtkBonusPct = 0.18f,
            enemyHpBonusPct = 0.10f,
        ),
        GridDungeonChallengeModifierDef(
            id = "mod_mmb_servo_regen",
            dungeonId = MACHINE_MOON_BASE_ID,
            name = "Nanite Servo Repair",
            shortTag = "NANITE REGEN",
            description = "Automated lunar nanites restore 5% Max HP to surviving enemies at end of turn.",
            tier = ChallengeModifierTier.TIER_III,
            rewardBonusPct = 0.30f,
            enemyEndTurnHealPct = 0.05f,
        ),
        GridDungeonChallengeModifierDef(
            id = "mod_mmb_orbital_lockdown",
            dungeonId = MACHINE_MOON_BASE_ID,
            name = "Orbital Lockdown Protocol",
            shortTag = "LOCKDOWN",
            description = "Ranger healing reduced by 35% and Moon Base bosses gain +15% to all combat stats.",
            tier = ChallengeModifierTier.TIER_III,
            rewardBonusPct = 0.35f,
            enemyBossAllStatBonusPct = 0.15f,
            playerHealingReductionPct = 0.35f,
        ),
    )

    private fun isMachineMoonBaseDungeonId(dungeonId: String): Boolean =
        dungeonId == MACHINE_MOON_BASE_ID || dungeonId.contains("machine_moon_base", ignoreCase = true)

    fun modifierById(modifierId: String?): GridDungeonChallengeModifierDef? =
        machineMoonBaseModifiers.firstOrNull { it.id == modifierId }

    fun modifiersForDungeon(dungeonId: String): List<GridDungeonChallengeModifierDef> =
        if (isMachineMoonBaseDungeonId(dungeonId)) machineMoonBaseModifiers else emptyList()

    fun sanitizeSelectedModifiers(dungeonId: String, selectedIds: List<String>): List<String> {
        val validIds = modifiersForDungeon(dungeonId).map { it.id }.toSet()
        return selectedIds.distinct().filter { it in validIds }.take(MAX_SELECTABLE_MODIFIERS)
    }

    fun resolveSelectedModifiers(dungeonId: String, selectedIds: List<String>): List<GridDungeonChallengeModifierDef> {
        val clean = sanitizeSelectedModifiers(dungeonId, selectedIds).toSet()
        return modifiersForDungeon(dungeonId).filter { it.id in clean }
    }

    /**
     * Separate modifier reward scaling (independent from the +25% Challenge Mode pool bonus).
     */
    fun modifierRewardBonusPct(dungeonId: String, selectedIds: List<String>): Float {
        val mods = resolveSelectedModifiers(dungeonId, selectedIds)
        return mods.sumOf { it.rewardBonusPct.toDouble() }.toFloat()
    }

    fun computeModifierRewardMultiplier(
        selectedIds: List<String>,
        dungeonId: String = MACHINE_MOON_BASE_ID,
    ): Float = 1f + modifierRewardBonusPct(dungeonId, selectedIds)

    /**
     * Calculates Challenge Mode reward scaling cleanly WITHOUT compounding or applying twice:
     * - Normal mode: returns [baseValue] unchanged.
     * - Challenge mode:
     *     challengeBonus = baseValue * 0.25 (independent Challenge Mode reward pool bonus)
     *     modifierBonus  = baseValue * sum(selectedModifier.rewardBonusPct) (independent modifier bonus)
     *     total          = baseValue + challengeBonus + modifierBonus
     */
    fun scaleChallengeRewardAmount(
        baseValue: Long,
        isChallengeMode: Boolean,
        dungeonId: String = MACHINE_MOON_BASE_ID,
        selectedModifierIds: List<String> = emptyList(),
    ): Long {
        if (!isChallengeMode || baseValue <= 0L) return baseValue
        val challengeBonus = (baseValue * CHALLENGE_REWARD_POOL_BONUS_PCT).roundToInt().toLong()
        val modPct = modifierRewardBonusPct(dungeonId, selectedModifierIds)
        val modifierBonus = (baseValue * modPct).roundToInt().toLong()
        return baseValue + challengeBonus + modifierBonus
    }

    fun scaleChallengeRewardInt(
        baseValue: Int,
        isChallengeMode: Boolean,
        dungeonId: String = MACHINE_MOON_BASE_ID,
        selectedModifierIds: List<String> = emptyList(),
    ): Int = scaleChallengeRewardAmount(baseValue.toLong(), isChallengeMode, dungeonId, selectedModifierIds).toInt()

    fun scaleChallengeRewardBundle(
        base: GridDungeonRewardBundle,
        isChallengeMode: Boolean,
        dungeonId: String = MACHINE_MOON_BASE_ID,
        selectedModifierIds: List<String> = emptyList(),
    ): GridDungeonRewardBundle {
        if (!isChallengeMode) return base
        return base.copy(
            gridDungeonCreditsEarned = scaleChallengeRewardAmount(base.gridDungeonCreditsEarned, true, dungeonId, selectedModifierIds),
            powerCoinsEarned = scaleChallengeRewardAmount(base.powerCoinsEarned, true, dungeonId, selectedModifierIds),
            duplicateWeaponConvertedCredits = scaleChallengeRewardAmount(base.duplicateWeaponConvertedCredits, true, dungeonId, selectedModifierIds),
            bonusSuperChargedCrystals = scaleChallengeRewardInt(base.bonusSuperChargedCrystals, true, dungeonId, selectedModifierIds),
            zordCrystalsEarned = base.zordCrystalsEarned.mapValues { (_, v) ->
                scaleChallengeRewardInt(v, true, dungeonId, selectedModifierIds)
            },
            bonusMaterialsEarned = base.bonusMaterialsEarned.mapValues { (_, v) ->
                scaleChallengeRewardInt(v, true, dungeonId, selectedModifierIds)
            },
        )
    }

    /**
     * Computes target Enemy Power Rating for a Challenge Mode dungeon room:
     * Starts at 15,000 PR on Floor 1 Room 1 and follows existing dungeon floor/room scaling.
     */
    fun targetChallengePowerRating(floorNumber: Int, roomOrder: Int = 0, isBoss: Boolean = false): Int {
        val floorScale = 1f + (floorNumber.coerceAtLeast(1) - 1) * 0.14f
        val roomScale = 1f + roomOrder.coerceAtLeast(0) * 0.03f
        val bossScale = if (isBoss) 1.18f else 1.0f
        return (CHALLENGE_BASE_POWER_RATING * floorScale * roomScale * bossScale).roundToInt()
    }

    fun isFinalBossMondoId(bossId: String?): Boolean =
        bossId == "boss_machine_king_mondo" || bossId == "boss_mondo"

    /**
     * Scales a normal dungeon mission's enemies to Challenge Mode (starting at 15,000 PR)
     * plus any active Challenge Modifiers — strictly preserving enemy composition and AI.
     * Idempotent: refuses to double-scale an already scaled `[CHALLENGE]` mission.
     */
    fun buildChallengeMission(
        baseMission: MissionDef,
        dungeonId: String = MACHINE_MOON_BASE_ID,
        floorNumber: Int,
        roomOrder: Int = 0,
        isBoss: Boolean = baseMission.giantBoss != null || baseMission.enemies.any { it.tier == OpponentTier.BOSS || it.tier == OpponentTier.GIANT_BOSS },
        selectedModifierIds: List<String> = emptyList(),
    ): MissionDef {
        if (baseMission.title.contains("[CHALLENGE]")) {
            return baseMission
        }
        val mods = resolveSelectedModifiers(dungeonId, selectedModifierIds)
        val hasBossFlag = isBoss ||
            baseMission.giantBoss != null ||
            baseMission.enemies.any { it.tier == OpponentTier.BOSS || it.tier == OpponentTier.GIANT_BOSS }
        val targetPr = targetChallengePowerRating(floorNumber, roomOrder, hasBossFlag)
        val baseTotalPr = baseMission.enemies.sumOf {
            EnemyNineStatResolver.resolve(it).combatPower
        }.coerceAtLeast(1)
        val prRatio = (targetPr.toFloat() / baseTotalPr.toFloat()).coerceAtLeast(1.0f)

        val atkMod = mods.sumOf { it.enemyAtkBonusPct.toDouble() }.toFloat()
        val defMod = mods.sumOf { it.enemyDefBonusPct.toDouble() }.toFloat()
        val hpMod = mods.sumOf { it.enemyHpBonusPct.toDouble() }.toFloat()
        val spdFlat = mods.sumOf { it.enemySpeedFlatBonus }
        val bossAllMod = mods.sumOf { it.enemyBossAllStatBonusPct.toDouble() }.toFloat()

        val scaledEnemies = baseMission.enemies.map { e ->
            val bossExtra = if (e.tier == OpponentTier.BOSS || e.tier == OpponentTier.GIANT_BOSS || hasBossFlag) bossAllMod else 0f
            e.copy(
                hp = (e.hp * prRatio * (1f + hpMod + bossExtra)).roundToInt().coerceAtLeast(e.hp),
                atk = (e.atk * prRatio * (1f + atkMod + bossExtra)).roundToInt().coerceAtLeast(e.atk),
                def = (e.def * prRatio * (1f + defMod + bossExtra)).roundToInt().coerceAtLeast(e.def),
                spd = (e.spd + (prRatio * 4f).roundToInt() + spdFlat + if (bossExtra > 0f) 6 else 0).coerceAtMost(240),
            )
        }
        val scaledGiantBoss = baseMission.giantBoss?.let { gb ->
            val challengeBaseHp = if (gb.id == "giant_king_mondo") 9_500 else (gb.hp * 2.25f).roundToInt()
            val giantProgressScale = (targetPr.toFloat() / CHALLENGE_BASE_POWER_RATING.toFloat()).coerceAtLeast(1.0f)
            val scaledHp = (challengeBaseHp * giantProgressScale * (1f + hpMod + bossAllMod))
                .roundToInt()
                .coerceAtLeast(challengeBaseHp)
            val scaledAtk = (gb.atk * 1.45f * giantProgressScale * (1f + atkMod + bossAllMod))
                .roundToInt()
                .coerceAtLeast(gb.atk)
            val scaledDef = (gb.def * 1.45f * giantProgressScale * (1f + defMod + bossAllMod))
                .roundToInt()
                .coerceAtLeast(gb.def)
            val scaledSpd = (gb.spd + 12 + spdFlat + if (bossAllMod > 0f) 6 else 0).coerceAtMost(240)
            gb.copy(
                tier = OpponentTier.GIANT_BOSS,
                isGiant = true,
                hp = scaledHp,
                atk = scaledAtk,
                def = scaledDef,
                spd = scaledSpd,
            )
        }
        val modSummary = if (mods.isEmpty()) "No Modifiers" else mods.joinToString(" • ") { it.shortTag }
        return baseMission.copy(
            title = "${baseMission.title} [CHALLENGE]",
            subtitle = "Challenge Mode ($targetPr PR) • $modSummary",
            recommendedPower = targetPr,
            enemies = scaledEnemies,
            giantBoss = scaledGiantBoss,
            rewardCoins = scaleChallengeRewardInt(baseMission.rewardCoins, true, dungeonId, selectedModifierIds),
            rewardCrystals = scaleChallengeRewardInt(baseMission.rewardCrystals, true, dungeonId, selectedModifierIds),
            rewardAlloys = scaleChallengeRewardInt(baseMission.rewardAlloys, true, dungeonId, selectedModifierIds),
            rewardCores = scaleChallengeRewardInt(baseMission.rewardCores, true, dungeonId, selectedModifierIds),
            rewardPassXp = scaleChallengeRewardInt(baseMission.rewardPassXp, true, dungeonId, selectedModifierIds),
        )
    }

    // --- EXACTLY 3 Rare Machine Moon Base Challenge Weapons (from actual MMB 6-weapon drop pool) ---

    private val sharedRedPerks = listOf(
        ChallengeWeaponPerkDef("mmb_perk_red_edge", "Lunar Edge", "+52 ATK • +4% Armor Pierce", slotIndex = 1, rawAtkBonus = 52, rawArmorPiercePct = 0.04f),
        ChallengeWeaponPerkDef("mmb_perk_red_plate", "Foundry Guard", "+44 DEF • +220 HP", slotIndex = 2, rawDefBonus = 44, rawHpBonus = 220),
        ChallengeWeaponPerkDef("mmb_perk_red_crit", "Solar Focus", "+8% Crit Rate • +8 Start EP", slotIndex = 3, rawCritPct = 8, rawStartEp = 8),
        ChallengeWeaponPerkDef("mmb_perk_red_haste", "Servo Surge", "+12 SPD • +36 ATK", slotIndex = 4, rawSpdBonus = 12, rawAtkBonus = 36),
        ChallengeWeaponPerkDef("mmb_perk_red_siphon", "Plasma Siphon", "+6% Lifesteal • +180 HP", slotIndex = 5, rawLifestealPct = 0.06f, rawHpBonus = 180),
        ChallengeWeaponPerkDef("mmb_perk_red_breaker", "Cog Breaker", "+10% Armor Pierce • +28 ATK", slotIndex = 6, rawArmorPiercePct = 0.10f, rawAtkBonus = 28),
    )

    private val sharedGoldPerks = listOf(
        ChallengeWeaponPerkDef("mmb_perk_gold_amp", "Zeo Amplifier", "+56 ATK • +8 Start EP", slotIndex = 1, rawAtkBonus = 56, rawStartEp = 8),
        ChallengeWeaponPerkDef("mmb_perk_gold_aegis", "Pyramidas Aegis", "+48 DEF • +260 HP", slotIndex = 2, rawDefBonus = 48, rawHpBonus = 260),
        ChallengeWeaponPerkDef("mmb_perk_gold_crit", "Sovereign Optics", "+9% Crit Rate • +10 SPD", slotIndex = 3, rawCritPct = 9, rawSpdBonus = 10),
        ChallengeWeaponPerkDef("mmb_perk_gold_pierce", "Lunar Lance Core", "+10% Armor Pierce • +30 ATK", slotIndex = 4, rawArmorPiercePct = 0.10f, rawAtkBonus = 30),
        ChallengeWeaponPerkDef("mmb_perk_gold_drain", "Gold Conduit", "+6% Lifesteal • +6 Start EP", slotIndex = 5, rawLifestealPct = 0.06f, rawStartEp = 6),
        ChallengeWeaponPerkDef("mmb_perk_gold_tempo", "Royal Cadence", "+14 SPD • +200 HP", slotIndex = 6, rawSpdBonus = 14, rawHpBonus = 200),
    )

    private val sharedShadowPerks = listOf(
        ChallengeWeaponPerkDef("mmb_perk_shd_vel", "Eclipse Velocity", "+16 SPD • +40 ATK", slotIndex = 1, rawSpdBonus = 16, rawAtkBonus = 40),
        ChallengeWeaponPerkDef("mmb_perk_shd_crit", "Precision Cut", "+10% Crit Rate • +6% Armor Pierce", slotIndex = 2, rawCritPct = 10, rawArmorPiercePct = 0.06f),
        ChallengeWeaponPerkDef("mmb_perk_shd_guard", "Delta Carbon Coat", "+44 DEF • +200 HP", slotIndex = 3, rawDefBonus = 44, rawHpBonus = 200),
        ChallengeWeaponPerkDef("mmb_perk_shd_ep", "Containment Cell", "+12 Start EP • +32 ATK", slotIndex = 4, rawStartEp = 12, rawAtkBonus = 32),
        ChallengeWeaponPerkDef("mmb_perk_shd_siphon", "Shadow Leech", "+7% Lifesteal • +24 ATK", slotIndex = 5, rawLifestealPct = 0.07f, rawAtkBonus = 24),
        ChallengeWeaponPerkDef("mmb_perk_shd_rend", "Zero-Point Edge", "+12% Armor Pierce • +8 SPD", slotIndex = 6, rawArmorPiercePct = 0.12f, rawSpdBonus = 8),
    )

    val challengeWeapons: List<GridDungeonChallengeWeaponDef> = listOf(
        GridDungeonChallengeWeaponDef(
            id = "weapon_mmb_challenge_mmpr_red",
            baseMachineWeaponId = "weapon_machine_mmpr_red",
            rangerId = "mmpr_red",
            name = "Lunar Forged Power Sword",
            subtitle = "MMB Challenge Variant • Red Ranger",
            originalWeaponName = "Power Sword",
            dungeonId = MACHINE_MOON_BASE_ID,
            auraStyle = ChallengeWeaponAuraStyle.SOLAR_PLASMA,
            selectablePerkPool = sharedRedPerks,
            defaultSelectedPerkIds = listOf("mmb_perk_red_edge", "mmb_perk_red_crit", "mmb_perk_red_breaker"),
            mmbExclusivePassive = MachineMoonBaseOnlyPassiveDef(
                id = "mmb_passive_red_lunar_overdrive",
                name = "Lunar Foundry Overdrive",
                description = "Machine Moon Base ONLY: Always-on +18% Attack, +12% Armor Pierce, and +10 Starting EP inside Machine Moon Base.",
                rawAttackPct = 0.18f,
                rawArmorPiercePct = 0.12f,
                rawStartEpBonus = 10,
            ),
            weaponAbility = WeaponActiveAbilityDef(
                id = "wpn_ab_mmb_chal_red",
                rangerId = "mmpr_red",
                name = "Lunar Plasma Cleave",
                style = MoveStyle.MELEE,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 2.25f,
                hitCount = 2,
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                cooldownTurns = 3,
                armorIgnorePct = 0.25f,
                description = "Sweeps molten lunar plasma across all enemies, inflicting Burn and shattering Machine armor.",
            ),
            ultimate = RangerUltimateDef(
                id = "ult_mmb_chal_red",
                rangerId = "mmpr_red",
                name = "FOUNDRY SOLAR EXECUTION",
                tagline = "LUNAR FORGE OVERDRIVE!",
                role = UltimateRole.FINISHER,
                cinematicStyle = UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.55f,
                hitCount = 4,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                teamBarrierPercent = 0.20f,
                armorIgnorePct = 0.30f,
                critBonusPct = 28,
                primaryColor = Color(0xFFFF3B30),
                secondaryColor = Color(0xFFFFD700),
                description = "Ignites the Lunar Forged Power Sword in crimson-gold plasma for a devastating AoE execution and squad shield.",
            ),
        ),
        GridDungeonChallengeWeaponDef(
            id = "weapon_mmb_challenge_zeo_gold",
            baseMachineWeaponId = "weapon_machine_zeo_gold",
            rangerId = "zeo_gold",
            name = "Sovereign Machine Golden Staff",
            subtitle = "MMB Challenge Variant • Gold Zeo Ranger",
            originalWeaponName = "Golden Power Staff",
            dungeonId = MACHINE_MOON_BASE_ID,
            auraStyle = ChallengeWeaponAuraStyle.ZEO_CONDUIT,
            selectablePerkPool = sharedGoldPerks,
            defaultSelectedPerkIds = listOf("mmb_perk_gold_amp", "mmb_perk_gold_aegis", "mmb_perk_gold_crit"),
            mmbExclusivePassive = MachineMoonBaseOnlyPassiveDef(
                id = "mmb_passive_gold_zeo_resonance",
                name = "Pyramidas Lunar Resonance",
                description = "Machine Moon Base ONLY: Always-on +16% Special Attack, +12% Crit Rate, and +8 Starting EP in Machine Moon Base.",
                rawSpecialAttackPct = 0.16f,
                rawCritBonusPct = 12,
                rawStartEpBonus = 8,
            ),
            weaponAbility = WeaponActiveAbilityDef(
                id = "wpn_ab_mmb_chal_gold",
                rangerId = "zeo_gold",
                name = "Pyramidas Conduit Pulse",
                style = MoveStyle.RANGED,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 2.15f,
                hitCount = 2,
                teamHealPercent = 0.10f,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION,
                statusDuration = 2,
                cooldownTurns = 3,
                description = "Channels golden Zeo lightning through lunar capacitors, shocking enemies and restoring 10% squad HP.",
            ),
            ultimate = RangerUltimateDef(
                id = "ult_mmb_chal_gold",
                rangerId = "zeo_gold",
                name = "SOVEREIGN LUNAR CONVERGENCE",
                tagline = "GOLD RANGER POWER — OVERCLOCKED!",
                role = UltimateRole.TACTICAL_SURGE,
                cinematicStyle = UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.45f,
                hitCount = 3,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION,
                statusDuration = 3,
                teamHealPercent = 0.16f,
                teamBuffStatus = StatusEffectType.ATK_UP,
                teamBuffDuration = 2,
                primaryColor = Color(0xFFF59E0B),
                secondaryColor = Color(0xFF22D3EE),
                description = "Calls down a radiant gold-cyan orbital beam across the battlefield, shocking all foes and mending allies.",
            ),
        ),
        GridDungeonChallengeWeaponDef(
            id = "weapon_mmb_challenge_spd_shadow",
            baseMachineWeaponId = "weapon_machine_spd_shadow",
            rangerId = "spd_shadow",
            name = "Eclipse Machine Shadow Saber",
            subtitle = "MMB Challenge Variant • S.P.D. Shadow Ranger",
            originalWeaponName = "Shadow Saber",
            dungeonId = MACHINE_MOON_BASE_ID,
            auraStyle = ChallengeWeaponAuraStyle.ECLIPSE_VOID,
            selectablePerkPool = sharedShadowPerks,
            defaultSelectedPerkIds = listOf("mmb_perk_shd_vel", "mmb_perk_shd_crit", "mmb_perk_shd_rend"),
            mmbExclusivePassive = MachineMoonBaseOnlyPassiveDef(
                id = "mmb_passive_shadow_containment",
                name = "Moon-Base Containment Slash",
                description = "Machine Moon Base ONLY: Always-on +15% Speed, +14% Crit Rate, and +15% Armor Pierce inside Machine Moon Base.",
                rawSpeedPct = 0.15f,
                rawCritBonusPct = 14,
                rawArmorPiercePct = 0.15f,
            ),
            weaponAbility = WeaponActiveAbilityDef(
                id = "wpn_ab_mmb_chal_shadow",
                rangerId = "spd_shadow",
                name = "Eclipse Containment Arc",
                style = MoveStyle.MELEE,
                range = MoveRange.MELEE_PIERCE,
                multiplier = 2.40f,
                hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                cooldownTurns = 2,
                armorIgnorePct = 0.34f,
                description = "Blinks behind the target with violet-silver eclipse slashes, shredding armor with guaranteed precision.",
            ),
            ultimate = RangerUltimateDef(
                id = "ult_mmb_chal_shadow",
                rangerId = "spd_shadow",
                name = "HUNDRED-LUNAR JUDGMENT",
                tagline = "CONTAINMENT PROTOCOL — ECLIPSE!",
                role = UltimateRole.FINISHER,
                cinematicStyle = UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.70f,
                hitCount = 6,
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                teamBarrierPercent = 0.18f,
                armorIgnorePct = 0.36f,
                critBonusPct = 35,
                primaryColor = Color(0xFFA855F7),
                secondaryColor = Color(0xFF38BDF8),
                description = "Executes a blinding violet-cyan dimensional flash across enemies, stunning and shielding the squad.",
            ),
        ),
    )

    val allChallengeWeapons: List<GridDungeonChallengeWeaponDef>
        get() = challengeWeapons

    val allChallengeWeaponsAsAlternates: List<MachineAlternateWeaponDef> =
        challengeWeapons.map { it.toMachineAlternateWeaponDef() }

    fun challengeWeaponById(weaponId: String?): GridDungeonChallengeWeaponDef? =
        challengeWeapons.firstOrNull { it.id == weaponId }

    fun challengeWeaponForRanger(rangerId: String): GridDungeonChallengeWeaponDef? =
        challengeWeapons.firstOrNull { it.rangerId == rangerId }

    fun isChallengeWeapon(weaponId: String?): Boolean =
        challengeWeaponById(weaponId) != null

    /**
     * Rolls a percentage-based drop for one of the 3 rare Machine Moon Base Challenge Weapons
     * on Challenge Mode clears (never replacing existing normal Machine weapon drops).
     */
    fun rollChallengeWeaponDrop(
        dungeonId: String,
        unlockedWeaponIds: Set<String>,
        selectedModifierIds: List<String>,
        isBoss: Boolean,
        rng: Random = Random.Default,
    ): String? {
        if (!isMachineMoonBaseDungeonId(dungeonId)) return null
        val modsCount = sanitizeSelectedModifiers(dungeonId, selectedModifierIds).size
        val chancePct = (if (isBoss) 18 else 6) + modsCount * 4
        if (rng.nextInt(100) >= chancePct) return null
        val unowned = challengeWeapons.filter { it.id !in unlockedWeaponIds }
        val pool = unowned.ifEmpty { challengeWeapons }
        return pool.random(rng).id
    }

    /**
     * Strictly gates the Machine Moon Base exclusive passive:
     * Returns non-null ONLY when [isInMachineMoonBase] is true AND [weaponId] is one of
     * the 3 Machine Moon Base Challenge weapons. Never activates in Story, Tower, Special Ops,
     * PvP, Arena, Clan Raid, or on Spec Ops weapons!
     */
    fun activeMmbPassiveFor(
        weaponId: String?,
        isInMachineMoonBase: Boolean,
    ): MachineMoonBaseOnlyPassiveDef? {
        if (!isInMachineMoonBase) return null
        return challengeWeaponById(weaponId)?.mmbExclusivePassive
    }

    fun selectedPerksFor(
        weaponId: String?,
        profile: PlayerProfile?,
    ): List<ChallengeWeaponPerkDef> {
        val weapon = challengeWeaponById(weaponId) ?: return emptyList()
        val chosenIds = profile?.selectedChallengeWeaponPerks?.get(weapon.id)
            ?.distinct()
            ?.filter { id -> weapon.selectablePerkPool.any { it.id == id } }
            ?.take(SELECTABLE_PERK_SLOTS)
            ?.ifEmpty { weapon.defaultSelectedPerkIds }
            ?: weapon.defaultSelectedPerkIds
        return weapon.selectablePerkPool.filter { it.id in chosenIds }.take(SELECTABLE_PERK_SLOTS)
    }

    val challengeAchievements: List<ChallengeAchievementDef> = listOf(
        ChallengeAchievementDef(
            id = "ach_mmb_challenge_first_clear",
            title = "Lunar Breaker",
            description = "Clear Machine Moon Base Boss in Grid Dungeon Challenge Mode.",
            rewardCosmeticId = TITLE_LUNAR_BREAKER,
            rewardCosmeticLabel = "Title: Lunar Breaker + Plate: Lunar Obsidian",
            isUnlocked = { p -> (p.gridDungeonChallengeClears[MACHINE_MOON_BASE_ID] ?: 0L) >= 1L },
        ),
        ChallengeAchievementDef(
            id = "ach_mmb_challenge_three_mods",
            title = "Apex Machine Sovereign",
            description = "Clear Machine Moon Base Challenge Mode with 3 active modifiers.",
            rewardCosmeticId = TITLE_MACHINE_SOVEREIGN,
            rewardCosmeticLabel = "Title: Machine Sovereign + Insignia: Lunar Apex Sigil",
            isUnlocked = { p -> (p.gridDungeonChallengeClears["${MACHINE_MOON_BASE_ID}_mod_3"] ?: 0L) >= 1L },
        ),
        ChallengeAchievementDef(
            id = "ach_mmb_challenge_armory",
            title = "Lunar Forge Collector",
            description = "Acquire at least 1 Machine Moon Base Challenge Mode weapon.",
            rewardCosmeticId = VFX_MMB_CHALLENGE_AURA,
            rewardCosmeticLabel = "VFX: Lunar Forge Overdrive Aura + Insignia",
            isUnlocked = { p -> p.unlockedMachineWeaponIds.any { isChallengeWeapon(it) } },
        ),
    )

    fun unlockedCosmeticsForChallengeClear(
        dungeonId: String,
        modifierCount: Int,
        unlockedWeaponIds: Collection<String>,
    ): List<String> = buildList {
        if (isMachineMoonBaseDungeonId(dungeonId)) {
            add(TITLE_LUNAR_BREAKER)
            add(PLATE_LUNAR_OBSIDIAN)
            add(INSIGNIA_MMB_CHALLENGE_CREST)
            add(VFX_MMB_CHALLENGE_AURA)
            if (modifierCount >= 3) {
                add(TITLE_MACHINE_SOVEREIGN)
                add(PLATE_MONDO_BREAKER)
                add(INSIGNIA_LUNAR_APEX_SIGIL)
            }
            if (unlockedWeaponIds.any { isChallengeWeapon(it) }) {
                add(VFX_MMB_CHALLENGE_AURA)
            }
        }
    }.distinct()
}
