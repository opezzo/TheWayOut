package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.io.IOException
import java.security.MessageDigest

/**
 * Storage key registry for Ranger Saga offline persistence.
 *
 * Preserves the original SharedPreferences file name ("ranger_saga_offline_save_v1"),
 * legacy save payload key ("offline_save_payload"), and offline session flag
 * ("offline_session_active") for full backward compatibility with existing player installs.
 */
object OfflineSaveKeys {
    const val PREFS_NAME = "ranger_saga_offline_save_v1"
    const val KEY_SAVE_JSON = "offline_save_payload"
    const val KEY_OFFLINE_SESSION_ACTIVE = "offline_session_active"

    const val KEY_SLOT_A = "offline_save_slot_a"
    const val KEY_SLOT_B = "offline_save_slot_b"
    const val KEY_ACTIVE_SLOT = "offline_save_active_slot"
    const val KEY_LAST_GENERATION = "offline_save_last_generation"

    const val KEY_QUARANTINE_SLOT_A = "offline_save_quarantine_slot_a"
    const val KEY_QUARANTINE_SLOT_B = "offline_save_quarantine_slot_b"
    const val KEY_QUARANTINE_LEGACY = "offline_save_quarantine_legacy"
    const val KEY_QUARANTINE_META = "offline_save_quarantine_meta"
    const val KEY_QUARANTINE_HISTORY = "offline_save_quarantine_history"

    const val MAX_QUARANTINE_HISTORY_ENTRIES = 4

    const val CURRENT_FORMAT_VERSION = 2
    const val LEGACY_FORMAT_VERSION = 1
    const val CHECKSUM_ALGORITHM_SHA256 = "SHA-256"
}

/**
 * Physical alternating storage slot used for resilient dual-slot persistence.
 */
enum class OfflineSaveSlot(
    val id: String,
    val storageKey: String,
    val quarantineKey: String,
) {
    A("A", OfflineSaveKeys.KEY_SLOT_A, OfflineSaveKeys.KEY_QUARANTINE_SLOT_A),
    B("B", OfflineSaveKeys.KEY_SLOT_B, OfflineSaveKeys.KEY_QUARANTINE_SLOT_B),
    ;

    fun alternate(): OfflineSaveSlot = if (this == A) B else A

    companion object {
        fun fromIdOrNull(id: String?): OfflineSaveSlot? = when (id) {
            "A" -> A
            "B" -> B
            else -> null
        }
    }
}

/**
 * Versioned, checksummed save envelope persisted in dual alternating slots.
 */
@Serializable
data class OfflineSaveEnvelope(
    val formatVersion: Int = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
    val generation: Long,
    val slot: String,
    val savedAtEpochMs: Long,
    val checksumAlgorithm: String = OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256,
    val payloadSha256: String,
    val payloadJson: String,
)

/**
 * Metadata recorded alongside quarantined corrupted payloads for diagnostics and recovery.
 */
@Serializable
data class OfflineSaveQuarantineRecord(
    val quarantinedAtEpochMs: Long,
    val reason: String,
    val entries: Map<String, String> = emptyMap(),
)

/**
 * Bounded archive entry used when a distinct corruption payload arrives for a slot that
 * already has a preserved primary quarantine record, preventing overwrites and unbounded growth.
 */
@Serializable
data class OfflineSaveQuarantineHistoryEntry(
    val quarantineKey: String,
    val payloadSha256: String,
    val quarantinedAtEpochMs: Long,
    val reason: String,
    val rawPayload: String,
)

@Serializable
data class OfflineSaveQuarantineHistory(
    val entries: List<OfflineSaveQuarantineHistoryEntry> = emptyList(),
)

/**
 * Explicit recovery and persistence state exposed by [OfflineGameRepository].
 */
sealed class OfflineSaveRecoveryState {
    /** Storage contained no existing dual-slot or legacy save; a fresh profile was initialized. */
    data object NoExistingSave : OfflineSaveRecoveryState()

    /** The newest valid save loaded cleanly (including clean legacy migration). */
    data class LoadedValidCurrent(
        val slot: OfflineSaveSlot,
        val generation: Long,
        val migratedFromLegacy: Boolean = false,
        val olderSlotWasCorrupt: Boolean = false,
        val metadataUpdateFailed: Boolean = false,
        val legacyCleanupFailed: Boolean = false,
        val quarantineFailed: Boolean = false,
        val quarantineFailureReason: String? = null,
        val reconciliationWarning: String? = null,
    ) : OfflineSaveRecoveryState()

    /** The newest slot was corrupt, so progression was recovered from the previous valid slot. */
    data class RecoveredFromBackup(
        val recoveredSlot: OfflineSaveSlot,
        val recoveredGeneration: Long,
        val damagedSlot: OfflineSaveSlot,
        val reason: String,
        val quarantineFailed: Boolean = false,
        val quarantineFailureReason: String? = null,
        val reconciliationWarning: String? = null,
    ) : OfflineSaveRecoveryState()

    /** All available save data is corrupt. Original payloads are quarantined and never overwritten. */
    data class CorruptedAllSlots(
        val reason: String,
        val quarantinedKeys: Set<String>,
        val quarantineFailed: Boolean = false,
        val quarantineFailureReason: String? = null,
    ) : OfflineSaveRecoveryState()

    /** A synchronous write or read-back validation failed. Last known-good save remains intact. */
    data class WriteFailed(
        val targetSlot: OfflineSaveSlot,
        val attemptedGeneration: Long,
        val reason: String,
        val lastKnownGoodSlot: OfflineSaveSlot?,
        val lastKnownGoodGeneration: Long,
    ) : OfflineSaveRecoveryState()

    /** A save written by a newer unsupported format version was detected and preserved untouched. */
    data class UnsupportedVersion(
        val foundVersion: Int,
        val maxSupportedVersion: Int,
        val affectedSlots: Set<OfflineSaveSlot>,
    ) : OfflineSaveRecoveryState()
}

class OfflineSaveCorruptionException(
    val recoveryState: OfflineSaveRecoveryState.CorruptedAllSlots,
    message: String,
) : IllegalStateException(message)

class OfflineSaveUnsupportedVersionException(
    val recoveryState: OfflineSaveRecoveryState.UnsupportedVersion,
    message: String,
) : IllegalStateException(message)

class OfflineSaveWriteException(
    val recoveryState: OfflineSaveRecoveryState.WriteFailed,
    message: String,
    cause: Throwable? = null,
) : IOException(message, cause)

/**
 * Explicit domain rejection exception for PvE battle reward preconditions in offline mode.
 * Extends [IllegalStateException] for source compatibility while allowing explicit exception-type
 * classification in Phase 1B without substring matching on exception messages.
 */
class OfflineBattleRewardDomainRejectedException(
    message: String,
) : IllegalStateException(message)

/**
 * Backward-compatible single-payload storage interface preserved for existing callers and tests.
 */
interface OfflineStorage {
    fun readStateJson(): String?
    fun writeStateJson(json: String)
}

/**
 * Extended synchronous key-value storage contract enabling atomic dual-slot persistence,
 * read-back verification, legacy migration, and corruption quarantine.
 */
interface KeyValueOfflineStorage : OfflineStorage {
    fun readKey(key: String): String?
    fun writeKeySync(key: String, value: String): Boolean
    fun writeBatchSync(updates: Map<String, String?>): Boolean
    fun removeKeySync(key: String): Boolean
    fun allKeys(): Set<String>
}

