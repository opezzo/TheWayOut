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
    ) : OfflineSaveRecoveryState()

    /** The newest slot was corrupt, so progression was recovered from the previous valid slot. */
    data class RecoveredFromBackup(
        val recoveredSlot: OfflineSaveSlot,
        val recoveredGeneration: Long,
        val damagedSlot: OfflineSaveSlot,
        val reason: String,
    ) : OfflineSaveRecoveryState()

    /** All available save data is corrupt. Original payloads are quarantined and never overwritten. */
    data class CorruptedAllSlots(
        val reason: String,
        val quarantinedKeys: Set<String>,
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
 * Production Android [SharedPreferences]-backed offline save storage.
 *
 * Uses synchronous [SharedPreferences.Editor.commit] for all save slot, metadata,
 * migration, and quarantine writes so write failures are explicitly detected rather than
 * silently dropped. Callers must invoke save operations off the main thread.
 */
class SharedPreferencesOfflineStorage(context: Context) : KeyValueOfflineStorage {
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
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_OFFLINE_SESSION_ACTIVE, false)

        fun setOfflineSessionActive(context: Context, active: Boolean) {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_OFFLINE_SESSION_ACTIVE, active)
                .apply()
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
 * Guarantees:
 * - Never overwrites the last known-good slot during a write (strict A/B alternation).
 * - Monotonically increasing generation numbers across restarts and backup recoveries.
 * - SHA-256 checksum validation on every load and mandatory read-back validation on every write.
 * - Legacy v1 saves ("offline_save_payload") migrate safely and are never removed until the
 *   new dual-slot save has been durably written and read-back verified.
 * - Corrupt saves are preserved and quarantined; a starter profile is NEVER generated over
 *   damaged player data.
 * - Unsupported future format versions are preserved untouched and fail closed.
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

    private fun loadDualSlot(kv: KeyValueOfflineStorage): LoadResult<T> {
        val rawA = kv.readKey(OfflineSaveKeys.KEY_SLOT_A)
        val rawB = kv.readKey(OfflineSaveKeys.KEY_SLOT_B)
        val activeHint = OfflineSaveSlot.fromIdOrNull(kv.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        val lastGenHint = kv.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)?.toLongOrNull() ?: 0L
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

            quarantinePayloads(
                kv = kv,
                reason = "Slot ${corrupt.slot.id} failed integrity validation: ${corrupt.reason}",
                payloads = mapOf(corrupt.slot.quarantineKey to (corrupt.raw to corrupt.reason)),
            )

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
                corrupt.generationHint ?: 0L,
            )

            val recoveryState = if (corruptWasNewer) {
                OfflineSaveRecoveryState.RecoveredFromBackup(
                    recoveredSlot = valid.slot,
                    recoveredGeneration = valid.envelope.generation,
                    damagedSlot = corrupt.slot,
                    reason = corrupt.reason,
                )
            } else {
                OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = valid.slot,
                    generation = valid.envelope.generation,
                    migratedFromLegacy = false,
                    olderSlotWasCorrupt = true,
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
                // where Slot A was partially written while legacy payload remained intact.
                if (corruptDualSlots.isNotEmpty()) {
                    val corruptMap = corruptDualSlots.associate { c ->
                        c.slot.quarantineKey to (c.raw to c.reason)
                    }
                    quarantinePayloads(
                        kv = kv,
                        reason = "Interrupted migration left corrupt slot(s); recovering from intact legacy save.",
                        payloads = corruptMap,
                    )
                }
                failClosedState = null
                lastKnownGoodSlot = null
                currentGeneration = maxOf(
                    lastGenHint,
                    corruptDualSlots.maxOfOrNull { it.generationHint ?: 0L } ?: 0L,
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
            quarantinePayloads(kv, reason, toQuarantine)
            val state = OfflineSaveRecoveryState.CorruptedAllSlots(
                reason = reason,
                quarantinedKeys = toQuarantine.keys.toSet(),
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
            quarantinePayloads(kv, reason, toQuarantine)
            val state = OfflineSaveRecoveryState.CorruptedAllSlots(
                reason = reason,
                quarantinedKeys = toQuarantine.keys.toSet(),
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
    ): WriteResult {
        val diskGenerationFloor = computeDiskGenerationFloor(kv)
        val nextGeneration = maxOf(currentGeneration, diskGenerationFloor) + 1L
        val targetSlot = lastKnownGoodSlot?.alternate() ?: OfflineSaveSlot.A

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

        // Step 2: Mandatory read-back verification before advancing active pointer or removing legacy.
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

        // Step 3: Commit active slot metadata + generation floor synchronously.
        val metadataUpdates = linkedMapOf<String, String?>(
            OfflineSaveKeys.KEY_ACTIVE_SLOT to targetSlot.id,
            OfflineSaveKeys.KEY_LAST_GENERATION to nextGeneration.toString(),
        )
        if (removeLegacyAfterVerified) {
            metadataUpdates[OfflineSaveKeys.KEY_SAVE_JSON] = null
        }

        val metaCommitted = try {
            kv.writeBatchSync(metadataUpdates)
        } catch (e: Exception) {
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = targetSlot,
                attemptedGeneration = nextGeneration,
                reason = "Metadata commit threw after writing slot ${targetSlot.id}: ${e.message}",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason, e)
        }
        if (!metaCommitted) {
            val state = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = targetSlot,
                attemptedGeneration = nextGeneration,
                reason = "Metadata commit returned false for slot ${targetSlot.id}",
                lastKnownGoodSlot = lastKnownGoodSlot,
                lastKnownGoodGeneration = currentGeneration,
            )
            throw OfflineSaveWriteException(state, state.reason)
        }

        lastKnownGoodSlot = targetSlot
        currentGeneration = nextGeneration
        return WriteResult(slot = targetSlot, generation = nextGeneration)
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
        val corruptGen = corrupt.generationHint
        if (corruptGen != null && corruptGen > valid.envelope.generation) return true
        if (corruptGen != null && corruptGen < valid.envelope.generation) return false
        if (activeHint == corrupt.slot) return true
        if (lastGenHint > valid.envelope.generation) return true
        if (activeHint == valid.slot) return false
        return true
    }

    private fun computeDiskGenerationFloor(kv: KeyValueOfflineStorage): Long {
        var maxGen = kv.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)?.toLongOrNull() ?: 0L
        for (slot in OfflineSaveSlot.entries) {
            val raw = kv.readKey(slot.storageKey) ?: continue
            val gen = OfflineSaveIntegrity.peekGeneration(raw) ?: continue
            if (gen > maxGen) maxGen = gen
        }
        return maxGen
    }

    private fun quarantinePayloads(
        kv: KeyValueOfflineStorage,
        reason: String,
        payloads: Map<String, Pair<String, String>>,
    ) {
        if (payloads.isEmpty()) return
        val existingMeta = kv.readKey(OfflineSaveKeys.KEY_QUARANTINE_META)
            ?.let { runCatching { quarantineJson.decodeFromString<OfflineSaveQuarantineRecord>(it) }.getOrNull() }
        val mergedEntries = LinkedHashMap<String, String>()
        if (existingMeta != null) {
            mergedEntries.putAll(existingMeta.entries)
        }
        val batch = LinkedHashMap<String, String?>()
        for ((quarantineKey, rawAndReason) in payloads) {
            batch[quarantineKey] = rawAndReason.first
            mergedEntries[quarantineKey] = rawAndReason.second
        }
        val meta = OfflineSaveQuarantineRecord(
            quarantinedAtEpochMs = clockMs(),
            reason = reason,
            entries = mergedEntries,
        )
        batch[OfflineSaveKeys.KEY_QUARANTINE_META] = quarantineJson.encodeToString(meta)
        runCatching { kv.writeBatchSync(batch) }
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
        val nextGeneration = currentGeneration + 1L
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
}
