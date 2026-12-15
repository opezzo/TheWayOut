package com.example.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.example.BuildConfig
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Format specification and security boundaries for portable Offline Save Export/Import (Batch 3).
 *
 * Strictly scoped to local offline player profiles (`profileScope == "offline"`).
 * Never exports credentials, Firebase Auth tokens, OAuth secrets, API keys, or cloud metadata.
 */
object OfflineSaveExportSpec {
    const val FORMAT_ID = "ranger_saga_offline_save_export"
    const val CURRENT_FORMAT_VERSION = 1
    const val MIN_SUPPORTED_FORMAT_VERSION = 1

    const val MIN_SUPPORTED_SNAPSHOT_VERSION = 1
    const val MAX_SUPPORTED_SNAPSHOT_VERSION = OfflineSaveKeys.CURRENT_FORMAT_VERSION

    const val APP_ID = "com.aistudio.rangersaga.kxmpzq"
    const val PROFILE_SCOPE_OFFLINE = "offline"
    const val CHECKSUM_ALGORITHM_SHA256 = OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256

    const val MAX_IMPORT_FILE_BYTES = 16 * 1024 * 1024 // 16 MB safety guard
    const val MIME_TYPE_JSON = "application/json"

    val FORBIDDEN_CREDENTIAL_KEYS: Set<String> = setOf(
        "idtoken",
        "accesstoken",
        "refreshtoken",
        "authtoken",
        "firebasetoken",
        "oauthtoken",
        "sessiontoken",
        "password",
        "clientsecret",
        "apikey",
        "privatekey",
        "credential",
        "credentials",
        "secret",
    )

    val REQUIRED_ENVELOPE_KEYS: Set<String> = setOf(
        "formatId",
        "formatVersion",
        "snapshotFormatVersion",
        "appId",
        "appVersionCode",
        "appVersionName",
        "profileScope",
        "exportedAtEpochMs",
        "checksumAlgorithm",
        "payloadSha256",
        "envelopeSha256",
        "payloadJson",
    )

    val REQUIRED_PROFILE_KEYS: Set<String> = setOf(
        "userId",
        "callsign",
        "level",
        "xp",
        "powerCoins",
        "morphinCrystals",
        "squadIds",
        "activeZordId",
    )
}

/**
 * Portable, versioned, checksummed JSON container for exporting and importing offline saves.
 */
@Serializable
data class OfflineSaveExportEnvelope(
    val formatId: String = OfflineSaveExportSpec.FORMAT_ID,
    val formatVersion: Int = OfflineSaveExportSpec.CURRENT_FORMAT_VERSION,
    val snapshotFormatVersion: Int = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
    val appId: String = OfflineSaveExportSpec.APP_ID,
    val appVersionCode: Int = BuildConfig.VERSION_CODE,
    val appVersionName: String = BuildConfig.VERSION_NAME,
    val profileScope: String = OfflineSaveExportSpec.PROFILE_SCOPE_OFFLINE,
    val exportedAtEpochMs: Long,
    val checksumAlgorithm: String = OfflineSaveExportSpec.CHECKSUM_ALGORITHM_SHA256,
    val payloadSha256: String,
    val envelopeSha256: String,
    val payloadJson: String,
)

/**
 * Human-readable save summary shown in Export feedback and the Import confirmation dialog.
 */
data class OfflineSaveSummary(
    val callsign: String,
    val level: Long,
    val powerCoins: Long,
    val morphinCrystals: Long,
    val unlockedRangersCount: Int,
    val unlockedZordsCount: Int,
    val completedMissions: Long,
    val pvpWins: Long,
    val exportedAtEpochMs: Long? = null,
    val sourceAppVersionName: String? = null,
    val sourceAppVersionCode: Int? = null,
)

data class OfflineSaveExportResult(
    val serializedJson: String,
    val suggestedFileName: String,
    val payloadSha256: String,
    val envelopeSha256: String,
    val summary: OfflineSaveSummary,
    val exportedAtEpochMs: Long,
)

