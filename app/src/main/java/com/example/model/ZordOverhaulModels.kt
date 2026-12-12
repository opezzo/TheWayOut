package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.hd2d.ZordComponentVisualCategory
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.abs

/**
 * Tactical Move Classification System for Zord & Megazord combat.
 * Quick defeats Heavy, Heavy defeats Guard, Guard defeats Quick.
 * Matching classifications yield a Neutral clash.
 */
enum class ZordMoveClassification(
    val label: String,
    val shortLabel: String,
    val countersLabel: String,
    val accentColor: Color,
    val summary: String,
) {
    QUICK(
        label = "Quick",
        shortLabel = "QCK",
        countersLabel = "Defeats Heavy",
        accentColor = CyberCyan,
        summary = "High-tempo intercept strikes that outspeed Heavy maneuvers; countered by Guard.",
    ),
    HEAVY(
        label = "Heavy",
        shortLabel = "HVY",
        countersLabel = "Defeats Guard",
        accentColor = RangerCrimson,
        summary = "High-impact blows and artillery salvos that shatter Guard postures; outpaced by Quick.",
    ),
    GUARD(
        label = "Guard",
        shortLabel = "GRD",
        countersLabel = "Defeats Quick",
        accentColor = MorphinGold,
        summary = "Armored bracing, clamps, and shield counters that punish Quick rushes; broken by Heavy.",
    );

    fun defeats(other: ZordMoveClassification): Boolean = when (this) {
        QUICK -> other == HEAVY
        HEAVY -> other == GUARD
        GUARD -> other == QUICK
    }
}

enum class ZordMatchupOutcome(
    val label: String,
    val shortBadge: String,
    val damageMultiplier: Float,
    val staggerGain: Int,
    val energyGainBonus: Int,
    val incomingDamageMultiplier: Float,
    val componentStressRisk: Int,
    val accentColor: Color,
) {
    ADVANTAGE(
        label = "Advantage",
        shortBadge = "ADV",
        damageMultiplier = 1.26f,
        staggerGain = 30,
        energyGainBonus = 12,
        incomingDamageMultiplier = 0.80f,
        componentStressRisk = 0,
        accentColor = DragonEmerald,
    ),
    NEUTRAL(
        label = "Neutral Clash",
        shortBadge = "EVEN",
        damageMultiplier = 1.00f,
        staggerGain = 16,
        energyGainBonus = 6,
        incomingDamageMultiplier = 1.00f,
        componentStressRisk = 1,
        accentColor = MorphinGold,
    ),
    DISADVANTAGE(
        label = "Countered",
        shortBadge = "WEAK",
        damageMultiplier = 0.78f,
        staggerGain = 8,
        energyGainBonus = 0,
        incomingDamageMultiplier = 1.22f,
        componentStressRisk = 2,
        accentColor = DangerRed,
    ),
}

object ZordMatchupEngine {
    fun evaluate(
        playerClass: ZordMoveClassification,
        enemyClass: ZordMoveClassification,
    ): ZordMatchupOutcome = when {
        playerClass.defeats(enemyClass) -> ZordMatchupOutcome.ADVANTAGE
        enemyClass.defeats(playerClass) -> ZordMatchupOutcome.DISADVANTAGE
        else -> ZordMatchupOutcome.NEUTRAL
    }
}

/**
 * Legacy-compatible role buckets for Megazords (4 moves) and Individual Zords (3 moves).
 */
enum class MegazordActionCategory(
    val actionKey: String,
    val label: String,
    val shortLabel: String,
    val energyCost: Int,
    val baseEnergyGain: Int,
    val accentColor: Color,
) {
    PHYSICAL_ATTACK("physical", "Physical Attack", "PHYSICAL", energyCost = 0, baseEnergyGain = 24, accentColor = DragonEmerald),
    SPECIAL_ATTACK("special", "Special Attack", "SPECIAL", energyCost = 45, baseEnergyGain = 0, accentColor = RangerCrimson),
    DEFENSE("defense", "Defense Systems", "DEFENSE", energyCost = 15, baseEnergyGain = 10, accentColor = CyberCyan),
    FINISHER("finisher", "Megazord Finisher", "FINISHER", energyCost = 100, baseEnergyGain = 0, accentColor = MorphinGold),
}

enum class ZordMoveSlotRole(val label: String, val accentColor: Color) {
    STANDARD("Standard", DragonEmerald),
    SPECIAL("Special", ShadowViolet),
    DEFENSE("Defense", CyberCyan),
    SIGNATURE("Signature", RangerCrimson),
    FINISHER("Finisher", MorphinGold),
}

/**
 * Unified Zord/Megazord move definition. Every move carries a mandatory [classification].
 */
data class ZordCombatMoveDef(
    val actionKey: String,
    val name: String,
    val role: ZordMoveSlotRole,
    val classification: ZordMoveClassification,
    val damageCategory: DamageCategory,
    val energyCost: Int,
    val baseEnergyGain: Int,
    val multiplier: Float,
    val shieldPercent: Float = 0f,
    val stabilizesComponent: Boolean = false,
    val inflictsBurn: Boolean = false,
    val breaksGuard: Boolean = false,
    val armorPiercePct: Float = 0f,
    val description: String,
    val megazordCategory: MegazordActionCategory? = null,
)

/**
 * Unified combat profile distinguishing Individual Zords (strictly 3 moves, 2 of 3 classifications, 80 EN Cap)
 * from Combined Megazords & Rank-100 Combinations (strictly 4 moves, all 3 classifications, 120 EN Cap).
 */
data class ZordCombatProfile(
    val zordId: String,
    val isMegazord: Boolean,
    val maxEnergy: Int,
    val moves: List<ZordCombatMoveDef>,
    val missingClassificationReason: String?,
) {
    val availableClassifications: Set<ZordMoveClassification>
        get() = moves.map { it.classification }.toSet()

    val moveCount: Int
        get() = moves.size

    fun moveForActionKey(actionKey: String): ZordCombatMoveDef? {
        val key = actionKey.lowercase()
        return moves.find { it.actionKey.lowercase() == key }
            ?: when (key) {
                "move_0", "physical", "primary", "melee" -> moves.firstOrNull()
                "move_1", "secondary" -> moves.getOrNull(1)
                "move_2", "signature", "special", "beam" -> if (isMegazord) moves.getOrNull(1) else moves.getOrNull(2)
                "move_3", "finisher" -> moves.lastOrNull()
                "defense" -> moves.find { it.role == ZordMoveSlotRole.DEFENSE || it.megazordCategory == MegazordActionCategory.DEFENSE }
                else -> moves.firstOrNull()
            }
    }
}

object ZordCombatReworkCatalog {
    const val INDIVIDUAL_ZORD_MAX_ENERGY = 80
    const val MEGAZORD_MAX_ENERGY = 120

    private fun individual(
        zordId: String,
        missingReason: String,
        move1: ZordCombatMoveDef,
        move2: ZordCombatMoveDef,
        move3: ZordCombatMoveDef,
    ): ZordCombatProfile = ZordCombatProfile(
        zordId = zordId,
        isMegazord = false,
        maxEnergy = INDIVIDUAL_ZORD_MAX_ENERGY,
        moves = listOf(move1, move2, move3),
        missingClassificationReason = missingReason,
    )

