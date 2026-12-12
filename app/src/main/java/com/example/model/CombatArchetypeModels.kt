package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

/**
 * Six-archetype tactical combat system applied across all Rangers, Zords, Megazords,
 * standard enemies, elites, and bosses.
 *
 * Established Archetype Stat Alignments (additive):
 * - VANGUARD:    +Attack, +Special Attack, -Ranged Defense
 * - CONDUIT:     +Special Attack, +Accuracy, -Defense
 * - MARKSMAN:    +Ranged Attack, +Attack, -HP
 * - INFILTRATOR: +Speed, +Accuracy, -Special Defense
 * - SENTINEL:    +Defense, +Special Defense, -Speed
 * - ENGINEER:    +HP, +Ranged Defense, -Attack
 *
 * Six-Node Matchup Wheel:
 *   VANGUARD > CONDUIT > SENTINEL > MARKSMAN > INFILTRATOR > ENGINEER > VANGUARD
 */
enum class CombatArchetype(
    val displayName: String,
    val shortCode: String,
    val roleSummary: String,
    val identityDescription: String,
    val color: Color,
    val positiveAlignment1: CombatStatType,
    val positiveAlignment2: CombatStatType,
    val negativeAlignment: CombatStatType,
) {
    VANGUARD(
        displayName = "Vanguard",
        shortCode = "VGD",
        roleSummary = "Melee • Grid Strike • Frontline",
        identityDescription = "Aggressive frontline combatants uniting melee dominance with surging Grid-powered strikes, trading away Ranged Defense.",
        color = Color(0xFFFF6B35),
        positiveAlignment1 = CombatStatType.ATTACK,
        positiveAlignment2 = CombatStatType.SPECIAL_ATTACK,
        negativeAlignment = CombatStatType.RANGED_DEFENSE,
    ),
    CONDUIT(
        displayName = "Conduit",
        shortCode = "CND",
        roleSummary = "Special • Precision • Grid Power",
        identityDescription = "Morphin Grid channelers amplifying Special Attack and targeting Accuracy while leaving Melee Defense exposed.",
        color = ShadowViolet,
        positiveAlignment1 = CombatStatType.SPECIAL_ATTACK,
        positiveAlignment2 = CombatStatType.ACCURACY,
        negativeAlignment = CombatStatType.DEFENSE,
    ),
    MARKSMAN(
        displayName = "Marksman",
        shortCode = "MRK",
        roleSummary = "Ranged • Firepower • Finishers",
        identityDescription = "High-output sharpshooters combining lethal Ranged Attack and physical strike pressure at the cost of total HP.",
        color = CyberCyan,
        positiveAlignment1 = CombatStatType.RANGED_ATTACK,
        positiveAlignment2 = CombatStatType.ATTACK,
        negativeAlignment = CombatStatType.HP,
    ),
    INFILTRATOR(
        displayName = "Infiltrator",
        shortCode = "INF",
        roleSummary = "Speed • Accuracy • Disruption",
        identityDescription = "High-tempo ambush specialists leveraging superior Speed and pinpoint Accuracy while vulnerable to Special/Grid bursts.",
        color = DragonEmerald,
        positiveAlignment1 = CombatStatType.SPEED,
        positiveAlignment2 = CombatStatType.ACCURACY,
        negativeAlignment = CombatStatType.SPECIAL_DEFENSE,
    ),
    SENTINEL(
        displayName = "Sentinel",
        shortCode = "SNT",
        roleSummary = "Armor • Grid Ward • Bastion",
        identityDescription = "Unbreakable defensive anchors fortifying both Melee Defense and Special Defense at the expense of turn Speed.",
        color = Color(0xFF3B82F6),
        positiveAlignment1 = CombatStatType.DEFENSE,
        positiveAlignment2 = CombatStatType.SPECIAL_DEFENSE,
        negativeAlignment = CombatStatType.SPEED,
    ),
    ENGINEER(
        displayName = "Engineer",
        shortCode = "ENG",
        roleSummary = "Vitality • Ballistic Ward • Tech",
        identityDescription = "Tactical field specialists reinforcing total HP and Ranged Defense plating while trading away raw Melee Attack.",
        color = MorphinGold,
        positiveAlignment1 = CombatStatType.HP,
        positiveAlignment2 = CombatStatType.RANGED_DEFENSE,
        negativeAlignment = CombatStatType.ATTACK,
    );

    val positiveAlignments: List<CombatStatType>
        get() = listOf(positiveAlignment1, positiveAlignment2)

    /** The archetype this archetype holds tactical advantage over on the six-node wheel. */
    val strongAgainst: CombatArchetype
        get() = when (this) {
            VANGUARD -> CONDUIT
            CONDUIT -> SENTINEL
            SENTINEL -> MARKSMAN
            MARKSMAN -> INFILTRATOR
            INFILTRATOR -> ENGINEER
            ENGINEER -> VANGUARD
        }

    /** The archetype that counters this archetype on the six-node wheel. */
    val weakAgainst: CombatArchetype
        get() = when (this) {
            VANGUARD -> ENGINEER
            CONDUIT -> VANGUARD
            SENTINEL -> CONDUIT
            MARKSMAN -> SENTINEL
            INFILTRATOR -> MARKSMAN
            ENGINEER -> INFILTRATOR
        }

    fun beats(other: CombatArchetype): Boolean = strongAgainst == other
}