/**
 * Validated, ready-to-confirm incoming offline save preview.
 * Does NOT mutate any active offline save until explicitly committed.
 */
data class OfflineSaveImportPreview(
    val rawFileContent: String,
    val envelope: OfflineSaveExportEnvelope,
    val incomingSummary: OfflineSaveSummary,
    val currentSaveSummary: OfflineSaveSummary?,
    val payloadSha256: String,
)

enum class OfflineSaveValidationErrorCode {
    EMPTY_OR_OVERSIZED,
    INVALID_JSON,
    INVALID_FORMAT_ID,
    UNSUPPORTED_FUTURE_VERSION,
    INVALID_VERSION,
    INCOMPLETE_ENVELOPE,
    INCOMPATIBLE_APP_ID,
    NON_OFFLINE_PROFILE,
    UNSUPPORTED_CHECKSUM,
    INTEGRITY_CHECK_FAILED,
    CONTAINS_FORBIDDEN_CREDENTIALS,
    INCOMPLETE_PAYLOAD,
    SEMANTIC_VALIDATION_FAILED,
}

sealed class OfflineSaveValidationResult {
    data class Valid(
        val envelope: OfflineSaveExportEnvelope,
        val summary: OfflineSaveSummary,
    ) : OfflineSaveValidationResult()

    data class Invalid(
        val code: OfflineSaveValidationErrorCode,
        val title: String,
        val message: String,
    ) : OfflineSaveValidationResult()
}

class OfflineSaveImportValidationException(
    val invalid: OfflineSaveValidationResult.Invalid,
) : IllegalArgumentException(invalid.message)

/**
 * Dialog & inline status state for Offline Save Export/Import flows in Settings.
 */
sealed interface OfflineSaveImportDialogState {
    data object Idle : OfflineSaveImportDialogState

    data class ValidationError(
        val code: OfflineSaveValidationErrorCode,
        val title: String,
        val message: String,
    ) : OfflineSaveImportDialogState

    data class AwaitingConfirmation(
        val preview: OfflineSaveImportPreview,
        val backupCreated: Boolean = false,
        val backupFileName: String? = null,
        val backupSha256: String? = null,
        val backupError: String? = null,
        val isBusy: Boolean = false,
    ) : OfflineSaveImportDialogState

    data class ImportCompleted(
        val importedSummary: OfflineSaveSummary,
        val slotId: String,
        val generation: Long,
    ) : OfflineSaveImportDialogState
}

data class OfflineSaveTransferUiState(
    val isBusy: Boolean = false,
    val pendingExport: OfflineSaveExportResult? = null,
    val dialogState: OfflineSaveImportDialogState = OfflineSaveImportDialogState.Idle,
    val statusMessage: String? = null,
    val statusIsError: Boolean = false,
)

/**
 * Serialization, integrity digest calculation, structural completeness inspection,
 * version checking, credential guardrails, and validation for offline save transfers.
 */
object OfflineSaveTransferSerializer {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    internal fun buildSummary(
        snapshot: OfflineSaveSnapshot,
        exportedAtEpochMs: Long? = null,
        sourceAppVersionName: String? = null,
        sourceAppVersionCode: Int? = null,
    ): OfflineSaveSummary = OfflineSaveSummary(
        callsign = snapshot.profile.callsign,
        level = snapshot.profile.level,
        powerCoins = snapshot.profile.powerCoins,
        morphinCrystals = snapshot.profile.morphinCrystals,
        unlockedRangersCount = snapshot.rangers.count { it.unlocked },
        unlockedZordsCount = snapshot.zords.count { it.unlocked },
        completedMissions = snapshot.profile.completedMissions,
        pvpWins = snapshot.profile.pvpWins,
        exportedAtEpochMs = exportedAtEpochMs,
        sourceAppVersionName = sourceAppVersionName,
        sourceAppVersionCode = sourceAppVersionCode,
    )

