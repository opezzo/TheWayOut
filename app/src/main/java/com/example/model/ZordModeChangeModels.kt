package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson

/**
 * Defines in-combat Zord Mode Change behavior for Zords with verified alternate forms.
 *
 * Reuses the EXACT meter charging and activation rules established by Ninja Storm Green Ranger's
 * [RangerModeChangeCatalog]:
 * - Meter range: 0..100 ([maxCharge] = 100)
 * - Turn-start gain: [RangerModeChangeCatalog.CHARGE_ON_TURN_START] (15)
 * - Attack / action gain: [RangerModeChangeCatalog.CHARGE_ON_CORE_MOVE] (30) / [RangerModeChangeCatalog.CHARGE_ON_GRID_POWER] (35)
 * - Damage-taken gain: [RangerModeChangeCatalog.CHARGE_ON_DAMAGE_TAKEN] (20)
 * - Activation at 100%: transforms mid-battle without consuming the turn, triggers transformation VFX,
 *   swaps form visuals & stats, grants an instant tactical shield + EN surge, and switches to the target
 *   form's combat moveset!
 */
data class ZordModeChangeSpec(
    val zordId: String,
    val baseFormId: String,
    val baseFormName: String,
    val alternateFormId: String,
    val alternateFormName: String,
    val shortBadgeLabel: String,
    val transformationTitle: String,
    val transformationCallout: String,
    val reverseTransformationTitle: String,
    val reverseTransformationCallout: String,
    val primaryAuraColor: Color,
    val secondaryAuraColor: Color,
    val maxCharge: Int = 100,
    val instantBarrierPctMaxHp: Float = 0.16f,
    val instantEnRestore: Int = 20,
    val allowBidirectionalSwap: Boolean = true,
    val alternateMoves: List<ZordCombatMoveDef>,
    val secondaryAlternateFormId: String? = null,
    val secondaryAlternateFormName: String? = null,
    val secondaryTransformationTitle: String? = null,
    val secondaryTransformationCallout: String? = null,
    val secondaryAlternateMoves: List<ZordCombatMoveDef> = emptyList(),
    val tertiaryAlternateFormId: String? = null,
    val tertiaryAlternateFormName: String? = null,
    val tertiaryTransformationTitle: String? = null,
    val tertiaryTransformationCallout: String? = null,
    val tertiaryAlternateMoves: List<ZordCombatMoveDef> = emptyList(),
    val supportsDualChoiceModeChange: Boolean = false,
) {
    fun allFormIds(): List<String> =
        listOfNotNull(baseFormId, alternateFormId, secondaryAlternateFormId, tertiaryAlternateFormId)

    fun availableTargetFormIds(currentFormId: String): List<String> =
        allFormIds().filterNot { it.equals(currentFormId, ignoreCase = true) }

    fun formNameFor(formId: String): String = when {
        formId.equals(alternateFormId, ignoreCase = true) -> alternateFormName
        secondaryAlternateFormId != null && formId.equals(secondaryAlternateFormId, ignoreCase = true) ->
            secondaryAlternateFormName ?: alternateFormName
        tertiaryAlternateFormId != null && formId.equals(tertiaryAlternateFormId, ignoreCase = true) ->
            tertiaryAlternateFormName ?: alternateFormName
        else -> baseFormName
    }

    fun shortLabelForForm(formId: String): String =
        ZordTransformationCatalog.activeFormFor(zordId, formId)?.shortLabel
            ?: when {
                formId.equals(alternateFormId, ignoreCase = true) -> shortBadgeLabel
                secondaryAlternateFormId != null && formId.equals(secondaryAlternateFormId, ignoreCase = true) ->
                    (secondaryAlternateFormName ?: alternateFormName).uppercase()
                tertiaryAlternateFormId != null && formId.equals(tertiaryAlternateFormId, ignoreCase = true) ->
                    (tertiaryAlternateFormName ?: alternateFormName).uppercase()
                else -> baseFormName.uppercase()
            }

    fun nextFormId(currentFormId: String): String {
        if (zordId == SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID &&
            SpecialOpsWeaponCatalog.isBlackTigerFormId(currentFormId)
        ) {
            return SpecialOpsWeaponCatalog.toggleBlackTigerFormId(currentFormId)
        }
        val forms = allFormIds()
        if (forms.size > 2) {
            val idx = forms.indexOfFirst { it.equals(currentFormId, ignoreCase = true) }
            return if (idx >= 0) forms[(idx + 1) % forms.size] else alternateFormId
        }
        return if (currentFormId.equals(alternateFormId, ignoreCase = true) && allowBidirectionalSwap) {
            baseFormId
        } else {
            alternateFormId
        }
    }

    fun targetFormName(currentFormId: String): String {
        val next = nextFormId(currentFormId)
        if (zordId == SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID &&
            SpecialOpsWeaponCatalog.isBlackTigerFormId(next)
        ) {
            return if (SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(next)) "Warrior Mode" else "Tiger Mode"
        }
        return formNameFor(next)
    }

    fun calloutForTarget(targetFormId: String): Pair<String, String> {
        if (zordId == SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID &&
            SpecialOpsWeaponCatalog.isBlackTigerFormId(targetFormId)
        ) {
            return if (SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(targetFormId)) {
                "BLACK TIGER WARRIOR MODE!" to "Black Tigerzord — Awaken Dark Warrior Mode!"
            } else {
                "BLACK TIGER MODE!" to "Black Tigerzord — Shift to Shadow Beast Mode!"
            }
        }
        return when {
            targetFormId.equals(alternateFormId, ignoreCase = true) ->
                transformationTitle to transformationCallout
            secondaryAlternateFormId != null && targetFormId.equals(secondaryAlternateFormId, ignoreCase = true) ->
                (secondaryTransformationTitle ?: transformationTitle) to (secondaryTransformationCallout ?: transformationCallout)
            tertiaryAlternateFormId != null && targetFormId.equals(tertiaryAlternateFormId, ignoreCase = true) ->
                (tertiaryTransformationTitle ?: transformationTitle) to (tertiaryTransformationCallout ?: transformationCallout)
            else -> reverseTransformationTitle to reverseTransformationCallout
        }
    }
}

