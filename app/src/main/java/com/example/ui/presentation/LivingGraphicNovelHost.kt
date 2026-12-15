package com.example.ui.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.combat.vfx.VfxPaletteTokens
import com.example.model.GameCatalog
import com.example.model.RewardCardVisualKind
import com.example.model.RewardToastItem
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.ZordPixelPortraitThumbnail
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Single Unified Overlay Host for Ranger Saga's 4-Level Living Graphic Novel System.
 *
 * Guarantees:
 * - Drives [LivingGraphicNovelDirector.stepTimeline] strictly at 1.0x real-time via Compose
 *   `withFrameNanos` (completely independent of 1x / 2x / 3x combat speed).
 * - Automatically pauses/resumes on Activity lifecycle ON_PAUSE / ON_RESUME and releases
 *   presentation-owned atlas leases cleanly on disposal.
 * - Renders all four presentation levels through one shared visual & interaction architecture:
 *   - Level 1 (`lgn_level1_compact`): Non-blocking compact floating banner.
 *   - Level 2 (`lgn_level2_reveal`): Animated graphic reveal card with live mini stage & rewards.
 *   - Level 3 (`lgn_level3_cinematic`): Signature cinematic portrait reveal (4-beat showcase).
 *   - Level 4 (`lgn_level4_sequence`): Full graphic novel story & boss introduction sequence.
 */
@Composable
fun LivingGraphicNovelHost(
    director: LivingGraphicNovelDirector,
    modifier: Modifier = Modifier,
) {
    val state by director.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, director) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> director.onLifecyclePause()
                Lifecycle.Event.ON_RESUME -> director.onLifecycleResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            director.releasePresentationResourcesOnly()
        }
    }

    // Strict 1.0x real-time timeline ticker (decoupled from combat speed 1x/2x/3x)
    LaunchedEffect(state.activeEvent?.id, state.isPaused) {
        if (state.activeEvent == null || state.isPaused) return@LaunchedEffect
        var lastNs = System.nanoTime()
        while (true) {
            delay(33L)
            val nowNs = System.nanoTime()
            val deltaMs = ((nowNs - lastNs) / 1_000_000L).coerceIn(1L, 50L)
            lastNs = nowNs
            director.stepTimeline(deltaMs)
        }
    }

    val active = state.activeEvent
    val scene = state.activeScene

    // Intercept system Back on blocking presentations (Levels 2–4) cleanly
    BackHandler(enabled = active != null && active.level != PresentationLevel.LEVEL_1_COMPACT) {
        if (active?.skippable == true) {
            director.skipActive()
        } else {
            director.advanceSceneOrComplete()
        }
    }

    AnimatedVisibility(
        visible = active != null && scene != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize(),
    ) {
        val evt = active ?: return@AnimatedVisibility
        val activeScene = scene ?: return@AnimatedVisibility

        when (evt.level) {
            PresentationLevel.LEVEL_1_COMPACT -> Level1CompactBanner(
                event = evt,
                onDismiss = director::dismissActive,
            )
            PresentationLevel.LEVEL_2_ANIMATED_REVEAL -> Level2AnimatedReveal(
                event = evt,
                scene = activeScene,
                state = state,
                onSkip = director::skipActive,
                onContinue = director::advanceSceneOrComplete,
            )
            PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC -> Level3SignatureCinematic(
                event = evt,
                scene = activeScene,
                state = state,
                onSkip = director::skipActive,
                onContinue = director::advanceSceneOrComplete,
            )
            PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE -> Level4GraphicNovelSequence(
                event = evt,
                scene = activeScene,
                state = state,
                onSkip = director::skipActive,
                onContinue = director::advanceSceneOrComplete,
            )
        }
    }
}

