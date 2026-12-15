package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveDocumentIo
import com.example.data.OfflineSaveExportResult
import com.example.data.OfflineSaveExportSpec
import com.example.data.OfflineSaveImportDialogState
import com.example.data.OfflineSaveImportPreview
import com.example.data.OfflineSaveImportValidationException
import com.example.data.OfflineSaveTransferSerializer
import com.example.data.OfflineSaveTransferUiState
import com.example.data.OfflineSaveValidationErrorCode
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Stable
interface OfflineSaveTransferUiController {
    val state: OfflineSaveTransferUiState
    fun requestExport()
    fun requestImport()
    fun requestPreImportBackup(preview: OfflineSaveImportPreview)
    fun confirmImport()
    fun cancelImport()
    fun dismissStatus()
}

/**
 * Coordinates Android Storage Access Framework (SAF) zero-permission document pickers,
 * UTF-8 bounded document reads, and mandatory read-back SHA-256 verification on write.
 */
@Composable
fun rememberSafOfflineSaveController(
    isOfflineMode: Boolean,
    transferState: OfflineSaveTransferUiState,
    onPrepareExport: suspend () -> Result<OfflineSaveExportResult>,
    onExportCompleted: (verified: Boolean, fileName: String?, callsign: String?, errorMessage: String?, cancelled: Boolean) -> Unit,
    onImportFileReadSuccess: (rawContent: String) -> Unit,
    onImportFileReadFailure: (message: String) -> Unit,
    onImportPickerCancelled: () -> Unit,
    onPreparePreImportBackup: suspend () -> Result<OfflineSaveExportResult>,
    onPreImportBackupResult: (verified: Boolean, fileName: String?, sha256: String?, errorMessage: String?) -> Unit,
    onConfirmImport: () -> Unit,
    onCancelImport: () -> Unit,
    onDismissStatus: () -> Unit,
): OfflineSaveTransferUiController {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingExportPackage by remember { mutableStateOf<OfflineSaveExportResult?>(null) }
    var pendingBackupPackage by remember { mutableStateOf<OfflineSaveExportResult?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(OfflineSaveExportSpec.MIME_TYPE_JSON),
    ) { uri: Uri? ->
        val pkg = pendingExportPackage
        pendingExportPackage = null
        if (uri == null || pkg == null) {
            onExportCompleted(false, null, null, null, true)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val writeResult = withContext(Dispatchers.IO) {
                OfflineSaveDocumentIo.writeAndVerifyExportDocument(
                    contentResolver = context.contentResolver,
                    uri = uri,
                    exportContent = pkg.serializedJson,
                    expectedPayloadSha256 = pkg.payloadSha256,
                )
            }
            writeResult.fold(
                onSuccess = { fileName ->
                    onExportCompleted(true, fileName, pkg.summary.callsign, null, false)
                },
                onFailure = { err ->
                    onExportCompleted(
                        false,
                        null,
                        pkg.summary.callsign,
                        err.localizedMessage ?: "Failed to write and verify exported save file.",
                        false,
                    )
                },
            )
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(OfflineSaveExportSpec.MIME_TYPE_JSON),
    ) { uri: Uri? ->
        val pkg = pendingBackupPackage
        pendingBackupPackage = null
        if (uri == null || pkg == null) {
            onPreImportBackupResult(
                false,
                null,
                null,
                "Backup was cancelled before saving. No backup file was created.",
            )
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val writeResult = withContext(Dispatchers.IO) {
                OfflineSaveDocumentIo.writeAndVerifyExportDocument(
                    contentResolver = context.contentResolver,
                    uri = uri,
                    exportContent = pkg.serializedJson,
                    expectedPayloadSha256 = pkg.payloadSha256,
                )
            }
            writeResult.fold(
                onSuccess = { fileName ->
                    onPreImportBackupResult(
                        true,
                        fileName ?: pkg.suggestedFileName,
                        pkg.payloadSha256,
                        null,
                    )
                },
                onFailure = { err ->
                    onPreImportBackupResult(
                        false,
                        null,
                        null,
                        err.localizedMessage ?: "Backup failed verification and could not be guaranteed.",
                    )
                },
            )
        }
    }

    val importPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) {
            onImportPickerCancelled()
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val readResult = withContext(Dispatchers.IO) {
                OfflineSaveDocumentIo.readDocumentText(context.contentResolver, uri)
            }
            readResult.fold(
                onSuccess = { raw -> onImportFileReadSuccess(raw) },
                onFailure = { err ->
                    onImportFileReadFailure(
                        err.localizedMessage ?: "Unable to read the selected save file.",
                    )
                },
            )
        }
    }

    return remember(isOfflineMode, transferState) {
        object : OfflineSaveTransferUiController {
            override val state: OfflineSaveTransferUiState = transferState

            override fun requestExport() {
                if (!isOfflineMode) return
                scope.launch {
                    onPrepareExport().onSuccess { pkg ->
                        pendingExportPackage = pkg
                        exportLauncher.launch(pkg.suggestedFileName)
                    }
                }
            }

            override fun requestImport() {
                if (!isOfflineMode) return
                importPickerLauncher.launch(arrayOf(OfflineSaveExportSpec.MIME_TYPE_JSON, "text/plain", "*/*"))
            }

            override fun requestPreImportBackup(preview: OfflineSaveImportPreview) {
                if (!isOfflineMode) return
                scope.launch {
                    onPreparePreImportBackup().fold(
                        onSuccess = { pkg ->
                            val backupName = OfflineSaveTransferSerializer.suggestedFileName(
                                callsign = pkg.summary.callsign,
                                exportedAtEpochMs = pkg.exportedAtEpochMs,
                                isBackup = true,
                            )
                            pendingBackupPackage = pkg
                            backupLauncher.launch(backupName)
                        },
                        onFailure = { err ->
                            onPreImportBackupResult(
                                false,
                                null,
                                null,
                                err.localizedMessage ?: "No valid current offline save exists to back up.",
                            )
                        },
                    )
                }
            }

            override fun confirmImport() = onConfirmImport()
            override fun cancelImport() = onCancelImport()
            override fun dismissStatus() = onDismissStatus()
        }
    }
}

