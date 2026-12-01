package com.example.ui.screens.customization

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ProfileCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ProfileInsigniaCrest
import com.example.ui.components.drawProfilePlatePattern
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Modal Pop-Up Menu for Player Plate selection directly over the Command Screen
 * (replacing the old full-screen / tab system).
 */
@Composable
fun PlayerPlateSelectionDialog(
    data: GameDashboardData,
    onEquipPlate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val stats = remember(data.profile, data.rangers, data.zords) {
        ProfileCatalog.computeStats(data.profile, data.rangers, data.zords)
    }
    val allPlates = remember { ProfileCatalog.plates }
    val unlockedPlates = remember(stats) { ProfileCatalog.unlockedPlates(stats) }
    val equippedPlateId = data.profile.equippedPlateId.ifBlank { "plate_command_steel" }

    var previewPlateId by remember(equippedPlateId) {
        mutableStateOf(equippedPlateId)
    }

    val previewPlate = remember(previewPlateId) { ProfileCatalog.getPlate(previewPlateId) }
    val isPreviewUnlocked = previewPlate.isUnlocked(stats)
    val isPreviewEquipped = previewPlate.id == equippedPlateId

    val infiniteTransition = rememberInfiniteTransition(label = "plate_dialog_anim")
    val platePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "plate_dialog_phase",
    )
    val borderPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "plate_dialog_pulse",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler(onBack = onDismiss)

        Surface(
            color = ObsidianVoid,
            border = BorderStroke(1.8.dp, previewPlate.borderColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .widthIn(max = 480.dp)
                .heightIn(max = 640.dp)
                .testTag("player_plate_selection_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = null,
                            tint = ArcadeNeonGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "PLAYER PLATE",
                                fontFamily = PixelifySansFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonGold,
                            )
                            Text(
                                text = "${unlockedPlates.size}/${allPlates.size} UNLOCKED • ANIMATED BANNER",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonCyan,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_plate_dialog"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = MetallicSilver,
                        )
                    }
                }

                // Live Animated Plate Preview
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, previewPlate.borderColor.copy(alpha = borderPulse)),
                    colors = CardDefaults.cardColors(containerColor = previewPlate.gradientStart),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_plate_preview_card"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(previewPlate.gradientStart, previewPlate.gradientMid, previewPlate.gradientEnd),
                                ),
                            ),
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawProfilePlatePattern(previewPlate, platePhase)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = ObsidianVoid.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, previewPlate.borderColor.copy(alpha = borderPulse)),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = previewPlate.name.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = previewPlate.accentColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }

                                if (isPreviewEquipped) {
                                    ArcadePixelBadge(
                                        text = "EQUIPPED",
                                        accent = ArcadeNeonEmerald,
                                        fontSize = 9.sp,
                                    )
                                } else if (!isPreviewUnlocked) {
                                    ArcadePixelBadge(
                                        text = "LOCKED",
                                        accent = RangerCrimson,
                                        fontSize = 9.sp,
                                    )
                                }
                            }

                            Text(
                                text = previewPlate.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = previewPlate.unlockHint,
                                    fontSize = 10.sp,
                                    color = if (isPreviewUnlocked) previewPlate.accentColor else TextSecondary,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Button(
                                    onClick = {
                                        if (isPreviewUnlocked && !isPreviewEquipped) {
                                            onEquipPlate(previewPlate.id)
                                        }
                                    },
                                    enabled = isPreviewUnlocked && !isPreviewEquipped,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ArcadeNeonGold,
                                        contentColor = ObsidianVoid,
                                        disabledContainerColor = CommandDeck,
                                        disabledContentColor = MetallicSilver,
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("btn_equip_plate"),
                                ) {
                                    Text(
                                        text = if (isPreviewEquipped) "EQUIPPED" else if (isPreviewUnlocked) "EQUIP" else "LOCKED",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Plate Options List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 180.dp, max = 330.dp)
                        .testTag("list_player_plates"),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    items(allPlates, key = { it.id }) { plate ->
                        val isUnlocked = plate.isUnlocked(stats)
                        val isSelected = plate.id == previewPlateId
                        val isEquipped = plate.id == equippedPlateId

                        Surface(
                            onClick = { previewPlateId = plate.id },
                            color = if (isSelected) plate.borderColor.copy(alpha = 0.22f) else SteelSurface,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else if (isEquipped) 1.5.dp else 1.dp,
                                color = if (isSelected) ArcadeNeonGold else if (isEquipped) ArcadeNeonEmerald else BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tile_plate_${plate.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 58.dp, height = 38.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(plate.gradientStart, plate.gradientMid, plate.gradientEnd),
                                            ),
                                        ),
                                ) {
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        drawProfilePlatePattern(plate, if (isSelected) platePhase else 0.15f)
                                    }
                                    if (!isUnlocked) {
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(ObsidianVoid.copy(alpha = 0.65f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Filled.Lock, contentDescription = null, tint = RangerCrimson, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = plate.name,
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUnlocked) TextPrimary else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = plate.unlockHint,
                                        fontSize = 9.sp,
                                        color = if (isUnlocked) plate.accentColor else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (isEquipped) {
                                    Icon(Icons.Filled.Check, contentDescription = "Equipped", tint = ArcadeNeonEmerald, modifier = Modifier.size(18.dp))
                                } else if (!isUnlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = RangerCrimson, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modal Pop-Up Menu for Player Title selection directly over the Command Screen
 * (replacing the old full-screen / tab system).
 */
@Composable
fun PlayerTitleSelectionDialog(
    data: GameDashboardData,
    onEquipTitle: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val stats = remember(data.profile, data.rangers, data.zords) {
        ProfileCatalog.computeStats(data.profile, data.rangers, data.zords)
    }
    val allTitles = remember { ProfileCatalog.titles }
    val unlockedTitles = remember(stats) { ProfileCatalog.unlockedTitles(stats) }
    val equippedTitleId = data.profile.equippedTitleId.ifBlank { "title_rookie" }

    var previewTitleId by remember(equippedTitleId) {
        mutableStateOf(equippedTitleId)
    }

    val previewTitle = remember(previewTitleId) { ProfileCatalog.getTitle(previewTitleId) }
    val isPreviewUnlocked = previewTitle.isUnlocked(stats)
    val isPreviewEquipped = previewTitle.id == equippedTitleId

    val infiniteTransition = rememberInfiniteTransition(label = "title_dialog_anim")
    val glowPhase by infiniteTransition.animateFloat(
        initialValue = 0.50f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "title_dialog_glow",
    )
    val shimmerSweep by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "title_dialog_sweep",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler(onBack = onDismiss)

        Surface(
            color = ObsidianVoid,
            border = BorderStroke(1.8.dp, previewTitle.accentColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .widthIn(max = 480.dp)
                .heightIn(max = 640.dp)
                .testTag("player_title_selection_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MilitaryTech,
                            contentDescription = null,
                            tint = ArcadeNeonGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "PLAYER TITLE",
                                fontFamily = PixelifySansFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonGold,
                            )
                            Text(
                                text = "${unlockedTitles.size}/${allTitles.size} UNLOCKED • COMMAND DESIGNATION",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonCyan,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_title_dialog"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = MetallicSilver,
                        )
                    }
                }

                // Live Preview Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, previewTitle.accentColor.copy(alpha = glowPhase)),
                    colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_title_preview_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        previewTitle.accentColor.copy(alpha = 0.22f * glowPhase),
                                        ObsidianVoid.copy(alpha = 0.96f),
                                    ),
                                ),
                            )
                            .padding(13.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.90f),
                            border = BorderStroke(1.8.dp, previewTitle.accentColor.copy(alpha = glowPhase)),
                            shape = RoundedCornerShape(999.dp),
                            shadowElevation = 6.dp,
                            modifier = Modifier.scale(0.98f + 0.03f * glowPhase),
                        ) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp))) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val cx = size.width * shimmerSweep
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                previewTitle.accentColor.copy(alpha = 0.24f),
                                                Color.White.copy(alpha = 0.16f),
                                                Color.Transparent,
                                            ),
                                            startX = cx - size.width * 0.28f,
                                            endX = cx + size.width * 0.28f,
                                        ),
                                    )
                                }
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MilitaryTech,
                                        contentDescription = null,
                                        tint = previewTitle.accentColor,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = previewTitle.label.uppercase(),
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 13.5.sp,
                                        color = previewTitle.accentColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Text(
                            text = previewTitle.unlockHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPreviewUnlocked) TextPrimary else TextSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isPreviewEquipped) {
                                ArcadePixelBadge(
                                    text = "EQUIPPED",
                                    accent = ArcadeNeonEmerald,
                                    fontSize = 9.sp,
                                )
                            } else if (!isPreviewUnlocked) {
                                ArcadePixelBadge(
                                    text = "LOCKED",
                                    accent = RangerCrimson,
                                    fontSize = 9.sp,
                                )
                            } else {
                                Spacer(modifier = Modifier.size(1.dp))
                            }

                            Button(
                                onClick = {
                                    if (isPreviewUnlocked && !isPreviewEquipped) {
                                        onEquipTitle(previewTitle.id)
                                    }
                                },
                                enabled = isPreviewUnlocked && !isPreviewEquipped,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeNeonGold,
                                    contentColor = ObsidianVoid,
                                    disabledContainerColor = CommandDeck,
                                    disabledContentColor = MetallicSilver,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("btn_equip_title"),
                            ) {
                                Text(
                                    text = if (isPreviewEquipped) "EQUIPPED" else if (isPreviewUnlocked) "EQUIP" else "LOCKED",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }

                // Title List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 180.dp, max = 330.dp)
                        .testTag("list_player_titles"),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    items(allTitles, key = { it.id }) { title ->
                        val isUnlocked = title.isUnlocked(stats)
                        val isSelected = title.id == previewTitleId
                        val isEquipped = title.id == equippedTitleId

                        Surface(
                            onClick = { previewTitleId = title.id },
                            color = if (isSelected) title.accentColor.copy(alpha = 0.22f) else SteelSurface,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else if (isEquipped) 1.5.dp else 1.dp,
                                color = if (isSelected) ArcadeNeonGold else if (isEquipped) ArcadeNeonEmerald else BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tile_title_${title.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (isUnlocked) title.accentColor else RangerCrimson,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column {
                                        Text(
                                            text = title.label,
                                            fontFamily = PixelifySansFamily,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUnlocked) TextPrimary else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = title.unlockHint,
                                            fontSize = 9.sp,
                                            color = if (isUnlocked) title.accentColor else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                if (isEquipped) {
                                    Icon(Icons.Filled.Check, contentDescription = "Equipped", tint = ArcadeNeonEmerald, modifier = Modifier.size(18.dp))
                                } else if (!isUnlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = RangerCrimson, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modal Pop-Up Menu for equipping earned Insignias (Master Sanctuary Lv. 60 Insignias &
 * earned Service/Tower/Expedition Insignias) directly onto the Favorite Ranger Card.
 * Mirrors [PlayerPlateSelectionDialog] and [PlayerTitleSelectionDialog].
 */
@Composable
fun PlayerInsigniaSelectionDialog(
    data: GameDashboardData,
    onEquipInsignia: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val stats = remember(data.profile, data.rangers, data.zords) {
        ProfileCatalog.computeStats(data.profile, data.rangers, data.zords)
    }
    val allInsignias = remember { ProfileCatalog.insignias }
    val unlockedInsignias = remember(stats) { ProfileCatalog.unlockedInsignias(stats) }
    val equippedInsigniaId = data.profile.equippedInsigniaId

    var previewInsigniaId by remember(equippedInsigniaId) {
        mutableStateOf(
            equippedInsigniaId.ifBlank {
                unlockedInsignias.firstOrNull()?.id ?: allInsignias.first().id
            },
        )
    }

    val previewInsignia = remember(previewInsigniaId) {
        ProfileCatalog.getInsignia(previewInsigniaId) ?: allInsignias.first()
    }
    val isPreviewUnlocked = previewInsignia.isUnlocked(stats)
    val isPreviewEquipped = previewInsignia.id == equippedInsigniaId

    val infiniteTransition = rememberInfiniteTransition(label = "insignia_dialog_anim")
    val glowPhase by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "insignia_dialog_glow",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler(onBack = onDismiss)

        Surface(
            color = ObsidianVoid,
            border = BorderStroke(1.8.dp, previewInsignia.primaryColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .widthIn(max = 480.dp)
                .heightIn(max = 650.dp)
                .testTag("player_insignia_selection_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = ArcadeNeonGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "RANGER INSIGNIA",
                                fontFamily = PixelifySansFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonGold,
                            )
                            Text(
                                text = "${unlockedInsignias.size}/${allInsignias.size} EARNED • INSIGNIAS & CAREER BADGES",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonCyan,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_insignia_dialog"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = MetallicSilver,
                        )
                    }
                }

                // Live Animated Insignia Crest Preview Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, previewInsignia.primaryColor.copy(alpha = glowPhase)),
                    colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_insignia_preview_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        previewInsignia.primaryColor.copy(alpha = 0.24f * glowPhase),
                                        ObsidianVoid.copy(alpha = 0.96f),
                                    ),
                                ),
                            )
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ProfileInsigniaCrest(
                                insignia = previewInsignia,
                                size = 64.dp,
                                animated = isPreviewUnlocked,
                                locked = !isPreviewUnlocked,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    ArcadePixelBadge(
                                        text = previewInsignia.sourceLabel,
                                        accent = previewInsignia.secondaryColor,
                                        fontSize = 8.sp,
                                    )
                                    if (isPreviewEquipped) {
                                        ArcadePixelBadge(
                                            text = "EQUIPPED",
                                            accent = ArcadeNeonEmerald,
                                            fontSize = 8.sp,
                                        )
                                    } else if (!isPreviewUnlocked) {
                                        ArcadePixelBadge(
                                            text = "LOCKED",
                                            accent = RangerCrimson,
                                            fontSize = 8.sp,
                                        )
                                    }
                                }
                                Text(
                                    text = previewInsignia.name.uppercase(),
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = previewInsignia.primaryColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = previewInsignia.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = previewInsignia.unlockHint,
                                fontSize = 10.sp,
                                color = if (isPreviewUnlocked) previewInsignia.accentColor else TextSecondary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (isPreviewEquipped) {
                                    OutlinedButton(
                                        onClick = { onEquipInsignia("") },
                                        border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.85f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("btn_unequip_insignia"),
                                    ) {
                                        Text(
                                            text = "REMOVE",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RangerCrimson,
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            if (isPreviewUnlocked) {
                                                onEquipInsignia(previewInsignia.id)
                                            }
                                        },
                                        enabled = isPreviewUnlocked,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ArcadeNeonGold,
                                            contentColor = ObsidianVoid,
                                            disabledContainerColor = CommandDeck,
                                            disabledContentColor = MetallicSilver,
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("btn_equip_insignia"),
                                    ) {
                                        Text(
                                            text = if (isPreviewUnlocked) "EQUIP" else "LOCKED",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Insignia Collection List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 180.dp, max = 330.dp)
                        .testTag("list_player_insignias"),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    items(allInsignias, key = { it.id }) { insignia ->
                        val isUnlocked = insignia.isUnlocked(stats)
                        val isSelected = insignia.id == previewInsigniaId
                        val isEquipped = insignia.id == equippedInsigniaId

                        Surface(
                            onClick = { previewInsigniaId = insignia.id },
                            color = if (isSelected) insignia.primaryColor.copy(alpha = 0.22f) else SteelSurface,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else if (isEquipped) 1.5.dp else 1.dp,
                                color = if (isSelected) ArcadeNeonGold else if (isEquipped) ArcadeNeonEmerald else BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tile_insignia_${insignia.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ProfileInsigniaCrest(
                                    insignia = insignia,
                                    size = 40.dp,
                                    animated = isSelected && isUnlocked,
                                    locked = !isUnlocked,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = insignia.name,
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUnlocked) TextPrimary else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${insignia.sourceLabel} • ${insignia.unlockHint}",
                                        fontSize = 9.sp,
                                        color = if (isUnlocked) insignia.primaryColor else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (isEquipped) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = "Equipped",
                                        tint = ArcadeNeonEmerald,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else if (!isUnlocked) {
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = "Locked",
                                        tint = RangerCrimson,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
