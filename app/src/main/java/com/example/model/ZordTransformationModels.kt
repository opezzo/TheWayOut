package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson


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
        val normalizedId = ZordTransformationCatalog.normalizeFormId(zordId, formId)
        if (!normalizedId.isNullOrBlank()) {
            forms.firstOrNull { it.formId.equals(normalizedId, ignoreCase = true) }?.let { return it }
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
        "zord_artillatron" to TransformableZordSpec(
            zordId = "zord_artillatron",
            defaultFormId = "carrier",
            forms = listOf(
                ZordFormDef(
                    formId = "carrier",
                    displayName = "Artillatron (Carrier Mode)",
                    shortLabel = "CARRIER MODE",
                    roleTag = "Turbo Armored Carrier",
                    description = "Articulated heavy Turbo carrier transport housing numbered garage bays. Mode changes preserve identical base stats.",
                    accentColor = Color(0xFFEAB308),
                    additiveStatMods = AdditiveStatModifiers.ZERO,
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "warrior",
                    displayName = "Artillatron (Warrior Mode)",
                    shortLabel = "WARRIOR MODE",
                    roleTag = "Artillery Carrier Mech",
                    description = "Upright bipedal Warrior Mode armed with rotary gatling cannon, mechanical claw, and reinforced numbered bay armor.",
                    accentColor = RangerCrimson,
                    additiveStatMods = AdditiveStatModifiers.ZERO,
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
        "zord_pyramidas" to TransformableZordSpec(
            zordId = "zord_pyramidas",
            defaultFormId = "carrier",
            forms = listOf(
                ZordFormDef(
                    formId = "carrier",
                    displayName = "Pyramidas (Carrier Mode)",
                    shortLabel = "PYRAMID MODE",
                    roleTag = "Ancient Zeo Carrier",
                    description = "Colossal golden pyramid vessel of the Gold Zeo Ranger. Mode changes preserve identical base stats.",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers.ZERO,
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "warrior",
                    displayName = "Pyramidas (Warrior Mode)",
                    shortLabel = "WARRIOR MODE",
                    roleTag = "Golden Pyramid Titan",
                    description = "Towering golden Warrior Mode channeling cosmic Zeo lightning through its crimson chest prism.",
                    accentColor = Color(0xFFF59E0B),
                    additiveStatMods = AdditiveStatModifiers.ZERO,
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
        "zord_max_solarzord" to TransformableZordSpec(
            zordId = "zord_max_solarzord",
            defaultFormId = "vehicle",
            forms = listOf(
                ZordFormDef(
                    formId = "vehicle",
                    displayName = "Max Solarzord (Space Shuttle Mode)",
                    shortLabel = "SHUTTLE MODE",
                    roleTag = "Orbital Solar Shuttle",
                    description = "Supersonic Lightspeed space shuttle with gold solar collector wings, cobalt booster fins, and rapid laser strafing. Base Shuttle Mode follows agile 3-move Zord combat rules (80 EN cap).",
                    accentColor = CyberCyan,
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.11f,
                        rangedAttackPct = 0.10f,
                        accuracyPct = 0.07f,
                        defensePct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "warrior",
                    displayName = "Max Solarzord (Warrior Mode)",
                    shortLabel = "WARRIOR MODE",
                    roleTag = "Solar Collector Megazord",
                    description = "Upright bipedal Warrior Mode with deployed golden solar wing collectors, crimson-trimmed chest reactor, and full 4-move Megazord combat rules (120 EN cap).",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.10f,
                        attackPct = 0.11f,
                        specialAttackPct = 0.12f,
                        defensePct = 0.09f,
                        speedPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
        "zord_astro_megazord" to TransformableZordSpec(
            zordId = "zord_astro_megazord",
            defaultFormId = "megazord",
            forms = listOf(
                ZordFormDef(
                    formId = "megazord",
                    displayName = "Astro Megazord (Battle Mode)",
                    shortLabel = "MEGAZORD MODE",
                    roleTag = "Orbital Saber Titan",
                    description = "Shuttle-docked Astro Megazord wielding the Astro Megazord Saber, Shield, and Blaster for balanced heavy combat.",
                    accentColor = Color(0xFF1D4ED8),
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.08f,
                        attackPct = 0.11f,
                        defensePct = 0.09f,
                        speedPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "megaship",
                    displayName = "Astro Megaship (Starship Mode)",
                    shortLabel = "MEGASHIP MODE",
                    roleTag = "Hyper-Warp Space Cruiser",
                    description = "High-velocity orbital flagship configured for twin ion cannon salvos, Speed, and long-range bombardment.",
                    accentColor = CyberCyan,
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.11f,
                        rangedAttackPct = 0.11f,
                        accuracyPct = 0.07f,
                        attackPct = -0.06f,
                        defensePct = -0.05f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
            ),
        ),
        "zord_condor_galactazord" to TransformableZordSpec(
            zordId = "zord_condor_galactazord",
            defaultFormId = "zord",
            forms = listOf(
                ZordFormDef(
                    formId = "zord",
                    displayName = "Condor Galactazord (Armored Zord)",
                    shortLabel = "ZORD MODE",
                    roleTag = "Metallic Emerald Raptor",
                    description = "Metallic emerald-and-silver Condor Zord with splayed razor feather blades and blocky golden talons.",
                    accentColor = DragonEmerald,
                    additiveStatMods = AdditiveStatModifiers(
                        rangedAttackPct = 0.10f,
                        defensePct = 0.08f,
                        speedPct = 0.06f,
                        hpPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "beast",
                    displayName = "Condor Galactabeast (Beast Form)",
                    shortLabel = "BEAST MODE",
                    roleTag = "Feral Galactabeast",
                    description = "Organic emerald-armored Condor Galactabeast unfurling vast bright-yellow wing membranes for high-speed talon dives.",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.12f,
                        attackPct = 0.11f,
                        accuracyPct = 0.06f,
                        defensePct = -0.06f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
        "zord_stratoforce_megazord" to TransformableZordSpec(
            zordId = "zord_stratoforce_megazord",
            defaultFormId = "megazord",
            forms = listOf(
                ZordFormDef(
                    formId = "megazord",
                    displayName = "Stratoforce Megazord",
                    shortLabel = "MEGAZORD",
                    roleTag = "Five-Jet Combined Titan",
                    description = "Combined cobalt-blue Stratoforce Megazord with twin yellow-red chest boomerang wings, silver ear fins, and full 4-move Megazord combat.",
                    accentColor = Color(0xFF1D4ED8),
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.10f,
                        attackPct = 0.11f,
                        defensePct = 0.10f,
                        speedPct = -0.04f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "aircraft",
                    displayName = "Stratoforce Jets (GigaWing 1–5)",
                    shortLabel = "5-JET SQUADRON",
                    roleTag = "Five-Jet Strike Squadron",
                    description = "Separates into all five Stratoforce GigaWing jets (1–5) for supersonic multi-vector missile & laser strafes.",
                    accentColor = CyberCyan,
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.14f,
                        rangedAttackPct = 0.12f,
                        accuracyPct = 0.08f,
                        defensePct = -0.06f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "beast",
                    displayName = "Phoenix Galactabeast",
                    shortLabel = "PHOENIX BEAST",
                    roleTag = "Sapphire Flame Galactabeast",
                    description = "Ancient sapphire-blue Phoenix Galactabeast radiating an orange chest furnace and blazing celestial wings.",
                    accentColor = Color(0xFFF97316),
                    additiveStatMods = AdditiveStatModifiers(
                        specialAttackPct = 0.14f,
                        speedPct = 0.10f,
                        attackPct = 0.08f,
                        rangedDefensePct = -0.05f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
            ),
        ),
        "zord_solaris_titan" to TransformableZordSpec(
            zordId = "zord_solaris_titan",
            defaultFormId = "combat",
            forms = listOf(
                ZordFormDef(
                    formId = "combat",
                    displayName = "Solar Streak Megazord (Combat Mode)",
                    shortLabel = "MEGAZORD MODE",
                    roleTag = "Arcane Solar Titan",
                    description = "Combined navy-gold-crimson Solaris Locomotive Megazord powered by the blazing Sun Crest chest reactor and cowcatcher armor.",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.09f,
                        attackPct = 0.11f,
                        defensePct = 0.10f,
                        speedPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "vehicle",
                    displayName = "Solar Streak Express (Vehicle Mode)",
                    shortLabel = "EXPRESS MODE",
                    roleTag = "Mystic Steam Locomotive",
                    description = "High-velocity dimensional steam locomotive charging along arcane light-rails for superior Speed, Ranged Attack, and Furnace Ramming.",
                    accentColor = Color(0xFF3B82F6),
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.12f,
                        rangedAttackPct = 0.10f,
                        specialAttackPct = 0.08f,
                        defensePct = -0.06f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
            ),
        ),
        "zord_mega_winger" to TransformableZordSpec(
            zordId = "zord_mega_winger",
            defaultFormId = "warrior",
            forms = listOf(
                ZordFormDef(
                    formId = "warrior",
                    displayName = "Mega Winger (Warrior Mode)",
                    shortLabel = "WARRIOR MODE",
                    roleTag = "KO-35 Winged Mech",
                    description = "Zhane's upright silver-cobalt-crimson combat mech wielding the detachable Wing Cannon and high-thrust dorsal stabilizers.",
                    accentColor = Color(0xFF2563EB),
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.07f,
                        attackPct = 0.11f,
                        defensePct = 0.08f,
                        speedPct = -0.04f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "ship",
                    displayName = "Mega Winger (Fighter Mode)",
                    shortLabel = "FIGHTER MODE",
                    roleTag = "Supersonic Space Jet",
                    description = "Sleek delta-wing KO-35 interceptor jet built for blistering orbital Speed, Ranged Attack, and twin wing-blaster strafes.",
                    accentColor = CyberCyan,
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.13f,
                        rangedAttackPct = 0.12f,
                        accuracyPct = 0.07f,
                        defensePct = -0.06f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
            ),
        ),
        "zord_white_tiger_megazord" to TransformableZordSpec(
            zordId = "zord_white_tiger_megazord",
            defaultFormId = "tiger",
            forms = listOf(
                ZordFormDef(
                    formId = "tiger",
                    displayName = "White Tigerzord (Tiger Mode)",
                    shortLabel = "TIGER MODE",
                    roleTag = "White Thunder Beast",
                    description = "Agile pearl-white and gold mechanical tiger prowling with twin shoulder sonic cannons, razor fangs, and a golden sword-tail.",
                    accentColor = Color(0xFFF4F6FA),
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.10f,
                        rangedAttackPct = 0.08f,
                        accuracyPct = 0.06f,
                        defensePct = -0.04f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
                ZordFormDef(
                    formId = "warrior",
                    displayName = "White Tigerzord (Warrior Mode)",
                    shortLabel = "WARRIOR MODE",
                    roleTag = "Samurai Tiger Titan",
                    description = "Upright golden-crested samurai warrior wielding the Tiger Tail Sword and firing crimson-gold fireballs from the roaring chest tiger orb.",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.07f,
                        attackPct = 0.11f,
                        specialAttackPct = 0.09f,
                        defensePct = 0.08f,
                        speedPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = true,
                ),
            ),
        ),
        AuricConquerorRules.TOROZORD_ID to TransformableZordSpec(
            zordId = AuricConquerorRules.TOROZORD_ID,
            defaultFormId = "mega_defender",
            forms = listOf(
                ZordFormDef(
                    formId = "mega_defender",
                    displayName = "Mega Defender",
                    shortLabel = "MEGA DEFENDER",
                    roleTag = "Giant Knight Mode",
                    description = "Magna Defender's towering giant warrior mode (matching Ninjor & Auric Giant Mode), agile in melee and deploying Twin Bull Sword whirlwinds.",
                    accentColor = DragonEmerald,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.05f,
                        attackPct = 0.09f,
                        speedPct = 0.06f,
                        defensePct = 0.06f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "torozord",
                    displayName = "Torozord (Bull Mode)",
                    shortLabel = "BULL MODE",
                    roleTag = "Armored Obsidian Taurus",
                    description = "Standalone quadrupedal golden-horned mechanical bull Zord smashing enemy lines with crimson optical beams and unstoppable horn stampedes.",
                    accentColor = MorphinGold,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.10f,
                        defensePct = 0.12f,
                        rangedDefensePct = 0.10f,
                        speedPct = -0.04f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "mounted",
                    displayName = "Torozord (Mounted Mode)",
                    shortLabel = "MOUNTED MODE",
                    roleTag = "Taurus Cavalry Assault",
                    description = "Mega Defender riding atop Torozord Bull Mode for high-velocity cavalry charges and mounted Twin Bull Sword sweeps.",
                    accentColor = Color(0xFFF59E0B),
                    additiveStatMods = AdditiveStatModifiers(
                        speedPct = 0.11f,
                        attackPct = 0.10f,
                        accuracyPct = 0.08f,
                        defensePct = 0.04f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
                ZordFormDef(
                    formId = "toro_megazord",
                    displayName = "Defender Torozord (Toro Megazord)",
                    shortLabel = "TORO MEGAZORD",
                    roleTag = "Combined Taurus Megazord",
                    description = "Combined Megazord uniting Mega Defender and Torozord with chained silver-gold armor and devastating Knight Axe finishers.",
                    accentColor = RangerCrimson,
                    additiveStatMods = AdditiveStatModifiers(
                        hpPct = 0.12f,
                        attackPct = 0.13f,
                        defensePct = 0.11f,
                        specialAttackPct = 0.10f,
                        speedPct = -0.05f,
                    ),
                    isCombinationCompatibleForm = false,
                ),
            ),
        ),
    )

    const val GALACTABEAST_FORM_ID = "beast"

    val galactabeastZordIds: Set<String> = setOf(
        "zord_condor_galactazord",
        "zord_stratoforce_megazord",
    )

    fun isGalactabeast(zordId: String): Boolean = zordId in galactabeastZordIds

    /**
     * Canonically, all Galactabeast Zords enter every battle in Beast Form and Torozord always
     * enters every battle in Mega Defender Mode before mode-changing in combat.
     */
    fun battleStartFormIdFor(zordId: String, preferredFormId: String?): String? = when {
        zordId == AuricConquerorRules.TOROZORD_ID -> "mega_defender"
        isGalactabeast(zordId) -> GALACTABEAST_FORM_ID
        else -> preferredFormId
    }

    fun isTransformable(zordId: String): Boolean = zordId in specsByZordId || zordId == "zord_astro_megaship"

    fun specFor(zordId: String): TransformableZordSpec? =
        specsByZordId[zordId] ?: if (zordId == "zord_astro_megaship") specsByZordId["zord_astro_megazord"] else null

    fun activeFormFor(zordId: String, owned: OwnedZord?): ZordFormDef? =
        specFor(zordId)?.resolveForm(owned?.selectedFormId)

    fun activeFormFor(zordId: String, formId: String?): ZordFormDef? =
        specFor(zordId)?.resolveForm(formId)

    fun formModifiersFor(zordId: String, formId: String?): AdditiveStatModifiers =
        specFor(zordId)?.resolveForm(formId)?.additiveStatMods ?: AdditiveStatModifiers.ZERO

    fun normalizeFormId(zordId: String, formId: String?): String? {
        if (zordId == SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID && SpecialOpsWeaponCatalog.isBlackTigerFormId(formId)) {
            return if (SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(formId)) "warrior" else "tiger"
        }
        return formId
    }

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