/**
 * Marker interface for real disk-backed offline storage implementations so [OfflineGameRepository]
 * automatically routes all storage I/O onto [kotlinx.coroutines.Dispatchers.IO].
 */
interface DiskBackedOfflineStorage : KeyValueOfflineStorage

/**
 * Legacy Android [SharedPreferences]-backed offline save storage ("ranger_saga_offline_save_v1").
 *
 * Retained in Phase 1F-2 as the read-only migration source for existing installs and for legacy
 * compatibility tests. Uses synchronous [SharedPreferences.Editor.commit] for all writes.
 */
class SharedPreferencesOfflineStorage(context: Context) : DiskBackedOfflineStorage {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun readKey(key: String): String? = prefs.getString(key, null)

    override fun writeKeySync(key: String, value: String): Boolean =
        prefs.edit().putString(key, value).commit()

    override fun writeBatchSync(updates: Map<String, String?>): Boolean {
        val editor = prefs.edit()
        for ((key, value) in updates) {
            if (value == null) {
                editor.remove(key)
            } else {
                editor.putString(key, value)
            }
        }
        return editor.commit()
    }

    override fun removeKeySync(key: String): Boolean =
        prefs.edit().remove(key).commit()

    override fun allKeys(): Set<String> = prefs.all.keys.toSet()

    override fun readStateJson(): String? {
        val legacy = prefs.getString(KEY_SAVE_JSON, null)
        if (legacy != null) return OfflineSaveIntegrity.unwrapLegacyPayloadIfEnvelope(legacy)
        return OfflineSaveIntegrity.extractLatestValidPayload(
            rawA = prefs.getString(OfflineSaveKeys.KEY_SLOT_A, null),
            rawB = prefs.getString(OfflineSaveKeys.KEY_SLOT_B, null),
        )
    }

    override fun writeStateJson(json: String) {
        val committed = writeBatchSync(
            mapOf(
                KEY_SAVE_JSON to json,
                OfflineSaveKeys.KEY_SLOT_A to null,
                OfflineSaveKeys.KEY_SLOT_B to null,
                OfflineSaveKeys.KEY_ACTIVE_SLOT to null,
                OfflineSaveKeys.KEY_LAST_GENERATION to null,
            ),
        )
        if (!committed) {
            throw IOException("SharedPreferences commit() failed while writing legacy offline save payload.")
        }
    }

    companion object {
        const val PREFS_NAME = OfflineSaveKeys.PREFS_NAME
        const val KEY_SAVE_JSON = OfflineSaveKeys.KEY_SAVE_JSON
        const val KEY_OFFLINE_SESSION_ACTIVE = OfflineSaveKeys.KEY_OFFLINE_SESSION_ACTIVE

        fun isOfflineSessionActive(context: Context): Boolean =
            OfflineSessionPreferences.isOfflineSessionActive(context)

        fun setOfflineSessionActive(context: Context, active: Boolean) {
            OfflineSessionPreferences.setOfflineSessionActive(context, active)
        }
    }
}

/**
 * Thread-safe in-memory key-value offline storage supporting full dual-slot persistence
 * and legacy compatibility for unit tests. Methods are `open` to support deterministic
 * fault injection in storage resilience tests.
 */
open class InMemoryOfflineStorage : KeyValueOfflineStorage {
    private val lock = Any()
    private val store = LinkedHashMap<String, String>()

    override fun readKey(key: String): String? = synchronized(lock) { store[key] }

    override fun writeKeySync(key: String, value: String): Boolean {
        synchronized(lock) {
            store[key] = value
        }
        return true
    }

    override fun writeBatchSync(updates: Map<String, String?>): Boolean {
        synchronized(lock) {
            for ((key, value) in updates) {
                if (value == null) {
                    store.remove(key)
                } else {
                    store[key] = value
                }
            }
        }
        return true
    }

    override fun removeKeySync(key: String): Boolean {
        synchronized(lock) {
            store.remove(key)
        }
        return true
    }

    override fun allKeys(): Set<String> = synchronized(lock) { store.keys.toSet() }

    /**
     * Snapshot copy of all raw key-value entries for test assertions.
     */
    fun rawSnapshot(): Map<String, String> = synchronized(lock) { LinkedHashMap(store) }

    override fun readStateJson(): String? = synchronized(lock) {
        val legacy = store[OfflineSaveKeys.KEY_SAVE_JSON]
        if (legacy != null) return@synchronized OfflineSaveIntegrity.unwrapLegacyPayloadIfEnvelope(legacy)
        OfflineSaveIntegrity.extractLatestValidPayload(
            rawA = store[OfflineSaveKeys.KEY_SLOT_A],
            rawB = store[OfflineSaveKeys.KEY_SLOT_B],
        )
    }

    override fun writeStateJson(json: String) {
        val committed = writeBatchSync(
            mapOf(
                OfflineSaveKeys.KEY_SAVE_JSON to json,
                OfflineSaveKeys.KEY_SLOT_A to null,
                OfflineSaveKeys.KEY_SLOT_B to null,
                OfflineSaveKeys.KEY_ACTIVE_SLOT to null,
                OfflineSaveKeys.KEY_LAST_GENERATION to null,
            ),
        )
        if (!committed) {
            throw IOException("InMemoryOfflineStorage commit failed.")
        }
    }
}

/**
 * Cryptographic checksum and envelope inspection helpers shared by storage and engine layers.
 */
object OfflineSaveIntegrity {
    private val envelopeJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sha256Hex(content: String): String {
        val digest = MessageDigest.getInstance(OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256)
            .digest(content.toByteArray(Charsets.UTF_8))
        val chars = CharArray(digest.size * 2)
        val hexDigits = "0123456789abcdef"
        for (i in digest.indices) {
            val v = digest[i].toInt() and 0xFF
            chars[i * 2] = hexDigits[v ushr 4]
            chars[i * 2 + 1] = hexDigits[v and 0x0F]
        }
        return String(chars)
    }

    fun encodeEnvelope(envelope: OfflineSaveEnvelope): String =
        envelopeJson.encodeToString(envelope)

    fun decodeEnvelopeOrNull(raw: String): OfflineSaveEnvelope? =
        runCatching { envelopeJson.decodeFromString<OfflineSaveEnvelope>(raw) }.getOrNull()

    fun peekFormatVersion(raw: String): Int? = runCatching {
        val root = envelopeJson.parseToJsonElement(raw) as? JsonObject ?: return null
        root["formatVersion"]?.jsonPrimitive?.intOrNull
    }.getOrNull()

    fun peekGeneration(raw: String): Long? = runCatching {
        val root = envelopeJson.parseToJsonElement(raw) as? JsonObject ?: return null
        root["generation"]?.jsonPrimitive?.longOrNull
    }.getOrNull()

    fun isStructurallyValidSnapshotObject(payloadJson: String): Boolean = runCatching {
        val root = envelopeJson.parseToJsonElement(payloadJson) as? JsonObject ?: return false
        root["profile"] is JsonObject && root.containsKey("rangers") && root.containsKey("zords")
    }.getOrDefault(false)

    fun unwrapLegacyPayloadIfEnvelope(raw: String): String {
        val env = decodeEnvelopeOrNull(raw) ?: return raw
        if (env.formatVersion == OfflineSaveKeys.CURRENT_FORMAT_VERSION &&
            env.checksumAlgorithm == OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256 &&
            env.payloadSha256.equals(sha256Hex(env.payloadJson), ignoreCase = true)
        ) {
            return env.payloadJson
        }
        return raw
    }

