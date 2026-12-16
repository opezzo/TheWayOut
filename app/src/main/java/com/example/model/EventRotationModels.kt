package com.example.model

import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.WeekFields
import java.util.concurrent.atomic.AtomicReference

/**
 * Clock abstraction allowing deterministic testing of server-controlled weekly resets
 * without trusting device wall-clock manipulation.
 */
interface EventClockTimeSource {
    fun wallClockEpochMs(): Long
    fun monotonicElapsedMs(): Long
}

object SystemEventClockTimeSource : EventClockTimeSource {
    override fun wallClockEpochMs(): Long = System.currentTimeMillis()
    override fun monotonicElapsedMs(): Long = System.nanoTime() / 1_000_000L
}

/**
 * Authoritative weekly event rotation clock anchored to server timestamps (e.g. Firestore
 * serverTimestamp / Source.SERVER) and advanced solely via monotonic elapsed time once synced.
 *
 * Even before a network sync (offline session), once an initial baseline timestamp is latched
 * for the session, wall-clock changes on the device cannot skip or reverse active weekly slots.
 */
object ServerControlledEventClock {

    data class Snapshot(
        val anchorEpochMs: Long,
        val anchorMonotonicMs: Long,
        val isServerControlled: Boolean,
    )

    @Volatile
    private var timeSource: EventClockTimeSource = SystemEventClockTimeSource

    private val stateRef = AtomicReference<Snapshot?>(null)

    fun installTimeSourceForTesting(source: EventClockTimeSource) {
        timeSource = source
        stateRef.set(null)
    }

    fun resetForTesting() {
        timeSource = SystemEventClockTimeSource
        stateRef.set(null)
    }

    fun resetSession() {
        stateRef.set(null)
    }

    fun isServerControlled(): Boolean = stateRef.get()?.isServerControlled == true

    /**
     * Records an authoritative server timestamp (epoch millis). Never regresses backward
     * against the highest observed authoritative timestamp in the current session, and locks
     * progression to monotonic elapsed time thereafter.
     */
    fun recordServerEpochMs(serverEpochMs: Long): Long {
        if (serverEpochMs <= 0L) return currentAuthoritativeEpochMs()
        val monoNow = timeSource.monotonicElapsedMs()
        while (true) {
            val prev = stateRef.get()
            val prevAuthoritative = prev?.let {
                it.anchorEpochMs + (monoNow - it.anchorMonotonicMs).coerceAtLeast(0L)
            } ?: 0L
            val nextEpoch = maxOf(serverEpochMs, prevAuthoritative)
            val next = Snapshot(
                anchorEpochMs = nextEpoch,
                anchorMonotonicMs = monoNow,
                isServerControlled = true,
            )
            if (stateRef.compareAndSet(prev, next)) {
                return nextEpoch
            }
        }
    }

    fun currentAuthoritativeEpochMs(): Long {
        val monoNow = timeSource.monotonicElapsedMs()
        val existing = stateRef.get()
        if (existing != null) {
            val delta = (monoNow - existing.anchorMonotonicMs).coerceAtLeast(0L)
            return existing.anchorEpochMs + delta
        }
        val initialWall = timeSource.wallClockEpochMs()
        val fallback = Snapshot(
            anchorEpochMs = initialWall,
            anchorMonotonicMs = monoNow,
            isServerControlled = false,
        )
        stateRef.compareAndSet(null, fallback)
        val committed = stateRef.get() ?: fallback
        val delta = (monoNow - committed.anchorMonotonicMs).coerceAtLeast(0L)
        return committed.anchorEpochMs + delta
    }
}

data class WeeklyEventRotationState(
    val weekIndex: Long,
    val weekKey: String,
    val weekStartEpochMs: Long,
    val nextResetEpochMs: Long,
    val currentEpochMs: Long,
    val isServerControlled: Boolean,
    val characterEvent: CharacterEventCampaignDef,
    val zordEvent: ZordEventCampaignDef,
    val permanentZordEvents: List<ZordEventCampaignDef>,
    val rotatedOutCharacterEvents: List<CharacterEventCampaignDef>,
    val rotatedOutZordEvents: List<ZordEventCampaignDef>,
) {
    val activeRotatingSlotCount: Int get() = EventRotationCatalog.ACTIVE_ROTATION_SLOT_COUNT
    val activeRotatingEventIds: Set<String> get() = setOf(characterEvent.id, zordEvent.id)
    val millisUntilReset: Long get() = (nextResetEpochMs - currentEpochMs).coerceAtLeast(0L)

    fun formattedCountdown(): String = EventRotationCatalog.formatResetCountdown(millisUntilReset)

    fun isEventCurrentlyActiveInRotation(eventId: String): Boolean =
        eventId == characterEvent.id || eventId == zordEvent.id
}

/**
 * Approved weekly event rotation catalog.
 *
 * Guarantees:
 * - Exactly 2 active rotating event slots per weekly reset (Monday 00:00 UTC):
 *   - Slot 1: Featured Character Unlock Event (5-event cycle)
 *   - Slot 2: Featured Rotating Zord Unlock Event (3-event cycle)
 * - Because gcd(5, 3) == 1, BOTH active slots rotate cleanly every 7 days, both slots
 *   always contain valid event content, and every event returns in a predictable cycle.
 * - Permanent Story / Earth Prime modes, Permanent Post-Act Zord Events (Red Dragon Thunder
 *   Zord & Condor Galactabeast), Daily Color Crystal / Material Farms, and unlocked
 *   Post-Event Crystal/Shard Farms are strictly excluded from rotation and remain permanently accessible.
 */
