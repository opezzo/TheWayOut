package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Functional combat & display modes shared by every Carrier Zord.
 * Mode changes never create separate progression tracks or alter saved base stats.
 */
enum class CarrierZordMode(val formId: String, val label: String) {
    CARRIER("carrier", "Carrier Mode"),
    WARRIOR("warrior", "Warrior Mode"),
    MAX_CARRIER("max_carrier", "Max Carrier Mode"),
}

/**
 * Canonical compatible slot inside a Carrier Zord's bay/chassis.
 * Arbitrary incompatible Zords are strictly disallowed.
 */
data class CarrierSlotDef(
    val slotId: String,
    val label: String,
    val positionHint: String,
    val allowedZordIds: Set<String>,
) {
    fun accepts(zordId: String): Boolean = zordId in allowedZordIds
}

/**
 * Predefined temporary battle bonus package for a valid Carrier formation (incomplete or complete).
 * Never dynamically sums carried Zord stats and never permanently modifies saved base stats.
 */
data class CarrierFormationBonusDef(
    val tierId: String,
    val title: String,
    val minAssignedCount: Int,
    val maxAssignedCount: Int,
    val isCompleteFormation: Boolean,
    val hpBonusPct: Float,
    val atkBonusPct: Float,
    val defBonusPct: Float,
    val spdBonus: Int,
    val damageReductionPct: Float,
    val description: String,
) {
    val summaryText: String
        get() = buildList {
            if (hpBonusPct > 0f) add("+${(hpBonusPct * 100).toInt()}% HP")
            if (atkBonusPct > 0f) add("+${(atkBonusPct * 100).toInt()}% ATK")
            if (defBonusPct > 0f) add("+${(defBonusPct * 100).toInt()}% DEF")
            if (spdBonus > 0) add("+$spdBonus SPD")
            if (damageReductionPct > 0f) add("+${(damageReductionPct * 100).toInt()}% Guard DR")
        }.joinToString(" • ")
}

/**
 * Dedicated Carrier-Assisted Ultimate available ONLY while a Carrier has its approved Zord deployed.
 * Added alongside (never replacing) both the Carrier's own ultimate and the deployed Zord's own ultimate.
 */
data class CarrierAssistedUltimateDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val energyCost: Int = 80,
    val multiplier: Float = 4.15f,
    val armorPiercePct: Float = 0.34f,
    val breaksGuard: Boolean = true,
    val inflictsBurn: Boolean = true,
    val isAoe: Boolean = true,
    val primaryColor: Color,
    val secondaryColor: Color,
    val description: String,
)

/**
 * Authoritative definition for a playable Carrier Zord.
 */
data class CarrierZordSpec(
    val carrierZordId: String,
    val displayName: String,
    val season: RangerSeason,
    val warriorFormId: String,
    val carrierFormId: String,
    val maxCarrierFormId: String = CarrierZordMode.MAX_CARRIER.formId,
    val slots: List<CarrierSlotDef>,
    val formationBonuses: List<CarrierFormationBonusDef>,
    val deployableZordId: String,
    val deployableDisplayName: String,
    val deploymentRequirementText: String,
    val carrierAssistedUltimate: CarrierAssistedUltimateDef,
    val accentColor: Color,
    val secondaryColor: Color,
    val meterChargePerCarrierAction: Int = 34,
    val meterChargePerCarrierSignature: Int = 50,
    val maxCarrierMeter: Int = 100,
) {
    val requiredCountForDeployment: Int get() = slots.size

    fun evaluateBonus(assignedCount: Int): CarrierFormationBonusDef? {
        if (assignedCount <= 0) return null
        return formationBonuses.lastOrNull { assignedCount in it.minAssignedCount..it.maxAssignedCount }
    }

    fun isSlotCompatible(slotId: String, zordId: String): Boolean =
        slots.firstOrNull { it.slotId == slotId }?.accepts(zordId) == true

    fun canDeployWith(config: SavedCarrierConfiguration?): Boolean {
        if (config == null || config.carrierZordId != carrierZordId) return false
        return slots.all { slot ->
            val assigned = config.slotAssignments[slot.slotId]
            !assigned.isNullOrBlank() && slot.accepts(assigned)
        }
    }
}

/**
 * Universal persisted Carrier configuration shared across all 3 Team Formations.
 * Persists when unequipped or switching formations; does NOT globally reserve component Zords.
 */
@Serializable
data class SavedCarrierConfiguration(
    val carrierZordId: String = "",
    val slotAssignments: Map<String, String> = emptyMap(),
) {
    val assignedZordIds: List<String>
        get() = slotAssignments.values.filter { it.isNotBlank() }.distinct()

    val isConfigured: Boolean
        get() = assignedZordIds.isNotEmpty()
}