    private fun megazord(
        zordId: String,
        physClass: ZordMoveClassification,
        physName: String,
        physMult: Float,
        physDesc: String,
        specClass: ZordMoveClassification,
        specName: String,
        specMult: Float,
        specDesc: String,
        defClass: ZordMoveClassification,
        defName: String,
        defDesc: String,
        finClass: ZordMoveClassification,
        finName: String,
        finMult: Float,
        finDesc: String,
    ): ZordCombatProfile = ZordCombatProfile(
        zordId = zordId,
        isMegazord = true,
        maxEnergy = MEGAZORD_MAX_ENERGY,
        moves = listOf(
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.PHYSICAL_ATTACK.actionKey,
                name = physName,
                role = ZordMoveSlotRole.STANDARD,
                classification = physClass,
                damageCategory = DamageCategory.MELEE,
                energyCost = MegazordActionCategory.PHYSICAL_ATTACK.energyCost,
                baseEnergyGain = MegazordActionCategory.PHYSICAL_ATTACK.baseEnergyGain,
                multiplier = physMult,
                breaksGuard = true,
                description = physDesc,
                megazordCategory = MegazordActionCategory.PHYSICAL_ATTACK,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.SPECIAL_ATTACK.actionKey,
                name = specName,
                role = ZordMoveSlotRole.SPECIAL,
                classification = specClass,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = MegazordActionCategory.SPECIAL_ATTACK.energyCost,
                baseEnergyGain = MegazordActionCategory.SPECIAL_ATTACK.baseEnergyGain,
                multiplier = specMult,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.12f,
                description = specDesc,
                megazordCategory = MegazordActionCategory.SPECIAL_ATTACK,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.DEFENSE.actionKey,
                name = defName,
                role = ZordMoveSlotRole.DEFENSE,
                classification = defClass,
                damageCategory = DamageCategory.MELEE,
                energyCost = MegazordActionCategory.DEFENSE.energyCost,
                baseEnergyGain = MegazordActionCategory.DEFENSE.baseEnergyGain,
                multiplier = 0.40f,
                shieldPercent = 0.24f,
                stabilizesComponent = true,
                description = defDesc,
                megazordCategory = MegazordActionCategory.DEFENSE,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.FINISHER.actionKey,
                name = finName,
                role = ZordMoveSlotRole.FINISHER,
                classification = finClass,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = MegazordActionCategory.FINISHER.energyCost,
                baseEnergyGain = MegazordActionCategory.FINISHER.baseEnergyGain,
                multiplier = finMult,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.18f,
                description = finDesc,
                megazordCategory = MegazordActionCategory.FINISHER,
            ),
        ),
        missingClassificationReason = null,
    )

    private val profiles: Map<String, ZordCombatProfile> = listOf(
        // === 11 INDIVIDUAL ZORDS (Strictly 3 Moves, Strictly 2 of 3 Classifications, 80 EN Cap) ===
        individual(
            zordId = "zord_white_falcon",
            missingReason = "Lacks Guard: lightweight aerial avionics cannot anchor into static heavy defense.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Falcon Talon Swoop",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.12f,
                breaksGuard = true,
                description = "High-velocity diving talon strike backed by Ninja White Light.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "White Feather Volley",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.RANGED,
                energyCost = 18,
                baseEnergyGain = 0,
                multiplier = 1.54f,
                description = "Rapid-fire wingtip micro-rockets shredding agile Kaiju flanks.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Wingtip Dual-Missile Barrage",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.14f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Unloads twin heavy crimson missile pods in a searing strafing run.",
            ),
        ),
        individual(
            zordId = "zord_dragonzord",
            missingReason = "Lacks Quick: massive Godzilla-class chassis focuses on crushing power and armored scales.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Steel Drill Tail Slam",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.15f,
                breaksGuard = true,
                description = "Swings the armored drill tail to smash Kaiju stances.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Harbor Scale Aegis",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 16,
                baseEnergyGain = 8,
                multiplier = 0.44f,
                shieldPercent = 0.20f,
                stabilizesComponent = true,
                description = "Hardens sub-aquatic scales (+20% Shield) and stabilizes the weakest system.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Finger Missile Salvo",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.16f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Unleashes Dragonzord's iconic 10-tube heavy finger missile detonation.",
            ),
        ),
        individual(
            zordId = "zord_crimson_beetle",
            missingReason = "Lacks Guard: aggressive rhinoceros-beetle striker sacrifices shield bracing for momentum.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Hexapod Horn Lunge",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.14f,
                description = "Six-legged scarlet rush darting inside Kaiju reach.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Crimson Horn Ram",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.MELEE,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.60f,
                breaksGuard = true,
                description = "Rocket-boosted rhinoceros horn thrust piercing giant armor.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Twin Thunder Laser Overdrive",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.20f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Discharges dorsal crimson thunder cannons to overload enemy defenses.",
            ),
        ),
        individual(
            zordId = "zord_navy_beetle",
            missingReason = "Lacks Quick: heavy stag-beetle artillery tank favors clamping holds and siege barrages.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Navy Stag Pincer Clamp",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.10f,
                shieldPercent = 0.10f,
                breaksGuard = true,
                description = "Locks target appendages with serrated gold mandibles while raising guard.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Cobalt Carapace Lock",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 16,
                baseEnergyGain = 8,
                multiplier = 0.42f,
                shieldPercent = 0.22f,
                stabilizesComponent = true,
                description = "Seals dorsal navy elytra (+22% Shield) and cools stressed siege joints.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Megavolt Dorsal Siege",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.14f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Fires dual cobalt lightning artillery salvos from braced dorsal turrets.",
            ),
        ),
        individual(
            zordId = "zord_turbo_red_lightning",
            missingReason = "Lacks Guard: streamlined hyper-speed sports chassis sacrifices heavy armor plating.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Nitro Fender Drift",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.14f,
                description = "Blistering high-speed ram off a redline Turbo drift.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Redline Exhaust Burst",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.RANGED,
                energyCost = 18,
                baseEnergyGain = 0,
                multiplier = 1.52f,
                description = "Searing twin-pipe thermal burst fired mid-slalom.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Headlight Plasma Overdrive",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.14f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Twin headlamp plasma emitters fire blinding high-heat beams.",
            ),
        ),
        individual(
            zordId = "zord_turbo_mountain_blaster",
            missingReason = "Lacks Quick: off-road 4x4 truck relies on bullbar impacts and rugged suspension bracing.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Bullbar 4x4 Crush",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.14f,
                breaksGuard = true,
                description = "Heavy cobalt truck bumper slam with all-terrain torque.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "All-Terrain Suspension Brace",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 16,
                baseEnergyGain = 8,
                multiplier = 0.40f,
                shieldPercent = 0.20f,
                stabilizesComponent = true,
                description = "Locks 4x4 hydraulics (+20% Shield) and resets axle stress.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Siren Turret Seismic Volley",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.10f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Anchors all-terrain brakes and unleashes roof siren cannon fire.",
            ),
        ),
        individual(
            zordId = "zord_turbo_desert_thunder",
            missingReason = "Lacks Quick: heavy 6x6 rescue rig focuses on defensive bulkheads and rail artillery.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "6x6 Axle Plow",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.12f,
                shieldPercent = 0.10f,
                breaksGuard = true,
                description = "Unstoppable emerald rescue rig brace-ram through enemy lines.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Bulkhead Siege Ram",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.MELEE,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.56f,
                breaksGuard = true,
                description = "High-tonnage armored bulkhead smash crushing defensive stances.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Desert Rail Cannon Blast",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.RANGED,
                energyCost = 38,
                baseEnergyGain = 0,
                multiplier = 2.08f,
                shieldPercent = 0.16f,
                inflictsBurn = true,
                description = "Braces armored chassis (+16% Shield) while firing the heavy siege rail cannon.",
            ),
        ),
        individual(
            zordId = "zord_turbo_dune_star",
            missingReason = "Lacks Heavy: lightweight desert rally buggy trades raw crushing mass for speed and counters.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Sandstorm Buggy Tackle",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.14f,
                description = "Kicks up blinding desert grit in an agile flank impact.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Roll-Cage Evasive Drift",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 15,
                baseEnergyGain = 8,
                multiplier = 0.45f,
                shieldPercent = 0.18f,
                stabilizesComponent = true,
                description = "Duneslide deflection maneuver (+18% Shield) cooling turbine intakes.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Solar Foglight Flash-Beam",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.12f,
                inflictsBurn = true,
                description = "Dazzling amber foglight array blinds and sears Kaiju optics at speed.",
            ),
        ),
        individual(
            zordId = "zord_turbo_wind_chaser",
            missingReason = "Lacks Heavy: ultra-lightweight aero coupe relies on slipstream blitzes and counter-guards.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Slipstream Aero Clip",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.14f,
                description = "Mach-speed rose coupe pass shearing target stabilizers.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Twin-Pylon Wind Cutter",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.RANGED,
                energyCost = 18,
                baseEnergyGain = 0,
                multiplier = 1.54f,
                description = "Razor-thin aerodynamic blades sliced from twin rear spoilers.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Wind Chaser Sonic Pulse",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.10f,
                shieldPercent = 0.15f,
                breaksGuard = true,
                description = "Generates a defensive sonic barrier (+15% Shield) before blasting shockwaves.",
            ),
        ),
        individual(
            zordId = "zord_robo_racer",
            missingReason = "Lacks Heavy: law-enforcement containment frame favors riot shielding and rapid verdict fire.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Synergizer Shield Bash",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.12f,
                shieldPercent = 0.10f,
                breaksGuard = true,
                description = "Riot-shield strike disrupting giant aggressor balance.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Patrol Barrier Protocol",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 16,
                baseEnergyGain = 8,
                multiplier = 0.44f,
                shieldPercent = 0.22f,
                stabilizesComponent = true,
                description = "Deploys Centurion riot barrier (+22% Shield) and steadies sirens.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Robo Blaster Siren Verdict",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.RANGED,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.15f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Quick-draws the oversized Robo Blaster for an intergalactic verdict beam.",
            ),
        ),
        individual(
            zordId = "zord_samurai_star",
            missingReason = "Lacks Guard: single-pilot transforming Samurai Star focuses on aerial velocity and rotor strikes.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Samurai Rotor Slash",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.15f,
                breaksGuard = true,
                description = "High-RPM emerald rotor blade strike slicing giant enemy plating.",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Twin Nose Laser Dive",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.RANGED,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.58f,
                breaksGuard = true,
                description = "Heavy diving laser bombardment transforming mid-flight.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Samurai Star Chopper Barrage",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.18f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Unleashes spinning shuriken-rotor fire and twin emerald nose lasers.",
            ),
        ),
        individual(
            zordId = "zord_red_dragon_thunder",
            missingReason = "Lacks Guard in Dragon Form: celestial aerial striker relies on serpentine speed and scorching flame breath — shift to Warrior Mode for Guard!",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Coiling Dragon Claw",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = 1.18f,
                armorPiercePct = 0.10f,
                description = "Sweeps downward with articulated crimson-gold talons in serpentine flight (+20 EN).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Celestial Dragon Fire Breath",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.66f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Breathes a roaring crimson thunder-flame stream that shatters Guard and inflicts Burn.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Red Dragon Thunder Tempest",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.26f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.18f,
                description = "Coils around the battlefield in blazing golden thunder before diving through giant enemies!",
            ),
        ),
        individual(
            zordId = "zord_tor_shuttle",
            missingReason = "Lacks Quick in Shuttle Carrier Mode: colossal tortoise carrier chassis relies on impenetrable hexagonal shell plating and heavy horn cannon bombardment — transform into Battle Mode for full 4-move Megazord combat rules!",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Heavy Tread Tremor",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 16,
                multiplier = 1.18f,
                shieldPercent = 0.14f,
                description = "Advances on armored carrier treads while bracing hexagonal shell plates (+14% Shield & +Energy by Clash).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Hexagonal Shell Fortress Lock",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 18,
                baseEnergyGain = 0,
                multiplier = 1.54f,
                shieldPercent = 0.24f,
                stabilizesComponent = true,
                description = "Retracts into its emerald tortoise carapace (+24% Shield, stabilizes stressed components, and repels impact).",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Twin Horn Cannon Bombardment",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.RANGED,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.24f,
                breaksGuard = true,
                armorPiercePct = 0.20f,
                description = "Unleashes a thunderous synchronized artillery salvo from Tor's twin lateral cannons and cranial horn laser!",
            ),
        ),
        megazord(
            zordId = "zord_artillatron",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Artillery Pincer Crush",
            physMult = 1.26f,
            physDesc = "Slams Artillatron's heavy left claw and armored six-wheel axles into giant foes (+Energy by Clash).",
            specClass = ZordMoveClassification.QUICK,
            specName = "Rotary Gatling Salvo",
            specMult = 2.18f,
            specDesc = "Unleashes a rapid six-barrel rotary gatling and bay-turret storm that pierces armor and inflicts Burn.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Armored Bay Bulkhead Lock",
            defDesc = "Seals all numbered Turbo hangar bays behind reinforced armor plating (+24% Shield & stabilizes systems).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Artillatron Heavy Convoy Barrage!",
            finMult = 3.55f,
            finDesc = "Unlocks all turret batteries and fires a devastating Turbo artillery barrage across the skyline!",
        ),
        megazord(
            zordId = "zord_pyramidas",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Golden Pyramid Crush",
            physMult = 1.32f,
            physDesc = "Channels ancient golden Zeo mass into a crushing titan slam (+Energy by Clash).",
            specClass = ZordMoveClassification.QUICK,
            specName = "Crimson Prism Zeo Beam",
            specMult = 2.28f,
            specDesc = "Fires blinding crimson-gold Zeo lightning from Pyramidas's central chest prism (Burn & Pierce).",
            defClass = ZordMoveClassification.GUARD,
            defName = "Ancient Pyramid Aegis",
            defDesc = "Projects an impenetrable golden Zeo pyramid barrier (+26% Shield & cools reactor systems).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Pyramidas Golden Lightning Storm!",
            finMult = 3.72f,
            finDesc = "Summons a colossal golden Zeo lightning maelstrom that obliterates giant defenses!",
        ),
        individual(
            zordId = "zord_max_solarzord",
            missingReason = "Lacks Guard in Space Shuttle Mode: supersonic orbital shuttle chassis prioritizes high-velocity strafing and solar beam barrages — transform into Warrior Mode for full 4-move Megazord combat rules!",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Orbital Shuttle Ion Pass",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.RANGED,
                energyCost = 0,
                baseEnergyGain = 18,
                multiplier = 1.22f,
                armorPiercePct = 0.12f,
                description = "Supersonic Lightspeed flyby strafing enemy plating with ion thrusters (+Energy by Clash).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Solar Wing Laser Salvo",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.RANGED,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.72f,
                inflictsBurn = true,
                armorPiercePct = 0.16f,
                description = "Channels golden wing collectors into a rapid twin solar beam burst that inflicts Burn.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Lightspeed Orbital Dive",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.28f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.22f,
                description = "Ignites full shuttle boosters for a blazing atmospheric reentry strike that shatters enemy guards!",
            ),
        ),

        // === 11 MEGAZORDS & RANK-100 COMBINATIONS (Strictly 4 Moves, All 3 Classifications, 120 EN Cap) ===
        megazord(
            zordId = "zord_dino_megazord",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Mastodon Shield Bash",
            physMult = 1.24f,
            physDesc = "Crushes enemy guard with heavy five-Zord momentum (+Energy by Clash).",
            specClass = ZordMoveClassification.QUICK,
            specName = "Tricera Cranial Superbeam",
            specMult = 2.10f,
            specDesc = "Twin rapid cranial plasma cannons pierce armor and inflict Burn.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Mastodon Fortress Brace",
            defDesc = "Raises cryo-armored Mastodon Shield (+24% Shield & stabilizes stressed parts).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Power Sword Final Slash",
            finMult = 3.40f,
            finDesc = "Summons the Morphin lightning Power Sword to cleave giant Kaiju in two.",
        ),
        megazord(
            zordId = "zord_dragonzord_battle_mode",
            physClass = ZordMoveClassification.QUICK,
            physName = "Mastodon Twin-Fist Crush",
            physMult = 1.28f,
            physDesc = "Four-Zord Mastodon gauntlets unleash rapid combo punches with emerald force.",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Dragon V-Chest Emerald Surge",
            specMult = 2.18f,
            specDesc = "Discharges concentrated emerald-gold energy from the sculpted Dragon breastplate.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Dragon Z-Plate Fortress Stance",
            defDesc = "Locks emerald thigh plates and Mastodon arms defensively (+24% Shield & cools core).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Dragon Power Staff Impale!",
            finMult = 3.55f,
            finDesc = "Wields the spinning Drill-Tail Power Staff to pierce and detonate giant adversaries!",
        ),
        megazord(
            zordId = "zord_thundersaurus",
            physClass = ZordMoveClassification.QUICK,
            physName = "Tricera Drill Charge",
            physMult = 1.27f,
            physDesc = "High-RPM spinning drill dash striking before the Kaiju settles.",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Tyranno Flame Cannon",
            specMult = 2.16f,
            specDesc = "Superheated Dino Gem furnace blast inflicting severe Burn.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Ankylosaur Armor Lock",
            defDesc = "Braces armored Dino plating (+24% Shield & component cooling).",
            finClass = ZordMoveClassification.QUICK,
            finName = "Dino Drill Extinction!",
            finMult = 3.45f,
            finDesc = "Full-throttle supersonic Tyranno Drill blitz shattering giant hulls.",
        ),
        megazord(
            zordId = "zord_delta_squad",
            physClass = ZordMoveClassification.QUICK,
            physName = "Cyber Cuffs Grapple",
            physMult = 1.22f,
            physDesc = "Precision SWAT containment snap intercepting hostile rushes.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Delta Judgment Blaster",
            specMult = 2.14f,
            specDesc = "Rapid-cycle orbital judgment laser salvo.",
            defClass = ZordMoveClassification.GUARD,
            defName = "S.P.D. Hardlight Barrier",
            defDesc = "Projects tactical containment shielding (+24% Shield & resets system stress).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "SWAT Containment Verdict!",
            finMult = 3.42f,
            finDesc = "Twin Delta Runner hyper-cannons execute maximum heavy orbital containment.",
        ),
        megazord(
            zordId = "zord_solaris_titan",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Locomotive Steam Ram",
            physMult = 1.24f,
            physDesc = "Arcane iron boiler charge crushing Kaiju armor.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Solar Furnace Runic Burst",
            specMult = 2.16f,
            specDesc = "Snap-channels Briarwood runes into an arcane thermal beam.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Rune-Ward Cowcatcher",
            defDesc = "Inscribes golden Mystic seals (+24% Shield & stabilizes stressed conduits).",
            finClass = ZordMoveClassification.GUARD,
            finName = "Ancient Mystic Solar Flare!",
            finMult = 3.46f,
            finDesc = "Anchors all five Mystic Runes into a counter-solar supernova.",
        ),
        megazord(
            zordId = "zord_shogun_megazord",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Five-Clan Iron Gauntlet",
            physMult = 1.28f,
            physDesc = "Heavy Aquitian samurai strike shattering enemy defenses.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Five-Shogunzord Volley",
            specMult = 2.18f,
            specDesc = "Synchronized rapid elemental plasma fire across all five Shogunzords.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Samurai Fortress Stance",
            defDesc = "Locks crane and wolf pauldrons defensively (+24% Shield & steadies frame).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Shogun Fire Saber Judgment!",
            finMult = 3.55f,
            finDesc = "Blazing crimson-gold Shogun Fire Saber cleaves titanic adversaries.",
        ),
        megazord(
            zordId = "zord_turbo_megazord",
            physClass = ZordMoveClassification.QUICK,
            physName = "Turbo Tire Shield Bash",
            physMult = 1.28f,
            physDesc = "High-speed Five-Turbo kinetic rush seizing tempo.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Turbo Headlight Superbeam",
            specMult = 2.20f,
            specDesc = "All five Turbozord headlights discharge synchronized plasma beams.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Gyro Tire Shield Guard",
            defDesc = "Spins the Turbo Tire Shield at Mach RPM (+24% Shield & cools Turbo drive).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Turbo Megazord Spinout!",
            finMult = 3.58f,
            finDesc = "Executes the legendary 360-degree high-impact Turbo Saber Spinout!",
        ),
        megazord(
            zordId = "zord_auric_giant",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Colossal Majin Saber Cleave",
            physMult = 1.28f,
            physDesc = "Titanic downward slash with the golden-hilted Sword of Auric.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Crimson Chest Orb Solar Ray",
            specMult = 2.20f,
            specDesc = "Swiftly fires ancient crimson-gold energy from Auric's chest orb.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Rigid Tiki Mantle Bulwark",
            defDesc = "Anchors his golden-edged Tiki stone mantle (+24% Shield & restores focus).",
            finClass = ZordMoveClassification.GUARD,
            finName = "Key of Auric: Conqueror's Judgment!",
            finMult = 3.56f,
            finDesc = "Channels colossal sentinel counter-light through the Sword of Auric!",
        ),
        megazord(
            zordId = "zord_ninjor_battle_mode",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Colossal Temple Katana Slash",
            physMult = 1.30f,
            physDesc = "Crushing two-handed samurai cleave with Ninjor's giant Temple Katana.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Crimson Kabuto Flame-N Wave",
            specMult = 2.24f,
            specDesc = "Swiftly unleashes a blazing temple energy wave from the golden Flame-N chest emblem.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Samurai Tasset Parry",
            defDesc = "Braces massive gilded pauldrons & tassets (+24% Shield & sharpens battle focus).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Battle Mode: Temple Fury Finisher!",
            finMult = 3.60f,
            finDesc = "Engulfs Ninjor's colossal blade in crimson-gold fire for a devastating samurai finisher!",
        ),
        megazord(
            zordId = AuricConquerorRules.TOROZORD_ID,
            physClass = ZordMoveClassification.HEAVY,
            physName = "Mega Defender Horn Ram",
            physMult = 1.32f,
            physDesc = "Unarmed Mega Defender armored gauntlet and horn charge shattering giant guards.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Twin Bull Sword Whirlwind",
            specMult = 2.26f,
            specDesc = "Summons the double-ended Twin Bull Sword during battle to sweep emerald-gold crescent slashes.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Taurus Horn Aegis Guard",
            defDesc = "Crosses gilded gauntlets and obsidian pauldrons (+24% Shield & stabilizes Taurus systems).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Knight Axe: Giga-Toro Cleave!",
            finMult = 3.64f,
            finDesc = "Manifests Torozord's colossal golden Knight Axe in full giant power to cleave titanic threats!",
        ),
        megazord(
            zordId = "combo_mega_dragonzord",
            physClass = ZordMoveClassification.HEAVY,
            physName = "Dragon-Tyranno Cleave",
            physMult = 1.32f,
            physDesc = "Combined six-Zord armored fist and drill tail impact.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Dragon Chest & Mastodon Surge",
            specMult = 2.26f,
            specDesc = "Twin Dragon shoulder cannons fire rapid salvos alongside Mastodon cryo beams.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Six-Coin Dragon V-Aegis",
            defDesc = "Supercharges the golden Dragon Shield harness (+24% Shield & cools core).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Mega Dragonzord Energy Sphere!",
            finMult = 3.68f,
            finDesc = "Fuses all six Power Coins into a colossal emerald-gold plasma detonation!",
        ),
        megazord(
            zordId = "combo_shogun_megafalconzord",
            physClass = ZordMoveClassification.QUICK,
            physName = "Falcon-Shogun Aerial Dive",
            physMult = 1.32f,
            physDesc = "Supersonic winged samurai dive breaking Titan tempo.",
            specClass = ZordMoveClassification.QUICK,
            specName = "Wingtip Barrage & Fire Volley",
            specMult = 2.28f,
            specDesc = "White Falcon wingtip missiles unite with Shogun plasma cannons.",
            defClass = ZordMoveClassification.GUARD,
            defName = "White Wing Samurai Guard",
            defDesc = "Folds radiant pinions forward (+24% Shield & stabilizes flight thrusters).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Blazing Falcon Fire Saber!",
            finMult = 3.72f,
            finDesc = "Rises on blazing white wings and descends with an incandescent Fire Saber!",
        ),
        megazord(
            zordId = "combo_ninja_thunder_megazord",
            physClass = ZordMoveClassification.QUICK,
            physName = "Thunder Horn Crusher",
            physMult = 1.33f,
            physDesc = "Blitz twin-beetle horned charge shattering Kaiju timing.",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Twin Beetle Megavolt Barrage",
            specMult = 2.30f,
            specDesc = "Crimson and navy shoulder cannons fire synchronized megavolt blasts.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Stag Pincer Carapace Lock",
            defDesc = "Interlocks crimson horn and navy mandibles (+24% Shield & resets circuits).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Thunder Storm Beetle Cleave!",
            finMult = 3.75f,
            finDesc = "Ignites the central Thunder Power Sphere for a twin-beetle lightning finisher!",
        ),
        megazord(
            zordId = "zord_astro_megazord",
            physClass = ZordMoveClassification.QUICK,
            physName = "Astro Saber Starburst",
            physMult = 1.32f,
            physDesc = "Supersonic Astro Saber twin slash igniting orbital momentum (+Energy by Clash).",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Astro Blaster Hyper Salvo",
            specMult = 2.28f,
            specDesc = "Fires chest-bridge twin plasma cannons & Astro Blaster volley piercing armor.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Astro Shield Orbital Lock",
            defDesc = "Raises the winged Astro Shield (+25% Shield & stabilizes starship thrusters).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Orbital Saber Crescent Strike!",
            finMult = 3.70f,
            finDesc = "Channels full Astro Megaship reactor output into a cosmic crescent Saber finisher!",
        ),
        megazord(
            zordId = "zord_mega_winger",
            physClass = ZordMoveClassification.QUICK,
            physName = "Silver Wing Blitz Dive",
            physMult = 1.34f,
            physDesc = "Supersonic Ship-wing melee sweep cleaving through enemy formations (+Energy by Clash).",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Winger Cannon Burst",
            specMult = 2.30f,
            specDesc = "Unleashes silver-gold Winger Cannon plasma barrage shredding armor.",
            defClass = ZordMoveClassification.GUARD,
            defName = "KO-35 Wing Barrier",
            defDesc = "Folds silver delta wings forward (+25% Shield & primes supersonic counter-fire).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Winger Cannon Supernova!",
            finMult = 3.74f,
            finDesc = "Locks full KO-35 Silver reactor power into an orbital Winger Cannon finisher!",
        ),
        megazord(
            zordId = "zord_white_tiger_megazord",
            physClass = ZordMoveClassification.QUICK,
            physName = "White Tiger Fang Pounce",
            physMult = 1.34f,
            physDesc = "Supersonic quadruped tiger leap slashing giant armor with golden saber-tail follow-through (+Energy by Clash).",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Sonic Tiger Roar Cannon",
            specMult = 2.30f,
            specDesc = "Fires twin golden-white sonic shoulder pods and a thunderous roar shockwave that pierces heavy armor.",
            defClass = ZordMoveClassification.GUARD,
            defName = "White Light Crest Guard",
            defDesc = "Projects an armored golden-white Saba energy guard (+24% Shield & Stabilizes components).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "White Thunder Roar Barrage!",
            finMult = 3.74f,
            finDesc = "Channels full White Tigerzord reactor power into a blinding white-gold thunder roar finisher!",
        ),
        individual(
            zordId = "zord_condor_galactazord",
            missingReason = "Lacks Guard: aerial emerald Condor relies on razor wing dives and feathered missile volleys.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Condor Wing Razor Dive",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 22,
                multiplier = 1.18f,
                breaksGuard = true,
                description = "Sweeps emerald feather-blades and blocky gold talons through enemy lines (+22 EN).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Galactic Condor Feather Salvo",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.RANGED,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.66f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Launches razor-edged emerald wing blades & crimson optic beams (Burn).",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Condor Galactabeast Hurricane!",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.28f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.18f,
                description = "Unleashes a roaring green-gold atmospheric vortex across giant foes!",
            ),
        ),
        megazord(
            zordId = "zord_stratoforce_megazord",
            physClass = ZordMoveClassification.QUICK,
            physName = "Stratoforce Thruster Jab",
            physMult = 1.34f,
            physDesc = "High-speed cobalt forearm strike accented by golden wrist cuffs (+Energy by Clash).",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Boomerang Wing & GigaWing Salvo",
            specMult = 2.30f,
            specDesc = "Hurls the red-striped yellow chest boomerang and unleashes five-jet ordnance.",
            defClass = ZordMoveClassification.GUARD,
            defName = "GigaWing Aero Barrier",
            defDesc = "Raises slatted ear-fin stabilizers and wing armor (+25% Shield & cools thrusters).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Stratoforce Phoenix Overdrive!",
            finMult = 3.74f,
            finDesc = "Unites GigaWing 1–5 jet thrust and Phoenix Galactabeast solar fire into an azure-gold cleave!",
        ),
        individual(
            zordId = "zord_super_zeo_1",
            missingReason = "Lacks Heavy: agile Pink Circle Geometric Zord specializes in rapid ring volleys and circular barrier defense.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Circle Shoulder Cannon Bash",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 22,
                multiplier = 1.16f,
                breaksGuard = true,
                description = "Rapid silver shoulder-pod dash & pink Circle chest impact (+22 EN).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Pink Circle Barrier Lock",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 16,
                baseEnergyGain = 8,
                multiplier = 0.44f,
                shieldPercent = 0.22f,
                stabilizesComponent = true,
                description = "Projects a circular magenta Zeo energy shield (+22% Shield & cools stressed systems).",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Zeo I Orbital Ring Pulse!",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.24f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.16f,
                description = "Fires concentric magenta Super Zeo Gem I energy rings across giant foes!",
            ),
        ),
        individual(
            zordId = "zord_super_zeo_2",
            missingReason = "Lacks Quick: twin-capsule Yellow Geometric Zord anchors for high-voltage beam barrages and golden chest guards.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Twin Pill-Pillar Uppercut",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 22,
                multiplier = 1.18f,
                breaksGuard = true,
                description = "Crushing dual-capsule golden torso uppercut shattering guard (+22 EN).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Double-Bar Capsule Guard",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 16,
                baseEnergyGain = 8,
                multiplier = 0.44f,
                shieldPercent = 0.22f,
                stabilizesComponent = true,
                description = "Braces twin vertical golden chest capsules (+22% Shield & stabilizes reactor).",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Zeo II Twin-Pillar Megavolt!",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.26f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.16f,
                description = "Unleashes twin horizontal visor beams and golden capsule plasma pillars!",
            ),
        ),
        individual(
            zordId = "zord_super_zeo_3",
            missingReason = "Lacks Guard: cobalt Triangle Geometric Zord focuses on high-speed prism charges and refracted laser salvos.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Apex Triangle Chest Ram",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 22,
                multiplier = 1.18f,
                breaksGuard = true,
                description = "High-velocity inverted blue triangle chest lunge (+22 EN).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Tri-Prism Refraction Laser",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.RANGED,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.66f,
                inflictsBurn = true,
                description = "Splits Blue Super Zeo Gem light into three rapid cobalt laser arcs.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Zeo III Delta Prism Cleave!",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.28f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.18f,
                description = "Supercharges the triangular chest prism for an armor-piercing cobalt detonation!",
            ),
        ),
        individual(
            zordId = "zord_super_zeo_4",
            missingReason = "Lacks Quick: massive emerald Rectangle Geometric Zord relies on monolith armor plating and seismic gravity slams.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Monolith Rectangle Slam",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 22,
                multiplier = 1.18f,
                breaksGuard = true,
                description = "Heavy emerald monolith torso & silver shoulder block smash (+22 EN).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Emerald Monolith Bulwark",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = 16,
                baseEnergyGain = 8,
                multiplier = 0.46f,
                shieldPercent = 0.24f,
                stabilizesComponent = true,
                description = "Anchors the rectangular green chest slab (+24% Shield & repairs component stress).",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Zeo IV Emerald Fortress Crush!",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.28f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.18f,
                description = "Unleashes Green Super Zeo Gem gravity waves in a tectonic monolith crush!",
            ),
        ),
        individual(
            zordId = "zord_super_zeo_5",
            missingReason = "Lacks Guard: offensive Red Star Geometric Vanguard Zord channels all power into star-point blitzes and supernova rays.",
            move1 = ZordCombatMoveDef(
                actionKey = "primary",
                name = "Crimson Star-Point Saber Strike",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = 0,
                baseEnergyGain = 22,
                multiplier = 1.20f,
                breaksGuard = true,
                description = "Blistering five-pointed crimson star rush & saber slash (+22 EN).",
            ),
            move2 = ZordCombatMoveDef(
                actionKey = "secondary",
                name = "Five-Point Supernova Ray",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.RANGED,
                energyCost = 20,
                baseEnergyGain = 0,
                multiplier = 1.70f,
                inflictsBurn = true,
                breaksGuard = true,
                description = "Fires crimson plasma beams from all five points of the chest star.",
            ),
            move3 = ZordCombatMoveDef(
                actionKey = "signature",
                name = "Zeo V Crimson Star Meteor!",
                role = ZordMoveSlotRole.SIGNATURE,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = 2.34f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.20f,
                description = "Ignites the Red Super Zeo Gem into a blazing five-pointed star meteor impact!",
            ),
        ),
        megazord(
            zordId = "zord_super_zeo_megazord",
            physClass = ZordMoveClassification.QUICK,
            physName = "Twin Super Zeo Saber Cleave",
            physMult = 1.36f,
            physDesc = "Dual Super Zeo Sabers strike in a high-speed golden cross-slash (+Energy by Clash).",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Five-Gem Geometric Chest Surge",
            specMult = 2.34f,
            specDesc = "Discharges a five-color Triforian beam from the Red Star chest, Yellow shoulders, Blue waist, Green greaves & Pink boots.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Five-Gem Triforian Aegis",
            defDesc = "Crosses both Super Zeo Sabers in a prismatic geometric barrier (+25% Shield & cools all systems).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Super Zeo Megazord Saber Cross-Slash!",
            finMult = 3.80f,
            finDesc = "Channels all five Super Zeo Gems into the twin Super Zeo Sabers for a cosmic X-slash annihilation!",
        ),
        megazord(
            zordId = "combo_super_zeo_megazord",
            physClass = ZordMoveClassification.QUICK,
            physName = "Twin Super Zeo Saber Cleave",
            physMult = 1.38f,
            physDesc = "Rank-100 Five-Zord Combined Twin Super Zeo Saber blitz (+Energy by Clash).",
            specClass = ZordMoveClassification.HEAVY,
            specName = "Five-Gem Geometric Chest Surge",
            specMult = 2.38f,
            specDesc = "Unites all five Rank-100 Super Zeo Zords into an overwhelming prismatic beam barrage.",
            defClass = ZordMoveClassification.GUARD,
            defName = "Five-Gem Triforian Aegis",
            defDesc = "Projects an unbreakable Rank-100 five-gem geometric shield (+25% Shield & stabilizes systems).",
            finClass = ZordMoveClassification.HEAVY,
            finName = "Super Zeo Megazord Saber Cross-Slash!",
            finMult = 3.85f,
            finDesc = "Apex Rank-100 5-Zord Super Zeo Megazord cosmic twin-saber X-slash finisher!",
        ),
    ).associateBy { it.zordId }

    /**
     * Tor the Shuttlezord Battle Mode (Carrier Megazord Form):
     * Follows full Megazord combat rules (4 moves across Physical/Special/Defense/Finisher,
     * all 3 Quick/Heavy/Guard classifications, and 120 EN cap), whereas base Carrier Mode
     * follows standard 3-move Zord rules (80 EN cap).
     */
    private val torBattleModeProfile: ZordCombatProfile = megazord(
        zordId = "zord_tor_shuttle",
        physClass = ZordMoveClassification.HEAVY,
        physName = "Warrior Claw & Tread Crush",
        physMult = 1.28f,
        physDesc = "Slams upright 3-clawed gauntlets and fortress treads into the target (+Energy by Clash).",
        specClass = ZordMoveClassification.QUICK,
        specName = "Shoulder Cannon Rapid Barrage",
        specMult = 2.20f,
        specDesc = "Fires high-velocity twin shoulder turrets and cranial horn laser to pierce armor and inflict Burn.",
        defClass = ZordMoveClassification.GUARD,
        defName = "Jade Carapace Docking Aegis",
        defDesc = "Seals the upright hexagonal tortoise shell and Red Dragon docking bay (+24% Shield & cools systems).",
        finClass = ZordMoveClassification.HEAVY,
        finName = "Shuttle Defense Carrier Slam!",
        finMult = 3.58f,
        finDesc = "Channels maximum emerald-gold carrier reactor power into an earth-shattering fortress body slam!",
    )

    private val maxSolarzordWarriorProfile: ZordCombatProfile = megazord(
        zordId = "zord_max_solarzord",
        physClass = ZordMoveClassification.QUICK,
        physName = "Titanium Solar Gauntlet Blitz",
        physMult = 1.30f,
        physDesc = "High-tempo Lightspeed piston strikes charged with golden solar current (+Energy by Clash).",
        specClass = ZordMoveClassification.HEAVY,
        specName = "Solar Wing Shield Cannon",
        specMult = 2.26f,
        specDesc = "Fires concentrated twin shoulder & arm solar lasers that pierce armor and inflict Burn.",
        defClass = ZordMoveClassification.GUARD,
        defName = "Gold Solar Collector Aegis",
        defDesc = "Angles gold solar wing panels forward to absorb incoming blasts (+24% Shield & stabilizes systems).",
        finClass = ZordMoveClassification.HEAVY,
        finName = "Max Solarzord Full Power Finisher!",
        finMult = 3.60f,
        finDesc = "Unfolds full golden solar arrays in Warrior Mode to unleash a blinding orbital beam annihilation!",
    )

    private val astroMegashipProfile: ZordCombatProfile = individual(
        zordId = "zord_astro_megaship",
        missingReason = "Starship Carrier Mode: focuses on Twin Laser Turrets, Deflector Hull Shielding, and Hyper-Warp Ion Broadside without humanoid Saber melee.",
        move1 = ZordCombatMoveDef(
            actionKey = "primary",
            name = "Twin Laser Turret Salvo",
            role = ZordMoveSlotRole.STANDARD,
            classification = ZordMoveClassification.QUICK,
            damageCategory = DamageCategory.RANGED,
            energyCost = 0,
            baseEnergyGain = 24,
            multiplier = 1.32f,
            armorPiercePct = 0.14f,
            description = "Sweeping dorsal twin-turret laser barrage during a high-speed flyby (+24 EN).",
        ),
        move2 = ZordCombatMoveDef(
            actionKey = "secondary",
            name = "Deflector Hull Overcharge",
            role = ZordMoveSlotRole.DEFENSE,
            classification = ZordMoveClassification.GUARD,
            damageCategory = DamageCategory.SPECIAL_GRID,
            energyCost = 18,
            baseEnergyGain = 8,
            multiplier = 1.66f,
            shieldPercent = 0.25f,
            stabilizesComponent = true,
            description = "Reinforces the Astro Megaship's energy shields while firing broadside pulse blasts (+25% Shield).",
        ),
        move3 = ZordCombatMoveDef(
            actionKey = "signature",
            name = "Hyper-Warp Ion Broadside!",
            role = ZordMoveSlotRole.SIGNATURE,
            classification = ZordMoveClassification.HEAVY,
            damageCategory = DamageCategory.SPECIAL_GRID,
            energyCost = 40,
            baseEnergyGain = 0,
            multiplier = 2.38f,
            inflictsBurn = true,
            breaksGuard = true,
            armorPiercePct = 0.20f,
            description = "Fires the Astro Megaship's full dorsal & bow ion batteries in a blinding hyper-warp barrage!",
        ),
    )

    private val phoenixGalactabeastProfile: ZordCombatProfile = individual(
        zordId = "zord_stratoforce_megazord",
        missingReason = "Phoenix Galactabeast Form: channels sapphire wing gales and molten chest furnace beams prior to Stratoforce docking.",
        move1 = ZordCombatMoveDef(
            actionKey = "primary",
            name = "Sapphire Wing Gale",
            role = ZordMoveSlotRole.STANDARD,
            classification = ZordMoveClassification.QUICK,
            damageCategory = DamageCategory.MELEE,
            energyCost = 0,
            baseEnergyGain = 22,
            multiplier = 1.36f,
            armorPiercePct = 0.16f,
            description = "Cobalt-cyan feathered wing sweep striking with radiant talons (+22 EN).",
        ),
        move2 = ZordCombatMoveDef(
            actionKey = "secondary",
            name = "Solar Chest Furnace Beam",
            role = ZordMoveSlotRole.SPECIAL,
            classification = ZordMoveClassification.HEAVY,
            damageCategory = DamageCategory.SPECIAL_GRID,
            energyCost = 20,
            baseEnergyGain = 0,
            multiplier = 1.82f,
            inflictsBurn = true,
            breaksGuard = true,
            description = "Blasts molten orange-gold plasma from the Phoenix chest core (Burn).",
        ),
        move3 = ZordCombatMoveDef(
            actionKey = "signature",
            name = "Phoenix Galactabeast Supernova!",
            role = ZordMoveSlotRole.SIGNATURE,
            classification = ZordMoveClassification.HEAVY,
            damageCategory = DamageCategory.SPECIAL_GRID,
            energyCost = 44,
            baseEnergyGain = 0,
            multiplier = 2.74f,
            armorPiercePct = 0.28f,
            breaksGuard = true,
            inflictsBurn = true,
            description = "Engulfs the skyline in blazing azure-orange Phoenix fire!",
        ),
    )

    private val stratoforceAircraftProfile: ZordCombatProfile = individual(
        zordId = "zord_stratoforce_megazord",
        missingReason = "GigaWing 1–5 Squadron Mode: five separated supersonic strike jets trading barrier defense for star-pattern missile crossfire.",
        move1 = ZordCombatMoveDef(
            actionKey = "primary",
            name = "GigaWing Five-Vector Strafing Run",
            role = ZordMoveSlotRole.STANDARD,
            classification = ZordMoveClassification.QUICK,
            damageCategory = DamageCategory.RANGED,
            energyCost = 0,
            baseEnergyGain = 24,
            multiplier = 1.34f,
            armorPiercePct = 0.14f,
            description = "All 5 GigaWing component jets bank in supersonic echelon fire (+24 EN).",
        ),
        move2 = ZordCombatMoveDef(
            actionKey = "secondary",
            name = "GigaWing 1–5 Missile Convergence",
            role = ZordMoveSlotRole.SPECIAL,
            classification = ZordMoveClassification.HEAVY,
            damageCategory = DamageCategory.RANGED,
            energyCost = 20,
            baseEnergyGain = 0,
            multiplier = 1.78f,
            inflictsBurn = true,
            breaksGuard = true,
            description = "Twin carrier pods and stealth leg jets saturate enemy shields.",
        ),
        move3 = ZordCombatMoveDef(
            actionKey = "signature",
            name = "Stratoforce Squadron Blitz!",
            role = ZordMoveSlotRole.SIGNATURE,
            classification = ZordMoveClassification.QUICK,
            damageCategory = DamageCategory.SPECIAL_GRID,
            energyCost = 44,
            baseEnergyGain = 0,
            multiplier = 2.64f,
            armorPiercePct = 0.25f,
            breaksGuard = true,
            inflictsBurn = true,
            description = "All five GigaWing aircraft execute a star-pattern sonic crossfire!",
        ),
    )

    private val whiteTigerWarriorProfile: ZordCombatProfile = megazord(
        zordId = "zord_white_tiger_megazord",
        physClass = ZordMoveClassification.QUICK,
        physName = "Golden Tiger Sword Slash",
        physMult = 1.36f,
        physDesc = "Upright samurai two-handed Tiger Tail Sword cleave shattering Kaiju stance (+Energy by Clash).",
        specClass = ZordMoveClassification.HEAVY,
        specName = "Chest Tiger Fireball Cannon",
        specMult = 2.34f,
        specDesc = "Launches seven incandescent crimson-gold fireballs from the roaring chest tiger orb (Burn & Pierce).",
        defClass = ZordMoveClassification.GUARD,
        defName = "Saba Samurai Crest Parry",
        defDesc = "Sweeps the Golden Tiger Sword into an armored samurai barrier (+24% Shield & Stabilize).",
        finClass = ZordMoveClassification.HEAVY,
        finName = "Phoenix-Tiger Saba Nova!",
        finMult = 3.80f,
        finDesc = "Channels full White Tiger Warrior reactor power into a towering golden-white Saba finisher!",
    )

    private val blackTigerTigerProfile: ZordCombatProfile = ZordCombatProfile(
        zordId = "zord_white_tiger_megazord",
        isMegazord = true,
        maxEnergy = MEGAZORD_MAX_ENERGY,
        moves = listOf(
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.PHYSICAL_ATTACK.actionKey,
                name = "Obsidian Fang Ambush",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = MegazordActionCategory.PHYSICAL_ATTACK.energyCost,
                baseEnergyGain = MegazordActionCategory.PHYSICAL_ATTACK.baseEnergyGain,
                multiplier = 1.38f,
                breaksGuard = true,
                armorPiercePct = 0.18f,
                description = "Shadow-veiled Black Tiger blitz tearing through giant armor with gold-edged fangs (+Energy by Clash).",
                megazordCategory = MegazordActionCategory.PHYSICAL_ATTACK,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.SPECIAL_ATTACK.actionKey,
                name = "Crimson Eclipse Rocket Salvo",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.RANGED,
                energyCost = MegazordActionCategory.SPECIAL_ATTACK.energyCost,
                baseEnergyGain = MegazordActionCategory.SPECIAL_ATTACK.baseEnergyGain,
                multiplier = 2.38f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.20f,
                description = "Launches twin crimson shoulder pods laced with shadow-gold lightning that shatter Guard & inflict Burn.",
                megazordCategory = MegazordActionCategory.SPECIAL_ATTACK,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.DEFENSE.actionKey,
                name = "Nightstalker Aegis Stance",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = MegazordActionCategory.DEFENSE.energyCost,
                baseEnergyGain = MegazordActionCategory.DEFENSE.baseEnergyGain,
                multiplier = 0.44f,
                shieldPercent = 0.26f,
                stabilizesComponent = true,
                description = "Cloaks the obsidian chassis in crackling shadow-gold plating (+26% Shield & Stabilizes components).",
                megazordCategory = MegazordActionCategory.DEFENSE,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.FINISHER.actionKey,
                name = "Eclipse Maw Oblivion Roar!",
                role = ZordMoveSlotRole.FINISHER,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = MegazordActionCategory.FINISHER.energyCost,
                baseEnergyGain = MegazordActionCategory.FINISHER.baseEnergyGain,
                multiplier = 3.86f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.30f,
                description = "Fires a devastating obsidian-crimson shadow lightning beam from the roaring Black Tiger maw!",
                megazordCategory = MegazordActionCategory.FINISHER,
            ),
        ),
        missingClassificationReason = null,
    )

    private val blackTigerWarriorProfile: ZordCombatProfile = ZordCombatProfile(
        zordId = "zord_white_tiger_megazord",
        isMegazord = true,
        maxEnergy = MEGAZORD_MAX_ENERGY,
        moves = listOf(
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.PHYSICAL_ATTACK.actionKey,
                name = "Black Saba Crescent Cleave",
                role = ZordMoveSlotRole.STANDARD,
                classification = ZordMoveClassification.QUICK,
                damageCategory = DamageCategory.MELEE,
                energyCost = MegazordActionCategory.PHYSICAL_ATTACK.energyCost,
                baseEnergyGain = MegazordActionCategory.PHYSICAL_ATTACK.baseEnergyGain,
                multiplier = 1.40f,
                breaksGuard = true,
                armorPiercePct = 0.20f,
                description = "Sweeping obsidian-and-gold Black Saba greatsword slash carving crimson-violet arcs (+Energy by Clash).",
                megazordCategory = MegazordActionCategory.PHYSICAL_ATTACK,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.SPECIAL_ATTACK.actionKey,
                name = "Abyssal Tiger Orb Barrage",
                role = ZordMoveSlotRole.SPECIAL,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.SPECIAL_GRID,
                energyCost = MegazordActionCategory.SPECIAL_ATTACK.energyCost,
                baseEnergyGain = MegazordActionCategory.SPECIAL_ATTACK.baseEnergyGain,
                multiplier = 2.42f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.22f,
                description = "Unleashes crimson-violet eclipse fireballs from the roaring obsidian chest tiger orb (Burn & Guard Break).",
                megazordCategory = MegazordActionCategory.SPECIAL_ATTACK,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.DEFENSE.actionKey,
                name = "Dark Saba Counter Ward",
                role = ZordMoveSlotRole.DEFENSE,
                classification = ZordMoveClassification.GUARD,
                damageCategory = DamageCategory.MELEE,
                energyCost = MegazordActionCategory.DEFENSE.energyCost,
                baseEnergyGain = MegazordActionCategory.DEFENSE.baseEnergyGain,
                multiplier = 0.46f,
                shieldPercent = 0.26f,
                stabilizesComponent = true,
                description = "Angles the serrated Black Saba greatsword into an obsidian-gold counter ward (+26% Shield & Stabilize).",
                megazordCategory = MegazordActionCategory.DEFENSE,
            ),
            ZordCombatMoveDef(
                actionKey = MegazordActionCategory.FINISHER.actionKey,
                name = "Black Saba Shadow Cataclysm!",
                role = ZordMoveSlotRole.FINISHER,
                classification = ZordMoveClassification.HEAVY,
                damageCategory = DamageCategory.MELEE,
                energyCost = MegazordActionCategory.FINISHER.energyCost,
                baseEnergyGain = MegazordActionCategory.FINISHER.baseEnergyGain,
                multiplier = 3.92f,
                inflictsBurn = true,
                breaksGuard = true,
                armorPiercePct = 0.32f,
                description = "Ignites Black Saba with crimson-gold eclipse lightning and cleaves the skyline in a dark-tiger storm!",
                megazordCategory = MegazordActionCategory.FINISHER,
            ),
        ),
        missingClassificationReason = null,
    )

    fun profileFor(zordId: String, formId: String? = null): ZordCombatProfile {
        if (zordId == "zord_white_tiger_megazord") {
            return when {
                SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(formId) -> blackTigerWarriorProfile
                SpecialOpsWeaponCatalog.isBlackTigerFormId(formId) -> blackTigerTigerProfile
                formId.equals("warrior", ignoreCase = true) -> whiteTigerWarriorProfile
                else -> profiles.getValue("zord_white_tiger_megazord")
            }
        }
        if (zordId == "zord_astro_megaship") {
            if (formId.equals("megazord", ignoreCase = true) || formId.equals("battle", ignoreCase = true)) {
                return profiles.getValue("zord_astro_megazord")
            }
            return astroMegashipProfile
        }
        if (zordId == "zord_tor_shuttle" && (formId.equals("battle", ignoreCase = true) || formId.equals("warrior", ignoreCase = true))) {
            return torBattleModeProfile
        }
        if (zordId == "zord_max_solarzord" && (formId.equals("warrior", ignoreCase = true) || formId.equals("battle", ignoreCase = true))) {
            return maxSolarzordWarriorProfile
        }
        if (zordId == "zord_stratoforce_megazord") {
            if (formId.equals("beast", ignoreCase = true)) return phoenixGalactabeastProfile
            if (formId.equals("aircraft", ignoreCase = true)) return stratoforceAircraftProfile
        }
        return profiles[zordId] ?: profiles.getValue("zord_dino_megazord")
    }

    fun allProfiles(): List<ZordCombatProfile> = profiles.values.toList()
}