object EventRotationCatalog {

    // 1970-01-05T00:00:00Z (first Monday after Unix epoch)
    const val EPOCH_MONDAY_ANCHOR_MS: Long = 4L * 86_400_000L
    const val WEEK_DURATION_MS: Long = 7L * 86_400_000L
    const val ACTIVE_ROTATION_SLOT_COUNT: Int = 2

    val rotatingCharacterEvents: List<CharacterEventCampaignDef>
        get() = SpecialCampaignCatalog.eventCampaigns

    val rotatingZordEvents: List<ZordEventCampaignDef>
        get() = SpecialCampaignCatalog.zordEventCampaigns.filter { !it.isPermanentPostActEvent }

    val permanentZordEvents: List<ZordEventCampaignDef>
        get() = SpecialCampaignCatalog.zordEventCampaigns.filter { it.isPermanentPostActEvent }

    fun weekIndexForEpochMs(epochMs: Long): Long {
        val safeEpoch = epochMs.coerceAtLeast(EPOCH_MONDAY_ANCHOR_MS)
        return Math.floorDiv(safeEpoch - EPOCH_MONDAY_ANCHOR_MS, WEEK_DURATION_MS)
    }

    fun weekStartEpochMs(weekIndex: Long): Long =
        EPOCH_MONDAY_ANCHOR_MS + weekIndex * WEEK_DURATION_MS

    fun nextResetEpochMs(weekIndex: Long): Long =
        weekStartEpochMs(weekIndex) + WEEK_DURATION_MS

    fun weekKeyForEpochMs(epochMs: Long): String {
        val date = Instant.ofEpochMilli(epochMs.coerceAtLeast(0L)).atZone(ZoneOffset.UTC).toLocalDate()
        val weekFields = WeekFields.ISO
        val weekYear = date.get(weekFields.weekBasedYear())
        val weekNum = date.get(weekFields.weekOfWeekBasedYear())
        return "%04d-W%02d".format(weekYear, weekNum)
    }

    fun activeRotationFor(
        epochMs: Long = ServerControlledEventClock.currentAuthoritativeEpochMs(),
        isServerControlled: Boolean = ServerControlledEventClock.isServerControlled(),
    ): WeeklyEventRotationState {
        val safeEpoch = epochMs.coerceAtLeast(EPOCH_MONDAY_ANCHOR_MS)
        val weekIndex = weekIndexForEpochMs(safeEpoch)
        val charPool = rotatingCharacterEvents
        val zordPool = rotatingZordEvents
        val charSlot = charPool[Math.floorMod(weekIndex, charPool.size.coerceAtLeast(1))]
        val zordSlot = zordPool[Math.floorMod(weekIndex, zordPool.size.coerceAtLeast(1))]
        val weekStart = weekStartEpochMs(weekIndex)
        return WeeklyEventRotationState(
            weekIndex = weekIndex,
            weekKey = weekKeyForEpochMs(weekStart),
            weekStartEpochMs = weekStart,
            nextResetEpochMs = nextResetEpochMs(weekIndex),
            currentEpochMs = safeEpoch,
            isServerControlled = isServerControlled,
            characterEvent = charSlot,
            zordEvent = zordSlot,
            permanentZordEvents = permanentZordEvents,
            rotatedOutCharacterEvents = charPool.filter { it.id != charSlot.id },
            rotatedOutZordEvents = zordPool.filter { it.id != zordSlot.id },
        )
    }

    fun formatResetCountdown(millisRemaining: Long): String {
        val clamped = millisRemaining.coerceAtLeast(0L)
        val totalMinutes = clamped / 60_000L
        val days = totalMinutes / (60L * 24L)
        val hours = (totalMinutes / 60L) % 24L
        val mins = totalMinutes % 60L
        return when {
            days > 0L -> "${days}d ${hours}h"
            hours > 0L -> "${hours}h ${mins}m"
            else -> "${mins}m"
        }
    }

    /**
     * Checks whether a stage mission belongs to a rotating event that is currently rotated out.
     * Permanent Story Campaigns, Earth Prime Acts, Permanent Post-Act Zord Events,
     * Daily Color Crystal / Material Farms, and already-unlocked Post-Event Farms are NEVER blocked.
     */
    fun isMissionBlockedByRotation(
        missionId: String,
        rotationState: WeeklyEventRotationState = activeRotationFor(),
    ): Boolean {
        val rotatingCharEvent = rotatingCharacterEvents.find { evt ->
            evt.chapter.missions.any { it.id == missionId }
        }
        if (rotatingCharEvent != null) {
            return rotatingCharEvent.id != rotationState.characterEvent.id
        }
        val rotatingZordEvent = rotatingZordEvents.find { evt ->
            evt.chapter.missions.any { it.id == missionId }
        }
        if (rotatingZordEvent != null) {
            return rotatingZordEvent.id != rotationState.zordEvent.id
        }
        return false
    }

    fun blockedEventTitleForMission(missionId: String): String? {
        rotatingCharacterEvents.find { evt ->
            evt.chapter.missions.any { it.id == missionId }
        }?.let { return it.chapter.title }
        rotatingZordEvents.find { evt ->
            evt.chapter.missions.any { it.id == missionId }
        }?.let { return it.title }
        return null
    }
}