    fun extractLatestValidPayload(rawA: String?, rawB: String?): String? {
        val envA = rawA?.let { decodeEnvelopeOrNull(it) }?.takeIf { isValidEnvelopeStructure(it) }
        val envB = rawB?.let { decodeEnvelopeOrNull(it) }?.takeIf { isValidEnvelopeStructure(it) }
        val chosen = when {
            envA != null && envB != null -> if (envB.generation > envA.generation) envB else envA
            envA != null -> envA
            envB != null -> envB
            else -> null
        }
        return chosen?.payloadJson
    }

    private fun isValidEnvelopeStructure(envelope: OfflineSaveEnvelope): Boolean =
        envelope.formatVersion == OfflineSaveKeys.CURRENT_FORMAT_VERSION &&
            envelope.generation >= 1L &&
            envelope.checksumAlgorithm == OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256 &&
            envelope.payloadSha256.equals(sha256Hex(envelope.payloadJson), ignoreCase = true)
}

/**
 * Dual-slot, checksum-verified, fail-closed persistence engine for Ranger Saga offline saves.
 *
 * Authoritative Transaction Rule:
 * - Step 1 (target inactive slot commit) + Step 2 (read-back checksum & envelope verification)
 *   is the single authoritative commit point.
 * - Once Step 2 passes, the new generation is authoritatively durable on disk and is never
 *   reported as a failed save even if Step 3 metadata hints or legacy cleanup fail; a process
 *   interruption between Step 2 and Step 3 produces the exact same recovery outcome as a
 *   completed save (highest valid generation wins, metadata hints heal on next load/write).
 * - Never overwrites the last known-good slot during a write (strict A/B alternation).
 * - Never reuses a corrupted slot whose contents have not yet been durably quarantined.
 * - Preserves existing quarantine evidence without overwriting prior records, bounded via
 *   deduplicated history retention.
 */
