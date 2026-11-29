package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComicPanelDef
import com.example.model.ComicSceneDef
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-screen Graphic-Novel / Comic-Book Cutscene Overlay used across Earth Prime Campaign Acts.
 * Supports Alpha 5 Grid guidance panels, Terra Venture comms frames, Morphin Grid Energy Portals,
 * Injured Master Kaku, Red Dragon Thunder Zord, Lost Galaxy Green silhouette reveal, and Act Finale cut-to-black.
 */
@Composable
fun ComicCutsceneOverlay(
    scene: ComicSceneDef,
    confirmLabel: String = "CONTINUE",
    onFinish: () -> Unit,
    onSkip: () -> Unit = onFinish,
) {
    var panelIndex by remember(scene.id) { mutableIntStateOf(0) }
    val safeIndex = panelIndex.coerceIn(0, (scene.panels.size - 1).coerceAtLeast(0))
    val panel = scene.panels.getOrNull(safeIndex) ?: return
    val isLastPanel = safeIndex >= scene.panels.lastIndex

    val bgColor = if (panel.isCutToBlack) Color.Black else ObsidianVoid.copy(alpha = 0.94f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("comic_cutscene_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        if (panel.isCutToBlack) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = panel.speakerName.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 12.sp,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Text(
                    text = panel.dialogue,
                    fontFamily = PixelifySansFamily,
                    fontSize = 26.sp,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                panel.captionNarration?.let { caption ->
                    Surface(
                        color = MorphinGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, MorphinGold),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = caption,
                            fontFamily = PixelifySansFamily,
                            fontSize = 12.sp,
                            color = MorphinGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onFinish,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .heightIn(min = 50.dp)
                        .testTag("cutscene_next_button"),
                ) {
                    Text(
                        text = confirmLabel,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(2.2.dp, panel.accentColor),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Issue Header Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scene.title.uppercase(),
                                fontFamily = PixelifySansFamily,
                                fontSize = 14.sp,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = scene.locationLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, panel.accentColor),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "PANEL ${safeIndex + 1} / ${scene.panels.size}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Comic Frame Artwork & Narration Box
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(2.dp, panel.accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            panel.captionNarration?.let { caption ->
                                Surface(
                                    color = MorphinGold,
                                    border = BorderStroke(1.5.dp, Color.Black),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = caption,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.Black,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ComicPanelPortraitBox(panel = panel)

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = panel.speakerName.uppercase(),
                                            fontFamily = PixelifySansFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = panel.accentColor,
                                        )
                                        if (panel.isAlpha5Guide) {
                                            ComicTagPill("GUIDE", MorphinGold)
                                        } else if (panel.isTerraVentureComms) {
                                            ComicTagPill("TERRA VENTURE", CyberCyan)
                                        } else if (panel.highlightGridPortal) {
                                            ComicTagPill("GRID PORTAL", ShadowViolet)
                                        }
                                    }
                                    Text(
                                        text = panel.speakerRole,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                    Surface(
                                        color = Color(0xFF151C2B),
                                        border = BorderStroke(1.5.dp, panel.accentColor.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = panel.dialogue,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            lineHeight = 19.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = BorderSteel.copy(alpha = 0.45f))

                    // Comic Panel Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = onSkip,
                            border = BorderStroke(1.dp, BorderSteel),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cutscene_skip_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = "Skip cutscene",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("SKIP", color = TextSecondary, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (isLastPanel) {
                                    onFinish()
                                } else {
                                    panelIndex = safeIndex + 1
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = panel.accentColor,
                                contentColor = ObsidianVoid,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cutscene_next_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLastPanel) confirmLabel else "NEXT PANEL",
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComicTagPill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color),
        shape = RoundedCornerShape(4.dp),
    ) {
        Text(
            text = label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun ComicPanelPortraitBox(panel: ComicPanelDef) {
    val rangerId = when (panel.portraitKey) {
        EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "dairanger_red" -> EarthPrimeCampaignCatalog.DAIRANGER_RED_ID
        else -> null
    }
    val zordId = when (panel.portraitKey) {
        EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID, "zord_red_dragon_thunder" -> EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID
        else -> null
    }

    when {
        rangerId != null -> {
            val rDef = remember(rangerId) { GameCatalog.getRanger(rangerId) }
            RangerPortraitThumbnail(
                rangerId = rangerId,
                rangerName = rDef?.name ?: panel.speakerName,
                accentColor = panel.accentColor,
                size = 86.dp,
                fallbackDef = rDef,
            )
        }
        zordId != null -> {
            val zDef = remember(zordId) { GameCatalog.getZord(zordId) }
            ZordPixelPortraitThumbnail(
                zordId = zordId,
                zordName = zDef?.name ?: "Red Dragon Thunder Zord",
                primaryColor = zDef?.color ?: RangerCrimson,
                accentColor = MorphinGold,
                formId = "dragon",
                size = 86.dp,
            )
        }
        panel.portraitKey == "master_kaku_downed" -> {
            Surface(
                color = CommandDeck,
                border = BorderStroke(2.dp, panel.accentColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(86.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mentor_master_kaku_downed),
                    contentDescription = "Injured Master Kaku",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }
        }
        panel.portraitKey == "master_kaku" -> {
            Surface(
                color = CommandDeck,
                border = BorderStroke(2.dp, panel.accentColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(86.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mentor_master_kaku_option_b),
                    contentDescription = "Master Kaku",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }
        }
        else -> {
            val badgeText = when (panel.portraitKey) {
                "alpha_5" -> "A5"
                "grid_portal" -> "PORTAL"
                "terra_venture" -> "TV-01"
                "lost_galaxy_green" -> "LG-GRN"
                "explosion" -> "BOOM!"
                "enemy_enforcer", "enemy_boss" -> "HOSTILE"
                else -> "GRID"
            }
            val subText = when (panel.portraitKey) {
                "alpha_5" -> "ALPHA 5"
                "grid_portal" -> "GRID RIFT"
                "terra_venture" -> "TERRA VENTURE"
                "lost_galaxy_green" -> "LOST GALAXY"
                "explosion" -> "BLAST"
                else -> "TRANSMISSION"
            }
            val tileColor = when (panel.portraitKey) {
                "lost_galaxy_green" -> DragonEmerald
                "grid_portal" -> CyberCyan
                "alpha_5" -> MorphinGold
                "explosion", "enemy_enforcer", "enemy_boss" -> RangerCrimson
                else -> panel.accentColor
            }
            Surface(
                color = tileColor.copy(alpha = 0.16f),
                border = BorderStroke(2.dp, tileColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(tileColor.copy(alpha = 0.30f), ObsidianVoid),
                        ),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = subText,
                        tint = tileColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = badgeText,
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = subText,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = tileColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
