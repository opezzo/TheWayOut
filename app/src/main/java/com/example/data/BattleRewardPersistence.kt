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
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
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
 * Health status of the persisted pending battle reward queue.
 * Prevents silent conversion of malformed persisted JSON into an empty queue.
 */
sealed interface PendingBattleRewardQueueHealth {
    data object Healthy : PendingBattleRewardQueueHealth

    data class PartiallyRecovered(
        val recoveredCount: Int,
        val droppedMalformedCount: Int,
        val quarantined: Boolean,
        val reason: String,
    ) : PendingBattleRewardQueueHealth

    data class Corrupted(
        val quarantined: Boolean,
        val reason: String,
    ) : PendingBattleRewardQueueHealth
}

/**
 * Typed persistence exception surfaced when persisted pending battle reward queue data is
 * corrupt and cannot be safely recovered.
 */
class PendingBattleRewardQueueCorruptException(
    val scopeKey: String,
    val quarantined: Boolean,
    message: String,
) : IllegalStateException(message)

/**
 * Dedicated storage abstraction for pending PvE battle rewards, isolated from primary
 * offline save storage ("ranger_saga_offline_save_v1").
 */
interface PendingBattleRewardStorage {
    fun readQueueJson(scopeKey: String): String?
    fun writeQueueJson(scopeKey: String, json: String): Boolean

    fun readQuarantinedQueueJson(scopeKey: String): String? = null

    fun writeQuarantinedQueueJson(
        scopeKey: String,
        rawCorruptJson: String,
        reason: String,
    ): Boolean = false
}

/**
 * SharedPreferences-backed pending battle reward storage split by scope (Phase 1F-1):
 * - Cloud scopes (`cloud_*`) remain in "ranger_saga_pending_battle_rewards_v1" (eligible for
 *   Android backup/D2D so legitimate undelivered cloud rewards are not discarded).
 * - Offline scopes (`offline_*`) are stored in "ranger_saga_offline_pending_battle_rewards_v1"
 *   (excluded from Android cloud backup and D2D transfer alongside offline saves).
 *
 * Pre-existing offline pending queues stored in "ranger_saga_pending_battle_rewards_v1" are
 * safely migrated one-time on read: committed to the offline prefs file first, and removed from
 * the cloud prefs file only after commit() succeeds.
 */
class SharedPreferencesPendingBattleRewardStorage(context: Context) : PendingBattleRewardStorage {
    private val cloudPrefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val offlinePrefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(OFFLINE_PREFS_NAME, Context.MODE_PRIVATE)

    private fun prefsForScope(scopeKey: String): SharedPreferences =
        if (isOfflineScopeKey(scopeKey)) offlinePrefs else cloudPrefs

    override fun readQueueJson(scopeKey: String): String? {
        val key = keyForScope(scopeKey)
        if (!isOfflineScopeKey(scopeKey)) {
            return cloudPrefs.getString(key, null)
        }
        val existing = offlinePrefs.getString(key, null)
        if (existing != null) return existing

        // One-time safe compatibility migration from legacy shared prefs file.
        val legacyOffline = cloudPrefs.getString(key, null) ?: return null
        val committed = offlinePrefs.edit().putString(key, legacyOffline).commit()
        if (committed) {
            cloudPrefs.edit().remove(key).commit()
        }
        return legacyOffline
    }

    override fun writeQueueJson(scopeKey: String, json: String): Boolean {
        val key = keyForScope(scopeKey)
        val ok = prefsForScope(scopeKey).edit().putString(key, json).commit()
        if (ok && isOfflineScopeKey(scopeKey) && cloudPrefs.contains(key)) {
            cloudPrefs.edit().remove(key).commit()
        }
        return ok
    }

    override fun readQuarantinedQueueJson(scopeKey: String): String? =
        prefsForScope(scopeKey).getString(quarantineKeyForScope(scopeKey), null)

    override fun writeQuarantinedQueueJson(
        scopeKey: String,
        rawCorruptJson: String,
        reason: String,
    ): Boolean {
        val targetPrefs = prefsForScope(scopeKey)
        val primaryKey = quarantineKeyForScope(scopeKey)
        val reasonKey = quarantineReasonKeyForScope(scopeKey)
        val existing = targetPrefs.getString(primaryKey, null)
        if (existing == rawCorruptJson) {
            return true
        }
        return if (existing == null) {
            targetPrefs.edit()
                .putString(primaryKey, rawCorruptJson)
                .putString(reasonKey, reason)
                .commit()
        } else {
            // Preserve the original quarantined payload intact; archive subsequent corrupt snapshots separately.
            targetPrefs.edit()
                .putString(quarantineLatestKeyForScope(scopeKey), rawCorruptJson)
                .putString(quarantineLatestReasonKeyForScope(scopeKey), reason)
                .commit()
        }
    }

