package com.example

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveIntegrity
import com.example.data.OfflineSaveKeys
import com.example.data.OfflineSaveSlot
import com.example.ui.components.BackupRecoveryNoticeCard
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.StartupRecoveryUiState
import com.example.viewmodel.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Phase 1D Startup Recovery UX Robolectric + Compose UI Tests:
 * - Test 4: Both-slots-corrupt state renders recovery card, never hangs on BOOTING GRID OS,
 *           and retrying never creates or persists a starter profile.
 * - Test 5: Unsupported future save format renders update guidance, omits Retry, and preserves save.
 * - Test 6: Recovered-from-backup renders persistent non-toast notice with accurate backup wording,
 *           deduplicates across retries, and dismisses cleanly.
 * - Test 7: Startup write failure enters StartupWriteFailed, then recovers cleanly to Ready/Success on Retry.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class OfflineSaveRecoveryUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val uid = OfflineGameRepository.OFFLINE_USER_ID

    private class ControllableWriteStorage : InMemoryOfflineStorage() {
        var failAllKeyWrites: Boolean = false
        override fun writeKeySync(key: String, value: String): Boolean {
            if (failAllKeyWrites) return false
            return super.writeKeySync(key, value)
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Test 4: Both-slots-corrupt startup state displays actionable recovery UI, never spins forever,
    // and never generates or persists a starter profile on retry.
    @Test
    fun test04_bothSlotsCorruptDisplaysRecoveryCardNeverHangsAndNeverResetsSave() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val damagedA = "{damaged_slot_a_payload"
        val damagedB = "{damaged_slot_b_payload"
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, damagedA)
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_B, damagedB)

        val repo = OfflineGameRepository(storage)
        val viewModel = GameViewModel(repository = repo, currentUserId = uid)

        assertTrue(
            "startupRecoveryState must be CorruptedAllSlots, got ${viewModel.startupRecoveryState.value}",
            viewModel.startupRecoveryState.value is StartupRecoveryUiState.CorruptedAllSlots,
        )
        assertTrue(
            "dashboardState must emit UiState.Error instead of hanging in UiState.Loading",
            viewModel.dashboardState.first() is UiState.Error,
        )

        var signInClicked = false
        composeRule.setContent {
            RangerSagaTheme {
                val dashboard by viewModel.dashboardState.collectAsState()
                val recovery by viewModel.startupRecoveryState.collectAsState()
                TitleScreen(
                    isInitializing = dashboard is UiState.Loading && !recovery.isBlockingError,
                    errorMessage = (dashboard as? UiState.Error)?.message,
                    recoveryState = recovery,
                    onTapToPlay = {},
                    onRetryInit = viewModel::retryInitialization,
                    onRequestSignIn = { signInClicked = true },
                    onReturnToTitle = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("startup_recovery_card").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_recovery_title").assertIsDisplayed()
        composeRule.onNodeWithTag("recovery_retry_button").assertIsDisplayed()
        composeRule.onNodeWithTag("recovery_sign_in_button").assertIsDisplayed()
        composeRule.onNodeWithTag("recovery_return_title_button").assertIsDisplayed()
        assertEquals(
            "Must NEVER hang on BOOTING GRID OS...",
            0,
            composeRule.onAllNodesWithText("BOOTING GRID OS...", substring = true).fetchSemanticsNodes().size,
        )

        // Tapping Retry must NOT generate or persist a starter profile!
        composeRule.onNodeWithTag("recovery_retry_button").performClick()
        composeRule.waitForIdle()
        assertTrue(viewModel.startupRecoveryState.value is StartupRecoveryUiState.CorruptedAllSlots)
        assertEquals(damagedA, storage.readKey(OfflineSaveKeys.KEY_SLOT_A))
        assertEquals(damagedB, storage.readKey(OfflineSaveKeys.KEY_SLOT_B))
        assertEquals(damagedA, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A))
        assertEquals(damagedB, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B))
        assertNull("No starter profile should be emitted", repo.observeProfile(uid).first())

        composeRule.onNodeWithTag("recovery_sign_in_button").performClick()
        composeRule.waitForIdle()
        assertTrue("Sign-In action must invoke callback", signInClicked)
    }

    // Test 5: Unsupported future save format version renders update guidance, omits Retry, and preserves save untouched.
    @Test
    fun test05_unsupportedFutureVersionRendersUpdateCardOmitsRetryAndPreservesSave() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val futurePayload = """{"formatVersion":99,"generation":12,"slot":"A","savedAtEpochMs":1700000000000,"checksumAlgorithm":"SHA-256","payloadSha256":"abc","payloadJson":"{}"}"""
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, futurePayload)

        val repo = OfflineGameRepository(storage)
        val viewModel = GameViewModel(repository = repo, currentUserId = uid)

        val recoveryState = viewModel.startupRecoveryState.value
        assertTrue(recoveryState is StartupRecoveryUiState.UnsupportedVersion)
        assertEquals(99, (recoveryState as StartupRecoveryUiState.UnsupportedVersion).foundVersion)
        assertEquals(OfflineSaveKeys.CURRENT_FORMAT_VERSION, recoveryState.maxSupportedVersion)
        assertTrue(viewModel.dashboardState.first() is UiState.Error)

        composeRule.setContent {
            RangerSagaTheme {
                val dashboard by viewModel.dashboardState.collectAsState()
                val recovery by viewModel.startupRecoveryState.collectAsState()
                TitleScreen(
                    isInitializing = dashboard is UiState.Loading && !recovery.isBlockingError,
                    errorMessage = (dashboard as? UiState.Error)?.message,
                    recoveryState = recovery,
                    onTapToPlay = {},
                    onRetryInit = viewModel::retryInitialization,
                    onRequestSignIn = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("startup_recovery_card").assertIsDisplayed()
        composeRule.onNodeWithText("v99", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("recovery_sign_in_button").assertIsDisplayed()
        assertEquals(
            "Retry button should be omitted for UnsupportedVersion",
            0,
            composeRule.onAllNodesWithTag("recovery_retry_button").fetchSemanticsNodes().size,
        )
        assertEquals(
            "Future save payload must remain completely untouched",
            futurePayload,
            storage.readKey(OfflineSaveKeys.KEY_SLOT_A),
        )
    }

    // Test 6: Recovered-from-backup renders persistent (non-toast) notice with accurate wording and deduplicates retries.
    @Test
    fun test06_recoveredFromBackupShowsPersistentNoticeAndDeduplicatesRetries() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(
            seedRepo.recordBattleRewards(
                profile = seedRepo.observeProfile(uid).first()!!,
                coinsDelta = 500,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = false,
                isBattleVictory = true,
                battleInstanceId = "backup_ui_gen2",
            ).isSuccess,
        )
        // Corrupt newest slot (Slot B), leaving Slot A (Gen #1) valid.
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_B, "{corrupted_newest_slot_b")

        val repo = OfflineGameRepository(storage)
        val viewModel = GameViewModel(repository = repo, currentUserId = uid)

        val recovery = viewModel.startupRecoveryState.value
        assertTrue(recovery is StartupRecoveryUiState.RecoveredFromBackup)
        val notice = viewModel.activeBackupRecoveryNotice.value
        assertNotNull("Persistent backup recovery notice must be populated", notice)
        assertEquals("A", notice!!.recoveredSlotId)
        assertEquals("B", notice.damagedSlotId)
        assertEquals(1L, notice.recoveredGeneration)
        assertTrue(viewModel.dashboardState.first() is UiState.Success)

        composeRule.setContent {
            RangerSagaTheme {
                val activeNotice by viewModel.activeBackupRecoveryNotice.collectAsState()
                activeNotice?.let {
                    BackupRecoveryNoticeCard(
                        notice = it,
                        onDismiss = viewModel::dismissBackupRecoveryNotice,
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("backup_recovery_notice_card").assertIsDisplayed()
        composeRule.onNodeWithText("previous backup save", substring = true, ignoreCase = true).assertIsDisplayed()
        composeRule.onNodeWithText("most recent progress may not be included", substring = true, ignoreCase = true)
            .assertIsDisplayed()

        // Calling retryInitialization() while notice is active or after dismissal must NOT duplicate or re-show it.
        viewModel.retryInitialization()
        composeRule.waitForIdle()
        assertNotNull(viewModel.activeBackupRecoveryNotice.value)

        composeRule.onNodeWithTag("backup_recovery_dismiss_button").performClick()
        composeRule.waitForIdle()
        assertNull(viewModel.activeBackupRecoveryNotice.value)
        assertEquals(
            0,
            composeRule.onAllNodesWithTag("backup_recovery_notice_card").fetchSemanticsNodes().size,
        )

        // Retry again after dismissal -> deduplication ensures the same recovery event does NOT re-open.
        viewModel.retryInitialization()
        composeRule.waitForIdle()
        assertNull("Deduplication must prevent re-showing dismissed recovery notice", viewModel.activeBackupRecoveryNotice.value)
    }

    // Test 7: Startup write failure enters StartupWriteFailed, then transitions cleanly to Ready/Success on Retry.
    @Test
    fun test07_startupWriteFailureRecoversCleanlyOnRetry() = runBlocking {
        val storage = ControllableWriteStorage()
        storage.failAllKeyWrites = true

        val repo = OfflineGameRepository(storage)
        val viewModel = GameViewModel(repository = repo, currentUserId = uid)

        assertTrue(
            "Expected StartupWriteFailed, got ${viewModel.startupRecoveryState.value}",
            viewModel.startupRecoveryState.value is StartupRecoveryUiState.StartupWriteFailed,
        )
        assertTrue(viewModel.dashboardState.first() is UiState.Error)

        composeRule.setContent {
            RangerSagaTheme {
                val dashboard by viewModel.dashboardState.collectAsState()
                val recovery by viewModel.startupRecoveryState.collectAsState()
                TitleScreen(
                    isInitializing = dashboard is UiState.Loading && !recovery.isBlockingError,
                    errorMessage = (dashboard as? UiState.Error)?.message,
                    recoveryState = recovery,
                    onTapToPlay = {},
                    onRetryInit = viewModel::retryInitialization,
                    onRequestSignIn = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("startup_recovery_card").assertIsDisplayed()
        composeRule.onNodeWithTag("recovery_retry_button").assertIsDisplayed()

        // Storage recovers -> user taps RETRY -> transitions cleanly to Ready and UiState.Success!
        storage.failAllKeyWrites = false
        composeRule.onNodeWithTag("recovery_retry_button").performClick()
        composeRule.waitForIdle()

        assertTrue(
            "Expected Ready after retry, got ${viewModel.startupRecoveryState.value}",
            viewModel.startupRecoveryState.value is StartupRecoveryUiState.Ready,
        )
        val dashboardAfterRetry = viewModel.dashboardState.first()
        assertTrue("Expected UiState.Success after retry, got $dashboardAfterRetry", dashboardAfterRetry is UiState.Success)
        assertFalse(
            "Recovery card must clear after successful retry",
            composeRule.onAllNodesWithTag("startup_recovery_card").fetchSemanticsNodes().isNotEmpty(),
        )
        assertNotNull(
            "Verified slot A envelope must now be persisted",
            OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!),
        )
        assertEquals(OfflineSaveSlot.A.id, storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
    }
}
