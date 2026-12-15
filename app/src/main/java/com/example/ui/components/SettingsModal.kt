package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.OfflineSaveImportDialogState
import com.example.data.OfflineSaveImportPreview
import com.example.data.OfflineSaveSummary
import com.example.data.OfflineSaveTransferUiState
import com.example.model.PlayerProfile
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Immutable snapshot of user-configurable Settings preferences.
 * Used for pre-login Settings state preservation and profile synchronization.
 */
data class UserSettingsState(
    val brightness: Float = 1.0f,
    val screenShake: Boolean = true,
    val masterVolume: Float = 1.0f,
    val musicVolume: Float = 1.0f,
    val sfxVolume: Float = 1.0f,
    val muted: Boolean = false,
    val haptics: Boolean = true,
    val reducedFlashes: Boolean = false,
    val notifications: Boolean = true,
    val fontSizeScale: Float = 1.0f,
    val textFontFamily: String = "arcade",
) {
    fun toProfile(base: PlayerProfile = PlayerProfile()): PlayerProfile = base.copy(
        settingsBrightness = brightness.coerceIn(0.5f, 1.5f),
        settingsScreenShake = screenShake,
        settingsMasterVolume = masterVolume.coerceIn(0f, 1f),
        settingsMusicVolume = musicVolume.coerceIn(0f, 1f),
        settingsSfxVolume = sfxVolume.coerceIn(0f, 1f),
        settingsMuted = muted,
        settingsHaptics = haptics,
        settingsReducedFlashes = reducedFlashes,
        settingsNotifications = notifications,
        settingsFontSizeScale = fontSizeScale.coerceIn(0.85f, 1.35f),
        settingsTextFontFamily = if (textFontFamily == "clean") "clean" else "arcade",
    )

    companion object {
        fun fromProfile(profile: PlayerProfile): UserSettingsState = UserSettingsState(
            brightness = profile.settingsBrightness.coerceIn(0.5f, 1.5f),
            screenShake = profile.settingsScreenShake,
            masterVolume = profile.settingsMasterVolume.coerceIn(0f, 1f),
            musicVolume = profile.settingsMusicVolume.coerceIn(0f, 1f),
            sfxVolume = profile.settingsSfxVolume.coerceIn(0f, 1f),
            muted = profile.settingsMuted,
            haptics = profile.settingsHaptics,
            reducedFlashes = profile.settingsReducedFlashes,
            notifications = profile.settingsNotifications,
            fontSizeScale = profile.settingsFontSizeScale.coerceIn(0.85f, 1.35f),
            textFontFamily = if (profile.settingsTextFontFamily == "clean") "clean" else "arcade",
        )

        val Saver: Saver<UserSettingsState, Any> = listSaver(
            save = { s ->
                listOf(
                    s.brightness,
                    s.screenShake,
                    s.masterVolume,
                    s.musicVolume,
                    s.sfxVolume,
                    s.muted,
                    s.haptics,
                    s.reducedFlashes,
                    s.notifications,
                    s.fontSizeScale,
                    s.textFontFamily,
                )
            },
            restore = { list ->
                UserSettingsState(
                    brightness = (list[0] as? Float) ?: 1.0f,
                    screenShake = (list[1] as? Boolean) ?: true,
                    masterVolume = (list[2] as? Float) ?: 1.0f,
                    musicVolume = (list[3] as? Float) ?: 1.0f,
                    sfxVolume = (list[4] as? Float) ?: 1.0f,
                    muted = (list[5] as? Boolean) ?: false,
                    haptics = (list[6] as? Boolean) ?: true,
                    reducedFlashes = (list[7] as? Boolean) ?: false,
                    notifications = (list[8] as? Boolean) ?: true,
                    fontSizeScale = (list[9] as? Float) ?: 1.0f,
                    textFontFamily = (list[10] as? String) ?: "arcade",
                )
            },
        )
    }
}

