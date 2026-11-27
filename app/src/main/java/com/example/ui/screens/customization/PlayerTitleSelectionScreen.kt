package com.example.ui.screens.customization

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Stars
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProfileCatalog
import com.example.model.ProfileTitleDef
import com.example.ui.components.ArcadePixelBadge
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
import kotlin.math.sin

/**
 * Dedicated Player Title Selection Screen.
 * Previews the title badge with continuous glow, energy, and particle effects exactly
 * as it appears on the Command screen identity showcase.
 */
@Composable
fun PlayerTitleSelectionScreen(
    data: GameDashboardData,
    onEquipTitle: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onNavigateBack() }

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

    val infiniteTransition = rememberInfiniteTransition(label = "title_glow_anim")
    val glowPhase by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_phase",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(14.dp)
            .testTag("player_title_selection_screen"),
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
                    modifier = Modifier.testTag("btn_back_player_title"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ArcadeNeonGold,
                    )
                }
                Column {
                    Text(
                        text = "PLAYER TITLE",
                        fontFamily = PixelifySansFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    Text(
                        text = "Customize your prestigious battlefield designation",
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
                    text = "${unlockedTitles.size}/${allTitles.size} UNLOCKED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcadeNeonCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Live Preview Centerpiece Card
        Card(
            shape = RoundedCornerShape(16.dp),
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
                                ObsidianVoid.copy(alpha = 0.95f),
                            ),
                        ),
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "COMMAND DISPLAY PREVIEW",
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcadeNeonCyan,
                )

                // The Exact Animated Title Badge as shown on Command Centerpiece
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.88f),
                    border = BorderStroke(
                        width = 1.8.dp,
                        color = previewTitle.accentColor.copy(alpha = glowPhase),
                    ),
                    shape = RoundedCornerShape(999.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .scale(0.98f + 0.04f * glowPhase)
                        .padding(vertical = 4.dp),
                ) {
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
                            fontSize = 14.sp,
                            color = previewTitle.accentColor,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                // Unlock hint & description
                Text(
                    text = previewTitle.unlockHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isPreviewUnlocked) TextPrimary else TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isPreviewEquipped) {
                        ArcadePixelBadge(
                            text = "CURRENTLY EQUIPPED",
                            accent = ArcadeNeonEmerald,
                            fontSize = 9.sp,
                        )
                    } else if (!isPreviewUnlocked) {
                        ArcadePixelBadge(
                            text = "LOCKED — COMPLETE OBJECTIVE",
                            accent = RangerCrimson,
                            fontSize = 9.sp,
                        )
                    } else {
                        ArcadePixelBadge(
                            text = "AVAILABLE TO EQUIP",
                            accent = ArcadeNeonCyan,
                            fontSize = 9.sp,
                        )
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
                            text = if (isPreviewEquipped) "EQUIPPED" else if (isPreviewUnlocked) "EQUIP TITLE" else "LOCKED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Titles List
        Text(
            text = "AVAILABLE TITLES",
            fontFamily = PixelifySansFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ArcadeNeonCyan,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("list_player_titles"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(allTitles, key = { it.id }) { title ->
                val isUnlocked = title.isUnlocked(stats)
                val isSelected = title.id == previewTitleId
                val isEquipped = title.id == equippedTitleId

                Surface(
                    onClick = { previewTitleId = title.id },
                    color = if (isSelected) title.accentColor.copy(alpha = 0.20f) else SteelSurface,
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
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                color = ObsidianVoid.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, if (isUnlocked) title.accentColor else BorderSteel),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Icon(
                                    imageVector = if (isUnlocked) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (isUnlocked) title.accentColor else TextSecondary,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(16.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = title.label,
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnlocked) TextPrimary else TextSecondary,
                                )
                                Text(
                                    text = title.unlockHint,
                                    fontSize = 9.5.sp,
                                    color = if (isUnlocked) title.accentColor else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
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