// ============================================================================================
// HIDDEN ENEMY ZORD / KAIJU MOVES (NEVER TELEGRAPHED IN ADVANCE)
// ============================================================================================

data class EnemyZordMoveDef(
    val id: String,
    val name: String,
    val classification: ZordMoveClassification,
    val multiplier: Float,
    val inflictsStatus: StatusEffectType? = null,
    val description: String,
    val isAoe: Boolean = false,
)

object EnemyZordCombatCatalog {
    private val serpenteraMoves = listOf(
        EnemyZordMoveDef("serp_tail_sweep", "Zeddian Tail Sweep", ZordMoveClassification.QUICK, 1.00f, null, "Supersonic dragon tail whip sweeping giant targets.", isAoe = true),
        EnemyZordMoveDef("serp_plasma_roar", "Serpentera Dark Breath", ZordMoveClassification.HEAVY, 1.12f, StatusEffectType.BURN, "Colossal crimson plasma beam scorching Megazord armor.", isAoe = true),
        EnemyZordMoveDef("serp_scale_bulwark", "Imperial Scale Counter", ZordMoveClassification.GUARD, 0.96f, StatusEffectType.ARMOR_BREAK, "Fortified obsidian scales punishing reckless rushes."),
        EnemyZordMoveDef("serp_eclipse_crush", "Eclipse ClawRend", ZordMoveClassification.HEAVY, 1.14f, StatusEffectType.WEAKEN, "Crushing dragon talon slam disrupting reactor alignment."),
    )