@Composable
fun rememberViewModelOfflineSaveController(
    viewModel: GameViewModel,
    isOfflineMode: Boolean,
    transferState: OfflineSaveTransferUiState,
): OfflineSaveTransferUiController = rememberSafOfflineSaveController(
    isOfflineMode = isOfflineMode,
    transferState = transferState,
    onPrepareExport = { viewModel.prepareOfflineSaveExport() },
    onExportCompleted = { verified, fileName, callsign, errorMessage, cancelled ->
        viewModel.reportOfflineSaveExportOutcome(verified, fileName, callsign, errorMessage, cancelled)
    },
    onImportFileReadSuccess = { raw -> viewModel.inspectIncomingOfflineSave(raw) },
    onImportFileReadFailure = { msg -> viewModel.reportOfflineSaveReadFailure(msg) },
    onImportPickerCancelled = { viewModel.onOfflineSaveFilePickerCancelled() },
    onPreparePreImportBackup = { viewModel.preparePreImportBackupExport() },
    onPreImportBackupResult = { verified, fileName, sha256, errorMessage ->
        viewModel.onPreImportBackupResult(verified, fileName, sha256, errorMessage)
    },
    onConfirmImport = { viewModel.confirmOfflineSaveImport() },
    onCancelImport = { viewModel.cancelOfflineSaveImport() },
    onDismissStatus = { viewModel.dismissOfflineSaveTransferStatus() },
)

/**
 * Lightweight pre-login controller enabling offline save export/import from the AuthScreen Settings
 * modal using only the isolated local [OfflineGameRepository]. Never accesses Firebase Auth or cloud saves.
 */
@Composable
fun rememberPreLoginOfflineSaveController(): OfflineSaveTransferUiController {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val holder = remember(context.applicationContext) {
        PreLoginOfflineSaveStateHolder(context.applicationContext, scope)
    }
    return rememberSafOfflineSaveController(
        isOfflineMode = true,
        transferState = holder.uiState,
        onPrepareExport = { holder.prepareExport() },
        onExportCompleted = { verified, fileName, callsign, errorMessage, cancelled ->
            holder.onExportCompleted(verified, fileName, callsign, errorMessage, cancelled)
        },
        onImportFileReadSuccess = { raw -> holder.inspectIncoming(raw) },
        onImportFileReadFailure = { msg -> holder.onReadFailure(msg) },
        onImportPickerCancelled = { holder.onPickerCancelled() },
        onPreparePreImportBackup = { holder.prepareBackup() },
        onPreImportBackupResult = { verified, fileName, sha256, errorMessage ->
            holder.onBackupResult(verified, fileName, sha256, errorMessage)
        },
        onConfirmImport = { holder.confirmImport() },
        onCancelImport = { holder.cancelImport() },
        onDismissStatus = { holder.dismissStatus() },
    )
}

