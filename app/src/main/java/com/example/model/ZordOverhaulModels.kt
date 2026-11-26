package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.hd2d.ZordComponentVisualCategory
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt

/**
 * Rock-Paper-Scissors Tactical Behavior System for Zord & Megazord combat.
 * ASSAULT > DISRUPT > GUARD > ASSAULT.
 */
enum class ZordCombatBehavior(
    val label: String,
    val shortLabel: String,
    val countersLabel: String,
    val accentColor: Color,
    val summary: String,
) {
    ASSAULT(
        label = "Assault",
        shortLabel = "ASL",
        countersLabel = "Counters Disrupt",
        accentColor = RangerCrimson,
        summary = "Aggressive frontal pressure & stagger impact. Beats Disrupt; countered by Guard.",
    ),
    GUARD(
        label = "Guard",
        shortLabel = "GRD",
        countersLabel = "Counters Assault",
        accentColor = CyberCyan,
        summary = "Armored bracing, deflection & component protection. Beats Assault; countered by Disrupt.",
    ),
    DISRUPT(
        label = "Disrupt",
        shortLabel = "DSR",
        countersLabel = "Counters Guard",
        accentColor = ShadowViolet,
        summary = "Precision disabling, armor breach & energy disruption. Beats Guard; countered by Assault.",
    );

    fun counters(other: ZordCombatBehavior): Boolean = when (this) {
        ASSAULT -> other == DISRUPT
        DISRUPT -> other == GUARD
        GUARD -> other == ASSAULT
    }
}

enum class BehaviorMatchupOutcome(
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
        label = "Counter Advantage",
        shortBadge = "ADVANTAGE",
        damageMultiplier = 1.32f,
        staggerGain = 34,
        energyGainBonus = 14,
        incomingDamageMultiplier = 0.78f,
        componentStressRisk = 0,
        accentColor = DragonEmerald,
    ),
    NEUTRAL(
        label = "Even Matchup",
        shortBadge = "NEUTRAL",
        damageMultiplier = 1.00f,
        staggerGain = 18,
        energyGainBonus = 6,
        incomingDamageMultiplier = 1.00f,
        componentStressRisk = 1,
        accentColor = MorphinGold,
    ),
    DISADVANTAGE(
        label = "Countered Stance",
        shortBadge = "DISADVANTAGE",
        damageMultiplier = 0.76f,
        staggerGain = 8,
        energyGainBonus = 0,
        incomingDamageMultiplier = 1.24f,
        componentStressRisk = 2,
        accentColor = DangerRed,
    ),
}

object ZordBehaviorMatrix {
    fun evaluate(
        playerBehavior: ZordCombatBehavior,
        enemyBehavior: ZordCombatBehavior,
    ): BehaviorMatchupOutcome = when {
        playerBehavior.counters(enemyBehavior) -> BehaviorMatchupOutcome.ADVANTAGE
        enemyBehavior.counters(playerBehavior) -> BehaviorMatchupOutcome.DISADVANTAGE
        else -> BehaviorMatchupOutcome.NEUTRAL
    }

    /**
     * Picks an enemy's deterministic next telegraphed behavior so players can read
     * the telegraph and respond tactically.
     */
    fun nextEnemyBehavior(
        enemyId: String,
        turnNumber: Int,
        difficulty: StoryDifficulty,
    ): ZordCombatBehavior {
        val hash = enemyId.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
        val pattern = when {
            "serpentera" in enemyId.lowercase() || "drakkon" in enemyId.lowercase() ->
                listOf(ZordCombatBehavior.ASSAULT, ZordCombatBehavior.DISRUPT, ZordCombatBehavior.ASSAULT, ZordCombatBehavior.GUARD)
            "cyclopsis" in enemyId.lowercase() || "omni" in enemyId.lowercase() ->
                listOf(ZordCombatBehavior.GUARD, ZordCombatBehavior.DISRUPT, ZordCombatBehavior.ASSAULT)
            "goldar" in enemyId.lowercase() ->
                listOf(ZordCombatBehavior.ASSAULT, ZordCombatBehavior.GUARD, ZordCombatBehavior.DISRUPT)
            difficulty == StoryDifficulty.NIGHTMARE ->
                listOf(ZordCombatBehavior.DISRUPT, ZordCombatBehavior.GUARD, ZordCombatBehavior.ASSAULT)
            else ->
                listOf(ZordCombatBehavior.ASSAULT, ZordCombatBehavior.GUARD, ZordCombatBehavior.DISRUPT)
        }
        return pattern[(turnNumber + hash) % pattern.size]
    }
}

