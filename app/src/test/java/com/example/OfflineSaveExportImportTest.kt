package com.example

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.AndroidAtomicFileIo
import com.example.data.AtomicFileIo
import com.example.data.AtomicFileOfflineStorage
import com.example.data.GameDataRepository
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineProfileDto
import com.example.data.OfflineRangerDto
import com.example.data.OfflineSaveDocumentIo
import com.example.data.OfflineSaveEnvelope
import com.example.data.OfflineSaveExportEnvelope
import com.example.data.OfflineSaveExportSpec
import com.example.data.OfflineSaveImportDialogState
import com.example.data.OfflineSaveImportPreview
import com.example.data.OfflineSaveImportValidationException
import com.example.data.OfflineSaveIntegrity
import com.example.data.OfflineSaveKeys
import com.example.data.OfflineSaveMigrationMarker
import com.example.data.OfflineSaveRecoveryState
import com.example.data.OfflineSaveSlot
import com.example.data.OfflineSaveSnapshot
import com.example.data.OfflineSaveTransferSerializer
import com.example.data.OfflineSaveTransferUiState
import com.example.data.OfflineSaveValidationErrorCode
import com.example.data.OfflineSaveValidationResult
import com.example.data.OfflineSaveWriteException
import com.example.data.OfflineSessionPreferences
import com.example.data.OfflineZordDto
import com.example.data.SharedPreferencesOfflineStorage
import com.example.data.SharedPreferencesPendingBattleRewardStorage
import com.example.model.BattleTowerId
import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.LeaderboardEntry
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.PvpLog
import com.example.model.PvpProfile
import com.example.model.SecureRewardClaimEngine
import com.example.model.StoryDifficulty
import com.example.ui.components.SettingsModal
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.StartupRecoveryUiState
import com.example.viewmodel.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

