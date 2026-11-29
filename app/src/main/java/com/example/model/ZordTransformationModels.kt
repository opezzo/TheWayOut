package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold

/**
 * Single selectable form for a transformable single-pilot Zord.
 * Forms share 100% of progression (level/rank, stars, prestige, shards, passives, components)
 * via the same [OwnedZord] entry and toggle strictly pre-deployment via [OwnedZord.selectedFormId].
 */
data class ZordFormDef(
    val formId: String,
    val displayName: String,
    val shortLabel: String,
    val roleTag: String,
    val description: String,
    val accentColor: Color,
    val additiveStatMods: AdditiveStatModifiers,
    val isCombinationCompatibleForm: Boolean = true,
) {
    val statSummaryText: String
        get() {
            val parts = buildList {
                CombatStatType.entries.forEach { stat ->
                    val pct = additiveStatMods.pctFor(stat)
                    if (pct > 0.001f) add("+${(pct * 100).toInt()}% ${stat.shortLabel}")
                }
                CombatStatType.entries.forEach { stat ->
                    val pct = additiveStatMods.pctFor(stat)
                    if (pct < -0.001f) add("${(pct * 100).toInt()}% ${stat.shortLabel}")
                }
            }
            return parts.joinToString(" • ")
        }

    val statSummary: String get() = statSummaryText
}

data class TransformableZordSpec(
    val zordId: String,
    val defaultFormId: String,
    val forms: List<ZordFormDef>,
) {
    fun resolveForm(formId: String?): ZordFormDef {
        if (!formId.isNullOrBlank()) {
            forms.firstOrNull { it.formId.equals(formId, ignoreCase = true) }?.let { return it }
        }
        return forms.firstOrNull { it.formId == defaultFormId } ?: forms.first()
    }

    fun formById(formId: String?): ZordFormDef = resolveForm(formId)

    fun nextForm(currentFormId: String?): ZordFormDef {
        val current = resolveForm(currentFormId)
        val idx = forms.indexOfFirst { it.formId == current.formId }.coerceAtLeast(0)
        return forms[(idx + 1) % forms.size]
    }

    fun nextFormAfter(currentFormId: String?): ZordFormDef = nextForm(currentFormId)
}

/**
 * Unified transformation framework for single-pilot transformable Zords:
 * 1. Blue Centurion's Turbo Zord (`zord_robo_racer`): Patrol Cruiser Mode <-> Battle Mode (remains Expedition-exclusive)
 * 2. Ninja Storm Green Samurai's Individual Zord (`zord_samurai_star`): Samurai Star Chopper Mode <-> Battle Mode
 */
object ZordTransformationCatalog {