    fun computeEnvelopeDigestHex(
        formatId: String,
        formatVersion: Int,
        snapshotFormatVersion: Int,
        appId: String,
        appVersionCode: Int,
        appVersionName: String,
        profileScope: String,
        exportedAtEpochMs: Long,
        checksumAlgorithm: String,
        payloadSha256: String,
    ): String {
        val canonical = listOf(
            formatId,
            formatVersion.toString(),
            snapshotFormatVersion.toString(),
            appId,
            appVersionCode.toString(),
            appVersionName,
            profileScope,
            exportedAtEpochMs.toString(),
            checksumAlgorithm,
            payloadSha256.lowercase(),
        ).joinToString("|")
        return OfflineSaveIntegrity.sha256Hex(canonical)
    }

    fun suggestedFileName(
        callsign: String,
        exportedAtEpochMs: Long,
        isBackup: Boolean = false,
    ): String {
        val safeCallsign = callsign
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(24)
            .ifBlank { "ranger" }
        val prefix = if (isBackup) "ranger_saga_backup" else "ranger_saga_offline_save"
        return "${prefix}_${safeCallsign}_$exportedAtEpochMs.json"
    }

    internal fun buildExportResult(
        snapshot: OfflineSaveSnapshot,
        payloadJson: String,
        exportedAtEpochMs: Long,
        appVersionCode: Int = BuildConfig.VERSION_CODE,
        appVersionName: String = BuildConfig.VERSION_NAME,
    ): OfflineSaveExportResult {
        val payloadSha256 = OfflineSaveIntegrity.sha256Hex(payloadJson)
        val envelopeSha256 = computeEnvelopeDigestHex(
            formatId = OfflineSaveExportSpec.FORMAT_ID,
            formatVersion = OfflineSaveExportSpec.CURRENT_FORMAT_VERSION,
            snapshotFormatVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
            appId = OfflineSaveExportSpec.APP_ID,
            appVersionCode = appVersionCode,
            appVersionName = appVersionName,
            profileScope = OfflineSaveExportSpec.PROFILE_SCOPE_OFFLINE,
            exportedAtEpochMs = exportedAtEpochMs,
            checksumAlgorithm = OfflineSaveExportSpec.CHECKSUM_ALGORITHM_SHA256,
            payloadSha256 = payloadSha256,
        )
        val envelope = OfflineSaveExportEnvelope(
            formatId = OfflineSaveExportSpec.FORMAT_ID,
            formatVersion = OfflineSaveExportSpec.CURRENT_FORMAT_VERSION,
            snapshotFormatVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
            appId = OfflineSaveExportSpec.APP_ID,
            appVersionCode = appVersionCode,
            appVersionName = appVersionName,
            profileScope = OfflineSaveExportSpec.PROFILE_SCOPE_OFFLINE,
            exportedAtEpochMs = exportedAtEpochMs,
            checksumAlgorithm = OfflineSaveExportSpec.CHECKSUM_ALGORITHM_SHA256,
            payloadSha256 = payloadSha256,
            envelopeSha256 = envelopeSha256,
            payloadJson = payloadJson,
        )
        val serialized = json.encodeToString(envelope)
        return OfflineSaveExportResult(
            serializedJson = serialized,
            suggestedFileName = suggestedFileName(snapshot.profile.callsign, exportedAtEpochMs),
            payloadSha256 = payloadSha256,
            envelopeSha256 = envelopeSha256,
            summary = buildSummary(
                snapshot = snapshot,
                exportedAtEpochMs = exportedAtEpochMs,
                sourceAppVersionName = appVersionName,
                sourceAppVersionCode = appVersionCode,
            ),
            exportedAtEpochMs = exportedAtEpochMs,
        )
    }

