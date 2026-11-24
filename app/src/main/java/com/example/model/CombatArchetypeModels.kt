package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

/**
 * Universal four-archetype tactical combat system applied across all Rangers,
 * standard enemies, elites, and bosses.
 *
 * Matchup Wheel:
 *   VANGUARD > CONDUIT > MARKSMAN > INFILTRATOR > VANGUARD
 */
enum class CombatArchetype(
    val displayName: String,
    val shortCode: String,
    val roleSummary: String,
    val identityDescription: String,
    val color: Color,
) {
    VANGUARD(
        displayName = "Vanguard",
        shortCode = "VGD",
        roleSummary = "Frontline • Melee • Resilience",
        identityDescription = "Heavy close-range combatants excelling at frontline defense, barrier reinforcement, and overpowering Conduit energy casters.",
        color = Color(0xFFFF6B35),
    ),
    CONDUIT(
        displayName = "Conduit",
        shortCode = "CND",
        roleSummary = "Energy • Specials • Power",
        identityDescription = "Morphin Grid channelers specializing in elemental bursts, EP amplification, and overwhelming Marksman gunners.",
        color = ShadowViolet,
    ),
    MARKSMAN(
        displayName = "Marksman",
        shortCode = "MRK",
        roleSummary = "Ranged • Precision • Accuracy",
        identityDescription = "Sharpshooting blasters and long-range tacticians with lock-on accuracy that neutralize elusive Infiltrators.",
        color = CyberCyan,
    ),
    INFILTRATOR(
        displayName = "Infiltrator",
        shortCode = "INF",
        roleSummary = "Speed • Crit • Disruption",
        identityDescription = "High-tempo ambush fighters built around speed, critical strikes, evasion, and dismantling heavy Vanguard frontlines.",
        color = DragonEmerald,
    );

    /** The single archetype this archetype holds tactical advantage over on the wheel. */
    val strongAgainst: CombatArchetype
        get() = when (this) {
            VANGUARD -> CONDUIT
            CONDUIT -> MARKSMAN
            MARKSMAN -> INFILTRATOR
            INFILTRATOR -> VANGUARD
        }

    /** The single archetype that counters this archetype on the wheel. */
    val weakAgainst: CombatArchetype
        get() = when (this) {
            VANGUARD -> INFILTRATOR
            CONDUIT -> VANGUARD
            MARKSMAN -> CONDUIT
            INFILTRATOR -> MARKSMAN
        }

    fun beats(other: CombatArchetype): Boolean = strongAgainst == other
}

/**
 * Ordered archetype assignment for any Ranger or enemy.
 *
 * Dual-archetype combat rules:
 * - Single-archetype units: receive standard bonuses & drawbacks from [primary].
 * - Dual-archetype units ([secondary] != null):
 *   • Receive matchup bonuses from BOTH [primary] and [secondary] (capped to single-tier; never double-stacked).
 *   • Receive matchup drawbacks ONLY from [secondary] ([primary] provides NO drawbacks).
 */
data class ArchetypeProfile(
    val primary: CombatArchetype,
    val secondary: CombatArchetype? = null,
) {
    init {
        require(secondary == null || secondary != primary) {
            "Secondary archetype must differ from primary archetype ($primary)"
        }
    }

    val isDual: Boolean get() = secondary != null

    val priority: CombatArchetype get() = primary

    fun summaryLabel(): String = compactLabel

    val compactLabel: String
        get() = if (secondary != null) {
            "${primary.shortCode}/${secondary.shortCode}"
        } else {
            primary.shortCode
        }

    val fullLabel: String
        get() = if (secondary != null) {
            "${primary.displayName} / ${secondary.displayName}"
        } else {
            primary.displayName
        }

    val orderedSummary: String
        get() = if (secondary != null) {
            "Dual Archetype: ${primary.displayName} & ${secondary.displayName} (Bonuses from Both • Drawbacks from ${secondary.displayName} Only)"
        } else {
            "Single Archetype: ${primary.displayName}"
        }

    /** Archetype(s) this profile holds offensive advantage over (both Primary & Secondary for dual-archetype). */
    val advantagesAgainst: List<CombatArchetype>
        get() = listOfNotNull(primary.strongAgainst, secondary?.strongAgainst).distinct()

    /** Archetype(s) that counter this profile (Secondary ONLY for dual-archetype; Primary for single-archetype). */
    val weaknessesAgainst: List<CombatArchetype>
        get() = if (secondary != null) {
            listOf(secondary.weakAgainst)
        } else {
            listOf(primary.weakAgainst)
        }

    /** Archetypes that can grant offensive matchup bonuses for this profile. */
    val bonusArchetypes: List<CombatArchetype>
        get() = listOfNotNull(primary, secondary)

    /** The single archetype through which this profile can suffer matchup drawbacks. */
    val drawbackArchetype: CombatArchetype
        get() = secondary ?: primary
}

