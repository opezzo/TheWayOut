package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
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
                .width(68.dp)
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

/**
 * 1990s Arcade Turn Banner + Pixel Portrait Turn-Order Queue.
 * Clearly displays YOUR TURN / ENEMY TURN / MEGAZORD CLASH with crisp HD pixel portraits
 * for Rangers, Zords, and Enemies.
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
    val activeEntry = turnQueue.firstOrNull { it.isActingNow } ?: turnQueue.firstOrNull()
    val animatedPhaseColor by animateColorAsState(
        targetValue = phaseColor,
        animationSpec = tween(220),
        label = "turnPhaseColor",
    )

    val pulseTransition = rememberInfiniteTransition(label = "turnSpotlightPulse")
    val borderGlow by pulseTransition.animateFloat(
        initialValue = 0.68f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "turnBorderGlow",
    )

    Surface(
        color = SteelSurface,
        border = BorderStroke(2.dp, animatedPhaseColor.copy(alpha = borderGlow)),
        shape = ArcadePixelShapeSmall,
        modifier = modifier
            .fillMaxWidth()
            .testTag("turn_indicator_system"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            animatedPhaseColor.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                    ),
                )
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Surface(
                    color = animatedPhaseColor,
                    shape = ArcadePixelShapeSmall,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = if (isPlayerTurn) Icons.Filled.Bolt else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (isPlayerTurn) ObsidianVoid else Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = phaseLabel,
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPlayerTurn) ObsidianVoid else Color.White,
                            maxLines = 1,
                        )
                    }
                }

                Text(
                    text = activeEntry?.let { entry ->
                        if (isPlayerTurn) "${entry.name} READY" else "${entry.name} ATTACKING!"
                    } ?: if (inZordPhase) "MEGAZORD ENGAGED" else "STANDBY",
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, ArcadeNeonGold.copy(alpha = 0.7f)),
                    shape = ArcadePixelShapeSmall,
                ) {
                    Text(
                        text = "R${turnNumber.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ArcadeNeonGold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                itemsIndexed(turnQueue, key = { index, item -> "${item.unitId}_$index" }) { index, entry ->
                    val chipBorder = when {
                        entry.isActingNow && entry.isAlly -> ArcadeNeonGold
                        entry.isActingNow && !entry.isAlly -> RangerCrimson
                        entry.isAlly -> DragonEmerald.copy(alpha = 0.60f)
                        else -> RangerCrimson.copy(alpha = 0.60f)
                    }
                    Surface(
                        color = if (entry.isActingNow) SteelElevated else CommandDeck,
                        border = BorderStroke(if (entry.isActingNow) 1.8.dp else 1.dp, chipBorder),
                        shape = ArcadePixelShapeSmall,
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 3.dp, end = 7.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            TurnQueueAvatarDot(entry = entry)
                            Text(
                                text = entry.name.substringBefore(" ").uppercase(),
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                color = if (entry.isActingNow) {
                                    if (entry.isAlly) ArcadeNeonGold else Color(0xFFFF8A80)
                                } else {
                                    TextSecondary
                                },
                                fontWeight = if (entry.isActingNow) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                            )
                            if (entry.isActingNow) {
                                Surface(
                                    color = if (entry.isAlly) ArcadeNeonGold else RangerCrimson,
                                    shape = ArcadePixelShapeSmall,
                                ) {
                                    Text(
                                        text = "NOW",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.isAlly) ObsidianVoid else Color.White,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (index < turnQueue.lastIndex) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TextMuted.copy(alpha = 0.65f),
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TurnQueueAvatarDot(entry: TurnQueueEntry) {
    val size = if (entry.isActingNow) 24.dp else 20.dp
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
                    .size(size)
                    .clip(ArcadePixelShapeSmall),
            )
        }
        entry.isAlly && entry.isZord -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .background(ArcadePixelOutline, ArcadePixelShapeSmall),
            ) {
                Hd2dZordSprite(
                    zordId = entry.unitId,
                    zordName = entry.name,
                    primaryColor = entry.accentColor,
                    accentColor = ArcadeNeonGold,
                    modifier = Modifier.size(size),
                )
            }
        }
        else -> {
            Hd2dEnemyPixelPortrait(
                enemyKey = entry.unitId,
                enemyName = entry.name,
                accentColor = entry.accentColor,
                discovered = true,
                size = size,
            )
        }
    }
}