    internal fun parseAndValidateImport(
        rawContent: String,
        decodeSnapshot: (String) -> OfflineSaveSnapshot = { payload ->
            json.decodeFromString<OfflineSaveSnapshot>(payload)
        },
    ): OfflineSaveValidationResult {
        if (rawContent.isBlank()) {
            return invalid(
                OfflineSaveValidationErrorCode.EMPTY_OR_OVERSIZED,
                "Save File Empty",
                "The selected file is empty and does not contain an offline save.",
            )
        }
        val byteSize = rawContent.toByteArray(Charsets.UTF_8).size
        if (byteSize > OfflineSaveExportSpec.MAX_IMPORT_FILE_BYTES) {
            return invalid(
                OfflineSaveValidationErrorCode.EMPTY_OR_OVERSIZED,
                "Save File Too Large",
                "The selected file exceeds the maximum supported offline save size.",
            )
        }

        val root = runCatching { json.parseToJsonElement(rawContent) as? JsonObject }.getOrNull()
            ?: return invalid(
                OfflineSaveValidationErrorCode.INVALID_JSON,
                "Unrecognized Save File",
                "The selected file is corrupted or is not valid JSON.",
            )

        val formatId = (root["formatId"] as? JsonPrimitive)?.contentOrNull
        if (formatId != OfflineSaveExportSpec.FORMAT_ID) {
            return invalid(
                OfflineSaveValidationErrorCode.INVALID_FORMAT_ID,
                "Unsupported Save Format",
                "This file is not a valid Ranger Saga offline save export.",
            )
        }

        // Inspect version metadata BEFORE strict field/checksum checks so newer future-version
        // files cleanly trigger an explicit unsupported-version rejection instead of downgrading.
        val formatVersion = (root["formatVersion"] as? JsonPrimitive)?.intOrNull
            ?: return invalid(
                OfflineSaveValidationErrorCode.INCOMPLETE_ENVELOPE,
                "Incomplete Save Header",
                "The selected save export is missing its format version metadata.",
            )
        if (formatVersion > OfflineSaveExportSpec.CURRENT_FORMAT_VERSION) {
            return invalid(
                OfflineSaveValidationErrorCode.UNSUPPORTED_FUTURE_VERSION,
                "App Update Required",
                "This save export uses format v$formatVersion, which is newer than this version of Ranger Saga supports (v${OfflineSaveExportSpec.CURRENT_FORMAT_VERSION}). Update the app before importing.",
            )
        }
        if (formatVersion < OfflineSaveExportSpec.MIN_SUPPORTED_FORMAT_VERSION) {
            return invalid(
                OfflineSaveValidationErrorCode.INVALID_VERSION,
                "Unsupported Save Version",
                "This save export specifies an invalid format version ($formatVersion).",
            )
        }

        val snapshotVersion = (root["snapshotFormatVersion"] as? JsonPrimitive)?.intOrNull
            ?: return invalid(
                OfflineSaveValidationErrorCode.INCOMPLETE_ENVELOPE,
                "Incomplete Save Header",
                "The selected save export is missing its snapshot format version.",
            )
        if (snapshotVersion > OfflineSaveExportSpec.MAX_SUPPORTED_SNAPSHOT_VERSION) {
            return invalid(
                OfflineSaveValidationErrorCode.UNSUPPORTED_FUTURE_VERSION,
                "App Update Required",
                "This save data uses snapshot v$snapshotVersion, which is newer than this version of Ranger Saga supports (v${OfflineSaveExportSpec.MAX_SUPPORTED_SNAPSHOT_VERSION}). Update the app before importing.",
            )
        }
        if (snapshotVersion < OfflineSaveExportSpec.MIN_SUPPORTED_SNAPSHOT_VERSION) {
            return invalid(
                OfflineSaveValidationErrorCode.INVALID_VERSION,
                "Unsupported Save Version",
                "This save export specifies an invalid snapshot version ($snapshotVersion).",
            )
        }

        // Verify all required envelope fields are present and non-null.
        val missingEnvelopeKeys = OfflineSaveExportSpec.REQUIRED_ENVELOPE_KEYS.filter { key ->
            val elem = root[key]
            elem == null || elem !is JsonPrimitive || elem.contentOrNull.isNullOrBlank()
        }
        if (missingEnvelopeKeys.isNotEmpty()) {
            return invalid(
                OfflineSaveValidationErrorCode.INCOMPLETE_ENVELOPE,
                "Incomplete Save File",
                "The selected save export is missing required metadata (${missingEnvelopeKeys.joinToString(", ")}).",
            )
        }

        val envelope = runCatching { json.decodeFromString<OfflineSaveExportEnvelope>(rawContent) }.getOrNull()
            ?: return invalid(
                OfflineSaveValidationErrorCode.INVALID_JSON,
                "Corrupted Save Header",
                "Save export header fields failed structural validation.",
            )

        if (envelope.appId != OfflineSaveExportSpec.APP_ID) {
            return invalid(
                OfflineSaveValidationErrorCode.INCOMPATIBLE_APP_ID,
                "Incompatible Save File",
                "This save belongs to another application (${envelope.appId}) and cannot be imported here.",
            )
        }

        if (envelope.profileScope != OfflineSaveExportSpec.PROFILE_SCOPE_OFFLINE) {
            return invalid(
                OfflineSaveValidationErrorCode.NON_OFFLINE_PROFILE,
                "Offline Profiles Only",
                "Only offline local Ranger Saga profiles can be imported. Cloud profiles are isolated.",
            )
        }

        if (envelope.checksumAlgorithm != OfflineSaveExportSpec.CHECKSUM_ALGORITHM_SHA256) {
            return invalid(
                OfflineSaveValidationErrorCode.UNSUPPORTED_CHECKSUM,
                "Unsupported Integrity Algorithm",
                "This save uses an unsupported checksum algorithm (${envelope.checksumAlgorithm}).",
            )
        }

        val actualPayloadSha = OfflineSaveIntegrity.sha256Hex(envelope.payloadJson)
        if (!actualPayloadSha.equals(envelope.payloadSha256, ignoreCase = true)) {
            return invalid(
                OfflineSaveValidationErrorCode.INTEGRITY_CHECK_FAILED,
                "Save File Integrity Failed",
                "The save payload checksum does not match. The file may be corrupted or modified.",
            )
        }

        val expectedEnvelopeSha = computeEnvelopeDigestHex(
            formatId = envelope.formatId,
            formatVersion = envelope.formatVersion,
            snapshotFormatVersion = envelope.snapshotFormatVersion,
            appId = envelope.appId,
            appVersionCode = envelope.appVersionCode,
            appVersionName = envelope.appVersionName,
            profileScope = envelope.profileScope,
            exportedAtEpochMs = envelope.exportedAtEpochMs,
            checksumAlgorithm = envelope.checksumAlgorithm,
            payloadSha256 = envelope.payloadSha256,
        )
        if (!expectedEnvelopeSha.equals(envelope.envelopeSha256, ignoreCase = true)) {
            return invalid(
                OfflineSaveValidationErrorCode.INTEGRITY_CHECK_FAILED,
                "Save Header Integrity Failed",
                "The save metadata signature does not match. The file may be corrupted or modified.",
            )
        }

        // Security check: ensure no credential/auth/secret keys were injected in envelope or payload.
        if (containsForbiddenCredentialKey(root)) {
            return invalid(
                OfflineSaveValidationErrorCode.CONTAINS_FORBIDDEN_CREDENTIALS,
                "Rejected Sensitive Data",
                "The selected file contains forbidden credential or token fields and was rejected.",
            )
        }

        val payloadRoot = runCatching { json.parseToJsonElement(envelope.payloadJson) as? JsonObject }.getOrNull()
            ?: return invalid(
                OfflineSaveValidationErrorCode.INCOMPLETE_PAYLOAD,
                "Invalid Save Payload",
                "The save payload inside this file is corrupted.",
            )
        if (containsForbiddenCredentialKey(payloadRoot)) {
            return invalid(
                OfflineSaveValidationErrorCode.CONTAINS_FORBIDDEN_CREDENTIALS,
                "Rejected Sensitive Data",
                "The save payload contains forbidden credential or token fields and was rejected.",
            )
        }

        if (!isStructurallyCompleteOfflinePayload(payloadRoot)) {
            return invalid(
                OfflineSaveValidationErrorCode.INCOMPLETE_PAYLOAD,
                "Incomplete Save Data",
                "The selected file is missing essential offline profile, ranger, or zord data.",
            )
        }

        val snapshot = runCatching { decodeSnapshot(envelope.payloadJson) }.getOrNull()
            ?: return invalid(
                OfflineSaveValidationErrorCode.INVALID_JSON,
                "Corrupted Save Payload",
                "Save data inside the file failed deserialization.",
            )

        if (!isSemanticallyValidSnapshot(snapshot)) {
            return invalid(
                OfflineSaveValidationErrorCode.SEMANTIC_VALIDATION_FAILED,
                "Invalid Offline Profile Data",
                "The save file failed offline profile safety checks and was rejected without changing your active save.",
            )
        }

        return OfflineSaveValidationResult.Valid(
            envelope = envelope,
            summary = buildSummary(
                snapshot = snapshot,
                exportedAtEpochMs = envelope.exportedAtEpochMs,
                sourceAppVersionName = envelope.appVersionName,
                sourceAppVersionCode = envelope.appVersionCode,
            ),
        )
    }