data class CarrierConflictEntry(
    val affectedTeamName: String,
    val affectedSlotIndex: Int?,
    val conflictingZordId: String,
    val conflictingZordName: String,
    val carrierZordId: String,
    val carrierName: String,
    val message: String,
)

data class CarrierValidationResult(
    val isValid: Boolean,
    val conflicts: List<CarrierConflictEntry> = emptyList(),
) {
    val primaryMessage: String
        get() = conflicts.firstOrNull()?.message ?: ""
}

/**
 * Metadata for future-held Zeo Zord sprites stored strictly for future expansion and
 * Pyramidas mounted sprite references — NEVER exposed in playable catalogs, rosters, or encounters.
 */
object FutureHeldZordAssets {
    val heldFutureZordIds: Set<String> = setOf(
        "zord_zeo_1_moai_future",
        "zord_zeo_2_dogu_future",
        "zord_zeo_3_sphinx_future",
        "zord_zeo_4_taurus_future",
        "zord_zeo_5_phoenix_future",
        "zord_zeo_megazord_future",
    )

    /** Red Battlezord is strictly excluded from all current Pyramidas configurations & formations. */
    val strictlyExcludedZordIds: Set<String> = setOf(
        "zord_red_battlezord",
        "red_battlezord",
    )

    fun isPlayableAllowed(zordId: String): Boolean =
        zordId !in heldFutureZordIds && zordId !in strictlyExcludedZordIds
}

/**
 * Resolves true underlying Zord/combination ancestry (not display names) so conflict validation
 * understands every combined Megazord's constituent Zords cleanly.
 */
object ZordAncestryResolver {

    private val staticMegazordConstituents: Map<String, Set<String>> = mapOf(
        "zord_turbo_megazord" to setOf(
            "zord_turbo_red_lightning",
            "zord_turbo_mountain_blaster",
            "zord_turbo_desert_thunder",
            "zord_turbo_dune_star",
            "zord_turbo_wind_chaser",
        ),
        "zord_super_zeo_megazord" to setOf(
            "zord_super_zeo_1",
            "zord_super_zeo_2",
            "zord_super_zeo_3",
            "zord_super_zeo_4",
            "zord_super_zeo_5",
        ),
        "combo_super_zeo_megazord" to setOf(
            "zord_super_zeo_1",
            "zord_super_zeo_2",
            "zord_super_zeo_3",
            "zord_super_zeo_4",
            "zord_super_zeo_5",
        ),
    )

    /**
     * Returns the canonical canonical identity + all constituent base Zord IDs represented by [zordId].
     * Also normalizes alias IDs (e.g. `combo_super_zeo_megazord` <-> `zord_super_zeo_megazord`).
     */
    fun canonicalIdentity(zordId: String): String = when (zordId) {
        "combo_super_zeo_megazord" -> "zord_super_zeo_megazord"
        else -> zordId
    }

    fun constituentZordIds(zordId: String): Set<String> {
        val canonical = canonicalIdentity(zordId)
        val result = mutableSetOf(canonical)
        staticMegazordConstituents[zordId]?.let { result.addAll(it) }
        staticMegazordConstituents[canonical]?.let { result.addAll(it) }
        ZordCombinationCatalog.getCombination(zordId)?.requiredZordIds?.forEach { req ->
            result.add(canonicalIdentity(req))
            staticMegazordConstituents[req]?.let { result.addAll(it) }
        }
        ZordCombinationCatalog.allCombinations
            .firstOrNull { canonicalIdentity(it.id) == canonical }
            ?.requiredZordIds
            ?.forEach { req -> result.add(canonicalIdentity(req)) }
        return result
    }

    fun sharesAncestry(zordIdA: String, zordIdB: String): Boolean {
        val setA = constituentZordIds(zordIdA)
        val setB = constituentZordIds(zordIdB)
        return setA.any { it in setB }
    }

    fun displayNameFor(zordId: String): String =
        GameCatalog.getZord(zordId)?.name
            ?: ZordCombinationCatalog.getCombination(zordId)?.name
            ?: zordId
}

/**
 * Authoritative Carrier Zord Catalog defining the 3 playable Carrier Zords:
 * 1. Artillatron (`zord_artillatron`) — Turbo Carrier
 * 2. Tor the Shuttle Zord (`zord_tor_shuttle`) — MMPR Carrier
 * 3. Pyramidas (`zord_pyramidas`) — Zeo Carrier (Exclusive Challenge Mode King Mondo acquisition)
 */