enum class MatchupVerdict(
    val badgeText: String,
    val compactSymbol: String,
    val color: Color,
) {
    ADVANTAGE("ADVANTAGE", "▲", DragonEmerald),
    DISADVANTAGE("DISADVANTAGE", "▼", RangerCrimson),
    MIXED("CONTESTED", "◆", MorphinGold),
    NEUTRAL("NEUTRAL", "—", Color(0xFF94A3B8)),
}

/**
 * Configurable combat modifier tuning for the archetype system.
 * Kept centralized so balance updates adjust player, enemies, and bosses simultaneously.
 */
data class ArchetypeModifierConfig(
    val advantageDamageDealtDelta: Float = 0.10f,          // +10% damage dealt
    val disadvantageDamageDealtDelta: Float = -0.10f,      // -10% damage dealt
    val advantageAccuracyDeltaPct: Int = 5,                // +5% accuracy
    val disadvantageAccuracyDeltaPct: Int = -5,            // -5% accuracy
    val advantageCritChanceDeltaPct: Int = 5,              // +5pp crit chance
    val disadvantageCritChanceDeltaPct: Int = -5,          // -5pp crit chance
    val advantageStatusChanceDeltaPct: Int = 5,            // +5pp status application chance
    val disadvantageStatusChanceDeltaPct: Int = -5,        // -5pp status application chance
    val advantageDamageReceivedDelta: Float = -0.05f,      // -5% damage taken when resisting
    val disadvantageDamageReceivedDelta: Float = 0.05f,    // +5% damage taken when countered
)

data class MatchupResolution(
    val verdict: MatchupVerdict,
    val attackerHasAdvantage: Boolean,
    val attackerHasDisadvantage: Boolean,
    val damageDealtMultiplier: Float,
    val damageReceivedMultiplier: Float,
    val accuracyDeltaPct: Int,
    val critChanceDeltaPct: Int,
    val statusChanceDeltaPct: Int,
    val reasonLabel: String,
) {
    val combinedDamageMultiplier: Float
        get() = damageDealtMultiplier * damageReceivedMultiplier

    val conciseModifierText: String
        get() = when (verdict) {
            MatchupVerdict.ADVANTAGE -> "+10% DMG • +5% ACC/CRIT/FX"
            MatchupVerdict.DISADVANTAGE -> "-10% DMG • -5% ACC/CRIT/FX"
            MatchupVerdict.MIXED -> "PRIORITY ADV vs SECONDARY DIS"
            MatchupVerdict.NEUTRAL -> "NEUTRAL MATCHUP"
        }
}

/**
 * Layer 2 Archetype Support Enhancement (cleanly additive alongside Layer 1 base support
 * and Layer 3 team-alignment rank affixes — never multiplies them).
 */
data class SupportArchetypeEnhancement(
    val archetype: CombatArchetype,
    val badgeTitle: String,
    val description: String,
    val bonusShieldPercent: Float = 0f,
    val bonusEpTransfer: Int = 0,
    val accuracyDeltaPct: Int = 0,
    val evasionDeltaPct: Int = 0,
    val critBonusPct: Int = 0,
    val bonusArmorBreak: Boolean = false,
)

enum class BossTransitionTrigger {
    HEALTH_THRESHOLD,
    SCRIPTED_TURN,
    SCRIPTED_EVENT,
}