/**
 * Dedicated 4-category action menu reserved exclusively for combined Megazords & Rank-100 Combos.
 */
enum class MegazordActionCategory(
    val label: String,
    val shortLabel: String,
    val energyCost: Int,
    val baseEnergyGain: Int,
    val accentColor: Color,
) {
    PHYSICAL_ATTACK("Physical Attack", "PHYSICAL", energyCost = 0, baseEnergyGain = 24, accentColor = DragonEmerald),
    SPECIAL_ATTACK("Special Attack", "SPECIAL", energyCost = 45, baseEnergyGain = 0, accentColor = RangerCrimson),
    DEFENSE("Defense Systems", "DEFENSE", energyCost = 15, baseEnergyGain = 10, accentColor = CyberCyan),
    FINISHER("Megazord Finisher", "FINISHER", energyCost = 100, baseEnergyGain = 0, accentColor = MorphinGold),
}

data class IndividualZordAbilityDef(
    val name: String,
    val isSignature: Boolean,
    val energyCost: Int,
    val baseEnergyGain: Int,
    val multiplier: Float,
    val inflictsBurn: Boolean = false,
    val breaksGuard: Boolean = false,
    val description: String,
)

data class MegazordCategoryMoveDef(
    val category: MegazordActionCategory,
    val name: String,
    val multiplier: Float,
    val shieldPercent: Float = 0f,
    val stabilizesComponent: Boolean = false,
    val inflictsBurn: Boolean = false,
    val breaksGuard: Boolean = false,
    val description: String,
)

/**
 * Unified combat profile distinguishing Individual Zords (2 moves, 2/3 behaviors, 80 Energy Cap)
 * from Combined Megazords & Rank-100 Combinations (4-category menu, all 3 behaviors, 120 Energy Cap).
 */
data class ZordCombatProfile(
    val zordId: String,
    val isMegazord: Boolean,
    val maxEnergy: Int,
    val allowedBehaviors: Set<ZordCombatBehavior>,
    val missingBehaviorReason: String?,
    val specializationBehavior: ZordCombatBehavior?,
    val individualMoves: List<IndividualZordAbilityDef>,
    val megazordMoves: Map<MegazordActionCategory, MegazordCategoryMoveDef>,
) {
    val defaultBehavior: ZordCombatBehavior
        get() = specializationBehavior ?: allowedBehaviors.firstOrNull() ?: ZordCombatBehavior.ASSAULT
}

object ZordCombatReworkCatalog {
    const val INDIVIDUAL_ZORD_MAX_ENERGY = 80
    const val MEGAZORD_MAX_ENERGY = 120

    private fun buildIndividual(
        zordId: String,
        behaviorA: ZordCombatBehavior,
        behaviorB: ZordCombatBehavior,
        missingReason: String,
        primaryName: String,
        primaryDesc: String,
        primaryMult: Float = 1.12f,
        primaryBreaksGuard: Boolean = false,
        signatureName: String,
        signatureDesc: String,
        signatureMult: Float = 2.08f,
        signatureBurn: Boolean = true,
        signatureBreaksGuard: Boolean = true,
    ): ZordCombatProfile = ZordCombatProfile(
        zordId = zordId,
        isMegazord = false,
        maxEnergy = INDIVIDUAL_ZORD_MAX_ENERGY,
        allowedBehaviors = setOf(behaviorA, behaviorB),
        missingBehaviorReason = missingReason,
        specializationBehavior = null,
        individualMoves = listOf(
            IndividualZordAbilityDef(
                name = primaryName,
                isSignature = false,
                energyCost = 0,
                baseEnergyGain = 20,
                multiplier = primaryMult,
                breaksGuard = primaryBreaksGuard,
                description = primaryDesc,
            ),
            IndividualZordAbilityDef(
                name = signatureName,
                isSignature = true,
                energyCost = 40,
                baseEnergyGain = 0,
                multiplier = signatureMult,
                inflictsBurn = signatureBurn,
                breaksGuard = signatureBreaksGuard,
                description = signatureDesc,
            ),
        ),
        megazordMoves = emptyMap(),
    )