    private fun isStructurallyCompleteOfflinePayload(root: JsonObject): Boolean {
        val profile = root["profile"] as? JsonObject ?: return false
        for (reqKey in OfflineSaveExportSpec.REQUIRED_PROFILE_KEYS) {
            if (!profile.containsKey(reqKey) || profile[reqKey] == null) return false
        }
        val userIdVal = (profile["userId"] as? JsonPrimitive)?.contentOrNull
        if (userIdVal != OfflineGameRepository.OFFLINE_USER_ID) return false
        val callsignVal = (profile["callsign"] as? JsonPrimitive)?.contentOrNull
        if (callsignVal.isNullOrBlank()) return false

        val rangers = root["rangers"] as? JsonArray ?: return false
        if (rangers.isEmpty()) return false
        for (item in rangers) {
            val obj = item as? JsonObject ?: return false
            val rangerId = (obj["rangerId"] as? JsonPrimitive)?.contentOrNull
            val unlocked = (obj["unlocked"] as? JsonPrimitive)?.booleanOrNull
            if (rangerId.isNullOrBlank() || unlocked == null) return false
        }

        val zords = root["zords"] as? JsonArray ?: return false
        if (zords.isEmpty()) return false
        for (item in zords) {
            val obj = item as? JsonObject ?: return false
            val zordId = (obj["zordId"] as? JsonPrimitive)?.contentOrNull
            val unlocked = (obj["unlocked"] as? JsonPrimitive)?.booleanOrNull
            if (zordId.isNullOrBlank() || unlocked == null) return false
        }

        val pvpLogsElement = root["pvpLogs"]
        if (pvpLogsElement != null && pvpLogsElement !is JsonArray) return false

        return true
    }