/**
 * Defines a Boss Archetype Phase Transition for curated special bosses ONLY.
 * Ordinary enemies and non-designated bosses never shift archetypes.
 */
data class BossPhaseTransitionDef(
    val phaseIndex: Int,
    val trigger: BossTransitionTrigger,
    val hpThresholdFraction: Float = 0.50f,
    val triggerTurnNumber: Int = 3,
    val newProfile: ArchetypeProfile,
    val phaseTitle: String,
    val announcement: String,
    val vfxAccentColor: Color = MorphinGold,
)

/**
 * Single centralized engine evaluating all archetype matchups and Layer 2 support bonuses
 * identically for player Rangers, standard enemies, elites, and bosses.
 */
object ArchetypeMatchupEngine {

    val defaultConfig = ArchetypeModifierConfig()

    /**
     * Evaluates an attack from [attacker] onto [defender] using the updated Dual-Archetype rules:
     * - Single-archetype units use [primary] for both bonuses and drawbacks.
     * - Dual-archetype units receive matchup bonuses from BOTH [primary] and [secondary],
     *   while suffering drawbacks ONLY from [secondary] ([primary] carries NO drawbacks).
     * - Duplicate bonuses and duplicate penalties are strictly prevented (capped to single tier).
     */
    fun evaluate(
        attacker: ArchetypeProfile,
        defender: ArchetypeProfile,
        config: ArchetypeModifierConfig = defaultConfig,
    ): MatchupResolution {
        val defenderVulnerable = defender.drawbackArchetype
        val attackerVulnerable = attacker.drawbackArchetype

        val winningAttackerArchetype = attacker.bonusArchetypes.firstOrNull { it.beats(defenderVulnerable) }
        val attackerAdv = winningAttackerArchetype != null

        val counteringDefenderArchetype = defender.bonusArchetypes.firstOrNull { it.beats(attackerVulnerable) }
        val attackerDis = counteringDefenderArchetype != null

        val verdict = when {
            attackerAdv && attackerDis -> MatchupVerdict.MIXED
            attackerAdv -> MatchupVerdict.ADVANTAGE
            attackerDis -> MatchupVerdict.DISADVANTAGE
            else -> MatchupVerdict.NEUTRAL
        }

        // Strict non-stacking single-tier modifiers: advantage & disadvantage offset cleanly when both occur in MIXED
        val dmgDealtDelta = (if (attackerAdv) config.advantageDamageDealtDelta else 0f) +
            (if (attackerDis) config.disadvantageDamageDealtDelta else 0f)
        val dmgReceivedDelta = (if (attackerAdv) config.disadvantageDamageReceivedDelta else 0f) +
            (if (attackerDis) config.advantageDamageReceivedDelta else 0f)
        val accDelta = (if (attackerAdv) config.advantageAccuracyDeltaPct else 0) +
            (if (attackerDis) config.disadvantageAccuracyDeltaPct else 0)
        val critDelta = (if (attackerAdv) config.advantageCritChanceDeltaPct else 0) +
            (if (attackerDis) config.disadvantageCritChanceDeltaPct else 0)
        val statusDelta = (if (attackerAdv) config.advantageStatusChanceDeltaPct else 0) +
            (if (attackerDis) config.disadvantageStatusChanceDeltaPct else 0)

        val reason = when (verdict) {
            MatchupVerdict.ADVANTAGE -> "${winningAttackerArchetype!!.displayName} > ${defenderVulnerable.displayName}"
            MatchupVerdict.DISADVANTAGE -> "${attackerVulnerable.displayName} < ${counteringDefenderArchetype!!.displayName}"
            MatchupVerdict.MIXED -> "${winningAttackerArchetype!!.shortCode} ADV vs ${counteringDefenderArchetype!!.shortCode} Counter"
            MatchupVerdict.NEUTRAL -> "${attacker.compactLabel} vs ${defender.compactLabel}"
        }

        return MatchupResolution(
            verdict = verdict,
            attackerHasAdvantage = attackerAdv,
            attackerHasDisadvantage = attackerDis,
            damageDealtMultiplier = (1f + dmgDealtDelta).coerceIn(0.75f, 1.35f),
            damageReceivedMultiplier = (1f + dmgReceivedDelta).coerceIn(0.80f, 1.25f),
            accuracyDeltaPct = accDelta,
            critChanceDeltaPct = critDelta,
            statusChanceDeltaPct = statusDelta,
            reasonLabel = reason,
        )
    }

