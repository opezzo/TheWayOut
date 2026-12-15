package com.example.data

import android.content.Context
import android.util.AtomicFile
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.io.SyncFailedException

/**
 * Low-level crash-safe atomic file I/O abstraction backing [AtomicFileOfflineStorage].
 *
 * Production uses [AndroidAtomicFileIo] backed by [android.util.AtomicFile] with explicit
 * `FileDescriptor.sync()` before atomic commit and `failWrite()` rollback on any error.
 * Tests can inject deterministic fault-injecting implementations to simulate mid-write
 * crashes, read-back corruption, and filesystem I/O failures.
 */
interface AtomicFileIo {
    fun exists(file: File): Boolean

    /**
     * Reads UTF-8 text directly from disk.
     * Returns `null` ONLY when [file] does not exist on disk.
     * Throws [IOException] if [file] exists but cannot be read (fail closed).
     */
    @Throws(IOException::class)
    fun readTextStrict(file: File): String?

    /**
     * Atomically writes UTF-8 [content] to [file] using temp-file + fsync + atomic rename semantics.
     * Any failure rolls back the pending write without disturbing the previously committed [file].
     */
    @Throws(IOException::class)
    fun writeTextAtomic(file: File, content: String)

    fun delete(file: File): Boolean
}

/**
 * Production [AtomicFileIo] powered by Android's [android.util.AtomicFile].
 * Compatible with minSdk 24+ (avoids API 29-only `AtomicFile.exists()`).
 */
object AndroidAtomicFileIo : AtomicFileIo {
    private fun legacyBackupFile(file: File): File = File("${file.path}.bak")

    override fun exists(file: File): Boolean =
        file.exists() || legacyBackupFile(file).exists()

    override fun readTextStrict(file: File): String? {
        if (!exists(file)) return null
        val bytes = AtomicFile(file).readFully()
        return bytes.toString(Charsets.UTF_8)
    }

    override fun writeTextAtomic(file: File, content: String) {
        val parent = file.parentFile
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.exists()) {
            throw IOException("Failed to create directory: ${parent.absolutePath}")
        }
        val atomicFile = AtomicFile(file)
        val fos = atomicFile.startWrite()
        try {
            fos.write(content.toByteArray(Charsets.UTF_8))
            fos.flush()
            try {
                fos.fd.sync()
            } catch (_: SyncFailedException) {
                // Virtual/in-memory filesystems may not support fd.sync(); AtomicFile.finishWrite
                // still invokes FileUtils.sync() and atomic rename.
            }
            atomicFile.finishWrite(fos)
        } catch (t: Throwable) {
            atomicFile.failWrite(fos)
            if (t is IOException) throw t
            throw IOException("Atomic write failed for ${file.name}: ${t.message}", t)
        }
    }

    override fun delete(file: File): Boolean {
        if (!exists(file)) return true
        AtomicFile(file).delete()
        return !exists(file)
    }
}

@Serializable
data class OfflineSaveMetadataFile(
    val activeSlot: String? = null,
    val lastGeneration: Long? = null,
)

@Serializable
data class OfflineSaveMigrationMarker(
    val version: Int = 1,
    val status: String,
    val completedAtEpochMs: Long,
    val migratedFromPrefs: String = OfflineSaveKeys.PREFS_NAME,
    val authoritativeSlot: String? = null,
    val authoritativeGeneration: Long = 0L,
    val authoritativePayloadSha256: String? = null,
    val legacyRetained: Boolean = true,
) {
    companion object {
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_NO_LEGACY_DATA = "NO_LEGACY_DATA"
    }
}

/**
 * Independent, atomic file-based offline save storage under `filesDir/ranger_saga_saves/`
 * (Phase 1F-2).
 *
 * Architecture guarantees:
 * - Slot A (`slot_a.json`) and Slot B (`slot_b.json`) are completely independent files.
 *   Writing one slot never touches or risks corrupting the other slot.
 * - Metadata hints (`metadata.json`) and quarantine payloads (`quarantine/`) live in their own
 *   atomic files under `filesDir/ranger_saga_saves/` (excluded from Android cloud backup & D2D).
 * - Zero in-memory payload caching: every `readKey()` reads directly from disk so post-write
 *   read-back verification genuinely validates committed disk bytes.
 * - Constructor performs zero disk I/O; callers must execute operations off the main thread
 *   (enforced automatically via [DiskBackedOfflineStorage] -> `Dispatchers.IO`).
 * - All file operations are synchronized via an internal lock against concurrent access.
 */
