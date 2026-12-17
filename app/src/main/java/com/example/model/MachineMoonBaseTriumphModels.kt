package com.example.model

/**
 * Authoritative Phase 8 Machine Moon Base Triumph & Weekly Milestone models.
 *
 * All Triumph and milestone weekly completion/claim states persist via namespaced keys
 * in [PlayerProfile.gridDungeonWeeklyClearedRooms] so they automatically reset on ISO
 * week rollover while maintaining 100% Firestore and Offline repository parity.
 */
enum class MachineMoonBaseTriumphStatus(val label: String) {
    UNDISCOVERED("Undiscovered"),
    COMPLETED("Completed"),
    CLAIMED("Claimed"),
}

enum class SecretHunterRewardChoice(
    val id: String,
    val label: String,
    val summary: String,
) {
    SUPPLY_CHEST_KEY(
        id = "supply_chest_key",
        label = "+1 Machine Moon Base Supply Chest Key",
        summary = "+1 Machine Moon Base Supply Chest Key",
    ),
    GRID_CREDITS_60(
        id = "grid_credits_60",
        label = "+60 Grid Credits",
        summary = "+60 Grid Credits",
    ),
}

data class MachineMoonBaseTriumphDef(
    val id: String,
    val title: String,
    val description: String,
    val roomId: String,
    val floorNumber: Int,
    val rewardCredits: Long,
)

data class SecretHunterProgressState(
    val discoveredCount: Int,
    val totalSecrets: Int,
    val status: MachineMoonBaseTriumphStatus,
    val claimedChoiceId: String? = null,
) {
    val isAllDiscovered: Boolean get() = discoveredCount >= totalSecrets
    val isClaimable: Boolean get() = status == MachineMoonBaseTriumphStatus.COMPLETED
}

data class ChallengeModifierMasteryState(
    val completedModifierIds: Set<String>,
    val requiredDistinctCount: Int,
    val totalModifiersAvailable: Int,
    val rewardCredits: Long,
    val status: MachineMoonBaseTriumphStatus,
) {
    val completedCount: Int get() = completedModifierIds.size
    val isClaimable: Boolean get() = status == MachineMoonBaseTriumphStatus.COMPLETED
}

object MachineMoonBaseTriumphCatalog {
    const val TRIUMPH_SPROCKET_BOMB_REDIRECT = "triumph_sprocket_bomb_redirect"
    const val TRIUMPH_ARCHERINA_PRISM_BREAK = "triumph_archerina_prism_break"
    const val TRIUMPH_M4_E4_SUDDEN_DEATH = "triumph_m4_e4_sudden_death"
    const val TRIUMPH_M6_E2_APEX_REACTOR = "triumph_m6_e2_apex_reactor"

    const val SECRET_HUNTER_REQUIRED_COUNT = 13
    const val SECRET_HUNTER_CREDITS_REWARD = 60L
    const val SECRET_HUNTER_KEYS_REWARD = 1L

    const val MODIFIER_MASTERY_REQUIRED_DISTINCT = 3
    const val MODIFIER_MASTERY_TOTAL_MODIFIERS = 6
    const val MODIFIER_MASTERY_CREDITS_REWARD = 75L

    const val KEY_PREFIX_TRIUMPH_DONE = "triumph_done:"
    const val KEY_PREFIX_TRIUMPH_CLAIMED = "triumph_claimed:"
    const val KEY_SECRET_HUNTER_CLAIMED = "milestone_claimed:secret_hunter"
    const val KEY_SECRET_HUNTER_CHOICE = "milestone_choice:secret_hunter"
    const val KEY_PREFIX_CHALLENGE_MOD_COMPLETED = "cmod:"
    const val KEY_MODIFIER_MASTERY_CLAIMED = "milestone_claimed:challenge_mod_mastery"

    val triumphs: List<MachineMoonBaseTriumphDef> = listOf(
        MachineMoonBaseTriumphDef(
            id = TRIUMPH_SPROCKET_BOMB_REDIRECT,
            title = "Redirect Sprocket's Bomb",
            description = "Deflect Prince Sprocket's Clockwork Toy Bomb back into him and win M2_D2.",
            roomId = "M2_D2",
            floorNumber = 2,
            rewardCredits = 15L,
        ),
        MachineMoonBaseTriumphDef(
            id = TRIUMPH_ARCHERINA_PRISM_BREAK,
            title = "Break Archerina During Prism Refract",
            description = "Shatter Princess Archerina with Prism Refract and win M3_D2.",
            roomId = "M3_D2",
            floorNumber = 3,
            rewardCredits = 20L,
        ),
        MachineMoonBaseTriumphDef(
            id = TRIUMPH_M4_E4_SUDDEN_DEATH,
            title = "Clear M4_E4 Sudden Death",
            description = "Achieve combat victory inside Floor 4's high-voltage M4_E4 Sudden Death vault.",
            roomId = "M4_E4",
            floorNumber = 4,
            rewardCredits = 25L,
        ),
        MachineMoonBaseTriumphDef(
            id = TRIUMPH_M6_E2_APEX_REACTOR,
            title = "Complete M6_E2 Apex Reactor",
            description = "Conquer the Floor 6 M6_E2 Apex Reactor encounter in combat.",
            roomId = "M6_E2",
            floorNumber = 6,
            rewardCredits = 40L,
        ),
    )

    val validTriumphIds: Set<String> = triumphs.map { it.id }.toSet()

    fun byId(triumphId: String): MachineMoonBaseTriumphDef? =
        triumphs.firstOrNull { it.id == triumphId }
}
