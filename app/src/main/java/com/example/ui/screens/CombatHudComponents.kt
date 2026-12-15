package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.TurnQueueEntry
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.hd2d.Hd2dEnemyPixelPortrait
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dZordSprite
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TurnCountdownHeaderTimer(
    remainingMs: Long,
    totalMs: Long,
    isActive: Boolean,
    statusOverride: String? = null,
    modifier: Modifier = Modifier,
) {
    val safeTotal = totalMs.coerceAtLeast(1000L)
    val clampedRemaining = remainingMs.coerceIn(0L, safeTotal)
    val secondsLeft = ((clampedRemaining + 999L) / 1000L).toInt()
    val progress = clampedRemaining.toFloat() / safeTotal.toFloat()
    val isUrgent = isActive && secondsLeft <= 3

    val pulseTransition = rememberInfiniteTransition(label = "timerPulse")
    val urgentScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUrgent) 1.07f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "urgentScale",
    )

    val timerColor = when {
        statusOverride == "FOE" -> RangerCrimson
        statusOverride != null -> ArcadeNeonGold
        !isActive -> TextMuted
        secondsLeft <= 3 -> RangerCrimson
        secondsLeft <= 6 -> ArcadeNeonGold
        else -> DragonEmerald
    }

    Surface(
        color = SteelSurface,
        border = BorderStroke(if (isUrgent) 2.dp else 1.5.dp, timerColor),
        shape = ArcadePixelShapeSmall,
        modifier = modifier
            .graphicsLayer {
                scaleX = urgentScale
                scaleY = urgentScale
            }
            .testTag("combat_turn_countdown_timer"),
    ) {
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .widthIn(min = 68.dp, max = 104.dp)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = "Turn timer",
                    tint = timerColor,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = statusOverride ?: "${secondsLeft.toString().padStart(2, '0')}s",
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUrgent) DangerRed else TextPrimary,
                    maxLines = 1,
                )
            }
            ArcadeSegmentedBar(
                progress = if (statusOverride != null) 1f else progress,
                fillColor = timerColor,
                segments = 6,
                height = 5.dp,
            )
        }
    }
}

private data class KeyedTurnQueueNode(
    val stableKey: String,
    val entry: TurnQueueEntry,
)

/**
 * Compact 1990s Arcade single-line Turn Order Timeline.
 * Small pixel portraits slide smoothly right-to-left along the horizontal track toward the
 * left-most NOW slot, with an explicit NEXT indicator right beside it and minimal vertical
 * height so stage popups beneath it remain completely unobstructed.
 */
