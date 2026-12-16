package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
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
import com.example.ui.presentation.LivingGraphicNovelSceneCanvas
import com.example.ui.presentation.PresentationDialoguePlacement
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.presentation.PresentationTransitionStyle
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComicCutsceneOverlay(
    scene: ComicSceneDef,
    confirmLabel: String = "CONTINUE",
    onFinish: () -> Unit,
    onSkip: () -> Unit = onFinish,
    missionId: String? = null,
) {
    BackHandler {
        onSkip()
    }

    var panelIndex by remember(scene.id) { mutableIntStateOf(0) }
    val safeIndex = panelIndex.coerceIn(0, (scene.panels.size - 1).coerceAtLeast(0))
    if (scene.panels.isEmpty()) return

    val unifiedEvent = remember(scene.id, missionId) {
        PresentationEventAdapters.fromCampaignScene(
            scene = scene,
            missionId = missionId,
            confirmLabel = confirmLabel,
        )
    }
    var panelElapsedMs by remember(scene.id, safeIndex) { mutableLongStateOf(0L) }
    var totalElapsedMs by remember(scene.id) { mutableLongStateOf(0L) }

    LaunchedEffect(scene.id, safeIndex) {
        var lastNs = System.nanoTime()
        while (true) {
            delay(33L)
            val nowNs = System.nanoTime()
            val delta = ((nowNs - lastNs) / 1_000_000L).coerceIn(1L, 50L)
            lastNs = nowNs
            panelElapsedMs += delta
            totalElapsedMs += delta
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("comic_cutscene_overlay"),
    ) {
        AnimatedContent(
            targetState = safeIndex,
            transitionSpec = {
                val style = unifiedEvent.effectiveScenes.getOrNull(targetState)?.transitionStyle
                    ?: PresentationTransitionStyle.CROSSFADE
                when (style) {
                    PresentationTransitionStyle.CUT_TO_BLACK ->
                        fadeIn(tween(380, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(260, easing = FastOutSlowInEasing))
                    PresentationTransitionStyle.CINEMATIC_PUSH ->
                        (fadeIn(tween(320, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { it / 16 }) togetherWith
                            (fadeOut(tween(220, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 16 })
                    PresentationTransitionStyle.CROSSFADE ->
                        fadeIn(tween(280, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(200, easing = FastOutSlowInEasing))
                }
            },
            label = "comic_cutscene_panel_transition",
            modifier = Modifier.fillMaxSize(),
        ) { targetIdx ->
            val panel = scene.panels.getOrNull(targetIdx) ?: return@AnimatedContent
            val activeBeat = unifiedEvent.effectiveScenes.getOrNull(targetIdx)
            val isLastPanel = targetIdx >= scene.panels.lastIndex
            val isTopDialogue = activeBeat?.dialoguePlacement == PresentationDialoguePlacement.TOP
            val safeStageBand = if (isTopDialogue) 0.48f to 0.94f else 0.10f to 0.54f

            if (panel.isCutToBlack) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianVoid)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 540.dp)
                            .verticalScroll(rememberScrollState()),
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
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val maxDialogueHeight = (maxHeight * 0.46f).coerceAtLeast(208.dp)

                    // Shared Live Living Graphic Novel Stage coordinated with the dialogue dock
                    if (activeBeat != null) {
                        val norm = (panelElapsedMs.toFloat() / activeBeat.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                        LivingGraphicNovelSceneCanvas(
                            scene = activeBeat,
                            sceneElapsedMs = panelElapsedMs,
                            totalElapsedMs = totalElapsedMs,
                            normalizedProgress = norm,
                            stageVerticalSafeBand = safeStageBand,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    val scrimBrush = if (isTopDialogue) {
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.62f),
                                ObsidianVoid.copy(alpha = 0.18f),
                                Color.Transparent,
                            ),
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ObsidianVoid.copy(alpha = 0.18f),
                                ObsidianVoid.copy(alpha = 0.62f),
                            ),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(scrimBrush)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!isTopDialogue) {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xE0111622)),
                            border = BorderStroke(1.8.dp, panel.accentColor.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .heightIn(max = maxDialogueHeight)
                                .align(Alignment.CenterHorizontally)
                                .testTag("cutscene_dialogue_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                // Compact Issue Header Strip + Controls Inline
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${scene.title.uppercase()} • ${scene.locationLabel}",
                                            fontFamily = PixelifySansFamily,
                                            fontSize = 11.5.sp,
                                            color = MorphinGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = CommandDeck.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, panel.accentColor),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "PANEL ${targetIdx + 1} / ${scene.panels.size}",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextPrimary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    panel.captionNarration?.let { caption ->
                                        Surface(
                                            color = MorphinGold.copy(alpha = 0.92f),
                                            border = BorderStroke(1.2.dp, Color.Black),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = caption,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.Black,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }

                                    // Compact Translucent Dialogue Content Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        ComicPanelPortraitBox(panel = panel, missionId = missionId)

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = panel.speakerName.uppercase(),
                                                    fontFamily = PixelifySansFamily,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = panel.accentColor,
                                                )
                                                Text(
                                                    text = "• ${panel.speakerRole}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (panel.isAlpha5Guide) {
                                                    ComicTagPill("GUIDE", MorphinGold)
                                                } else if (panel.isTerraVentureComms) {
                                                    ComicTagPill("TERRA VENTURE", CyberCyan)
                                                } else if (panel.highlightGridPortal) {
                                                    ComicTagPill("GRID PORTAL", ShadowViolet)
                                                }
                                            }
                                            Surface(
                                                color = Color(0xB80B101B),
                                                border = BorderStroke(1.2.dp, panel.accentColor.copy(alpha = 0.65f)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    text = panel.dialogue,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextPrimary,
                                                    lineHeight = 17.sp,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                // Compact Panel Controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = onSkip,
                                        border = BorderStroke(1.dp, BorderSteel),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("cutscene_skip_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FastForward,
                                            contentDescription = "Skip cutscene",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SKIP", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = {
                                            if (isLastPanel) {
                                                onFinish()
                                            } else {
                                                panelIndex = targetIdx + 1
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
                                            modifier = Modifier.size(17.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isLastPanel) confirmLabel else "NEXT PANEL",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                        )
                                    }
                                }
                            }
                        }

                        if (isTopDialogue) {
                            Spacer(modifier = Modifier.weight(1f))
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
private fun ComicPanelPortraitBox(
    panel: ComicPanelDef,
    missionId: String? = null,
) {
    val rangerId = when (panel.portraitKey) {
        EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "dairanger_red" -> EarthPrimeCampaignCatalog.DAIRANGER_RED_ID
        EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID, "lost_galaxy_phoenix", "kendrix_civilian" -> EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID
        EarthPrimeCampaignCatalog.IN_SPACE_YELLOW_ID, "in_space_yellow" -> EarthPrimeCampaignCatalog.IN_SPACE_YELLOW_ID
        EarthPrimeCampaignCatalog.IN_SPACE_PINK_ID, "in_space_pink" -> EarthPrimeCampaignCatalog.IN_SPACE_PINK_ID
        "in_space_silver" -> "in_space_silver"
        else -> null
    }
    val zordId = when (panel.portraitKey) {
        EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID, "zord_red_dragon_thunder" -> EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID
        EarthPrimeCampaignCatalog.CONDOR_ZORD_ID, "zord_condor_galactabeast", "zord_condor_galactazord" -> EarthPrimeCampaignCatalog.CONDOR_ZORD_ID
        EarthPrimeCampaignCatalog.STRATOFORCE_MEGAZORD_ID, "zord_stratoforce_megazord" -> EarthPrimeCampaignCatalog.STRATOFORCE_MEGAZORD_ID
        EarthPrimeCampaignCatalog.ASTRO_MEGAZORD_ID, "zord_astro_megazord" -> EarthPrimeCampaignCatalog.ASTRO_MEGAZORD_ID
        "zord_astro_megaship" -> "zord_astro_megaship"
        "zord_mega_winger" -> "zord_mega_winger"
        else -> null
    }
    val lowerSpeaker = panel.speakerName.lowercase()
    val lowerMission = missionId.orEmpty().lowercase()
    val customAssetRes = when (panel.portraitKey) {
        "civilian_rescue_shuttle" -> R.drawable.img_zord_civilian_rescue_shuttle
        "dark_fortress_dreadnought", "emp_surge" -> R.drawable.img_enemy_dark_fortress_dreadnought
        "mutated_dreadnought_titan" -> R.drawable.img_enemy_mutated_dreadnought_titan
        "alpha_5" -> R.drawable.img_mentor_alpha5
        "terra_venture" -> R.drawable.img_terra_venture_exterior
        "enemy_enforcer" -> R.drawable.img_enemy_prime_grid_anomaly_guardian_option_b
        "enemy_boss" -> if ("malakor" in lowerSpeaker || lowerMission.startsWith("act2")) {
            R.drawable.img_enemy_prime_archon_malakor_option_b
        } else {
            R.drawable.img_enemy_prime_dread_general_vexor_option_b
        }
        else -> null
    }

    when {
        customAssetRes != null -> {
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.8.dp, panel.accentColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(68.dp),
            ) {
                Image(
                    painter = painterResource(id = customAssetRes),
                    contentDescription = panel.speakerName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                )
            }
        }
        rangerId != null -> {
            val rDef = remember(rangerId) { GameCatalog.getRanger(rangerId) }
            RangerPortraitThumbnail(
                rangerId = rangerId,
                rangerName = rDef?.name ?: panel.speakerName,
                accentColor = panel.accentColor,
                size = 68.dp,
                fallbackDef = rDef,
            )
        }
        zordId != null -> {
            val zDef = remember(zordId) { GameCatalog.getZord(zordId) }
            val defaultForm = remember(zordId) {
                com.example.model.ZordTransformationCatalog.specFor(zordId)?.defaultFormId ?: "megazord"
            }
            ZordPixelPortraitThumbnail(
                zordId = zordId,
                zordName = zDef?.name ?: panel.speakerName,
                primaryColor = zDef?.color ?: RangerCrimson,
                accentColor = MorphinGold,
                formId = defaultForm,
                size = 68.dp,
            )
        }
        panel.portraitKey == "master_kaku_downed" -> {
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.8.dp, panel.accentColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(68.dp),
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
                border = BorderStroke(1.8.dp, panel.accentColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(68.dp),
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
        panel.portraitKey == EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID || panel.portraitKey == "lost_galaxy_green" -> {
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.8.dp, DragonEmerald),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(68.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_helmet_lost_galaxy_green_option_b),
                    contentDescription = "Lost Galaxy Green Ranger",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }
        }
        else -> {
            val badgeText = when (panel.portraitKey) {
                "grid_portal" -> "PORTAL"
                "explosion" -> "BOOM!"
                else -> "GRID"
            }
            val subText = when (panel.portraitKey) {
                "grid_portal" -> "GRID RIFT"
                "explosion" -> "BLAST"
                else -> "TRANSMISSION"
            }
            val tileColor = when (panel.portraitKey) {
                "grid_portal" -> CyberCyan
                "explosion" -> RangerCrimson
                else -> panel.accentColor
            }
            Surface(
                color = tileColor.copy(alpha = 0.16f),
                border = BorderStroke(1.8.dp, tileColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .size(68.dp)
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
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = subText,
                        tint = tileColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = badgeText,
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = subText,
                        fontSize = 7.5.sp,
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