    val specsByZordId: Map<String, TransformableZordSpec> = mapOf(
        "zord_robo_racer" to TransformableZordSpec(
            zordId = "zord_robo_racer",
            defaultFormId = "battle",
            forms = listOf(
                ZordFormDef(
                    formId = "battle",
                    displayName = "Robo Racer Battle Mode",
                    shortLabel = "BATTLE MODE",
                    roleTag = "Armored Law Enforcer",
                    description = "Upright bipedal combat chassis wielding the Synergizer Riot Shield and Robo Blaster.",
                    accentColor = CyberCyan,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.05f,
                        attackPct = 0.09f,
                        defensePct = 0.08f,
                        speedPct = -0.06f,
                        rangedDefensePct = -0.04f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "cruiser",
                    displayName = "Patrol Cruiser Mode",
                    shortLabel = "CRUISER MODE",
                    roleTag = "High-Speed Interception",
                    description = "Siren-blazing interceptor cruiser prioritizing pursuit Speed, Ranged Attack, and Ballistic Plating.",
                    accentColor = Color(0xFF38BDF8),
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.10f,
                        rangedAttackPct = 0.08f,
                        rangedDefensePct = 0.08f,
                        attackPct = -0.06f,
                        defensePct = -0.06f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
            ),
        ),
        "zord_samurai_star" to TransformableZordSpec(
            zordId = "zord_samurai_star",
            defaultFormId = "chopper",
            forms = listOf(
                ZordFormDef(
                    formId = "chopper",
                    displayName = "Samurai Star Chopper",
                    shortLabel = "CHOPPER MODE",
                    roleTag = "Aerial Rotary Striker",
                    description = "High-mobility emerald helicopter gunship firing spinning rotor blades and nose lasers.",
                    accentColor = DragonEmerald,
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.10f,
                        rangedAttackPct = 0.09f,
                        accuracyPct = 0.06f,
                        attackPct = -0.06f,
                        defensePct = -0.06f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "battle",
                    displayName = "Samurai Star Battle Mode",
                    shortLabel = "BATTLE MODE",
                    roleTag = "Single-Pilot Samurai Mech",
                    description = "Transformed samurai warrior mode channeling rotor-shield melee cleaves and Emerald Cyclone Grid strikes.",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        attackPct = 0.09f,
                        specialAttackPct = 0.08f,
                        defensePct = 0.06f,
                        speedPct = -0.06f,
                        rangedAttackPct = -0.06f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
        "zord_red_dragon_thunder" to TransformableZordSpec(
            zordId = "zord_red_dragon_thunder",
            defaultFormId = "dragon",
            forms = listOf(
                ZordFormDef(
                    formId = "dragon",
                    displayName = "Red Dragon Thunder Zord (Dragon Form)",
                    shortLabel = "DRAGON FORM",
                    roleTag = "Celestial Flame Dragon",
                    description = "Serpentine Eastern mechanical dragon excelling in aerial Speed, fiery Special Attack, and sweeping Dragon Breath.",
                    accentColor = Color(0xFFDC2626),
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.10f,
                        specialAttackPct = 0.10f,
                        accuracyPct = 0.06f,
                        defensePct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "robot",
                    displayName = "Red Dragon Thunder Zord (Warrior Mode)",
                    shortLabel = "WARRIOR MODE",
                    roleTag = "Thunder Staff Martial Mech",
                    description = "Transformed bipedal crimson warrior wielding its twin-tipped Power Staff for crushing Melee Attack and fortified Defense.",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.06f,
                        attackPct = 0.12f,
                        defensePct = 0.09f,
                        speedPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
        "zord_tor_shuttle" to TransformableZordSpec(
            zordId = "zord_tor_shuttle",
            defaultFormId = "carrier",
            forms = listOf(
                ZordFormDef(
                    formId = "carrier",
                    displayName = "Tor the Shuttlezord (Carrier Mode)",
                    shortLabel = "CARRIER MODE",
                    roleTag = "Armored Shuttle Carrier",
                    description = "Quadruped armored tortoise carrier with hexagonal jade carapace plating and twin horn cannons. Base Carrier Mode follows standard 3-move Zord combat rules (80 EN cap).",
                    accentColor = Color(0xFF15803D),
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.08f,
                        defensePct = 0.10f,
                        rangedDefensePct = 0.08f,
                        speedPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "battle",
                    displayName = "Tor the Shuttlezord (Battle Mode)",
                    shortLabel = "BATTLE MODE",
                    roleTag = "Colossal Warrior Megazord",
                    description = "Upright bipedal Carrier Megazord towering over the battlefield with shoulder turrets, central Red Dragon docking bay core, and full 4-move Megazord combat rules (120 EN cap).",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.12f,
                        attackPct = 0.12f,
                        specialAttackPct = 0.10f,
                        defensePct = 0.10f,
                        speedPct = -0.06f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
    )

    fun isTransformable(zordId: String): Boolean = zordId in specsByZordId

    fun specFor(zordId: String): TransformableZordSpec? = specsByZordId[zordId]

    fun activeFormFor(zordId: String, owned: OwnedZord?): ZordFormDef? =
        specFor(zordId)?.resolveForm(owned?.selectedFormId)

    fun activeFormFor(zordId: String, formId: String?): ZordFormDef? =
        specFor(zordId)?.resolveForm(formId)

    fun formModifiersFor(zordId: String, formId: String?): AdditiveStatModifiers =
        specFor(zordId)?.resolveForm(formId)?.additiveStatMods ?: AdditiveStatModifiers.ZERO

    fun isValidFormFor(zordId: String, formId: String): Boolean =
        specFor(zordId)?.forms?.any { it.formId.equals(formId, ignoreCase = true) } == true

    /**
     * Validates that if a transformable Zord participates in a Zord combination, it is configured
     * in its combination-compatible form (and never duplicated as two separate units).
     */
    fun isFormCompatibleForCombination(zordId: String, owned: OwnedZord?): Boolean {
        val spec = specFor(zordId) ?: return true
        return spec.resolveForm(owned?.selectedFormId).isCombinationCompatibleForm
    }
}