object CarrierZordCatalog {

    const val ARTILLATRON_ID = "zord_artillatron"
    const val TOR_ID = "zord_tor_shuttle"
    const val PYRAMIDAS_ID = "zord_pyramidas"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val allSpecs: List<CarrierZordSpec> = listOf(
        // =====================================================================
        // 1. ARTILLATRON (POWER RANGERS TURBO CARRIER ZORD)
        // =====================================================================
        CarrierZordSpec(
            carrierZordId = ARTILLATRON_ID,
            displayName = "Artillatron",
            season = RangerSeason.TURBO,
            warriorFormId = "warrior",
            carrierFormId = "carrier",
            slots = listOf(
                CarrierSlotDef(
                    slotId = "bay_1",
                    label = "Bay 1 (Command Deck)",
                    positionHint = "Upper Cab Launch Bay",
                    allowedZordIds = setOf("zord_turbo_red_lightning"),
                ),
                CarrierSlotDef(
                    slotId = "bay_2",
                    label = "Bay 2 (Lower Left)",
                    positionHint = "Garage Door #2",
                    allowedZordIds = setOf("zord_turbo_mountain_blaster"),
                ),
                CarrierSlotDef(
                    slotId = "bay_3",
                    label = "Bay 3 (Upper Right)",
                    positionHint = "Garage Door #3",
                    allowedZordIds = setOf("zord_turbo_desert_thunder"),
                ),
                CarrierSlotDef(
                    slotId = "bay_4",
                    label = "Bay 4 (Lower Right)",
                    positionHint = "Garage Door #4",
                    allowedZordIds = setOf("zord_turbo_dune_star"),
                ),
                CarrierSlotDef(
                    slotId = "bay_5",
                    label = "Bay 5 (Upper Left)",
                    positionHint = "Garage Door #5",
                    allowedZordIds = setOf("zord_turbo_wind_chaser"),
                ),
            ),
            formationBonuses = listOf(
                CarrierFormationBonusDef(
                    tierId = "artillatron_partial_1_2",
                    title = "Turbo Convoy Support (1–2 Bays)",
                    minAssignedCount = 1,
                    maxAssignedCount = 2,
                    isCompleteFormation = false,
                    hpBonusPct = 0.06f,
                    atkBonusPct = 0.06f,
                    defBonusPct = 0.05f,
                    spdBonus = 4,
                    damageReductionPct = 0.04f,
                    description = "Predefined partial Turbo bay formation bolstering hull armor and cannon output.",
                ),
                CarrierFormationBonusDef(
                    tierId = "artillatron_partial_3_4",
                    title = "Heavy Turbo Hangar (3–4 Bays)",
                    minAssignedCount = 3,
                    maxAssignedCount = 4,
                    isCompleteFormation = false,
                    hpBonusPct = 0.11f,
                    atkBonusPct = 0.10f,
                    defBonusPct = 0.09f,
                    spdBonus = 7,
                    damageReductionPct = 0.07f,
                    description = "Predefined multi-bay Turbo formation amplifying reactor defense and rotary firepower.",
                ),
                CarrierFormationBonusDef(
                    tierId = "artillatron_complete_5",
                    title = "Full Turbo Hangar Formation (5/5)",
                    minAssignedCount = 5,
                    maxAssignedCount = 5,
                    isCompleteFormation = true,
                    hpBonusPct = 0.16f,
                    atkBonusPct = 0.15f,
                    defBonusPct = 0.14f,
                    spdBonus = 10,
                    damageReductionPct = 0.10f,
                    description = "Complete 5-Turbo-Zord formation unlocking Max Carrier Mode, Turbo Megazord deployment, and Artillatron Assisted Ultimate.",
                ),
            ),
            deployableZordId = "zord_turbo_megazord",
            deployableDisplayName = "Turbo Megazord",
            deploymentRequirementText = "Assign all 5 Turbo Zords (Red Lightning, Mountain Blaster, Desert Thunder, Dune Star, Wind Chaser) and fill Artillatron's Carrier Meter in battle.",
            carrierAssistedUltimate = CarrierAssistedUltimateDef(
                id = "carrier_ult_artillatron_turbo",
                name = "Artillatron Turbo Convoy Overdrive!",
                subtitle = "Carrier-Assisted Ultimate • Artillatron + Turbo Megazord",
                energyCost = 80,
                multiplier = 4.20f,
                armorPiercePct = 0.34f,
                primaryColor = RangerCrimson,
                secondaryColor = MorphinGold,
                description = "Artillatron locks down its open launch bays and unleashes a rotary gatling & missile barrage while Turbo Megazord slices through every giant target with its Turbo Megazord Saber!",
            ),
            accentColor = Color(0xFFEAB308),
            secondaryColor = RangerCrimson,
        ),

        // =====================================================================
        // 2. TOR THE SHUTTLE ZORD (MMPR CARRIER ZORD — SINGLE APPROVED FORMATION)
        // =====================================================================
        CarrierZordSpec(
            carrierZordId = TOR_ID,
            displayName = "Tor the Shuttle Zord",
            season = RangerSeason.MMPR,
            warriorFormId = "battle",
            carrierFormId = "carrier",
            slots = listOf(
                CarrierSlotDef(
                    slotId = "bay_tiger",
                    label = "Carapace Hangar Bay",
                    positionHint = "Open Emerald Turtle Shell",
                    allowedZordIds = setOf("zord_white_tiger_megazord"),
                ),
            ),
            formationBonuses = listOf(
                CarrierFormationBonusDef(
                    tierId = "tor_white_tiger_complete",
                    title = "Thunder Carrier Bastion (White Tigerzord)",
                    minAssignedCount = 1,
                    maxAssignedCount = 1,
                    isCompleteFormation = true,
                    hpBonusPct = 0.16f,
                    atkBonusPct = 0.14f,
                    defBonusPct = 0.16f,
                    spdBonus = 8,
                    damageReductionPct = 0.12f,
                    description = "Tor's single canonical Max Carrier formation housing White Tigerzord inside its armored shell, unlocking deployment and Tor Assisted Ultimate.",
                ),
            ),
            deployableZordId = "zord_white_tiger_megazord",
            deployableDisplayName = "White Tigerzord",
            deploymentRequirementText = "Assign White Tigerzord into Tor's Carapace Hangar Bay and fill Tor's Carrier Meter in battle.",
            carrierAssistedUltimate = CarrierAssistedUltimateDef(
                id = "carrier_ult_tor_tiger",
                name = "Jade Fortress & Thunder Tiger Convergence!",
                subtitle = "Carrier-Assisted Ultimate • Tor + White Tigerzord",
                energyCost = 80,
                multiplier = 4.18f,
                armorPiercePct = 0.32f,
                primaryColor = DragonEmerald,
                secondaryColor = MorphinGold,
                description = "Tor fires full-power twin carapace cannons behind White Tigerzord as the Golden Tiger Orb and Tail Sword unleash a blazing thunder shockwave across all enemies!",
            ),
            accentColor = DragonEmerald,
            secondaryColor = MorphinGold,
        ),

        // =====================================================================
        // 3. PYRAMIDAS (POWER RANGERS ZEO CARRIER ZORD — SUPER ZEO ACTIVE CONFIG)
        //    NOTE: Red Battlezord strictly excluded. Future Zeo Zords I–V held inactive.
        // =====================================================================
        CarrierZordSpec(
            carrierZordId = PYRAMIDAS_ID,
            displayName = "Pyramidas",
            season = RangerSeason.ZEO,
            warriorFormId = "warrior",
            carrierFormId = "carrier",
            slots = listOf(
                CarrierSlotDef(
                    slotId = "deck_1",
                    label = "Mid Deck Port I",
                    positionHint = "Golden Carrier Deck (Near)",
                    allowedZordIds = setOf("zord_super_zeo_1"),
                ),
                CarrierSlotDef(
                    slotId = "deck_2",
                    label = "Mid Deck Port II",
                    positionHint = "Golden Carrier Deck (Far)",
                    allowedZordIds = setOf("zord_super_zeo_2"),
                ),
                CarrierSlotDef(
                    slotId = "ramp_3",
                    label = "Front Ramp III",
                    positionHint = "Forward Black Carrier Ramp (Near)",
                    allowedZordIds = setOf("zord_super_zeo_3"),
                ),
                CarrierSlotDef(
                    slotId = "ramp_4",
                    label = "Front Ramp IV",
                    positionHint = "Forward Black Carrier Ramp (Far)",
                    allowedZordIds = setOf("zord_super_zeo_4"),
                ),
                CarrierSlotDef(
                    slotId = "apex_5",
                    label = "Pyramid Apex V",
                    positionHint = "Golden Pyramid Crest",
                    allowedZordIds = setOf("zord_super_zeo_5"),
                ),
            ),
            formationBonuses = listOf(
                CarrierFormationBonusDef(
                    tierId = "pyramidas_partial_1_2",
                    title = "Zeo Crystal Carrier Resonance (1–2 Slots)",
                    minAssignedCount = 1,
                    maxAssignedCount = 2,
                    isCompleteFormation = false,
                    hpBonusPct = 0.07f,
                    atkBonusPct = 0.07f,
                    defBonusPct = 0.06f,
                    spdBonus = 4,
                    damageReductionPct = 0.05f,
                    description = "Predefined partial Super Zeo formation channeling golden pyramid shielding.",
                ),
                CarrierFormationBonusDef(
                    tierId = "pyramidas_partial_3_4",
                    title = "Golden Pyramid Vanguard (3–4 Slots)",
                    minAssignedCount = 3,
                    maxAssignedCount = 4,
                    isCompleteFormation = false,
                    hpBonusPct = 0.12f,
                    atkBonusPct = 0.12f,
                    defBonusPct = 0.11f,
                    spdBonus = 8,
                    damageReductionPct = 0.08f,
                    description = "Predefined multi-Zord Super Zeo formation amplifying cosmic Zeo energy output.",
                ),
                CarrierFormationBonusDef(
                    tierId = "pyramidas_complete_5",
                    title = "Zeo Ultrazord Carrier Formation (5/5 Super Zeo)",
                    minAssignedCount = 5,
                    maxAssignedCount = 5,
                    isCompleteFormation = true,
                    hpBonusPct = 0.18f,
                    atkBonusPct = 0.17f,
                    defBonusPct = 0.16f,
                    spdBonus = 11,
                    damageReductionPct = 0.12f,
                    description = "Complete 5-Super-Zeo-Zord formation unlocking Max Carrier Mode, Super Zeo Megazord deployment, and Pyramidas Assisted Ultimate.",
                ),
            ),
            deployableZordId = "zord_super_zeo_megazord",
            deployableDisplayName = "Super Zeo Megazord",
            deploymentRequirementText = "Assign all 5 Super Zeo Zords (I–V) onto Pyramidas's Carrier chassis and fill Pyramidas's Carrier Meter in battle.",
            carrierAssistedUltimate = CarrierAssistedUltimateDef(
                id = "carrier_ult_pyramidas_super_zeo",
                name = "Pyramidas Super Zeo Ultrazord Annihilation!",
                subtitle = "Carrier-Assisted Ultimate • Pyramidas + Super Zeo Megazord",
                energyCost = 80,
                multiplier = 4.35f,
                armorPiercePct = 0.36f,
                primaryColor = MorphinGold,
                secondaryColor = CyberCyan,
                description = "Pyramidas unleashes a blazing golden Zeo lightning storm from its pyramid crest while Super Zeo Megazord executes a cosmic twin-saber cross-slash across all foes!",
            ),
            accentColor = MorphinGold,
            secondaryColor = RangerCrimson,
        ),
    )