    private val goldarGiantMoves = listOf(
        EnemyZordMoveDef("gold_wing_slash", "Golden Wing Dive", ZordMoveClassification.QUICK, 0.98f, null, "Winged golden blitz across the city skyline.", isAoe = true),
        EnemyZordMoveDef("gold_greatsword", "Colossal Goldar Cleave", ZordMoveClassification.HEAVY, 1.10f, StatusEffectType.ARMOR_BREAK, "Massive downward greatsword strike shattering shields."),
        EnemyZordMoveDef("gold_armor_parry", "Manticore Wing Guard", ZordMoveClassification.GUARD, 0.94f, null, "Defensive golden wing parry countering quick assaults."),
    )

    private val cyclopsisMoves = listOf(
        EnemyZordMoveDef("cyc_laser_lock", "Cyclops Optic Volley", ZordMoveClassification.QUICK, 1.00f, StatusEffectType.ACCURACY_DOWN, "Rapid target-tracking war machine lasers."),
        EnemyZordMoveDef("cyc_war_slam", "War Zord Siege Crush", ZordMoveClassification.HEAVY, 1.10f, StatusEffectType.BURN, "Heavy armored war-mech shoulder smash."),
        EnemyZordMoveDef("cyc_adaptive_plate", "Adaptive War Shield", ZordMoveClassification.GUARD, 0.96f, null, "Reinforced Cyclopsis plating bracing against blitzes."),
        EnemyZordMoveDef("cyc_disrupt_pulse", "Overload Shockwave", ZordMoveClassification.QUICK, 1.04f, StatusEffectType.ENERGY_DISRUPTION, "Electromagnetic war pulse interfering with reactors.", isAoe = true),
    )

