package com.example.ui.state

import com.example.model.CodexSessionState
import com.example.model.CredExchangeCategory
import com.example.model.GemColor
import com.example.model.RosterFilterState
import com.example.ui.screens.ZordOverhaulSection

/**
 * Distinct temporary UI menu/tab scopes whose volatile navigation state is preserved
 * across related screens and automatically reset when:
 * 1) the user has been away from the scope for more than [TIMEOUT_MS] (10 seconds), OR
 * 2) the user engages with a separate, unrelated gameplay activity.
 *
 * Persistent game data (unlocks, levels, upgrades, claimed rewards, saved formations, currencies)
 * NEVER lives here and is never modified or reset by this store.
 */
enum class UiMenuScope {
    ROSTER,
    ZORDS,
    COMBAT_HUB,
    SPECIAL_OPS,
    BATTLE_PASS,
    EXPEDITION_HUB,
    CRED_EXCHANGE,
    COLOR_CRYSTALS,
    CODEX,
}

enum class ActivityDomain {
    COMMAND_HUB,
    ROSTER_COLLECTION,
    COMBAT_CAMPAIGN,
    EVENTS_TRIALS,
    EXPEDITIONS_TOWERS,
    SEASON_PASS,
    PROFILE_CUSTOMIZATION,
    ACTIVE_BATTLE,
}

data class RosterUiTempState(
    val selectedSubTab: Int = 0,
    val filterState: RosterFilterState = RosterFilterState(),
    val showAdvancedFilters: Boolean = false,
)

data class ZordsUiTempState(
    val selectedZordId: String? = null,
    val selectedSection: ZordOverhaulSection = ZordOverhaulSection.OVERVIEW,
    val selectedComponentId: String? = null,
)

data class CombatHubUiTempState(
    val selectedTab: Int = 0,
    val specialOpsSection: Int = 0,
)

data class BattlePassUiTempState(
    val selectedTab: Int = 0,
    val viewedTrackId: String? = null,
)

data class ExpeditionHubUiTempState(
    val selectedTab: Int = 0,
)

data class CredExchangeUiTempState(
    val selectedCategory: CredExchangeCategory = CredExchangeCategory.RANGER_MATERIALS,
    val selectedGemColor: GemColor = GemColor.RED,
    val selectedPaymentCurrency: com.example.model.CredExchangePaymentCurrency = com.example.model.CredExchangePaymentCurrency.GRID_CREDS,
)

data class ColorCrystalTrialsUiTempState(
    val selectedColor: GemColor = GemColor.RED,
)

data class TabSessionSnapshot(
    val roster: RosterUiTempState = RosterUiTempState(),
    val zords: ZordsUiTempState = ZordsUiTempState(),
    val combatHub: CombatHubUiTempState = CombatHubUiTempState(),
    val battlePass: BattlePassUiTempState = BattlePassUiTempState(),
    val expeditionHub: ExpeditionHubUiTempState = ExpeditionHubUiTempState(),
    val credExchange: CredExchangeUiTempState = CredExchangeUiTempState(),
    val colorCrystals: ColorCrystalTrialsUiTempState = ColorCrystalTrialsUiTempState(),
    val codex: CodexSessionState = CodexSessionState(),
)

/**
 * Pure, clock-injectable temporary UI session coordinator.
 * Safe for both Android runtime (`ViewModel`) and deterministic JVM unit tests.
 */