/**
 * Archetype assignment for any Ranger, Zord, Megazord, or Enemy.
 *
 * Stat Alignment Rules (Additive):
 * - Single-archetype unit:
 *   • Receives BOTH positive alignments from [primary] (+10% each, additive).
 *   • Receives the fixed negative alignment from [primary] (-8%, additive).
 * - Dual-archetype unit ([secondary] != null):
 *   • Receives EXACTLY TWO positive alignments: one individually chosen from [primary]'s two positives
 *     ([primaryPositive]) and one individually chosen from [secondary]'s two positives ([secondaryPositive]) (+9% each, additive).
 *   • Receives BOTH fixed negative alignments: [primary.negativeAlignment] and [secondary.negativeAlignment] (-7% each, additive).
 *   • Both archetypes are displayed equally across cards, roster, and inspection views.
 */
data class ArchetypeProfile(
    val primary: CombatArchetype,
    val secondary: CombatArchetype? = null,
    val primaryPositive: CombatStatType? = null,
    val secondaryPositive: CombatStatType? = null,
) {
    /** Detailed diagnostic message describing why this profile is invalid, or null if fully valid. */
    val validationError: String? = computeValidationError(primary, secondary, primaryPositive, secondaryPositive)

    /** Returns true if this archetype profile conforms to all design constraints. */
    val isValid: Boolean get() = validationError == null

    /**
     * Explicit validation returning [Result.success] for valid profiles,
     * or [Result.failure] with diagnostic details for malformed profiles.
     */
    fun validate(): Result<ArchetypeProfile> {
        return if (isValid) {
            Result.success(this)
        } else {
            Result.failure(IllegalArgumentException(validationError))
        }
    }

    init {
        if (validationError != null) {
            logArchetypeError("Malformed ArchetypeProfile definition: $validationError")
        }
    }

    val isDual: Boolean get() = secondary != null

    val priority: CombatArchetype get() = primary

    /**
     * Exact positive stat alignments active for this unit (always 2 stats).
     * Rejects malformed profiles with a descriptive error instead of silently substituting defaults.
     */
    val effectivePositiveAlignments: List<CombatStatType>
        get() {
            check(isValid) { "Cannot compute positive alignments for malformed ArchetypeProfile: $validationError" }
            return if (secondary != null) {
                listOf(primaryPositive!!, secondaryPositive!!)
            } else {
                primary.positiveAlignments
            }
        }

    /**
     * Exact negative stat alignments active for this unit (1 for single, 2 for dual).
     * Rejects malformed profiles with a descriptive error instead of silently substituting defaults.
     */
    val effectiveNegativeAlignments: List<CombatStatType>
        get() {
            check(isValid) { "Cannot compute negative alignments for malformed ArchetypeProfile: $validationError" }
            return if (secondary != null) {
                listOf(primary.negativeAlignment, secondary.negativeAlignment)
            } else {
                listOf(primary.negativeAlignment)
            }
        }

    /**
     * Pure additive stat modifiers from this archetype profile's positive & negative alignments.
     * Single-archetype: +10% x2 positives, -8% x1 negative.
     * Dual-archetype:   +9% x2 individualized positives, -7% x2 fixed negatives.
     */
    fun statAlignmentModifiers(): AdditiveStatModifiers {
        var mods = AdditiveStatModifiers.ZERO
        val posDelta = if (isDual) DUAL_POSITIVE_PCT else SINGLE_POSITIVE_PCT
        val negDelta = if (isDual) DUAL_NEGATIVE_PCT else SINGLE_NEGATIVE_PCT
        effectivePositiveAlignments.forEach { stat ->
            mods += AdditiveStatModifiers.singlePct(stat, posDelta)
        }
        effectiveNegativeAlignments.forEach { stat ->
            mods += AdditiveStatModifiers.singlePct(stat, negDelta)
        }
        return mods
    }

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
            val posText = effectivePositiveAlignments.joinToString(" & ") { "+${it.shortLabel}" }
            val negText = effectiveNegativeAlignments.joinToString(" & ") { "-${it.shortLabel}" }
            "Dual Archetype: ${primary.displayName} & ${secondary.displayName} ($posText • $negText)"
        } else {
            val posText = effectivePositiveAlignments.joinToString(" & ") { "+${it.shortLabel}" }
            val negText = "-${primary.negativeAlignment.shortLabel}"
            "Single Archetype: ${primary.displayName} ($posText • $negText)"
        }

    /** Archetype(s) this profile holds offensive advantage over. */
    val advantagesAgainst: List<CombatArchetype>
        get() = listOfNotNull(primary.strongAgainst, secondary?.strongAgainst).distinct()

    /** Archetype that counters this profile (single -> primary; dual -> secondary exclusively). */
    val weaknessesAgainst: List<CombatArchetype>
        get() = listOf(drawbackArchetype.weakAgainst)

    val bonusArchetypes: List<CombatArchetype>
        get() = listOfNotNull(primary, secondary)

    val drawbackArchetype: CombatArchetype
        get() = secondary ?: primary

    companion object {
        const val SINGLE_POSITIVE_PCT: Float = 0.10f
        const val SINGLE_NEGATIVE_PCT: Float = -0.08f
        const val DUAL_POSITIVE_PCT: Float = 0.09f
        const val DUAL_NEGATIVE_PCT: Float = -0.07f

        private fun logArchetypeError(message: String) {
            try {
                android.util.Log.e("ArchetypeProfile", message)
            } catch (_: Throwable) {
                System.err.println("[ArchetypeProfile ERROR] $message")
            }
        }

        fun computeValidationError(
            primary: CombatArchetype,
            secondary: CombatArchetype?,
            primaryPositive: CombatStatType?,
            secondaryPositive: CombatStatType?,
        ): String? {
            if (secondary != null) {
                if (primary == secondary) {
                    return "Dual-archetype primary and secondary cannot be identical: $primary"
                }
                if (primaryPositive == null) {
                    return "Dual-archetype [${primary.displayName} / ${secondary.displayName}] missing primary positive alignment"
                }
                if (secondaryPositive == null) {
                    return "Dual-archetype [${primary.displayName} / ${secondary.displayName}] missing secondary positive alignment"
                }
                if (primaryPositive !in primary.positiveAlignments) {
                    return "Primary positive alignment $primaryPositive is invalid for ${primary.displayName}; must be one of ${primary.positiveAlignments}"
                }
                if (secondaryPositive !in secondary.positiveAlignments) {
                    return "Secondary positive alignment $secondaryPositive is invalid for ${secondary.displayName}; must be one of ${secondary.positiveAlignments}"
                }
            } else {
                if (primaryPositive != null || secondaryPositive != null) {
                    return "Single-archetype ${primary.displayName} cannot specify custom positive stat alignments; it automatically receives all positive alignments ${primary.positiveAlignments}"
                }
            }
            return null
        }
    }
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
 * Centralized additive combat modifier tuning for the six-archetype matchup wheel.
 */