    companion object {
        const val PREFS_NAME = "ranger_saga_pending_battle_rewards_v1"
        const val OFFLINE_PREFS_NAME = "ranger_saga_offline_pending_battle_rewards_v1"

        fun isOfflineScopeKey(scopeKey: String): Boolean = scopeKey.startsWith("offline_")

        internal fun keyForScope(scopeKey: String): String = "pending_queue_$scopeKey"
        internal fun quarantineKeyForScope(scopeKey: String): String = "quarantined_queue_$scopeKey"
        internal fun quarantineReasonKeyForScope(scopeKey: String): String = "quarantined_reason_$scopeKey"
        internal fun quarantineLatestKeyForScope(scopeKey: String): String = "quarantined_queue_latest_$scopeKey"
        internal fun quarantineLatestReasonKeyForScope(scopeKey: String): String = "quarantined_reason_latest_$scopeKey"
    }
}

open class InMemoryPendingBattleRewardStorage : PendingBattleRewardStorage {
    private val store = ConcurrentHashMap<String, String>()
    private val quarantineStore = ConcurrentHashMap<String, String>()
    private val quarantineLatestStore = ConcurrentHashMap<String, String>()
    private val quarantineReasons = ConcurrentHashMap<String, String>()

    override fun readQueueJson(scopeKey: String): String? = store[scopeKey]

    override fun writeQueueJson(scopeKey: String, json: String): Boolean {
        store[scopeKey] = json
        return true
    }

    override fun readQuarantinedQueueJson(scopeKey: String): String? = quarantineStore[scopeKey]

    override fun writeQuarantinedQueueJson(
        scopeKey: String,
        rawCorruptJson: String,
        reason: String,
    ): Boolean {
        val existing = quarantineStore[scopeKey]
        if (existing == rawCorruptJson) return true
        if (existing == null) {
            quarantineStore[scopeKey] = rawCorruptJson
            quarantineReasons[scopeKey] = reason
        } else {
            quarantineLatestStore[scopeKey] = rawCorruptJson
            quarantineReasons["${scopeKey}_latest"] = reason
        }
        return true
    }

    fun readQuarantineReason(scopeKey: String): String? = quarantineReasons[scopeKey]
}

