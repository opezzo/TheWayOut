package com.example.combat

/**
 * Pure, deterministic FIFO queue manager for combat weakness-discovery notifications.
 *
 * Guarantees:
 * - Multiple discoveries queue cleanly in strict FIFO order without overlapping or overwriting.
 * - Duplicate discoveries for the same `(enemyKey, weakness)` are ignored while already queued.
 * - Notifications whose IDs have already been dismissed during the current battle cannot be
 *   re-inserted by delayed coroutines or stale [BattleState] snapshots.
 */
object WeaknessNotificationQueue {

    /** Standard auto-dismiss duration per queued weakness discovery toast (milliseconds). */
    const val AUTO_DISMISS_DURATION_MS: Long = 2800L

    /** Brief cadence gap between consecutive queued notifications so each entry reads distinctly. */
    const val INTER_TOAST_CADENCE_MS: Long = 160L

    /**
     * Merges [additions] onto the latest authoritative [existing] queue while excluding any
     * notification IDs already recorded in [dismissedIds] and preventing duplicate `(enemyKey, weakness)` pairs.
     */
    fun enqueue(
        existing: List<WeaknessDiscoveryNotification>,
        additions: List<WeaknessDiscoveryNotification>,
        dismissedIds: Set<Long> = emptySet(),
    ): List<WeaknessDiscoveryNotification> {
        val activeBase = existing.filterNot { it.id in dismissedIds }
        if (additions.isEmpty()) return activeBase
        val result = activeBase.toMutableList()
        additions.forEach { item ->
            if (item.id !in dismissedIds) {
                val duplicate = result.any {
                    it.id == item.id || (it.enemyKey == item.enemyKey && it.weakness == item.weakness)
                }
                if (!duplicate) {
                    result.add(item)
                }
            }
        }
        return result
    }

    /**
     * Removes a single dismissed notification by [notificationId], preserving all remaining queued entries.
     */
    fun dismiss(
        existing: List<WeaknessDiscoveryNotification>,
        notificationId: Long,
    ): List<WeaknessDiscoveryNotification> = existing.filterNot { it.id == notificationId }

    /**
     * Returns the single head notification currently eligible for display.
     */
    fun activeHead(queue: List<WeaknessDiscoveryNotification>): WeaknessDiscoveryNotification? =
        queue.firstOrNull()
}