    private val specsById: Map<String, CarrierZordSpec> = allSpecs.associateBy { it.carrierZordId }

    fun isCarrier(zordId: String): Boolean = zordId in specsById

    fun specFor(zordId: String): CarrierZordSpec? = specsById[zordId]

    fun encode(config: SavedCarrierConfiguration): String = json.encodeToString(config)

    fun decode(raw: String): SavedCarrierConfiguration? = runCatching {
        json.decodeFromString<SavedCarrierConfiguration>(raw)
    }.getOrNull()

    fun loadAllConfigurations(rawMap: Map<String, String>): Map<String, SavedCarrierConfiguration> {
        val result = mutableMapOf<String, SavedCarrierConfiguration>()
        allSpecs.forEach { spec ->
            val decoded = rawMap[spec.carrierZordId]?.let { decode(it) }
            val sanitizedAssignments = decoded?.slotAssignments
                ?.filter { (slotId, zordId) ->
                    FutureHeldZordAssets.isPlayableAllowed(zordId) && spec.isSlotCompatible(slotId, zordId)
                }
                ?: emptyMap()
            result[spec.carrierZordId] = SavedCarrierConfiguration(
                carrierZordId = spec.carrierZordId,
                slotAssignments = sanitizedAssignments,
            )
        }
        return result
    }