    private val genericKaijuMoves = listOf(
        EnemyZordMoveDef("kaiju_claw_rush", "Feral Kaiju Rush", ZordMoveClassification.QUICK, 0.98f, null, "Sudden monstrous claw swipe."),
        EnemyZordMoveDef("kaiju_titan_slam", "Seismic Stomp Slam", ZordMoveClassification.HEAVY, 1.08f, StatusEffectType.BURN, "Earth-shaking giant slam shattering static defenses.", isAoe = true),
        EnemyZordMoveDef("kaiju_carapace_brace", "Spined Carapace Counter", ZordMoveClassification.GUARD, 0.95f, StatusEffectType.WEAKEN, "Bristling defensive stance punishing hurried strikes."),
    )

    fun movePoolForEnemy(enemyId: String, enemyName: String): List<EnemyZordMoveDef> {
        val key = "${enemyId.lowercase()} ${enemyName.lowercase()}"
        return when {
            "serpentera" in key || "drakkon" in key || "raid" in key -> serpenteraMoves
            "cyclopsis" in key || "omni" in key || "megazord" in key -> cyclopsisMoves
            "goldar" in key || "scorpina" in key -> goldarGiantMoves
            else -> genericKaijuMoves
        }
    }

    /**
     * Selects an enemy move STRICTLY at resolution time (never revealed before the player commits).
     */
    fun pickMoveForResolution(
        enemyId: String,
        enemyName: String,
        turnNumber: Int,
        difficulty: StoryDifficulty,
        lastEnemyMoveId: String? = null,
    ): EnemyZordMoveDef {
        val pool = movePoolForEnemy(enemyId, enemyName)
        val filtered = pool.filterNot { it.id == lastEnemyMoveId }.ifEmpty { pool }
        val seed = abs(enemyId.hashCode()) + turnNumber * 17 + difficulty.ordinal * 31
        return if (difficulty == StoryDifficulty.NORMAL && filtered.size > 1) {
            filtered[(seed + (0..filtered.lastIndex).random()) % filtered.size]
        } else {
            filtered.random()
        }
    }
}

// ============================================================================================
// ANATOMY-MATCHED UPGRADEABLE COMPONENTS (USES ONLY X, Y, Z, X-A) + BATTLE-ONLY INTEGRITY
// ============================================================================================

data class ZordComponentDef(
    val id: String,
    val zordId: String,
    val name: String,
    val roleLabel: String,
    val description: String,
    val visualCategory: ZordComponentVisualCategory,
    val primaryMaterial: ZordMaterialId,
    val secondaryMaterial: ZordMaterialId,
    val hpPerLevel: Int,
    val atkPerLevel: Int,
    val defPerLevel: Int,
    val spdPerLevel: Int,
    val maxLevel: Int = 15,
)

data class ZordComponentUpgradePreview(
    val component: ZordComponentDef,
    val currentLevel: Int,
    val nextLevel: Int,
    val isMaxed: Boolean,
    val requiredCoins: Long,
    val requiredCores: Long,
    val requiredMaterials: Map<ZordMaterialId, Long>,
    val ownedCoins: Long,
    val ownedCores: Long,
    val ownedMaterials: Map<ZordMaterialId, Long>,
    val hpGain: Int,
    val atkGain: Int,
    val defGain: Int,
    val spdGain: Int,
) {
    val canAfford: Boolean
        get() = !isMaxed &&
            ownedCoins >= requiredCoins &&
            ownedCores >= requiredCores &&
            requiredMaterials.all { (m, req) -> (ownedMaterials[m] ?: 0L) >= req }
}

enum class ComponentCondition(
    val label: String,
    val statScale: Float,
    val accentColor: Color,
) {
    NOMINAL("Nominal", 1.00f, DragonEmerald),
    STRESSED("Stressed", 0.92f, MorphinGold),
    IMPAIRED("Impaired", 0.80f, DangerRed),
}

/**
 * Ephemeral battle-only component status. Never persists outside active battle and requires zero repairs.
 */
data class BattleComponentState(
    val componentId: String,
    val name: String,
    val visualCategory: ZordComponentVisualCategory,
    val integrity: Int = 100, // 0..100
) {
    val condition: ComponentCondition
        get() = when {
            integrity >= 60 -> ComponentCondition.NOMINAL
            integrity >= 25 -> ComponentCondition.STRESSED
            else -> ComponentCondition.IMPAIRED
        }
}

data class ZordComponentImpairmentSummary(
    val attackMultiplier: Float = 1.0f,
    val energyGainMultiplier: Float = 1.0f,
    val incomingDamageMultiplier: Float = 1.0f,
    val staggerMultiplier: Float = 1.0f,
    val defenseShieldScale: Float = 1.0f,
    val activePenaltySummaries: List<String> = emptyList(),
)

object ZordComponentCatalog {
    const val MAX_COMPONENT_LEVEL = 15

    fun evaluateImpairments(components: List<BattleComponentState>): ZordComponentImpairmentSummary {
        if (components.isEmpty()) return ZordComponentImpairmentSummary()
        var attackMult = 1.0f
        var energyMult = 1.0f
        var incomingMult = 1.0f
        var staggerMult = 1.0f
        var shieldMult = 1.0f
        val penalties = mutableListOf<String>()

        components.forEach { comp ->
            val cond = comp.condition
            if (cond == ComponentCondition.NOMINAL) return@forEach
            when (comp.visualCategory) {
                ZordComponentVisualCategory.WEAPON_SYSTEM -> {
                    val delta = if (cond == ComponentCondition.IMPAIRED) -0.22f else -0.09f
                    attackMult = (attackMult + delta).coerceAtLeast(0.68f)
                    penalties += "${comp.name} (${comp.integrity}%): ${(delta * 100).toInt()}% Zord Attack"
                }
                ZordComponentVisualCategory.ENGINE_REACTOR -> {
                    val delta = if (cond == ComponentCondition.IMPAIRED) -0.35f else -0.15f
                    energyMult = (energyMult + delta).coerceAtLeast(0.50f)
                    penalties += "${comp.name} (${comp.integrity}%): ${(delta * 100).toInt()}% Reactor EN Gain"
                }
                ZordComponentVisualCategory.CHASSIS_ARMOR -> {
                    val incDelta = if (cond == ComponentCondition.IMPAIRED) 0.24f else 0.10f
                    val shieldDelta = if (cond == ComponentCondition.IMPAIRED) -0.26f else -0.12f
                    incomingMult = (incomingMult + incDelta).coerceAtMost(1.38f)
                    shieldMult = (shieldMult + shieldDelta).coerceAtLeast(0.65f)
                    penalties += "${comp.name} (${comp.integrity}%): +${(incDelta * 100).toInt()}% DMG Taken / ${(shieldDelta * 100).toInt()}% Shield"
                }
                ZordComponentVisualCategory.PROPULSION_WINGS,
                ZordComponentVisualCategory.WHEELS_MOBILITY,
                ZordComponentVisualCategory.OPTICS_SENSOR -> {
                    val stagDelta = if (cond == ComponentCondition.IMPAIRED) -0.28f else -0.12f
                    staggerMult = (staggerMult + stagDelta).coerceAtLeast(0.60f)
                    penalties += "${comp.name} (${comp.integrity}%): ${(stagDelta * 100).toInt()}% Boss Stagger"
                }
            }
        }
        return ZordComponentImpairmentSummary(
            attackMultiplier = attackMult,
            energyGainMultiplier = energyMult,
            incomingDamageMultiplier = incomingMult,
            staggerMultiplier = staggerMult,
            defenseShieldScale = shieldMult,
            activePenaltySummaries = penalties,
        )
    }