    private fun buildMegazord(
        zordId: String,
        specialization: ZordCombatBehavior,
        physicalName: String,
        physicalDesc: String,
        physicalMult: Float,
        specialName: String,
        specialDesc: String,
        specialMult: Float,
        defenseName: String,
        defenseDesc: String,
        finisherName: String,
        finisherDesc: String,
        finisherMult: Float,
    ): ZordCombatProfile = ZordCombatProfile(
        zordId = zordId,
        isMegazord = true,
        maxEnergy = MEGAZORD_MAX_ENERGY,
        allowedBehaviors = ZordCombatBehavior.entries.toSet(),
        missingBehaviorReason = null,
        specializationBehavior = specialization,
        individualMoves = emptyList(),
        megazordMoves = mapOf(
            MegazordActionCategory.PHYSICAL_ATTACK to MegazordCategoryMoveDef(
                category = MegazordActionCategory.PHYSICAL_ATTACK,
                name = physicalName,
                multiplier = physicalMult,
                breaksGuard = true,
                description = physicalDesc,
            ),
            MegazordActionCategory.SPECIAL_ATTACK to MegazordCategoryMoveDef(
                category = MegazordActionCategory.SPECIAL_ATTACK,
                name = specialName,
                multiplier = specialMult,
                inflictsBurn = true,
                breaksGuard = true,
                description = specialDesc,
            ),
            MegazordActionCategory.DEFENSE to MegazordCategoryMoveDef(
                category = MegazordActionCategory.DEFENSE,
                name = defenseName,
                multiplier = 0.40f,
                shieldPercent = 0.24f,
                stabilizesComponent = true,
                description = defenseDesc,
            ),
            MegazordActionCategory.FINISHER to MegazordCategoryMoveDef(
                category = MegazordActionCategory.FINISHER,
                name = finisherName,
                multiplier = finisherMult,
                inflictsBurn = true,
                breaksGuard = true,
                description = finisherDesc,
            ),
        ),
    )