data class ArchetypeModifierConfig(
    val advantageDamageDealtDelta: Float = 0.10f,          // +10% additive damage dealt
    val disadvantageDamageDealtDelta: Float = -0.10f,      // -10% additive damage dealt
    val advantageAccuracyDeltaPct: Int = 5,                // +5% additive hit probability
    val disadvantageAccuracyDeltaPct: Int = -5,            // -5% additive hit probability
    val advantageCritChanceDeltaPct: Int = 5,              // +5pp crit chance
    val disadvantageCritChanceDeltaPct: Int = -5,          // -5pp crit chance
    val advantageStatusChanceDeltaPct: Int = 5,            // +5pp status application chance
    val disadvantageStatusChanceDeltaPct: Int = -5,        // -5pp status application chance
    val advantageDamageReceivedDelta: Float = -0.05f,      // -5% additive damage taken when resisting
    val disadvantageDamageReceivedDelta: Float = 0.05f,    // +5% additive damage taken when countered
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
    /** Pure additive damage delta (e.g., +0.15f for advantage, -0.15f for disadvantage, 0f for neutral/mixed). */
    val additiveDamageDelta: Float
        get() = (damageDealtMultiplier - 1f) + (damageReceivedMultiplier - 1f)

    val combinedDamageMultiplier: Float
        get() = (1f + additiveDamageDelta).coerceIn(0.70f, 1.30f)

    val conciseModifierText: String
        get() = when (verdict) {
            MatchupVerdict.ADVANTAGE -> "+10% DMG • +5% ACC/CRIT/FX"
            MatchupVerdict.DISADVANTAGE -> "-10% DMG • -5% ACC/CRIT/FX"
            MatchupVerdict.MIXED -> "CONTESTED MATCHUP"
            MatchupVerdict.NEUTRAL -> "NEUTRAL MATCHUP"
        }
}

/**
 * Layer 2 Archetype Support Enhancement (strictly additive alongside Layer 1 & Layer 3).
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
 * Single centralized engine evaluating all six-archetype matchups and Layer 2 support bonuses
 * identically for player Rangers, Zords, standard enemies, elites, and bosses.
 */
object ArchetypeMatchupEngine {

    val defaultConfig = ArchetypeModifierConfig()