/**
 * Durable, mutex-protected queue of unconfirmed PvE battle rewards scoped to a single
 * user + mode (cloud vs offline). Never drops a record on transient failure or restart,
 * quarantines corrupt payloads safely, and rolls back failed queue mutations.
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
    private var unquarantinedCorruptRaw: String? = null
    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    private val _queueHealth = MutableStateFlow<PendingBattleRewardQueueHealth>(
        PendingBattleRewardQueueHealth.Healthy,
    )
    val queueHealth: StateFlow<PendingBattleRewardQueueHealth> = _queueHealth.asStateFlow()

    private val _lastPersistenceError = MutableStateFlow<String?>(null)
    val lastPersistenceError: StateFlow<String?> = _lastPersistenceError.asStateFlow()

    private fun ensureLoadedLocked() {
        if (loaded) return
        val raw = runCatching { storage.readQueueJson(scopeKey) }.getOrElse { err ->
            val reason = "Failed reading persisted pending battle reward queue: ${err.localizedMessage ?: err::class.simpleName}"
            _queueHealth.value = PendingBattleRewardQueueHealth.Corrupted(
                quarantined = false,
                reason = reason,
            )
            _lastPersistenceError.value = reason
            loaded = true
            _pendingCount.value = recordsById.size
            return
        }

        if (raw.isNullOrBlank()) {
            _queueHealth.value = PendingBattleRewardQueueHealth.Healthy
            loaded = true
            _pendingCount.value = 0
            return
        }

        val fullParseResult = runCatching {
            json.decodeFromString<PendingBattleRewardQueueSnapshot>(raw)
        }
        val parsedSnapshot = fullParseResult.getOrNull()
        if (parsedSnapshot != null && parsedSnapshot.records.all { isRecordValid(it) }) {
            recordsById.clear()
            parsedSnapshot.records.forEach { rec ->
                recordsById[rec.battleInstanceId] = rec
            }
            _queueHealth.value = PendingBattleRewardQueueHealth.Healthy
            loaded = true
            _pendingCount.value = recordsById.size
            return
        }

        // Corrupt or malformed queue payload detected: quarantine original raw payload first.
        val failureReason = fullParseResult.exceptionOrNull()?.let { err ->
            "Corrupt pending battle reward queue JSON: ${err.localizedMessage ?: err::class.simpleName}"
        } ?: "Pending battle reward queue contained malformed record(s) with blank identifiers."

        val quarantined = runCatching {
            storage.writeQuarantinedQueueJson(scopeKey, raw, failureReason)
        }.getOrDefault(false)

        // Attempt conservative partial recovery ONLY if top-level JSON object contains a valid
        // "records" array with individually verifiable PendingBattleRewardRecord entries.
        val partialRecovery = attemptConservativePartialRecovery(raw)
        if (partialRecovery != null && partialRecovery.validRecords.isNotEmpty()) {
            recordsById.clear()
            partialRecovery.validRecords.forEach { rec ->
                recordsById[rec.battleInstanceId] = rec
            }
            _queueHealth.value = PendingBattleRewardQueueHealth.PartiallyRecovered(
                recoveredCount = recordsById.size,
                droppedMalformedCount = partialRecovery.malformedCount,
                quarantined = quarantined,
                reason = failureReason,
            )
            _lastPersistenceError.value = failureReason
            if (quarantined) {
                // Safe to rewrite clean recovered queue because the original corrupt payload is quarantined.
                persistLocked()
            } else {
                // Quarantine failed: hold overwrite guard so primary storage's corrupt copy is never clobbered.
                unquarantinedCorruptRaw = raw
            }
        } else {
            // Fail closed: do NOT silently convert corrupt JSON into an empty healthy queue.
            recordsById.clear()
            _queueHealth.value = PendingBattleRewardQueueHealth.Corrupted(
                quarantined = quarantined,
                reason = failureReason,
            )
            _lastPersistenceError.value = failureReason
            if (!quarantined) {
                unquarantinedCorruptRaw = raw
            }
        }

        loaded = true
        _pendingCount.value = recordsById.size
    }

    private data class PartialRecoveryResult(
        val validRecords: List<PendingBattleRewardRecord>,
        val malformedCount: Int,
    )

    private fun isRecordValid(record: PendingBattleRewardRecord): Boolean =
        record.battleInstanceId.isNotBlank() && record.userId.isNotBlank()

    private fun attemptConservativePartialRecovery(raw: String): PartialRecoveryResult? {
        val rootElement = runCatching { json.parseToJsonElement(raw) }.getOrNull() ?: return null
        val rootObject = rootElement as? JsonObject ?: return null
        val recordsElement = rootObject["records"] as? JsonArray ?: return null
        val valid = ArrayList<PendingBattleRewardRecord>()
        var malformed = 0
        for (element in recordsElement) {
            val decoded = runCatching {
                json.decodeFromJsonElement(PendingBattleRewardRecord.serializer(), element)
            }.getOrNull()
            if (decoded != null && isRecordValid(decoded)) {
                valid.add(decoded)
            } else {
                malformed++
            }
        }
        return PartialRecoveryResult(validRecords = valid, malformedCount = malformed)
    }

    private fun ensureCorruptPayloadQuarantinedBeforeWriteLocked(): Boolean {
        val pendingCorrupt = unquarantinedCorruptRaw ?: return true
        val quarantined = runCatching {
            storage.writeQuarantinedQueueJson(
                scopeKey = scopeKey,
                rawCorruptJson = pendingCorrupt,
                reason = _lastPersistenceError.value ?: "Quarantining corrupt pending queue before write.",
            )
        }.getOrDefault(false)
        if (quarantined) {
            unquarantinedCorruptRaw = null
            when (val health = _queueHealth.value) {
                is PendingBattleRewardQueueHealth.Corrupted ->
                    _queueHealth.value = health.copy(quarantined = true)
                is PendingBattleRewardQueueHealth.PartiallyRecovered ->
                    _queueHealth.value = health.copy(quarantined = true)
                PendingBattleRewardQueueHealth.Healthy -> Unit
            }
            return true
        }
        _lastPersistenceError.value =
            "Refused to overwrite unquarantined corrupt pending battle reward queue for scope '$scopeKey'."
        return false
    }

    private fun persistLocked(): Boolean {
        if (!ensureCorruptPayloadQuarantinedBeforeWriteLocked()) {
            _pendingCount.value = recordsById.size
            return false
        }
        val payload = json.encodeToString(
            PendingBattleRewardQueueSnapshot(records = recordsById.values.toList()),
        )
        val ok = runCatching { storage.writeQueueJson(scopeKey, payload) }.getOrElse { err ->
            _lastPersistenceError.value =
                "Pending battle reward storage write threw: ${err.localizedMessage ?: err::class.simpleName}"
            false
        }
        if (!ok && _lastPersistenceError.value.isNullOrBlank()) {
            _lastPersistenceError.value = "Pending battle reward storage write returned false for scope '$scopeKey'."
        }
        _pendingCount.value = recordsById.size
        return ok
    }

    /**
     * Durably persists [record] before returning. Idempotent by [PendingBattleRewardRecord.battleInstanceId].
     * Refuses to overwrite primary storage if a corrupt queue payload has not been safely quarantined.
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

    /**
     * Returns all pending records or throws [PendingBattleRewardQueueCorruptException] when
     * persisted queue data is corrupt and could not be recovered.
     */
    suspend fun listPendingOrThrow(): List<PendingBattleRewardRecord> = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            val health = _queueHealth.value
            if (health is PendingBattleRewardQueueHealth.Corrupted) {
                throw PendingBattleRewardQueueCorruptException(
                    scopeKey = scopeKey,
                    quarantined = health.quarantined,
                    message = health.reason,
                )
            }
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

    /**
     * Records a failed persistence attempt for [battleInstanceId].
     * Returns `true` if persisted durably, `false` if storage write failed (rolling back
     * in-memory attempt metadata while keeping the pending record intact).
     */
    suspend fun markAttemptFailed(battleInstanceId: String, reason: String): Boolean = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            val existing = recordsById[battleInstanceId] ?: return@withLock false
            recordsById[battleInstanceId] = existing.copy(
                attemptCount = existing.attemptCount + 1,
                lastError = reason,
            )
            val ok = persistLocked()
            if (!ok) {
                recordsById[battleInstanceId] = existing
                _pendingCount.value = recordsById.size
                _lastPersistenceError.value =
                    "Failed to persist attempt failure metadata for battle '$battleInstanceId'."
            }
            ok
        }
    }

    /**
     * Removes a resolved [battleInstanceId] from the durable pending queue.
     * Returns `true` if removed and persisted (or already absent), `false` if storage persistence
     * failed (rolling back the in-memory removal so memory and disk stay consistent).
     */
    suspend fun removeResolved(battleInstanceId: String): Boolean = withContext(ioDispatcher) {
        mutex.withLock {
            ensureLoadedLocked()
            if (!recordsById.containsKey(battleInstanceId)) {
                return@withLock true
            }
            val backupOrder = LinkedHashMap(recordsById)
            recordsById.remove(battleInstanceId)
            val ok = persistLocked()
            if (!ok) {
                recordsById.clear()
                recordsById.putAll(backupOrder)
                _pendingCount.value = recordsById.size
                _lastPersistenceError.value =
                    "Failed to persist removal of resolved battle '$battleInstanceId'; restored in-memory record."
            }
            ok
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
                reason = store.lastPersistenceError.value
                    ?: "Could not durably queue pending battle reward.",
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
                    val removed = store.removeResolved(battleInstanceId)
                    runCatching {
                        onFirstTimeRecordedSideEffects(pending, outcome, fallbackProfile)
                    }
                    if (!removed) {
                        // Reward is durably persisted & idempotently recorded in the ledger;
                        // record stays in queue (rolled back by removeResolved) for safe idempotent cleanup.
                        outcome
                    } else {
                        outcome
                    }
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
                    val persistedFailure = store.markAttemptFailed(battleInstanceId, outcome.reason)
                    val reason = if (persistedFailure) {
                        outcome.reason
                    } else {
                        "${outcome.reason} (Queue retry metadata write also failed; record retained in memory.)"
                    }
                    BattleRewardPersistenceOutcome.QueuedForRetry(
                        battleInstanceId = battleInstanceId,
                        reason = reason,
                    )
                }
                is BattleRewardPersistenceOutcome.QueuedForRetry -> {
                    val persistedFailure = store.markAttemptFailed(battleInstanceId, outcome.reason)
                    if (persistedFailure) {
                        outcome
                    } else {
                        outcome.copy(
                            reason = "${outcome.reason} (Queue retry metadata write also failed; record retained in memory.)",
                        )
                    }
                }
            }
        }
    }

    /**
     * Drains all durably stored pending rewards (e.g. after app restart, reconnect, or manual retry).
     * Surfaces a typed [BattleRewardPersistenceOutcome.RetryRequired] outcome if the persisted
     * queue is corrupt so corruption is never mistaken for an empty healthy queue.
     */
    suspend fun drainPending(fallbackProfile: PlayerProfile): List<BattleRewardPersistenceOutcome> {
        val pending = store.listPending()
        val health = store.queueHealth.value
        if (pending.isEmpty()) {
            return if (health is PendingBattleRewardQueueHealth.Corrupted) {
                listOf(
                    BattleRewardPersistenceOutcome.RetryRequired(
                        battleInstanceId = CORRUPT_QUEUE_SENTINEL_ID,
                        reason = health.reason,
                    ),
                )
            } else {
                emptyList()
            }
        }
        return pending.map { record ->
            persistQueuedRecord(record.battleInstanceId, fallbackProfile)
        }
    }

    val pendingCount: StateFlow<Int> get() = store.pendingCount
    val queueHealth: StateFlow<PendingBattleRewardQueueHealth> get() = store.queueHealth
    val lastPersistenceError: StateFlow<String?> get() = store.lastPersistenceError

    companion object {
        const val CORRUPT_QUEUE_SENTINEL_ID = "pending_battle_reward_queue_corrupt"
    }
}
