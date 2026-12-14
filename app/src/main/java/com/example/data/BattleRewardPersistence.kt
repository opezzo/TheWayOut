package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.GridDungeonRewardBundle
import com.example.model.PlayerProfile
import com.example.model.TowerFloorRewards
import com.example.model.ZordMaterialId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

/**
 * Explicit persistence outcome returned by durable PvE battle reward recording.
 * Eliminates silent loss and distinguishes first-time application, idempotent replay,
 * queued-for-retry transient errors, and non-retryable rejections.
 */
sealed interface BattleRewardPersistenceOutcome {
    val battleInstanceId: String

    data class Recorded(
        override val battleInstanceId: String,
        val message: String? = null,
        val towerRewards: TowerFloorRewards? = null,
    ) : BattleRewardPersistenceOutcome

    data class AlreadyRecorded(
        override val battleInstanceId: String,
        val message: String? = null,
    ) : BattleRewardPersistenceOutcome

    data class QueuedForRetry(
        override val battleInstanceId: String,
        val reason: String,
    ) : BattleRewardPersistenceOutcome

    data class Rejected(
        override val battleInstanceId: String,
        val reason: String,
    ) : BattleRewardPersistenceOutcome

    data class RetryRequired(
        override val battleInstanceId: String,
        val reason: String,
    ) : BattleRewardPersistenceOutcome
}

@Serializable
data class PendingCombatTelemetry(
    val unitedAttacks: Int = 0,
    val specialAttacks: Int = 0,
    val statusApplied: Int = 0,
    val supportMoves: Int = 0,
    val hadSynergyWin: Boolean = false,
    val usedZordWin: Boolean = false,
    val bossesDefeated: Int = 0,
)

@Serializable
data class PendingGridDungeonExploration(
    val victory: Boolean = false,
    val isChallengeMode: Boolean = false,
    val bossId: String? = null,
    val exploredRoomIds: List<String> = emptyList(),
    val weeklyClearedRoomIds: List<String> = emptyList(),
    val checkpointFloorCoord: String? = null,
    val completedTriumphIds: List<String> = emptyList(),
    val postBattleRangerHp: Map<String, Int> = emptyMap(),
    val postBattleRangerMaxHp: Map<String, Int> = emptyMap(),
)

@Serializable
data class PendingGridDungeonRewardBundleDto(
    val sourceTitle: String,
    val isWeeklyFirstMondoClear: Boolean = false,
    val gridDungeonCreditsEarned: Long,
    val powerCoinsEarned: Long,
    val zordCrystalsEarned: Map<String, Int> = emptyMap(),
    val droppedMachineWeaponId: String? = null,
    val duplicateWeaponConvertedCredits: Long = 0L,
    val bonusMaterialsByKey: Map<String, Int> = emptyMap(),
    val bonusSuperChargedCrystals: Int = 0,
) {
    fun toDomain(): GridDungeonRewardBundle {
        val mats = buildMap {
            bonusMaterialsByKey.forEach { (key, qty) ->
                val id = ZordMaterialId.entries.firstOrNull { it.key == key || it.name == key }
                if (id != null && qty > 0) put(id, qty)
            }
        }
        return GridDungeonRewardBundle(
            sourceTitle = sourceTitle,
            isWeeklyFirstMondoClear = isWeeklyFirstMondoClear,
            gridDungeonCreditsEarned = gridDungeonCreditsEarned,
            powerCoinsEarned = powerCoinsEarned,
            zordCrystalsEarned = zordCrystalsEarned,
            droppedMachineWeaponId = droppedMachineWeaponId,
            duplicateWeaponConvertedCredits = duplicateWeaponConvertedCredits,
            bonusMaterialsEarned = mats,
            bonusSuperChargedCrystals = bonusSuperChargedCrystals,
        )
    }

    companion object {
        fun fromDomain(bundle: GridDungeonRewardBundle): PendingGridDungeonRewardBundleDto =
            PendingGridDungeonRewardBundleDto(
                sourceTitle = bundle.sourceTitle,
                isWeeklyFirstMondoClear = bundle.isWeeklyFirstMondoClear,
                gridDungeonCreditsEarned = bundle.gridDungeonCreditsEarned,
                powerCoinsEarned = bundle.powerCoinsEarned,
                zordCrystalsEarned = bundle.zordCrystalsEarned,
                droppedMachineWeaponId = bundle.droppedMachineWeaponId,
                duplicateWeaponConvertedCredits = bundle.duplicateWeaponConvertedCredits,
                bonusMaterialsByKey = bundle.bonusMaterialsEarned.mapKeys { it.key.key },
                bonusSuperChargedCrystals = bundle.bonusSuperChargedCrystals,
            )
    }
}

