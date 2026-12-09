package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.combat.CombatUnit
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlin.math.roundToInt

/**
 * Defines deployment eligibility between traditional 1-unit Zord battles and
 * independent Multi-Zord Battles (up to 3 deployed Zords / Megazords).
 */
object ZordDeploymentPolicy {

    const val MAX_MULTI_ZORD_SLOTS: Int = 3

    fun isMultiZordEncounter(mission: MissionDef?): Boolean {
        if (mission == null) return false
        if (mission.strictSingleZordOnly) return false
        return mission.allowMultiZordDeployment || mission.forcedStoryZordIds.size > 1
    }

    /**
     * Resolves the ordered Zord IDs (1 for traditional, up to 3 for Multi-Zord battles).
     * Never forces multi-Zord conversion on traditional 1v1 Zord battles.
     */
    fun resolveDeployedZordIds(
        mission: MissionDef?,
        profile: PlayerProfile,
        ownedZords: List<OwnedZord>,
        fallbackActiveZordId: String,
        enforceStoryZord: Boolean = false,
    ): List<String> {
        if (enforceStoryZord && mission != null && mission.forcedStoryZordIds.isNotEmpty() && !mission.strictSingleZordOnly) {
            return mission.forcedStoryZordIds.distinct().take(MAX_MULTI_ZORD_SLOTS)
        }
        if (enforceStoryZord && mission != null && !mission.forcedStoryZordId.isNullOrBlank()) {
            return listOf(mission.forcedStoryZordId)
        }
        if (!isMultiZordEncounter(mission)) {
            return listOf(fallbackActiveZordId)
        }
        val unlockedIds = ownedZords.filter { it.unlocked }.map { it.zordId }.toSet()
        val unlockedComboIds = ZordCombinationCatalog.eligibleCombinations(ownedZords).map { it.id }.toSet()
        val chosen = profile.multiZordIds
            .filter {
                it in unlockedIds ||
                    it in unlockedComboIds ||
                    GameCatalog.getZord(it) != null
            }
            .distinct()
            .take(MAX_MULTI_ZORD_SLOTS)
        if (chosen.isNotEmpty()) return chosen
        return listOf(fallbackActiveZordId)
    }

    /**
     * Builds the opposing 3-unit Giant / Zord wave for genuine 3v3 Multi-Zord encounters
     * while preserving 1v1 for single-Zord, Clan Raid, and Expert Tower F50 battles.
     */
    fun buildOpposingMultiZordWave(
        primaryBoss: EnemyTemplate,
        isMultiZord: Boolean,
        maxUnits: Int = MAX_MULTI_ZORD_SLOTS,
    ): List<EnemyTemplate> {
        if (!isMultiZord) return listOf(primaryBoss)
        val unitCount = maxUnits.coerceIn(1, MAX_MULTI_ZORD_SLOTS)
        if (unitCount <= 1) return listOf(primaryBoss)
        val escortHp = (primaryBoss.hp * 0.64f).roundToInt().coerceAtLeast(1000)
        val escortAtk = (primaryBoss.atk * 0.78f).roundToInt().coerceAtLeast(80)
        val escortDef = (primaryBoss.def * 0.85f).roundToInt().coerceAtLeast(50)
        val isMondo = primaryBoss.id == "giant_king_mondo"
        val vanguard = if (isMondo) {
            primaryBoss.copy(
                id = "mmb_giant_gold_cog_titan",
                name = "Giant Gold Cog Colossus",
                isGiant = true,
                hp = escortHp,
                atk = escortAtk,
                def = escortDef,
                spd = (primaryBoss.spd + 4).coerceAtMost(135),
                tier = OpponentTier.MINOR,
            )
        } else {
            primaryBoss.copy(
                id = "${primaryBoss.id}_vanguard",
                name = "${primaryBoss.name} Vanguard",
                isGiant = true,
                hp = escortHp,
                atk = escortAtk,
                def = escortDef,
                spd = (primaryBoss.spd + 4).coerceAtMost(135),
                tier = OpponentTier.GIANT_BOSS,
            )
        }
        val siege = if (isMondo) {
            primaryBoss.copy(
                id = "mmb_giant_royal_cog_titan",
                name = "Giant Royal Guard Colossus",
                isGiant = true,
                hp = escortHp,
                atk = escortAtk,
                def = escortDef,
                spd = (primaryBoss.spd - 3).coerceAtLeast(62),
                tier = OpponentTier.MINOR,
            )
        } else {
            primaryBoss.copy(
                id = "${primaryBoss.id}_siege",
                name = "${primaryBoss.name} Siege Unit",
                isGiant = true,
                hp = escortHp,
                atk = escortAtk,
                def = escortDef,
                spd = (primaryBoss.spd - 3).coerceAtLeast(62),
                tier = OpponentTier.GIANT_BOSS,
            )
        }
        return listOf(primaryBoss, vanguard, siege).take(unitCount)
    }
}

