package com.example.ui.presentation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

/**
 * Immutable UI snapshot exposed by [LivingGraphicNovelDirector] for rendering all four
 * presentation levels through one shared overlay host.
 */
data class LivingGraphicNovelDirectorState(
    val activeEvent: PresentationEvent? = null,
    val activeSceneIndex: Int = 0,
    val sceneElapsedMs: Long = 0L,
    val totalElapsedMs: Long = 0L,
    val isPaused: Boolean = false,
    val pendingCount: Int = 0,
    val activeResourceLeaseId: String? = null,
) {
    val activeScene: PresentationSceneBeat?
        get() = activeEvent?.effectiveScenes?.getOrNull(
            activeSceneIndex.coerceIn(0, (activeEvent.effectiveScenes.size - 1).coerceAtLeast(0)),
        )

    val sceneCount: Int
        get() = activeEvent?.effectiveScenes?.size ?: 0

    val isLastScene: Boolean
        get() = activeEvent != null && activeSceneIndex >= (sceneCount - 1).coerceAtLeast(0)

    val normalizedSceneProgress: Float
        get() {
            val dur = (activeScene?.durationMs ?: 1L).coerceAtLeast(1L)
            return (sceneElapsedMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
        }

    val isBlockingOverlayActive: Boolean
        get() = activeEvent != null && activeEvent.level != PresentationLevel.LEVEL_1_COMPACT
}

/**
 * Single centralized presentation director for all four levels of Ranger Saga's
 * Living Graphic Novel System.
 *
 * Architectural Guarantees:
 * - One priority-aware queue across Levels 1–4; higher-priority events are ordered ahead of
 *   pending lower-priority events without silently deleting or losing pending events.
 * - If a high-priority L2–L4 presentation arrives while a lightweight L1 banner is active, the L1
 *   banner is safely re-queued instead of being dropped, preventing conflicting overlays.
 * - Duplicate-event prevention across active, pending, and persisted one-time completion keys.
 * - Timeline progression runs strictly at 1.0x real-time regardless of combat speed (1x/2x/3x).
 * - Lifecycle pause/resume preserves active scene progress and pending queue cleanly across
 *   backgrounding or screen transitions.
 * - Skip/dismiss immediately stops presentation-owned timing, releases ONLY the active
 *   presentation's [PresentationResourceLease], invokes callbacks exactly once, and never touches
 *   global gameplay or combat VFX state.
 */
class LivingGraphicNovelDirector(
    private val audioHook: PresentationAudioCueHook = PresentationAudioCueHook.NoOp,
    private val onPersistCompletionKey: (String) -> Unit = {},
) {
    private data class QueuedEntry(
        val sequenceNumber: Long,
        val event: PresentationEvent,
    )

    private val lock = Any()
    private val seqGenerator = AtomicLong(0L)
    private val pendingQueue = mutableListOf<QueuedEntry>()
    private val persistedCompletionKeys = linkedSetOf<String>()
    private val activeAndQueuedKeys = linkedSetOf<String>()
    private val finishedEventIds = linkedSetOf<String>()
    private val completedBattleInstanceIds = linkedSetOf<String>()

    private var activeLease: PresentationResourceLease? = null
    private var isInCombatContext: Boolean = false

    private val _state = MutableStateFlow(LivingGraphicNovelDirectorState())
    val state: StateFlow<LivingGraphicNovelDirectorState> = _state.asStateFlow()

    /** Snapshot of pending event IDs in exact priority order (useful for diagnostics & tests). */
    fun pendingEventIds(): List<String> = synchronized(lock) {
        pendingQueue.map { it.event.id }
    }

    /** Snapshot of persisted completion keys recorded during or restored into this session. */
    fun completedPersistenceKeys(): Set<String> = synchronized(lock) {
        persistedCompletionKeys.toSet()
    }

    /** Restores previously persisted one-time cinematic completion keys (e.g. from profile/storage). */
    fun restorePersistedKeys(keys: Collection<String>) {
        synchronized(lock) {
            persistedCompletionKeys.addAll(keys.filter { it.isNotBlank() })
        }
    }

    /**
     * Informs the director whether active combat is currently running.
     * Lightweight Level 1 notifications defer cleanly during active combat unless already displayed,
     * and never compete with critical combat overlays.
     */
    fun setCombatContextActive(inCombat: Boolean) {
        synchronized(lock) {
            isInCombatContext = inCombat
            if (!inCombat && _state.value.activeEvent == null) {
                promoteNextLocked()
            }
        }
    }

    /**
     * Enqueues a presentation event into the unified priority queue.
     *
     * @return `true` if accepted (either displayed immediately or queued); `false` if rejected as
     * a duplicate or already-completed non-replayable event.
     */
    fun enqueue(event: PresentationEvent): Boolean {
        val persistedKey = event.persistCompletionKey
        var audioToPlay: PresentationAudioCue? = null
        val accepted = synchronized(lock) {
            // 1. Persisted one-time completion check
            if (!persistedKey.isNullOrBlank() && !event.allowReplayIfSeen && persistedKey in persistedCompletionKeys) {
                return@synchronized false
            }
            // 2. Authoritative battleInstanceId deduplication (never display a battle result twice)
            val battleId = event.missionResult?.battleInstanceId
            if (!battleId.isNullOrBlank() && battleId in completedBattleInstanceIds) {
                return@synchronized false
            }
            // 3. Duplicate suppression against active & currently pending events
            if (event.eventKey in activeAndQueuedKeys) {
                return@synchronized false
            }

            val current = _state.value.activeEvent
            activeAndQueuedKeys.add(event.eventKey)

            if (current == null) {
                if (isInCombatContext && event.level == PresentationLevel.LEVEL_1_COMPACT) {
                    insertByPriorityLocked(event)
                    publishPendingCountLocked()
                } else {
                    audioToPlay = activateEventLocked(event)
                }
            } else if (current.level == PresentationLevel.LEVEL_1_COMPACT && event.level != PresentationLevel.LEVEL_1_COMPACT) {
                // Preempt lightweight Level 1 banner cleanly WITHOUT losing it: re-queue it!
                releaseActiveLeaseLocked()
                insertByPriorityLocked(current)
                audioToPlay = activateEventLocked(event)
            } else {
                insertByPriorityLocked(event)
                publishPendingCountLocked()
            }
            true
        }
        audioToPlay?.let { audioHook.onAudioCue(it) }
        return accepted
    }

    /**
     * Advances the active presentation timeline strictly at 1.0x real-time
     * (completely decoupled from 1x / 2x / 3x combat speed).
     */
    fun stepTimeline(deltaMs: Long) {
        if (deltaMs <= 0L) return
        var callbackToFire: (() -> Unit)? = null
        var audioToPlay: PresentationAudioCue? = null
        synchronized(lock) {
            val cur = _state.value
            val active = cur.activeEvent ?: return
            if (cur.isPaused) return

            val newSceneElapsed = cur.sceneElapsedMs + deltaMs
            val newTotalElapsed = cur.totalElapsedMs + deltaMs
            val scene = cur.activeScene

            // Level 1 auto-dismiss or scene beat auto-advance
            if (active.level == PresentationLevel.LEVEL_1_COMPACT && active.autoDismissMs != null && newTotalElapsed >= active.autoDismissMs) {
                val (cb, cue) = finishActiveLocked(wasSkipped = false)
                callbackToFire = cb
                audioToPlay = cue
                return@synchronized
            }

            if (scene != null && scene.autoAdvance && newSceneElapsed >= scene.durationMs.coerceAtLeast(1L)) {
                if (cur.isLastScene) {
                    if (active.autoDismissMs != null) {
                        val (cb, cue) = finishActiveLocked(wasSkipped = false)
                        callbackToFire = cb
                        audioToPlay = cue
                    } else {
                        _state.value = cur.copy(
                            sceneElapsedMs = scene.durationMs,
                            totalElapsedMs = newTotalElapsed,
                        )
                    }
                } else {
                    val nextIndex = cur.activeSceneIndex + 1
                    _state.value = cur.copy(
                        activeSceneIndex = nextIndex,
                        sceneElapsedMs = 0L,
                        totalElapsedMs = newTotalElapsed,
                    )
                    val nextScene = active.effectiveScenes.getOrNull(nextIndex)
                    acquireResourcesForSceneLocked(nextScene)
                    audioToPlay = nextScene?.audioCue
                }
            } else {
                _state.value = cur.copy(
                    sceneElapsedMs = newSceneElapsed,
                    totalElapsedMs = newTotalElapsed,
                )
            }
        }
        callbackToFire?.invoke()
        audioToPlay?.let { audioHook.onAudioCue(it) }
    }

    /**
     * Advances to the next scene beat, or completes the active presentation if on the last scene.
     */
    fun advanceSceneOrComplete() {
        var callbackToFire: (() -> Unit)? = null
        var audioToPlay: PresentationAudioCue? = null
        synchronized(lock) {
            val cur = _state.value
            val active = cur.activeEvent ?: return
            if (cur.isLastScene) {
                val (cb, cue) = finishActiveLocked(wasSkipped = false)
                callbackToFire = cb
                audioToPlay = cue
            } else {
                val nextIndex = cur.activeSceneIndex + 1
                _state.value = cur.copy(
                    activeSceneIndex = nextIndex,
                    sceneElapsedMs = 0L,
                )
                val nextScene = active.effectiveScenes.getOrNull(nextIndex)
                acquireResourcesForSceneLocked(nextScene)
                audioToPlay = nextScene?.audioCue
            }
        }
        callbackToFire?.invoke()
        audioToPlay?.let { audioHook.onAudioCue(it) }
    }

    /**
     * Immediately skips the active presentation (when allowed), releases all presentation-owned
     * resources, invokes dismissal/completion callbacks safely, and promotes the next queued event.
     */
    fun skipActive() {
        var callbackToFire: (() -> Unit)? = null
        var audioToPlay: PresentationAudioCue? = null
        synchronized(lock) {
            val active = _state.value.activeEvent ?: return
            if (!active.skippable && active.level != PresentationLevel.LEVEL_1_COMPACT) return
            val (cb, cue) = finishActiveLocked(wasSkipped = true)
            callbackToFire = cb
            audioToPlay = cue
        }
        callbackToFire?.invoke()
        audioToPlay?.let { audioHook.onAudioCue(it) }
    }

    /**
     * Dismisses the active presentation cleanly (used by Continue/Dismiss buttons and Level 1 tap).
     */
    fun dismissActive() {
        var callbackToFire: (() -> Unit)? = null
        var audioToPlay: PresentationAudioCue? = null
        synchronized(lock) {
            if (_state.value.activeEvent == null) return
            val (cb, cue) = finishActiveLocked(wasSkipped = false)
            callbackToFire = cb
            audioToPlay = cue
        }
        callbackToFire?.invoke()
        audioToPlay?.let { audioHook.onAudioCue(it) }
    }

    /**
     * Cleanly closes the active presentation when transitioning directly into another battle
     * (e.g. Battle Tower "Next Floor") WITHOUT invoking exit/onComplete callbacks.
     */
    fun dismissActiveForTransition() {
        var audioToPlay: PresentationAudioCue? = null
        synchronized(lock) {
            val active = _state.value.activeEvent ?: return
            releaseActiveLeaseLocked()
            activeAndQueuedKeys.remove(active.eventKey)
            active.missionResult?.battleInstanceId?.takeIf { it.isNotBlank() }?.let { bid ->
                completedBattleInstanceIds.add(bid)
                if (completedBattleInstanceIds.size > 200) {
                    completedBattleInstanceIds.remove(completedBattleInstanceIds.first())
                }
            }
            finishedEventIds.add(active.id)
            audioToPlay = promoteNextLocked()
        }
        audioToPlay?.let { audioHook.onAudioCue(it) }
    }

    /**
     * Updates live Battle Tower save/retry status inside an active authoritative Mission Result
     * presentation without re-enqueueing or duplicating the screen.
     */
    fun updateActiveMissionResultTowerState(
        battleInstanceId: String,
        isAdvancing: Boolean,
        errorMessage: String?,
    ) {
        synchronized(lock) {
            val cur = _state.value
            val active = cur.activeEvent ?: return
            val mr = active.missionResult ?: return
            if (mr.battleInstanceId != battleInstanceId) return
            if (mr.isAdvancingTowerFloor == isAdvancing && mr.towerAdvanceError == errorMessage) return
            _state.value = cur.copy(
                activeEvent = active.copy(
                    missionResult = mr.copy(
                        isAdvancingTowerFloor = isAdvancing,
                        towerAdvanceError = errorMessage,
                    ),
                ),
            )
        }
    }

    /** Returns true if a battle result with [battleInstanceId] is currently active, queued, or already finished. */
    fun hasActiveOrCompletedBattleResult(battleInstanceId: String): Boolean = synchronized(lock) {
        if (battleInstanceId.isBlank()) return@synchronized false
        if (battleInstanceId in completedBattleInstanceIds) return@synchronized true
        if (_state.value.activeEvent?.missionResult?.battleInstanceId == battleInstanceId) return@synchronized true
        pendingQueue.any { it.event.missionResult?.battleInstanceId == battleInstanceId }
    }

    /** Pauses active timeline cleanly on Activity/Lifecycle ON_PAUSE without losing queue state. */
    fun onLifecyclePause() {
        synchronized(lock) {
            if (_state.value.activeEvent != null && !_state.value.isPaused) {
                _state.value = _state.value.copy(isPaused = true)
            }
        }
    }

    /** Resumes active timeline cleanly on Activity/Lifecycle ON_RESUME. */
    fun onLifecycleResume() {
        synchronized(lock) {
            if (_state.value.activeEvent != null && _state.value.isPaused) {
                _state.value = _state.value.copy(isPaused = false)
            }
        }
    }

    /**
     * Releases active presentation resources on full host disposal without erasing pending events
     * if the host is simply recomposing or reattaching.
     */
    fun releasePresentationResourcesOnly() {
        synchronized(lock) {
            releaseActiveLeaseLocked()
        }
    }

    /** Exposed for tests verifying presentation-owned resource lease release. */
    internal fun currentLeaseForTesting(): PresentationResourceLease? = synchronized(lock) { activeLease }

    private fun insertByPriorityLocked(event: PresentationEvent) {
        pendingQueue.add(QueuedEntry(seqGenerator.incrementAndGet(), event))
        pendingQueue.sortWith(
            compareByDescending<QueuedEntry> { it.event.priority }
                .thenBy { it.sequenceNumber },
        )
    }

    private fun activateEventLocked(event: PresentationEvent): PresentationAudioCue? {
        releaseActiveLeaseLocked()
        val lease = PresentationResourceLease(event.id)
        activeLease = lease
        val firstScene = event.effectiveScenes.firstOrNull()
        acquireResourcesForSceneLocked(firstScene)
        _state.value = LivingGraphicNovelDirectorState(
            activeEvent = event,
            activeSceneIndex = 0,
            sceneElapsedMs = 0L,
            totalElapsedMs = 0L,
            isPaused = false,
            pendingCount = pendingQueue.size,
            activeResourceLeaseId = lease.presentationId,
        )
        return firstScene?.audioCue
    }

    private fun acquireResourcesForSceneLocked(scene: PresentationSceneBeat?) {
        val lease = activeLease ?: return
        if (scene == null) return
        scene.primarySubject?.let { subject ->
            val resolved = PresentationAssetResolver.resolve(subject, scene.preferredAnimStateKey)
            lease.acquireForAsset(resolved)
        }
        scene.secondarySubject?.let { subject ->
            val resolved = PresentationAssetResolver.resolve(subject)
            lease.acquireForAsset(resolved)
        }
        scene.ensembleSubjects.forEach { subject ->
            val resolved = PresentationAssetResolver.resolve(subject, subject.preferredAnimStateKey ?: scene.preferredAnimStateKey)
            lease.acquireForAsset(resolved)
        }
    }

    private fun finishActiveLocked(wasSkipped: Boolean): Pair<(() -> Unit)?, PresentationAudioCue?> {
        val active = _state.value.activeEvent ?: return null to null
        releaseActiveLeaseLocked()
        activeAndQueuedKeys.remove(active.eventKey)

        val persistKey = active.persistCompletionKey
        if (!persistKey.isNullOrBlank() && persistedCompletionKeys.add(persistKey)) {
            onPersistCompletionKey(persistKey)
        }
        active.missionResult?.battleInstanceId?.takeIf { it.isNotBlank() }?.let { bid ->
            completedBattleInstanceIds.add(bid)
            if (completedBattleInstanceIds.size > 200) {
                completedBattleInstanceIds.remove(completedBattleInstanceIds.first())
            }
        }

        val shouldInvokeCallback = finishedEventIds.add(active.id)
        if (finishedEventIds.size > 200) {
            finishedEventIds.remove(finishedEventIds.first())
        }

        val callback: (() -> Unit)? = if (shouldInvokeCallback) {
            {
                if (wasSkipped) {
                    active.onDismiss?.invoke() ?: active.onComplete?.invoke()
                } else {
                    active.onComplete?.invoke()
                    if (active.onDismiss != null && active.onDismiss !== active.onComplete) {
                        active.onDismiss.invoke()
                    }
                }
            }
        } else {
            null
        }

        val nextCue = promoteNextLocked()
        return callback to nextCue
    }

    private fun promoteNextLocked(): PresentationAudioCue? {
        val nextIndex = pendingQueue.indexOfFirst { entry ->
            !(isInCombatContext && entry.event.level == PresentationLevel.LEVEL_1_COMPACT)
        }
        return if (nextIndex >= 0) {
            val next = pendingQueue.removeAt(nextIndex)
            activateEventLocked(next.event)
        } else {
            _state.value = LivingGraphicNovelDirectorState(
                activeEvent = null,
                pendingCount = pendingQueue.size,
            )
            null
        }
    }

    private fun publishPendingCountLocked() {
        _state.value = _state.value.copy(pendingCount = pendingQueue.size)
    }

    private fun releaseActiveLeaseLocked() {
        activeLease?.release()
        activeLease = null
    }
}
