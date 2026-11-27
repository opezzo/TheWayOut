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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProfileCatalog
import com.example.model.ProfilePlateDef
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.drawProfilePlatePattern
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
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
 * Dedicated Player Plate Selection Screen.
 * Previews the complete procedural plate presentation including animated procedural backdrop art,
 * border lighting, ambient energy, and independent equip control.
 */
@Composable
fun PlayerPlateSelectionScreen(
    data: GameDashboardData,
    onEquipPlate: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onNavigateBack() }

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

    val infiniteTransition = rememberInfiniteTransition(label = "plate_anim")
    val platePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "plate_phase",
    )
    val borderPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "border_pulse",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(14.dp)
            .testTag("player_plate_selection_screen"),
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
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("btn_back_player_plate"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ArcadeNeonGold,
                    )
                }
                Column {
                    Text(
                        text = "PLAYER PLATE",
                        fontFamily = PixelifySansFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    Text(
                        text = "Commander plate styling & procedural energy field",
                        fontSize = 10.sp,
                        color = TextSecondary,
                    )
                }
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "${unlockedPlates.size}/${allPlates.size} UNLOCKED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcadeNeonCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Live Animated Plate Preview
        Card(
            shape = RoundedCornerShape(16.dp),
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
                // Procedural Canvas with active animation phase
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawProfilePlatePattern(previewPlate, platePhase)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                text = "PLATE: ${previewPlate.name.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = previewPlate.accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }

                        if (isPreviewEquipped) {
                            ArcadePixelBadge(
                                text = "CURRENTLY EQUIPPED",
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
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = previewPlate.unlockHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPreviewUnlocked) previewPlate.accentColor else TextSecondary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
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
                                text = if (isPreviewEquipped) "EQUIPPED" else if (isPreviewUnlocked) "EQUIP PLATE" else "LOCKED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }

        // Plate Options List
        Text(
            text = "AVAILABLE PLATES",
            fontFamily = PixelifySansFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ArcadeNeonCyan,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("list_player_plates"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Mini swatch of plate gradient & pattern
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(plate.gradientStart, plate.gradientMid, plate.gradientEnd),
                                    ),
                                ),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawProfilePlatePattern(plate, 0f)
                            }
                            if (!isUnlocked) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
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
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnlocked) TextPrimary else TextSecondary,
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
                            Surface(
                                color = ArcadeNeonEmerald.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, ArcadeNeonEmerald),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "EQUIPPED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ArcadeNeonEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