    fun upsertConfiguration(
        existingRawMap: Map<String, String>,
        config: SavedCarrierConfiguration,
    ): Map<String, String> {
        val spec = specFor(config.carrierZordId) ?: return existingRawMap
        val clean = SavedCarrierConfiguration(
            carrierZordId = spec.carrierZordId,
            slotAssignments = config.slotAssignments.filter { (slotId, zordId) ->
                FutureHeldZordAssets.isPlayableAllowed(zordId) && spec.isSlotCompatible(slotId, zordId)
            },
        )
        return existingRawMap.toMutableMap().apply {
            this[spec.carrierZordId] = encode(clean)
        }
    }

    /**
     * Resolves the active formation bonus for a Carrier based purely on its valid saved configuration.
     */
    fun activeBonusFor(
        carrierZordId: String,
        configs: Map<String, SavedCarrierConfiguration>,
        ownedZords: List<OwnedZord>? = null,
    ): CarrierFormationBonusDef? {
        val spec = specFor(carrierZordId) ?: return null
        val config = configs[carrierZordId] ?: return null
        val validAssigned = config.slotAssignments.count { (slotId, zordId) ->
            val ownedOk = ownedZords == null || ownedZords.any { it.zordId == zordId && it.unlocked }
            spec.isSlotCompatible(slotId, zordId) && ownedOk
        }
        return spec.evaluateBonus(validAssigned)
    }

