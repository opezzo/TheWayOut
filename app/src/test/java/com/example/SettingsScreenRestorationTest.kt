package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import com.example.auth.AuthScreen
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.PlayerProfile
import com.example.ui.components.Alpha5TutorialHelpScreen
import com.example.ui.components.CommandAccountUtilitiesRow
import com.example.ui.components.SettingsModal
import com.example.ui.components.UserSettingsState
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Batch 1 regression test suite for Settings screen restoration:
 * - Close X button sizing (>= 48dp x 48dp), alignment, containment, and tap behavior
 * - Panel containment and zero horizontal clipping on Galaxy S25 (412x915dp) & compact (360x640dp) at 1.35x font scale
 * - Natural LazyColumn scrolling across all 6 settings cards and control availability
 * - Pre-login Settings access on AuthScreen and TitleScreen with clean return and state preservation
 * - Post-login Settings access from Command HQ with repository persistence and clean return
 * - Alpha 5 Tutorial & Help Center round-trip navigation from Settings
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class SettingsScreenRestorationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun closeButtonIsProperlySizedInsideBoundsAndClosesOnGalaxyS25AndCompactScreen() {
        var closedCount = 0

        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "arcade") {
                Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
                    SettingsModal(
                        profile = PlayerProfile(userId = "firebase_uid_1234567890abcdef"),
                        isOfflineMode = false,
                        onUpdateSettings = { _, _, _, _, _, _, _, _, _, _, _ -> },
                        onOpenTutorialHelp = {},
                        onSignOut = {},
                        onSignIn = {},
                        onClose = { closedCount++ },
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val rootBounds = composeRule.onNodeWithTag("settings_modal_root").getUnclippedBoundsInRoot()
        val closeNode = composeRule.onNodeWithTag("settings_close_button")
        closeNode.assertIsDisplayed()
        closeNode.assertWidthIsAtLeast(48.dp)
        closeNode.assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithContentDescription("Close Settings").assertIsDisplayed()

        val closeBounds = closeNode.getUnclippedBoundsInRoot()
        assertTrue(
            "Close X left (${closeBounds.left}) must be >= root left (${rootBounds.left})",
            closeBounds.left >= rootBounds.left,
        )
        assertTrue(
            "Close X right (${closeBounds.right}) must fit inside root right (${rootBounds.right})",
            closeBounds.right <= rootBounds.right,
        )
        assertTrue(
            "Close X top (${closeBounds.top}) must be >= root top (${rootBounds.top})",
            closeBounds.top >= rootBounds.top,
        )

        closeNode.performClick()
        composeRule.waitForIdle()
        assertEquals(1, closedCount)
    }

    @Test
    fun allSixSettingsSectionsScrollNaturallyAndAllControlsRemainAccessibleWithinPanels() {
        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.0f, textFontFamily = "arcade") {
                Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
                    SettingsModal(
                        profile = PlayerProfile(userId = "commander_uid_alpha_99887766"),
                        isOfflineMode = false,
                        onUpdateSettings = { _, _, _, _, _, _, _, _, _, _, _ -> },
                        onOpenTutorialHelp = {},
                        onSignOut = {},
                        onSignIn = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val list = composeRule.onNodeWithTag("settings_scroll_list")
        list.assertIsDisplayed()

        // 1. Friend Code section
        list.performScrollToNode(hasTestTag("settings_card_friend_code"))
        composeRule.waitForIdle()
        val friendCardBounds = composeRule.onNodeWithTag("settings_card_friend_code").getUnclippedBoundsInRoot()
        val copyBtn = composeRule.onNodeWithTag("settings_copy_friend_code_button")
        copyBtn.assertIsDisplayed()
        copyBtn.assertHeightIsAtLeast(48.dp)
        val copyBounds = copyBtn.getUnclippedBoundsInRoot()
        assertTrue("Copy button must remain inside Friend Code card", copyBounds.right <= friendCardBounds.right)

        // 2. Display section
        list.performScrollToNode(hasTestTag("settings_card_display"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_brightness_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_screen_shake_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_scale_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_arcade_chip").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("settings_font_clean_chip").assertIsDisplayed().assertHeightIsAtLeast(48.dp)

        // 3. Audio section
        list.performScrollToNode(hasTestTag("settings_card_audio"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_mute_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_master_volume_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_music_volume_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sfx_volume_slider").assertIsDisplayed()

        // 4. Account & Google Services section
        list.performScrollToNode(hasTestTag("settings_card_account"))
        composeRule.waitForIdle()
        val accountCardBounds = composeRule.onNodeWithTag("settings_card_account").getUnclippedBoundsInRoot()
        val signOutBtn = composeRule.onNodeWithTag("settings_sign_out_button")
        signOutBtn.assertIsDisplayed()
        signOutBtn.assertHeightIsAtLeast(48.dp)
        val signOutBounds = signOutBtn.getUnclippedBoundsInRoot()
        assertTrue(
            "Sign Out button (${signOutBounds.left}..${signOutBounds.right}) must fit inside Account card (${accountCardBounds.left}..${accountCardBounds.right})",
            signOutBounds.left >= accountCardBounds.left && signOutBounds.right <= accountCardBounds.right,
        )

        // 5. Gameplay & Accessibility section
        list.performScrollToNode(hasTestTag("settings_card_accessibility"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_haptics_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_reduced_flashes_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_notifications_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tutorial_help_button").assertIsDisplayed().assertHeightIsAtLeast(48.dp)

        // 6. Game Information section (scrolls cleanly to bottom)
        list.performScrollToNode(hasTestTag("settings_card_game_info"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_card_game_info").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_version_text").assertIsDisplayed()
        composeRule.onNodeWithText("Version: ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})").assertIsDisplayed()

        // Header Close button remains fixed and accessible even after scrolling to the bottom
        composeRule.onNodeWithTag("settings_close_button").assertIsDisplayed()
    }

    @Test
    fun preLoginAuthScreenOpensAndClosesSettingsReturningToAuthAndPreservingChanges() {
        composeRule.setContent {
            var preLoginSettings by remember { mutableStateOf(UserSettingsState()) }
            var showSettings by remember { mutableStateOf(false) }

            RangerSagaTheme(
                fontSizeScale = preLoginSettings.fontSizeScale,
                textFontFamily = preLoginSettings.textFontFamily,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AuthScreen(
                        onAuthSuccess = {},
                        onPlayOffline = {},
                        onOpenSettings = { showSettings = true },
                    )
                    if (showSettings) {
                        SettingsModal(
                            profile = preLoginSettings.toProfile(),
                            isOfflineMode = true,
                            isPreLogin = true,
                            onUpdateSettings = { b, shake, mv, muv, sfx, mute, hap, rf, notif, scale, fam ->
                                preLoginSettings = UserSettingsState(
                                    brightness = b,
                                    screenShake = shake,
                                    masterVolume = mv,
                                    musicVolume = muv,
                                    sfxVolume = sfx,
                                    muted = mute,
                                    haptics = hap,
                                    reducedFlashes = rf,
                                    notifications = notif,
                                    fontSizeScale = scale,
                                    textFontFamily = fam,
                                )
                            },
                            onOpenTutorialHelp = {},
                            onSignOut = { showSettings = false },
                            onSignIn = { showSettings = false },
                            onClose = { showSettings = false },
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        // Open Settings from pre-login AuthScreen
        val preLoginBtn = composeRule.onNodeWithTag("pre_login_settings_button")
        preLoginBtn.assertIsDisplayed()
        preLoginBtn.assertWidthIsAtLeast(48.dp)
        preLoginBtn.assertHeightIsAtLeast(48.dp)
        preLoginBtn.performClick()
        composeRule.waitForIdle()

        // Verify pre-login Settings opens cleanly
        composeRule.onNodeWithTag("settings_modal_root").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_copy_friend_code_button").assertDoesNotExist()

        // Change font family and mute switch in pre-login Settings
        composeRule.onNodeWithTag("settings_scroll_list")
            .performScrollToNode(hasTestTag("settings_card_display"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_font_clean_chip").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_scroll_list")
            .performScrollToNode(hasTestTag("settings_card_audio"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_mute_switch").assertIsOff().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_mute_switch").assertIsOn()

        // Close Settings and verify clean return to AuthScreen
        composeRule.onNodeWithTag("settings_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_modal_root").assertDoesNotExist()
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
        composeRule.onNodeWithTag("play_offline_button").assertIsDisplayed()

        // Reopen Settings and confirm changes were preserved
        composeRule.onNodeWithTag("pre_login_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_scroll_list")
            .performScrollToNode(hasTestTag("settings_card_display"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_font_clean_chip").assertIsSelected()

        composeRule.onNodeWithTag("settings_scroll_list")
            .performScrollToNode(hasTestTag("settings_card_audio"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_mute_switch").assertIsOn()
    }

    @Test
    fun titleScreenSettingsButtonOpensSettingsWithoutTriggeringTapToPlayAndReturnsCleanly() {
        var tapToPlayCalls = 0

        composeRule.setContent {
            var showSettings by remember { mutableStateOf(false) }

            RangerSagaTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    TitleScreen(
                        isInitializing = false,
                        onTapToPlay = { tapToPlayCalls++ },
                        onOpenSettings = { showSettings = true },
                    )
                    if (showSettings) {
                        SettingsModal(
                            profile = PlayerProfile(userId = OfflineGameRepository.OFFLINE_USER_ID),
                            isOfflineMode = true,
                            onUpdateSettings = { _, _, _, _, _, _, _, _, _, _, _ -> },
                            onOpenTutorialHelp = {},
                            onSignOut = {},
                            onSignIn = {},
                            onClose = { showSettings = false },
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        val titleSettingsBtn = composeRule.onNodeWithTag("title_settings_button")
        titleSettingsBtn.assertIsDisplayed()
        titleSettingsBtn.assertWidthIsAtLeast(48.dp)
        titleSettingsBtn.assertHeightIsAtLeast(48.dp)
        titleSettingsBtn.performClick()
        composeRule.waitForIdle()

        assertEquals("Tapping Settings on TitleScreen must not trigger onTapToPlay", 0, tapToPlayCalls)
        composeRule.onNodeWithTag("settings_modal_root").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_modal_root").assertDoesNotExist()
        composeRule.onNodeWithTag("title_screen_tap_to_play").assertIsDisplayed()
    }

    @Test
    fun postLoginCommandHubSettingsPersistsChangesToRepositoryAndReturnsToCommandHub() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val viewModel = GameViewModel(repo, OfflineGameRepository.OFFLINE_USER_ID)
        val initialProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        composeRule.setContent {
            var showSettings by remember { mutableStateOf(false) }
            var currentProfile by remember { mutableStateOf(initialProfile) }

            RangerSagaTheme(
                fontSizeScale = currentProfile.settingsFontSizeScale,
                textFontFamily = currentProfile.settingsTextFontFamily,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CommandAccountUtilitiesRow(
                        isOfflineMode = true,
                        onOpenCodex = {},
                        onOpenSettings = { showSettings = true },
                    )
                    if (showSettings) {
                        SettingsModal(
                            profile = currentProfile,
                            isOfflineMode = true,
                            onUpdateSettings = { b, shake, mv, muv, sfx, mute, hap, rf, notif, scale, fam ->
                                viewModel.updateUserSettings(b, shake, mv, muv, sfx, mute, hap, rf, notif, scale, fam)
                                currentProfile = currentProfile.copy(
                                    settingsBrightness = b,
                                    settingsScreenShake = shake,
                                    settingsMasterVolume = mv,
                                    settingsMusicVolume = muv,
                                    settingsSfxVolume = sfx,
                                    settingsMuted = mute,
                                    settingsHaptics = hap,
                                    settingsReducedFlashes = rf,
                                    settingsNotifications = notif,
                                    settingsFontSizeScale = scale,
                                    settingsTextFontFamily = fam,
                                )
                            },
                            onOpenTutorialHelp = {},
                            onSignOut = {},
                            onSignIn = {},
                            onClose = { showSettings = false },
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        // Open Settings from post-login Command HQ utilities row
        composeRule.onNodeWithTag("command_open_settings_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_modal_root").assertIsDisplayed()

        // Toggle Screen Shake OFF and Font Style to Clean Sans
        composeRule.onNodeWithTag("settings_scroll_list")
            .performScrollToNode(hasTestTag("settings_card_display"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen_shake_switch").assertIsOn().performClick()
        composeRule.onNodeWithTag("settings_font_clean_chip").performClick()
        composeRule.waitForIdle()

        // Toggle Reduce Intense Flashes ON
        composeRule.onNodeWithTag("settings_scroll_list")
            .performScrollToNode(hasTestTag("settings_card_accessibility"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_reduced_flashes_switch").assertIsOff().performClick()
        composeRule.waitForIdle()

        // Close Settings and verify return to Command HQ
        composeRule.onNodeWithTag("settings_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_modal_root").assertDoesNotExist()
        composeRule.onNodeWithTag("command_open_settings_button").assertIsDisplayed()

        // Verify persistence in repository
        val persisted = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertFalse("Screen shake should persist as false", persisted.settingsScreenShake)
        assertTrue("Reduced flashes should persist as true", persisted.settingsReducedFlashes)
        assertEquals("Font family should persist as clean", "clean", persisted.settingsTextFontFamily)
    }

    @Test
    fun tutorialHelpCenterOpenedFromSettingsReturnsCleanlyToSettingsWithValidCloseButton() {
        composeRule.setContent {
            var showSettings by remember { mutableStateOf(true) }
            var showHelp by remember { mutableStateOf(false) }

            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
                    if (showSettings) {
                        SettingsModal(
                            profile = PlayerProfile(userId = "commander_01"),
                            isOfflineMode = true,
                            onUpdateSettings = { _, _, _, _, _, _, _, _, _, _, _ -> },
                            onOpenTutorialHelp = {
                                showSettings = false
                                showHelp = true
                            },
                            onSignOut = {},
                            onSignIn = {},
                            onClose = { showSettings = false },
                        )
                    }
                    if (showHelp) {
                        Alpha5TutorialHelpScreen(
                            completedTutorialIds = emptyList(),
                            onReplayTutorial = {
                                showHelp = false
                                showSettings = true
                            },
                            onClose = {
                                showHelp = false
                                showSettings = true
                            },
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_scroll_list")
            .performScrollToNode(hasTestTag("settings_card_accessibility"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_tutorial_help_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tutorial_help_screen_root").assertIsDisplayed()
        val helpClose = composeRule.onNodeWithTag("tutorial_help_close_button")
        helpClose.assertIsDisplayed()
        helpClose.assertWidthIsAtLeast(48.dp)
        helpClose.assertHeightIsAtLeast(48.dp)

        helpClose.performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tutorial_help_screen_root").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_modal_root").assertIsDisplayed()
    }

    @Test
    fun userSettingsStateClampsOutOfRangeValuesAndRoundTripsThroughProfile() {
        val outOfRange = UserSettingsState(
            brightness = 9.0f,
            screenShake = false,
            masterVolume = -0.5f,
            musicVolume = 2.0f,
            sfxVolume = 0.45f,
            muted = true,
            haptics = false,
            reducedFlashes = true,
            notifications = false,
            fontSizeScale = 3.0f,
            textFontFamily = "unknown_font",
        )
        val profile = outOfRange.toProfile(PlayerProfile(userId = "test_user"))
        val roundTripped = UserSettingsState.fromProfile(profile)

        assertEquals(1.5f, roundTripped.brightness, 0.001f)
        assertFalse(roundTripped.screenShake)
        assertEquals(0.0f, roundTripped.masterVolume, 0.001f)
        assertEquals(1.0f, roundTripped.musicVolume, 0.001f)
        assertEquals(0.45f, roundTripped.sfxVolume, 0.001f)
        assertTrue(roundTripped.muted)
        assertFalse(roundTripped.haptics)
        assertTrue(roundTripped.reducedFlashes)
        assertFalse(roundTripped.notifications)
        assertEquals(1.35f, roundTripped.fontSizeScale, 0.001f)
        assertEquals("arcade", roundTripped.textFontFamily)
    }
}