    internal fun isSemanticallyValidSnapshot(snapshot: OfflineSaveSnapshot): Boolean {
        val p = snapshot.profile
        if (p.userId != OfflineGameRepository.OFFLINE_USER_ID) return false
        if (p.callsign.isBlank()) return false
        if (p.level < 1L || p.xp < 0L) return false
        if (p.powerCoins < 0L || p.morphinCrystals < 0L || p.supplyKeys < 0L) return false
        if (p.upgradeCores < 0L || p.zordAlloys < 0L) return false
        if (p.gridCreds < 0L || p.expeditionGems < 0L || p.specOpsCrystals < 0L || p.gridDungeonCredits < 0L) return false
        if (p.completedMissions < 0L || p.pvpWins < 0L || p.pvpRating < 0L) return false
        if (snapshot.rangers.isEmpty() || snapshot.zords.isEmpty()) return false
        if (snapshot.rangers.any { it.rangerId.isBlank() || it.level < 1L || it.stars < 1L || it.shards < 0L || it.prestigeLevel < 0L }) {
            return false
        }
        if (snapshot.zords.any { it.zordId.isBlank() || it.level < 1L || it.stars < 1L || it.shards < 0L || it.prestigeLevel < 0L }) {
            return false
        }
        return true
    }

    private fun containsForbiddenCredentialKey(element: JsonElement): Boolean {
        return when (element) {
            is JsonObject -> {
                for ((k, v) in element) {
                    val normalized = k.lowercase()
                    if (normalized in OfflineSaveExportSpec.FORBIDDEN_CREDENTIAL_KEYS) {
                        return true
                    }
                    if (containsForbiddenCredentialKey(v)) return true
                }
                false
            }
            is JsonArray -> element.any { containsForbiddenCredentialKey(it) }
            else -> false
        }
    }