    /**
     * Returns whether this Carrier can enter Max Carrier Mode in battle with a valid configured formation.
     */
    fun canEnterMaxCarrierMode(
        carrierZordId: String,
        configs: Map<String, SavedCarrierConfiguration>,
        ownedZords: List<OwnedZord>? = null,
    ): Boolean = activeBonusFor(carrierZordId, configs, ownedZords) != null

    /**
     * Returns the approved deployable Zord ID if the Carrier's complete formation is assigned (and owned if verified).
     */
    fun deployableZordFor(
        carrierZordId: String,
        configs: Map<String, SavedCarrierConfiguration>,
        ownedZords: List<OwnedZord>? = null,
    ): String? {
        val spec = specFor(carrierZordId) ?: return null
        val config = configs[carrierZordId] ?: return null
        if (!spec.canDeployWith(config)) return null
        if (ownedZords != null) {
            val allOwned = config.assignedZordIds.all { reqId ->
                ownedZords.any { it.zordId == reqId && it.unlocked }
            }
            if (!allOwned) return null
        }
        return spec.deployableZordId
    }
}

/**
 * Immediate active-team equipment conflict validator and cross-team Carrier edit validator.
 *
 * Rules enforced:
 * - Saving a Carrier configuration NEVER globally reserves component Zords when the Carrier is not equipped.
 * - Conflicts apply whenever a Carrier IS equipped in an active team lineup (Slot 1, 2, or 3).
 * - Blocks contradictory combinations using true underlying Zord/combination ancestry:
 *   1) Combined Megazord equipped alongside constituent Zords assigned to an equipped Carrier.
 *   2) Same Megazord or same Zord appearing more than once.
 *   3) Same deployable Zord appearing via conflicting equipment assignments.
 *   4) Constituent Zord equipped directly in the lineup while already assigned to an equipped Carrier.
 * - Editing a Carrier's config while equipped on 1+ teams validates ALL affected teams and blocks save until resolved.
 */
object CarrierConflictValidator {