/**
 * Authoritative catalog of Zords eligible for in-combat Mode Change.
 *
 * Full Roster Audit Result:
 * - Eligible alternate-form Zords (3 total):
 *   1. `zord_red_dragon_thunder` — Red Dragon Thunder Zord (Dragon Form <-> Warrior/Robot Form)
 *   2. `zord_robo_racer` — Robo Racer (Patrol Cruiser Mode <-> Robo Racer Battle Mode)
 *   3. `zord_samurai_star` — Samurai Star Zord (Samurai Star Chopper <-> Samurai Star Battle Mode)
 * - Audited single-form / distinct-unit Zords (NOT invented alternate forms):
 *   - `zord_dragonzord` & `zord_dragonzord_battle_mode` (distinct individual vs 4-Zord combined Megazord)
 *   - `zord_tor_shuttle`, `zord_dino_megazord`, `zord_thundersaurus`, `zord_delta_squad`,
 *     `zord_solaris_titan`, `zord_shogun_megazord`, `zord_white_falcon`, 5 Turbo Zords,
 *     `zord_turbo_megazord`, `zord_crimson_beetle`, `zord_navy_beetle`, `zord_auric_giant`,
 *     `zord_ninjor_battle_mode`.
 */
object ZordModeChangeCatalog {

    const val MAX_CHARGE: Int = 100
    const val CHARGE_ON_TURN_START: Int = RangerModeChangeCatalog.CHARGE_ON_TURN_START
    const val CHARGE_ON_ACTION: Int = RangerModeChangeCatalog.CHARGE_ON_CORE_MOVE
    const val CHARGE_ON_SIGNATURE: Int = RangerModeChangeCatalog.CHARGE_ON_GRID_POWER
    const val CHARGE_ON_DAMAGE_TAKEN: Int = RangerModeChangeCatalog.CHARGE_ON_DAMAGE_TAKEN