    private fun invalid(
        code: OfflineSaveValidationErrorCode,
        title: String,
        message: String,
    ): OfflineSaveValidationResult.Invalid = OfflineSaveValidationResult.Invalid(
        code = code,
        title = title,
        message = message,
    )
}

/**
 * Storage Access Framework (SAF) document I/O with bounded UTF-8 reads and mandatory
 * read-back verification for both exports and pre-import safety backups.
 */
object OfflineSaveDocumentIo {
    fun resolveDisplayName(contentResolver: ContentResolver, uri: Uri): String? {
        return runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.substringAfterLast('/')
    }

    fun readDocumentText(
        contentResolver: ContentResolver,
        uri: Uri,
        maxBytes: Int = OfflineSaveExportSpec.MAX_IMPORT_FILE_BYTES,
    ): Result<String> = runCatching {
        val stream = contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open the selected file.")
        stream.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > maxBytes) {
                    throw IOException("Selected file exceeds the maximum supported offline save size.")
                }
                out.write(buffer, 0, read)
            }
            out.toByteArray().toString(Charsets.UTF_8)
        }
    }

    /**
     * Writes [exportContent] to [uri] via SAF and immediately re-opens and re-validates
     * the written document from storage. Never reports success unless read-back + SHA-256 passes.
     */
    fun writeAndVerifyExportDocument(
        contentResolver: ContentResolver,
        uri: Uri,
        exportContent: String,
        expectedPayloadSha256: String,
    ): Result<String?> = runCatching {
        val outStream = contentResolver.openOutputStream(uri, "wt")
            ?: contentResolver.openOutputStream(uri)
            ?: throw IOException("Unable to open the destination file for writing.")
        outStream.use { out ->
            out.write(exportContent.toByteArray(Charsets.UTF_8))
            out.flush()
        }

        // Read back the written file independently and verify full format + checksum validity.
        val readBack = readDocumentText(contentResolver, uri).getOrThrow()
        when (val validation = OfflineSaveTransferSerializer.parseAndValidateImport(readBack)) {
            is OfflineSaveValidationResult.Valid -> {
                if (!validation.envelope.payloadSha256.equals(expectedPayloadSha256, ignoreCase = true)) {
                    throw IOException("Backup file verification mismatch after writing.")
                }
            }
            is OfflineSaveValidationResult.Invalid -> {
                throw IOException("Backup file failed post-write verification: ${validation.message}")
            }
        }
        resolveDisplayName(contentResolver, uri)
    }
}