/**
 * Batch 3 Comprehensive Regression & Verification Suite:
 * - Successful offline save export (portable, versioned, SHA-256 checksummed, zero credentials, read-only)
 * - Successful compatible offline save import (including prior app version migration into dual-slot storage)
 * - Cryptographic integrity verification (payload & envelope header tampering detection)
 * - Rejected malformed, truncated, incomplete, forbidden-credential, wrong-appId, non-offline files
 * - Explicit rejection of future unsupported format/snapshot versions without auto-downgrade
 * - User cancellation at picker, confirm dialog, and post-backup without changing active save
 * - Pre-import verified backup creation & independent re-import recovery
 * - Pre-import backup failure handling (write failure / read-back verification mismatch)
 * - Import failure rollback preserving original valid dual-slot save intact
 * - Atomic A/B slot alternation, backup recovery, CorruptedAllSlots recovery, and legacy marker update
 * - Strict cloud profile isolation across Repository, ViewModel, and Settings UI
 * - SettingsModal UI & Compose Robolectric verification (48dp touch targets, dialogs, warnings)
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class OfflineSaveExportImportTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var savesDir: File
    private val uid = OfflineGameRepository.OFFLINE_USER_ID
    private val testDispatcher = UnconfinedTestDispatcher()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(OfflineSessionPreferences.SESSION_PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(SharedPreferencesPendingBattleRewardStorage.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(SharedPreferencesPendingBattleRewardStorage.OFFLINE_PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        savesDir = File(context.filesDir, AtomicFileOfflineStorage.DIRECTORY_NAME)
        if (savesDir.exists()) {
            savesDir.deleteRecursively()
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildRichSnapshot(
        callsign: String = "AlphaExportRanger",
        level: Long = 14L,
        coins: Long = 4250L,
        crystals: Long = 910L,
        completedMissions: Long = 11L,
        pvpWins: Long = 7L,
        unlockedRangerIds: Set<String> = setOf("mmpr_red", "mmpr_green", "mmpr_white", "zeo_gold"),
        unlockedZordIds: Set<String> = setOf("zord_dino_megazord", "zord_dragonzord", "zord_thunder_megazord"),
    ): OfflineSaveSnapshot {
        val profile = OfflineProfileDto(
            userId = uid,
            callsign = callsign,
            level = level,
            xp = 775L,
            powerCoins = coins,
            morphinCrystals = crystals,
            supplyKeys = 19L,
            upgradeCores = 42L,
            zordAlloys = 31L,
            pvpRating = 1520L,
            pvpWins = pvpWins,
            completedMissions = completedMissions,
            missionStars = mapOf("m_1_1" to 3L, "m_1_2" to 2L),
            squadIds = listOf("mmpr_red", "mmpr_white", "zeo_gold"),
            activeZordId = "zord_thunder_megazord",
            settingsFontSizeScale = 1.15f,
            settingsTextFontFamily = "clean",
            claimedRewardLedger = listOf("battle:export_check_1"),
        )
        val rangers = unlockedRangerIds.mapIndexed { idx, id ->
            OfflineRangerDto(
                rangerId = id,
                unlocked = true,
                shards = 15L + idx,
                level = 5L + idx,
                stars = 3L,
                prestigeLevel = if (idx == 0) 1L else 0L,
            )
        }
        val zords = unlockedZordIds.mapIndexed { idx, id ->
            OfflineZordDto(
                zordId = id,
                unlocked = true,
                shards = 10L + idx,
                level = 4L + idx,
                stars = 2L,
            )
        }
        return OfflineSaveSnapshot(profile = profile, rangers = rangers, zords = zords)
    }

    private suspend fun seedAtomicRepoWithProgression(
        callsign: String = "ActiveHero",
        coinsToGrant: Int = 500,
    ): Pair<AtomicFileOfflineStorage, OfflineGameRepository> {
        val storage = AtomicFileOfflineStorage(context)
        val repo = OfflineGameRepository(
            storage = storage,
            ioDispatcher = null,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initial = repo.observeProfile(uid).first()!!
        repo.recordBattleRewards(
            profile = initial,
            coinsDelta = coinsToGrant,
            crystalsDelta = 75,
            keysDelta = 2,
            passXpDelta = 60,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 240,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = "earth_m1",
            starsEarned = 3,
            gemColor = null,
            gemTier = null,
            gemAmount = 0,
            bonusLowerTierGemAmount = 0,
            storyDifficulty = StoryDifficulty.NORMAL,
            battleInstanceId = "seed_battle_$callsign",
        )
        repo.updateUserSettings(
            profile = repo.observeProfile(uid).first()!!.copy(callsign = callsign),
            brightness = 1.1f,
            screenShake = false,
            masterVolume = 0.8f,
            musicVolume = 0.7f,
            sfxVolume = 0.9f,
            muted = false,
            haptics = true,
            reducedFlashes = true,
            notifications = false,
            fontSizeScale = 1.2f,
            textFontFamily = "clean",
        )
        return storage to repo
    }

    // 1. Successful offline save export
    @Test
    fun exportProducesVersionedChecksummedPortableFileWithNoCredentialsAndLeavesActiveSaveUntouched() = runBlocking {
        val (storage, repo) = seedAtomicRepoWithProgression(callsign = "JasonLeeScott", coinsToGrant = 1234)
        val beforeKeys = storage.allKeys().associateWith { storage.readKey(it) }
        val beforeProfile = repo.observeProfile(uid).first()!!

        val exportResult = repo.exportOfflineSavePackageWithClock { 1_760_000_000_000L }.getOrThrow()

        // Active storage files & metadata remain 100% unmodified by export.
        val afterKeys = storage.allKeys().associateWith { storage.readKey(it) }
        assertEquals(beforeKeys, afterKeys)
        assertEquals(beforeProfile, repo.observeProfile(uid).first())

        val envelope = json.decodeFromString<OfflineSaveExportEnvelope>(exportResult.serializedJson)
        assertEquals(OfflineSaveExportSpec.FORMAT_ID, envelope.formatId)
        assertEquals(OfflineSaveExportSpec.CURRENT_FORMAT_VERSION, envelope.formatVersion)
        assertEquals(OfflineSaveKeys.CURRENT_FORMAT_VERSION, envelope.snapshotFormatVersion)
        assertEquals(OfflineSaveExportSpec.APP_ID, envelope.appId)
        assertEquals(OfflineSaveExportSpec.PROFILE_SCOPE_OFFLINE, envelope.profileScope)
        assertEquals(OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256, envelope.checksumAlgorithm)
        assertEquals(OfflineSaveIntegrity.sha256Hex(envelope.payloadJson), envelope.payloadSha256)

        // Ensure no credentials, auth tokens, or Firebase secrets exist anywhere in exported JSON.
        val lower = exportResult.serializedJson.lowercase()
        listOf("idtoken", "accesstoken", "refreshtoken", "authtoken", "firebasetoken", "password", "clientsecret", "apikey")
            .forEach { forbidden ->
                assertFalse("Export must not contain credential field $forbidden", lower.contains("\"$forbidden\""))
            }

        // Verify export parses back cleanly via import validator.
        val validation = OfflineSaveTransferSerializer.parseAndValidateImport(exportResult.serializedJson)
        assertTrue(validation is OfflineSaveValidationResult.Valid)
        val valid = validation as OfflineSaveValidationResult.Valid
        assertEquals(beforeProfile.powerCoins, valid.summary.powerCoins)
        assertEquals(beforeProfile.morphinCrystals, valid.summary.morphinCrystals)
    }

    // 2. Successful compatible offline save import (including older compatible app version)
    @Test
    fun importCompatibleSaveReplacesOfflineProgressAtomicallyAndPersistsAcrossReopen() = runBlocking {
        val (storage, repo) = seedAtomicRepoWithProgression(callsign = "InitialUser", coinsToGrant = 100)
        val initialCoins = repo.observeProfile(uid).first()!!.powerCoins

        val incomingSnap = buildRichSnapshot(
            callsign = "TransferredTommy",
            level = 18L,
            coins = 8888L,
            crystals = 1440L,
            completedMissions = 15L,
            pvpWins = 9L,
        )
        val legacyCompatibleExport = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = incomingSnap,
            payloadJson = json.encodeToString(incomingSnap),
            exportedAtEpochMs = 1_755_000_000_000L,
            appVersionCode = 41,
            appVersionName = "41.0",
        )

        val preview = repo.inspectOfflineSaveImport(legacyCompatibleExport.serializedJson).getOrThrow()
        assertEquals("TransferredTommy", preview.incomingSummary.callsign)
        assertEquals(8888L, preview.incomingSummary.powerCoins)
        assertEquals(initialCoins, preview.currentSaveSummary?.powerCoins)

        // Inspection alone must NOT change active save.
        assertEquals(initialCoins, repo.observeProfile(uid).first()!!.powerCoins)

        val summary = repo.commitOfflineSaveImport(preview).getOrThrow()
        assertEquals("TransferredTommy", summary.callsign)
        assertEquals(8888L, summary.powerCoins)

        val liveProfile = repo.observeProfile(uid).first()!!
        assertEquals("TransferredTommy", liveProfile.callsign)
        assertEquals(18L, liveProfile.level)
        assertEquals(8888L, liveProfile.powerCoins)
        assertEquals(1440L, liveProfile.morphinCrystals)
        assertEquals(9L, liveProfile.pvpWins)
        val ownedRangers = repo.observeOwnedRangers(uid).first()
        assertTrue(ownedRangers.first { it.rangerId == "zeo_gold" }.unlocked)

        // Cold restart using an independent AtomicFileOfflineStorage instance reads imported state.
        val reopenedRepo = OfflineGameRepository(
            storage = storage.reopen(),
            ioDispatcher = null,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        assertTrue(reopenedRepo.ensurePlayerInitialized().isSuccess)
        val reloadedProfile = reopenedRepo.observeProfile(uid).first()!!
        assertEquals("TransferredTommy", reloadedProfile.callsign)
        assertEquals(8888L, reloadedProfile.powerCoins)
        assertEquals(18L, reloadedProfile.level)
    }

    // 3. Integrity verification (payload AND envelope tampering)
    @Test
    fun tamperedPayloadOrEnvelopeMetadataFailsIntegrityVerification() = runBlocking {
        val snap = buildRichSnapshot(callsign = "TamperGuard", coins = 5000L)
        val exported = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = snap,
            payloadJson = json.encodeToString(snap),
            exportedAtEpochMs = 1_760_000_000_000L,
        )

        // 3a. Tamper inside payload (e.g., coins modified without updating checksums)
        val tamperedPayload = exported.serializedJson.replace("5000", "9999999")
        val payloadCheck = OfflineSaveTransferSerializer.parseAndValidateImport(tamperedPayload)
        assertTrue(payloadCheck is OfflineSaveValidationResult.Invalid)
        assertEquals(
            OfflineSaveValidationErrorCode.INTEGRITY_CHECK_FAILED,
            (payloadCheck as OfflineSaveValidationResult.Invalid).code,
        )

        // 3b. Tamper inside envelope metadata while keeping payload untouched
        val envelope = json.decodeFromString<OfflineSaveExportEnvelope>(exported.serializedJson)
        val tamperedHeaderJson = json.encodeToString(envelope.copy(exportedAtEpochMs = envelope.exportedAtEpochMs + 1L))
        val headerCheck = OfflineSaveTransferSerializer.parseAndValidateImport(tamperedHeaderJson)
        assertTrue(headerCheck is OfflineSaveValidationResult.Invalid)
        assertEquals(
            OfflineSaveValidationErrorCode.INTEGRITY_CHECK_FAILED,
            (headerCheck as OfflineSaveValidationResult.Invalid).code,
        )
    }

    // 4. Corrupted and incomplete file rejection
    @Test
    fun corruptedIncompleteMalformedAndCredentialBearingFilesAreRejectedSafely() = runBlocking {
        val validSnap = buildRichSnapshot()

        // Blank & random garbage
        assertEquals(
            OfflineSaveValidationErrorCode.EMPTY_OR_OVERSIZED,
            (OfflineSaveTransferSerializer.parseAndValidateImport("   ") as OfflineSaveValidationResult.Invalid).code,
        )
        assertEquals(
            OfflineSaveValidationErrorCode.INVALID_JSON,
            (OfflineSaveTransferSerializer.parseAndValidateImport("{broken json") as OfflineSaveValidationResult.Invalid).code,
        )

        // Wrong format identifier
        val wrongFmtEnv = json.encodeToString(
            OfflineSaveExportEnvelope(
                formatId = "other_game_save",
                exportedAtEpochMs = 100L,
                payloadSha256 = "abc",
                envelopeSha256 = "def",
                payloadJson = "{}",
            ),
        )
        assertEquals(
            OfflineSaveValidationErrorCode.INVALID_FORMAT_ID,
            (OfflineSaveTransferSerializer.parseAndValidateImport(wrongFmtEnv) as OfflineSaveValidationResult.Invalid).code,
        )

        // Wrong appId (different app)
        val wrongAppPayload = json.encodeToString(validSnap)
        val wrongAppSha = OfflineSaveIntegrity.sha256Hex(wrongAppPayload)
        val wrongAppEnv = OfflineSaveExportEnvelope(
            appId = "com.example.untrusted.other",
            exportedAtEpochMs = 1_760_000_000_000L,
            payloadSha256 = wrongAppSha,
            envelopeSha256 = OfflineSaveTransferSerializer.computeEnvelopeDigestHex(
                OfflineSaveExportSpec.FORMAT_ID,
                1,
                2,
                "com.example.untrusted.other",
                49,
                "49.0",
                "offline",
                1_760_000_000_000L,
                "SHA-256",
                wrongAppSha,
            ),
            payloadJson = wrongAppPayload,
        )
        assertEquals(
            OfflineSaveValidationErrorCode.INCOMPATIBLE_APP_ID,
            (OfflineSaveTransferSerializer.parseAndValidateImport(json.encodeToString(wrongAppEnv)) as OfflineSaveValidationResult.Invalid).code,
        )

        // Incomplete payload (missing required profile fields / empty rangers, even if checksummed!)
        val incompletePayload = """{"profile":{"userId":"$uid"},"rangers":[],"zords":[]}"""
        val incSha = OfflineSaveIntegrity.sha256Hex(incompletePayload)
        val incEnv = OfflineSaveExportEnvelope(
            exportedAtEpochMs = 1_760_000_000_000L,
            payloadSha256 = incSha,
            envelopeSha256 = OfflineSaveTransferSerializer.computeEnvelopeDigestHex(
                OfflineSaveExportSpec.FORMAT_ID,
                1,
                2,
                OfflineSaveExportSpec.APP_ID,
                49,
                "49.0",
                "offline",
                1_760_000_000_000L,
                "SHA-256",
                incSha,
            ),
            payloadJson = incompletePayload,
        )
        assertEquals(
            OfflineSaveValidationErrorCode.INCOMPLETE_PAYLOAD,
            (OfflineSaveTransferSerializer.parseAndValidateImport(json.encodeToString(incEnv)) as OfflineSaveValidationResult.Invalid).code,
        )

        // Non-offline userId even if signed
        val cloudSpoofSnap = validSnap.copy(profile = validSnap.profile.copy(userId = "google_uid_xyz"))
        val cloudExport = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = cloudSpoofSnap,
            payloadJson = json.encodeToString(cloudSpoofSnap),
            exportedAtEpochMs = 1_760_000_000_000L,
        )
        assertEquals(
            OfflineSaveValidationErrorCode.INCOMPLETE_PAYLOAD,
            (OfflineSaveTransferSerializer.parseAndValidateImport(cloudExport.serializedJson) as OfflineSaveValidationResult.Invalid).code,
        )

        // Forbidden credential key inside payload JSON even if signed
        val credPayload = json.encodeToString(validSnap).dropLast(1) + ""","idToken":"leak_secret"}"""
        val credSha = OfflineSaveIntegrity.sha256Hex(credPayload)
        val credEnv = OfflineSaveExportEnvelope(
            exportedAtEpochMs = 1_760_000_000_000L,
            payloadSha256 = credSha,
            envelopeSha256 = OfflineSaveTransferSerializer.computeEnvelopeDigestHex(
                OfflineSaveExportSpec.FORMAT_ID,
                1,
                2,
                OfflineSaveExportSpec.APP_ID,
                49,
                "49.0",
                "offline",
                1_760_000_000_000L,
                "SHA-256",
                credSha,
            ),
            payloadJson = credPayload,
        )
        assertEquals(
            OfflineSaveValidationErrorCode.CONTAINS_FORBIDDEN_CREDENTIALS,
            (OfflineSaveTransferSerializer.parseAndValidateImport(json.encodeToString(credEnv)) as OfflineSaveValidationResult.Invalid).code,
        )
    }

    // 5. Unsupported future-version rejection
    @Test
    fun unsupportedFutureFormatOrSnapshotVersionsAreRejectedWithoutAutoDowngrading() = runBlocking {
        val (storage, repo) = seedAtomicRepoWithProgression(callsign = "CurrentV49")
        val beforeSnapshot = storage.allKeys().associateWith { storage.readKey(it) }

        val futureFormatJson = """
            {
              "formatId": "${OfflineSaveExportSpec.FORMAT_ID}",
              "formatVersion": 99,
              "snapshotFormatVersion": 2,
              "futureExperimentalHeader": true
            }
        """.trimIndent()
        val formatRes = OfflineSaveTransferSerializer.parseAndValidateImport(futureFormatJson)
        assertTrue(formatRes is OfflineSaveValidationResult.Invalid)
        assertEquals(
            OfflineSaveValidationErrorCode.UNSUPPORTED_FUTURE_VERSION,
            (formatRes as OfflineSaveValidationResult.Invalid).code,
        )

        val futureSnapshotJson = """
            {
              "formatId": "${OfflineSaveExportSpec.FORMAT_ID}",
              "formatVersion": 1,
              "snapshotFormatVersion": 99,
              "appId": "${OfflineSaveExportSpec.APP_ID}"
            }
        """.trimIndent()
        val snapRes = OfflineSaveTransferSerializer.parseAndValidateImport(futureSnapshotJson)
        assertTrue(snapRes is OfflineSaveValidationResult.Invalid)
        assertEquals(
            OfflineSaveValidationErrorCode.UNSUPPORTED_FUTURE_VERSION,
            (snapRes as OfflineSaveValidationResult.Invalid).code,
        )

        val inspectErr = repo.inspectOfflineSaveImport(futureFormatJson).exceptionOrNull()
        assertTrue(inspectErr is OfflineSaveImportValidationException)
        assertEquals(
            OfflineSaveValidationErrorCode.UNSUPPORTED_FUTURE_VERSION,
            (inspectErr as OfflineSaveImportValidationException).invalid.code,
        )

        // Active storage completely untouched.
        assertEquals(beforeSnapshot, storage.allKeys().associateWith { storage.readKey(it) })
        assertTrue(
            repo.observeProfile(uid).first()!!.claimedRewardLedger
                .contains(SecureRewardClaimEngine.battleRewardClaimId("seed_battle_CurrentV49")),
        )
    }

    // 6. Cancellation before replacement (at picker, in confirmation dialog, and after backup)
    @Test
    fun cancellingImportAtAnyStageLeavesOriginalActiveSaveUntouched() = runBlocking {
        val (storage, repo) = seedAtomicRepoWithProgression(callsign = "StayUntouched", coinsToGrant = 321)
        val originalProfile = repo.observeProfile(uid).first()!!
        val originalRaw = storage.allKeys().associateWith { storage.readKey(it) }

        val vm = GameViewModel(repository = repo, currentUserId = uid)
        vm.dashboardState.first { it is UiState.Success }

        // 6a. Cancel at SAF file picker
        vm.onOfflineSaveFilePickerCancelled()
        assertEquals(OfflineSaveImportDialogState.Idle, vm.offlineSaveTransferState.value.dialogState)
        assertEquals(originalRaw, storage.allKeys().associateWith { storage.readKey(it) })

        // 6b. Inspect valid incoming file -> enter confirmation -> create verified backup -> then cancel
        val incoming = buildRichSnapshot(callsign = "ReplacementAttempt", coins = 9999L)
        val exportPkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = incoming,
            payloadJson = json.encodeToString(incoming),
            exportedAtEpochMs = 1_760_000_000_000L,
        )
        vm.inspectIncomingOfflineSave(exportPkg.serializedJson)
        assertTrue(vm.offlineSaveTransferState.value.dialogState is OfflineSaveImportDialogState.AwaitingConfirmation)

        vm.onPreImportBackupResult(
            verified = true,
            fileName = "backup_stay.json",
            sha256 = "dummy_verified_sha",
        )
        val awaiting = vm.offlineSaveTransferState.value.dialogState as OfflineSaveImportDialogState.AwaitingConfirmation
        assertTrue(awaiting.backupCreated)

        vm.cancelOfflineSaveImport()
        assertEquals(OfflineSaveImportDialogState.Idle, vm.offlineSaveTransferState.value.dialogState)
        assertEquals(originalProfile.powerCoins, repo.observeProfile(uid).first()!!.powerCoins)
        assertEquals(originalProfile.callsign, repo.observeProfile(uid).first()!!.callsign)
        assertTrue(
            repo.observeProfile(uid).first()!!.claimedRewardLedger
                .contains(SecureRewardClaimEngine.battleRewardClaimId("seed_battle_StayUntouched")),
        )
        assertEquals(originalRaw, storage.allKeys().associateWith { storage.readKey(it) })
    }

    // 7. Backup creation before replacement + independent re-import verification
    @Test
    fun preImportBackupVerifiesWrittenFileViaReadBackAndCanRestoreOriginalSave() = runBlocking {
        val (_, repo) = seedAtomicRepoWithProgression(callsign = "OriginalPreBackup", coinsToGrant = 777)
        val originalCoins = repo.observeProfile(uid).first()!!.powerCoins

        val vm = GameViewModel(repository = repo, currentUserId = uid)
        vm.dashboardState.first { it is UiState.Success }

        val incoming = buildRichSnapshot(callsign = "NewImportedHero", coins = 5555L, level = 20L)
        val incomingPkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = incoming,
            payloadJson = json.encodeToString(incoming),
            exportedAtEpochMs = 1_760_000_000_000L,
        )
        vm.inspectIncomingOfflineSave(incomingPkg.serializedJson)
        assertTrue(vm.offlineSaveTransferState.value.dialogState is OfflineSaveImportDialogState.AwaitingConfirmation)

        // Prepare backup & write via OfflineSaveDocumentIo with mandatory read-back check to a real temp file Uri.
        val backupFile = File(context.cacheDir, "verified_pre_import_backup.json").apply { delete() }
        val backupPkg = vm.preparePreImportBackupExport().getOrThrow()
        val writeRes = OfflineSaveDocumentIo.writeAndVerifyExportDocument(
            contentResolver = context.contentResolver,
            uri = Uri.fromFile(backupFile),
            exportContent = backupPkg.serializedJson,
            expectedPayloadSha256 = backupPkg.payloadSha256,
        )
        assertTrue(writeRes.isSuccess)
        vm.onPreImportBackupResult(
            verified = true,
            fileName = backupFile.name,
            sha256 = backupPkg.payloadSha256,
        )
        val awaiting = vm.offlineSaveTransferState.value.dialogState as OfflineSaveImportDialogState.AwaitingConfirmation
        assertTrue(awaiting.backupCreated)
        assertNull(awaiting.backupError)

        // Confirm replacement with incoming save.
        vm.confirmOfflineSaveImport()
        assertEquals("NewImportedHero", repo.observeProfile(uid).first()!!.callsign)
        assertEquals(5555L, repo.observeProfile(uid).first()!!.powerCoins)

        // Now read back the backup file independently and verify it restores the original progression!
        val restoredRaw = OfflineSaveDocumentIo.readDocumentText(context.contentResolver, Uri.fromFile(backupFile)).getOrThrow()
        val restorePreview = repo.inspectOfflineSaveImport(restoredRaw).getOrThrow()
        assertTrue(repo.commitOfflineSaveImport(restorePreview).isSuccess)
        val restoredProfile = repo.observeProfile(uid).first()!!
        assertEquals("OfflineRanger", restoredProfile.callsign)
        assertEquals(originalCoins, restoredProfile.powerCoins)
        assertTrue(
            restoredProfile.claimedRewardLedger
                .contains(SecureRewardClaimEngine.battleRewardClaimId("seed_battle_OriginalPreBackup")),
        )
    }

    // 8. Backup creation failure (unverified write / read-back mismatch / cancelled picker)
    @Test
    fun backupCreationFailureOrReadBackMismatchNeverClaimsBackupExistsAndPreservesSave() = runBlocking {
        val (_, repo) = seedAtomicRepoWithProgression(callsign = "GuardBackupFailure", coinsToGrant = 444)
        val originalCoins = repo.observeProfile(uid).first()!!.powerCoins
        val vm = GameViewModel(repository = repo, currentUserId = uid)
        vm.dashboardState.first { it is UiState.Success }

        val incoming = buildRichSnapshot(callsign = "IncomingHero", coins = 9000L)
        val incomingPkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = incoming,
            payloadJson = json.encodeToString(incoming),
            exportedAtEpochMs = 1_760_000_000_000L,
        )
        vm.inspectIncomingOfflineSave(incomingPkg.serializedJson)

        val backupPkg = vm.preparePreImportBackupExport().getOrThrow()

        // Register a FaultInjecting ContentProvider that corrupts data returned on read-back!
        val authority = "com.example.test.corrupt_backup_provider"
        CorruptReadBackContentProvider.reset(simulateWriteFailure = false, tamperReadBack = true)
        Robolectric.buildContentProvider(CorruptReadBackContentProvider::class.java).create(authority)

        val corruptUri = Uri.parse("content://$authority/backup.json")
        val corruptWriteResult = OfflineSaveDocumentIo.writeAndVerifyExportDocument(
            contentResolver = context.contentResolver,
            uri = corruptUri,
            exportContent = backupPkg.serializedJson,
            expectedPayloadSha256 = backupPkg.payloadSha256,
        )
        assertTrue("Read-back tampering MUST fail backup verification", corruptWriteResult.isFailure)

        vm.onPreImportBackupResult(
            verified = false,
            errorMessage = corruptWriteResult.exceptionOrNull()?.localizedMessage,
        )
        val awaiting = vm.offlineSaveTransferState.value.dialogState as OfflineSaveImportDialogState.AwaitingConfirmation
        assertFalse("Must never claim backup exists on verification failure", awaiting.backupCreated)
        assertNotNull(awaiting.backupError)

        // Also test write failure (openOutputStream fails / null).
        CorruptReadBackContentProvider.reset(simulateWriteFailure = true, tamperReadBack = false)
        val writeFailResult = OfflineSaveDocumentIo.writeAndVerifyExportDocument(
            contentResolver = context.contentResolver,
            uri = corruptUri,
            exportContent = backupPkg.serializedJson,
            expectedPayloadSha256 = backupPkg.payloadSha256,
        )
        assertTrue(writeFailResult.isFailure)

        // Original active save remains untouched.
        val preservedProfile = repo.observeProfile(uid).first()!!
        assertEquals("OfflineRanger", preservedProfile.callsign)
        assertEquals(originalCoins, preservedProfile.powerCoins)
        assertTrue(
            preservedProfile.claimedRewardLedger
                .contains(SecureRewardClaimEngine.battleRewardClaimId("seed_battle_GuardBackupFailure")),
        )
    }

    // 9. Import failure preserving original save intact
    @Test
    fun storageFailureDuringImportPreservesOriginalSaveAndLastKnownGoodSlot() = runBlocking {
        val baseStorage = InMemoryOfflineStorage()
        val failNextSlotWrite = java.util.concurrent.atomic.AtomicBoolean(false)
        val faultStorage = object : InMemoryOfflineStorage() {
            override fun readKey(key: String): String? = baseStorage.readKey(key)
            override fun writeKeySync(key: String, value: String): Boolean {
                if (failNextSlotWrite.get() && (key == OfflineSaveKeys.KEY_SLOT_A || key == OfflineSaveKeys.KEY_SLOT_B)) {
                    throw IOException("Simulated disk write failure mid-import")
                }
                return baseStorage.writeKeySync(key, value)
            }
            override fun writeBatchSync(updates: Map<String, String?>): Boolean = baseStorage.writeBatchSync(updates)
            override fun removeKeySync(key: String): Boolean = baseStorage.removeKeySync(key)
            override fun allKeys(): Set<String> = baseStorage.allKeys()
        }

        val repo = OfflineGameRepository(storage = faultStorage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val orig = repo.observeProfile(uid).first()!!
        repo.recordBattleRewards(
            profile = orig,
            coinsDelta = 650,
            crystalsDelta = 0,
            keysDelta = 0,
            passXpDelta = 0,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 100,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = false,
            isBattleVictory = true,
            missionId = null,
            starsEarned = 0,
            gemColor = null,
            gemTier = null,
            gemAmount = 0,
            bonusLowerTierGemAmount = 0,
            storyDifficulty = StoryDifficulty.NORMAL,
            battleInstanceId = "orig_safe_1",
        )
        val preFailureCoins = repo.observeProfile(uid).first()!!.powerCoins
        val preFailureSnapshot = baseStorage.rawSnapshot()

        val incoming = buildRichSnapshot(callsign = "FailedImport", coins = 99999L)
        val pkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = incoming,
            payloadJson = json.encodeToString(incoming),
            exportedAtEpochMs = 1_760_000_000_000L,
        )
        val preview = repo.inspectOfflineSaveImport(pkg.serializedJson).getOrThrow()

        // Inject storage write failure for the import commit!
        failNextSlotWrite.set(true)
        val commitRes = repo.commitOfflineSaveImport(preview)
        assertTrue(commitRes.isFailure)
        assertTrue(commitRes.exceptionOrNull() is OfflineSaveWriteException)

        // Original storage bytes and live profile MUST remain untouched!
        assertEquals(preFailureSnapshot, baseStorage.rawSnapshot())
        assertEquals(preFailureCoins, repo.observeProfile(uid).first()!!.powerCoins)

        // Reopening repository recovers 100% of original save.
        failNextSlotWrite.set(false)
        val reopened = OfflineGameRepository(storage = baseStorage)
        assertTrue(reopened.ensurePlayerInitialized().isSuccess)
        assertEquals(preFailureCoins, reopened.observeProfile(uid).first()!!.powerCoins)
    }

    // 10. Atomic replacement, A/B slot alternation, backup fallback, CorruptedAllSlots recovery, & legacy marker sync
    @Test
    fun atomicReplacementAlternatesSlotsRecoversCorruptedDualSlotAndSupersedesLegacyPrefs() = runBlocking {
        // 10a. Seed legacy SharedPreferences before AtomicFile migration runs, then import pre-login.
        val legacyPrefs = SharedPreferencesOfflineStorage(context)
        val legacyOldSnap = buildRichSnapshot(callsign = "OldLegacySave", coins = 250L, level = 3L)
        val legacyEnv = OfflineSaveEnvelope(
            formatVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
            generation = 10L,
            slot = OfflineSaveSlot.A.id,
            savedAtEpochMs = 1_700_000_000_000L,
            payloadSha256 = OfflineSaveIntegrity.sha256Hex(json.encodeToString(legacyOldSnap)),
            payloadJson = json.encodeToString(legacyOldSnap),
        )
        legacyPrefs.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, OfflineSaveIntegrity.encodeEnvelope(legacyEnv))
        legacyPrefs.writeKeySync(OfflineSaveKeys.KEY_ACTIVE_SLOT, OfflineSaveSlot.A.id)
        legacyPrefs.writeKeySync(OfflineSaveKeys.KEY_LAST_GENERATION, "10")

        val atomicStorage = AtomicFileOfflineStorage(context)
        val preLoginRepo = OfflineGameRepository(
            storage = atomicStorage,
            ioDispatcher = null,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        val newSnap = buildRichSnapshot(callsign = "ImportedOverLegacy", coins = 4444L, level = 15L)
        val newPkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = newSnap,
            payloadJson = json.encodeToString(newSnap),
            exportedAtEpochMs = 1_760_000_000_000L,
        )
        val preview = preLoginRepo.inspectOfflineSaveImport(newPkg.serializedJson).getOrThrow()
        assertEquals("OldLegacySave", preview.currentSaveSummary?.callsign)
        assertTrue(preLoginRepo.commitOfflineSaveImport(preview).isSuccess)

        val genAfterImport = atomicStorage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)!!.toLong()
        assertTrue("Imported generation ($genAfterImport) must exceed legacy gen 10", genAfterImport > 10L)
        val marker = atomicStorage.readMigrationMarker()
        assertEquals(OfflineSaveMigrationMarker.STATUS_COMPLETED, marker?.status)

        // Cold restart MUST load ImportedOverLegacy, never OldLegacySave.
        val afterRestartRepo = OfflineGameRepository(
            storage = atomicStorage.reopen(),
            ioDispatcher = null,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        assertTrue(afterRestartRepo.ensurePlayerInitialized().isSuccess)
        assertEquals("ImportedOverLegacy", afterRestartRepo.observeProfile(uid).first()!!.callsign)
        val firstImportSlot = atomicStorage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT)!!

        // 10b. Second import alternates slots (A <-> B) and keeps previous slot intact for backup recovery.
        val secondSnap = buildRichSnapshot(callsign = "SecondImportedHero", coins = 7777L, level = 22L)
        val secondPkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = secondSnap,
            payloadJson = json.encodeToString(secondSnap),
            exportedAtEpochMs = 1_760_100_000_000L,
        )
        val secondPreview = afterRestartRepo.inspectOfflineSaveImport(secondPkg.serializedJson).getOrThrow()
        assertTrue(afterRestartRepo.commitOfflineSaveImport(secondPreview).isSuccess)
        val secondImportSlot = atomicStorage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT)!!
        assertNotEquals("Dual slots must alternate on import", firstImportSlot, secondImportSlot)

        // Corrupt newest slot -> recovery cleanly falls back to first imported slot!
        val newestSlotKey = if (secondImportSlot == "A") OfflineSaveKeys.KEY_SLOT_A else OfflineSaveKeys.KEY_SLOT_B
        atomicStorage.writeKeySync(newestSlotKey, "{corrupt_newest_import")
        val fallbackRepo = OfflineGameRepository(
            storage = atomicStorage.reopen(),
            ioDispatcher = null,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        assertTrue(fallbackRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(fallbackRepo.currentSaveRecoveryState() is OfflineSaveRecoveryState.RecoveredFromBackup)
        assertEquals("ImportedOverLegacy", fallbackRepo.observeProfile(uid).first()!!.callsign)

        // 10c. CorruptedAllSlots recovery via Import: corrupt BOTH slots on disk, trigger fail-closed,
        // then restore via import!
        atomicStorage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, "{corrupt_a")
        atomicStorage.writeKeySync(OfflineSaveKeys.KEY_SLOT_B, "{corrupt_b")
        val corruptedRepo = OfflineGameRepository(
            storage = atomicStorage.reopen(),
            ioDispatcher = null,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        assertTrue(corruptedRepo.ensurePlayerInitialized().isFailure)
        assertTrue(corruptedRepo.currentSaveRecoveryState() is OfflineSaveRecoveryState.CorruptedAllSlots)

        val recoveryVm = GameViewModel(repository = corruptedRepo, currentUserId = uid)
        recoveryVm.inspectIncomingOfflineSave(secondPkg.serializedJson)
        recoveryVm.confirmOfflineSaveImport()
        assertEquals("SecondImportedHero", corruptedRepo.observeProfile(uid).first()!!.callsign)
        assertTrue(recoveryVm.startupRecoveryState.value is StartupRecoveryUiState.Ready)
    }

    // 11. Cloud profile isolation (Repository, ViewModel, and Settings UI)
    @Test
    fun cloudModeIsolatesOfflineSaveExportAndImportAtRepositoryViewModelAndUiLayers() = runBlocking {
        val cloudFakeRepo = FakeCloudIsolatedRepository()
        assertTrue(cloudFakeRepo.exportOfflineSavePackage().isFailure)
        assertTrue(cloudFakeRepo.inspectOfflineSaveImport("{}").isFailure)

        val dummySnap = buildRichSnapshot()
        val pkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = dummySnap,
            payloadJson = json.encodeToString(dummySnap),
            exportedAtEpochMs = 1_760_000_000_000L,
        )
        val cloudPreview = OfflineSaveImportPreview(
            rawFileContent = pkg.serializedJson,
            envelope = json.decodeFromString(pkg.serializedJson),
            incomingSummary = pkg.summary,
            currentSaveSummary = null,
            payloadSha256 = pkg.payloadSha256,
        )
        assertTrue(cloudFakeRepo.commitOfflineSaveImport(cloudPreview).isFailure)

        val cloudVm = GameViewModel(repository = cloudFakeRepo, currentUserId = "firebase_cloud_uid_999")
        assertFalse(cloudVm.isOfflineSaveTransferAllowed())
        assertTrue(cloudVm.prepareOfflineSaveExport().isFailure)
        assertTrue(cloudVm.preparePreImportBackupExport().isFailure)
        cloudVm.inspectIncomingOfflineSave(pkg.serializedJson)
        assertTrue(
            cloudVm.offlineSaveTransferState.value.dialogState is OfflineSaveImportDialogState.ValidationError,
        )
        assertEquals("CloudSaveProfile", cloudFakeRepo.profileFlow.value?.callsign)

        // Cloud UI never shows Export/Import buttons and instead shows isolation notice.
        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.0f, textFontFamily = "arcade") {
                Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
                    SettingsModal(
                        profile = cloudFakeRepo.profileFlow.value!!,
                        isOfflineMode = false,
                        onUpdateSettings = { _, _, _, _, _, _, _, _, _, _, _ -> },
                        onOpenTutorialHelp = {},
                        onSignOut = {},
                        onSignIn = {},
                        onClose = {},
                        onRequestExportOfflineSave = {},
                        onRequestImportOfflineSave = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_scroll_list").performScrollToNode(hasTestTag("settings_card_offline_save"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_offline_save_cloud_isolated_notice").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_export_offline_save_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_import_offline_save_button").assertDoesNotExist()
    }

    // 12. SettingsModal UI integration: touch targets, confirmation summary & replacement warning, backup error & verified state
    @Test
    fun settingsModalOfflineSaveCardAndImportDialogsRenderCleanlyWithoutClippingOnCompactScreen() = runBlocking {
        val (_, repo) = seedAtomicRepoWithProgression(callsign = "SettingsUiPlayer", coinsToGrant = 900)
        val vm = GameViewModel(repository = repo, currentUserId = uid)
        vm.dashboardState.first { it is UiState.Success }

        val incomingSnap = buildRichSnapshot(callsign = "IncomingUiHero", coins = 6000L, level = 12L)
        val pkg = OfflineSaveTransferSerializer.buildExportResult(
            snapshot = incomingSnap,
            payloadJson = json.encodeToString(incomingSnap),
            exportedAtEpochMs = 1_760_000_000_000L,
        )

        var exportClicks = 0
        var importClicks = 0

        val initialProfile = repo.observeProfile(uid).first()!!

        composeRule.setContent {
            val transferState = vm.offlineSaveTransferState.collectAsState().value
            val liveProfile = repo.observeProfile(uid).collectAsState(initial = initialProfile).value ?: initialProfile
            RangerSagaTheme(fontSizeScale = 1.25f, textFontFamily = "arcade") {
                Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
                    SettingsModal(
                        profile = liveProfile,
                        isOfflineMode = true,
                        onUpdateSettings = { _, _, _, _, _, _, _, _, _, _, _ -> },
                        onOpenTutorialHelp = {},
                        onSignOut = {},
                        onSignIn = {},
                        onClose = {},
                        offlineSaveTransferState = transferState,
                        onRequestExportOfflineSave = { exportClicks++ },
                        onRequestImportOfflineSave = { importClicks++ },
                        onConfirmOfflineSaveImport = { vm.confirmOfflineSaveImport() },
                        onCancelOfflineSaveImport = { vm.cancelOfflineSaveImport() },
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val list = composeRule.onNodeWithTag("settings_scroll_list")
        list.performScrollToNode(hasTestTag("settings_card_offline_save"))
        composeRule.waitForIdle()

        val cardBounds = composeRule.onNodeWithTag("settings_card_offline_save").getUnclippedBoundsInRoot()
        val exportBtn = composeRule.onNodeWithTag("settings_export_offline_save_button")
        val importBtn = composeRule.onNodeWithTag("settings_import_offline_save_button")
        exportBtn.assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        importBtn.assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        assertTrue(exportBtn.getUnclippedBoundsInRoot().right <= cardBounds.right)
        assertTrue(importBtn.getUnclippedBoundsInRoot().right <= cardBounds.right)

        exportBtn.performClick()
        importBtn.performClick()
        composeRule.waitForIdle()
        assertEquals(1, exportClicks)
        assertEquals(1, importClicks)

        // Show validation error dialog cleanly
        vm.inspectIncomingOfflineSave("{corrupted")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_import_error_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_import_error_dismiss_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_import_error_dialog").assertDoesNotExist()

        // Show full confirmation + replacement warning + summaries + backup error -> verified badge -> confirm
        vm.inspectIncomingOfflineSave(pkg.serializedJson)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_import_confirm_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_import_replacement_warning").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_import_incoming_summary").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_import_current_summary").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_import_backup_button").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("settings_import_cancel_button").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("settings_import_confirm_button").assertIsDisplayed().assertHeightIsAtLeast(48.dp)

        vm.onPreImportBackupResult(verified = false, errorMessage = "Simulated backup read-back error")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_import_backup_error").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_import_backup_verified_badge").assertDoesNotExist()

        vm.onPreImportBackupResult(verified = true, fileName = "verified_copy.json", sha256 = "abc123")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_import_backup_verified_badge").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_import_confirm_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_import_confirm_dialog").assertDoesNotExist()
        list.performScrollToNode(hasTestTag("settings_offline_save_status_banner"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_offline_save_status_banner").assertIsDisplayed()
        composeRule.onNodeWithText("IncomingUiHero", substring = true).assertIsDisplayed()
        assertEquals("IncomingUiHero", repo.observeProfile(uid).first()!!.callsign)
    }

    /**
     * Minimal Cloud-mode GameDataRepository double exercising [GameDataRepository]'s default
     * cloud-isolated transfer rejections while delegating unrelated stream calls cleanly.
     */
    private class FakeCloudIsolatedRepository(
        private val delegate: OfflineGameRepository = OfflineGameRepository(InMemoryOfflineStorage()),
    ) : GameDataRepository by delegate {
        override val isOfflineMode: Boolean = false
        val profileFlow = MutableStateFlow<PlayerProfile?>(
            PlayerProfile(
                userId = "firebase_cloud_uid_999",
                callsign = "CloudSaveProfile",
                level = 25L,
                powerCoins = 12_000L,
            ),
        )

        override fun observeProfile(userId: String): Flow<PlayerProfile?> = profileFlow
        override suspend fun ensurePlayerInitialized(): Result<Unit> = Result.success(Unit)

        override suspend fun exportOfflineSavePackage() = super<GameDataRepository>.exportOfflineSavePackage()
        override suspend fun inspectOfflineSaveImport(rawContent: String) =
            super<GameDataRepository>.inspectOfflineSaveImport(rawContent)
        override suspend fun commitOfflineSaveImport(preview: OfflineSaveImportPreview) =
            super<GameDataRepository>.commitOfflineSaveImport(preview)
    }

    /**
     * Test ContentProvider simulating write failures and post-write read-back corruption.
     */
    class CorruptReadBackContentProvider : ContentProvider() {
        override fun onCreate(): Boolean = true
        override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
        override fun getType(uri: Uri): String = OfflineSaveExportSpec.MIME_TYPE_JSON
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
        override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
            val file = backingFile ?: File.createTempFile("corrupt_provider", ".json").also { backingFile = it }
            if (mode.contains("w")) {
                if (simulateWriteFailure) {
                    throw FileNotFoundException("Simulated SAF write failure")
                }
                file.writeText("")
                return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_TRUNCATE)
            }
            if (tamperReadBack && file.exists()) {
                val raw = file.readText()
                file.writeText(raw.replace(OfflineSaveExportSpec.FORMAT_ID, "corrupted_format_id"))
            }
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }

        companion object {
            private var backingFile: File? = null
            private var simulateWriteFailure: Boolean = false
            private var tamperReadBack: Boolean = false

            fun reset(simulateWriteFailure: Boolean, tamperReadBack: Boolean) {
                this.simulateWriteFailure = simulateWriteFailure
                this.tamperReadBack = tamperReadBack
                backingFile?.delete()
                backingFile = File.createTempFile("provider_slot", ".json")
            }
        }
    }
}