open class AtomicFileOfflineStorage(
    val saveDir: File,
    protected val fileIo: AtomicFileIo = AndroidAtomicFileIo,
) : DiskBackedOfflineStorage {

    constructor(context: Context) : this(
        saveDir = File(context.applicationContext.filesDir, DIRECTORY_NAME),
        fileIo = AndroidAtomicFileIo,
    )

    private val ioLock = Any()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val quarantineDir: File get() = File(saveDir, QUARANTINE_DIRECTORY_NAME)
    private val slotAFile: File get() = File(saveDir, FILE_SLOT_A)
    private val slotBFile: File get() = File(saveDir, FILE_SLOT_B)
    private val metadataFile: File get() = File(saveDir, FILE_METADATA)
    private val legacyPayloadFile: File get() = File(saveDir, FILE_LEGACY_PAYLOAD)
    private val migrationMarkerFile: File get() = File(saveDir, FILE_MIGRATION_STATE)

    /**
     * Opens a brand-new, independent [AtomicFileOfflineStorage] instance pointing at the same
     * directory and [fileIo] with zero shared state, used for post-migration verification.
     */
    open fun reopen(): AtomicFileOfflineStorage =
        AtomicFileOfflineStorage(saveDir = saveDir, fileIo = fileIo)

    internal fun fileForKeyOrNull(key: String): File? = when (key) {
        OfflineSaveKeys.KEY_SLOT_A -> slotAFile
        OfflineSaveKeys.KEY_SLOT_B -> slotBFile
        OfflineSaveKeys.KEY_SAVE_JSON -> legacyPayloadFile
        OfflineSaveKeys.KEY_QUARANTINE_SLOT_A -> File(quarantineDir, FILE_QUARANTINE_SLOT_A)
        OfflineSaveKeys.KEY_QUARANTINE_SLOT_B -> File(quarantineDir, FILE_QUARANTINE_SLOT_B)
        OfflineSaveKeys.KEY_QUARANTINE_LEGACY -> File(quarantineDir, FILE_QUARANTINE_LEGACY)
        OfflineSaveKeys.KEY_QUARANTINE_META -> File(quarantineDir, FILE_QUARANTINE_META)
        OfflineSaveKeys.KEY_QUARANTINE_HISTORY -> File(quarantineDir, FILE_QUARANTINE_HISTORY)
        else -> null
    }

    private fun isMetadataKey(key: String): Boolean =
        key == OfflineSaveKeys.KEY_ACTIVE_SLOT || key == OfflineSaveKeys.KEY_LAST_GENERATION

    private fun readMetadataBestEffortLocked(): OfflineSaveMetadataFile? {
        val raw = runCatching { fileIo.readTextStrict(metadataFile) }.getOrNull() ?: return null
        if (raw.isBlank()) return null
        return runCatching { json.decodeFromString<OfflineSaveMetadataFile>(raw) }.getOrNull()
    }

    private fun writeMetadataAtomicLocked(meta: OfflineSaveMetadataFile): Boolean {
        return try {
            if (meta.activeSlot == null && meta.lastGeneration == null) {
                fileIo.delete(metadataFile)
            } else {
                fileIo.writeTextAtomic(metadataFile, json.encodeToString(meta))
                true
            }
        } catch (_: IOException) {
            false
        }
    }

    override fun readKey(key: String): String? = synchronized(ioLock) {
        when (key) {
            OfflineSaveKeys.KEY_ACTIVE_SLOT -> readMetadataBestEffortLocked()?.activeSlot
            OfflineSaveKeys.KEY_LAST_GENERATION -> readMetadataBestEffortLocked()?.lastGeneration?.toString()
            else -> {
                val file = fileForKeyOrNull(key) ?: return@synchronized null
                // Strict disk read: returns null ONLY when the file does not exist;
                // propagates IOException if an existing file cannot be read.
                fileIo.readTextStrict(file)
            }
        }
    }

    override fun writeKeySync(key: String, value: String): Boolean = synchronized(ioLock) {
        if (isMetadataKey(key)) {
            val current = readMetadataBestEffortLocked() ?: OfflineSaveMetadataFile()
            val updated = when (key) {
                OfflineSaveKeys.KEY_ACTIVE_SLOT -> current.copy(activeSlot = value)
                OfflineSaveKeys.KEY_LAST_GENERATION -> current.copy(lastGeneration = value.toLongOrNull())
                else -> current
            }
            return@synchronized writeMetadataAtomicLocked(updated)
        }
        val file = fileForKeyOrNull(key) ?: return@synchronized false
        try {
            fileIo.writeTextAtomic(file, value)
            true
        } catch (_: IOException) {
            false
        }
    }

    override fun writeBatchSync(updates: Map<String, String?>): Boolean = synchronized(ioLock) {
        if (updates.isEmpty()) return@synchronized true

        var allSucceeded = true
        var metadataTouched = false
        var activeSlotUpdate: Pair<Boolean, String?> = false to null
        var lastGenUpdate: Pair<Boolean, Long?> = false to null

        for ((key, value) in updates) {
            when (key) {
                OfflineSaveKeys.KEY_ACTIVE_SLOT -> {
                    metadataTouched = true
                    activeSlotUpdate = true to value
                }
                OfflineSaveKeys.KEY_LAST_GENERATION -> {
                    metadataTouched = true
                    lastGenUpdate = true to value?.toLongOrNull()
                }
                else -> {
                    val file = fileForKeyOrNull(key)
                    if (file == null) {
                        allSucceeded = false
                    } else if (value == null) {
                        if (!fileIo.delete(file)) {
                            allSucceeded = false
                        }
                    } else {
                        try {
                            fileIo.writeTextAtomic(file, value)
                        } catch (_: IOException) {
                            allSucceeded = false
                        }
                    }
                }
            }
        }

        if (metadataTouched) {
            val current = readMetadataBestEffortLocked() ?: OfflineSaveMetadataFile()
            val merged = OfflineSaveMetadataFile(
                activeSlot = if (activeSlotUpdate.first) activeSlotUpdate.second else current.activeSlot,
                lastGeneration = if (lastGenUpdate.first) lastGenUpdate.second else current.lastGeneration,
            )
            if (!writeMetadataAtomicLocked(merged)) {
                allSucceeded = false
            }
        }

        allSucceeded
    }

    override fun removeKeySync(key: String): Boolean = synchronized(ioLock) {
        if (isMetadataKey(key)) {
            val current = readMetadataBestEffortLocked() ?: return@synchronized true
            val updated = when (key) {
                OfflineSaveKeys.KEY_ACTIVE_SLOT -> current.copy(activeSlot = null)
                OfflineSaveKeys.KEY_LAST_GENERATION -> current.copy(lastGeneration = null)
                else -> current
            }
            return@synchronized writeMetadataAtomicLocked(updated)
        }
        val file = fileForKeyOrNull(key) ?: return@synchronized true
        fileIo.delete(file)
    }

    override fun allKeys(): Set<String> = synchronized(ioLock) {
        val result = LinkedHashSet<String>()
        val singleKeys = listOf(
            OfflineSaveKeys.KEY_SLOT_A,
            OfflineSaveKeys.KEY_SLOT_B,
            OfflineSaveKeys.KEY_SAVE_JSON,
            OfflineSaveKeys.KEY_QUARANTINE_SLOT_A,
            OfflineSaveKeys.KEY_QUARANTINE_SLOT_B,
            OfflineSaveKeys.KEY_QUARANTINE_LEGACY,
            OfflineSaveKeys.KEY_QUARANTINE_META,
            OfflineSaveKeys.KEY_QUARANTINE_HISTORY,
        )
        for (key in singleKeys) {
            val file = fileForKeyOrNull(key) ?: continue
            if (fileIo.exists(file)) result.add(key)
        }
        val meta = readMetadataBestEffortLocked()
        if (meta?.activeSlot != null) result.add(OfflineSaveKeys.KEY_ACTIVE_SLOT)
        if (meta?.lastGeneration != null) result.add(OfflineSaveKeys.KEY_LAST_GENERATION)
        result
    }

    fun hasAnySlotFiles(): Boolean = synchronized(ioLock) {
        fileIo.exists(slotAFile) || fileIo.exists(slotBFile) || fileIo.exists(legacyPayloadFile)
    }

    fun readMigrationMarker(): OfflineSaveMigrationMarker? = synchronized(ioLock) {
        val raw = runCatching { fileIo.readTextStrict(migrationMarkerFile) }.getOrNull() ?: return@synchronized null
        if (raw.isBlank()) return@synchronized null
        runCatching { json.decodeFromString<OfflineSaveMigrationMarker>(raw) }.getOrNull()
    }

    fun writeMigrationMarker(marker: OfflineSaveMigrationMarker): Boolean = synchronized(ioLock) {
        val encoded = json.encodeToString(marker)
        try {
            fileIo.writeTextAtomic(migrationMarkerFile, encoded)
            // Read back directly from disk to confirm durability before returning true.
            val readBackRaw = fileIo.readTextStrict(migrationMarkerFile) ?: return@synchronized false
            val readBack = runCatching {
                json.decodeFromString<OfflineSaveMigrationMarker>(readBackRaw)
            }.getOrNull() ?: return@synchronized false
            readBack == marker
        } catch (_: IOException) {
            false
        }
    }

    override fun readStateJson(): String? = synchronized(ioLock) {
        val legacy = fileIo.readTextStrict(legacyPayloadFile)
        if (legacy != null) return@synchronized OfflineSaveIntegrity.unwrapLegacyPayloadIfEnvelope(legacy)
        OfflineSaveIntegrity.extractLatestValidPayload(
            rawA = fileIo.readTextStrict(slotAFile),
            rawB = fileIo.readTextStrict(slotBFile),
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
            throw IOException("AtomicFileOfflineStorage failed writing legacy offline save payload.")
        }
    }

    companion object {
        const val DIRECTORY_NAME = "ranger_saga_saves"
        const val QUARANTINE_DIRECTORY_NAME = "quarantine"
        const val FILE_SLOT_A = "slot_a.json"
        const val FILE_SLOT_B = "slot_b.json"
        const val FILE_METADATA = "metadata.json"
        const val FILE_LEGACY_PAYLOAD = "legacy_payload.json"
        const val FILE_MIGRATION_STATE = "migration_state.json"

        const val FILE_QUARANTINE_SLOT_A = "slot_a.quarantine.json"
        const val FILE_QUARANTINE_SLOT_B = "slot_b.quarantine.json"
        const val FILE_QUARANTINE_LEGACY = "legacy.quarantine.json"
        const val FILE_QUARANTINE_META = "quarantine_meta.json"
        const val FILE_QUARANTINE_HISTORY = "quarantine_history.json"
    }
}
