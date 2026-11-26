package com.example.model

/**
 * Authoritative unified identity & formation-gating rules exclusively for
 * Auric the Conqueror (One Character, Two Scales: Humanoid Ranger + Giant Megazord Form).
 *
 * CRITICAL GAMEPLAY RULES:
 * 1. Auric the Conqueror (`zeo_auric`) and Giant Auric (`zord_auric_giant`) represent ONE
 *    unified character identity rendered at two scales using the SAME visual design.
 * 2. Both forms maintain strictly SEPARATE progression tracks (Ranger level/stars/weapon vs.
 *    Megazord rank/stars/prestige/components/passives) and independent dual-archetype profiles.
 * 3. Giant Auric (`zord_auric_giant`) is ONLY available, selectable, and deployable when
 *    Auric (`zeo_auric`) is included in the player's active Ranger formation.
 * 4. Removing Auric from the active formation or switching to a saved formation without Auric
 *    immediately invalidates Giant Auric selection and falls back to a valid ordinary Zord.
 * 5. This formation restriction applies EXCLUSIVELY to Auric — NEVER to any other Ranger or Zord.
 */
object AuricConquerorRules {
    const val RANGER_ID: String = "zeo_auric"
    const val GIANT_ZORD_ID: String = "zord_auric_giant"
    const val WEAPON_ID: String = "wpn_zeo_auric"

    const val FORMATION_REQUIREMENT_REASON: String =
        "Requires Auric the Conqueror in your active Ranger formation."

    fun isAuricRanger(rangerId: String): Boolean = rangerId == RANGER_ID

    fun isAuricGiant(zordId: String): Boolean = zordId == GIANT_ZORD_ID

    /**
     * Checks whether [zordId] satisfies any Auric-specific formation requirement for [activeSquadIds].
     * Always returns `true` for all ordinary Zords and Megazords so non-Auric units are untouched.
     */
    fun isAvailableForFormation(
        zordId: String,
        activeSquadIds: Collection<String>,
    ): Boolean {
        if (!isAuricGiant(zordId)) return true
        return RANGER_ID in activeSquadIds
    }

    /**
     * Returns a user-facing explanation when [zordId] cannot be selected or deployed for [activeSquadIds],
     * or `null` when valid. Always `null` for non-Auric Zords.
     */
    fun unavailabilityReason(
        zordId: String,
        activeSquadIds: Collection<String>,
    ): String? {
        if (isAvailableForFormation(zordId, activeSquadIds)) return null
        return FORMATION_REQUIREMENT_REASON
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
     * Sanitizes [activeZordId] whenever the active Ranger formation changes or before launching battle.
     * - If [activeZordId] is NOT Giant Auric, returns [activeZordId] untouched.
     * - If [activeZordId] IS Giant Auric and Auric IS in [activeSquadIds], returns [activeZordId].
     * - If [activeZordId] IS Giant Auric and Auric is NOT in [activeSquadIds], invalidates Giant Auric
     *   and falls back to the first unlocked ordinary Zord (preferring `zord_dino_megazord`), or
     *   `"zord_dino_megazord"` if no unlocked list is provided.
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
            it.unlocked && !isAuricGiant(it.zordId)
        }?.zordId
        return firstOtherUnlocked ?: "zord_dino_megazord"
    }
}