    val specsByZordId: Map<String, ZordModeChangeSpec> = listOf(
        // =====================================================================
        // 1. RED DRAGON THUNDER ZORD: DRAGON FORM <-> WARRIOR / ROBOT FORM
        // =====================================================================
        ZordModeChangeSpec(
            zordId = "zord_red_dragon_thunder",
            baseFormId = "dragon",
            baseFormName = "Dragon Form",
            alternateFormId = "robot",
            alternateFormName = "Warrior Mode",
            shortBadgeLabel = "WARRIOR MODE",
            transformationTitle = "RED DRAGON WARRIOR MODE!",
            transformationCallout = "Red Dragon Thunderzord — Transform to Warrior Mode!",
            reverseTransformationTitle = "RED DRAGON FORM!",
            reverseTransformationCallout = "Red Dragon Thunderzord — Shift to Celestial Dragon Form!",
            primaryAuraColor = RangerCrimson,
            secondaryAuraColor = MorphinGold,
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 24,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = "primary",
                    name = "Thunder Staff Whirlwind",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 22,
                    multiplier = 1.32f,
                    armorPiercePct = 0.14f,
                    description = "Spins the twin-tipped Red Dragon Power Staff in a rapid crimson martial blitz (+22 EN).",
                ),
                ZordCombatMoveDef(
                    actionKey = "secondary",
                    name = "Dragon Chest Qi Burst",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 20,
                    baseEnergyGain = 8,
                    multiplier = 1.72f,
                    shieldPercent = 0.22f,
                    stabilizesComponent = true,
                    description = "Braces behind the golden-staff guard while unleashing Dragon-Crest Qi shockwaves (+22% Shield & Stabilize).",
                ),
                ZordCombatMoveDef(
                    actionKey = "signature",
                    name = "Warrior Mode: Thunder Staff Finisher",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 2.65f,
                    armorPiercePct = 0.28f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Ignites the Red Dragon Power Staff in lightning-crimson fire to shatter giant defenses!",
                ),
            ),
        ),

        // =====================================================================
        // 2. ROBO RACER: PATROL CRUISER MODE <-> ROBO RACER BATTLE MODE
        // =====================================================================
        ZordModeChangeSpec(
            zordId = "zord_robo_racer",
            baseFormId = "cruiser",
            baseFormName = "Patrol Cruiser Mode",
            alternateFormId = "battle",
            alternateFormName = "Battle Mode",
            shortBadgeLabel = "BATTLE MODE",
            transformationTitle = "ROBO RACER BATTLE MODE!",
            transformationCallout = "Intergalactic Siren Protocol — Deploy Battle Mode!",
            reverseTransformationTitle = "PATROL CRUISER MODE!",
            reverseTransformationCallout = "Robo Racer — Shift to High-Speed Patrol Cruiser!",
            primaryAuraColor = CyberCyan,
            secondaryAuraColor = Color(0xFF38BDF8),
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 20,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = "primary",
                    name = "Synergizer Riot Baton Strike",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 22,
                    multiplier = 1.28f,
                    description = "Upright Robo Racer swings its electrified baton with law-enforcement precision (+22 EN).",
                ),
                ZordCombatMoveDef(
                    actionKey = "secondary",
                    name = "Intergalactic Riot Shield Lock",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 18,
                    baseEnergyGain = 8,
                    multiplier = 1.62f,
                    shieldPercent = 0.24f,
                    stabilizesComponent = true,
                    description = "Raises the Synergizer Riot Shield to counter giant blows and stabilize systems (+24% Shield).",
                ),
                ZordCombatMoveDef(
                    actionKey = "signature",
                    name = "Robo Blaster Justice Verdict",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.RANGED,
                    energyCost = 42,
                    baseEnergyGain = 0,
                    multiplier = 2.58f,
                    armorPiercePct = 0.24f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Unleashes a full-power Battle Mode Robo Blaster containment salvo that shatters Guard.",
                ),
            ),
        ),

        // =====================================================================
        // 3. SAMURAI STAR ZORD: CHOPPER MODE <-> SAMURAI STAR BATTLE MODE
        // =====================================================================
        ZordModeChangeSpec(
            zordId = "zord_samurai_star",
            baseFormId = "chopper",
            baseFormName = "Samurai Star Chopper",
            alternateFormId = "battle",
            alternateFormName = "Battle Mode",
            shortBadgeLabel = "BATTLE MODE",
            transformationTitle = "SAMURAI STAR MEGAZORD!",
            transformationCallout = "Samurai Star Chopper — Transform to Battle Mode!",
            reverseTransformationTitle = "SAMURAI STAR CHOPPER!",
            reverseTransformationCallout = "Samurai Star — Shift to Aerial Chopper Mode!",
            primaryAuraColor = DragonEmerald,
            secondaryAuraColor = MorphinGold,
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 22,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = "primary",
                    name = "Shuriken Rotor Cleave",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 22,
                    multiplier = 1.32f,
                    armorPiercePct = 0.14f,
                    description = "Slashes with the forearm-mounted crimson ninja-star rotor shield (+22 EN).",
                ),
                ZordCombatMoveDef(
                    actionKey = "secondary",
                    name = "Crimson Star Guard Counter",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 18,
                    baseEnergyGain = 8,
                    multiplier = 1.66f,
                    shieldPercent = 0.22f,
                    stabilizesComponent = true,
                    description = "Spins the torso shuriken deflector to absorb blows and stabilize systems (+22% Shield).",
                ),
                ZordCombatMoveDef(
                    actionKey = "signature",
                    name = "Emerald Cyclone Shuriken Slash",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 2.62f,
                    armorPiercePct = 0.26f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Channels emerald samurai lightning through the giant spinning shuriken chest blade for a finishing cleave!",
                ),
            ),
        ),
        ZordModeChangeSpec(
            zordId = "zord_tor_shuttle",
            baseFormId = "carrier",
            baseFormName = "Shuttle Carrier Mode",
            alternateFormId = "battle",
            alternateFormName = "Tor Battle Mode",
            shortBadgeLabel = "BATTLE MODE",
            transformationTitle = "TOR WARRIOR BATTLE MODE!",
            transformationCallout = "Tor the Shuttlezord — Transform to Colossal Battle Mode!",
            reverseTransformationTitle = "TOR SHUTTLE CARRIER MODE!",
            reverseTransformationCallout = "Tor the Shuttlezord — Shift to Armored Carrier Mode!",
            primaryAuraColor = DragonEmerald,
            secondaryAuraColor = MorphinGold,
            instantBarrierPctMaxHp = 0.20f,
            instantEnRestore = 25,
            alternateMoves = ZordCombatReworkCatalog.profileFor("zord_tor_shuttle", "battle").moves,
        ),
        ZordModeChangeSpec(
            zordId = "zord_artillatron",
            baseFormId = "carrier",
            baseFormName = "Artillatron Carrier Mode",
            alternateFormId = "warrior",
            alternateFormName = "Artillatron Warrior Mode",
            shortBadgeLabel = "WARRIOR MODE",
            transformationTitle = "ARTILLATRON WARRIOR MODE!",
            transformationCallout = "Artillatron — Elevate Chassis into Warrior Mode!",
            reverseTransformationTitle = "ARTILLATRON CARRIER MODE!",
            reverseTransformationCallout = "Artillatron — Shift to Heavy Convoy Carrier Mode!",
            primaryAuraColor = Color(0xFFEAB308),
            secondaryAuraColor = RangerCrimson,
            instantBarrierPctMaxHp = 0.16f,
            instantEnRestore = 20,
            allowBidirectionalSwap = true,
            alternateMoves = ZordCombatReworkCatalog.profileFor("zord_artillatron", "warrior").moves,
        ),
        ZordModeChangeSpec(
            zordId = "zord_pyramidas",
            baseFormId = "carrier",
            baseFormName = "Pyramidas Pyramid Mode",
            alternateFormId = "warrior",
            alternateFormName = "Pyramidas Warrior Mode",
            shortBadgeLabel = "WARRIOR MODE",
            transformationTitle = "PYRAMIDAS WARRIOR MODE!",
            transformationCallout = "Pyramidas — Rise into Golden Pyramid Warrior Mode!",
            reverseTransformationTitle = "PYRAMIDAS CARRIER MODE!",
            reverseTransformationCallout = "Pyramidas — Shift to Ancient Pyramid Carrier Mode!",
            primaryAuraColor = MorphinGold,
            secondaryAuraColor = CyberCyan,
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 22,
            allowBidirectionalSwap = true,
            alternateMoves = ZordCombatReworkCatalog.profileFor("zord_pyramidas", "warrior").moves,
        ),
        ZordModeChangeSpec(
            zordId = "zord_max_solarzord",
            baseFormId = "vehicle",
            baseFormName = "Space Shuttle Mode",
            alternateFormId = "warrior",
            alternateFormName = "Max Solarzord Warrior Mode",
            shortBadgeLabel = "WARRIOR MODE",
            transformationTitle = "MAX SOLARZORD — WARRIOR MODE!",
            transformationCallout = "Max Solarzord — Deploy Solar Panels & Transform to Warrior Mode!",
            reverseTransformationTitle = "MAX SOLARZORD — SHUTTLE MODE!",
            reverseTransformationCallout = "Max Solarzord — Retract Arrays & Engage Space Shuttle Mode!",
            primaryAuraColor = MorphinGold,
            secondaryAuraColor = CyberCyan,
            instantBarrierPctMaxHp = 0.20f,
            instantEnRestore = 25,
            allowBidirectionalSwap = true,
            alternateMoves = ZordCombatReworkCatalog.profileFor("zord_max_solarzord", "warrior").moves,
        ),
        ZordModeChangeSpec(
            zordId = "zord_astro_megazord",
            baseFormId = "megazord",
            baseFormName = "Astro Megazord",
            alternateFormId = "megaship",
            alternateFormName = "Astro Megaship",
            shortBadgeLabel = "MEGASHIP MODE",
            transformationTitle = "ASTRO MEGASHIP — ENGAGE!",
            transformationCallout = "Astro Megazord — Disengage to Hyper-Warp Megaship!",
            reverseTransformationTitle = "ASTRO MEGAZORD — TRANSFORM!",
            reverseTransformationCallout = "Astro Megaship — Dock Shuttle & Form Astro Megazord!",
            primaryAuraColor = CyberCyan,
            secondaryAuraColor = RangerCrimson,
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 22,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = "primary",
                    name = "Twin Laser Turret Salvo",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.RANGED,
                    energyCost = 0,
                    baseEnergyGain = 22,
                    multiplier = 1.30f,
                    armorPiercePct = 0.12f,
                    description = "Sweeping dorsal twin-turret laser barrage during a high-speed flyby (+22 EN).",
                ),
                ZordCombatMoveDef(
                    actionKey = "secondary",
                    name = "Deflector Hull Overcharge",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 18,
                    baseEnergyGain = 8,
                    multiplier = 1.64f,
                    shieldPercent = 0.24f,
                    stabilizesComponent = true,
                    description = "Reinforces the Astro Megaship's energy shields while firing broadside pulse blasts (+24% Shield).",
                ),
                ZordCombatMoveDef(
                    actionKey = "signature",
                    name = "Megaship Ion Cannon Overdrive",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.RANGED,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 2.66f,
                    armorPiercePct = 0.26f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Concentrates the entire hyper-warp reactor into the bow Ion Cannon to vaporize giant defenses!",
                ),
            ),
        ),
        ZordModeChangeSpec(
            zordId = "zord_condor_galactazord",
            baseFormId = "zord",
            baseFormName = "Condor Galactazord",
            alternateFormId = "beast",
            alternateFormName = "Condor Galactabeast",
            shortBadgeLabel = "BEAST FORM",
            transformationTitle = "CONDOR GALACTABEAST — UNLEASH!",
            transformationCallout = "Condor Zord — Revert to Feral Galactabeast Form!",
            reverseTransformationTitle = "CONDOR GALACTAZORD — ARMOR UP!",
            reverseTransformationCallout = "Condor Galactabeast — Transform into Metallic Zord Form!",
            primaryAuraColor = MorphinGold,
            secondaryAuraColor = DragonEmerald,
            instantBarrierPctMaxHp = 0.16f,
            instantEnRestore = 22,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = "primary",
                    name = "Golden Wing Swoop",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 22,
                    multiplier = 1.32f,
                    armorPiercePct = 0.14f,
                    description = "Sweeps downward with golden wing membranes and armored talons (+22 EN).",
                ),
                ZordCombatMoveDef(
                    actionKey = "secondary",
                    name = "Galactic Condor Talon Shred",
                    role = ZordMoveSlotRole.SPECIAL,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 20,
                    baseEnergyGain = 0,
                    multiplier = 1.72f,
                    breaksGuard = true,
                    armorPiercePct = 0.20f,
                    description = "Tears through giant Kaiju armor with crimson-eyed ferocity.",
                ),
                ZordCombatMoveDef(
                    actionKey = "signature",
                    name = "Emerald Sky Tempest",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 40,
                    baseEnergyGain = 0,
                    multiplier = 2.48f,
                    inflictsBurn = true,
                    breaksGuard = true,
                    description = "Furls and snaps bright golden wings to unleash an emerald hurricane!",
                ),
            ),
        ),
        ZordModeChangeSpec(
            zordId = "zord_stratoforce_megazord",
            baseFormId = "megazord",
            baseFormName = "Stratoforce Megazord",
            alternateFormId = "aircraft",
            alternateFormName = "GigaWing 1–5 Jets",
            shortBadgeLabel = "5-JET / BEAST",
            transformationTitle = "STRATOFORCE GIGAWING — SEPARATE!",
            transformationCallout = "Stratoforce Megazord — Split into All Five GigaWing Jets!",
            reverseTransformationTitle = "STRATOFORCE MEGAZORD — DOCK!",
            reverseTransformationCallout = "Phoenix Galactabeast — Unite into Stratoforce Megazord!",
            primaryAuraColor = CyberCyan,
            secondaryAuraColor = Color(0xFFFACC15),
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 24,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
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
                ZordCombatMoveDef(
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
                ZordCombatMoveDef(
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
            ),
            secondaryAlternateFormId = "beast",
            secondaryAlternateFormName = "Phoenix Galactabeast",
            secondaryTransformationTitle = "PHOENIX GALACTABEAST — AWAKEN!",
            secondaryTransformationCallout = "Manifest the Sapphire-Flame Phoenix Galactabeast!",
            secondaryAlternateMoves = listOf(
                ZordCombatMoveDef(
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
                ZordCombatMoveDef(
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
                ZordCombatMoveDef(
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
            ),
        ),
        ZordModeChangeSpec(
            zordId = "zord_solaris_titan",
            baseFormId = "combat",
            baseFormName = "Solar Streak Megazord",
            alternateFormId = "vehicle",
            alternateFormName = "Solar Streak Express",
            shortBadgeLabel = "EXPRESS MODE",
            transformationTitle = "SOLAR STREAK EXPRESS — FULL STEAM!",
            transformationCallout = "Solar Streak Megazord — Shift to Dimensional Steam Locomotive!",
            reverseTransformationTitle = "SOLAR STREAK MEGAZORD — COMBINE!",
            reverseTransformationCallout = "Solar Streak Express — Assemble Solar Streak Megazord!",
            primaryAuraColor = MorphinGold,
            secondaryAuraColor = Color(0xFF2563EB),
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 24,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = "primary",
                    name = "Arcane Rail Cowcatcher Ram",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 24,
                    multiplier = 1.32f,
                    armorPiercePct = 0.14f,
                    description = "Surges forward on glowing mystic rails, slamming foes with the golden cowcatcher (+24 EN).",
                ),
                ZordCombatMoveDef(
                    actionKey = "secondary",
                    name = "Locomotive Steam Boiler Salvo",
                    role = ZordMoveSlotRole.SPECIAL,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.RANGED,
                    energyCost = 20,
                    baseEnergyGain = 0,
                    multiplier = 1.76f,
                    inflictsBurn = true,
                    breaksGuard = true,
                    description = "Vents superheated golden-crimson boiler pressure in a scorching line blast (Burn).",
                ),
                ZordCombatMoveDef(
                    actionKey = "signature",
                    name = "Solar Streak Furnace Express!",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 2.68f,
                    armorPiercePct = 0.26f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Accelerates to dimensional overdrive and rams through giant defenses in a sunburst blaze!",
                ),
            ),
        ),
        ZordModeChangeSpec(
            zordId = "zord_mega_winger",
            baseFormId = "warrior",
            baseFormName = "Mega Winger Warrior",
            alternateFormId = "ship",
            alternateFormName = "Mega Winger Fighter",
            shortBadgeLabel = "FIGHTER MODE",
            transformationTitle = "MEGA WINGER — FIGHTER MODE!",
            transformationCallout = "Mega Winger — Engage Supersonic KO-35 Starfighter!",
            reverseTransformationTitle = "MEGA WINGER — WARRIOR MODE!",
            reverseTransformationCallout = "Mega Winger Fighter — Transform to Combat Warrior Mode!",
            primaryAuraColor = CyberCyan,
            secondaryAuraColor = RangerCrimson,
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 24,
            allowBidirectionalSwap = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = "primary",
                    name = "Delta-Wing Nose Laser Strafe",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.RANGED,
                    energyCost = 0,
                    baseEnergyGain = 24,
                    multiplier = 1.34f,
                    armorPiercePct = 0.14f,
                    description = "Supersonic flyby firing twin silver-cobalt nose lasers across giant targets (+24 EN).",
                ),
                ZordCombatMoveDef(
                    actionKey = "secondary",
                    name = "KO-35 Afterburner Evasive Sweep",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.RANGED,
                    energyCost = 18,
                    baseEnergyGain = 8,
                    multiplier = 1.66f,
                    shieldPercent = 0.24f,
                    stabilizesComponent = true,
                    description = "Banks at Mach speed with deflector shields maxed while firing dorsal wing cannons (+24% Shield).",
                ),
                ZordCombatMoveDef(
                    actionKey = "signature",
                    name = "Mega Winger Hyper-Jet Cannon!",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 2.70f,
                    armorPiercePct = 0.26f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Locks all wing blasters onto the target for a blinding silver-blue orbital beam strike!",
                ),
            ),
        ),

        // =====================================================================
        // 11. WHITE TIGERZORD: TIGER MODE <-> WARRIOR MODE
        // =====================================================================
        ZordModeChangeSpec(
            zordId = "zord_white_tiger_megazord",
            baseFormId = "tiger",
            baseFormName = "Tiger Mode",
            alternateFormId = "warrior",
            alternateFormName = "Warrior Mode",
            shortBadgeLabel = "WARRIOR MODE",
            transformationTitle = "WHITE TIGER WARRIOR MODE!",
            transformationCallout = "White Tigerzord — Transform to Warrior Mode!",
            reverseTransformationTitle = "WHITE TIGER MODE!",
            reverseTransformationCallout = "White Tigerzord — Shift to Thunder Tiger Mode!",
            primaryAuraColor = Color(0xFFF8FAFC),
            secondaryAuraColor = MorphinGold,
            instantBarrierPctMaxHp = 0.18f,
            instantEnRestore = 24,
            allowBidirectionalSwap = true,
            alternateMoves = emptyList(), // Routed via ZordCombatReworkCatalog.profileFor(zordId, activeFormId)
        ),

        // =====================================================================
        // 12. TOROZORD: 4-WAY MODE CHANGE
        //     MEGA DEFENDER <-> TOROZORD BULL <-> MOUNTED MODE <-> TORO MEGAZORD
        // =====================================================================
        ZordModeChangeSpec(
            zordId = AuricConquerorRules.TOROZORD_ID,
            baseFormId = "mega_defender",
            baseFormName = "Mega Defender",
            alternateFormId = "torozord",
            alternateFormName = "Torozord Bull",
            shortBadgeLabel = "BULL MODE",
            transformationTitle = "TOROZORD — BULL MODE!",
            transformationCallout = "Torozord charges onto the battlefield in Armored Bull Mode!",
            reverseTransformationTitle = "MEGA DEFENDER — GIANT MODE!",
            reverseTransformationCallout = "Magna Defender towers into Giant Mega Defender Mode!",
            primaryAuraColor = MorphinGold,
            secondaryAuraColor = DragonEmerald,
            instantBarrierPctMaxHp = 0.20f,
            instantEnRestore = 24,
            allowBidirectionalSwap = true,
            supportsDualChoiceModeChange = true,
            alternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.PHYSICAL_ATTACK.actionKey,
                    name = "Taurus Iron Horn Stampede",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 24,
                    multiplier = 1.34f,
                    breaksGuard = true,
                    description = "Unarmed obsidian bull charge slamming golden horns straight through enemy armor (+24 EN).",
                    megazordCategory = MegazordActionCategory.PHYSICAL_ATTACK,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.SPECIAL_ATTACK.actionKey,
                    name = "Taurus Crimson Eye Beam",
                    role = ZordMoveSlotRole.SPECIAL,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.RANGED,
                    energyCost = 20,
                    baseEnergyGain = 8,
                    multiplier = 2.24f,
                    inflictsBurn = true,
                    breaksGuard = true,
                    armorPiercePct = 0.16f,
                    description = "Fires a searing twin crimson laser beam from Torozord's bull optics to scorch giant foes.",
                    megazordCategory = MegazordActionCategory.SPECIAL_ATTACK,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.DEFENSE.actionKey,
                    name = "Taurus Bastion Plating",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 16,
                    baseEnergyGain = 14,
                    multiplier = 0.85f,
                    shieldPercent = 0.28f,
                    stabilizesComponent = true,
                    description = "Braces massive gilded bull shoulders into fortress stance (+28% Shield & Stabilize Components).",
                    megazordCategory = MegazordActionCategory.DEFENSE,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.FINISHER.actionKey,
                    name = "Obsidian Taurus Ram Overdrive!",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 3.58f,
                    armorPiercePct = 0.26f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Ignites Torozord's golden horns in blazing crimson energy for a full-momentum bull gore finisher!",
                    megazordCategory = MegazordActionCategory.FINISHER,
                ),
            ),
            secondaryAlternateFormId = "mounted",
            secondaryAlternateFormName = "Mounted Mode",
            secondaryTransformationTitle = "TOROZORD — MOUNTED CHARGE!",
            secondaryTransformationCallout = "Mega Defender leaps astride Torozord for Mounted Cavalry Assault!",
            secondaryAlternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.PHYSICAL_ATTACK.actionKey,
                    name = "Taurus Cavalry Trample",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 24,
                    multiplier = 1.35f,
                    armorPiercePct = 0.12f,
                    description = "High-speed mounted charge trampling enemy defenses as Mega Defender commands the saddle (+24 EN).",
                    megazordCategory = MegazordActionCategory.PHYSICAL_ATTACK,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.SPECIAL_ATTACK.actionKey,
                    name = "Mounted Twin Bull Cavalry Sweep",
                    role = ZordMoveSlotRole.SPECIAL,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 20,
                    baseEnergyGain = 8,
                    multiplier = 2.30f,
                    breaksGuard = true,
                    armorPiercePct = 0.18f,
                    description = "Mega Defender spins the double-ended Twin Bull Sword from astride Torozord at full gallop.",
                    megazordCategory = MegazordActionCategory.SPECIAL_ATTACK,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.DEFENSE.actionKey,
                    name = "Golden Saddle Brace",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 16,
                    baseEnergyGain = 14,
                    multiplier = 0.88f,
                    shieldPercent = 0.25f,
                    stabilizesComponent = true,
                    description = "Synchronizes rider and bull plating to deflect counter-strikes (+25% Shield & Stabilize).",
                    megazordCategory = MegazordActionCategory.DEFENSE,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.FINISHER.actionKey,
                    name = "Twin Bull Cavalry Lancer!",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 3.66f,
                    armorPiercePct = 0.28f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Charges at blinding speed with Twin Bull Sword leveled into a golden cavalry lance finisher!",
                    megazordCategory = MegazordActionCategory.FINISHER,
                ),
            ),
            tertiaryAlternateFormId = "toro_megazord",
            tertiaryAlternateFormName = "Toro Megazord",
            tertiaryTransformationTitle = "DEFENDER TOROZORD — COMBINE!",
            tertiaryTransformationCallout = "Mega Defender & Torozord combine into Defender Torozord Megazord!",
            tertiaryAlternateMoves = listOf(
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.PHYSICAL_ATTACK.actionKey,
                    name = "Defender Torozord Titan Slam",
                    role = ZordMoveSlotRole.STANDARD,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 0,
                    baseEnergyGain = 24,
                    multiplier = 1.38f,
                    breaksGuard = true,
                    description = "Crushing combined-Megazord gauntlet strike backed by horned bull momentum (+24 EN).",
                    megazordCategory = MegazordActionCategory.PHYSICAL_ATTACK,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.SPECIAL_ATTACK.actionKey,
                    name = "Twin Bull Sword Horizon Spin",
                    role = ZordMoveSlotRole.SPECIAL,
                    classification = ZordMoveClassification.QUICK,
                    damageCategory = DamageCategory.SPECIAL_GRID,
                    energyCost = 20,
                    baseEnergyGain = 8,
                    multiplier = 2.34f,
                    inflictsBurn = true,
                    breaksGuard = true,
                    armorPiercePct = 0.18f,
                    description = "Deploys the double-ended Twin Bull Sword in a blazing emerald-gold whirlwind cleave.",
                    megazordCategory = MegazordActionCategory.SPECIAL_ATTACK,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.DEFENSE.actionKey,
                    name = "Chained Obsidian Fortress",
                    role = ZordMoveSlotRole.DEFENSE,
                    classification = ZordMoveClassification.GUARD,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 16,
                    baseEnergyGain = 14,
                    multiplier = 0.90f,
                    shieldPercent = 0.26f,
                    stabilizesComponent = true,
                    description = "Reinforces Defender Torozord's silver chest chains & teal hex pauldrons (+26% Shield & Stabilize).",
                    megazordCategory = MegazordActionCategory.DEFENSE,
                ),
                ZordCombatMoveDef(
                    actionKey = MegazordActionCategory.FINISHER.actionKey,
                    name = "Knight Axe: Sovereign Crag Breaker!",
                    role = ZordMoveSlotRole.SIGNATURE,
                    classification = ZordMoveClassification.HEAVY,
                    damageCategory = DamageCategory.MELEE,
                    energyCost = 44,
                    baseEnergyGain = 0,
                    multiplier = 3.74f,
                    armorPiercePct = 0.30f,
                    breaksGuard = true,
                    inflictsBurn = true,
                    description = "Summons Defender Torozord's colossal golden Knight Axe at full charge for an earth-shattering finisher!",
                    megazordCategory = MegazordActionCategory.FINISHER,
                ),
            ),
        ),
    ).associateBy { it.zordId }

    val auditedSingleFormZordIds: Set<String> = setOf(
        "zord_dino_megazord",
        "zord_dragonzord",
        "zord_dragonzord_battle_mode",
        "zord_thundersaurus",
        "zord_delta_squad",
        "zord_shogun_megazord",
        "zord_white_falcon",
        "zord_turbo_red_lightning",
        "zord_turbo_mountain_blaster",
        "zord_turbo_desert_thunder",
        "zord_turbo_dune_star",
        "zord_turbo_wind_chaser",
        "zord_turbo_megazord",
        "zord_crimson_beetle",
        "zord_navy_beetle",
        "zord_auric_giant",
        "zord_ninjor_battle_mode",
    )

    val allSpecs: List<ZordModeChangeSpec>
        get() = specsByZordId.values.toList()

    fun specFor(zordId: String): ZordModeChangeSpec? =
        specsByZordId[zordId] ?: if (zordId == "zord_astro_megaship") specsByZordId["zord_astro_megazord"] else null

    fun hasModeChange(zordId: String): Boolean =
        specsByZordId.containsKey(zordId) || zordId == "zord_astro_megaship"

    /**
     * Resolves the active move list for a Zord in combat, honoring its active form.
     */
    fun movesForActiveForm(zordId: String, activeFormId: String?): List<ZordCombatMoveDef>? {
        if (zordId == SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID) {
            return ZordCombatReworkCatalog.profileFor(zordId, activeFormId).moves
        }
        val spec = specFor(zordId) ?: return null
        return when {
            activeFormId.equals(spec.alternateFormId, ignoreCase = true) && spec.alternateMoves.isNotEmpty() -> spec.alternateMoves
            spec.secondaryAlternateFormId != null &&
                activeFormId.equals(spec.secondaryAlternateFormId, ignoreCase = true) &&
                spec.secondaryAlternateMoves.isNotEmpty() -> spec.secondaryAlternateMoves
            spec.tertiaryAlternateFormId != null &&
                activeFormId.equals(spec.tertiaryAlternateFormId, ignoreCase = true) &&
                spec.tertiaryAlternateMoves.isNotEmpty() -> spec.tertiaryAlternateMoves
            else -> null // Base form uses ZordCombatReworkCatalog.profileFor(zordId, activeFormId).moves
        }
    }
}