private class PreLoginOfflineSaveStateHolder(
    context: Context,
    private val scope: CoroutineScope,
) {
    private val repo = OfflineGameRepository(context.applicationContext)
    var uiState by mutableStateOf(OfflineSaveTransferUiState())

    suspend fun prepareExport(): Result<OfflineSaveExportResult> {
        uiState = uiState.copy(isBusy = true, statusMessage = null, statusIsError = false)
        val res = repo.exportOfflineSavePackage()
        res.onFailure { err ->
            uiState = uiState.copy(
                isBusy = false,
                statusMessage = err.localizedMessage ?: "No offline save available to export yet.",
                statusIsError = true,
            )
        }
        return res
    }

    fun onExportCompleted(
        verified: Boolean,
        fileName: String?,
        callsign: String?,
        errorMessage: String?,
        cancelled: Boolean,
    ) {
        uiState = when {
            cancelled -> uiState.copy(
                isBusy = false,
                statusMessage = "Export cancelled. Active offline save was not changed.",
                statusIsError = false,
            )
            verified -> uiState.copy(
                isBusy = false,
                statusMessage = "Exported offline save for ${callsign ?: "OfflineRanger"} to ${fileName ?: "selected file"} (SHA-256 verified).",
                statusIsError = false,
            )
            else -> uiState.copy(
                isBusy = false,
                statusMessage = errorMessage ?: "Export verification failed.",
                statusIsError = true,
            )
        }
    }

    fun inspectIncoming(raw: String) {
        scope.launch {
            uiState = uiState.copy(isBusy = true, statusMessage = null, statusIsError = false)
            repo.inspectOfflineSaveImport(raw)
                .onSuccess { preview ->
                    uiState = uiState.copy(
                        isBusy = false,
                        dialogState = OfflineSaveImportDialogState.AwaitingConfirmation(preview = preview),
                    )
                }
                .onFailure { err ->
                    val dialog = if (err is OfflineSaveImportValidationException) {
                        OfflineSaveImportDialogState.ValidationError(
                            code = err.invalid.code,
                            title = err.invalid.title,
                            message = err.invalid.message,
                        )
                    } else {
                        OfflineSaveImportDialogState.ValidationError(
                            code = OfflineSaveValidationErrorCode.INVALID_JSON,
                            title = "Could Not Validate Save File",
                            message = err.localizedMessage ?: "Selected file failed validation.",
                        )
                    }
                    uiState = uiState.copy(isBusy = false, dialogState = dialog)
                }
        }
    }

    fun onReadFailure(msg: String) {
        uiState = uiState.copy(
            isBusy = false,
            dialogState = OfflineSaveImportDialogState.ValidationError(
                code = OfflineSaveValidationErrorCode.EMPTY_OR_OVERSIZED,
                title = "Unable to Open Save File",
                message = msg,
            ),
        )
    }

    fun onPickerCancelled() {
        uiState = uiState.copy(
            isBusy = false,
            statusMessage = "Import cancelled. Your existing offline save was left untouched.",
            statusIsError = false,
        )
    }

    suspend fun prepareBackup(): Result<OfflineSaveExportResult> = repo.exportOfflineSavePackage()

    fun onBackupResult(
        verified: Boolean,
        fileName: String?,
        sha256: String?,
        errorMessage: String?,
    ) {
        val current = uiState.dialogState as? OfflineSaveImportDialogState.AwaitingConfirmation ?: return
        uiState = uiState.copy(
            dialogState = if (verified) {
                current.copy(
                    backupCreated = true,
                    backupFileName = fileName ?: "backup.json",
                    backupSha256 = sha256,
                    backupError = null,
                    isBusy = false,
                )
            } else {
                current.copy(
                    backupCreated = false,
                    backupFileName = null,
                    backupSha256 = null,
                    backupError = errorMessage ?: "Backup failed verification.",
                    isBusy = false,
                )
            },
        )
    }

    fun confirmImport() {
        val current = uiState.dialogState as? OfflineSaveImportDialogState.AwaitingConfirmation ?: return
        if (current.isBusy) return
        scope.launch {
            uiState = uiState.copy(isBusy = true, dialogState = current.copy(isBusy = true))
            repo.commitOfflineSaveImport(current.preview)
                .onSuccess { summary ->
                    uiState = uiState.copy(
                        isBusy = false,
                        dialogState = OfflineSaveImportDialogState.Idle,
                        statusMessage = "Imported offline save: ${summary.callsign} (Lv ${summary.level}, ${summary.unlockedRangersCount} Rangers).",
                        statusIsError = false,
                    )
                }
                .onFailure { err ->
                    val dialog = if (err is OfflineSaveImportValidationException) {
                        OfflineSaveImportDialogState.ValidationError(
                            code = err.invalid.code,
                            title = err.invalid.title,
                            message = err.invalid.message,
                        )
                    } else {
                        OfflineSaveImportDialogState.ValidationError(
                            code = OfflineSaveValidationErrorCode.SEMANTIC_VALIDATION_FAILED,
                            title = "Import Failed — Original Save Preserved",
                            message = (err.localizedMessage ?: "Storage write failed.") +
                                " Your existing offline save remains intact.",
                        )
                    }
                    uiState = uiState.copy(isBusy = false, dialogState = dialog)
                }
        }
    }

    fun cancelImport() {
        val wasAwaiting = uiState.dialogState is OfflineSaveImportDialogState.AwaitingConfirmation
        uiState = uiState.copy(
            isBusy = false,
            dialogState = OfflineSaveImportDialogState.Idle,
            statusMessage = if (wasAwaiting) {
                "Import cancelled. Your existing offline save was not changed."
            } else {
                uiState.statusMessage
            },
            statusIsError = false,
        )
    }

    fun dismissStatus() {
        uiState = uiState.copy(statusMessage = null, statusIsError = false)
    }
}