data class MultiZordComboDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val multiplier: Float,
    val breaksGuard: Boolean = true,
    val inflictsBurn: Boolean = true,
    val healSquadPct: Float = 0.14f,
    val shieldSquadPct: Float = 0.18f,
    val primaryColor: Color,
    val secondaryColor: Color,
    val description: String,
)

data class MultiZordTeamBonus(
    val title: String,
    val summary: String,
    val atkBonusPct: Float,
    val defBonusPct: Float,
    val spdBonus: Int,
    val bonusChargePerTurn: Int,
    val combinationAttack: MultiZordComboDef?,
    val matchedSeason: RangerSeason? = null,
)

object ZordTeamBonusEngine {

    private data class ResolvedZordTeamEntry(
        val id: String,
        val name: String,
        val season: RangerSeason,
        val primaryColor: Color,
    )

    private fun resolveTeamEntries(deployedZordIds: List<String>): List<ResolvedZordTeamEntry> {
        return deployedZordIds.distinct().mapNotNull { id ->
            val zord = GameCatalog.getZord(id)
            if (zord != null) {
                ResolvedZordTeamEntry(
                    id = zord.id,
                    name = zord.name,
                    season = zord.season,
                    primaryColor = zord.color,
                )
            } else {
                val combo = ZordCombinationCatalog.getCombination(id)
                if (combo != null) {
                    val primarySeason = combo.requiredZordIds
                        .firstNotNullOfOrNull { GameCatalog.getZord(it)?.season }
                        ?: RangerSeason.MMPR
                    ResolvedZordTeamEntry(
                        id = combo.id,
                        name = combo.name,
                        season = primarySeason,
                        primaryColor = combo.primaryColor,
                    )
                } else {
                    null
                }
            }
        }
    }