    /**
     * Validates a single team's Zord lineup (1..3 slots) against the saved Carrier configurations.
     */
    fun validateTeamZordLineup(
        teamName: String,
        slotIndex: Int?,
        lineupZordIds: List<String>,
        carrierConfigs: Map<String, SavedCarrierConfiguration>,
    ): CarrierValidationResult {
        val cleanLineup = lineupZordIds.filter { it.isNotBlank() }
        if (cleanLineup.isEmpty()) return CarrierValidationResult(isValid = true)

        val conflicts = mutableListOf<CarrierConflictEntry>()

        // 1. Check duplicate canonical Zords / Megazords within the lineup itself
        val seenCanonical = mutableMapOf<String, String>()
        cleanLineup.forEach { zordId ->
            val canonical = ZordAncestryResolver.canonicalIdentity(zordId)
            val prior = seenCanonical[canonical]
            if (prior != null) {
                val name = ZordAncestryResolver.displayNameFor(zordId)
                conflicts += CarrierConflictEntry(
                    affectedTeamName = teamName,
                    affectedSlotIndex = slotIndex,
                    conflictingZordId = zordId,
                    conflictingZordName = name,
                    carrierZordId = "",
                    carrierName = "",
                    message = "$name cannot appear more than once in $teamName. Choose a different Zord.",
                )
            } else {
                seenCanonical[canonical] = zordId
            }
        }

        // 2. Check equipped Carriers in this team against every OTHER Zord in the same team lineup
        val equippedCarriers = cleanLineup.filter { CarrierZordCatalog.isCarrier(it) }.distinct()
        equippedCarriers.forEach { carrierId ->
            val spec = CarrierZordCatalog.specFor(carrierId) ?: return@forEach
            val config = carrierConfigs[carrierId] ?: return@forEach
            val assigned = config.assignedZordIds
            if (assigned.isEmpty()) return@forEach

            val carrierAssignedAncestry = assigned.flatMap { ZordAncestryResolver.constituentZordIds(it) }.toSet()
            val deployableCanonical = if (spec.canDeployWith(config)) {
                ZordAncestryResolver.canonicalIdentity(spec.deployableZordId)
            } else {
                null
            }

            cleanLineup.filter { it != carrierId }.forEach { otherZordId ->
                val otherCanonical = ZordAncestryResolver.canonicalIdentity(otherZordId)
                val otherName = ZordAncestryResolver.displayNameFor(otherZordId)
                val otherConstituents = ZordAncestryResolver.constituentZordIds(otherZordId)

                val overlapsConstituent = otherConstituents.any { it in carrierAssignedAncestry }
                val duplicatesDeployable = deployableCanonical != null &&
                    (otherCanonical == deployableCanonical || deployableCanonical in otherConstituents)

                if (overlapsConstituent || duplicatesDeployable) {
                    val isCombinedMegazord = otherConstituents.size > 1 || otherCanonical == deployableCanonical
                    val reason = if (isCombinedMegazord) {
                        "$otherName cannot be equipped because its constituent Zords are already assigned to ${spec.displayName}'s Carrier formation. Remove the conflicting Carrier assignment or choose another Zord."
                    } else {
                        "$otherName cannot be equipped because it is already assigned to ${spec.displayName}'s Carrier formation in $teamName. Remove the conflicting Carrier assignment or choose another Zord."
                    }
                    conflicts += CarrierConflictEntry(
                        affectedTeamName = teamName,
                        affectedSlotIndex = slotIndex,
                        conflictingZordId = otherZordId,
                        conflictingZordName = otherName,
                        carrierZordId = carrierId,
                        carrierName = spec.displayName,
                        message = reason,
                    )
                }
            }
        }

        // 3. Check conflicts BETWEEN two equipped Carriers in the same team (e.g., sharing a component or deployable)
        for (i in equippedCarriers.indices) {
            for (j in (i + 1) until equippedCarriers.size) {
                val cA = equippedCarriers[i]
                val cB = equippedCarriers[j]
                val specA = CarrierZordCatalog.specFor(cA) ?: continue
                val specB = CarrierZordCatalog.specFor(cB) ?: continue
                val assignedA = carrierConfigs[cA]?.assignedZordIds.orEmpty()
                val assignedB = carrierConfigs[cB]?.assignedZordIds.orEmpty()
                val overlap = assignedA.firstOrNull { idA ->
                    assignedB.any { idB -> ZordAncestryResolver.sharesAncestry(idA, idB) }
                }
                if (overlap != null) {
                    val name = ZordAncestryResolver.displayNameFor(overlap)
                    conflicts += CarrierConflictEntry(
                        affectedTeamName = teamName,
                        affectedSlotIndex = slotIndex,
                        conflictingZordId = overlap,
                        conflictingZordName = name,
                        carrierZordId = cA,
                        carrierName = specA.displayName,
                        message = "$name cannot be assigned to both ${specA.displayName} and ${specB.displayName} while both Carriers are equipped in $teamName.",
                    )
                }
            }
        }

        return CarrierValidationResult(
            isValid = conflicts.isEmpty(),
            conflicts = conflicts.distinctBy { "${it.affectedTeamName}:${it.conflictingZordId}:${it.carrierZordId}" },
        )
    }

    /**
     * Validates a proposed Carrier configuration edit against ALL 3 saved team formations.
     * Any team where this Carrier is equipped must remain conflict-free before saving is allowed.
     */
    fun validateCarrierConfigEditAcrossTeams(
        proposedConfig: SavedCarrierConfiguration,
        savedFormations: List<SavedFormationSlot>,
        existingConfigs: Map<String, SavedCarrierConfiguration>,
    ): CarrierValidationResult {
        val mergedConfigs = existingConfigs.toMutableMap().apply {
            this[proposedConfig.carrierZordId] = proposedConfig
        }
        val allConflicts = mutableListOf<CarrierConflictEntry>()

        savedFormations.forEach { slot ->
            val effectiveLineup = buildEffectiveLineupForValidation(slot)
            if (proposedConfig.carrierZordId in effectiveLineup) {
                val res = validateTeamZordLineup(
                    teamName = slot.name.ifBlank { SavedFormationManager.defaultSlotName(slot.slotIndex) },
                    slotIndex = slot.slotIndex,
                    lineupZordIds = effectiveLineup,
                    carrierConfigs = mergedConfigs,
                )
                allConflicts += res.conflicts
            }
        }

        return CarrierValidationResult(
            isValid = allConflicts.isEmpty(),
            conflicts = allConflicts,
        )
    }

