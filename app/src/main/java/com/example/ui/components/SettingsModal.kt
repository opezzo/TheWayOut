package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlayerProfile
import com.example.ui.theme.*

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
) {
    val context = LocalContext.current
    var brightness by remember { mutableStateOf(profile.settingsBrightness) }
    var screenShake by remember { mutableStateOf(profile.settingsScreenShake) }
    var masterVol by remember { mutableStateOf(profile.settingsMasterVolume) }
    var musicVol by remember { mutableStateOf(profile.settingsMusicVolume) }
    var sfxVol by remember { mutableStateOf(profile.settingsSfxVolume) }
    var muted by remember { mutableStateOf(profile.settingsMuted) }
    var haptics by remember { mutableStateOf(profile.settingsHaptics) }
    var reducedFlashes by remember { mutableStateOf(profile.settingsReducedFlashes) }
    var notifications by remember { mutableStateOf(profile.settingsNotifications) }
    var fontSizeScale by remember { mutableStateOf(profile.settingsFontSizeScale) }
    var textFontFamily by remember { mutableStateOf(profile.settingsTextFontFamily) }

    fun persist() {
        onUpdateSettings(
            brightness,
            screenShake,
            masterVol,
            musicVol,
            sfxVol,
            muted,
            haptics,
            reducedFlashes,
            notifications,
            fontSizeScale,
            textFontFamily,
        )
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_modal_root"),
        color = ObsidianVoid,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = MorphinGold,
                        modifier = Modifier.size(28.dp),
                    )
                    Column {
                        Text(
                            text = "COMMAND CENTER SETTINGS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "Configure display, audio, account, and accessibility preferences.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, BorderSteel, RoundedCornerShape(8.dp))
                        .testTag("settings_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = TextPrimary,
                    )
                }
            }

            Divider(color = BorderSteel)

            // Settings Categories List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. Friend Code (Quick Access)
                item {
                    SettingsCard(title = "Player Friend Code (Quick Access)") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Share your permanent Commander ID with friends. Manage friends and standings under Command -> Leaderboards (Friends tab).",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CommandDeck,
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = profile.userId.ifBlank { "RangerCommander_Offline" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Button(
                                    onClick = {
                                        val codeToCopy = profile.userId.ifBlank { "RangerCommander_Offline" }
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Friend Code", codeToCopy)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Friend Code copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RangerBlue),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = TextPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("COPY", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                // 2. Display Settings
                item {
                    SettingsCard(title = "Display Settings") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("In-Game Brightness", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text("${(brightness * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MorphinGold)
                            }
                            Slider(
                                value = brightness,
                                onValueChange = { brightness = it; persist() },
                                valueRange = 0.5f..1.5f,
                                colors = SliderDefaults.colors(thumbColor = MorphinGold, activeTrackColor = MorphinGold),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Screen Shake Effects", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("Enable dynamic camera shake during combat strikes and explosions.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Switch(
                                    checked = screenShake,
                                    onCheckedChange = { screenShake = it; persist() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = MorphinGold),
                                )
                            }

                            Divider(color = BorderSteel.copy(alpha = 0.5f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Global Font Size Scale", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text("${(fontSizeScale * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                            }
                            Slider(
                                value = fontSizeScale,
                                onValueChange = { fontSizeScale = it; persist() },
                                valueRange = 0.85f..1.35f,
                                colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan),
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text("Text Font Style", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilterChip(
                                    selected = textFontFamily == "arcade",
                                    onClick = { textFontFamily = "arcade"; persist() },
                                    label = { Text("Arcade Pixel") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MorphinGold,
                                        selectedLabelColor = ObsidianVoid,
                                    ),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                )
                                FilterChip(
                                    selected = textFontFamily == "clean",
                                    onClick = { textFontFamily = "clean"; persist() },
                                    label = { Text("Clean Sans") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyan,
                                        selectedLabelColor = ObsidianVoid,
                                    ),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }

                // 3. Audio Settings
                item {
                    SettingsCard(title = "Audio Settings") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Master Mute", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("Silence all audio channels instantly.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Switch(
                                    checked = muted,
                                    onCheckedChange = { muted = it; persist() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = RangerCrimson),
                                )
                            }

                            Divider(color = BorderSteel.copy(alpha = 0.5f))

                            AudioSliderRow(label = "Master Volume", value = masterVol, onValueChange = { masterVol = it; persist() })
                            AudioSliderRow(label = "Music Volume", value = musicVol, onValueChange = { musicVol = it; persist() })
                            AudioSliderRow(label = "Sound Effects (SFX)", value = sfxVol, onValueChange = { sfxVol = it; persist() })
                        }
                    }
                }

                // 4. Account & Google Services
                item {
                    SettingsCard(title = "Account & Google Services") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = if (isOfflineMode) "Status: Local Offline Save" else "Status: Google Services Linked",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isOfflineMode) RangerYellow else CyberCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = if (isOfflineMode) "Play saved locally on device" else "Cloud sync active via Google Cloud",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                if (isOfflineMode) {
                                    Button(
                                        onClick = onSignIn,
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Icon(Icons.Filled.Login, contentDescription = "Sign In", tint = ObsidianVoid, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SIGN IN", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onSignOut,
                                        border = BorderStroke(1.dp, RangerCrimson),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Icon(Icons.Filled.Logout, contentDescription = "Sign Out", tint = RangerCrimson, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SIGN OUT", color = RangerCrimson, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Gameplay & Accessibility
                item {
                    SettingsCard(title = "Gameplay & Accessibility") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Tactical Haptic Feedback", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("Vibrate device on combat inputs and critical moments.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Switch(
                                    checked = haptics,
                                    onCheckedChange = { haptics = it; persist() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = MorphinGold),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Reduce Intense Flashes", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("Dim high-intensity cinematic VFX flashes during combat bursts.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Switch(
                                    checked = reducedFlashes,
                                    onCheckedChange = { reducedFlashes = it; persist() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = MorphinGold),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Operation Notifications", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("Receive alerts for completed expeditions and special ops.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Switch(
                                    checked = notifications,
                                    onCheckedChange = { notifications = it; persist() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = MorphinGold),
                                )
                            }

                            Divider(color = BorderSteel.copy(alpha = 0.5f))

                            Button(
                                onClick = onOpenTutorialHelp,
                                colors = ButtonDefaults.buttonColors(containerColor = RangerBlue),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Filled.SmartToy, contentDescription = "Tutorial Hub", tint = TextPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ALPHA 5 TUTORIAL & HELP CENTER", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // 6. Game Information
                item {
                    SettingsCard(title = "Game Information") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Ranger Saga — Arcade HD Edition", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Version: 1.4.2-release (Build 2026.12)", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                            Text("Developed with Classic 90s Arcade HD Pixel-Art & Turn-Based Tactical Engine.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text("Support: support@rangersaga.aistudio.google", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        modifier = Modifier.fillMaxWidth(),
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
private fun AudioSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan),
        )
    }
}