    fun evaluateTeam(deployedZordIds: List<String>): MultiZordTeamBonus {
        val defs = resolveTeamEntries(deployedZordIds)
        if (defs.size <= 1) {
            return MultiZordTeamBonus(
                title = "",
                summary = "",
                atkBonusPct = 0f,
                defBonusPct = 0f,
                spdBonus = 0,
                bonusChargePerTurn = 0,
                combinationAttack = null,
            )
        }

        val idSet = defs.map { it.id }.toSet()
        val seasonCounts = defs.groupingBy { it.season }.eachCount()
        val topSeasonEntry = seasonCounts.entries.maxByOrNull { it.value }
        val sameSeasonCount = topSeasonEntry?.value ?: 0

        // Story Act II Showcase Synergy: Red Dragon + Condor + Stratoforce
        if ("zord_red_dragon_thunder" in idSet &&
            "zord_condor_galactazord" in idSet &&
            "zord_stratoforce_megazord" in idSet
        ) {
            return MultiZordTeamBonus(
                title = "EARTH PRIME GALACTIC TRINITY",
                summary = "Red Dragon + Condor + Stratoforce: +18% ATK • +14% DEF • +12 SPD • +8 EN/turn",
                atkBonusPct = 0.18f,
                defBonusPct = 0.14f,
                spdBonus = 12,
                bonusChargePerTurn = 8,
                matchedSeason = RangerSeason.LOST_GALAXY,
                combinationAttack = MultiZordComboDef(
                    id = "mz_combo_earth_prime_trinity",
                    name = "Galactic Thunder Phoenix Convergence!",
                    subtitle = "3-Zord Earth Prime Combination Attack",
                    multiplier = 3.85f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    healSquadPct = 0.18f,
                    shieldSquadPct = 0.22f,
                    primaryColor = RangerCrimson,
                    secondaryColor = MorphinGold,
                    description = "Red Dragon coils skyward with Condor's emerald gale and Stratoforce's supersonic Phoenix blitz, scorching all giant foes!",
                ),
            )
        }

        // Same-season Multi-Zord synergy (2+ matching season Zords)
        if (sameSeasonCount >= 2 && topSeasonEntry != null) {
            val season = topSeasonEntry.key
            val isFullTrio = sameSeasonCount >= 3
            val atkPct = if (isFullTrio) 0.18f else 0.12f
            val defPct = if (isFullTrio) 0.14f else 0.10f
            val spd = if (isFullTrio) 10 else 6
            val en = if (isFullTrio) 8 else 5
            val comboName = when (season) {
                RangerSeason.LOST_GALAXY -> "Galactabeast Stratoforce Cyclone!"
                RangerSeason.MMPR -> "Command Center Megazord Crossfire!"
                RangerSeason.TURBO -> "Full-Throttle Turbo Convoy Barrage!"
                RangerSeason.NINJA_STORM -> "Thunder-Samurai Aerial Convergence!"
                RangerSeason.IN_SPACE -> "Astro Hyperspace Fleet Salvo!"
                RangerSeason.DAIRANGER -> "Mythical Qi Skyquake Blitz!"
                RangerSeason.LIGHTSPEED_RESCUE -> "Max Solar Lightspeed Overdrive!"
                else -> "${season.label} Multi-Zord Finisher!"
            }
            return MultiZordTeamBonus(
                title = "${season.badgeCode} ZORD SQUADRON (${sameSeasonCount}x)",
                summary = "+${(atkPct * 100).roundToInt()}% ATK • +${(defPct * 100).roundToInt()}% DEF • +$spd SPD • +$en EN/turn",
                atkBonusPct = atkPct,
                defBonusPct = defPct,
                spdBonus = spd,
                bonusChargePerTurn = en,
                matchedSeason = season,
                combinationAttack = MultiZordComboDef(
                    id = "mz_combo_${season.name.lowercase()}",
                    name = comboName,
                    subtitle = "${season.label} Synchronized Multi-Zord Strike",
                    multiplier = if (isFullTrio) 3.75f else 3.35f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    healSquadPct = 0.15f,
                    shieldSquadPct = 0.20f,
                    primaryColor = season.accent,
                    secondaryColor = MorphinGold,
                    description = "Synchronizes ${defs.size} deployed Zords into a coordinated ${season.label} volley.",
                ),
            )
        }

        // Cross-Season Multi-Zord Coalition (e.g., Condor + White Falcon or mixed titans)
        val hasComponentPair = ZordCombinationCatalog.allCombinations.any { combo ->
            combo.requiredZordIds.all { it in idSet }
        }
        return MultiZordTeamBonus(
            title = if (hasComponentPair) "COMPONENT SYNERGY LINK" else "MULTI-ZORD COALITION (${defs.size})",
            summary = if (hasComponentPair) {
                "Compatible fusion units active: +14% ATK • +12% DEF • +8 SPD • Fusion Ready"
            } else {
                "${defs.size} Zords deployed: +8% ATK • +8% DEF • +6 SPD"
            },
            atkBonusPct = if (hasComponentPair) 0.14f else 0.08f,
            defBonusPct = if (hasComponentPair) 0.12f else 0.08f,
            spdBonus = if (hasComponentPair) 8 else 6,
            bonusChargePerTurn = if (hasComponentPair) 6 else 4,
            combinationAttack = MultiZordComboDef(
                id = "mz_combo_coalition_${defs.size}",
                name = if (hasComponentPair) "Synchro Fusion Overload!" else "United Grid Titan Volley!",
                subtitle = "${defs.size}-Unit Multi-Zord Combination Attack",
                multiplier = if (defs.size >= 3) 3.55f else 3.15f,
                breaksGuard = true,
                inflictsBurn = true,
                healSquadPct = 0.12f,
                shieldSquadPct = 0.18f,
                primaryColor = CyberCyan,
                secondaryColor = MorphinGold,
                description = "All deployed Zords fire in unison across the giant battleground.",
            ),
        )
    }

