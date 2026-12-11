package com.example.ui.components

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
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.presentation.LivingGraphicNovelSceneCanvas
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class LivingGraphicNovelTier {
    LEVEL_1_BANNER,
    LEVEL_2_SPOTLIGHT,
    LEVEL_3_REVEAL,
    LEVEL_4_CONFRONTATION,
}

data class LivingGraphicNovelPresentation(
    val id: String,
    val tier: LivingGraphicNovelTier,
    val kicker: String,
    val title: String,
    val body: String,
    val accentColor: Color = MorphinGold,
    val buttonLabel: String = "CONTINUE",
)

class LivingGraphicNovelSessionTracker {
    private val shownIds = mutableSetOf<String>()

    fun acquireIfEligible(presentation: LivingGraphicNovelPresentation?): LivingGraphicNovelPresentation? {
        if (presentation == null) return null
        if (!shownIds.add(presentation.id)) return null
        return presentation
    }
}

/**
 * Reusable 4-Level Machine Moon Base / Dungeon Living Graphic Novel overlay backed by the shared
 * [LivingGraphicNovelSceneCanvas] compositor (authentic floor environments, presentation-only
 * animated physical machinery, and registered boss/enemy animation packages).
 *
 * Level 1 ([LivingGraphicNovelTier.LEVEL_1_BANNER]) stays strictly non-blocking so dungeon
 * navigation and exploration controls remain unobstructed.
 */
@Composable
fun LivingGraphicNovelOverlay(
    presentation: LivingGraphicNovelPresentation?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    floorIndex: Int = 1,
) {
    val isBlocking = presentation != null && presentation.tier != LivingGraphicNovelTier.LEVEL_1_BANNER
    BackHandler(enabled = isBlocking) {
        onDismiss()
    }

    AnimatedVisibility(
        visible = presentation != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        val active = presentation ?: return@AnimatedVisibility
        val isNonBlockingBanner = active.tier == LivingGraphicNovelTier.LEVEL_1_BANNER

        if (isNonBlockingBanner) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = CommandDeck.copy(alpha = 0.96f),
                    border = BorderStroke(2.dp, active.accentColor),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .clickable(onClick = onDismiss)
                        .testTag("living_graphic_novel_overlay"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = active.kicker.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = active.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = active.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                        )
                        Text(
                            text = active.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = active.accentColor,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("living_graphic_novel_continue_button"),
                            ) {
                                Text(
                                    text = active.buttonLabel,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active.accentColor == CyberCyan || active.accentColor == MorphinGold) ObsidianVoid else TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
            return@AnimatedVisibility
        }

        // Levels 2–4: Live Shared Living Graphic Novel Compositor with presentation-only MMB physical machinery
        val unifiedEvent = remember(active.id, floorIndex) {
            PresentationEventAdapters.fromMachineMoonBasePresentation(
                legacy = active,
                floorIndex = floorIndex,
            )
        }
        val scenes = unifiedEvent.effectiveScenes
        var sceneIndex by remember(active.id) { mutableIntStateOf(0) }
        var sceneElapsedMs by remember(active.id) { mutableLongStateOf(0L) }
        var totalElapsedMs by remember(active.id) { mutableLongStateOf(0L) }

        // Strict 1.0x real-time timeline ticker (decoupled from combat speed)
        LaunchedEffect(active.id, sceneIndex) {
            var lastNs = System.nanoTime()
            while (true) {
                delay(33L)
                val nowNs = System.nanoTime()
                val delta = ((nowNs - lastNs) / 1_000_000L).coerceIn(1L, 50L)
                lastNs = nowNs
                sceneElapsedMs += delta
                totalElapsedMs += delta
                val curScene = scenes.getOrNull(sceneIndex)
                if (curScene != null && curScene.autoAdvance && sceneElapsedMs >= curScene.durationMs && sceneIndex < scenes.lastIndex) {
                    sceneIndex += 1
                    sceneElapsedMs = 0L
                }
            }
        }

        val safeIndex = sceneIndex.coerceIn(0, (scenes.size - 1).coerceAtLeast(0))
        val activeScene = scenes[safeIndex]
        val isLast = safeIndex >= scenes.lastIndex
        val normProgress = (sceneElapsedMs.toFloat() / activeScene.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
        val stageHeight = when (active.tier) {
            LivingGraphicNovelTier.LEVEL_4_CONFRONTATION -> 236.dp
            LivingGraphicNovelTier.LEVEL_3_REVEAL -> 204.dp
            else -> 168.dp
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid.copy(alpha = 0.78f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
                .testTag("living_graphic_novel_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClick = onDismiss),
            )
            Surface(
                color = CommandDeck,
                border = BorderStroke(2.dp, active.accentColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(stageHeight),
                    ) {
                        LivingGraphicNovelSceneCanvas(
                            scene = activeScene,
                            sceneElapsedMs = sceneElapsedMs,
                            totalElapsedMs = totalElapsedMs,
                            normalizedProgress = normProgress,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = CommandDeck.copy(alpha = 0.88f),
                            border = BorderStroke(1.2.dp, active.accentColor),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                        ) {
                            Text(
                                text = active.kicker.uppercase(),
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = active.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = active.title,
                            fontFamily = PixelifySansFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                        )
                        Text(
                            text = active.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            lineHeight = 18.sp,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!isLast) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    border = BorderStroke(1.dp, BorderSteel),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FastForward,
                                        contentDescription = "Skip sequence",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SKIP", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                            Button(
                                onClick = {
                                    if (isLast) {
                                        onDismiss()
                                    } else {
                                        sceneIndex = safeIndex + 1
                                        sceneElapsedMs = 0L
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = active.accentColor,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("living_graphic_novel_continue_button"),
                            ) {
                                Text(
                                    text = if (isLast) active.buttonLabel else "NEXT",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active.accentColor == CyberCyan || active.accentColor == MorphinGold) ObsidianVoid else TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