    private val profiles: Map<String, ZordCombatProfile> = listOf(
        // === 10 INDIVIDUAL ZORDS (Exactly 2 Offensive Moves, Exactly 2 of 3 Behaviors, Cap = 80 Energy) ===
        buildIndividual(
            zordId = "zord_white_falcon",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Guard: lightweight aerial avionics cannot lock into heavy ground fortification.",
            primaryName = "Falcon Talon Swoop",
            primaryDesc = "High-velocity diving talon strike backed by Ninja White Light.",
            primaryMult = 1.15f,
            primaryBreaksGuard = true,
            signatureName = "Wingtip Dual-Missile Barrage",
            signatureDesc = "Fires twin crimson wingtip missile pods in a searing strafing run.",
            signatureMult = 2.15f,
        ),
        buildIndividual(
            zordId = "zord_dragonzord",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.GUARD,
            missingReason = "Lacks Disrupt: heavy Godzilla-class dinosaur frame prioritizes brute assault and armored scales.",
            primaryName = "Steel Drill Tail Slam",
            primaryDesc = "Swings the armored drill tail to smash Kaiju stances.",
            primaryMult = 1.16f,
            primaryBreaksGuard = true,
            signatureName = "Finger Missile Salvo",
            signatureDesc = "Unleashes Dragonzord's iconic 10-tube finger missile detonation.",
            signatureMult = 2.18f,
        ),
        buildIndividual(
            zordId = "zord_crimson_beetle",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Guard: aggressive rhinoceros-beetle assault tank trades shield bracing for horn penetration.",
            primaryName = "Crimson Horn Ram",
            primaryDesc = "Rocket-boosted rhinoceros horn thrust piercing giant armor.",
            primaryMult = 1.18f,
            primaryBreaksGuard = true,
            signatureName = "Twin Thunder Laser Overdrive",
            signatureDesc = "Discharges dorsal crimson thunder cannons to overload enemy defenses.",
            signatureMult = 2.22f,
        ),
        buildIndividual(
            zordId = "zord_navy_beetle",
            behaviorA = ZordCombatBehavior.GUARD,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Assault: heavy stag-beetle artillery crawler excels at clamping and fortification rather than blitz charges.",
            primaryName = "Navy Stag Pincer Clamp",
            primaryDesc = "Crushes and locks target appendages with serrated gold mandibles.",
            primaryMult = 1.12f,
            primaryBreaksGuard = true,
            signatureName = "Megavolt Dorsal Siege",
            signatureDesc = "Fires dual cobalt lightning artillery salvoes from braced dorsal turrets.",
            signatureMult = 2.14f,
        ),
        buildIndividual(
            zordId = "zord_turbo_red_lightning",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Guard: streamlined hyper-speed sports chassis sacrifices heavy armor plating.",
            primaryName = "Nitro Fender Drift",
            primaryDesc = "Blistering high-speed ram off a redline Turbo drift.",
            primaryMult = 1.15f,
            primaryBreaksGuard = false,
            signatureName = "Headlight Plasma Overdrive",
            signatureDesc = "Twin headlamp plasma emitters fire blinding high-heat beams.",
            signatureMult = 2.14f,
        ),
        buildIndividual(
            zordId = "zord_turbo_mountain_blaster",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.GUARD,
            missingReason = "Lacks Disrupt: off-road 4x4 truck relies on bullbar impacts and rugged suspension.",
            primaryName = "Bullbar 4x4 Crush",
            primaryDesc = "Heavy cobalt truck bumper slam with all-terrain torque.",
            primaryMult = 1.14f,
            primaryBreaksGuard = true,
            signatureName = "Siren Turret Seismic Volley",
            signatureDesc = "Locks all-terrain brakes and unleashes roof siren cannon fire.",
            signatureMult = 2.10f,
        ),
        buildIndividual(
            zordId = "zord_turbo_desert_thunder",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.GUARD,
            missingReason = "Lacks Disrupt: heavy 6x6 armored siege rig focuses on durability and raw rail impact.",
            primaryName = "6x6 Axle Plow",
            primaryDesc = "Unstoppable emerald rescue rig ram through enemy lines.",
            primaryMult = 1.13f,
            primaryBreaksGuard = true,
            signatureName = "Desert Rail Cannon Blast",
            signatureDesc = "Roof-mounted heavy siege rail cannon scorches giant armor.",
            signatureMult = 2.12f,
        ),
        buildIndividual(
            zordId = "zord_turbo_dune_star",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Guard: open roll-cage desert rally buggy has minimal defensive bulk.",
            primaryName = "Sandstorm Buggy Tackle",
            primaryDesc = "Kicks up blinding desert grit in an agile flank impact.",
            primaryMult = 1.14f,
            primaryBreaksGuard = false,
            signatureName = "Solar Foglight Flash-Beam",
            signatureDesc = "Dazzling amber foglight array blinds and burns Kaiju optics.",
            signatureMult = 2.12f,
        ),
        buildIndividual(
            zordId = "zord_turbo_wind_chaser",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Guard: ultra-lightweight aero coupe relies on evasion and slipstream strikes.",
            primaryName = "Slipstream Aero Clip",
            primaryDesc = "Mach-speed rose coupe pass shearing target stabilizers.",
            primaryMult = 1.15f,
            primaryBreaksGuard = false,
            signatureName = "Wind Chaser Sonic Pulse",
            signatureDesc = "Releases focused twin-pylon aerodynamic shockwaves.",
            signatureMult = 2.15f,
        ),
        buildIndividual(
            zordId = "zord_robo_racer",
            behaviorA = ZordCombatBehavior.GUARD,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Assault: law-enforcement containment protocols prioritize riot defense and disarming.",
            primaryName = "Synergizer Shield Bash",
            primaryDesc = "Riot-shield strike disrupting giant aggressor balance.",
            primaryMult = 1.13f,
            primaryBreaksGuard = true,
            signatureName = "Robo Blaster Siren Verdict",
            signatureDesc = "Fires an intergalactic containment beam from the oversized Robo Blaster.",
            signatureMult = 2.16f,
        ),
        buildIndividual(
            zordId = "zord_samurai_star",
            behaviorA = ZordCombatBehavior.ASSAULT,
            behaviorB = ZordCombatBehavior.DISRUPT,
            missingReason = "Lacks Guard: single-pilot transforming Samurai Star prioritizes aerial velocity and rotor disruption.",
            primaryName = "Samurai Rotor Slash",
            primaryDesc = "High-RPM emerald rotor blade strike slicing giant enemy plating.",
            primaryMult = 1.16f,
            primaryBreaksGuard = true,
            signatureName = "Samurai Star Chopper Barrage",
            signatureDesc = "Unleashes spinning shuriken-rotor fire and twin emerald nose lasers.",
            signatureMult = 2.20f,
        ),

        // === 6 BASE MEGAZORDS & 3 RANK-100 COMBINATIONS (All 3 Behaviors, 4-Category Menu, Cap = 120 Energy) ===
        buildMegazord(
            zordId = "zord_dino_megazord",
            specialization = ZordCombatBehavior.GUARD,
            physicalName = "Mastodon Shield Bash",
            physicalDesc = "Crushes enemy guard with heavy five-Zord momentum (+Energy by RPS).",
            physicalMult = 1.24f,
            specialName = "Tricera Cranial Superbeam",
            specialDesc = "Twin cranial plasma cannons pierce armor and inflict Burn.",
            specialMult = 2.10f,
            defenseName = "Mastodon Fortress Brace",
            defenseDesc = "Raises cryo-armored Mastodon Shield (+24% Shield & stabilizes stressed parts).",
            finisherName = "Power Sword Final Slash",
            finisherDesc = "Summons the Morphin lightning Power Sword to cleave giant Kaiju in two.",
            finisherMult = 3.40f,
        ),
        buildMegazord(
            zordId = "zord_dragonzord_battle_mode",
            specialization = ZordCombatBehavior.ASSAULT,
            physicalName = "Mastodon Twin-Fist Crush",
            physicalDesc = "Four-Zord Mastodon gauntlets hammer Kaiju guard with emerald momentum.",
            physicalMult = 1.29f,
            specialName = "Dragon V-Chest Emerald Surge",
            specialDesc = "Discharges concentrated emerald-gold energy from the sculpted Dragon breastplate.",
            specialMult = 2.18f,
            defenseName = "Dragon Z-Plate Fortress Stance",
            defenseDesc = "Locks emerald thigh plates and Mastodon arms defensively (+24% Shield & cools core).",
            finisherName = "Dragon Power Staff Impale!",
            finisherDesc = "Wields the spinning Drill-Tail Power Staff to pierce and detonate giant adversaries!",
            finisherMult = 3.56f,
        ),
        buildMegazord(
            zordId = "zord_thundersaurus",
            specialization = ZordCombatBehavior.ASSAULT,
            physicalName = "Tricera Drill Charge",
            physicalDesc = "High-torque spinning drill ram through Kaiju defenses.",
            physicalMult = 1.28f,
            specialName = "Tyranno Flame Cannon",
            specialDesc = "Superheated Dino Gem furnace blast inflicting severe Burn.",
            specialMult = 2.16f,
            defenseName = "Ankylosaur Armor Lock",
            defenseDesc = "Braces armored Dino plating (+24% Shield & component cooling).",
            finisherName = "Dino Drill Extinction!",
            finisherDesc = "Full-throttle spinning Tyranno Drill finisher shattering giant hulls.",
            finisherMult = 3.45f,
        ),
        buildMegazord(
            zordId = "zord_delta_squad",
            specialization = ZordCombatBehavior.DISRUPT,
            physicalName = "Cyber Cuffs Grapple",
            physicalDesc = "Precision SWAT containment slam disrupting enemy stance.",
            physicalMult = 1.22f,
            specialName = "Delta Judgment Blaster",
            specialDesc = "Hyper-focused orbital judgment laser barrage.",
            specialMult = 2.14f,
            defenseName = "S.P.D. Hardlight Barrier",
            defenseDesc = "Projects tactical containment shielding (+24% Shield & resets system stress).",
            finisherName = "SWAT Containment Verdict!",
            finisherDesc = "Twin Delta Runner hyper-cannons execute maximum orbital containment.",
            finisherMult = 3.42f,
        ),
        buildMegazord(
            zordId = "zord_solaris_titan",
            specialization = ZordCombatBehavior.GUARD,
            physicalName = "Locomotive Steam Ram",
            physicalDesc = "Arcane iron boiler charge crushing Kaiju armor.",
            physicalMult = 1.24f,
            specialName = "Solar Furnace Runic Burst",
            specialDesc = "Channeling Briarwood runes into an arcane thermal beam.",
            specialMult = 2.16f,
            defenseName = "Rune-Ward Cowcatcher",
            defenseDesc = "Inscribes golden Mystic seals (+24% Shield & stabilizes stressed conduits).",
            finisherName = "Ancient Mystic Solar Flare!",
            finisherDesc = "Ignites all five Mystic Runes into a blinding solar supernova.",
            finisherMult = 3.46f,
        ),
        buildMegazord(
            zordId = "zord_shogun_megazord",
            specialization = ZordCombatBehavior.ASSAULT,
            physicalName = "Five-Clan Iron Gauntlet",
            physicalDesc = "Heavy Aquitian samurai strike shattering enemy defenses.",
            physicalMult = 1.28f,
            specialName = "Five-Shogunzord Volley",
            specialDesc = "Synchronized elemental plasma fire across all five Shogunzords.",
            specialMult = 2.18f,
            defenseName = "Samurai Fortress Stance",
            defenseDesc = "Locks crane and wolf pauldrons defensively (+24% Shield & steadies frame).",
            finisherName = "Shogun Fire Saber Judgment!",
            finisherDesc = "Blazing crimson-gold Shogun Fire Saber cleaves titanic adversaries.",
            finisherMult = 3.55f,
        ),
        buildMegazord(
            zordId = "zord_turbo_megazord",
            specialization = ZordCombatBehavior.ASSAULT,
            physicalName = "Turbo Tire Shield Bash",
            physicalDesc = "Five-Turbo combined kinetic slam shattering Kaiju stance.",
            physicalMult = 1.30f,
            specialName = "Turbo Headlight Superbeam",
            specialDesc = "All five Turbozord headlights discharge synchronized plasma beams.",
            specialMult = 2.22f,
            defenseName = "Gyro Tire Shield Guard",
            defenseDesc = "Spins the Turbo Tire Shield at Mach RPM (+24% Shield & cools Turbo drive).",
            finisherName = "Turbo Megazord Spinout!",
            finisherDesc = "Executes the legendary 360-degree high-speed Turbo Saber Spinout!",
            finisherMult = 3.60f,
        ),
        buildMegazord(
            zordId = "zord_auric_giant",
            specialization = ZordCombatBehavior.GUARD,
            physicalName = "Colossal Majin Saber Cleave",
            physicalDesc = "Titanic downward slash with the golden-hilted Sword of Auric.",
            physicalMult = 1.28f,
            specialName = "Crimson Chest Orb Solar Ray",
            specialDesc = "Channels concentrated ancient crimson-gold energy from Auric's chest orb.",
            specialMult = 2.20f,
            defenseName = "Rigid Tiki Mantle Bulwark",
            defenseDesc = "Anchors his golden-edged Tiki stone mantle (+24% Shield & restores focus).",
            finisherName = "Key of Auric: Conqueror's Judgment!",
            finisherDesc = "Summons colossal golden light through the Sword of Auric to cleave evil!",
            finisherMult = 3.58f,
        ),
        buildMegazord(
            zordId = "combo_mega_dragonzord",
            specialization = ZordCombatBehavior.ASSAULT,
            physicalName = "Dragon-Tyranno Cleave",
            physicalDesc = "Combined six-Zord armored fist and drill tail impact.",
            physicalMult = 1.34f,
            specialName = "Dragon Chest & Mastodon Surge",
            specialDesc = "Twin Dragon shoulder cannons ignite alongside Mastodon cryo beams.",
            specialMult = 2.28f,
            defenseName = "Six-Coin Dragon V-Aegis",
            defenseDesc = "Supercharges the golden Dragon Shield harness (+24% Shield & cools core).",
            finisherName = "Mega Dragonzord Energy Sphere!",
            finisherDesc = "Fuses all six Power Coins into a colossal emerald-gold plasma detonation!",
            finisherMult = 3.70f,
        ),
        buildMegazord(
            zordId = "combo_shogun_megafalconzord",
            specialization = ZordCombatBehavior.DISRUPT,
            physicalName = "Falcon-Shogun Aerial Dive",
            physicalDesc = "Supersonic winged samurai dive breaking Titan armor.",
            physicalMult = 1.34f,
            specialName = "Wingtip Barrage & Fire Volley",
            specialDesc = "White Falcon wingtip missiles unite with Shogun plasma canons.",
            specialMult = 2.30f,
            defenseName = "White Wing Samurai Guard",
            defenseDesc = "Folds radiant pinions forward (+24% Shield & stabilizes flight thrusters).",
            finisherName = "Blazing Falcon Fire Saber!",
            finisherDesc = "Rises on blazing white wings and descends with an incandescent Fire Saber!",
            finisherMult = 3.75f,
        ),
        buildMegazord(
            zordId = "combo_ninja_thunder_megazord",
            specialization = ZordCombatBehavior.ASSAULT,
            physicalName = "Thunder Horn Crusher",
            physicalDesc = "Armored twin-beetle horned charge shattering Kaiju guard.",
            physicalMult = 1.35f,
            specialName = "Twin Beetle Megavolt Barrage",
            specialDesc = "Crimson and navy shoulder cannons fire synchronized megavolt beams.",
            specialMult = 2.32f,
            defenseName = "Stag Pincer Carapace Lock",
            defenseDesc = "Interlocks crimson horn and navy mandibles (+24% Shield & resets circuits).",
            finisherName = "Thunder Storm Beetle Cleave!",
            finisherDesc = "Ignites the central Thunder Power Sphere for a twin-beetle lightning finisher!",
            finisherMult = 3.78f,
        ),
    ).associateBy { it.zordId }