    /**
     * Layer 2 Support Archetype Enhancement — keyed strictly off the caster's Priority archetype.
     * Additive to Layer 1 universal base effects and Layer 3 rank-unlocked team affixes.
     */
    fun evaluateSupportArchetypeLayer(
        casterProfile: ArchetypeProfile,
        supportKind: SupportKind,
    ): SupportArchetypeEnhancement {
        return when (casterProfile.primary) {
            CombatArchetype.VANGUARD -> if (supportKind == SupportKind.ALLY_BUFF) {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.VANGUARD,
                    badgeTitle = "Vanguard Bulwark",
                    description = "Adds +8% Max HP defensive barrier to reinforced allies.",
                    bonusShieldPercent = 0.08f,
                )
            } else {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.VANGUARD,
                    badgeTitle = "Vanguard Suppression",
                    description = "Crushes frontline footing with Armor Break reinforcement.",
                    bonusArmorBreak = true,
                )
            }
            CombatArchetype.CONDUIT -> if (supportKind == SupportKind.ALLY_BUFF) {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.CONDUIT,
                    badgeTitle = "Conduit Surge",
                    description = "Channels +12 bonus Morphin EP into supported allies.",
                    bonusEpTransfer = 12,
                )
            } else {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.CONDUIT,
                    badgeTitle = "Conduit Siphon",
                    description = "Drains 12 EP from disrupted enemy targets.",
                    bonusEpTransfer = -12,
                )
            }
            CombatArchetype.MARKSMAN -> if (supportKind == SupportKind.ALLY_BUFF) {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.MARKSMAN,
                    badgeTitle = "Marksman Telemetry",
                    description = "Grants +10% Lock-On Accuracy & +5% Crit precision.",
                    accuracyDeltaPct = 10,
                    critBonusPct = 5,
                )
            } else {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.MARKSMAN,
                    badgeTitle = "Marksman Sensor Jam",
                    description = "Disrupts enemy targeting by -10% Accuracy.",
                    accuracyDeltaPct = -10,
                )
            }
            CombatArchetype.INFILTRATOR -> if (supportKind == SupportKind.ALLY_BUFF) {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.INFILTRATOR,
                    badgeTitle = "Infiltrator Smokeveil",
                    description = "Grants +10% Evasion & +6% Crit tempo.",
                    evasionDeltaPct = 10,
                    critBonusPct = 6,
                )
            } else {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.INFILTRATOR,
                    badgeTitle = "Infiltrator Feint",
                    description = "Exposes enemy blind spots (-10% Evasion).",
                    evasionDeltaPct = -10,
                )
            }
        }
    }
}

/**
 * Authoritative Archetype assignments for all playable Rangers (existing + expansion + Alien team),
 * Zords, standard enemies, elites, bosses, and curated Special Boss Phase Transitions.
 */
object ArchetypeCatalog {

    private val rangerProfiles: Map<String, ArchetypeProfile> = mapOf(
        // Mighty Morphin Power Rangers
        "mmpr_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "mmpr_green" to ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD),
        "mmpr_blue" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "mmpr_white" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
        "mmpr_ninjor" to ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT),