@Serializable
sealed interface PendingBattleRewardPayload {
    @Serializable
    data class MissionReward(
        val coinsDelta: Int,
        val crystalsDelta: Int,
        val keysDelta: Int,
        val passXpDelta: Int,
        val alloysDelta: Int,
        val coresDelta: Int,
        val playerXpDelta: Int,
        val shardTargetId: String? = null,
        val shardAmount: Int = 0,
        val isZordShard: Boolean = false,
        val isMissionVictory: Boolean = false,
        val isBattleVictory: Boolean = false,
        val missionId: String? = null,
        val starsEarned: Int = 0,
        val gemColorName: String? = null,
        val gemTierName: String? = null,
        val gemAmount: Int = 0,
        val bonusLowerTierGemAmount: Int = 0,
        val storyDifficultyName: String = "NORMAL",
        val gridCredsDelta: Int = 0,
        val materialXDelta: Int = 0,
        val materialYDelta: Int = 0,
        val materialZDelta: Int = 0,
        val performanceScore: Int = 0,
        val protectedAllyHpPct: Float? = null,
        val usedModeChange: Boolean = false,
        val secondaryShardTargetId: String? = null,
        val secondaryShardAmount: Int = 0,
        val secondaryIsZordShard: Boolean = false,
    ) : PendingBattleRewardPayload

    @Serializable
    data class BattleTowerReward(
        val towerIdKey: String,
        val floor: Int,
        val victory: Boolean,
        val usedModifierIds: List<String> = emptyList(),
        val hiddenZordTriggered: Boolean = false,
        val hiddenZordDefeated: Boolean = false,
    ) : PendingBattleRewardPayload

    @Serializable
    data class SpecialOpsReward(
        val operationId: String,
        val difficultyName: String,
        val weekKey: String,
        val victory: Boolean,
        val usedZordPhase: Boolean = false,
        val masterDropRoll: Int,
    ) : PendingBattleRewardPayload

    @Serializable
    data class GridDungeonRoomReward(
        val roomId: String,
        val credits: Long,
        val powerCoins: Long,
        val morphinCrystals: Int,
        val zordShards: Map<String, Int> = emptyMap(),
        val bonusMaterialsByKey: Map<String, Int> = emptyMap(),
        val weeklyItemId: String? = null,
        val weekKey: String,
    ) : PendingBattleRewardPayload

    @Serializable
    data class GridDungeonBossReward(
        val bossId: String,
        val isFirstWeeklyClear: Boolean,
        val rewards: PendingGridDungeonRewardBundleDto,
    ) : PendingBattleRewardPayload

    @Serializable
    data class GridDungeonChallengeReward(
        val dungeonId: String,
        val bossId: String,
        val selectedModifierIds: List<String> = emptyList(),
        val rewards: PendingGridDungeonRewardBundleDto,
        val droppedChallengeWeaponId: String? = null,
        val weekKey: String,
    ) : PendingBattleRewardPayload

    @Serializable
    data class GridDungeonDefeatOnly(
        val roomId: String,
    ) : PendingBattleRewardPayload

    @Serializable
    data class EndlessArenaReward(
        val runId: String,
        val arenaKindKey: String,
        val wavesCleared: Int,
        val bossesDefeated: Int = 0,
        val specOpsCrystals: Long,
        val powerCoins: Int,
        val upgradeCores: Int,
        val zordAlloys: Int,
        val passXp: Int,
        val earnedWeaponIds: List<String> = emptyList(),
    ) : PendingBattleRewardPayload
}

/**
 * Immutable durable record representing a completed PvE battle whose rewards must be
 * persisted exactly once under [battleInstanceId], surviving write failures and process death.
 */
@Serializable
data class PendingBattleRewardRecord(
    val battleInstanceId: String,
    val userId: String,
    val isOfflineScope: Boolean,
    val createdAtMs: Long,
    val payload: PendingBattleRewardPayload,
    val telemetry: PendingCombatTelemetry? = null,
    val codexObservations: Map<String, String> = emptyMap(),
    val bossAdaptationUpdates: Map<String, String> = emptyMap(),
    val publishLeaderboard: Boolean = false,
    val gridDungeonExploration: PendingGridDungeonExploration? = null,
    val attemptCount: Int = 0,
    val lastError: String? = null,
)