    fun evaluate(
        attacker: ArchetypeProfile,
        defender: ArchetypeProfile,
        config: ArchetypeModifierConfig = defaultConfig,
    ): MatchupResolution {
        val defenderVulnerable = listOf(defender.drawbackArchetype)
        val attackerVulnerable = listOf(attacker.drawbackArchetype)

        val winningPair = attacker.bonusArchetypes.firstNotNullOfOrNull { a ->
            defenderVulnerable.firstOrNull { d -> a.beats(d) }?.let { d -> a to d }
        }
        val attackerAdv = winningPair != null

        val counteringPair = defender.bonusArchetypes.firstNotNullOfOrNull { d ->
            attackerVulnerable.firstOrNull { a -> d.beats(a) }?.let { a -> d to a }
        }
        val attackerDis = counteringPair != null

        val verdict = when {
            attackerAdv && attackerDis -> MatchupVerdict.MIXED
            attackerAdv -> MatchupVerdict.ADVANTAGE
            attackerDis -> MatchupVerdict.DISADVANTAGE
            else -> MatchupVerdict.NEUTRAL
        }

        // Strict non-stacking single-tier additive modifiers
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
            MatchupVerdict.ADVANTAGE -> "${winningPair!!.first.displayName} > ${winningPair.second.displayName}"
            MatchupVerdict.DISADVANTAGE -> "${counteringPair!!.second.displayName} < ${counteringPair.first.displayName}"
            MatchupVerdict.MIXED -> "${winningPair!!.first.shortCode} ADV vs ${counteringPair!!.first.shortCode} Counter"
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
            CombatArchetype.SENTINEL -> if (supportKind == SupportKind.ALLY_BUFF) {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.SENTINEL,
                    badgeTitle = "Sentinel Aegis",
                    description = "Fortifies allies with +11% Max HP Grid Barrier.",
                    bonusShieldPercent = 0.11f,
                )
            } else {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.SENTINEL,
                    badgeTitle = "Sentinel Lockdown",
                    description = "Fractures enemy posture with Armor Break & -8% Accuracy.",
                    bonusArmorBreak = true,
                    accuracyDeltaPct = -8,
                )
            }
            CombatArchetype.ENGINEER -> if (supportKind == SupportKind.ALLY_BUFF) {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.ENGINEER,
                    badgeTitle = "Engineer Overclock",
                    description = "Routes +8 EP and +6% Barrier reinforcement to allies.",
                    bonusShieldPercent = 0.06f,
                    bonusEpTransfer = 8,
                )
            } else {
                SupportArchetypeEnhancement(
                    archetype = CombatArchetype.ENGINEER,
                    badgeTitle = "Engineer Countermeasure",
                    description = "Jams enemy optics (-10% Accuracy) and siphons 8 EP.",
                    accuracyDeltaPct = -10,
                    bonusEpTransfer = -8,
                )
            }
        }
    }
}

/**
 * Audit flag for manual review of existing Ranger archetype assignments
 * (preserving existing assignments rather than auto-rewriting them).
 */
data class ArchetypeAuditFlag(
    val rangerId: String,
    val currentProfile: ArchetypeProfile,
    val suggestedReviewNote: String,
)

/**
 * Authoritative Archetype assignments for all 41 playable Rangers, all 18 Zords/Megazords,
 * 3 Rank-100 combinations, enemies, elites, bosses, and curated Boss Phase Transitions.
 *
 * Dual-archetype Rangers have individually configured positive alignments (1 from primary,
 * 1 from secondary) reflecting each Ranger's unique personality, abilities, and combat role.
 */
object ArchetypeCatalog {

    private val rangerProfiles: Map<String, ArchetypeProfile> = mapOf(
        // ==================== MIGHTY MORPHIN POWER RANGERS ====================
        "mmpr_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        // Tommy (MMPR Green): Conduit/Vanguard -> +Special Attack (Dragon Dagger Grid energy) & +Attack (close-quarters martial arts)
        "mmpr_green" to ArchetypeProfile(
            primary = CombatArchetype.CONDUIT,
            secondary = CombatArchetype.VANGUARD,
            primaryPositive = CombatStatType.SPECIAL_ATTACK,
            secondaryPositive = CombatStatType.ATTACK,
        ),
        // Billy Cranston (MMPR Blue): Approved revision -> Engineer
        "mmpr_blue" to ArchetypeProfile(CombatArchetype.ENGINEER),
        // Tommy (MMPR White): Vanguard/Conduit -> +Attack (Saba swordplay) & +Accuracy (disciplined leadership precision)
        "mmpr_white" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.ACCURACY,
        ),
        // Ninjor: Infiltrator/Conduit -> +Speed (stealth ninja tempo) & +Special Attack (ancient temple magic/Battle Mode)
        "mmpr_ninjor" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "mmpr_pink" to ArchetypeProfile(CombatArchetype.MARKSMAN),