        // Dino Thunder
        "dino_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "dino_black" to ArchetypeProfile(CombatArchetype.CONDUIT),
        "dino_yellow" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "dino_white" to ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.VANGUARD),

        // S.P.D.
        "spd_red" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "spd_shadow" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR),
        "spd_blue" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "spd_green" to ArchetypeProfile(CombatArchetype.CONDUIT),

        // Ninja Storm
        "ninja_red" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "ninja_blue" to ArchetypeProfile(CombatArchetype.CONDUIT),
        "ninja_yellow" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "ninja_crimson" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR),
        "ninja_navy" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "ninja_green" to ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.INFILTRATOR),

        // Mystic Force
        "mystic_red" to ArchetypeProfile(CombatArchetype.CONDUIT),
        "mystic_gold" to ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.MARKSMAN),
        "mystic_green" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "mystic_blue" to ArchetypeProfile(CombatArchetype.CONDUIT),

        // Power Rangers In Space
        "in_space_blue" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "in_space_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "in_space_black" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "in_space_silver" to ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT),

        // Alien Rangers of Aquitar (official team name: "Alien")
        "alien_white" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
        "alien_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "alien_blue" to ArchetypeProfile(CombatArchetype.CONDUIT),
        "alien_yellow" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "alien_black" to ArchetypeProfile(CombatArchetype.INFILTRATOR),

        // Jungle Fury & Zeo Battle Tower Champions
        "jungle_purple" to ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT),
        "zeo_gold" to ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD),

        // MMPR Event Ranger
        "mmpr_pink" to ArchetypeProfile(CombatArchetype.MARKSMAN),

        // Power Rangers Turbo (Expedition Season + Blue Centurion)
        "turbo_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "turbo_blue" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "turbo_green" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "turbo_yellow" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "turbo_pink" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "turbo_blue_centurion" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.MARKSMAN),
    )

    private val zordProfiles: Map<String, ArchetypeProfile> = mapOf(
        "zord_dino_megazord" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "zord_dragonzord" to ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.CONDUIT),
        "zord_thundersaurus" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "zord_delta_squad" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "zord_solaris_titan" to ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD),
        "zord_shogun_megazord" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
        "zord_white_falcon" to ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT),
        "zord_turbo_red_lightning" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "zord_turbo_mountain_blaster" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "zord_turbo_desert_thunder" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
        "zord_turbo_dune_star" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "zord_turbo_wind_chaser" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "zord_turbo_megazord" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR),
        "zord_robo_racer" to ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.VANGUARD),
        "zord_crimson_beetle" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR),
        "zord_navy_beetle" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.MARKSMAN),
        "combo_mega_dragonzord" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
        "combo_shogun_megafalconzord" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
        "combo_ninja_thunder_megazord" to ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
    )

    /** Curated Special Bosses that execute Archetype Phase Transitions mid-battle. */
    private val specialBossTransitions: Map<String, List<BossPhaseTransitionDef>> = mapOf(
        "lord_zedd" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.55f,
                newProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
                phaseTitle = "Z-STAFF OVERDRIVE",
                announcement = "Lord Zedd shifts archetype order to VANGUARD–CONDUIT!",
                vfxAccentColor = RangerCrimson,
            ),
        ),
        "mesogog" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.50f,
                newProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT),
                phaseTitle = "MUTAGEN APEX SHIFT",
                announcement = "Mesogog mutates archetype order to INFILTRATOR–CONDUIT!",
                vfxAccentColor = DragonEmerald,
            ),
        ),
        "gruumm" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.SCRIPTED_TURN,
                triggerTurnNumber = 3,
                newProfile = ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.VANGUARD),
                phaseTitle = "TROOBIAN ARTILLERY SHIFT",
                announcement = "Emperor Gruumm switches to MARKSMAN–VANGUARD barrage protocol!",
                vfxAccentColor = CyberCyan,
            ),
        ),
        "psycho_silver" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.55f,
                newProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR),
                phaseTitle = "DARK SPECTER STANCE",
                announcement = "Psycho Silver Replicant shifts to VANGUARD–INFILTRATOR!",
                vfxAccentColor = MorphinGold,
            ),
        ),
        "ecliptor" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.SCRIPTED_TURN,
                triggerTurnNumber = 3,
                newProfile = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD),
                phaseTitle = "DARK SABER RESONANCE",
                announcement = "Ecliptor channels Dark Specter energy — shifting to CONDUIT–VANGUARD!",
                vfxAccentColor = ShadowViolet,
            ),
        ),
        "drakkon_titan" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.60f,
                newProfile = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.MARKSMAN),
                phaseTitle = "SHATTERED GRID OVERCLOCK",
                announcement = "Grid Colossus Mk-X shifts archetype order to CONDUIT–MARKSMAN!",
                vfxAccentColor = ShadowViolet,
            ),
        ),
        "master_vile" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.50f,
                newProfile = ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.CONDUIT),
                phaseTitle = "ORB OF DOOM ALIGNMENT",
                announcement = "Master Vile shifts archetype order to MARKSMAN–CONDUIT!",
                vfxAccentColor = ShadowViolet,
            ),
        ),
    )

    fun profileForRanger(rangerId: String): ArchetypeProfile {
        return rangerProfiles[rangerId] ?: ArchetypeProfile(CombatArchetype.VANGUARD)
    }

    fun profileForZord(zordId: String): ArchetypeProfile {
        return zordProfiles[zordId] ?: ArchetypeProfile(CombatArchetype.VANGUARD)
    }

    /**
     * Resolves deterministic archetype profiles for any enemy template ID / name / tier.
     * Special bosses and major commanders can carry ordered dual-archetypes.
     */
    fun profileForEnemy(
        enemyId: String,
        enemyName: String = "",
        tier: OpponentTier = OpponentTier.MINOR,
    ): ArchetypeProfile {
        val key = "${enemyId.lowercase()} ${enemyName.lowercase()}"
        return when {
            "lord_zedd" in key || "zedd" in key -> ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD)
            "mesogog" in key -> ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.INFILTRATOR)
            "gruumm" in key -> ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.MARKSMAN)
            "psycho_silver" in key || "psycho silver" in key -> ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT)
            "ecliptor" in key -> ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR)
            "drakkon" in key || "colossus" in key -> ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT)
            "master_vile" in key || "vile" in key -> ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.MARKSMAN)
            "rito" in key || "goldar" in key || "cyclopsis" in key -> ArchetypeProfile(CombatArchetype.VANGUARD)
            "quantron" in key || "krybot" in key || "blaster" in key || "sniper" in key || "cannon" in key || "laser" in key ->
                ArchetypeProfile(CombatArchetype.MARKSMAN)
            "tengu" in key || "kelzak" in key || "zeltrax" in key || "shadow" in key || "ninja" in key || "psycho" in key ->
                ArchetypeProfile(CombatArchetype.INFILTRATOR)
            "rita" in key || "mystic" in key || "koragg" in key || "morticon" in key || "hydro" in key || "sorcer" in key || "mage" in key ->
                ArchetypeProfile(CombatArchetype.CONDUIT)
            tier == OpponentTier.BOSS -> ArchetypeProfile(CombatArchetype.CONDUIT)
            tier == OpponentTier.GIANT_BOSS -> ArchetypeProfile(CombatArchetype.VANGUARD)
            tier == OpponentTier.MAJOR -> ArchetypeProfile(CombatArchetype.MARKSMAN)
            else -> ArchetypeProfile(CombatArchetype.VANGUARD)
        }
    }

    /**
     * Returns Boss Archetype Phase Transitions ONLY for curated special bosses.
     * Ordinary bosses (e.g., Goldar, Giant Goldar Titan, Cyclopsis) return an empty list.
     */
    fun phaseTransitionsForBoss(enemyId: String, enemyName: String = ""): List<BossPhaseTransitionDef> {
        val key = "${enemyId.lowercase()} ${enemyName.lowercase()}"
        return when {
            "zedd" in key -> specialBossTransitions["lord_zedd"].orEmpty()
            "mesogog" in key -> specialBossTransitions["mesogog"].orEmpty()
            "gruumm" in key -> specialBossTransitions["gruumm"].orEmpty()
            "psycho_silver" in key || "psycho silver" in key -> specialBossTransitions["psycho_silver"].orEmpty()
            "ecliptor" in key -> specialBossTransitions["ecliptor"].orEmpty()
            "drakkon" in key || "colossus" in key -> specialBossTransitions["drakkon_titan"].orEmpty()
            "master_vile" in key || "vile" in key -> specialBossTransitions["master_vile"].orEmpty()
            else -> emptyList()
        }
    }

    fun isSpecialPhaseBoss(enemyId: String, enemyName: String = ""): Boolean =
        phaseTransitionsForBoss(enemyId, enemyName).isNotEmpty()
}