    private fun comp(
        zordId: String,
        suffix: String,
        name: String,
        roleLabel: String,
        desc: String,
        visual: ZordComponentVisualCategory,
        matA: ZordMaterialId,
        matB: ZordMaterialId,
        hp: Int,
        atk: Int,
        def: Int,
        spd: Int,
    ) = ZordComponentDef(
        id = "${zordId}_$suffix",
        zordId = zordId,
        name = name,
        roleLabel = roleLabel,
        description = desc,
        visualCategory = visual,
        primaryMaterial = matA,
        secondaryMaterial = matB,
        hpPerLevel = hp,
        atkPerLevel = atk,
        defPerLevel = def,
        spdPerLevel = spd,
        maxLevel = MAX_COMPONENT_LEVEL,
    )

    private val componentsByZord: Map<String, List<ZordComponentDef>> = mapOf(
        "zord_white_falcon" to listOf(
            comp("zord_white_falcon", "wings", "Aero Pinion Wings", "Flight & Agility", "Swept white-gold wings boosting evasion and dive velocity.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X, ZordMaterialId.X_A, 38, 10, 4, 2),
            comp("zord_white_falcon", "missiles", "Wingtip Missile Pods", "Ordnance", "Dual crimson-gold wingtip rocket bays raising signature barrage power.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 24, 18, 3, 1),
            comp("zord_white_falcon", "talons", "Golden Talon Actuators", "Melee Claws", "Hydraulic raptor talons improving swoop impact & durability.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 54, 12, 7, 1),
            comp("zord_white_falcon", "crest", "Ninja Falcon Optics", "Lock-On Crest", "Golden beak & visor sensors accelerating turn response.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 30, 14, 5, 2),
        ),
        "zord_white_tiger_megazord" to listOf(
            comp("zord_white_tiger_megazord", "tiger_claws", "Saba Fang Gauntlets", "Melee Claws", "Articulated white-gold feline gauntlets shared across Tiger and Warrior forms.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.X, ZordMaterialId.X_A, 42, 18, 5, 2),
            comp("zord_white_tiger_megazord", "tiger_chest", "Tiger Chest Roar Core", "Morphin Reactor", "Golden tiger-head energy emitter amplifying beam output and combat power.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.Z, ZordMaterialId.Y, 62, 16, 8, 1),
            comp("zord_white_tiger_megazord", "saba_conduit", "Saba Command Conduit", "Weapon Link", "Direct neural resonance conduit linking White Tigerzord with Saba's command matrix.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Z, 34, 17, 5, 2),
            comp("zord_white_tiger_megazord", "tiger_armor", "Reinforced Tiger Chassis", "Warrior Plating", "Layered ceremonial chest and shoulder armor boosting durability.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 74, 8, 12, 1),
        ),
        "zord_dragonzord" to listOf(
            comp("zord_dragonzord", "drill_tail", "Armored Drill Tail", "Melee & Stagger", "Spinning steel-emerald drill tail increasing physical smash.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.X, ZordMaterialId.X_A, 42, 17, 6, 1),
            comp("zord_dragonzord", "v_chest", "Dragon V-Chest Core", "Morphin Reactor", "Golden V-shield conduit amplifying energy output & hull.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.Z, ZordMaterialId.Y, 64, 14, 8, 1),
            comp("zord_dragonzord", "missiles", "Finger Missile Gauntlets", "Salvo Artillery", "10-tube finger missile pods maximizing explosive yield.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.X, ZordMaterialId.Z, 28, 19, 4, 1),
            comp("zord_dragonzord", "scales", "Sub-Aquatic Dorsal Scales", "Heavy Hull", "Emerald harbor-grade armor plating bracing against Kaiju blows.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 78, 6, 12, 0),
        ),
        "zord_turbo_red_lightning" to listOf(
            comp("zord_turbo_red_lightning", "engine", "V12 Turbocharger Engine", "Powertrain", "High-revving #01 engine boosting speed and reactor flow.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X, ZordMaterialId.X_A, 36, 15, 4, 2),
            comp("zord_turbo_red_lightning", "wheels", "Alloy Racing Wheels", "Drift Traction", "Precision-balanced #01 slick tires enhancing cornering speed.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.X, ZordMaterialId.Y, 34, 11, 6, 3),
            comp("zord_turbo_red_lightning", "chassis", "Crimson Aero Chassis", "Light Frame", "Reinforced gullwing racing body absorbing collision force.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 66, 8, 10, 1),
            comp("zord_turbo_red_lightning", "headlights", "Headlight Plasma Optics", "Beam Emitters", "Twin crimson headlamp plasma cannons focusing beam blasts.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.Z, ZordMaterialId.X, 24, 18, 4, 1),
        ),
        "zord_turbo_mountain_blaster" to listOf(
            comp("zord_turbo_mountain_blaster", "tires", "All-Terrain 4x4 Tires", "Suspension", "Oversized knobby mud-terrain wheels for heavy impacts.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.Y, ZordMaterialId.X, 52, 10, 9, 2),
            comp("zord_turbo_mountain_blaster", "bullbar", "Chrome Steel Bullbar", "Ramming Armor", "Reinforced #02 front bumper boosting physical crush & defense.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 76, 12, 12, 0),
            comp("zord_turbo_mountain_blaster", "siren", "Cobalt Siren Turret", "Roof Artillery", "Rapid-fire roof-mounted siren laser emitters.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Z, 30, 16, 6, 1),
            comp("zord_turbo_mountain_blaster", "drivetrain", "Torque Transfer Case", "4x4 Drive", "High-torque transfer box maintaining stability under siege.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.Z, ZordMaterialId.X_A, 48, 14, 8, 1),
        ),
        "zord_turbo_desert_thunder" to listOf(
            comp("zord_turbo_desert_thunder", "bulkhead", "Armored Rescue Bulkhead", "Siege Hull", "Thick #03 emerald van armor plating built to tank Kaiju blows.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 88, 7, 13, 0),
            comp("zord_turbo_desert_thunder", "axles", "6x6 Dual Rear Axles", "Heavy Traction", "Six-wheel armored drive providing unshakable footing.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.Y, ZordMaterialId.X, 56, 10, 10, 1),
            comp("zord_turbo_desert_thunder", "railgun", "Roof Siege Rail Cannon", "Heavy Ordnance", "High-caliber emerald turret blasting distant giants.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X_A, 32, 18, 5, 1),
            comp("zord_turbo_desert_thunder", "diesel", "Diesel-Grid Generator", "Power Core", "Steady high-torque powerplant feeding weapon charge.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X, ZordMaterialId.Z, 50, 12, 8, 1),
        ),
        "zord_turbo_dune_star" to listOf(
            comp("zord_turbo_dune_star", "rollcage", "Tubular Rally Roll-Cage", "Buggy Frame", "Lightweight #04 desert cage balancing agility & protection.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 58, 10, 9, 1),
            comp("zord_turbo_dune_star", "paddles", "Sand-Paddle Tires", "Dune Grip", "Chunky desert traction tires for sharp kinetic drifts.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.X, ZordMaterialId.Y, 38, 12, 6, 3),
            comp("zord_turbo_dune_star", "foglights", "Solar Foglight Bar", "Optic Lasers", "Amber roof lightbar focusing high-intensity stun beams.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.Z, ZordMaterialId.X, 26, 18, 4, 1),
            comp("zord_turbo_dune_star", "intake", "Desert Turbine Intake", "Supercharger", "Dust-filtered turbo drive fueling rapid attack cycles.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X, ZordMaterialId.Z, 38, 14, 5, 2),
        ),
        "zord_turbo_wind_chaser" to listOf(
            comp("zord_turbo_wind_chaser", "wing", "Twin-Pylon Aero Wing", "Downforce", "Rear spoiler optimizing Mach-speed pursuit & evasion.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X, ZordMaterialId.X_A, 34, 14, 5, 3),
            comp("zord_turbo_wind_chaser", "canopy", "Slipstream Bubble Canopy", "Aero Hull", "Rose-pink aerodynamic bodywork slicing through resistance.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 58, 9, 9, 1),
            comp("zord_turbo_wind_chaser", "wheels", "White Aero Alloy Wheels", "High-Speed", "Low-drag pink-white racing wheels boosting turn speed.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.X, ZordMaterialId.Y, 34, 11, 5, 2),
            comp("zord_turbo_wind_chaser", "pulser", "Sonic Pulse Emitter", "Disruptor", "Precision slipstream wave cannon targeting weak points.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 26, 18, 4, 1),
        ),
        "zord_robo_racer" to listOf(
            comp("zord_robo_racer", "shield", "Synergizer Riot Shield", "Guard Barrier", "Law-enforcement riot barrier absorbing incoming Titan blows.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 82, 8, 13, 0),
            comp("zord_robo_racer", "blaster", "Robo Blaster Sidearm", "Heavy Cannon", "Oversized law cannon delivering pinpoint verdict shots.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 19, 5, 1),
            comp("zord_robo_racer", "sirens", "Cruiser Lightbar Pauldrons", "Siren Array", "Red & cyan interceptor beacons disrupting enemy focus.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 40, 13, 7, 2),
            comp("zord_robo_racer", "core", "Battle Mode Centurion Core", "Power Drive", "High-output police reactor sustaining shields and sirens.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 54, 13, 8, 1),
        ),
        "zord_crimson_beetle" to listOf(
            comp("zord_crimson_beetle", "horn", "Crimson Rhinoceros Horn", "Armor Piercer", "Rocket-boosted forward horn built to shatter Kaiju guards.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.X, ZordMaterialId.Z, 36, 20, 5, 1),
            comp("zord_crimson_beetle", "carapace", "Segmented Scarlet Carapace", "Insectizord Hull", "Domed crimson chitin plating deflecting oblique hits.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 74, 9, 11, 0),
            comp("zord_crimson_beetle", "cannons", "Dorsal Thunder Cannons", "Beam Array", "Twin carapace laser barrels discharging crimson lightning.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.Z, ZordMaterialId.X, 30, 17, 4, 2),
            comp("zord_crimson_beetle", "legs", "Hexapod Thruster Legs", "Ground Drive", "Six gold-jointed insectoid crawler legs for lunge speed.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.X, ZordMaterialId.Y, 44, 12, 6, 2),
        ),
        "zord_navy_beetle" to listOf(
            comp("zord_navy_beetle", "pincers", "Gold Stag Mandible Pincers", "Clamping Jaw", "Twin serrated golden stag pincers immobilizing giant foes.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Y, ZordMaterialId.X_A, 48, 17, 9, 1),
            comp("zord_navy_beetle", "hull", "Cobalt Armored Elytra", "Heavy Shell", "Reinforced navy carapace engineered for sustained siege combat.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.Z, 84, 7, 14, 0),
            comp("zord_navy_beetle", "turrets", "Megavolt Dorsal Turrets", "Artillery", "Twin cobalt lightning turrets suppressing enemy guards.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.Z, ZordMaterialId.X, 42, 16, 7, 1),
            comp("zord_navy_beetle", "crawlers", "Siege Crawler Treads", "Stabilizers", "Broad hexapod treads anchoring recoil during salvos.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.X, ZordMaterialId.X_A, 50, 10, 8, 2),
        ),
        "zord_dino_megazord" to listOf(
            comp("zord_dino_megazord", "core", "Tyranno Fusion Core", "Central Reactor", "Five-Zord Morphin powerplant driving 120-cap Megazord output.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 64, 16, 8, 1),
            comp("zord_dino_megazord", "mastodon", "Mastodon Shield Assembly", "Armored Defense", "Cryo-armored Mastodon head shield & black shoulder pauldrons.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 86, 8, 14, 0),
            comp("zord_dino_megazord", "sword", "Power Sword Conduit", "Finisher Blade", "Summons lightning-forged steel for the Power Sword Finisher.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 21, 5, 1),
            comp("zord_dino_megazord", "legs", "Tricera-Saber Leg Greaves", "Twin Drive", "Synchronized blue & yellow leg actuators boosting stride tempo.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.X, ZordMaterialId.Y, 48, 11, 7, 2),
        ),
        "zord_dragonzord_battle_mode" to listOf(
            comp("zord_dragonzord_battle_mode", "dragon_chest", "Dragon V-Chest Breastplate", "Four-Zord Reactor", "Emerald-and-gold filigree Dragon breastplate driving 120-cap Megazord fury.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 66, 17, 8, 1),
            comp("zord_dragonzord_battle_mode", "mastodon_fists", "Mastodon Battle Gauntlets", "Heavy Brawling", "Shared black-gold-red Mastodon pauldrons & armored punching fists.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 84, 10, 14, 0),
            comp("zord_dragonzord_battle_mode", "power_staff", "Drill-Tail Power Staff", "Finisher Lance", "Dragonzord's detachable spinning drill-tail lance for devastating finishers.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 22, 5, 1),
            comp("zord_dragonzord_battle_mode", "dino_greaves", "Z-Plate & Dino Leg Greaves", "Combined Stride", "Dragon Z-emblem thigh plates locked over Triceratops & Sabertooth legs.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.X, ZordMaterialId.Y, 50, 12, 7, 2),
        ),
        "zord_thundersaurus" to listOf(
            comp("zord_thundersaurus", "jaw", "Tyranno Jaw Reactor", "Dino Gem Core", "Fierce red-gold chest jaw channeling Dino Gem fire.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 62, 17, 8, 1),
            comp("zord_thundersaurus", "drill", "Tricera Spinning Drill Arm", "Armor Breaker", "High-torque blue drill gauntlets shredding Kaiju armor.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.X, ZordMaterialId.Z, 36, 21, 5, 1),
            comp("zord_thundersaurus", "crest", "Ptera Wing Crest Collar", "Aero Mobility", "Golden Ptera chest wings sharpening reaction speed.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X, ZordMaterialId.Y, 44, 12, 6, 2),
            comp("zord_thundersaurus", "greaves", "Tyranno Armored Greaves", "Heavy Stance", "Fortified black-crimson legs sustaining full drill torque.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 84, 8, 13, 0),
        ),
        "zord_delta_squad" to listOf(
            comp("zord_delta_squad", "blaster", "Judgment Blaster Array", "SWAT Ordnance", "Precision hyper-laser barrels for sustained Delta firepower.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 36, 21, 5, 1),
            comp("zord_delta_squad", "lightbar", "S.P.D. Patrol Sensors", "Lock-On Grid", "Overhead flashing lightbar optics accelerating target lock.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 42, 14, 6, 3),
            comp("zord_delta_squad", "cuffs", "Containment Shield Arm", "Riot Guard", "Hardlight containment cuffs & #1 chest armor plating.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 80, 9, 13, 0),
            comp("zord_delta_squad", "runners", "Delta Runner Thrusters", "Joint Drive", "Five synchronized Delta Runner engines fueling 120-cap output.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Y, 58, 14, 8, 1),
        ),
        "zord_solaris_titan" to listOf(
            comp("zord_solaris_titan", "boiler", "Solar Steam Boiler", "Mystic Furnace", "Golden locomotive core pumping arcane heat & 120-cap power.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 70, 15, 10, 1),
            comp("zord_solaris_titan", "cowcatcher", "Rune Cowcatcher Plating", "Bastion Hull", "Arcane train greaves & boiler shields shrugging off blows.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 92, 7, 15, 0),
            comp("zord_solaris_titan", "spear", "Solaris Mystic Spear", "Finisher Lance", "Channeled solar spear unleashing Ancient Mystic flares.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 20, 6, 1),
            comp("zord_solaris_titan", "wings", "Astral Locomotive Wings", "Flight Array", "Golden mystic wings balancing speed and solar sweep.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X, ZordMaterialId.Y, 48, 12, 7, 2),
        ),
        "zord_shogun_megazord" to listOf(
            comp("zord_shogun_megazord", "seal", "Red Ape Kanji Breastplate", "Five-Clan Armor", "Samurai fortress plate & golden temple crest reinforcement.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 86, 10, 14, 0),
            comp("zord_shogun_megazord", "saber", "Shogun Fire Saber", "Blazing Blade", "Forged Aquitian blade igniting searing Fire Saber finishers.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 22, 5, 1),
            comp("zord_shogun_megazord", "pauldrons", "Crane & Wolf Shoulder Drives", "Dual Arms", "White Crane & Blue Wolf limb synchronizers increasing speed.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X, ZordMaterialId.X_A, 56, 15, 8, 2),
            comp("zord_shogun_megazord", "kabuto", "Golden Kabuto Crest", "Command Optics", "Samurai crescent crown amplifying precision strikes.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Z, 44, 15, 7, 1),
        ),
        "zord_turbo_megazord" to listOf(
            comp("zord_turbo_megazord", "hood", "Red Lightning Hood Core", "Turbo Ignition", "#01 chest core & twin headlights synchronizing all 5 engines.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 64, 17, 8, 2),
            comp("zord_turbo_megazord", "tireshield", "Turbo Tire Shield", "Gyro Defense", "Spinning spoked tire shield deflecting colossal impacts.", ZordComponentVisualCategory.WHEELS_MOBILITY, ZordMaterialId.Y, ZordMaterialId.X_A, 84, 9, 14, 1),
            comp("zord_turbo_megazord", "saber", "Turbo Spinning Saber", "Spinout Blade", "High-RPM energized saber built for the Turbo Spinout!", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 36, 22, 5, 1),
            comp("zord_turbo_megazord", "boots", "Turbo Car-Nose Leg Clamps", "All-Terrain Base", "Desert Thunder & Dune Star/Wind Chaser combined leg frame.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.X, ZordMaterialId.Y, 60, 12, 10, 1),
        ),
        "zord_samurai_star" to listOf(
            comp("zord_samurai_star", "rotors", "Emerald Shuriken Rotors", "Flight & Blade", "Dual-purpose helicopter blades & spinning Battle Mode shield.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X, ZordMaterialId.X_A, 46, 17, 6, 3),
            comp("zord_samurai_star", "cockpit", "Samurai Amulet Core", "Transform Drive", "Instantaneous Chopper-to-Battle Mode transformation actuator.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 56, 16, 8, 2),
            comp("zord_samurai_star", "lasers", "Twin Nose Laser Cannons", "Aerial Ordnance", "High-accuracy emerald nose blasters for Chopper Mode strafing.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 32, 19, 5, 1),
            comp("zord_samurai_star", "plating", "Green Samurai Lamellar Armor", "Agile Hull", "Segmented emerald-gold armor engineered for fast transformations.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 74, 9, 12, 1),
        ),
        "zord_auric_giant" to listOf(
            comp("zord_auric_giant", "crest_crown", "Golden Centurion Crest", "Optic Command", "T-shaped golden helm crest & emerald brow gem sharpening battle focus.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 46, 13, 8, 2),
            comp("zord_auric_giant", "crimson_orb", "Crimson Chest Orb", "Ancient Reactor", "Glowing red chest orb radiating 120-cap Megazord-scale Conqueror energy.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 66, 16, 9, 1),
            comp("zord_auric_giant", "tiki_mantle", "Carved Tiki Stone Mantle", "Guardian Armor", "Rigid golden-trimmed Tiki back cloak & shoulder finials bracing heavy blows.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 88, 8, 15, 0),
            comp("zord_auric_giant", "giant_saber", "Colossal Sword of Auric", "Conqueror Blade", "Giant-scale Majin Saber with ornate asymmetrical golden knuckle-guard.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 21, 5, 1),
        ),
        "zord_ninjor_battle_mode" to listOf(
            comp("zord_ninjor_battle_mode", "kabuto_crest", "Crimson Samurai Kabuto", "Battle Optics", "Red kabuto helmet & golden horseshoe N-crest locking onto titanic weakpoints.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 44, 15, 7, 3),
            comp("zord_ninjor_battle_mode", "flame_n_core", "Flame-N Temple Core", "Fury Reactor", "Crimson-backed golden Flame-N chest emblem channeling blazing temple power.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 62, 18, 8, 2),
            comp("zord_ninjor_battle_mode", "pauldron_tassets", "Gilded Samurai Pauldrons", "Battle Plating", "Oversized indigo-navy shoulder armor & flared samurai tassets deflecting blows.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 82, 10, 14, 0),
            comp("zord_ninjor_battle_mode", "colossal_katana", "Colossal Temple Katana", "Samurai Blade", "Giant beveled steel katana & golden tsuba engineered for Temple Fury strikes.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 32, 23, 5, 1),
        ),
        AuricConquerorRules.TOROZORD_ID to listOf(
            comp(AuricConquerorRules.TOROZORD_ID, "toro_horns", "Obsidian Taurus Crest & Horns", "Taurus Optics", "Swept golden Taurus horns and crimson-gold helmet optics locking onto giant adversaries.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 46, 15, 7, 3),
            comp(AuricConquerorRules.TOROZORD_ID, "mega_crest", "Emerald Hex Core & Chains", "Defender Reactor", "Hexagonal emerald shoulder cores and chained silver chest V-armor fueling Taurus Mode Change.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 66, 18, 8, 2),
            comp(AuricConquerorRules.TOROZORD_ID, "twin_bull_sword", "Twin Bull Sword", "Double-Ended Blade", "Dual-tipped golden spear-blade summoned cleanly during Twin Bull Sword whirlwind slashes.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 22, 5, 2),
            comp(AuricConquerorRules.TOROZORD_ID, "knight_axe", "Knight Axe & Taurus Chassis", "Finisher Axe", "Heavy obsidian-gold Taurus plating paired with the colossal double-bladed Knight Axe for decisive finishers.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 86, 12, 15, 0),
        ),
        "zord_red_dragon_thunder" to listOf(
            comp("zord_red_dragon_thunder", "dragon_horns", "Celestial Dragon Crest", "Optic & Flame", "Twin golden dragon horns and glowing visor sensors sharpening Dragon-Form strikes.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 44, 16, 6, 3),
            comp("zord_red_dragon_thunder", "qi_furnace", "Thunder Qi Reactor", "Transform Core", "Ancient crimson-gold core fueling seamless Dragon-to-Warrior Mode shifts.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 60, 17, 8, 2),
            comp("zord_red_dragon_thunder", "dragon_scales", "Articulated Dragon Scales", "Thunder Hull", "Segmented crimson and matte-black dragon plates folding into Warrior Mode armor.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 78, 10, 13, 1),
            comp("zord_red_dragon_thunder", "power_staff", "Red Dragon Power Staff", "Warrior Weapon", "Twin-tipped crimson-gold martial staff wielded in Warrior Mode finishers.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 21, 5, 2),
        ),
        "zord_astro_megazord" to listOf(
            comp("zord_astro_megazord", "astro_saber", "Astro Saber Conduit", "Finisher Blade", "Energized cobalt-gold cosmic blade forged for Orbital Crescent Strikes.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 21, 5, 2),
            comp("zord_astro_megazord", "astro_shield", "Winged Astro Shield", "Orbital Guard", "Delta-winged hull shield plating deflecting heavy starship impacts.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 82, 9, 14, 0),
            comp("zord_astro_megazord", "shuttle_head", "NASADA Shuttle Dock Crest", "Command Bridge", "Orbital shuttle visor & bridge sensors accelerating target lock.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 44, 15, 7, 3),
            comp("zord_astro_megazord", "megaship_thrusters", "Astro Megaship Ion Core", "Hyperspace Drive", "Hyper-speed starship thrusters powering 120-cap Megazord transformations.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 64, 16, 8, 2),
        ),
        "zord_astro_megaship" to listOf(
            comp("zord_astro_megaship", "dorsal_turrets", "Dorsal Twin Laser Turrets", "Orbital Battery", "Twin cobalt-gold starship laser turrets sweeping enemy interceptors.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 21, 5, 2),
            comp("zord_astro_megaship", "deflector_hull", "Deflector Hull Plating", "Escort Shield", "Reinforced orbital hull and forward deflector arrays shielding escorted shuttles.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 84, 9, 15, 0),
            comp("zord_astro_megaship", "deca_bridge", "D.E.C.A. Command Bridge Sensors", "Deep-Space Radar", "Automated starship targeting and atmospheric guidance telemetry.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 44, 15, 7, 3),
            comp("zord_astro_megaship", "hyper_warp_core", "Hyper-Warp Ion Thrusters", "Hyperspace Drive", "High-output KO-35 / NASADA starship engines built for atmospheric ascent and deep space.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 64, 16, 8, 2),
        ),
        "zord_mega_winger" to listOf(
            comp("zord_mega_winger", "winger_cannon", "Winger Cannon Array", "Orbital Rifle", "Twin-barrel silver-crimson cannon firing KO-35 hyper-plasma bolts.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 22, 5, 2),
            comp("zord_mega_winger", "delta_wings", "Detachable Silver Delta Wings", "Aero Thrusters", "Supersonic flight wings powering seamless Ship <-> Warrior transformations.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X_A, ZordMaterialId.Z, 56, 16, 7, 3),
            comp("zord_mega_winger", "ko35_hull", "KO-35 Silver Alloy Frame", "Intercept Hull", "Reinforced silver-blue chest armor built for deep-space dogfights.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 78, 10, 13, 1),
            comp("zord_mega_winger", "silver_visor", "Silver Wing Targeting Visor", "Combat Optics", "Precision golden crest optics locking supersonic targets across orbit.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 44, 16, 6, 3),
        ),
        "zord_condor_galactazord" to listOf(
            comp("zord_condor_galactazord", "condor_crest", "Condor Forehead Crest & Optics", "Raptor Sensors", "Emerald forehead crest, yellow antennae spike, and crimson raptor eyes.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 42, 16, 6, 3),
            comp("zord_condor_galactazord", "condor_wings", "Splayed Feather-Blade Wings", "Aero Propulsion", "Mechanical silver-rooted wings and golden Beast Mode membranes.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X_A, ZordMaterialId.Z, 52, 16, 7, 3),
            comp("zord_condor_galactazord", "condor_armor", "Emerald Segmented Breastplate", "Mirinoi Hull", "Articulated emerald chest plates & silver V-collar framing.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 74, 10, 12, 1),
            comp("zord_condor_galactazord", "condor_talons", "Blocky Gold Wing & Talon Claws", "Raptor Strike", "Reinforced golden 3-clawed hands & 3-toed talons tearing enemy armor.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 21, 5, 2),
        ),
        "zord_stratoforce_megazord" to listOf(
            comp("zord_stratoforce_megazord", "stratoforce_helmet", "Stratoforce Wing-Fin Helmet", "Command Optics", "Blue T-stabilizer crown, crimson slit optics, yellow hex vents & silver slatted ear fins.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 46, 16, 7, 3),
            comp("zord_stratoforce_megazord", "boomerang_chest", "Yellow-Red Boomerang Chest Wing", "Phoenix Guard", "Detachable bright yellow boomerang chest crest with crimson inner trim & chest core.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 82, 11, 14, 1),
            comp("zord_stratoforce_megazord", "gigawing_thrusters", "Five-Jet GigaWing Ion Array", "Stratosphere Drive", "Synchronized GigaWing 1–5 jet engines powering Aircraft & Phoenix Beast shifts.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X_A, ZordMaterialId.Z, 64, 16, 8, 3),
            comp("zord_stratoforce_megazord", "phoenix_furnace", "Phoenix Galactabeast Solar Core", "Orion Reactor", "Sapphire-orange Phoenix chest furnace fueling 120-cap Stratoforce finishers.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 36, 22, 6, 2),
        ),
        "zord_super_zeo_1" to listOf(
            comp("zord_super_zeo_1", "circle_core", "Domed Pink Circle Core", "Sub-Crystal I", "Circular pink chest reactor channeling Super Zeo Gem I energy.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 56, 16, 8, 2),
            comp("zord_super_zeo_1", "shoulder_pods", "Cylindrical Silver Shoulder Pods", "Ring Emitters", "Twin upright silver shoulder towers housing orbital ring lasers.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 34, 20, 5, 2),
            comp("zord_super_zeo_1", "oval_visor", "Pink Oval Visor Helmet", "Target Optics", "Rounded pink helmet with dark oval visor and white mouthplate.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 42, 15, 7, 3),
            comp("zord_super_zeo_1", "knee_greaves", "Pink Knee-Orb Silver Greaves", "Docking Boots", "Silver lower legs with pink circular knee caps that form the Megazord boots.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 74, 10, 13, 1),
        ),
        "zord_super_zeo_2" to listOf(
            comp("zord_super_zeo_2", "twin_capsules", "Vertical Gold Twin-Capsule Chest", "Sub-Crystal II", "Dual rounded golden vertical pill-bars storing high-voltage Zeo charge.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 58, 16, 8, 2),
            comp("zord_super_zeo_2", "double_visor", "Double-Bar Slit Visor Helmet", "Twin Beam Optics", "Yellow helmet with twin horizontal black visor slits firing synchronized lasers.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.Z, ZordMaterialId.X, 36, 20, 5, 2),
            comp("zord_super_zeo_2", "ribbed_pauldrons", "Silver Ribbed Shoulder Pauldrons", "Megazord Shoulders", "Heavy silver shoulder blocks that transform into the Megazord shoulder armor.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 76, 10, 13, 1),
            comp("zord_super_zeo_2", "back_fin", "Golden Aero Dorsal Fin", "Thruster Stabilizer", "Rear yellow delta stabilizer accelerating dash & docking maneuvers.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X, ZordMaterialId.Y, 44, 14, 7, 3),
        ),
        "zord_super_zeo_3" to listOf(
            comp("zord_super_zeo_3", "triangle_prism", "Cobalt Inverted-Triangle Chest", "Sub-Crystal III", "Large blue triangular prism torso refracting Super Zeo Gem III beams.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 36, 21, 6, 2),
            comp("zord_super_zeo_3", "triangular_helm", "Apex Fin Triangle Visor Helm", "Prism Optics", "Cobalt helmet with silver vertical fin crest and black triangular visor.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 44, 15, 7, 3),
            comp("zord_super_zeo_3", "waist_core", "Black-Gold Geometric Pelvis", "Megazord Waist", "Armored black waist with twin yellow triangles forming the Megazord lower torso.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 58, 16, 8, 2),
            comp("zord_super_zeo_3", "cobalt_greaves", "Blue-Striped Flared Greaves", "Prism Stride", "Silver-and-cobalt armored legs reinforcing high-speed charges.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 74, 10, 13, 1),
        ),
        "zord_super_zeo_4" to listOf(
            comp("zord_super_zeo_4", "rectangle_slab", "Emerald Vertical Rectangle Chest", "Sub-Crystal IV", "Massive green rectangular chest monolith radiating Super Zeo Gem IV gravity.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 86, 10, 15, 0),
            comp("zord_super_zeo_4", "fluted_helmet", "Three-Stripe Rectangular Visor Helm", "Monolith Optics", "Green helmet with three white vertical forehead bars and wide dark visor.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 46, 14, 8, 2),
            comp("zord_super_zeo_4", "block_shoulders", "Heavy Silver Block Pauldrons", "Siege Actuators", "Squared silver shoulder housings delivering crushing monolith slams.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 36, 20, 6, 1),
            comp("zord_super_zeo_4", "emerald_pillars", "Megazord Lower-Leg Pillars", "Gravity Greaves", "Reinforced green-and-black lower leg pillars forming the Megazord shin armor.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 64, 15, 9, 2),
        ),
        "zord_super_zeo_5" to listOf(
            comp("zord_super_zeo_5", "red_star_chest", "Five-Pointed Crimson Star Torso", "Sub-Crystal V", "Iconic raised five-pointed red star chest emblem housing Super Zeo Gem V.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 62, 18, 8, 2),
            comp("zord_super_zeo_5", "star_cone_helm", "Conical Red Star-Apex Helmet", "Vanguard Optics", "Pointed red top-star cone helmet with silver trim and dark star visor.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 44, 16, 7, 3),
            comp("zord_super_zeo_5", "star_shoulders", "Pointed Star-Wing Pauldrons", "Supernova Array", "Horizontal star-point shoulder tips firing five-point supernova rays.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 36, 22, 5, 2),
            comp("zord_super_zeo_5", "crimson_greaves", "Silver-Crimson Star Greaves", "Core Docking Frame", "Silver-and-red segmented legs anchoring the Super Zeo Megazord central torso.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 76, 11, 13, 1),
        ),
        "zord_super_zeo_megazord" to listOf(
            comp("zord_super_zeo_megazord", "golden_star_helm", "Golden Five-Pointed Star Crown", "Triforian Helm", "Black-and-silver helmet crowned with a giant golden 5-pointed star crest & red visor.", ZordComponentVisualCategory.OPTICS_SENSOR, ZordMaterialId.X, ZordMaterialId.Y, 48, 17, 8, 3),
            comp("zord_super_zeo_megazord", "five_gem_torso", "Red Star & Yellow Capsule Torso", "Five-Gem Reactor", "Central Red Star chest flanked by Yellow rounded capsule pauldrons & Blue Triangle waist.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 68, 18, 10, 2),
            comp("zord_super_zeo_megazord", "twin_zeo_sabers", "Twin Super Zeo Sabers", "Dual Finisher Blades", "Paired Triforian Megazord sabers forged for the cosmic Saber Cross-Slash!", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 38, 24, 6, 2),
            comp("zord_super_zeo_megazord", "green_pink_greaves", "Green Pillar Greaves & Pink Circle Boots", "Combined Lower Frame", "Super Zeo IV green shin armor locked atop Super Zeo I pink-domed silver boots.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 88, 11, 15, 1),
        ),
    )

    private val defaultComboComponents: List<ZordComponentDef> = listOf(
        comp("combo_default", "superstructure", "Combined Superstructure", "Titan Frame", "Merged multi-Zord heavy structural lock.", ZordComponentVisualCategory.CHASSIS_ARMOR, ZordMaterialId.Y, ZordMaterialId.X_A, 80, 10, 14, 0),
        comp("combo_default", "dual_core", "Synchronized Reactor", "Overdrive Core", "Dual-Zord synchronized Morphin output.", ZordComponentVisualCategory.ENGINE_REACTOR, ZordMaterialId.X_A, ZordMaterialId.Z, 64, 16, 9, 2),
        comp("combo_default", "weapon_conduit", "Apex Weapon Conduit", "Combined Arms", "Fused finishing weaponry channel.", ZordComponentVisualCategory.WEAPON_SYSTEM, ZordMaterialId.Z, ZordMaterialId.X, 36, 22, 5, 1),
        comp("combo_default", "stabilizers", "Combined Maneuver Array", "Balance Drive", "Coordinated high-mass thrusters & stabilizers.", ZordComponentVisualCategory.PROPULSION_WINGS, ZordMaterialId.X, ZordMaterialId.Y, 50, 13, 8, 2),
    )

    fun componentsFor(zordId: String): List<ZordComponentDef> =
        componentsByZord[zordId] ?: defaultComboComponents.map { it.copy(zordId = zordId) }

    fun componentLevel(owned: OwnedZord?, componentId: String): Int =
        (owned?.componentLevels?.get(componentId)?.toInt() ?: 0).coerceIn(0, MAX_COMPONENT_LEVEL)

    fun aggregateBonuses(zordId: String, owned: OwnedZord?): ZordComponentStatTotals {
        val comps = componentsFor(zordId)
        var hp = 0
        var atk = 0
        var def = 0
        var spd = 0
        comps.forEach { c ->
            val lvl = componentLevel(owned, c.id)
            if (lvl > 0) {
                hp += c.hpPerLevel * lvl
                atk += c.atkPerLevel * lvl
                def += c.defPerLevel * lvl
                spd += (c.spdPerLevel * lvl) / 2
            }
        }
        return ZordComponentStatTotals(hp = hp, atk = atk, def = def, spd = spd)
    }

    fun previewComponentUpgrade(
        zordId: String,
        componentId: String,
        owned: OwnedZord?,
        profile: PlayerProfile,
    ): ZordComponentUpgradePreview? {
        val compDef = componentsFor(zordId).find { it.id == componentId } ?: return null
        val curLvl = componentLevel(owned, componentId)
        val isMaxed = curLvl >= compDef.maxLevel || owned?.unlocked != true
        val nextLvl = (curLvl + 1).coerceAtMost(compDef.maxLevel)

        val coins = if (isMaxed) 0L else 180L + nextLvl * 110L
        val cores = if (isMaxed || nextLvl < 4) 0L else (nextLvl / 3L).coerceAtLeast(1L)
        val mats = if (isMaxed) {
            emptyMap()
        } else {
            buildMap {
                put(compDef.primaryMaterial, 1L + (nextLvl / 3L))
                if (nextLvl >= 3) {
                    val secAmount = 1L + ((nextLvl - 2) / 4L)
                    put(compDef.secondaryMaterial, (get(compDef.secondaryMaterial) ?: 0L) + secAmount)
                }
            }
        }
        val ownedMats = ZordMaterialId.entries.associateWith { ZordMaterialCatalog.materialBalance(profile, it) }

        return ZordComponentUpgradePreview(
            component = compDef,
            currentLevel = curLvl,
            nextLevel = nextLvl,
            isMaxed = isMaxed,
            requiredCoins = coins,
            requiredCores = cores,
            requiredMaterials = mats,
            ownedCoins = profile.powerCoins,
            ownedCores = profile.upgradeCores,
            ownedMaterials = ownedMats,
            hpGain = if (isMaxed) 0 else compDef.hpPerLevel,
            atkGain = if (isMaxed) 0 else compDef.atkPerLevel,
            defGain = if (isMaxed) 0 else compDef.defPerLevel,
            spdGain = if (isMaxed) 0 else (((nextLvl * compDef.spdPerLevel) / 2) - ((curLvl * compDef.spdPerLevel) / 2)),
        )
    }

    fun freshBattleComponents(zordId: String): List<BattleComponentState> =
        componentsFor(zordId).map {
            BattleComponentState(
                componentId = it.id,
                name = it.name,
                visualCategory = it.visualCategory,
                integrity = 100,
            )
        }
}

data class ZordComponentStatTotals(
    val hp: Int = 0,
    val atk: Int = 0,
    val def: Int = 0,
    val spd: Int = 0,
)

// ============================================================================================
// DESTRUCTIBLE ARENAS & DIFFICULTY-GATED ENVIRONMENTAL HAZARDS (ZERO HAZARDS ON NORMAL)
// ============================================================================================

data class ZordArenaHazardDef(
    val id: String,
    val name: String,
    val warningMessage: String,
    val counterplayTip: String,
    val damagePercentMaxHp: Float,
    val affectsEnemyToo: Boolean = true,
    val hasInteractiveObject: Boolean = false,
    val interactiveObjectLabel: String = "",
    val accentColor: Color,
)

object ZordArenaHazardCatalog {
    fun hazardsForDifficulty(difficulty: StoryDifficulty): List<ZordArenaHazardDef> = when (difficulty) {
        StoryDifficulty.NORMAL -> emptyList()
        StoryDifficulty.HARD -> listOf(
            ZordArenaHazardDef(
                id = "hazard_overloaded_grid",
                name = "Overloaded Power Conduit",
                warningMessage = "City power conduit surging! Use Guard moves to reduce surge backlash.",
                counterplayTip = "Use Guard moves or clash Advantage to cut hazard damage — shocks Giant Enemy too.",
                damagePercentMaxHp = 0.06f,
                affectsEnemyToo = true,
                hasInteractiveObject = false,
                accentColor = MorphinGold,
            ),
        )
        StoryDifficulty.EXPERT -> listOf(
            ZordArenaHazardDef(
                id = "hazard_seismic_rupture",
                name = "Seismic Fault Rupture",
                warningMessage = "Tectonic quake building! Activate Coolant Pylon or brace with a Guard move.",
                counterplayTip = "Trigger the Coolant Pylon to stabilize components & stagger the Kaiju.",
                damagePercentMaxHp = 0.08f,
                affectsEnemyToo = true,
                hasInteractiveObject = true,
                interactiveObjectLabel = "Trigger Coolant Pylon",
                accentColor = CyberCyan,
            ),
        )
        StoryDifficulty.NIGHTMARE -> listOf(
            ZordArenaHazardDef(
                id = "hazard_plasma_storm",
                name = "Grid Plasma Firestorm",
                warningMessage = "High-voltage Morphin storm & collapsing skyline! Divert via Orbital Relay!",
                counterplayTip = "Activate Orbital Relay to turn the storm onto the Giant Boss!",
                damagePercentMaxHp = 0.10f,
                affectsEnemyToo = true,
                hasInteractiveObject = true,
                interactiveObjectLabel = "Overload Orbital Relay",
                accentColor = DangerRed,
            ),
        )
    }

    fun activeHazardForTurn(difficulty: StoryDifficulty, turnNumber: Int): ZordArenaHazardDef? {
        val list = hazardsForDifficulty(difficulty)
        if (list.isEmpty()) return null
        val triggerMod = when (difficulty) {
            StoryDifficulty.NORMAL -> return null
            StoryDifficulty.HARD -> 3
            StoryDifficulty.EXPERT -> 2
            StoryDifficulty.NIGHTMARE -> 2
        }
        return if (turnNumber > 0 && turnNumber % triggerMod == 0) {
            list[(turnNumber / triggerMod) % list.size]
        } else {
            null
        }
    }
}