@Composable
private fun Level1CompactBanner(
    event: PresentationEvent,
    onDismiss: () -> Unit,
) {
    val accent = if (event.isErrorNotice) DangerRed else event.accentColor
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            color = CommandDeck.copy(alpha = 0.96f),
            border = BorderStroke(2.dp, accent),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clickable(onClick = onDismiss)
                .testTag("lgn_level1_compact"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = event.kicker.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (event.body.isNotBlank()) {
                        Text(
                            text = event.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = buttonInkFor(accent),
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("lgn_continue_button"),
                ) {
                    Text(
                        text = event.buttonLabel,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Level2AnimatedReveal(
    event: PresentationEvent,
    scene: PresentationSceneBeat,
    state: LivingGraphicNovelDirectorState,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
            .testTag("lgn_level2_reveal"),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(2.dp, scene.accentColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .then(if (event.missionResult != null) Modifier.testTag("lgn_mission_result_card") else Modifier),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Live Animated Graphic Header Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                ) {
                    LivingGraphicNovelSceneCanvas(
                        scene = scene,
                        sceneElapsedMs = state.sceneElapsedMs,
                        totalElapsedMs = state.totalElapsedMs,
                        normalizedProgress = state.normalizedSceneProgress,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        color = CommandDeck.copy(alpha = 0.90f),
                        border = BorderStroke(1.2.dp, scene.accentColor),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                    ) {
                        Text(
                            text = scene.kicker.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = scene.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = scene.title,
                        fontFamily = PixelifySansFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                    )
                    if (event.body.isNotBlank()) {
                        Text(
                            text = event.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }

                    val mr = event.missionResult
                    if (mr != null) {
                        if (mr.starCriteriaText.isNotBlank()) {
                            Text(
                                text = mr.starCriteriaText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (mr.extraLines.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                mr.extraLines.forEach { line ->
                                    Surface(
                                        color = CommandDeck,
                                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                        if (!mr.towerAdvanceError.isNullOrBlank()) {
                            Surface(
                                color = DangerRed.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lgn_tower_error_banner"),
                            ) {
                                Text(
                                    text = mr.towerAdvanceError,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DangerRed,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    if (event.rewardItems.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            maxItemsInEachRow = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lgn_mission_rewards_grid"),
                        ) {
                            event.rewardItems.forEach { item ->
                                PresentationRewardCard(item = item)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val mr = event.missionResult
                    if (mr != null && mr.canAdvanceTowerFloor && mr.onAdvanceTowerFloor != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lgn_mission_next_floor_button"),
                        ) {
                            Button(
                                onClick = mr.onAdvanceTowerFloor,
                                enabled = !mr.isAdvancingTowerFloor,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MorphinGold,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("lgn_next_tower_floor_button"),
                            ) {
                                if (mr.isAdvancingTowerFloor) {
                                    CircularProgressIndicator(
                                        color = ObsidianVoid,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SAVING FLOOR PROGRESS...", fontWeight = FontWeight.ExtraBold)
                                } else {
                                    Text(
                                        text = if (!mr.towerAdvanceError.isNullOrBlank()) "RETRY FLOOR SAVE" else "NEXT TOWER FLOOR",
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }

                    PresentationActionBar(
                        skippable = event.skippable && !state.isLastScene,
                        primaryLabel = if (state.isLastScene) event.buttonLabel else "NEXT",
                        accentColor = scene.accentColor,
                        onSkip = onSkip,
                        onContinue = onContinue,
                    )
                }
            }
        }
    }
}

@Composable
private fun Level3SignatureCinematic(
    event: PresentationEvent,
    scene: PresentationSceneBeat,
    state: LivingGraphicNovelDirectorState,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("lgn_level3_cinematic"),
    ) {
        // Full Portrait Graphic Novel Live Stage
        LivingGraphicNovelSceneCanvas(
            scene = scene,
            sceneElapsedMs = state.sceneElapsedMs,
            totalElapsedMs = state.totalElapsedMs,
            normalizedProgress = state.normalizedSceneProgress,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Beat Telemetry Strip & Quick Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = CommandDeck.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, scene.accentColor),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = scene.kicker.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = scene.accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                if (state.sceneCount > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        for (i in 0 until state.sceneCount) {
                            val activeDot = i == state.activeSceneIndex
                            Surface(
                                color = if (activeDot) scene.accentColor else CommandDeck.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, scene.accentColor),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.size(width = if (activeDot) 22.dp else 10.dp, height = 7.dp),
                            ) {}
                        }
                    }
                }
            }

            // Bottom Graphic-Novel Signature Reveal Frame
            Card(
                colors = CardDefaults.cardColors(containerColor = CommandDeck.copy(alpha = 0.92f)),
                border = BorderStroke(2.dp, scene.accentColor),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .widthIn(max = 580.dp)
                    .align(Alignment.CenterHorizontally),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        scene.captionNarration?.let { caption ->
                            Surface(
                                color = MorphinGold,
                                border = BorderStroke(1.2.dp, VfxPaletteTokens.InkOutline),
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = caption,
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }

                        Text(
                            text = scene.title.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                        )

                        if (scene.speakerRole.isNotBlank()) {
                            Text(
                                text = scene.speakerRole,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scene.accentColor,
                            )
                        }

                        if (scene.dialogue.isNotBlank()) {
                            Text(
                                text = scene.dialogue,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 18.sp,
                            )
                        }
                    }

                    PresentationActionBar(
                        skippable = event.skippable,
                        primaryLabel = if (state.isLastScene) event.buttonLabel else "NEXT BEAT",
                        accentColor = scene.accentColor,
                        onSkip = onSkip,
                        onContinue = onContinue,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Level4GraphicNovelSequence(
    event: PresentationEvent,
    scene: PresentationSceneBeat,
    state: LivingGraphicNovelDirectorState,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
) {
    if (scene.isCutToBlack) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(VfxPaletteTokens.InkOutline, ObsidianVoid)),
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp)
                .testTag("lgn_level4_sequence"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = scene.speakerName.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 12.sp,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = scene.dialogue,
                    fontFamily = PixelifySansFamily,
                    fontSize = 24.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                scene.captionNarration?.let { caption ->
                    Surface(
                        color = MorphinGold.copy(alpha = 0.16f),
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
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .heightIn(min = 50.dp)
                        .testTag("lgn_continue_button"),
                ) {
                    Text(
                        text = if (state.isLastScene) event.buttonLabel else "NEXT PANEL",
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("lgn_level4_sequence"),
    ) {
        // Live Full-Screen Graphic Novel Stage (Environment + Physical Machinery + Animated Characters)
        LivingGraphicNovelSceneCanvas(
            scene = scene,
            sceneElapsedMs = state.sceneElapsedMs,
            totalElapsedMs = state.totalElapsedMs,
            normalizedProgress = state.normalizedSceneProgress,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Issue Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = CommandDeck.copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, MorphinGold),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    Text(
                        text = if (scene.locationLabel.isNotBlank()) {
                            "${scene.title.uppercase()} • ${scene.locationLabel}"
                        } else {
                            scene.title.uppercase()
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = CommandDeck.copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, scene.accentColor),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "PANEL ${state.activeSceneIndex + 1} / ${state.sceneCount.coerceAtLeast(1)}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }

            // Bottom Graphic Novel Speech & Narration Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CommandDeck.copy(alpha = 0.92f)),
                border = BorderStroke(1.8.dp, scene.accentColor),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        scene.captionNarration?.let { caption ->
                            Surface(
                                color = MorphinGold.copy(alpha = 0.94f),
                                border = BorderStroke(1.2.dp, VfxPaletteTokens.InkOutline),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = caption,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (scene.speakerName.isNotBlank()) {
                                Text(
                                    text = scene.speakerName.uppercase(),
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = scene.accentColor,
                                    modifier = Modifier.align(Alignment.CenterVertically),
                                )
                            }
                            if (scene.speakerRole.isNotBlank()) {
                                Text(
                                    text = "• ${scene.speakerRole}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.align(Alignment.CenterVertically),
                                )
                            }
                            scene.badges.forEach { badge ->
                                val badgeColor = when (badge) {
                                    "TERRA VENTURE" -> CyberCyan
                                    "GRID PORTAL" -> ShadowViolet
                                    else -> MorphinGold
                                }
                                Surface(
                                    color = badgeColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, badgeColor),
                                    shape = RoundedCornerShape(4.dp),
                                ) {
                                    Text(
                                        text = badge,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        if (scene.dialogue.isNotBlank()) {
                            Surface(
                                color = ObsidianVoid.copy(alpha = 0.80f),
                                border = BorderStroke(1.2.dp, scene.accentColor.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = scene.dialogue,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    PresentationActionBar(
                        skippable = event.skippable,
                        primaryLabel = if (state.isLastScene) event.buttonLabel else "NEXT PANEL",
                        accentColor = scene.accentColor,
                        onSkip = onSkip,
                        onContinue = onContinue,
                    )
                }
            }
        }
    }
}

@Composable
private fun PresentationActionBar(
    skippable: Boolean,
    primaryLabel: String,
    accentColor: Color,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (skippable) {
            OutlinedButton(
                onClick = onSkip,
                border = BorderStroke(1.dp, BorderSteel),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("lgn_skip_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.FastForward,
                    contentDescription = "Skip presentation",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("SKIP", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = buttonInkFor(accentColor),
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("lgn_continue_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = primaryLabel,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PresentationRewardCard(item: RewardToastItem) {
    Surface(
        color = ArcadeCabinetDark.copy(alpha = 0.90f),
        border = BorderStroke(1.4.dp, item.accentColor),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .widthIn(min = 92.dp, max = 132.dp)
            .testTag("lgn_reward_card_${item.kind.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (item.kind) {
                    RewardCardVisualKind.RANGER -> {
                        val def = GameCatalog.getRanger(item.entityId)
                        if (def != null) {
                            RangerPortraitThumbnail(
                                rangerId = def.id,
                                rangerName = def.name,
                                accentColor = def.color,
                                size = 34.dp,
                                fallbackDef = def,
                            )
                        }
                    }
                    RewardCardVisualKind.ZORD -> {
                        val zord = GameCatalog.getZord(item.entityId)
                        if (zord != null) {
                            ZordPixelPortraitThumbnail(
                                zordId = zord.id,
                                zordName = zord.name,
                                primaryColor = zord.color,
                                accentColor = zord.color,
                                size = 34.dp,
                            )
                        }
                    }
                    RewardCardVisualKind.WEAPON -> {
                        if (item.entityId.isNotBlank()) {
                            Hd2dSignatureWeaponSprite(
                                rangerId = item.entityId,
                                size = 34.dp,
                                showArcadeFrame = false,
                                accentOverride = item.accentColor,
                                animateGlow = false,
                            )
                        }
                    }
                    else -> {
                        Surface(
                            color = item.accentColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, item.accentColor),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.size(32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = item.materialCode.ifBlank { item.label.take(2) }.uppercase(),
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = item.accentColor,
                                )
                            }
                        }
                    }
                }
            }
            if (item.quantityText.isNotBlank()) {
                Text(
                    text = item.quantityText,
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = item.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = item.label.uppercase(),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun buttonInkFor(accent: Color): Color =
    if (accent == CyberCyan || accent == MorphinGold) ObsidianVoid else TextPrimary