@Composable
fun SettingsModal(
    profile: PlayerProfile,
    isOfflineMode: Boolean,
    onUpdateSettings: (
        brightness: Float,
        screenShake: Boolean,
        masterVolume: Float,
        musicVolume: Float,
        sfxVolume: Float,
        muted: Boolean,
        haptics: Boolean,
        reducedFlashes: Boolean,
        notifications: Boolean,
        fontSizeScale: Float,
        textFontFamily: String,
    ) -> Unit,
    onOpenTutorialHelp: () -> Unit,
    onSignOut: () -> Unit,
    onSignIn: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    isPreLogin: Boolean = false,
    offlineSaveTransferState: OfflineSaveTransferUiState = OfflineSaveTransferUiState(),
    onRequestExportOfflineSave: (() -> Unit)? = null,
    onRequestImportOfflineSave: (() -> Unit)? = null,
    onRequestPreImportBackup: ((OfflineSaveImportPreview) -> Unit)? = null,
    onConfirmOfflineSaveImport: (() -> Unit)? = null,
    onCancelOfflineSaveImport: (() -> Unit)? = null,
    onDismissOfflineSaveStatus: (() -> Unit)? = null,
) {
    val activeDialogState = offlineSaveTransferState.dialogState
    BackHandler(enabled = activeDialogState == OfflineSaveImportDialogState.Idle, onBack = onClose)

    val context = LocalContext.current
    var brightness by remember(profile.userId) { mutableFloatStateOf(profile.settingsBrightness.coerceIn(0.5f, 1.5f)) }
    var screenShake by remember(profile.userId) { mutableStateOf(profile.settingsScreenShake) }
    var masterVol by remember(profile.userId) { mutableFloatStateOf(profile.settingsMasterVolume.coerceIn(0f, 1f)) }
    var musicVol by remember(profile.userId) { mutableFloatStateOf(profile.settingsMusicVolume.coerceIn(0f, 1f)) }
    var sfxVol by remember(profile.userId) { mutableFloatStateOf(profile.settingsSfxVolume.coerceIn(0f, 1f)) }
    var muted by remember(profile.userId) { mutableStateOf(profile.settingsMuted) }
    var haptics by remember(profile.userId) { mutableStateOf(profile.settingsHaptics) }
    var reducedFlashes by remember(profile.userId) { mutableStateOf(profile.settingsReducedFlashes) }
    var notifications by remember(profile.userId) { mutableStateOf(profile.settingsNotifications) }
    var fontSizeScale by remember(profile.userId) { mutableFloatStateOf(profile.settingsFontSizeScale.coerceIn(0.85f, 1.35f)) }
    var textFontFamily by remember(profile.userId) {
        mutableStateOf(if (profile.settingsTextFontFamily == "clean") "clean" else "arcade")
    }
    var isDraggingSlider by remember { mutableStateOf(false) }

    LaunchedEffect(
        profile.settingsBrightness,
        profile.settingsScreenShake,
        profile.settingsMasterVolume,
        profile.settingsMusicVolume,
        profile.settingsSfxVolume,
        profile.settingsMuted,
        profile.settingsHaptics,
        profile.settingsReducedFlashes,
        profile.settingsNotifications,
        profile.settingsFontSizeScale,
        profile.settingsTextFontFamily,
    ) {
        if (!isDraggingSlider) {
            brightness = profile.settingsBrightness.coerceIn(0.5f, 1.5f)
            screenShake = profile.settingsScreenShake
            masterVol = profile.settingsMasterVolume.coerceIn(0f, 1f)
            musicVol = profile.settingsMusicVolume.coerceIn(0f, 1f)
            sfxVol = profile.settingsSfxVolume.coerceIn(0f, 1f)
            muted = profile.settingsMuted
            haptics = profile.settingsHaptics
            reducedFlashes = profile.settingsReducedFlashes
            notifications = profile.settingsNotifications
            fontSizeScale = profile.settingsFontSizeScale.coerceIn(0.85f, 1.35f)
            textFontFamily = if (profile.settingsTextFontFamily == "clean") "clean" else "arcade"
        }
    }

    fun persist(
        nextBrightness: Float = brightness,
        nextScreenShake: Boolean = screenShake,
        nextMasterVol: Float = masterVol,
        nextMusicVol: Float = musicVol,
        nextSfxVol: Float = sfxVol,
        nextMuted: Boolean = muted,
        nextHaptics: Boolean = haptics,
        nextReducedFlashes: Boolean = reducedFlashes,
        nextNotifications: Boolean = notifications,
        nextFontSizeScale: Float = fontSizeScale,
        nextTextFontFamily: String = textFontFamily,
    ) {
        onUpdateSettings(
            nextBrightness,
            nextScreenShake,
            nextMasterVol,
            nextMusicVol,
            nextSfxVol,
            nextMuted,
            nextHaptics,
            nextReducedFlashes,
            nextNotifications,
            nextFontSizeScale,
            nextTextFontFamily,
        )
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_modal_root"),
        color = ObsidianVoid,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header: left title block takes remaining width so the 48dp Close button never clips or shifts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_header"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            tint = MorphinGold,
                            modifier = Modifier.size(26.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "COMMAND CENTER SETTINGS",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Configure display, audio, account, and accessibility preferences.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Surface(
                        onClick = onClose,
                        shape = RoundedCornerShape(10.dp),
                        color = SteelSurface,
                        border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_close_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Settings",
                                tint = TextPrimary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(color = BorderSteel)

                // Scrollable Settings Categories List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("settings_scroll_list"),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Friend Code (Quick Access)
                    item(key = "friend_code") {
                        SettingsCard(
                            title = "Player Friend Code (Quick Access)",
                            cardTestTag = "settings_card_friend_code",
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (isPreLogin) {
                                        "Sign in with Google or start Offline Mode to generate your Commander ID."
                                    } else {
                                        "Share your permanent Commander ID with friends. Manage friends and standings under Command -> Leaderboards (Friends tab)."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                                val friendCode = if (isPreLogin) {
                                    "Not signed in yet"
                                } else {
                                    profile.userId.ifBlank { "RangerCommander_Offline" }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ObsidianVoid.copy(alpha = 0.75f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isPreLogin) BorderSteel else CyberCyan.copy(alpha = 0.55f),
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                            contentAlignment = Alignment.CenterStart,
                                        ) {
                                            Text(
                                                text = friendCode,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isPreLogin) TextSecondary else CyberCyan,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.testTag("settings_friend_code_value"),
                                            )
                                        }
                                    }
                                    if (!isPreLogin) {
                                        Button(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("Friend Code", friendCode)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Friend Code copied to clipboard!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = RangerBlue),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_copy_friend_code_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = null,
                                                tint = TextPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "COPY",
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Display Settings
                    item(key = "display") {
                        SettingsCard(
                            title = "Display Settings",
                            cardTestTag = "settings_card_display",
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SettingsSliderRow(
                                    label = "In-Game Brightness",
                                    valueText = "${(brightness * 100).toInt()}%",
                                    value = brightness,
                                    valueRange = 0.5f..1.5f,
                                    accentColor = MorphinGold,
                                    sliderTestTag = "settings_brightness_slider",
                                    onValueChange = {
                                        isDraggingSlider = true
                                        brightness = it
                                    },
                                    onValueChangeFinished = {
                                        isDraggingSlider = false
                                        persist(nextBrightness = brightness)
                                    },
                                )

                                SettingsToggleRow(
                                    title = "Screen Shake Effects",
                                    description = "Enable dynamic camera shake during combat strikes and explosions.",
                                    checked = screenShake,
                                    checkedTrackColor = MorphinGold,
                                    switchTestTag = "settings_screen_shake_switch",
                                    onCheckedChange = {
                                        screenShake = it
                                        persist(nextScreenShake = it)
                                    },
                                )

                                HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f))

                                SettingsSliderRow(
                                    label = "Global Font Size Scale",
                                    valueText = "${(fontSizeScale * 100).toInt()}%",
                                    value = fontSizeScale,
                                    valueRange = 0.85f..1.35f,
                                    accentColor = CyberCyan,
                                    sliderTestTag = "settings_font_scale_slider",
                                    onValueChange = {
                                        isDraggingSlider = true
                                        fontSizeScale = it
                                    },
                                    onValueChangeFinished = {
                                        isDraggingSlider = false
                                        persist(nextFontSizeScale = fontSizeScale)
                                    },
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "Text Font Style",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilterChip(
                                        selected = textFontFamily == "arcade",
                                        onClick = {
                                            textFontFamily = "arcade"
                                            persist(nextTextFontFamily = "arcade")
                                        },
                                        label = {
                                            Text(
                                                text = "Arcade Pixel",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MorphinGold,
                                            selectedLabelColor = ObsidianVoid,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_font_arcade_chip"),
                                    )
                                    FilterChip(
                                        selected = textFontFamily == "clean",
                                        onClick = {
                                            textFontFamily = "clean"
                                            persist(nextTextFontFamily = "clean")
                                        },
                                        label = {
                                            Text(
                                                text = "Clean Sans",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CyberCyan,
                                            selectedLabelColor = ObsidianVoid,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_font_clean_chip"),
                                    )
                                }
                            }
                        }
                    }

                    // 3. Audio Settings
                    item(key = "audio") {
                        SettingsCard(
                            title = "Audio Settings",
                            cardTestTag = "settings_card_audio",
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SettingsToggleRow(
                                    title = "Master Mute",
                                    description = "Silence all audio channels instantly.",
                                    checked = muted,
                                    checkedTrackColor = RangerCrimson,
                                    switchTestTag = "settings_mute_switch",
                                    onCheckedChange = {
                                        muted = it
                                        persist(nextMuted = it)
                                    },
                                )

                                HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f))

                                SettingsSliderRow(
                                    label = "Master Volume",
                                    valueText = "${(masterVol * 100).toInt()}%",
                                    value = masterVol,
                                    valueRange = 0f..1f,
                                    accentColor = CyberCyan,
                                    sliderTestTag = "settings_master_volume_slider",
                                    onValueChange = {
                                        isDraggingSlider = true
                                        masterVol = it
                                    },
                                    onValueChangeFinished = {
                                        isDraggingSlider = false
                                        persist(nextMasterVol = masterVol)
                                    },
                                )
                                SettingsSliderRow(
                                    label = "Music Volume",
                                    valueText = "${(musicVol * 100).toInt()}%",
                                    value = musicVol,
                                    valueRange = 0f..1f,
                                    accentColor = CyberCyan,
                                    sliderTestTag = "settings_music_volume_slider",
                                    onValueChange = {
                                        isDraggingSlider = true
                                        musicVol = it
                                    },
                                    onValueChangeFinished = {
                                        isDraggingSlider = false
                                        persist(nextMusicVol = musicVol)
                                    },
                                )
                                SettingsSliderRow(
                                    label = "Sound Effects (SFX)",
                                    valueText = "${(sfxVol * 100).toInt()}%",
                                    value = sfxVol,
                                    valueRange = 0f..1f,
                                    accentColor = CyberCyan,
                                    sliderTestTag = "settings_sfx_volume_slider",
                                    onValueChange = {
                                        isDraggingSlider = true
                                        sfxVol = it
                                    },
                                    onValueChangeFinished = {
                                        isDraggingSlider = false
                                        persist(nextSfxVol = sfxVol)
                                    },
                                )
                            }
                        }
                    }

                    // 4. Account & Google Services
                    item(key = "account") {
                        SettingsCard(
                            title = "Account & Google Services",
                            cardTestTag = "settings_card_account",
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = when {
                                            isPreLogin -> "Status: Not Signed In"
                                            isOfflineMode -> "Status: Local Offline Save"
                                            else -> "Status: Google Services Linked"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = when {
                                            isPreLogin -> MorphinGold
                                            isOfflineMode -> RangerYellow
                                            else -> CyberCyan
                                        },
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = when {
                                            isPreLogin -> "Sign in with Google or play offline from the start screen."
                                            isOfflineMode -> "Play saved locally on device"
                                            else -> "Cloud sync active via Google Cloud"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                if (isPreLogin || isOfflineMode) {
                                    Button(
                                        onClick = onSignIn,
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_sign_in_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = null,
                                            tint = ObsidianVoid,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPreLogin) "RETURN TO SIGN IN" else "SIGN IN",
                                            color = ObsidianVoid,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onSignOut,
                                        border = BorderStroke(1.5.dp, RangerCrimson),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_sign_out_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = null,
                                            tint = RangerCrimson,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "SIGN OUT",
                                            color = RangerCrimson,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4.5. Offline Save Backup & Transfer (strictly isolated from Cloud accounts)
                    item(key = "offline_save_transfer") {
                        OfflineSaveTransferCard(
                            isOfflineMode = isOfflineMode,
                            transferState = offlineSaveTransferState,
                            onExportClick = onRequestExportOfflineSave,
                            onImportClick = onRequestImportOfflineSave,
                            onDismissStatus = onDismissOfflineSaveStatus,
                        )
                    }

                    // 5. Gameplay & Accessibility
                    item(key = "gameplay_accessibility") {
                        SettingsCard(
                            title = "Gameplay & Accessibility",
                            cardTestTag = "settings_card_accessibility",
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SettingsToggleRow(
                                    title = "Tactical Haptic Feedback",
                                    description = "Vibrate device on combat inputs and critical moments.",
                                    checked = haptics,
                                    checkedTrackColor = MorphinGold,
                                    switchTestTag = "settings_haptics_switch",
                                    onCheckedChange = {
                                        haptics = it
                                        persist(nextHaptics = it)
                                    },
                                )

                                SettingsToggleRow(
                                    title = "Reduce Intense Flashes",
                                    description = "Dim high-intensity cinematic VFX flashes during combat bursts.",
                                    checked = reducedFlashes,
                                    checkedTrackColor = MorphinGold,
                                    switchTestTag = "settings_reduced_flashes_switch",
                                    onCheckedChange = {
                                        reducedFlashes = it
                                        persist(nextReducedFlashes = it)
                                    },
                                )

                                SettingsToggleRow(
                                    title = "Operation Notifications",
                                    description = "Receive alerts for completed expeditions and special ops.",
                                    checked = notifications,
                                    checkedTrackColor = MorphinGold,
                                    switchTestTag = "settings_notifications_switch",
                                    onCheckedChange = {
                                        notifications = it
                                        persist(nextNotifications = it)
                                    },
                                )

                                HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f))

                                Button(
                                    onClick = onOpenTutorialHelp,
                                    colors = ButtonDefaults.buttonColors(containerColor = RangerBlue),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_tutorial_help_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SmartToy,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "ALPHA 5 TUTORIAL & HELP CENTER",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }

                    // 6. Game Information
                    item(key = "game_info") {
                        SettingsCard(
                            title = "Game Information",
                            cardTestTag = "settings_card_game_info",
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Ranger Saga — Arcade HD Edition",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Version: ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    modifier = Modifier.testTag("settings_version_text"),
                                )
                                Text(
                                    text = "Developed with Classic 90s Arcade HD Pixel-Art & Turn-Based Tactical Engine.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                                Text(
                                    text = "Support: support@rangersaga.aistudio.google",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            when (val dialog = activeDialogState) {
                is OfflineSaveImportDialogState.ValidationError -> {
                    BackHandler { onCancelOfflineSaveImport?.invoke() }
                    OfflineSaveValidationErrorDialog(
                        title = dialog.title,
                        message = dialog.message,
                        onDismiss = { onCancelOfflineSaveImport?.invoke() },
                    )
                }
                is OfflineSaveImportDialogState.AwaitingConfirmation -> {
                    BackHandler {
                        if (!dialog.isBusy) {
                            onCancelOfflineSaveImport?.invoke()
                        }
                    }
                    OfflineSaveImportConfirmDialog(
                        state = dialog,
                        onRequestBackup = { onRequestPreImportBackup?.invoke(dialog.preview) },
                        onConfirm = { onConfirmOfflineSaveImport?.invoke() },
                        onCancel = { onCancelOfflineSaveImport?.invoke() },
                    )
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun OfflineSaveTransferCard(
    isOfflineMode: Boolean,
    transferState: OfflineSaveTransferUiState,
    onExportClick: (() -> Unit)?,
    onImportClick: (() -> Unit)?,
    onDismissStatus: (() -> Unit)?,
) {
    SettingsCard(
        title = "Offline Save Backup & Transfer",
        cardTestTag = "settings_card_offline_save",
    ) {
        if (!isOfflineMode) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianVoid.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_offline_save_cloud_isolated_notice"),
            ) {
                Text(
                    text = "Cloud Mode Active: Offline save export and import apply only to Local Offline saves and are isolated from Google Cloud accounts.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Export your local offline progression to a checksum-verified backup file (never includes account credentials), or import a compatible offline save.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )

                val status = transferState.statusMessage
                if (!status.isNullOrBlank()) {
                    val accent = if (transferState.statusIsError) RangerCrimson else CyberCyan
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_offline_save_status_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (transferState.statusIsError) RangerCrimson else TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (onDismissStatus != null) {
                                IconButton(
                                    onClick = onDismissStatus,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("settings_offline_save_status_dismiss"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dismiss Save Status",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onExportClick?.invoke() },
                    enabled = !transferState.isBusy && onExportClick != null,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_export_offline_save_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FileUpload,
                        contentDescription = null,
                        tint = ObsidianVoid,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EXPORT OFFLINE SAVE",
                        color = ObsidianVoid,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
                OutlinedButton(
                    onClick = { onImportClick?.invoke() },
                    enabled = !transferState.isBusy && onImportClick != null,
                    border = BorderStroke(1.5.dp, MorphinGold),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_import_offline_save_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FileDownload,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "IMPORT OFFLINE SAVE",
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineSaveValidationErrorDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.88f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_import_error_dialog"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CommandDeck,
                border = BorderStroke(1.5.dp, RangerCrimson),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = RangerCrimson,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = RangerCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Your active offline save was left completely untouched.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                    )
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_import_error_dismiss_button"),
                    ) {
                        Text(
                            text = "CLOSE",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineSaveImportConfirmDialog(
    state: OfflineSaveImportDialogState.AwaitingConfirmation,
    onRequestBackup: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.90f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_import_confirm_dialog"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CommandDeck,
                border = BorderStroke(1.5.dp, MorphinGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "CONFIRM OFFLINE SAVE REPLACEMENT",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RangerCrimson.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_import_replacement_warning"),
                    ) {
                        Text(
                            text = "Importing will replace your current active offline save on this device. This replacement cannot be undone unless you create a backup first.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }

                    SaveSummaryComparisonBlock(
                        header = "INCOMING OFFLINE SAVE",
                        accent = CyberCyan,
                        summary = state.preview.incomingSummary,
                        testTag = "settings_import_incoming_summary",
                    )

                    val current = state.preview.currentSaveSummary
                    if (current != null) {
                        SaveSummaryComparisonBlock(
                            header = "CURRENT OFFLINE SAVE (WILL BE REPLACED)",
                            accent = RangerYellow,
                            summary = current,
                            testTag = "settings_import_current_summary",
                        )
                    }

                    if (state.backupCreated) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DragonEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, DragonEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_import_backup_verified_badge"),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = DragonEmerald,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Verified backup created (${state.backupFileName ?: "backup.json"} • SHA-256 checked).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    } else {
                        if (!state.backupError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RangerCrimson.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, RangerCrimson),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_import_backup_error"),
                            ) {
                                Text(
                                    text = state.backupError,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RangerCrimson,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                        if (current != null) {
                            OutlinedButton(
                                onClick = onRequestBackup,
                                enabled = !state.isBusy,
                                border = BorderStroke(1.5.dp, CyberCyan),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_import_backup_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FileUpload,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "EXPORT BACKUP OF CURRENT SAVE",
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !state.isBusy,
                            border = BorderStroke(1.dp, BorderSteel),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_import_cancel_button"),
                        ) {
                            Text(
                                text = "CANCEL",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Button(
                            onClick = onConfirm,
                            enabled = !state.isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_import_confirm_button"),
                        ) {
                            Text(
                                text = if (state.isBusy) "IMPORTING..." else "REPLACE & IMPORT",
                                color = ObsidianVoid,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SaveSummaryComparisonBlock(
    header: String,
    accent: Color,
    summary: OfflineSaveSummary,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ObsidianVoid.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = header,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${summary.callsign} • Command Lv ${summary.level}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${summary.unlockedRangersCount} Rangers • ${summary.unlockedZordsCount} Zords • ${summary.completedMissions} Missions",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
            Text(
                text = "${summary.powerCoins} Power Coins • ${summary.morphinCrystals} Morphin Crystals",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    cardTestTag: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.1.sp,
            )
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    checkedTrackColor: Color,
    switchTestTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = checkedTrackColor,
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(switchTestTag),
        )
    }
}

@Composable
private fun SettingsSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    sliderTestTag: String,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTestTag),
        )
    }
}