internal class OfflineSavePersistenceEngine<T : Any>(
    private val storage: OfflineStorage,
    private val encodeSnapshot: (T) -> String,
    private val decodeSnapshot: (String) -> T,
    private val validateSnapshotSemantics: (T) -> Boolean,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
) {
    private val quarantineJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private var lastKnownGoodSlot: OfflineSaveSlot? = null
    private var currentGeneration: Long = 0L
    private var failClosedState: OfflineSaveRecoveryState? = null

    /**
     * Tracks corrupted slots whose raw payload failed to quarantine on load.
     * Prevents any subsequent write from reusing and destroying the slot until quarantine succeeds.
     */
    private val unquarantinedCorruptSlots = LinkedHashMap<OfflineSaveSlot, Pair<String, String>>()

    sealed class LoadResult<out T : Any> {
        data object NoExistingSave : LoadResult<Nothing>()

        data class Loaded<T : Any>(
            val snapshot: T,
            val slot: OfflineSaveSlot,
            val generation: Long,
            val recoveryState: OfflineSaveRecoveryState,
        ) : LoadResult<T>()

        data class LegacyMigrationNeeded<T : Any>(
            val snapshot: T,
            val rawLegacyJson: String,
        ) : LoadResult<T>()

        data class Corrupted(
            val state: OfflineSaveRecoveryState.CorruptedAllSlots,
        ) : LoadResult<Nothing>()

        data class UnsupportedVersion(
            val state: OfflineSaveRecoveryState.UnsupportedVersion,
        ) : LoadResult<Nothing>()
    }

    data class WriteResult(
        val slot: OfflineSaveSlot,
        val generation: Long,
        val metadataUpdated: Boolean = true,
        val legacyCleanupSucceeded: Boolean = true,
    )

    private data class QuarantineWriteResult(
        val succeeded: Boolean,
        val quarantinedKeys: Set<String>,
        val failureReason: String? = null,
    )

    private sealed class SlotValidation<out T : Any> {
        data object Empty : SlotValidation<Nothing>()
        data class Valid<T : Any>(
            val slot: OfflineSaveSlot,
            val envelope: OfflineSaveEnvelope,
            val snapshot: T,
        ) : SlotValidation<T>()

        data class UnsupportedVersion(
            val slot: OfflineSaveSlot,
            val raw: String,
            val foundVersion: Int,
        ) : SlotValidation<Nothing>()

        data class Corrupt(
            val slot: OfflineSaveSlot,
            val raw: String,
            val reason: String,
            val generationHint: Long?,
        ) : SlotValidation<Nothing>()
    }

    fun load(): LoadResult<T> {
        val kv = storage as? KeyValueOfflineStorage
        return if (kv != null) {
            loadDualSlot(kv)
        } else {
            loadLegacySingleSlotFallback(storage)
        }
    }

    fun write(
        snapshot: T,
        removeLegacyAfterVerified: Boolean = false,
    ): WriteResult {
        when (val blocked = failClosedState) {
            is OfflineSaveRecoveryState.CorruptedAllSlots -> {
                throw OfflineSaveCorruptionException(
                    recoveryState = blocked,
                    message = "Refusing to overwrite quarantined corrupt offline save: ${blocked.reason}",
                )
            }
            is OfflineSaveRecoveryState.UnsupportedVersion -> {
                throw OfflineSaveUnsupportedVersionException(
                    recoveryState = blocked,
                    message = "Refusing to overwrite unsupported offline save format v${blocked.foundVersion}.",
                )
            }
            else -> Unit
        }

        val kv = storage as? KeyValueOfflineStorage
        return if (kv != null) {
            writeDualSlot(kv, snapshot, removeLegacyAfterVerified)
        } else {
            writeLegacySingleSlotFallback(storage, snapshot)
        }
    }

    /**
     * Pure read-only inspection of current storage without mutating engine state, writing
     * metadata hints, cleaning up legacy payloads, or quarantining damaged slots.
     * Used by offline save export and import preview so inspection never alters active saves.
     */
    fun inspectSnapshotReadOnly(): LoadResult<T> {
        val kv = storage as? KeyValueOfflineStorage
        if (kv == null) {
            val raw = storage.readStateJson() ?: return LoadResult.NoExistingSave
            if (raw.isBlank()) {
                return LoadResult.Corrupted(
                    OfflineSaveRecoveryState.CorruptedAllSlots(
                        reason = "Single-slot offline storage payload is blank",
                        quarantinedKeys = emptySet(),
                    ),
                )
            }
            val version = OfflineSaveIntegrity.peekFormatVersion(raw)
            if (version != null && version > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
                return LoadResult.UnsupportedVersion(
                    OfflineSaveRecoveryState.UnsupportedVersion(
                        foundVersion = version,
                        maxSupportedVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                        affectedSlots = setOf(OfflineSaveSlot.A),
                    ),
                )
            }
            val asEnv = validateSlot(OfflineSaveSlot.A, raw)
            if (asEnv is SlotValidation.Valid) {
                return LoadResult.Loaded(
                    snapshot = asEnv.snapshot,
                    slot = OfflineSaveSlot.A,
                    generation = asEnv.envelope.generation,
                    recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                        slot = OfflineSaveSlot.A,
                        generation = asEnv.envelope.generation,
                    ),
                )
            }
            val asLegacy = parseLegacySnapshotOrNull(raw)
            if (asLegacy != null) {
                return LoadResult.LegacyMigrationNeeded(asLegacy, raw)
            }
            return LoadResult.Corrupted(
                OfflineSaveRecoveryState.CorruptedAllSlots(
                    reason = "Single-slot offline storage payload failed validation",
                    quarantinedKeys = emptySet(),
                ),
            )
        }

        val rawA = kv.readKey(OfflineSaveKeys.KEY_SLOT_A)
        val rawB = kv.readKey(OfflineSaveKeys.KEY_SLOT_B)
        val activeHint = OfflineSaveSlot.fromIdOrNull(kv.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        val rawLegacy = kv.readKey(OfflineSaveKeys.KEY_SAVE_JSON)

        val valA = validateSlot(OfflineSaveSlot.A, rawA)
        val valB = validateSlot(OfflineSaveSlot.B, rawB)

        val unsupportedSlots = buildSet {
            if (valA is SlotValidation.UnsupportedVersion) add(OfflineSaveSlot.A)
            if (valB is SlotValidation.UnsupportedVersion) add(OfflineSaveSlot.B)
        }
        if (unsupportedSlots.isNotEmpty()) {
            val highestFound = maxOf(
                (valA as? SlotValidation.UnsupportedVersion)?.foundVersion ?: 0,
                (valB as? SlotValidation.UnsupportedVersion)?.foundVersion ?: 0,
            )
            return LoadResult.UnsupportedVersion(
                OfflineSaveRecoveryState.UnsupportedVersion(
                    foundVersion = highestFound,
                    maxSupportedVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                    affectedSlots = unsupportedSlots,
                ),
            )
        }

        if (valA is SlotValidation.Valid && valB is SlotValidation.Valid) {
            val winner = when {
                valB.envelope.generation > valA.envelope.generation -> valB
                valA.envelope.generation > valB.envelope.generation -> valA
                activeHint == OfflineSaveSlot.B -> valB
                else -> valA
            }
            return LoadResult.Loaded(
                snapshot = winner.snapshot,
                slot = winner.slot,
                generation = winner.envelope.generation,
                recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = winner.slot,
                    generation = winner.envelope.generation,
                ),
            )
        }

        if (valA is SlotValidation.Valid) {
            return LoadResult.Loaded(
                snapshot = valA.snapshot,
                slot = OfflineSaveSlot.A,
                generation = valA.envelope.generation,
                recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = OfflineSaveSlot.A,
                    generation = valA.envelope.generation,
                ),
            )
        }

        if (valB is SlotValidation.Valid) {
            return LoadResult.Loaded(
                snapshot = valB.snapshot,
                slot = OfflineSaveSlot.B,
                generation = valB.envelope.generation,
                recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = OfflineSaveSlot.B,
                    generation = valB.envelope.generation,
                ),
            )
        }

        if (rawLegacy != null) {
            val legacyVersion = OfflineSaveIntegrity.peekFormatVersion(rawLegacy)
            if (legacyVersion != null && legacyVersion > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
                return LoadResult.UnsupportedVersion(
                    OfflineSaveRecoveryState.UnsupportedVersion(
                        foundVersion = legacyVersion,
                        maxSupportedVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                        affectedSlots = emptySet(),
                    ),
                )
            }
            val parsedLegacy = parseLegacySnapshotOrNull(rawLegacy)
            if (parsedLegacy != null) {
                return LoadResult.LegacyMigrationNeeded(parsedLegacy, rawLegacy)
            }
            return LoadResult.Corrupted(
                OfflineSaveRecoveryState.CorruptedAllSlots(
                    reason = "Legacy save payload failed validation",
                    quarantinedKeys = emptySet(),
                ),
            )
        }

        val corruptDualSlots = listOfNotNull(
            valA as? SlotValidation.Corrupt,
            valB as? SlotValidation.Corrupt,
        )
        if (corruptDualSlots.isNotEmpty()) {
            return LoadResult.Corrupted(
                OfflineSaveRecoveryState.CorruptedAllSlots(
                    reason = corruptDualSlots.joinToString("; ") { "Slot ${it.slot.id}: ${it.reason}" },
                    quarantinedKeys = emptySet(),
                ),
            )
        }

        return LoadResult.NoExistingSave
    }

    /**
     * Atomically commits an explicitly user-confirmed imported offline save using dual-slot
     * alternation and mandatory read-back verification.
     *
     * Never silently overwrites [OfflineSaveRecoveryState.UnsupportedVersion] saves on disk.
     * Can restore over previously quarantined [OfflineSaveRecoveryState.CorruptedAllSlots]
     * state, and leaves [lastKnownGoodSlot] untouched if any write or read-back check fails.
     */
    fun importSnapshot(
        snapshot: T,
        extraGenerationFloor: Long = 0L,
    ): WriteResult {
        if (lastKnownGoodSlot == null && failClosedState == null) {
            when (val preCheck = inspectSnapshotReadOnly()) {
                is LoadResult.Loaded -> {
                    lastKnownGoodSlot = preCheck.slot
                    currentGeneration = maxOf(currentGeneration, preCheck.generation)
                }
                is LoadResult.UnsupportedVersion -> {
                    throw OfflineSaveUnsupportedVersionException(
                        recoveryState = preCheck.state,
                        message = "Refusing to overwrite unsupported offline save format v${preCheck.state.foundVersion}.",
                    )
                }
                else -> Unit
            }
        }

        val blocked = failClosedState
        if (blocked is OfflineSaveRecoveryState.UnsupportedVersion) {
            throw OfflineSaveUnsupportedVersionException(
                recoveryState = blocked,
                message = "Refusing to overwrite unsupported offline save format v${blocked.foundVersion}.",
            )
        }

        val kv = storage as? KeyValueOfflineStorage
        val result = if (kv != null) {
            writeDualSlot(
                kv = kv,
                snapshot = snapshot,
                removeLegacyAfterVerified = false,
                extraGenerationFloor = extraGenerationFloor,
            )
        } else {
            writeLegacySingleSlotFallback(storage, snapshot)
        }
        failClosedState = null
        return result
    }

    private fun loadDualSlot(kv: KeyValueOfflineStorage): LoadResult<T> {
        unquarantinedCorruptSlots.clear()
        val rawA = kv.readKey(OfflineSaveKeys.KEY_SLOT_A)
        val rawB = kv.readKey(OfflineSaveKeys.KEY_SLOT_B)
        val activeHint = OfflineSaveSlot.fromIdOrNull(kv.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        val lastGenHint = safeGenerationHint(kv.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)?.toLongOrNull())
        val rawLegacy = kv.readKey(OfflineSaveKeys.KEY_SAVE_JSON)

        val valA = validateSlot(OfflineSaveSlot.A, rawA)
        val valB = validateSlot(OfflineSaveSlot.B, rawB)

        // 1. Unsupported future format version in any slot -> fail closed and preserve untouched.
        val unsupportedSlots = buildSet {
            if (valA is SlotValidation.UnsupportedVersion) add(OfflineSaveSlot.A)
            if (valB is SlotValidation.UnsupportedVersion) add(OfflineSaveSlot.B)
        }
        if (unsupportedSlots.isNotEmpty()) {
            val highestFound = maxOf(
                (valA as? SlotValidation.UnsupportedVersion)?.foundVersion ?: 0,
                (valB as? SlotValidation.UnsupportedVersion)?.foundVersion ?: 0,
            )
            val state = OfflineSaveRecoveryState.UnsupportedVersion(
                foundVersion = highestFound,
                maxSupportedVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                affectedSlots = unsupportedSlots,
            )
            failClosedState = state
            return LoadResult.UnsupportedVersion(state)
        }

        // 2. Both slots valid -> highest generation wins regardless of active pointer staleness.
        if (valA is SlotValidation.Valid && valB is SlotValidation.Valid) {
            val winner = when {
                valB.envelope.generation > valA.envelope.generation -> valB
                valA.envelope.generation > valB.envelope.generation -> valA
                activeHint == OfflineSaveSlot.B -> valB
                else -> valA
            }
            failClosedState = null
            lastKnownGoodSlot = winner.slot
            currentGeneration = maxOf(winner.envelope.generation, lastGenHint)
            healMetadataAndStaleLegacyBestEffort(
                kv = kv,
                winnerSlot = winner.slot,
                winnerGeneration = winner.envelope.generation,
                activeHint = activeHint,
                lastGenHint = lastGenHint,
                rawLegacy = rawLegacy,
            )
            return LoadResult.Loaded(
                snapshot = winner.snapshot,
                slot = winner.slot,
                generation = winner.envelope.generation,
                recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = winner.slot,
                    generation = winner.envelope.generation,
                    migratedFromLegacy = false,
                    olderSlotWasCorrupt = false,
                ),
            )
        }

        // 3. One slot valid, the other empty -> clean current load.
        if (valA is SlotValidation.Valid && valB is SlotValidation.Empty) {
            failClosedState = null
            lastKnownGoodSlot = OfflineSaveSlot.A
            currentGeneration = maxOf(valA.envelope.generation, lastGenHint)
            healMetadataAndStaleLegacyBestEffort(
                kv = kv,
                winnerSlot = OfflineSaveSlot.A,
                winnerGeneration = valA.envelope.generation,
                activeHint = activeHint,
                lastGenHint = lastGenHint,
                rawLegacy = rawLegacy,
            )
            return LoadResult.Loaded(
                snapshot = valA.snapshot,
                slot = OfflineSaveSlot.A,
                generation = valA.envelope.generation,
                recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = OfflineSaveSlot.A,
                    generation = valA.envelope.generation,
                ),
            )
        }
        if (valB is SlotValidation.Valid && valA is SlotValidation.Empty) {
            failClosedState = null
            lastKnownGoodSlot = OfflineSaveSlot.B
            currentGeneration = maxOf(valB.envelope.generation, lastGenHint)
            healMetadataAndStaleLegacyBestEffort(
                kv = kv,
                winnerSlot = OfflineSaveSlot.B,
                winnerGeneration = valB.envelope.generation,
                activeHint = activeHint,
                lastGenHint = lastGenHint,
                rawLegacy = rawLegacy,
            )
            return LoadResult.Loaded(
                snapshot = valB.snapshot,
                slot = OfflineSaveSlot.B,
                generation = valB.envelope.generation,
                recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = OfflineSaveSlot.B,
                    generation = valB.envelope.generation,
                ),
            )
        }

        // 4. One slot valid, the other corrupt -> quarantine damaged slot, distinguish newest-vs-older corruption.
        if ((valA is SlotValidation.Valid && valB is SlotValidation.Corrupt) ||
            (valB is SlotValidation.Valid && valA is SlotValidation.Corrupt)
        ) {
            val valid = (valA as? SlotValidation.Valid) ?: (valB as SlotValidation.Valid)
            val corrupt = (valA as? SlotValidation.Corrupt) ?: (valB as SlotValidation.Corrupt)

            val quarantineRes = quarantinePayloads(
                kv = kv,
                reason = "Slot ${corrupt.slot.id} failed integrity validation: ${corrupt.reason}",
                payloads = mapOf(corrupt.slot.quarantineKey to (corrupt.raw to corrupt.reason)),
            )
            if (!quarantineRes.succeeded) {
                // Protect the damaged slot from being overwritten by any subsequent save
                // until quarantine persistence succeeds.
                unquarantinedCorruptSlots[corrupt.slot] = corrupt.raw to corrupt.reason
            }

            val corruptWasNewer = determineIfCorruptSlotWasNewer(
                valid = valid,
                corrupt = corrupt,
                activeHint = activeHint,
                lastGenHint = lastGenHint,
            )

            failClosedState = null
            lastKnownGoodSlot = valid.slot
            currentGeneration = maxOf(
                valid.envelope.generation,
                lastGenHint,
                safeGenerationHint(corrupt.generationHint),
            )

            val recoveryState = if (corruptWasNewer) {
                OfflineSaveRecoveryState.RecoveredFromBackup(
                    recoveredSlot = valid.slot,
                    recoveredGeneration = valid.envelope.generation,
                    damagedSlot = corrupt.slot,
                    reason = corrupt.reason,
                    quarantineFailed = !quarantineRes.succeeded,
                    quarantineFailureReason = quarantineRes.failureReason,
                )
            } else {
                OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = valid.slot,
                    generation = valid.envelope.generation,
                    migratedFromLegacy = false,
                    olderSlotWasCorrupt = true,
                    quarantineFailed = !quarantineRes.succeeded,
                    quarantineFailureReason = quarantineRes.failureReason,
                )
            }

            return LoadResult.Loaded(
                snapshot = valid.snapshot,
                slot = valid.slot,
                generation = valid.envelope.generation,
                recoveryState = recoveryState,
            )
        }

        // 5. Neither dual slot is valid (both empty, or one/both corrupt).
        val corruptDualSlots = listOfNotNull(
            valA as? SlotValidation.Corrupt,
            valB as? SlotValidation.Corrupt,
        )

        // Check legacy payload if present.
        if (rawLegacy != null) {
            val legacyVersion = OfflineSaveIntegrity.peekFormatVersion(rawLegacy)
            if (legacyVersion != null && legacyVersion > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
                val state = OfflineSaveRecoveryState.UnsupportedVersion(
                    foundVersion = legacyVersion,
                    maxSupportedVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                    affectedSlots = emptySet(),
                )
                failClosedState = state
                return LoadResult.UnsupportedVersion(state)
            }

            val parsedLegacy = parseLegacySnapshotOrNull(rawLegacy)
            if (parsedLegacy != null && corruptDualSlots.size < 2) {
                // Either clean legacy save (no dual slots yet) OR interrupted first-time migration
                // where one slot was partially written while legacy payload remained intact.
                if (corruptDualSlots.isNotEmpty()) {
                    val corruptMap = corruptDualSlots.associate { c ->
                        c.slot.quarantineKey to (c.raw to c.reason)
                    }
                    val qRes = quarantinePayloads(
                        kv = kv,
                        reason = "Interrupted migration left corrupt slot(s); recovering from intact legacy save.",
                        payloads = corruptMap,
                    )
                    if (!qRes.succeeded) {
                        corruptDualSlots.forEach { c ->
                            unquarantinedCorruptSlots[c.slot] = c.raw to c.reason
                        }
                    }
                }
                failClosedState = null
                lastKnownGoodSlot = null
                currentGeneration = maxOf(
                    lastGenHint,
                    corruptDualSlots.maxOfOrNull { safeGenerationHint(it.generationHint) } ?: 0L,
                )
                return LoadResult.LegacyMigrationNeeded(
                    snapshot = parsedLegacy,
                    rawLegacyJson = rawLegacy,
                )
            }

            // Legacy payload itself is corrupt, or both dual slots are corrupt.
            val toQuarantine = LinkedHashMap<String, Pair<String, String>>()
            corruptDualSlots.forEach { c ->
                toQuarantine[c.slot.quarantineKey] = c.raw to c.reason
            }
            if (parsedLegacy == null) {
                toQuarantine[OfflineSaveKeys.KEY_QUARANTINE_LEGACY] =
                    rawLegacy to "Legacy save payload failed JSON or schema validation"
            }
            val reason = toQuarantine.entries.joinToString("; ") { "${it.key}: ${it.value.second}" }
            val qRes = quarantinePayloads(kv, reason, toQuarantine)
            val state = OfflineSaveRecoveryState.CorruptedAllSlots(
                reason = reason,
                quarantinedKeys = qRes.quarantinedKeys,
                quarantineFailed = !qRes.succeeded,
                quarantineFailureReason = qRes.failureReason,
            )
            failClosedState = state
            return LoadResult.Corrupted(state)
        }

        // No legacy save exists; if any dual slot was corrupt, fail closed and quarantine all.
        if (corruptDualSlots.isNotEmpty()) {
            val toQuarantine = LinkedHashMap<String, Pair<String, String>>()
            corruptDualSlots.forEach { c ->
                toQuarantine[c.slot.quarantineKey] = c.raw to c.reason
            }
            val reason = corruptDualSlots.joinToString("; ") { "Slot ${it.slot.id}: ${it.reason}" }
            val qRes = quarantinePayloads(kv, reason, toQuarantine)
            val state = OfflineSaveRecoveryState.CorruptedAllSlots(
                reason = reason,
                quarantinedKeys = qRes.quarantinedKeys,
                quarantineFailed = !qRes.succeeded,
                quarantineFailureReason = qRes.failureReason,
            )
            failClosedState = state
            return LoadResult.Corrupted(state)
        }

        // Truly no existing save anywhere.
        failClosedState = null
        lastKnownGoodSlot = null
        currentGeneration = 0L
        return LoadResult.NoExistingSave
    }

    private fun writeDualSlot(
        kv: KeyValueOfflineStorage,
        snapshot: T,
        removeLegacyAfterVerified: Boolean,
        extraGenerationFloor: Long = 0L,
    ): WriteResult {
        val diskGenerationFloor = computeDiskGenerationFloor(kv)
        val safeExtraFloor = safeGenerationHint(extraGenerationFloor)
        val nextGeneration = safeIncrementGeneration(maxOf(currentGeneration, diskGenerationFloor, safeExtraFloor))
        val targetSlot = lastKnownGoodSlot?.alternate() ?: OfflineSaveSlot.A

        // Never destroy an unquarantined corrupted slot: complete quarantine before reusing it.
        val pendingQuarantine = unquarantinedCorruptSlots[targetSlot]
        if (pendingQuarantine != null) {
            val deferredQuarantine = quarantinePayloads(
                kv = kv,
                reason = "Deferred quarantine before reusing corrupted slot ${targetSlot.id}: ${pendingQuarantine.second}",
                payloads = mapOf(targetSlot.quarantineKey to pendingQuarantine),
            )
            if (!deferredQuarantine.succeeded) {
                val state = OfflineSaveRecoveryState.WriteFailed(
                    targetSlot = targetSlot,
                    attemptedGeneration = nextGeneration,
                    reason = "Refusing to reuse corrupted slot ${targetSlot.id} because quarantine failed: ${deferredQuarantine.failureReason}",
                    lastKnownGoodSlot = lastKnownGoodSlot,
                    lastKnownGoodGeneration = currentGeneration,
                )
                throw OfflineSaveWriteException(state, state.reason)
            }
            unquarantinedCorruptSlots.remove(targetSlot)
        }

        val payloadJson = try {
            encodeSnapshot(snapshot)
        } catch (e: Exception) {
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = targetSlot,
                attemptedGeneration = nextGeneration,
                reason = "Snapshot serialization failed: ${e.message}",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason, e)
        }

        val sha256 = OfflineSaveIntegrity.sha256Hex(payloadJson)
        val envelope = OfflineSaveEnvelope(
            formatVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
            generation = nextGeneration,
            slot = targetSlot.id,
            savedAtEpochMs = clockMs(),
            checksumAlgorithm = OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256,
            payloadSha256 = sha256,
            payloadJson = payloadJson,
        )
        val envelopeJson = OfflineSaveIntegrity.encodeEnvelope(envelope)

        // Step 1: Durably commit target inactive slot (never touching lastKnownGoodSlot).
        val slotCommitted = try {
            kv.writeKeySync(targetSlot.storageKey, envelopeJson)
        } catch (e: Exception) {
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = targetSlot,
                attemptedGeneration = nextGeneration,
                reason = "Storage commit threw while writing slot ${targetSlot.id}: ${e.message}",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason, e)
        }
        if (!slotCommitted) {
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = targetSlot,
                attemptedGeneration = nextGeneration,
                reason = "Storage commit returned false for slot ${targetSlot.id}",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason)
        }

        // Step 2: Mandatory read-back verification before declaring the write authoritatively committed.
        val readBackRaw = try {
            kv.readKey(targetSlot.storageKey)
        } catch (e: Exception) {
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = targetSlot,
                attemptedGeneration = nextGeneration,
                reason = "Read-back threw after writing slot ${targetSlot.id}: ${e.message}",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason, e)
        }

        val readBackValidation = validateSlot(targetSlot, readBackRaw)
        val verified = readBackValidation is SlotValidation.Valid &&
            readBackValidation.envelope.generation == nextGeneration &&
            readBackValidation.envelope.payloadSha256.equals(sha256, ignoreCase = true) &&
            readBackValidation.envelope.slot == targetSlot.id
        if (!verified) {
            val detail = when (readBackValidation) {
                is SlotValidation.Corrupt -> readBackValidation.reason
                is SlotValidation.Empty -> "slot read back empty"
                is SlotValidation.UnsupportedVersion -> "unexpected version v${readBackValidation.foundVersion}"
                is SlotValidation.Valid -> "envelope metadata mismatch after write"
            }
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = targetSlot,
                attemptedGeneration = nextGeneration,
                reason = "Read-back verification failed for slot ${targetSlot.id}: $detail",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason)
        }

        // Authoritative commit point reached: targetSlot is durably written and read-back verified.
        // Because loadDualSlot() always selects the highest valid generation, this save WILL be
        // loaded on restart even if Step 3 metadata hints or legacy cleanup fail.
        lastKnownGoodSlot = targetSlot
        currentGeneration = nextGeneration

        // Step 3a: Best-effort metadata hint commit (active slot + generation floor).
        // Failure here must NOT contradict or report as failed an already-committed verified slot.
        val metadataUpdated = runCatching {
            kv.writeBatchSync(
                mapOf(
                    OfflineSaveKeys.KEY_ACTIVE_SLOT to targetSlot.id,
                    OfflineSaveKeys.KEY_LAST_GENERATION to nextGeneration.toString(),
                ),
            )
        }.getOrDefault(false)

        // Step 3b: Legacy cleanup ONLY after Step 1 + Step 2 verified the migrated dual-slot copy.
        // Failure here leaves the verified dual-slot save authoritative; next load retries cleanup.
        val legacyCleanupSucceeded = if (removeLegacyAfterVerified) {
            runCatching { kv.removeKeySync(OfflineSaveKeys.KEY_SAVE_JSON) }.getOrDefault(false)
        } else {
            true
        }

        return WriteResult(
            slot = targetSlot,
            generation = nextGeneration,
            metadataUpdated = metadataUpdated,
            legacyCleanupSucceeded = legacyCleanupSucceeded,
        )
    }

    /**
     * Reconciles stale metadata hints or leftover legacy payloads after loading an already-verified
     * authoritative dual-slot save (e.g., following an interruption or Step 3 failure).
     */
    private fun healMetadataAndStaleLegacyBestEffort(
        kv: KeyValueOfflineStorage,
        winnerSlot: OfflineSaveSlot,
        winnerGeneration: Long,
        activeHint: OfflineSaveSlot?,
        lastGenHint: Long,
        rawLegacy: String?,
    ) {
        if (activeHint != winnerSlot || lastGenHint < winnerGeneration) {
            runCatching {
                kv.writeBatchSync(
                    mapOf(
                        OfflineSaveKeys.KEY_ACTIVE_SLOT to winnerSlot.id,
                        OfflineSaveKeys.KEY_LAST_GENERATION to maxOf(winnerGeneration, lastGenHint).toString(),
                    ),
                )
            }
        }
        if (rawLegacy != null) {
            val legacyVersion = OfflineSaveIntegrity.peekFormatVersion(rawLegacy)
            if (legacyVersion == null || legacyVersion <= OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
                runCatching { kv.removeKeySync(OfflineSaveKeys.KEY_SAVE_JSON) }
            }
        }
    }

    private fun validateSlot(slot: OfflineSaveSlot, raw: String?): SlotValidation<T> {
        if (raw == null) return SlotValidation.Empty
        if (raw.isBlank()) {
            return SlotValidation.Corrupt(slot, raw, "Slot payload is blank", null)
        }

        // Inspect formatVersion BEFORE full deserialization so future schemas with different fields
        // are accurately detected as UnsupportedVersion rather than misclassified as Corrupt.
        val peekedVersion = OfflineSaveIntegrity.peekFormatVersion(raw)
        if (peekedVersion != null && peekedVersion > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            return SlotValidation.UnsupportedVersion(slot, raw, peekedVersion)
        }
        val genHint = OfflineSaveIntegrity.peekGeneration(raw)

        val envelope = OfflineSaveIntegrity.decodeEnvelopeOrNull(raw)
            ?: return SlotValidation.Corrupt(slot, raw, "Envelope JSON failed deserialization", genHint)

        if (envelope.formatVersion > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            return SlotValidation.UnsupportedVersion(slot, raw, envelope.formatVersion)
        }
        if (envelope.formatVersion != OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            return SlotValidation.Corrupt(
                slot,
                raw,
                "Invalid envelope formatVersion=${envelope.formatVersion}",
                envelope.generation,
            )
        }
        if (envelope.generation < 1L) {
            return SlotValidation.Corrupt(
                slot,
                raw,
                "Invalid non-positive generation=${envelope.generation}",
                envelope.generation,
            )
        }
        if (envelope.slot != slot.id) {
            return SlotValidation.Corrupt(
                slot,
                raw,
                "Slot identifier mismatch: expected ${slot.id}, found ${envelope.slot}",
                envelope.generation,
            )
        }
        if (envelope.checksumAlgorithm != OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256) {
            return SlotValidation.Corrupt(
                slot,
                raw,
                "Unsupported checksum algorithm: ${envelope.checksumAlgorithm}",
                envelope.generation,
            )
        }

        val actualSha256 = OfflineSaveIntegrity.sha256Hex(envelope.payloadJson)
        if (!actualSha256.equals(envelope.payloadSha256, ignoreCase = true)) {
            return SlotValidation.Corrupt(
                slot,
                raw,
                "SHA-256 checksum mismatch (expected ${envelope.payloadSha256}, actual $actualSha256)",
                envelope.generation,
            )
        }

        if (!OfflineSaveIntegrity.isStructurallyValidSnapshotObject(envelope.payloadJson)) {
            return SlotValidation.Corrupt(
                slot,
                raw,
                "Snapshot payload missing required root fields",
                envelope.generation,
            )
        }

        val snapshot = runCatching { decodeSnapshot(envelope.payloadJson) }.getOrNull()
            ?: return SlotValidation.Corrupt(
                slot,
                raw,
                "Snapshot payload failed deserialization",
                envelope.generation,
            )

        if (!validateSnapshotSemantics(snapshot)) {
            return SlotValidation.Corrupt(
                slot,
                raw,
                "Snapshot failed semantic validation",
                envelope.generation,
            )
        }

        return SlotValidation.Valid(slot = slot, envelope = envelope, snapshot = snapshot)
    }

    private fun parseLegacySnapshotOrNull(rawLegacy: String): T? {
        if (rawLegacy.isBlank()) return null
        if (!OfflineSaveIntegrity.isStructurallyValidSnapshotObject(rawLegacy)) return null
        val snapshot = runCatching { decodeSnapshot(rawLegacy) }.getOrNull() ?: return null
        return snapshot.takeIf { validateSnapshotSemantics(it) }
    }

    private fun determineIfCorruptSlotWasNewer(
        valid: SlotValidation.Valid<T>,
        corrupt: SlotValidation.Corrupt,
        activeHint: OfflineSaveSlot?,
        lastGenHint: Long,
    ): Boolean {
        val corruptGen = safeGenerationHint(corrupt.generationHint).takeIf { it > 0L }
        if (corruptGen != null && corruptGen > valid.envelope.generation) return true
        if (corruptGen != null && corruptGen < valid.envelope.generation) return false
        if (activeHint == corrupt.slot) return true
        if (lastGenHint > valid.envelope.generation) return true
        if (activeHint == valid.slot) return false
        return true
    }

    private fun safeGenerationHint(rawGen: Long?): Long {
        if (rawGen == null || rawGen <= 0L) return 0L
        return rawGen.coerceAtMost(MAX_SAFE_GENERATION)
    }

    private fun safeIncrementGeneration(floor: Long): Long {
        val bounded = floor.coerceIn(0L, MAX_SAFE_GENERATION)
        return bounded + 1L
    }

    private fun computeDiskGenerationFloor(kv: KeyValueOfflineStorage): Long {
        var maxGen = safeGenerationHint(kv.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)?.toLongOrNull())
        for (slot in OfflineSaveSlot.entries) {
            val raw = kv.readKey(slot.storageKey) ?: continue
            val gen = safeGenerationHint(OfflineSaveIntegrity.peekGeneration(raw))
            if (gen > maxGen) maxGen = gen
        }
        return maxGen
    }

    /**
     * Durably quarantines damaged payloads without overwriting prior distinct quarantine records
     * and without allowing unbounded duplicate growth (deduplicated by SHA-256 + capped history).
     *
     * Returns explicit success/failure status so callers never silently ignore quarantine failures.
     */
    private fun quarantinePayloads(
        kv: KeyValueOfflineStorage,
        reason: String,
        payloads: Map<String, Pair<String, String>>,
    ): QuarantineWriteResult {
        if (payloads.isEmpty()) {
            return QuarantineWriteResult(succeeded = true, quarantinedKeys = emptySet())
        }

        val nowMs = clockMs()
        val existingMeta = kv.readKey(OfflineSaveKeys.KEY_QUARANTINE_META)
            ?.let { runCatching { quarantineJson.decodeFromString<OfflineSaveQuarantineRecord>(it) }.getOrNull() }
        val existingHistory = kv.readKey(OfflineSaveKeys.KEY_QUARANTINE_HISTORY)
            ?.let { runCatching { quarantineJson.decodeFromString<OfflineSaveQuarantineHistory>(it) }.getOrNull() }
            ?.entries
            ?.toMutableList()
            ?: mutableListOf()

        val mergedEntries = LinkedHashMap<String, String>()
        if (existingMeta != null) {
            mergedEntries.putAll(existingMeta.entries)
        }

        val batch = LinkedHashMap<String, String?>()
        var historyChanged = false
        val preservedKeys = LinkedHashSet<String>()

        for ((quarantineKey, rawAndReason) in payloads) {
            val (rawPayload, itemReason) = rawAndReason
            val rawSha = OfflineSaveIntegrity.sha256Hex(rawPayload)
            val existingPrimary = kv.readKey(quarantineKey)
            preservedKeys.add(quarantineKey)

            when {
                existingPrimary == null -> {
                    // First quarantined payload for this key -> write directly to primary key.
                    batch[quarantineKey] = rawPayload
                    mergedEntries[quarantineKey] = itemReason
                }
                existingPrimary == rawPayload -> {
                    // Identical damaged payload already preserved -> deduplicate without rewriting.
                    if (mergedEntries[quarantineKey] == null) {
                        mergedEntries[quarantineKey] = itemReason
                    }
                }
                else -> {
                    // Preserve existing primary quarantine record intact; archive distinct new
                    // damaged payload in bounded, deduplicated history ring.
                    val alreadyInHistory = existingHistory.any {
                        it.quarantineKey == quarantineKey && it.payloadSha256 == rawSha
                    }
                    if (!alreadyInHistory) {
                        existingHistory.add(
                            OfflineSaveQuarantineHistoryEntry(
                                quarantineKey = quarantineKey,
                                payloadSha256 = rawSha,
                                quarantinedAtEpochMs = nowMs,
                                reason = itemReason,
                                rawPayload = rawPayload,
                            ),
                        )
                        while (existingHistory.size > OfflineSaveKeys.MAX_QUARANTINE_HISTORY_ENTRIES) {
                            existingHistory.removeAt(0)
                        }
                        historyChanged = true
                    }
                    preservedKeys.add(OfflineSaveKeys.KEY_QUARANTINE_HISTORY)
                    mergedEntries["$quarantineKey#${rawSha.take(8)}"] = itemReason
                }
            }
        }

        if (historyChanged) {
            batch[OfflineSaveKeys.KEY_QUARANTINE_HISTORY] =
                quarantineJson.encodeToString(OfflineSaveQuarantineHistory(entries = existingHistory))
        }

        // If every payload was already identically quarantined and metadata exists, skip redundant disk I/O.
        if (batch.isEmpty() && existingMeta != null) {
            return QuarantineWriteResult(
                succeeded = true,
                quarantinedKeys = preservedKeys,
            )
        }

        val meta = OfflineSaveQuarantineRecord(
            quarantinedAtEpochMs = nowMs,
            reason = reason,
            entries = mergedEntries,
        )
        batch[OfflineSaveKeys.KEY_QUARANTINE_META] = quarantineJson.encodeToString(meta)

        val committed = try {
            kv.writeBatchSync(batch)
        } catch (e: Exception) {
            return QuarantineWriteResult(
                succeeded = false,
                quarantinedKeys = emptySet(),
                failureReason = "Quarantine commit threw: ${e.message}",
            )
        }
        return if (committed) {
            QuarantineWriteResult(
                succeeded = true,
                quarantinedKeys = preservedKeys,
            )
        } else {
            QuarantineWriteResult(
                succeeded = false,
                quarantinedKeys = emptySet(),
                failureReason = "Quarantine commit returned false.",
            )
        }
    }

    // Fallback path for custom non-KeyValueOfflineStorage implementations (e.g. legacy test doubles).
    private fun loadLegacySingleSlotFallback(singleStorage: OfflineStorage): LoadResult<T> {
        val raw = singleStorage.readStateJson() ?: return LoadResult.NoExistingSave
        if (raw.isBlank()) {
            val state = OfflineSaveRecoveryState.CorruptedAllSlots(
                reason = "Single-slot offline storage payload is blank",
                quarantinedKeys = emptySet(),
            )
            failClosedState = state
            return LoadResult.Corrupted(state)
        }
        val version = OfflineSaveIntegrity.peekFormatVersion(raw)
        if (version != null && version > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            val state = OfflineSaveRecoveryState.UnsupportedVersion(
                foundVersion = version,
                maxSupportedVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                affectedSlots = setOf(OfflineSaveSlot.A),
            )
            failClosedState = state
            return LoadResult.UnsupportedVersion(state)
        }
        val asEnvelope = validateSlot(OfflineSaveSlot.A, raw)
        if (asEnvelope is SlotValidation.Valid) {
            failClosedState = null
            lastKnownGoodSlot = OfflineSaveSlot.A
            currentGeneration = asEnvelope.envelope.generation
            return LoadResult.Loaded(
                snapshot = asEnvelope.snapshot,
                slot = OfflineSaveSlot.A,
                generation = asEnvelope.envelope.generation,
                recoveryState = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = OfflineSaveSlot.A,
                    generation = asEnvelope.envelope.generation,
                ),
            )
        }
        val asLegacy = parseLegacySnapshotOrNull(raw)
        if (asLegacy != null) {
            failClosedState = null
            lastKnownGoodSlot = null
            currentGeneration = 0L
            return LoadResult.LegacyMigrationNeeded(snapshot = asLegacy, rawLegacyJson = raw)
        }
        val state = OfflineSaveRecoveryState.CorruptedAllSlots(
            reason = "Single-slot offline storage payload failed validation",
            quarantinedKeys = emptySet(),
        )
        failClosedState = state
        return LoadResult.Corrupted(state)
    }

    private fun writeLegacySingleSlotFallback(
        singleStorage: OfflineStorage,
        snapshot: T,
    ): WriteResult {
        val nextGeneration = safeIncrementGeneration(currentGeneration)
        val payloadJson = encodeSnapshot(snapshot)
        val envelope = OfflineSaveEnvelope(
            formatVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
            generation = nextGeneration,
            slot = OfflineSaveSlot.A.id,
            savedAtEpochMs = clockMs(),
            checksumAlgorithm = OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256,
            payloadSha256 = OfflineSaveIntegrity.sha256Hex(payloadJson),
            payloadJson = payloadJson,
        )
        val encoded = OfflineSaveIntegrity.encodeEnvelope(envelope)
        try {
            singleStorage.writeStateJson(encoded)
        } catch (e: Exception) {
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = OfflineSaveSlot.A,
                attemptedGeneration = nextGeneration,
                reason = "Single-slot write failed: ${e.message}",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason, e)
        }
        lastKnownGoodSlot = OfflineSaveSlot.A
        currentGeneration = nextGeneration
        return WriteResult(slot = OfflineSaveSlot.A, generation = nextGeneration)
    }

    companion object {
        private const val MAX_SAFE_GENERATION = Long.MAX_VALUE - 1_000L
    }
}