@Serializable
private data class PendingBattleRewardQueueSnapshot(
    val version: Int = 1,
    val records: List<PendingBattleRewardRecord> = emptyList(),
)

/**
 * Dedicated storage abstraction for pending PvE battle rewards, isolated from primary
 * offline save storage ("ranger_saga_offline_save_v1").
 */
interface PendingBattleRewardStorage {
    fun readQueueJson(scopeKey: String): String?
    fun writeQueueJson(scopeKey: String, json: String): Boolean
}

class SharedPreferencesPendingBattleRewardStorage(context: Context) : PendingBattleRewardStorage {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun readQueueJson(scopeKey: String): String? =
        prefs.getString(keyForScope(scopeKey), null)

    override fun writeQueueJson(scopeKey: String, json: String): Boolean =
        prefs.edit().putString(keyForScope(scopeKey), json).commit()

    companion object {
        const val PREFS_NAME = "ranger_saga_pending_battle_rewards_v1"
        private fun keyForScope(scopeKey: String): String = "pending_queue_$scopeKey"
    }
}

class InMemoryPendingBattleRewardStorage : PendingBattleRewardStorage {
    private val store = ConcurrentHashMap<String, String>()

    override fun readQueueJson(scopeKey: String): String? = store[scopeKey]

    override fun writeQueueJson(scopeKey: String, json: String): Boolean {
        store[scopeKey] = json
        return true
    }
}

/**
 * Durable, mutex-protected queue of unconfirmed PvE battle rewards scoped to a single
 * user + mode (cloud vs offline). Never drops a record on transient failure or restart.
 */
class PendingBattleRewardStore(
    private val storage: PendingBattleRewardStorage,
    private val scopeKey: String,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val mutex = Mutex()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private var loaded: Boolean = false
    private val recordsById = LinkedHashMap<String, PendingBattleRewardRecord>()
    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    private fun ensureLoadedLocked() {
        if (loaded) return
        val raw = storage.readQueueJson(scopeKey)
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching {
                json.decodeFromString<PendingBattleRewardQueueSnapshot>(raw)
            }.getOrNull()
            if (parsed != null) {
                recordsById.clear()
                parsed.records.forEach { rec ->
                    if (rec.battleInstanceId.isNotBlank()) {
                        recordsById[rec.battleInstanceId] = rec
                    }
                }
            }
        }
        loaded = true
        _pendingCount.value = recordsById.size
    }

    private fun persistLocked(): Boolean {
        val payload = json.encodeToString(
            PendingBattleRewardQueueSnapshot(records = recordsById.values.toList()),
        )
        val ok = storage.writeQueueJson(scopeKey, payload)
        _pendingCount.value = recordsById.size
        return ok
    }

    /**
     * Durably persists [record] before returning. Idempotent by [PendingBattleRewardRecord.battleInstanceId].
     */
    suspend fun enqueue(record: PendingBattleRewardRecord): Boolean = withContext(ioDispatcher) {
        if (record.battleInstanceId.isBlank()) return@withContext false
        mutex.withLock {
            ensureLoadedLocked()
            if (recordsById.containsKey(record.battleInstanceId)) {
                return@withLock true
            }
            recordsById[record.battleInstanceId] = record
            val ok = persistLocked()
            if (!ok) {
                recordsById.remove(record.battleInstanceId)
                _pendingCount.value = recordsById.size
            }
            ok
        }
    }

    suspend fun listPending(): List<PendingBattleRewardRecord> = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            recordsById.values.toList()
        }
    }

    suspend fun get(battleInstanceId: String): PendingBattleRewardRecord? = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            recordsById[battleInstanceId]
        }
    }

    suspend fun hasPending(battleInstanceId: String): Boolean = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            recordsById.containsKey(battleInstanceId)
        }
    }

    suspend fun markAttemptFailed(battleInstanceId: String, reason: String) = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            val existing = recordsById[battleInstanceId] ?: return@withLock
            recordsById[battleInstanceId] = existing.copy(
                attemptCount = existing.attemptCount + 1,
                lastError = reason,
            )
            persistLocked()
        }
    }

    suspend fun removeResolved(battleInstanceId: String) = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            if (recordsById.remove(battleInstanceId) != null) {
                persistLocked()
            }
        }
    }

    companion object {
        fun scopeKeyFor(userId: String, isOfflineMode: Boolean): String =
            "${if (isOfflineMode) "offline" else "cloud"}_${userId.ifBlank { "unknown" }}"
    }
}

