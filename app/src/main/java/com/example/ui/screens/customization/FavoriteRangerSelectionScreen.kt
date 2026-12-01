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
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.RangerDef
import com.example.model.SignatureWeaponCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlin.math.sin

/**
 * Dedicated Favorite Ranger Selection Screen.
 * Provides browsing of all Rangers, full interactive HD-2D preview with continuous idle poses,
 * appearance effects, signature weapon inspect, and an independent Equip control.
 */
@Composable
fun FavoriteRangerSelectionScreen(
    data: GameDashboardData,
    onEquipFavoriteRanger: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onNavigateBack() }

    val allRangers = remember { GameCatalog.selectableRangers }
    val ownedMap = remember(data.rangers) { data.rangers.associateBy { it.rangerId } }
    val equippedId = data.profile.favoriteRangerId.ifBlank { allRangers.firstOrNull()?.id.orEmpty() }

    var previewRangerId by remember(equippedId) {
        mutableStateOf(if (equippedId.isNotBlank()) equippedId else allRangers.first().id)
    }

    val previewDef = remember(previewRangerId) { GameCatalog.getRanger(previewRangerId) ?: allRangers.first() }
    val previewOwned = ownedMap[previewDef.id]
    val isPreviewUnlocked = previewOwned?.unlocked == true
    val isPreviewEquipped = previewDef.id == equippedId

    val infiniteTransition = rememberInfiniteTransition(label = "idle_pose_anim")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ranger_scale",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(14.dp)
            .testTag("favorite_ranger_selection_screen"),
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
                    modifier = Modifier.testTag("btn_back_favorite_ranger"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ArcadeNeonGold,
                    )
                }
                Column {
                    Text(
                        text = "FAVORITE RANGER",
                        fontFamily = PixelifySansFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    Text(
                        text = "Select your identity showcase hero for Command Center",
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
                    text = "${ownedMap.values.count { it.unlocked }}/${allRangers.size} UNLOCKED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcadeNeonCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Preview Stage (Centerpiece)
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, previewDef.color.copy(alpha = 0.8f)),
            colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .testTag("favorite_ranger_preview_card"),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                Hd2dRangerHelmetArtwork(
                    rangerId = previewDef.id,
                    rangerName = previewDef.name,
                    fallbackDef = previewDef,
                    locked = !isPreviewUnlocked,
                    animated = true,
                    compact = false,
                    suitFormId = data.profile.equippedSuits[previewDef.id],
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ObsidianVoid.copy(alpha = 0.44f),
                                    ObsidianVoid.copy(alpha = 0.84f),
                                ),
                            ),
                        ),
                )
                // Interactive HD-2D Sprite with subtle breathing scale
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .scale(idlePulse)
                        .padding(bottom = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Hd2dRangerSpritePreview(
                        rangerId = previewDef.id,
                        rangerName = previewDef.name,
                        fallbackDef = previewDef,
                        animCategory = RangerAnimCategory.IDLE,
                        showPedestal = true,
                        modifier = Modifier.size(140.dp),
                    )
                }

                // Top Status Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArcadePixelBadge(
                        text = previewDef.season.badgeCode,
                        accent = previewDef.color,
                        fontSize = 10.sp,
                    )
                    if (isPreviewEquipped) {
                        Surface(
                            color = ArcadeNeonEmerald.copy(alpha = 0.20f),
                            border = BorderStroke(1.5.dp, ArcadeNeonEmerald),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = ArcadeNeonEmerald, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "EQUIPPED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ArcadeNeonEmerald,
                                )
                            }
                        }
                    } else if (!isPreviewUnlocked) {
                        Surface(
                            color = RangerCrimson.copy(alpha = 0.20f),
                            border = BorderStroke(1.5.dp, RangerCrimson),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = RangerCrimson, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "LOCKED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RangerCrimson,
                                )
                            }
                        }
                    }
                }

                // Bottom Info Overlay & Equip Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(SteelSurface.copy(alpha = 0.88f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = previewDef.name.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = "${previewDef.title} • ${previewDef.role}",
                            fontSize = 10.sp,
                            color = previewDef.color,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = {
                            if (isPreviewUnlocked && !isPreviewEquipped) {
                                onEquipFavoriteRanger(previewDef.id)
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
                        modifier = Modifier.testTag("btn_equip_favorite_ranger"),
                    ) {
                        Text(
                            text = if (isPreviewEquipped) "EQUIPPED" else if (isPreviewUnlocked) "EQUIP" else "LOCKED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Selection Grid
        Text(
            text = "SELECT RANGER TO PREVIEW & EQUIP",
            fontFamily = PixelifySansFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ArcadeNeonCyan,
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 74.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("grid_favorite_ranger_select"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(allRangers, key = { it.id }) { ranger ->
                val owned = ownedMap[ranger.id]
                val unlocked = owned?.unlocked == true
                val isSelected = ranger.id == previewRangerId
                val isCurrentEquipped = ranger.id == equippedId

                Surface(
                    onClick = { previewRangerId = ranger.id },
                    color = if (isSelected) ranger.color.copy(alpha = 0.25f) else SteelSurface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else if (isCurrentEquipped) 1.5.dp else 1.dp,
                        color = if (isSelected) ArcadeNeonGold else if (isCurrentEquipped) ArcadeNeonEmerald else BorderSteel,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("tile_ranger_${ranger.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                RangerPortraitThumbnail(
                                    rangerId = ranger.id,
                                    rangerName = ranger.name,
                                    accentColor = ranger.color,
                                    size = 46.dp,
                                    locked = !unlocked,
                                )
                                if (isCurrentEquipped) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(ArcadeNeonEmerald),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = ObsidianVoid, modifier = Modifier.size(10.dp))
                                    }
                                } else if (!unlocked) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(RangerCrimson),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                    }
                                }
                            }
                            Text(
                                text = ranger.name,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) TextPrimary else TextSecondary,
                                maxLines = 1,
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
