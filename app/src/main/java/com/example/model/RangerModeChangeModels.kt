package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow

/**
 * Defines an in-battle Mode Change transformation for a Power Ranger.
 *
 * Design & Gameplay Rules:
 * - Mode Change Rangers always enter battle in their canonical Base Form.
 * - During battle, the Ranger charges their Mode Change Meter (0..100%) by attacking, using Grid
 *   Power / Weapon Abilities, and surviving enemy hits.
 * - At 100% charge, the player can activate MODE CHANGE on that Ranger's turn:
 *   1. Plays the Ranger's bespoke Mode Change Transformation Animation matching their Ranger
 *      identity and canon design (`HdRangerAnimState.MODE_TRANSFORM` + transformation VFX burst).
 *   2. Shifts their live battle sprite & portrait to [transformedSuitFormId].
 *   3. Applies the 9-stat combat shift ([atkMultiplier], [defMultiplier], [rangedAtkMultiplier],
 *      [specialAtkMultiplier], [speedDelta], [critBonusDeltaPct], [evasionBonusDeltaPct]).
 *   4. Grants an instant tactical surge ([instantBarrierPctMaxHp] shield + [instantEpRestore] EP)
 *      and swaps their 3 Core Moves to [alternateMoves] without consuming the Ranger's turn action!
 */
data class RangerModeChangeSpec(
    val rangerId: String,
    val modeName: String,
    val shortBadgeLabel: String,
    val transformedSuitFormId: String,
    val hdVariantId: String? = null,
    val transformationTitle: String,
    val transformationCallout: String,
    val transformationChoreographyDesc: String,
    val statSummaryLabel: String,
    val primaryAuraColor: Color,
    val secondaryAuraColor: Color,
    val maxCharge: Int = 100,
    val atkMultiplier: Float = 1.0f,
    val defMultiplier: Float = 1.0f,
    val rangedAtkMultiplier: Float = 1.0f,
    val rangedDefMultiplier: Float = 1.0f,
    val specialAtkMultiplier: Float = 1.0f,
    val specialDefMultiplier: Float = 1.0f,
    val speedDelta: Int = 0,
    val accuracyDelta: Int = 0,
    val critBonusDeltaPct: Int = 0,
    val evasionBonusDeltaPct: Int = 0,
    val instantBarrierPctMaxHp: Float = 0.18f,
    val instantEpRestore: Int = 20,
    val alternateMoves: List<RangerMoveDef>,
)

/**
 * Master catalog of in-battle Mode Change Rangers:
 * - Ninja Storm Green Samurai Ranger (`ninja_green` -> Super Samurai Mode)
 * - Dino Thunder Red Ranger (`dino_red` -> Super Dino Mode)
 * - Dino Thunder Black Ranger (`dino_black` -> Super Dino Mode)
 * - Dino Thunder Yellow Ranger (`dino_yellow` -> Super Dino Mode)
 * - Dino Thunder White Ranger (`dino_white` -> Super Dino Mode)
 */
object RangerModeChangeCatalog {

    const val CHARGE_ON_TURN_START: Int = 15
    const val CHARGE_ON_CORE_MOVE: Int = 30
    const val CHARGE_ON_GRID_POWER: Int = 35
    const val CHARGE_ON_WEAPON_ABILITY: Int = 40
    const val CHARGE_ON_DAMAGE_TAKEN: Int = 20