        // ==================== DINO THUNDER ====================
        "dino_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        // Dr. Tommy Oliver (Dino Thunder Black): Approved revision -> Sentinel/Conduit (+Special Defense & +Special Attack)
        "dino_black" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.SPECIAL_DEFENSE,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "dino_yellow" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        // Trent (Dino White): Infiltrator/Vanguard -> +Speed (super-speed camouflage ambush) & +Attack (Drago Sword slash)
        "dino_white" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.VANGUARD,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.ATTACK,
        ),

        // ==================== S.P.D. ====================
        "spd_red" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        // Anubis Cruger (SPD Shadow): Vanguard/Infiltrator -> +Attack (Shadow Saber mastery) & +Accuracy (unerring veteran precision)
        "spd_shadow" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.ACCURACY,
        ),
        // Sky Tate (S.P.D. Blue): Approved revision -> Sentinel
        "spd_blue" to ArchetypeProfile(CombatArchetype.SENTINEL),
        "spd_green" to ArchetypeProfile(CombatArchetype.CONDUIT),

        // ==================== NINJA STORM ====================
        "ninja_red" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "ninja_blue" to ArchetypeProfile(CombatArchetype.CONDUIT),
        // Dustin Brooks (Ninja Storm Yellow): Approved revision -> Sentinel
        "ninja_yellow" to ArchetypeProfile(CombatArchetype.SENTINEL),
        // Hunter (Crimson Thunder): Vanguard/Infiltrator -> +Attack (ferocious frontal blitz) & +Speed (relentless thunder tempo)
        "ninja_crimson" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        "ninja_navy" to ArchetypeProfile(CombatArchetype.VANGUARD),
        // Cam (Green Samurai Ranger): Conduit/Infiltrator -> +Special Attack (Samurai Amulet & Lightning Riff) & +Speed (Cyclone Saber Agility)
        "ninja_green" to ArchetypeProfile(
            primary = CombatArchetype.CONDUIT,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.SPECIAL_ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),

        // ==================== MYSTIC FORCE ====================
        "mystic_red" to ArchetypeProfile(CombatArchetype.CONDUIT),
        // Daggeron (Solaris Knight): Conduit/Marksman -> +Special Attack (ancient solar magic) & +Ranged Attack (Laser Lamp)
        "mystic_gold" to ArchetypeProfile(
            primary = CombatArchetype.CONDUIT,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.SPECIAL_ATTACK,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        "mystic_green" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "mystic_blue" to ArchetypeProfile(CombatArchetype.CONDUIT),

        // ==================== POWER RANGERS IN SPACE ====================
        "in_space_blue" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "in_space_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "in_space_black" to ArchetypeProfile(CombatArchetype.VANGUARD),
        // Zhane (Space Silver): Infiltrator/Conduit -> +Accuracy (Silverizer trick-shot finesse) & +Special Attack (KO-35 energy bursts)
        "in_space_silver" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.ACCURACY,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),

        // ==================== ALIEN RANGERS OF AQUITAR ====================
        // Delphine (Alien White): Vanguard/Conduit -> +Special Attack (hydro-wave leadership) & +Accuracy (tactical precision)
        "alien_white" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.SPECIAL_ATTACK,
            secondaryPositive = CombatStatType.ACCURACY,
        ),
        "alien_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "alien_blue" to ArchetypeProfile(CombatArchetype.CONDUIT),
        "alien_yellow" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "alien_black" to ArchetypeProfile(CombatArchetype.INFILTRATOR),

        // ==================== JUNGLE FURY & ZEO ====================
        // RJ (Jungle Purple): Infiltrator/Conduit -> +Speed (Muay Thai fluidity) & +Accuracy (measured Pai Zhuq strikes)
        "jungle_purple" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.ACCURACY,
        ),
        // Zeo Gold: Conduit/Vanguard -> +Accuracy (Triforian cosmic lock) & +Special Attack (Golden Power Staff energy)
        "zeo_gold" to ArchetypeProfile(
            primary = CombatArchetype.CONDUIT,
            secondary = CombatArchetype.VANGUARD,
            primaryPositive = CombatStatType.ACCURACY,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        // Auric the Conqueror (Humanoid): Vanguard/Sentinel -> +Attack (Sword of Auric cleave) & +Defense (rigid carved tiki stone cape)
        "zeo_auric" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.SENTINEL,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.DEFENSE,
        ),

        // ==================== POWER RANGERS TURBO ====================
        "turbo_red" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "turbo_blue" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "turbo_green" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "turbo_yellow" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "turbo_pink" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        // Blue Centurion: Approved revision -> Sentinel/Marksman (+Defense & +Ranged Attack)
        "turbo_blue_centurion" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        // Original Master Kaku Chosen: Turtle Ranger -> Sentinel/Vanguard (+Defense & +Attack)
        "ranger_turtle" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.VANGUARD,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.ATTACK,
        ),
        // Captain Mitchell Chosen: Titanium Ranger -> Vanguard/Marksman (+Attack & +Ranged Attack)
        "ranger_titanium" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        // Zordon Chosen: Phantom Ranger -> Infiltrator/Marksman (+Speed & +Ranged Attack)
        "ranger_phantom" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        // Earth Prime Act I Hero: Dairanger Red -> Vanguard/Infiltrator (+Attack & +Speed)
        "dairanger_red" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),

        // ==================== POWER RANGERS IN SPACE (CORE EXPANSION) ====================
        "in_space_yellow" to ArchetypeProfile(
            primary = CombatArchetype.MARKSMAN,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.RANGED_ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        "in_space_pink" to ArchetypeProfile(
            primary = CombatArchetype.CONDUIT,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.SPECIAL_ATTACK,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),

        // ==================== ACT 2 STORY / TEMPLATE RANGER (HIDDEN) ====================
        "lost_galaxy_green" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        "lost_galaxy_phoenix" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "time_force_pink" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.VANGUARD,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.ATTACK,
        ),
    )

    /**
     * Completed manual review audit log reflecting the approved Ranger archetype classifications.
     */
    val manualReviewAuditFlags: List<ArchetypeAuditFlag> = listOf(
        ArchetypeAuditFlag(
            rangerId = "mmpr_blue",
            currentProfile = rangerProfiles.getValue("mmpr_blue"),
            suggestedReviewNote = "Approved & applied: Billy Cranston revised to Engineer.",
        ),
        ArchetypeAuditFlag(
            rangerId = "spd_blue",
            currentProfile = rangerProfiles.getValue("spd_blue"),
            suggestedReviewNote = "Approved & applied: Sky Tate revised to Sentinel.",
        ),
        ArchetypeAuditFlag(
            rangerId = "dino_black",
            currentProfile = rangerProfiles.getValue("dino_black"),
            suggestedReviewNote = "Approved & applied: Dr. Tommy Oliver revised to Sentinel / Conduit.",
        ),
        ArchetypeAuditFlag(
            rangerId = "turbo_blue_centurion",
            currentProfile = rangerProfiles.getValue("turbo_blue_centurion"),
            suggestedReviewNote = "Approved & applied: Blue Centurion revised to Sentinel / Marksman.",
        ),
        ArchetypeAuditFlag(
            rangerId = "ninja_yellow",
            currentProfile = rangerProfiles.getValue("ninja_yellow"),
            suggestedReviewNote = "Approved & applied: Dustin Brooks revised to Sentinel.",
        ),
        ArchetypeAuditFlag(
            rangerId = "alien_blue",
            currentProfile = rangerProfiles.getValue("alien_blue"),
            suggestedReviewNote = "Approved & retained: Cestro remains Conduit.",
        ),
        ArchetypeAuditFlag(
            rangerId = "turbo_green",
            currentProfile = rangerProfiles.getValue("turbo_green"),
            suggestedReviewNote = "Approved & retained: Turbo Green remains Vanguard.",
        ),
        ArchetypeAuditFlag(
            rangerId = "ninja_green",
            currentProfile = rangerProfiles.getValue("ninja_green"),
            suggestedReviewNote = "Approved & retained: Cam Watanabe remains Conduit / Infiltrator.",
        ),
    )

    private val zordProfiles: Map<String, ArchetypeProfile> = mapOf(
        "zord_dino_megazord" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "zord_dragonzord" to ArchetypeProfile(
            primary = CombatArchetype.MARKSMAN,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.RANGED_ATTACK,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "zord_dragonzord_battle_mode" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "zord_thundersaurus" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "zord_delta_squad" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "zord_solaris_titan" to ArchetypeProfile(
            primary = CombatArchetype.CONDUIT,
            secondary = CombatArchetype.SENTINEL,
            primaryPositive = CombatStatType.SPECIAL_ATTACK,
            secondaryPositive = CombatStatType.SPECIAL_DEFENSE,
        ),
        "zord_shogun_megazord" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.VANGUARD,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.ATTACK,
        ),
        "zord_white_falcon" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "zord_white_tiger_megazord" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        "zord_turbo_red_lightning" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "zord_turbo_mountain_blaster" to ArchetypeProfile(CombatArchetype.VANGUARD),
        "zord_turbo_desert_thunder" to ArchetypeProfile(
            primary = CombatArchetype.ENGINEER,
            secondary = CombatArchetype.SENTINEL,
            primaryPositive = CombatStatType.HP,
            secondaryPositive = CombatStatType.DEFENSE,
        ),
        "zord_turbo_dune_star" to ArchetypeProfile(CombatArchetype.INFILTRATOR),
        "zord_turbo_wind_chaser" to ArchetypeProfile(CombatArchetype.MARKSMAN),
        "zord_turbo_megazord" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        "zord_robo_racer" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        "zord_crimson_beetle" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        "zord_navy_beetle" to ArchetypeProfile(
            primary = CombatArchetype.ENGINEER,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.RANGED_DEFENSE,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        // NEW: Green Samurai's Individual Transformable Zord
        "zord_samurai_star" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.ENGINEER,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.RANGED_DEFENSE,
        ),
        // Auric the Conqueror (Giant Megazord Form): Independent Dual-Archetype Sentinel/Conduit -> +Defense (colossal tiki stone bulwark) & +Special Attack (Key of Auric solar seal)
        "zord_auric_giant" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        // Ninjor Battle Mode (Giant Megazord Samurai Form): Independent Dual-Archetype Vanguard/Infiltrator -> +Attack (colossal katana fury) & +Speed (temple battle agility)
        "zord_ninjor_battle_mode" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        // Torozord (Magna Defender Giant Form): Independent Dual-Archetype Vanguard/Sentinel -> +Attack (Twin Bull Sword & Knight Axe) & +Defense (Taurus Obsidian Plate)
        AuricConquerorRules.TOROZORD_ID to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.SENTINEL,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.DEFENSE,
        ),
        // Established Rank-100 Combinations (strictly preserved)
        "combo_mega_dragonzord" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "combo_shogun_megafalconzord" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        "combo_ninja_thunder_megazord" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        // Tor the Shuttle Zord: Sentinel/Engineer -> +Defense (Colossal armored carapace) & +HP (Carrier fortress bulk)
        "zord_tor_shuttle" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.ENGINEER,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.HP,
        ),
        // Artillatron: Sentinel/Marksman -> +Defense (Armored Turbo Carrier Bays) & +Ranged Attack (Six-Barrel Rotary Gatling)
        "zord_artillatron" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        // Pyramidas: Sentinel/Conduit -> +Defense (Colossal Golden Pyramid) & +Special Attack (Zeo Lightning Storm)
        "zord_pyramidas" to ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.DEFENSE,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        // Max Solarzord: Marksman/Conduit -> +Ranged Attack (Orbital solar cannons) & +Special Attack (Solar collector overdrive)
        "zord_max_solarzord" to ArchetypeProfile(
            primary = CombatArchetype.MARKSMAN,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.RANGED_ATTACK,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        // Red Dragon Thunder Zord: Vanguard/Conduit -> +Attack (Power Staff & Dragon Claws) & +Special Attack (Thunder Dragon Flame)
        "zord_red_dragon_thunder" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
        // Astro Megazord: Vanguard/Marksman -> +Attack (Astro Saber) & +Ranged Attack (Astro Megaship Bridge Blasters)
        "zord_astro_megazord" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        // Astro Megaship: Marksman/Sentinel -> +Ranged Attack (dorsal twin blasters) & +Defense (deflector hull plating & escort shields)
        "zord_astro_megaship" to ArchetypeProfile(
            primary = CombatArchetype.MARKSMAN,
            secondary = CombatArchetype.SENTINEL,
            primaryPositive = CombatStatType.RANGED_ATTACK,
            secondaryPositive = CombatStatType.DEFENSE,
        ),
        // Mega Winger: Marksman/Infiltrator -> +Ranged Attack (Winger Cannon) & +Speed (Supersonic Ship Mode)
        "zord_mega_winger" to ArchetypeProfile(
            primary = CombatArchetype.MARKSMAN,
            secondary = CombatArchetype.INFILTRATOR,
            primaryPositive = CombatStatType.RANGED_ATTACK,
            secondaryPositive = CombatStatType.SPEED,
        ),
        "zord_condor_galactazord" to ArchetypeProfile(
            primary = CombatArchetype.INFILTRATOR,
            secondary = CombatArchetype.MARKSMAN,
            primaryPositive = CombatStatType.SPEED,
            secondaryPositive = CombatStatType.RANGED_ATTACK,
        ),
        "zord_stratoforce_megazord" to ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        ),
    )

    private val specialBossTransitions: Map<String, List<BossPhaseTransitionDef>> = mapOf(
        "lord_zedd" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.55f,
                newProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT, CombatStatType.ATTACK, CombatStatType.SPECIAL_ATTACK),
                phaseTitle = "Z-STAFF OVERDRIVE",
                announcement = "Lord Zedd shifts archetype to VANGUARD / CONDUIT!",
                vfxAccentColor = RangerCrimson,
            ),
        ),
        "mesogog" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.50f,
                newProfile = ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT, CombatStatType.SPEED, CombatStatType.SPECIAL_ATTACK),
                phaseTitle = "MUTAGEN APEX SHIFT",
                announcement = "Mesogog mutates archetype to INFILTRATOR / CONDUIT!",
                vfxAccentColor = DragonEmerald,
            ),
        ),
        "gruumm" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.SCRIPTED_TURN,
                triggerTurnNumber = 3,
                newProfile = ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.VANGUARD, CombatStatType.RANGED_ATTACK, CombatStatType.ATTACK),
                phaseTitle = "TROOBIAN ARTILLERY SHIFT",
                announcement = "Emperor Gruumm switches to MARKSMAN / VANGUARD barrage protocol!",
                vfxAccentColor = CyberCyan,
            ),
        ),
        "psycho_silver" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.55f,
                newProfile = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR, CombatStatType.ATTACK, CombatStatType.SPEED),
                phaseTitle = "DARK SPECTER STANCE",
                announcement = "Psycho Silver Replicant shifts to VANGUARD / INFILTRATOR!",
                vfxAccentColor = MorphinGold,
            ),
        ),
        "ecliptor" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.SCRIPTED_TURN,
                triggerTurnNumber = 3,
                newProfile = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.SENTINEL, CombatStatType.SPECIAL_ATTACK, CombatStatType.DEFENSE),
                phaseTitle = "DARK SABER RESONANCE",
                announcement = "Ecliptor channels Dark Specter energy — shifting to CONDUIT / SENTINEL!",
                vfxAccentColor = ShadowViolet,
            ),
        ),
        "drakkon_titan" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.60f,
                newProfile = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.MARKSMAN, CombatStatType.SPECIAL_ATTACK, CombatStatType.RANGED_ATTACK),
                phaseTitle = "SHATTERED GRID OVERCLOCK",
                announcement = "Grid Colossus Mk-X shifts archetype to CONDUIT / MARKSMAN!",
                vfxAccentColor = ShadowViolet,
            ),
        ),
        "master_vile" to listOf(
            BossPhaseTransitionDef(
                phaseIndex = 1,
                trigger = BossTransitionTrigger.HEALTH_THRESHOLD,
                hpThresholdFraction = 0.50f,
                newProfile = ArchetypeProfile(CombatArchetype.MARKSMAN, CombatArchetype.CONDUIT, CombatStatType.RANGED_ATTACK, CombatStatType.SPECIAL_ATTACK),
                phaseTitle = "ORB OF DOOM ALIGNMENT",
                announcement = "Master Vile shifts archetype to MARKSMAN / CONDUIT!",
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

    fun profileForEnemy(
        enemyId: String,
        enemyName: String = "",
        tier: OpponentTier = OpponentTier.MINOR,
    ): ArchetypeProfile {
        val key = "${enemyId.lowercase()} ${enemyName.lowercase()}"
        return when {
            "lord_zedd" in key || "zedd" in key -> ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD, CombatStatType.SPECIAL_ATTACK, CombatStatType.ATTACK)
            "mesogog" in key -> ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.INFILTRATOR, CombatStatType.SPECIAL_ATTACK, CombatStatType.SPEED)
            "gruumm" in key -> ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.MARKSMAN, CombatStatType.ATTACK, CombatStatType.RANGED_ATTACK)
            "psycho_silver" in key || "psycho silver" in key -> ArchetypeProfile(CombatArchetype.INFILTRATOR, CombatArchetype.CONDUIT, CombatStatType.SPEED, CombatStatType.SPECIAL_ATTACK)
            "ecliptor" in key -> ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.INFILTRATOR, CombatStatType.ATTACK, CombatStatType.ACCURACY)
            "drakkon" in key || "colossus" in key -> ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT, CombatStatType.ATTACK, CombatStatType.SPECIAL_ATTACK)
            "master_vile" in key || "vile" in key -> ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.MARKSMAN, CombatStatType.SPECIAL_ATTACK, CombatStatType.RANGED_ATTACK)
            "sentinel" in key || "warden" in key || "bulwark" in key || "aegis" in key || "fortress" in key || "goldar" in key ->
                ArchetypeProfile(CombatArchetype.SENTINEL)
            "engineer" in key || "drone" in key || "mech" in key || "turret" in key || "rig" in key || "cyclopsis" in key || "finster" in key || "zurgane" in key ->
                ArchetypeProfile(CombatArchetype.ENGINEER)
            "rito" in key || "lothor" in key || "motodrone" in key -> ArchetypeProfile(CombatArchetype.VANGUARD)
            "quantron" in key || "krybot" in key || "blaster" in key || "sniper" in key || "cannon" in key || "laser" in key ->
                ArchetypeProfile(CombatArchetype.MARKSMAN)
            "tengu" in key || "kelzak" in key || "zeltrax" in key || "shadow" in key || "ninja" in key || "psycho" in key ->
                ArchetypeProfile(CombatArchetype.INFILTRATOR)
            "rita" in key || "mystic" in key || "koragg" in key || "morticon" in key || "hydro" in key || "sorcer" in key || "mage" in key ->
                ArchetypeProfile(CombatArchetype.CONDUIT)
            tier == OpponentTier.BOSS -> ArchetypeProfile(CombatArchetype.CONDUIT)
            tier == OpponentTier.GIANT_BOSS -> ArchetypeProfile(CombatArchetype.SENTINEL)
            tier == OpponentTier.MAJOR -> ArchetypeProfile(CombatArchetype.MARKSMAN)
            else -> ArchetypeProfile(CombatArchetype.VANGUARD)
        }
    }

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

    /**
     * Audits all defined profiles across Rangers, Zords, combinations, and boss transitions.
     * Returns a list of diagnostic error messages, which is empty if all definitions are valid.
     */
    fun validateAll(): List<String> {
        val errors = mutableListOf<String>()
        rangerProfiles.forEach { (id, profile) ->
            profile.validationError?.let { errors.add("Ranger [$id]: $it") }
        }
        zordProfiles.forEach { (id, profile) ->
            profile.validationError?.let { errors.add("Zord [$id]: $it") }
        }
        specialBossTransitions.forEach { (id, transitions) ->
            transitions.forEachIndexed { idx, t ->
                t.newProfile.validationError?.let { errors.add("Boss [$id phase $idx]: $it") }
            }
        }
        return errors
    }
}