    fun profileFor(zordId: String): ZordCombatProfile =
        profiles[zordId] ?: profiles.getValue("zord_dino_megazord")

    fun allProfiles(): List<ZordCombatProfile> = profiles.values.toList()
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

object ZordComponentCatalog {
    const val MAX_COMPONENT_LEVEL = 15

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

    /**
     * Computes exact upgrade costs using ONLY Power Coins, Upgrade Cores, and the 4 existing Zord materials (X, Y, Z, X_A).
     */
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
    /**
     * CRITICAL RULE:
     * - [StoryDifficulty.NORMAL] MUST ALWAYS have ZERO strategic environmental hazards (`emptyList()`).
     *   Visual arena destruction still appears dynamically, without affecting stats/damage/mechanics.
     * - [StoryDifficulty.HARD]: Limited single hazard with clear telegraph.
     * - [StoryDifficulty.EXPERT]: Frequent hazard + Interactive Grid Coolant Pylon object.
     * - [StoryDifficulty.NIGHTMARE]: Advanced hazard combos + Orbital Relay Generator.
     */
    fun hazardsForDifficulty(difficulty: StoryDifficulty): List<ZordArenaHazardDef> = when (difficulty) {
        StoryDifficulty.NORMAL -> emptyList()
        StoryDifficulty.HARD -> listOf(
            ZordArenaHazardDef(
                id = "hazard_overloaded_grid",
                name = "Overloaded Power Conduit",
                warningMessage = "City power conduit surging! Guard or Disrupt to redirect the arc.",
                counterplayTip = "Use Guard stance or advantage counterplay — shocks Giant Enemy too.",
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
                warningMessage = "Tectonic quake building! Activate Coolant Pylon or brace in Guard.",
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

    /**
     * Evaluates active hazard per turn cleanly: NEVER active on NORMAL.
     */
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