    /**
     * Returns all currently usable Multi-Zord combination attacks for the living/fused Zord team.
     */
    fun availableCombosForTeam(
        deployedZordIds: List<String>,
        fusedCombinationId: String? = null,
    ): List<MultiZordComboDef> {
        val defs = resolveTeamEntries(deployedZordIds)
        val idSet = defs.map { it.id }.toSet()
        if (defs.size < 2 && fusedCombinationId == null) return emptyList()

        val combos = mutableListOf<MultiZordComboDef>()
        evaluateTeam(deployedZordIds).combinationAttack?.let { combos.add(it) }

        // Add any designated Combination Finisher usable by the active component pair or fused Megazord
        ZordCombinationCatalog.allCombinations.forEach { combo ->
            val matchedByComponents = combo.requiredZordIds.all { it in idSet }
            val matchedByFusion = fusedCombinationId != null &&
                (combo.id == fusedCombinationId || combo.requiredZordIds.any { it in idSet } && ZordCombinationCatalog.getCombination(fusedCombinationId)?.id == combo.id)
            if (matchedByComponents || matchedByFusion) {
                combos.add(
                    MultiZordComboDef(
                        id = "mz_combo_res_${combo.id}",
                        name = combo.finisher.name,
                        subtitle = "${combo.name} • Combination Resonance",
                        multiplier = 3.65f,
                        breaksGuard = true,
                        inflictsBurn = true,
                        healSquadPct = 0.16f,
                        shieldSquadPct = 0.22f,
                        primaryColor = combo.primaryColor,
                        secondaryColor = combo.accentColor,
                        description = combo.finisher.description,
                    ),
                )
            }
        }

        // Earth Prime Trinity also retains Lost Galaxy 2+ Zord Cyclone when applicable
        if ("zord_red_dragon_thunder" in idSet &&
            "zord_condor_galactazord" in idSet &&
            "zord_stratoforce_megazord" in idSet
        ) {
            combos.add(
                MultiZordComboDef(
                    id = "mz_combo_lost_galaxy",
                    name = "Galactabeast Stratoforce Cyclone!",
                    subtitle = "Lost Galaxy Synchronized Multi-Zord Strike",
                    multiplier = 3.45f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    healSquadPct = 0.15f,
                    shieldSquadPct = 0.20f,
                    primaryColor = RangerSeason.LOST_GALAXY.accent,
                    secondaryColor = MorphinGold,
                    description = "Channels Galactic Beast and Stratoforce thrusters in a dual-sky tornado barrage.",
                ),
            )
        }

        // If fused alone and evaluateTeam returned null, ensure at least 1 coalition finisher exists
        if (combos.isEmpty() && fusedCombinationId != null && defs.isNotEmpty()) {
            val lead = defs.first()
            combos.add(
                MultiZordComboDef(
                    id = "mz_combo_fused_${lead.id}",
                    name = "${lead.name} Overdrive Barrage!",
                    subtitle = "Fused Megazord Combination Strike",
                    multiplier = 3.55f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    healSquadPct = 0.14f,
                    shieldSquadPct = 0.20f,
                    primaryColor = lead.primaryColor,
                    secondaryColor = MorphinGold,
                    description = "${lead.name} unleashes pooled reactor energy from its fused Zord cores.",
                ),
            )
        }

        return combos.distinctBy { it.id }
    }
}