    val specsByRangerId: Map<String, RangerModeChangeSpec> = listOf(
        // =====================================================================
        // 1. NINJA STORM GREEN SAMURAI RANGER -> SUPER SAMURAI MODE
        // =====================================================================
        RangerModeChangeSpec(
            rangerId = "ninja_green",
            modeName = "Super Samurai Mode",
            shortBadgeLabel = "SUPER SAMURAI",
            transformedSuitFormId = "suit_ninja_green_super_samurai",
            hdVariantId = "suit_ninja_green_super_samurai",
            transformationTitle = "SUPER SAMURAI MODE!",
            transformationCallout = "Samurai Shield Jettison — 180° Visor Rotation!",
            transformationChoreographyDesc = "Cam unlatches and jettisons his heavy golden Samurai Shield vest in a cyclone of emerald-gold energy, unveiling his sleeveless emerald tunic with gold shoulder piping, large golden winged Samurai Wind Crest, and dark navy-charcoal chainmail undersleeves as his helmet rotates 180° to the jagged 5-point crown visor.",
            statSummaryLabel = "+28% Melee ATK • +25% Ranged ATK • +30% Special ATK • +25 SPD • +15% CRIT • +12% EVA • -10% DEF",
            primaryAuraColor = DragonEmerald,
            secondaryAuraColor = MorphinGold,
            atkMultiplier = 1.28f,
            defMultiplier = 0.90f,
            rangedAtkMultiplier = 1.25f,
            rangedDefMultiplier = 0.92f,
            specialAtkMultiplier = 1.30f,
            specialDefMultiplier = 1.05f,
            speedDelta = 25,
            accuracyDelta = 6,
            critBonusDeltaPct = 15,
            evasionBonusDeltaPct = 12,
            instantBarrierPctMaxHp = 0.20f,
            instantEpRestore = 25,
            alternateMoves = listOf(
                RangerMoveDef(
                    id = "ninja_green_super_m0",
                    slotIndex = 0,
                    name = "Super Samurai Saber Blitz",
                    style = MoveStyle.MELEE,
                    range = MoveRange.MELEE_FRONT,
                    epCost = 0,
                    epGain = 18,
                    multiplier = 1.36f,
                    hitCount = 4,
                    armorIgnorePct = 0.22f,
                    critBonusPct = 16,
                    description = "Unburdened by heavy chest armor, Cam blurs across the grid for a 4-hit high-velocity Samurai Saber combo that pierces 22% DEF.",
                ),
                RangerMoveDef(
                    id = "ninja_green_super_m1",
                    slotIndex = 1,
                    name = "Cyclone Wind Crest Wave",
                    style = MoveStyle.RANGED,
                    range = MoveRange.RANGED_ROW,
                    epCost = 20,
                    epGain = 0,
                    multiplier = 1.72f,
                    hitCount = 3,
                    statusEffect = StatusEffectType.ARMOR_BREAK,
                    statusDuration = 2,
                    armorIgnorePct = 0.25f,
                    critBonusPct = 18,
                    description = "Fires twin emerald-gold winged Wind Crest shockwaves along the lane, striking 3 times and inflicting Armor Break.",
                ),
                RangerMoveDef(
                    id = "ninja_green_super_m2",
                    slotIndex = 2,
                    name = "Lightning Sabre Hurricane",
                    style = MoveStyle.MELEE,
                    range = MoveRange.ALL_ENEMIES,
                    epCost = 35,
                    epGain = 0,
                    multiplier = 2.28f,
                    hitCount = 5,
                    isGridPower = true,
                    gridPowerVfxStyle = GridPowerVfxStyle.SAMURAI_SHREDDER,
                    statusEffect = StatusEffectType.STUN,
                    statusDuration = 1,
                    teamBuffStatus = StatusEffectType.EVASION_UP,
                    teamBuffDuration = 2,
                    teamBarrierPercent = 0.16f,
                    critBonusPct = 24,
                    armorIgnorePct = 0.35f,
                    description = "Ascends in a roaring emerald-gold cyclone and cleaves all enemies with a 5-hit airborne Super Samurai saber storm.",
                ),
            ),
        ),

        // =====================================================================
        // 2. DINO THUNDER RED RANGER -> SUPER DINO MODE
        // =====================================================================
        RangerModeChangeSpec(
            rangerId = "dino_red",
            modeName = "Super Dino Mode",
            shortBadgeLabel = "SUPER DINO",
            transformedSuitFormId = "suit_dino_red_super",
            hdVariantId = "suit_dino_red_super",
            transformationTitle = "SUPER DINO MODE!",
            transformationCallout = "Super Dino Mode — Bio-Spike Unleashed!",
            transformationChoreographyDesc = "Conner activates the ferocious prehistoric bio-energy dormant within his Dino Gem, causing razor-sharp white-enamel spikes to burst from his shoulders, forearms, and calves while crimson lightning arcs around his silhouette.",
            statSummaryLabel = "+32% Melee ATK • +20% Special ATK • +15 SPD • +18% CRIT • +15% Armor Pierce",
            primaryAuraColor = RangerCrimson,
            secondaryAuraColor = MorphinGold,
            atkMultiplier = 1.32f,
            defMultiplier = 1.05f,
            rangedAtkMultiplier = 1.10f,
            rangedDefMultiplier = 1.00f,
            specialAtkMultiplier = 1.20f,
            specialDefMultiplier = 1.05f,
            speedDelta = 15,
            accuracyDelta = 5,
            critBonusDeltaPct = 18,
            evasionBonusDeltaPct = 8,
            instantBarrierPctMaxHp = 0.18f,
            instantEpRestore = 20,
            alternateMoves = listOf(
                RangerMoveDef(
                    id = "dino_red_super_m0",
                    slotIndex = 0,
                    name = "Super Dino Tyranno Slasher",
                    style = MoveStyle.MELEE,
                    range = MoveRange.MELEE_FRONT,
                    epCost = 0,
                    epGain = 18,
                    multiplier = 1.38f,
                    hitCount = 3,
                    armorIgnorePct = 0.25f,
                    critBonusPct = 15,
                    description = "Conner unleashes spiked arm bludgeons and Tyranno Staff slashes with immense brute dinosaur power.",
                ),
                RangerMoveDef(
                    id = "dino_red_super_m1",
                    slotIndex = 1,
                    name = "Crimson Bio-Spike Burst",
                    style = MoveStyle.MELEE,
                    range = MoveRange.MELEE_PIERCE,
                    epCost = 20,
                    epGain = 0,
                    multiplier = 1.76f,
                    hitCount = 2,
                    statusEffect = StatusEffectType.ARMOR_BREAK,
                    statusDuration = 2,
                    armorIgnorePct = 0.30f,
                    critBonusPct = 18,
                    description = "Pierces through the frontline with glowing red bio-spikes, shattering defenses and tearing through the lane.",
                ),
                RangerMoveDef(
                    id = "dino_red_super_m2",
                    slotIndex = 2,
                    name = "Super Dino Tyranno Eruption",
                    style = MoveStyle.MELEE,
                    range = MoveRange.ALL_ENEMIES,
                    epCost = 35,
                    epGain = 0,
                    multiplier = 2.30f,
                    hitCount = 4,
                    isGridPower = true,
                    gridPowerVfxStyle = GridPowerVfxStyle.TYRANNO_FLARE,
                    statusEffect = StatusEffectType.BURN,
                    statusDuration = 2,
                    teamBuffStatus = StatusEffectType.ATK_UP,
                    teamBuffDuration = 2,
                    critBonusPct = 25,
                    armorIgnorePct = 0.30f,
                    description = "Roars with primordial fury, unleashing a catastrophic crimson volcanic eruption across all enemies.",
                ),
            ),
        ),

        // =====================================================================
        // 3. DINO THUNDER BLACK RANGER -> SUPER DINO MODE
        // =====================================================================
        RangerModeChangeSpec(
            rangerId = "dino_black",
            modeName = "Super Dino Mode",
            shortBadgeLabel = "SUPER DINO",
            transformedSuitFormId = "suit_dino_black_super",
            hdVariantId = "suit_dino_black_super",
            transformationTitle = "SUPER DINO MODE!",
            transformationCallout = "Ancient Brachio Bio-Spike Surge!",
            transformationChoreographyDesc = "Tommy taps the veteran Brachio Dino Gem, erupting with ancient black-and-gold aura as sharp bio-spikes form on his shoulders and vambraces, amplifying his battlefield endurance and crushing impact.",
            statSummaryLabel = "+25% Melee ATK • +22% DEF • +18% Special DEF • +10 SPD • +12% CRIT • +18% Max HP Barrier",
            primaryAuraColor = MorphinGold,
            secondaryAuraColor = Color.White,
            atkMultiplier = 1.25f,
            defMultiplier = 1.22f,
            rangedAtkMultiplier = 1.08f,
            rangedDefMultiplier = 1.15f,
            specialAtkMultiplier = 1.18f,
            specialDefMultiplier = 1.18f,
            speedDelta = 10,
            accuracyDelta = 8,
            critBonusDeltaPct = 12,
            evasionBonusDeltaPct = 6,
            instantBarrierPctMaxHp = 0.22f,
            instantEpRestore = 20,
            alternateMoves = listOf(
                RangerMoveDef(
                    id = "dino_black_super_m0",
                    slotIndex = 0,
                    name = "Super Dino Brachio Slash",
                    style = MoveStyle.MELEE,
                    range = MoveRange.MELEE_FRONT,
                    epCost = 0,
                    epGain = 18,
                    multiplier = 1.35f,
                    hitCount = 2,
                    armorIgnorePct = 0.20f,
                    critBonusPct = 12,
                    description = "Tommy drives the Brachio Staff with bio-energy spikes, crushing through enemy armor.",
                ),
                RangerMoveDef(
                    id = "dino_black_super_m1",
                    slotIndex = 1,
                    name = "Super Dino Earth Quake",
                    style = MoveStyle.MELEE,
                    range = MoveRange.RANGED_COLUMN,
                    epCost = 22,
                    epGain = 0,
                    multiplier = 1.68f,
                    hitCount = 2,
                    statusEffect = StatusEffectType.STUN,
                    statusDuration = 1,
                    armorIgnorePct = 0.25f,
                    description = "Slams the Brachio Staff into the floor, detonating a jagged seismic fissure through the target column.",
                ),
                RangerMoveDef(
                    id = "dino_black_super_m2",
                    slotIndex = 2,
                    name = "Brachio Ancient Sovereign",
                    style = MoveStyle.SUPPORT,
                    range = MoveRange.ALLY_ALL,
                    epCost = 35,
                    epGain = 0,
                    multiplier = 0f,
                    isGridPower = true,
                    gridPowerVfxStyle = GridPowerVfxStyle.BRACHIO_QUAKE,
                    teamBuffStatus = StatusEffectType.DEF_UP,
                    teamBuffDuration = 3,
                    teamBarrierPercent = 0.22f,
                    teamEpBonus = 15,
                    description = "Channels prehistoric master aura, shielding all allies with defensive hardening and replenishing 15 EP.",
                ),
            ),
        ),

        // =====================================================================
        // 4. DINO THUNDER YELLOW RANGER -> SUPER DINO MODE
        // =====================================================================
        RangerModeChangeSpec(
            rangerId = "dino_yellow",
            modeName = "Super Dino Mode",
            shortBadgeLabel = "SUPER DINO",
            transformedSuitFormId = "suit_dino_yellow_super",
            hdVariantId = "suit_dino_yellow_super",
            transformationTitle = "SUPER DINO MODE!",
            transformationCallout = "Ptera Aerial Bio-Spikes Awaken!",
            transformationChoreographyDesc = "Kira channels high-frequency sonic resonance through her Ptera Dino Gem, extending translucent sonic wing-blades and razor bio-spikes as her agility reaches apex predator velocity.",
            statSummaryLabel = "+26% Melee ATK • +28% Ranged ATK • +28 SPD • +20% CRIT • +18% EVA",
            primaryAuraColor = RangerYellow,
            secondaryAuraColor = CyberCyan,
            atkMultiplier = 1.26f,
            defMultiplier = 0.94f,
            rangedAtkMultiplier = 1.28f,
            rangedDefMultiplier = 0.95f,
            specialAtkMultiplier = 1.24f,
            specialDefMultiplier = 1.05f,
            speedDelta = 28,
            accuracyDelta = 10,
            critBonusDeltaPct = 20,
            evasionBonusDeltaPct = 18,
            instantBarrierPctMaxHp = 0.16f,
            instantEpRestore = 22,
            alternateMoves = listOf(
                RangerMoveDef(
                    id = "dino_yellow_super_m0",
                    slotIndex = 0,
                    name = "Super Dino Ptera Talon",
                    style = MoveStyle.MELEE,
                    range = MoveRange.MELEE_FRONT,
                    epCost = 0,
                    epGain = 18,
                    multiplier = 1.34f,
                    hitCount = 3,
                    critBonusPct = 20,
                    description = "Kira strikes at blinding speed with extended bio-energy wing daggers and razor talons.",
                ),
                RangerMoveDef(
                    id = "dino_yellow_super_m1",
                    slotIndex = 1,
                    name = "Sonic Ptera Tempest",
                    style = MoveStyle.RANGED,
                    range = MoveRange.RANGED_ROW,
                    epCost = 20,
                    epGain = 0,
                    multiplier = 1.70f,
                    hitCount = 3,
                    statusEffect = StatusEffectType.ACCURACY_DOWN,
                    statusDuration = 2,
                    critBonusPct = 18,
                    description = "Blasts high-frequency acoustic shockwaves across the lane, disorienting target accuracy.",
                ),
                RangerMoveDef(
                    id = "dino_yellow_super_m2",
                    slotIndex = 2,
                    name = "Super Dino Sonic Screamer",
                    style = MoveStyle.RANGED,
                    range = MoveRange.ALL_ENEMIES,
                    epCost = 35,
                    epGain = 0,
                    multiplier = 2.20f,
                    hitCount = 4,
                    isGridPower = true,
                    gridPowerVfxStyle = GridPowerVfxStyle.SONIC_SCREAM,
                    statusEffect = StatusEffectType.WEAKEN,
                    statusDuration = 2,
                    teamBuffStatus = StatusEffectType.EVASION_UP,
                    teamBuffDuration = 2,
                    critBonusPct = 22,
                    description = "Unleashes an overwhelming supersonic cry that deafens all enemies, weakening their attacks.",
                ),
            ),
        ),

        // =====================================================================
        // 5. DINO THUNDER WHITE RANGER -> SUPER DINO MODE
        // =====================================================================
        RangerModeChangeSpec(
            rangerId = "dino_white",
            modeName = "Super Dino Mode",
            shortBadgeLabel = "SUPER DINO",
            transformedSuitFormId = "suit_dino_white_super",
            hdVariantId = "suit_dino_white_super",
            transformationTitle = "SUPER DINO MODE!",
            transformationCallout = "White Drago Bio-Quill Sovereign!",
            transformationChoreographyDesc = "Trent detonates pure Drago power, causing prominent white crystalline quills and jagged shoulder spikes to erupt with brilliant snow-white and obsidian lightning, pushing speed and precision to terrifying heights.",
            statSummaryLabel = "+34% Melee ATK • +30% Ranged ATK • +32% Special ATK • +30 SPD • +24% CRIT • +28% Armor Pierce",
            primaryAuraColor = Color.White,
            secondaryAuraColor = RangerCrimson,
            atkMultiplier = 1.34f,
            defMultiplier = 0.96f,
            rangedAtkMultiplier = 1.30f,
            rangedDefMultiplier = 0.98f,
            specialAtkMultiplier = 1.32f,
            specialDefMultiplier = 1.08f,
            speedDelta = 30,
            accuracyDelta = 12,
            critBonusDeltaPct = 24,
            evasionBonusDeltaPct = 16,
            instantBarrierPctMaxHp = 0.18f,
            instantEpRestore = 24,
            alternateMoves = listOf(
                RangerMoveDef(
                    id = "dino_white_super_m0",
                    slotIndex = 0,
                    name = "Super Dino Drago Feather Slash",
                    style = MoveStyle.MELEE,
                    range = MoveRange.MELEE_FRONT,
                    epCost = 0,
                    epGain = 18,
                    multiplier = 1.40f,
                    hitCount = 4,
                    armorIgnorePct = 0.28f,
                    critBonusPct = 20,
                    description = "Trent blurs with lethal Drago Sword strikes and hardened spike wings, slicing through 28% DEF.",
                ),
                RangerMoveDef(
                    id = "dino_white_super_m1",
                    slotIndex = 1,
                    name = "Laser Arrow Drago Quills",
                    style = MoveStyle.RANGED,
                    range = MoveRange.RANGED_ANY,
                    epCost = 22,
                    epGain = 0,
                    multiplier = 1.78f,
                    hitCount = 3,
                    statusEffect = StatusEffectType.ARMOR_BREAK,
                    statusDuration = 2,
                    critBonusPct = 22,
                    description = "Snipes any target with high-velocity crystalline energy quills, fracturing their defense.",
                ),
                RangerMoveDef(
                    id = "dino_white_super_m2",
                    slotIndex = 2,
                    name = "White Drago Supernova",
                    style = MoveStyle.MELEE,
                    range = MoveRange.ALL_ENEMIES,
                    epCost = 35,
                    epGain = 0,
                    multiplier = 2.35f,
                    hitCount = 5,
                    isGridPower = true,
                    gridPowerVfxStyle = GridPowerVfxStyle.DRAGO_QUILLS,
                    statusEffect = StatusEffectType.BURN,
                    statusDuration = 2,
                    teamBuffStatus = StatusEffectType.ATK_UP,
                    teamBuffDuration = 2,
                    critBonusPct = 28,
                    armorIgnorePct = 0.32f,
                    description = "Ascends with gleaming spike wings and detonates a blinding white supernova across the entire enemy grid.",
                ),
            ),
        ),
    ).associateBy { it.rangerId }

    val allSpecs: List<RangerModeChangeSpec>
        get() = specsByRangerId.values.toList()

    val modeChangeSuitFormIds: Set<String> = specsByRangerId.values.map { it.transformedSuitFormId }.toSet()

    fun specFor(rangerId: String): RangerModeChangeSpec? = specsByRangerId[rangerId]

    fun hasModeChange(rangerId: String): Boolean = specsByRangerId.containsKey(rangerId)

    fun isModeChangeSuitForm(suitFormId: String?): Boolean =
        suitFormId != null && modeChangeSuitFormIds.contains(suitFormId)
}