@Composable
fun TurnIndicatorSystem(
    turnNumber: Int,
    isPlayerTurn: Boolean,
    inZordPhase: Boolean,
    phaseLabel: String,
    phaseColor: Color,
    turnQueue: List<TurnQueueEntry>,
    modifier: Modifier = Modifier,
) {
    val animatedPhaseColor by animateColorAsState(
        targetValue = phaseColor,
        animationSpec = tween(220),
        label = "turnPhaseColor",
    )

    val pulseTransition = rememberInfiniteTransition(label = "turnSpotlightPulse")
    val borderGlow by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(680),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "turnBorderGlow",
    )
    val railFlowPhase by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "railFlowPhase",
    )

    // Assign stable per-unit identity keys (with side + per-side duplicate counter) so LazyRow
    // items smoothly animate placement right-to-left when turns advance.
    val keyedQueue = remember(turnQueue) {
        val seenCounts = HashMap<String, Int>(turnQueue.size)
        turnQueue.map { entry ->
            val baseKey = "${if (entry.isAlly) "ally" else "enemy"}_${entry.unitId}"
            val occ = seenCounts.getOrDefault(baseKey, 0)
            seenCounts[baseKey] = occ + 1
            KeyedTurnQueueNode(stableKey = "${baseKey}_$occ", entry = entry)
        }
    }

    val listState = rememberLazyListState()
    val leadKey = keyedQueue.firstOrNull()?.stableKey
    val density = LocalDensity.current
    val impulseStartPx = remember(density) { with(density) { 14.dp.toPx() } }
    val slideImpulse = remember { Animatable(0f) }

    LaunchedEffect(leadKey, turnNumber) {
        if (keyedQueue.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
        if (leadKey != null) {
            slideImpulse.snapTo(impulseStartPx)
            slideImpulse.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            )
        }
    }

    val compactPhaseTag = when {
        inZordPhase && isPlayerTurn -> "ZORD"
        isPlayerTurn -> "YOU"
        else -> "FOE"
    }

    val isEnlargedFont = density.fontScale > 1.05f

    Surface(
        color = SteelSurface,
        border = BorderStroke(1.5.dp, animatedPhaseColor.copy(alpha = borderGlow)),
        shape = ArcadePixelShapeSmall,
        modifier = modifier
            .fillMaxWidth()
            .testTag("turn_indicator_system"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            animatedPhaseColor.copy(alpha = 0.18f),
                            ObsidianVoid.copy(alpha = 0.35f),
                        ),
                    ),
                )
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Compact left-hand Phase + Round Pill (preserves 22.dp compact HUD at normal scale; grows vertically if fontScale > 1.05f)
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, animatedPhaseColor.copy(alpha = 0.78f)),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .then(if (isEnlargedFont) Modifier.heightIn(min = 24.dp) else Modifier.height(22.dp))
                    .semantics {
                        contentDescription = "$phaseLabel round $turnNumber"
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = if (isEnlargedFont) 3.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = if (isPlayerTurn) Icons.Filled.Bolt else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = animatedPhaseColor,
                        modifier = Modifier.size(10.dp),
                    )
                    Text(
                        text = compactPhaseTag,
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = animatedPhaseColor,
                        maxLines = 1,
                    )
                    Text(
                        text = "R${turnNumber.toString().padStart(2, '0')}",
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                        maxLines = 1,
                    )
                }
            }

            // Horizontal Turn-Order Line with Small Icons Sliding Right -> Left
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(if (isEnlargedFont) Modifier.heightIn(min = 30.dp) else Modifier.height(28.dp))
                    .clip(ArcadePixelShapeSmall),
                contentAlignment = Alignment.CenterStart,
            ) {
                // Continuous glowing timeline rail & subtle right-to-left pulse ticks behind the icons
                Canvas(
                    modifier = Modifier
                        .matchParentSize(),
                ) {
                    val midY = size.height * 0.44f
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                animatedPhaseColor.copy(alpha = 0.90f),
                                CyberCyan.copy(alpha = 0.55f),
                                TextMuted.copy(alpha = 0.22f),
                            ),
                        ),
                        start = Offset(6f, midY),
                        end = Offset(size.width - 4f, midY),
                        strokeWidth = 2.dp.toPx(),
                    )

                    // Subtle moving pixel flow pips sliding right -> left along the line
                    val spacing = 22.dp.toPx()
                    val offsetPx = railFlowPhase * spacing
                    var x = offsetPx + 14.dp.toPx()
                    while (x < size.width - 8.dp.toPx()) {
                        drawRect(
                            color = CyberCyan.copy(alpha = 0.42f),
                            topLeft = Offset(x, midY - 1.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(3.dp.toPx(), 2.dp.toPx()),
                        )
                        x += spacing
                    }
                }

                if (keyedQueue.isEmpty()) {
                    Text(
                        text = if (inZordPhase) "MEGAZORD STANDBY" else "TURN RAIL STANDBY",
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                } else {
                    LazyRow(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationX = slideImpulse.value
                            }
                            .testTag("turn_queue_rail"),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        contentPadding = PaddingValues(start = 2.dp, end = 6.dp),
                    ) {
                        itemsIndexed(
                            items = keyedQueue,
                            key = { _, item -> item.stableKey },
                        ) { index, keyed ->
                            val entry = keyed.entry
                            val isNow = index == 0
                            val isNext = index == 1
                            val slotColor = when {
                                isNow && entry.isAlly -> ArcadeNeonGold
                                isNow && !entry.isAlly -> RangerCrimson
                                isNext -> CyberCyan
                                entry.isAlly -> DragonEmerald.copy(alpha = 0.70f)
                                else -> RangerCrimson.copy(alpha = 0.70f)
                            }
                            val iconSize = when {
                                isNow -> 21.dp
                                isNext -> 18.dp
                                else -> 16.dp
                            }
                            val frameBorderWidth = if (isNow) 1.5.dp else 1.dp
                            val nodeTag = when {
                                isNow -> "turn_slot_now"
                                isNext -> "turn_slot_next"
                                else -> "turn_slot_queued_$index"
                            }
                            val nodeDescription = when {
                                isNow -> "${entry.name} acting now"
                                isNext -> "${entry.name} next turn"
                                else -> "${entry.name} queued"
                            }

                            Row(
                                modifier = Modifier
                                    .animateItem(
                                        fadeInSpec = tween(durationMillis = 180),
                                        placementSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                                        fadeOutSpec = tween(durationMillis = 150),
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .semantics { contentDescription = nodeDescription }
                                        .testTag(nodeTag),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isNow) SteelElevated else ObsidianVoid,
                                                shape = ArcadePixelShapeSmall,
                                            )
                                            .border(
                                                width = frameBorderWidth,
                                                color = slotColor,
                                                shape = ArcadePixelShapeSmall,
                                            )
                                            .padding(1.5.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        TurnQueueAvatarDot(entry = entry, iconSize = iconSize)
                                    }

                                    if (isNow || isNext) {
                                        val pillBg = when {
                                            isNow && entry.isAlly -> ArcadeNeonGold
                                            isNow -> RangerCrimson
                                            else -> CyberCyan
                                        }
                                        val pillFg = if (isNow && !entry.isAlly) Color.White else ObsidianVoid
                                        Text(
                                            text = if (isNow) "NOW" else "NEXT",
                                            fontFamily = PixelifySansFamily,
                                            fontSize = 6.5.sp,
                                            lineHeight = 7.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = pillFg,
                                            maxLines = 1,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .offset(y = 2.dp)
                                                .background(pillBg, ArcadePixelShapeSmall)
                                                .padding(horizontal = 3.dp, vertical = 0.dp),
                                        )
                                    }
                                }

                                if (index < keyedQueue.lastIndex) {
                                    Text(
                                        text = "«",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNow) slotColor.copy(alpha = 0.90f) else TextMuted.copy(alpha = 0.65f),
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

@Composable
private fun TurnQueueAvatarDot(
    entry: TurnQueueEntry,
    iconSize: Dp = 18.dp,
) {
    when {
        entry.isAlly && !entry.isZord -> {
            Hd2dRangerHelmetArtwork(
                rangerId = entry.unitId,
                rangerName = entry.name,
                locked = false,
                animated = false,
                compact = true,
                suitFormId = entry.suitFormId,
                modifier = Modifier
                    .size(iconSize)
                    .clip(ArcadePixelShapeSmall),
            )
        }
        entry.isAlly && entry.isZord -> {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .background(ArcadePixelOutline, ArcadePixelShapeSmall),
            ) {
                Hd2dZordSprite(
                    zordId = entry.unitId,
                    zordName = entry.name,
                    primaryColor = entry.accentColor,
                    accentColor = ArcadeNeonGold,
                    formId = entry.zordFormId,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
        else -> {
            Hd2dEnemyPixelPortrait(
                enemyKey = entry.unitId,
                enemyName = entry.name,
                accentColor = entry.accentColor,
                discovered = true,
                size = iconSize,
            )
        }
    }
}