class TabSessionStateStore(
    private val timeoutMs: Long = TIMEOUT_MS,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
) {
    var snapshot: TabSessionSnapshot = TabSessionSnapshot()
        private set

    private var activeDomain: ActivityDomain = ActivityDomain.COMMAND_HUB
    private val activeScopes = mutableSetOf<UiMenuScope>()
    private val exitedAtMs = mutableMapOf<UiMenuScope, Long>()
    private val resetPendingOnEnter = mutableSetOf<UiMenuScope>()

    fun domainForScope(scope: UiMenuScope): ActivityDomain = when (scope) {
        UiMenuScope.ROSTER,
        UiMenuScope.ZORDS,
        UiMenuScope.CRED_EXCHANGE,
        -> ActivityDomain.ROSTER_COLLECTION
        UiMenuScope.COMBAT_HUB,
        UiMenuScope.SPECIAL_OPS,
        -> ActivityDomain.COMBAT_CAMPAIGN
        UiMenuScope.BATTLE_PASS -> ActivityDomain.SEASON_PASS
        UiMenuScope.EXPEDITION_HUB -> ActivityDomain.EXPEDITIONS_TOWERS
        UiMenuScope.COLOR_CRYSTALS -> ActivityDomain.EVENTS_TRIALS
        UiMenuScope.CODEX -> activeDomain
    }

    /**
     * Marks a temporary UI scope as active on screen.
     * Resets that scope back to defaults if either:
     * - another distinct activity was engaged while away, OR
     * - the user was away from that scope for strictly more than [timeoutMs] (> 10 seconds).
     */
    fun onEnterScope(scope: UiMenuScope): TabSessionSnapshot {
        val now = clockMs()
        val leftAt = exitedAtMs[scope]
        val timedOut = leftAt != null && (now - leftAt) > timeoutMs
        val pendingActivityReset = resetPendingOnEnter.remove(scope)

        if (timedOut || pendingActivityReset) {
            resetScope(scope)
        }
        exitedAtMs.remove(scope)
        activeScopes.add(scope)
        return snapshot
    }

    /**
     * Records departure time for a temporary UI scope without immediately wiping it,
     * allowing quick return across related screens within [timeoutMs].
     */
    fun onExitScope(scope: UiMenuScope) {
        if (activeScopes.remove(scope) || scope !in exitedAtMs) {
            exitedAtMs[scope] = clockMs()
        }
    }

    /**
     * Called when navigating into or engaging with a distinct gameplay activity domain
     * (e.g., launching combat, switching to another primary activity hub).
     *
     * Related menus within the same domain (or neutral sub-inspections like Detail/Codex)
     * do NOT wipe each other unless [domain] is a separate activity.
     */
    fun onEngageActivity(domain: ActivityDomain) {
        val previous = activeDomain
        activeDomain = domain

        if (domain == ActivityDomain.ACTIVE_BATTLE) {
            // Engaging battle resets temporary menu browsing states when the player returns later.
            UiMenuScope.entries.forEach { scope ->
                if (scope != UiMenuScope.CODEX) {
                    resetPendingOnEnter.add(scope)
                }
            }
            return
        }

        if (domain != previous) {
            UiMenuScope.entries.forEach { scope ->
                val scopeDomain = domainForScope(scope)
                if (scope !in activeScopes && scopeDomain != domain && scopeDomain != ActivityDomain.COMMAND_HUB) {
                    // Mark previously visited inactive scopes in other activity domains to reset
                    // once that menu/activity is engaged again or if the player stayed away > 10s.
                    if (exitedAtMs.containsKey(scope)) {
                        resetPendingOnEnter.add(scope)
                    }
                }
            }
        }
    }

    fun isTimedOutForTest(scope: UiMenuScope): Boolean {
        val leftAt = exitedAtMs[scope] ?: return false
        return (clockMs() - leftAt) > timeoutMs
    }

    fun hasPendingReset(scope: UiMenuScope): Boolean = scope in resetPendingOnEnter

    fun resetScope(scope: UiMenuScope): TabSessionSnapshot {
        snapshot = when (scope) {
            UiMenuScope.ROSTER -> snapshot.copy(roster = RosterUiTempState())
            UiMenuScope.ZORDS -> snapshot.copy(zords = ZordsUiTempState())
            UiMenuScope.COMBAT_HUB -> snapshot.copy(
                combatHub = snapshot.combatHub.copy(selectedTab = 0),
            )
            UiMenuScope.SPECIAL_OPS -> snapshot.copy(
                combatHub = snapshot.combatHub.copy(specialOpsSection = 0),
            )
            UiMenuScope.BATTLE_PASS -> snapshot.copy(battlePass = BattlePassUiTempState())
            UiMenuScope.EXPEDITION_HUB -> snapshot.copy(expeditionHub = ExpeditionHubUiTempState())
            UiMenuScope.CRED_EXCHANGE -> snapshot.copy(credExchange = CredExchangeUiTempState())
            UiMenuScope.COLOR_CRYSTALS -> snapshot.copy(colorCrystals = ColorCrystalTrialsUiTempState())
            UiMenuScope.CODEX -> snapshot.copy(codex = CodexSessionState())
        }
        return snapshot
    }

    fun updateRoster(transform: (RosterUiTempState) -> RosterUiTempState): TabSessionSnapshot {
        val prevSubTab = snapshot.roster.selectedSubTab
        val updated = transform(snapshot.roster)
        snapshot = snapshot.copy(roster = updated)
        // Switching away from Zords/Pods inside Roster records exit time on that sub-scope;
        // switching back quickly (<= 10s) preserves it, while > 10s resets it.
        if (prevSubTab == 2 && updated.selectedSubTab != 2) onExitScope(UiMenuScope.ZORDS)
        if (prevSubTab != 2 && updated.selectedSubTab == 2) onEnterScope(UiMenuScope.ZORDS)
        if (prevSubTab == 3 && updated.selectedSubTab != 3) onExitScope(UiMenuScope.CRED_EXCHANGE)
        if (prevSubTab != 3 && updated.selectedSubTab == 3) onEnterScope(UiMenuScope.CRED_EXCHANGE)
        return snapshot
    }

    fun updateZords(transform: (ZordsUiTempState) -> ZordsUiTempState): TabSessionSnapshot {
        snapshot = snapshot.copy(zords = transform(snapshot.zords))
        return snapshot
    }

    fun updateCombatHub(transform: (CombatHubUiTempState) -> CombatHubUiTempState): TabSessionSnapshot {
        val prev = snapshot.combatHub
        val next = transform(prev)
        snapshot = snapshot.copy(combatHub = next)
        if (prev.selectedTab == 1 && next.selectedTab != 1) onExitScope(UiMenuScope.SPECIAL_OPS)
        if (prev.selectedTab != 1 && next.selectedTab == 1) onEnterScope(UiMenuScope.SPECIAL_OPS)
        return snapshot
    }

    fun updateBattlePass(transform: (BattlePassUiTempState) -> BattlePassUiTempState): TabSessionSnapshot {
        snapshot = snapshot.copy(battlePass = transform(snapshot.battlePass))
        return snapshot
    }

    fun updateExpeditionHub(transform: (ExpeditionHubUiTempState) -> ExpeditionHubUiTempState): TabSessionSnapshot {
        snapshot = snapshot.copy(expeditionHub = transform(snapshot.expeditionHub))
        return snapshot
    }

    fun updateCredExchange(transform: (CredExchangeUiTempState) -> CredExchangeUiTempState): TabSessionSnapshot {
        snapshot = snapshot.copy(credExchange = transform(snapshot.credExchange))
        return snapshot
    }

    fun updateColorCrystals(transform: (ColorCrystalTrialsUiTempState) -> ColorCrystalTrialsUiTempState): TabSessionSnapshot {
        snapshot = snapshot.copy(colorCrystals = transform(snapshot.colorCrystals))
        return snapshot
    }

    fun updateCodex(transform: (CodexSessionState) -> CodexSessionState): TabSessionSnapshot {
        snapshot = snapshot.copy(codex = transform(snapshot.codex))
        return snapshot
    }

    companion object {
        const val TIMEOUT_MS = 10_000L
    }
}