    fun buildEffectiveLineupForValidation(slot: SavedFormationSlot): List<String> {
        val combined = mutableListOf<String>()
        if (slot.multiZordIds.isNotEmpty()) {
            combined.addAll(slot.multiZordIds.filter { it.isNotBlank() })
        } else {
            val primary = slot.activeCombinedZordId.takeIf { it.isNotBlank() } ?: slot.activeZordId
            if (primary.isNotBlank()) combined.add(primary)
        }
        return combined.distinct()
    }
}

/**
 * Authoritative reward drop source enumeration for Pyramidas Gem enforcement.
 */
enum class PyramidasDropSource {
    GRID_DUNGEON_BOSS,
    GRID_DUNGEON_NORMAL_BOSS,
    GRID_DUNGEON_ROOM,
    GRID_DUNGEON_MINIBOSS,
    GRID_DUNGEON_CHEST,
    GRID_DUNGEON_SECRET,
    GRID_DUNGEON_CHECKPOINT,
    SHOP,
    MISSION,
    EVENT,
    DAILY_WEEKLY_REWARD,
    GENERAL_POOL,
}

/**
 * Authoritative Pyramidas Gem acquisition policy.
 *
 * STRICT RULE:
 * Pyramidas Gems (`zord_pyramidas` shards) drop EXCLUSIVELY from King Mondo in Challenge Mode Grid Dungeon.
 * Normal Mode, other Challenge Mode bosses, dungeon rooms, mini-bosses, chests, secrets, checkpoints,
 * shops, missions, events, daily/weekly rewards, and general pools MUST NEVER award Pyramidas Gems.
 *
 * Drop chance & quantity are exposed cleanly via configurable constants without arbitrary guaranteed drops.
 */
object PyramidasAcquisitionPolicy {

    const val PYRAMIDAS_ZORD_ID: String = CarrierZordCatalog.PYRAMIDAS_ID
    const val PYRAMIDAS_GEM_NAME: String = "Pyramidas Gem"
    const val PYRAMIDAS_UNLOCK_GEMS: Int = 40

    /** Configurable drop rate & quantity for King Mondo in Challenge Mode Grid Dungeon (not guaranteed 100%). */
    const val CHALLENGE_MONDO_DROP_CHANCE: Float = 0.65f
    const val CHALLENGE_MONDO_MIN_GEMS: Int = 2
    const val CHALLENGE_MONDO_MAX_GEMS: Int = 4

    fun isEligibleForPyramidasGemDrop(
        source: PyramidasDropSource,
        bossId: String?,
        isChallengeMode: Boolean,
    ): Boolean {
        if (source != PyramidasDropSource.GRID_DUNGEON_BOSS) return false
        if (!isChallengeMode) return false
        if (bossId.isNullOrBlank()) return false
        return GridDungeonChallengeCatalog.isFinalBossMondoId(bossId)
    }

    /**
     * Authoritatively rolls Pyramidas Gems for a reward event.
     * Returns 0 for EVERY non-eligible source/boss/mode, and applies configured drop chance & range
     * exclusively for King Mondo in Challenge Mode Grid Dungeon.
     *
     * @param dropRoll uniform value in [0f, 1f)
     * @param quantityRoll uniform value in [0f, 1f)
     */
    fun rollPyramidasGems(
        source: PyramidasDropSource,
        bossId: String?,
        isChallengeMode: Boolean,
        dropRoll: Float,
        quantityRoll: Float,
    ): Int {
        if (!isEligibleForPyramidasGemDrop(source, bossId, isChallengeMode)) return 0
        if (dropRoll >= CHALLENGE_MONDO_DROP_CHANCE) return 0
        val span = (CHALLENGE_MONDO_MAX_GEMS - CHALLENGE_MONDO_MIN_GEMS + 1).coerceAtLeast(1)
        val offset = (quantityRoll.coerceIn(0f, 0.9999f) * span).toInt().coerceIn(0, span - 1)
        return CHALLENGE_MONDO_MIN_GEMS + offset
    }

    /**
     * Authoritative guard filtering any non-King-Mondo reward table or Zord shard pool to guarantee
     * Pyramidas NEVER leaks into shops, pods, chests, missions, events, or general pools.
     */
    fun isAllowedInGeneralZordPool(zordId: String): Boolean =
        zordId != PYRAMIDAS_ZORD_ID && FutureHeldZordAssets.isPlayableAllowed(zordId)
}