data class ZordFusionSpec(
    val fusionId: String,
    val displayName: String,
    val subtitle: String,
    val componentZordIds: List<String>,
    val primaryColor: Color,
    val accentColor: Color,
    val multiplierHp: Float = 1.26f,
    val multiplierAtk: Float = 1.28f,
    val multiplierDef: Float = 1.22f,
    val speedBonus: Int = 10,
    val visualUnitId: String,
) {
    init {
        require(componentZordIds.size in 2..ZordFusionCatalog.MAX_FUSION_COMPONENTS) {
            "Zord Fusion strictly supports 2 to 3 component Zords max (found ${componentZordIds.size})"
        }
        require(componentZordIds.none { it in ZordFusionCatalog.ineligible5ComponentIds }) {
            "5-component Megazords cannot participate in in-combat Zord Fusion"
        }
    }
}

data class ZordFusionSeparationResult(
    val restoredComponents: List<CombatUnit>,
    val fusedHpLostFraction: Float,
)

/**
 * Governs in-combat Zord Fusion (Combine / Separate via the Zord Fusion Meter).
 *
 * Strict Rules:
 * 1. Restricted exclusively to combinations of <= 3 component Zords.
 * 2. Full 5-component Megazords (Dino, Shogun, Turbo, Delta Squad, Stratoforce, Thundersaurus, etc.)
 *    are NEVER eligible to combine further via Zord Fusion.
 * 3. Preserves original component identities, moves, and stats cleanly for mid-battle separation.
 * 4. Auto-Separation on Defeat: when a fused Zord hits 0 HP, restores component Zords with
 *    representative proportional damage applied (never returning at 100% HP).
 */
object ZordFusionCatalog {

    const val MAX_FUSION_METER: Int = 100
    const val MAX_FUSION_COMPONENTS: Int = 3
    const val METER_ON_TURN_START: Int = 18
    const val METER_ON_ACTION: Int = 28
    const val METER_ON_DAMAGE_TAKEN: Int = 20

    val ineligible5ComponentIds: Set<String> = setOf(
        "zord_turbo_megazord",
        "zord_delta_squad",
        "zord_stratoforce_megazord",
        "zord_thundersaurus",
        "zord_solaris_titan",
        "combo_mega_dragonzord",
        "combo_shogun_megafalconzord",
        "combo_ninja_thunder_megazord",
        "combo_super_zeo_megazord",
    )

    /**
     * Strictly designated in-combat fusion pairs matching canonical ZordCombinationCatalog entries
     * that fit within the 3-slot Multi-Zord deployment cap. No invented or crossover fusions.
     */
    val allFusionSpecs: List<ZordFusionSpec> = listOf(
        ZordFusionSpec(
            fusionId = "combo_mega_dragonzord",
            displayName = "Mega Dragonzord",
            subtitle = "Dino Megazord + Dragonzord • Combined Mode",
            componentZordIds = listOf("zord_dino_megazord", "zord_dragonzord"),
            primaryColor = DragonEmerald,
            accentColor = MorphinGold,
            multiplierHp = 1.30f,
            multiplierAtk = 1.32f,
            multiplierDef = 1.28f,
            speedBonus = 10,
            visualUnitId = "combo_mega_dragonzord",
        ),
        ZordFusionSpec(
            fusionId = "combo_shogun_megafalconzord",
            displayName = "Shogun Mega Falconzord",
            subtitle = "Shogun Megazord + White Falconzord • Combined Mode",
            componentZordIds = listOf("zord_shogun_megazord", "zord_white_falcon"),
            primaryColor = Color(0xFFF8FAFC),
            accentColor = RangerCrimson,
            multiplierHp = 1.32f,
            multiplierAtk = 1.36f,
            multiplierDef = 1.30f,
            speedBonus = 12,
            visualUnitId = "combo_shogun_megafalconzord",
        ),
        ZordFusionSpec(
            fusionId = "combo_ninja_thunder_megazord",
            displayName = "Thunder Megazord",
            subtitle = "Crimson Beetle + Navy Beetle • Combined Mode",
            componentZordIds = listOf("zord_crimson_beetle", "zord_navy_beetle"),
            primaryColor = Color(0xFF991B1B),
            accentColor = Color(0xFF1D4ED8),
            multiplierHp = 1.34f,
            multiplierAtk = 1.38f,
            multiplierDef = 1.32f,
            speedBonus = 14,
            visualUnitId = "combo_ninja_thunder_megazord",
        ),
    )