/**
 * Coordinates durable enqueue, per-battle-ID concurrency serialization, idempotent repository
 * execution, and automatic drain/retry of pending PvE battle rewards across restarts.
 */
class BattleRewardPersistenceCoordinator(
    private val store: PendingBattleRewardStore,
    private val executePersist: suspend (PendingBattleRewardRecord, PlayerProfile) -> BattleRewardPersistenceOutcome,
    private val onFirstTimeRecordedSideEffects: suspend (PendingBattleRewardRecord, BattleRewardPersistenceOutcome.Recorded, PlayerProfile) -> Unit = { _, _, _ -> },
) {
    private val perBattleLocks = ConcurrentHashMap<String, Mutex>()

    private fun lockFor(battleInstanceId: String): Mutex =
        perBattleLocks.computeIfAbsent(battleInstanceId) { Mutex() }

    /**
     * Durably queues [record] first, then attempts to persist it immediately.
     * Concurrent calls for the same [PendingBattleRewardRecord.battleInstanceId] serialize
     * cleanly, while distinct battle IDs proceed concurrently without blocking each other.
     */
    suspend fun submitAndPersist(
        record: PendingBattleRewardRecord,
        fallbackProfile: PlayerProfile,
    ): BattleRewardPersistenceOutcome {
        val queued = store.enqueue(record)
        if (!queued) {
            return BattleRewardPersistenceOutcome.RetryRequired(
                battleInstanceId = record.battleInstanceId,
                reason = "Could not durably queue pending battle reward.",
            )
        }
        return persistQueuedRecord(record.battleInstanceId, fallbackProfile)
    }

    /**
     * Attempts to persist a single already-queued record identified by [battleInstanceId].
     */
    suspend fun persistQueuedRecord(
        battleInstanceId: String,
        fallbackProfile: PlayerProfile,
    ): BattleRewardPersistenceOutcome {
        val lock = lockFor(battleInstanceId)
        return lock.withLock {
            val pending = store.get(battleInstanceId)
                ?: return@withLock BattleRewardPersistenceOutcome.AlreadyRecorded(
                    battleInstanceId = battleInstanceId,
                    message = "Battle reward already resolved.",
                )
            val outcome = try {
                executePersist(pending, fallbackProfile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                BattleRewardPersistenceOutcome.RetryRequired(
                    battleInstanceId = battleInstanceId,
                    reason = e.localizedMessage ?: "Transient battle reward write failure.",
                )
            }

            when (outcome) {
                is BattleRewardPersistenceOutcome.Recorded -> {
                    store.removeResolved(battleInstanceId)
                    runCatching {
                        onFirstTimeRecordedSideEffects(pending, outcome, fallbackProfile)
                    }
                    outcome
                }
                is BattleRewardPersistenceOutcome.AlreadyRecorded -> {
                    store.removeResolved(battleInstanceId)
                    outcome
                }
                is BattleRewardPersistenceOutcome.Rejected -> {
                    store.removeResolved(battleInstanceId)
                    outcome
                }
                is BattleRewardPersistenceOutcome.RetryRequired -> {
                    store.markAttemptFailed(battleInstanceId, outcome.reason)
                    BattleRewardPersistenceOutcome.QueuedForRetry(
                        battleInstanceId = battleInstanceId,
                        reason = outcome.reason,
                    )
                }
                is BattleRewardPersistenceOutcome.QueuedForRetry -> {
                    store.markAttemptFailed(battleInstanceId, outcome.reason)
                    outcome
                }
            }
        }
    }

    /**
     * Drains all durably stored pending rewards (e.g. after app restart, reconnect, or manual retry).
     */
    suspend fun drainPending(fallbackProfile: PlayerProfile): List<BattleRewardPersistenceOutcome> {
        val pending = store.listPending()
        if (pending.isEmpty()) return emptyList()
        return pending.map { record ->
            persistQueuedRecord(record.battleInstanceId, fallbackProfile)
        }
    }

    val pendingCount: StateFlow<Int> get() = store.pendingCount
}
