package com.example.model

/**
 * Authoritative unified identity & formation-gating rules for Character Giant Forms
 * (One Character, Two Scales: Humanoid Ranger + Giant Megazord Form):
 * - Auric the Conqueror (`zeo_auric`) <-> Giant Auric (`zord_auric_giant`)
 * - Ninjor (`mmpr_ninjor`) <-> Ninjor Battle Mode (`zord_ninjor_battle_mode`)
 *
 * CRITICAL GAMEPLAY RULES:
 * 1. Each paired Humanoid Ranger and Giant Megazord Form maintain strictly SEPARATE progression
 *    tracks (Ranger level/stars/weapon vs. Megazord rank/stars/prestige/components/passives)
 *    and independent dual-archetype profiles.
 * 2. A Character Giant Form is ONLY available, selectable, and deployable when its paired
 *    Ranger is included in the player's active Ranger formation.
 * 3. Removing that Ranger from the active formation or switching to a saved formation without
 *    them immediately invalidates the Giant Form selection and falls back to a valid ordinary Zord.
 * 4. This formation restriction applies ONLY to Character Giant Forms — NEVER to ordinary Zords.
 */
object AuricConquerorRules {
    const val RANGER_ID: String = "zeo_auric"
    const val GIANT_ZORD_ID: String = "zord_auric_giant"
    const val WEAPON_ID: String = "wpn_zeo_auric"

    const val NINJOR_RANGER_ID: String = "mmpr_ninjor"
    const val NINJOR_BATTLE_MODE_ZORD_ID: String = "zord_ninjor_battle_mode"

    const val MAGNA_DEFENDER_RANGER_ID: String = "lost_galaxy_magna_defender"
    const val TOROZORD_ID: String = "zord_torozord"
    const val MAGNA_DEFENDER_WEAPON_ID: String = "wpn_lost_galaxy_magna_defender"

    const val FORMATION_REQUIREMENT_REASON: String =
        "Requires Auric the Conqueror in your active Ranger formation."
    const val NINJOR_FORMATION_REQUIREMENT_REASON: String =
        "Requires Ninjor in your active Ranger formation."
    const val MAGNA_DEFENDER_FORMATION_REQUIREMENT_REASON: String =
        "Requires Magna Defender in your active Ranger formation."

    private val giantFormRequiredRangerByZordId: Map<String, String> = mapOf(
        GIANT_ZORD_ID to RANGER_ID,
        NINJOR_BATTLE_MODE_ZORD_ID to NINJOR_RANGER_ID,
        TOROZORD_ID to MAGNA_DEFENDER_RANGER_ID,
    )

    private val giantFormByRangerId: Map<String, String> = mapOf(
        RANGER_ID to GIANT_ZORD_ID,
        NINJOR_RANGER_ID to NINJOR_BATTLE_MODE_ZORD_ID,
        MAGNA_DEFENDER_RANGER_ID to TOROZORD_ID,
    )

    /**
     * Universal in-game scale multiplier for Auric the Conqueror in Ranger form.
     * As a heavy ancient tiki stone warrior / Vanguard-Sentinel combatant, his humanoid
     * form is scaled to 1.25f (25% taller and broader footprint) across battlefield combat,
     * tactical floor pedestals, shadows, spotlights, and character previews.
     */
    const val RANGER_SCALE_MULTIPLIER: Float = 1.25f

    fun isAuricRanger(rangerId: String?): Boolean {
        if (rangerId == null) return false
        val id = rangerId.lowercase()
        if (id == GIANT_ZORD_ID || id.contains("giant")) return false
        return id == RANGER_ID || id == "auric_the_conqueror" || id == "enemy_zeo_auric" || id.contains("zeo_auric")
    }

    fun isAuricGiant(zordId: String): Boolean = zordId == GIANT_ZORD_ID

    fun isNinjorBattleMode(zordId: String): Boolean = zordId == NINJOR_BATTLE_MODE_ZORD_ID

    fun isMagnaDefender(rangerId: String?): Boolean = rangerId == MAGNA_DEFENDER_RANGER_ID

    fun isTorozord(zordId: String): Boolean = zordId == TOROZORD_ID

    fun isCharacterGiantForm(zordId: String): Boolean = zordId in giantFormRequiredRangerByZordId

    fun requiredRangerForGiantForm(zordId: String): String? = giantFormRequiredRangerByZordId[zordId]

    fun giantFormForRanger(rangerId: String): String? = giantFormByRangerId[rangerId]

    /**
     * Checks whether [zordId] satisfies any Character Giant Form formation requirement for [activeSquadIds].
     * Always returns `true` for all ordinary Zords and Megazords so non-Giant-Form units are untouched.
     */
    fun isAvailableForFormation(
        zordId: String,
        activeSquadIds: Collection<String>,
    ): Boolean {
        val requiredRanger = giantFormRequiredRangerByZordId[zordId] ?: return true
        return requiredRanger in activeSquadIds
    }

    /**
     * Returns a user-facing explanation when [zordId] cannot be selected or deployed for [activeSquadIds],
     * or `null` when valid. Always `null` for ordinary Zords.
     */
    fun unavailabilityReason(
        zordId: String,
        activeSquadIds: Collection<String>,
    ): String? {
        if (isAvailableForFormation(zordId, activeSquadIds)) return null
        return when (zordId) {
            GIANT_ZORD_ID -> FORMATION_REQUIREMENT_REASON
            NINJOR_BATTLE_MODE_ZORD_ID -> NINJOR_FORMATION_REQUIREMENT_REASON
            TOROZORD_ID -> MAGNA_DEFENDER_FORMATION_REQUIREMENT_REASON
            else -> "Requires paired Ranger in your active Ranger formation."
        }
    }

    /**
     * Validates an explicit attempt to select/equip [zordId] with [activeSquadIds].
     */
    fun validateEquipAttempt(
        zordId: String,
        activeSquadIds: Collection<String>,
    ): Result<Unit> {
        val reason = unavailabilityReason(zordId, activeSquadIds)
        return if (reason != null) {
            Result.failure(IllegalStateException(reason))
        } else {
            Result.success(Unit)
        }
    }

    /**
     * Sanitizes [requestedZordId] whenever the active Ranger formation changes or before launching battle.
     * - If [requestedZordId] is NOT a Character Giant Form, returns [requestedZordId] untouched.
     * - If [requestedZordId] IS a Character Giant Form and its paired Ranger IS in [activeSquadIds], returns it.
     * - Otherwise invalidates it and falls back to the first unlocked ordinary Zord (preferring `zord_dino_megazord`),
     *   or `"zord_dino_megazord"` if no unlocked list is provided.
     */
    fun sanitizeActiveZordForFormation(
        requestedZordId: String,
        activeSquadIds: Collection<String>,
        ownedZords: List<OwnedZord> = emptyList(),
    ): String {
        if (isAvailableForFormation(requestedZordId, activeSquadIds)) {
            return requestedZordId
        }
        val preferred = ownedZords.firstOrNull {
            it.unlocked && it.zordId == "zord_dino_megazord"
        }?.zordId
        if (preferred != null) return preferred

        val firstOtherUnlocked = ownedZords.firstOrNull {
            it.unlocked && isAvailableForFormation(it.zordId, activeSquadIds)
        }?.zordId
        return firstOtherUnlocked ?: "zord_dino_megazord"
    }
}