    fun isEligibleForFusion(zordId: String): Boolean =
        zordId !in ineligible5ComponentIds && allFusionSpecs.any { zordId in it.componentZordIds }

    fun findAvailableFusion(deployedUnits: List<CombatUnit>): ZordFusionSpec? {
        if (deployedUnits.size < 2) return null
        val eligibleAlive = deployedUnits.filter { it.isAlive && isEligibleForFusion(it.id) }
        if (eligibleAlive.size < 2) return null
        val aliveIds = eligibleAlive.map { it.id }.toSet()
        return allFusionSpecs.firstOrNull { spec ->
            spec.componentZordIds.size <= MAX_FUSION_COMPONENTS &&
                spec.componentZordIds.all { it in aliveIds }
        }
    }

    /**
     * Separates a fused Zord back into its preserved component units, applying proportional
     * representative damage sustained during the fusion so components NEVER return at 100% HP
     * after taking fusion damage or crashing out at 0 HP.
     */
    fun separateWithRepresentativeDamage(
        fusedUnit: CombatUnit,
        preservedComponents: List<CombatUnit>,
        onDefeatSeparation: Boolean,
    ): ZordFusionSeparationResult {
        val fusedMaxHp = fusedUnit.maxHp.coerceAtLeast(1)
        val fusedRemainingFraction = (fusedUnit.hp.toFloat() / fusedMaxHp.toFloat()).coerceIn(0f, 1f)
        // Minimum representative damage penalty when auto-separating on 0 HP defeat:
        // components take serious representative damage (at most 38% HP remaining, minimum 1 HP so they can still fight if intact,
        // or proportionally scaled down from their pre-fusion HP minus the fusion damage fraction).
        val lostFraction = (1f - fusedRemainingFraction).coerceIn(0f, 1f)
        val restored = preservedComponents.map { component ->
            val preFusionHpRatio = (component.hp.toFloat() / component.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0.05f, 1f)
            val targetHpRatio = if (onDefeatSeparation) {
                (preFusionHpRatio * 0.42f).coerceIn(0.12f, 0.45f)
            } else {
                (preFusionHpRatio * fusedRemainingFraction.coerceAtLeast(0.15f)).coerceIn(0.10f, 0.99f)
            }
            val newHp = (component.maxHp * targetHpRatio).roundToInt().coerceIn(1, (component.maxHp - 1).coerceAtLeast(1))
            component.copy(
                hp = newHp,
                barrierShieldHp = if (onDefeatSeparation) 0 else (fusedUnit.barrierShieldHp / preservedComponents.size.coerceAtLeast(1)),
                ep = fusedUnit.ep.coerceIn(0, component.maxEp),
            )
        }
        return ZordFusionSeparationResult(
            restoredComponents = restored,
            fusedHpLostFraction = if (onDefeatSeparation) 1f else lostFraction,
        )
    }
}
