package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BattlePassCatalog
import com.example.model.SeasonalMilestoneMarker
import com.example.model.SeasonalPassProgressSnapshot
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CommandYellowDim
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicAlloy
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Centerpiece visual progression bar for the Seasonal Event Pass (Morphin Wave).
 * Highlights the player's current level, exact remaining XP needed for the next tier,
 * a live Canvas season energy conduit with positioned milestone beacons, and tappable
 * milestone reward cards.
 */
@Composable
fun SeasonalEventPassProgressionBar(
    snapshot: SeasonalPassProgressSnapshot,
    onClaimRank: (Int) -> Unit,
    onJumpToRank: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedSeasonFraction by animateFloatAsState(
        targetValue = snapshot.seasonProgressFraction,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "seasonProgressAnim",
    )
    val animatedTierFraction by animateFloatAsState(
        targetValue = snapshot.tierProgressFraction,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "tierProgressAnim",
    )
    val pulseTransition = rememberInfiniteTransition(label = "passBeaconPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beaconAlpha",
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MetallicGunmetal),
        border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("seasonal_pass_progression_bar"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SteelElevated.copy(alpha = 0.9f),
                            MetallicGunmetal,
                            ObsidianVoid.copy(alpha = 0.94f),
                        ),
                    ),
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Row: Current Level Emblem + Next Tier Summary + Remaining XP Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CurrentLevelEmblem(
                    currentLevel = snapshot.currentLevel,
                    isPrestige = snapshot.isPrestigeActive,
                    prestigeRanks = snapshot.prestigeRanks,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "SEASONAL EVENT PASS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = MetallicSilver,
                        )
                        if (snapshot.claimableCount > 0) {
                            Surface(
                                color = MorphinGold,
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = "${snapshot.claimableCount} READY",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }

                    val nextTierTitle = snapshot.nextTierReward?.title
                        ?: "+${BattlePassCatalog.PRESTIGE_CREDS_PER_RANK} Grid Creds (Prestige)"
                    Text(
                        text = if (snapshot.isPrestigeActive) {
                            "NEXT: Prestige Lv.${snapshot.nextTierLevel} — $nextTierTitle"
                        } else {
                            "NEXT: Tier ${snapshot.nextTierLevel} — $nextTierTitle"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = CommandYellowDim,
                            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("seasonal_pass_remaining_xp_badge"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Remaining XP needed",
                                    tint = MorphinGold,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${snapshot.remainingXpForNextTier} XP TO TIER ${snapshot.nextTierLevel}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                            }
                        }
                        Text(
                            text = "${snapshot.xpIntoCurrentTier}/${snapshot.tierXpSpan} XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MetallicSilver,
                        )
                    }
                }
            }

            // Immediate Next-Tier Segmented XP Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CURRENT TIER PROGRESS (LV.${snapshot.currentLevel} → LV.${snapshot.nextTierLevel})",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RangerYellow,
                    )
                    Text(
                        text = "${(snapshot.tierProgressFraction * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                }
                SegmentedTierProgressCanvas(
                    progress = animatedTierFraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .testTag("seasonal_pass_next_tier_bar"),
                )
            }

            // Full-Season Milestone Conduit Canvas (Tier 0 .. Tier 15 with Highlighted Milestone Beacons)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = "Milestone Rewards",
                            tint = MorphinGold,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "SEASON MILESTONE TRACK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = TextPrimary,
                        )
                    }
                    Text(
                        text = "${snapshot.currentXp} / ${BattlePassCatalog.MAX_BASE_XP} TOTAL XP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MetallicSilver,
                    )
                }

                SeasonMilestoneTrackCanvas(
                    seasonFraction = animatedSeasonFraction,
                    markers = snapshot.milestoneMarkers,
                    pulseAlpha = pulseAlpha,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("seasonal_pass_milestone_canvas"),
                )

                // Scale ticks beneath canvas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "LV.0",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MetallicChrome,
                    )
                    snapshot.nextMajorMilestone?.let { nextMilestone ->
                        Text(
                            text = "NEXT MILESTONE: T${nextMilestone.rankDef.rank} ${nextMilestone.shortLabel} (${nextMilestone.remainingXp} XP left)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RangerYellow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } ?: Text(
                        text = "ALL MAJOR MILESTONES UNLOCKED",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DragonEmerald,
                    )
                    Text(
                        text = "LV.${BattlePassCatalog.MAX_BASE_RANK}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MorphinGold,
                    )
                }
            }

            // Highlighted Milestone Reward Chips (Tap claimable to claim, or any milestone to jump to its tier)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(snapshot.milestoneMarkers, key = { it.rankDef.rank }) { marker ->
                    HighlightedMilestoneChip(
                        marker = marker,
                        onClick = {
                            if (marker.isClaimable) {
                                onClaimRank(marker.rankDef.rank)
                            } else {
                                onJumpToRank(marker.rankDef.rank)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentLevelEmblem(
    currentLevel: Int,
    isPrestige: Boolean,
    prestigeRanks: Int,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(2.dp, if (isPrestige) DragonEmerald else MorphinGold),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .size(width = 62.dp, height = 64.dp)
            .testTag("seasonal_pass_current_level_badge"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (isPrestige) DragonEmerald.copy(alpha = 0.28f) else MorphinGold.copy(alpha = 0.24f),
                            ObsidianVoid,
                        ),
                    ),
                )
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (isPrestige) "PRESTIGE" else "LEVEL",
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                color = if (isPrestige) DragonEmerald else RangerYellow,
            )
            Text(
                text = if (isPrestige && prestigeRanks > 0) "${BattlePassCatalog.MAX_BASE_RANK}+$prestigeRanks" else "$currentLevel",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MorphinGold,
                maxLines = 1,
            )
            Text(
                text = "/ ${BattlePassCatalog.MAX_BASE_RANK}",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MetallicSilver,
            )
        }
    }
}

@Composable
private fun SegmentedTierProgressCanvas(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier) {
        val segments = 10
        val gapPx = 3.dp.toPx()
        val totalGap = gapPx * (segments - 1)
        val segWidth = ((size.width - totalGap) / segments).coerceAtLeast(2f)
        val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        val filledFloat = clamped * segments

        for (i in 0 until segments) {
            val left = i * (segWidth + gapPx)
            drawRoundRect(
                color = ObsidianVoid,
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
                cornerRadius = radius,
            )
            drawRoundRect(
                color = MetallicChrome.copy(alpha = 0.35f),
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
                cornerRadius = radius,
                style = Stroke(width = 1.dp.toPx()),
            )
            val segFill = (filledFloat - i).coerceIn(0f, 1f)
            if (segFill > 0f) {
                val segBrush = Brush.horizontalGradient(
                    colors = listOf(RangerYellow, MorphinGold),
                    startX = left,
                    endX = left + segWidth,
                )
                drawRoundRect(
                    brush = segBrush,
                    topLeft = Offset(left, 0f),
                    size = Size(segWidth * segFill, size.height),
                    cornerRadius = radius,
                )
            }
        }
    }
}

@Composable
private fun SeasonMilestoneTrackCanvas(
    seasonFraction: Float,
    markers: List<SeasonalMilestoneMarker>,
    pulseAlpha: Float,
    modifier: Modifier = Modifier,
) {
    val clamped = seasonFraction.coerceIn(0f, 1f)
    Canvas(modifier = modifier) {
        val horizontalPad = 14.dp.toPx()
        val trackLeft = horizontalPad
        val trackRight = (size.width - horizontalPad).coerceAtLeast(trackLeft + 1f)
        val trackWidth = trackRight - trackLeft
        val centerY = size.height * 0.54f
        val barHeight = 10.dp.toPx()
        val barTop = centerY - barHeight / 2f
        val barRadius = CornerRadius(barHeight / 2f, barHeight / 2f)

        // Recessed metallic conduit background
        drawRoundRect(
            color = ObsidianVoid,
            topLeft = Offset(trackLeft, barTop),
            size = Size(trackWidth, barHeight),
            cornerRadius = barRadius,
        )
        drawRoundRect(
            color = MetallicChrome.copy(alpha = 0.55f),
            topLeft = Offset(trackLeft, barTop),
            size = Size(trackWidth, barHeight),
            cornerRadius = barRadius,
            style = Stroke(width = 1.dp.toPx()),
        )

        // Milestone interval tick notches every 10 ranks along the 200-rank conduit
        for (tier in 10 until BattlePassCatalog.MAX_BASE_RANK step 10) {
            val tickX = trackLeft + trackWidth * (tier.toFloat() / BattlePassCatalog.MAX_BASE_RANK.toFloat())
            val isReached = (tier.toFloat() / BattlePassCatalog.MAX_BASE_RANK.toFloat()) <= clamped
            drawLine(
                color = if (isReached) ObsidianVoid.copy(alpha = 0.5f) else MetallicAlloy,
                start = Offset(tickX, barTop + 2.dp.toPx()),
                end = Offset(tickX, barTop + barHeight - 2.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }

        // Glowing progress energy fill
        val fillWidth = (trackWidth * clamped).coerceAtLeast(0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(RangerCrimson, MorphinGold, DragonEmerald),
                    startX = trackLeft,
                    endX = trackRight,
                ),
                topLeft = Offset(trackLeft, barTop),
                size = Size(fillWidth, barHeight),
                cornerRadius = barRadius,
            )
        }

        // Active player position pointer glow
        val headX = trackLeft + fillWidth
        drawCircle(
            color = MorphinGold.copy(alpha = 0.28f * pulseAlpha),
            radius = 12.dp.toPx(),
            center = Offset(headX, centerY),
        )
        drawCircle(
            color = Color.White,
            radius = 4.dp.toPx(),
            center = Offset(headX, centerY),
        )

        // Milestone diamond beacons positioned proportionally on the track
        markers.forEach { marker ->
            val mx = trackLeft + trackWidth * marker.positionFraction
            val diamondRadius = if (marker.isClaimable || marker.isNextMilestone) 9.5.dp.toPx() else 7.5.dp.toPx()

            if (marker.isClaimable) {
                drawCircle(
                    color = MorphinGold.copy(alpha = 0.35f * pulseAlpha),
                    radius = 15.dp.toPx(),
                    center = Offset(mx, centerY),
                )
            } else if (marker.isNextMilestone) {
                drawCircle(
                    color = RangerYellow.copy(alpha = 0.22f * pulseAlpha),
                    radius = 13.dp.toPx(),
                    center = Offset(mx, centerY),
                )
            }

            val fillColor = when {
                marker.isClaimed -> SuccessGreen
                marker.isClaimable -> MorphinGold
                marker.isNextMilestone -> CommandYellowDim
                else -> MetallicGunmetal
            }
            val borderColor = when {
                marker.isClaimed -> SuccessGreen
                marker.isClaimable -> Color.White
                marker.isNextMilestone -> RangerYellow
                else -> MetallicChrome
            }

            val diamondPath = Path().apply {
                moveTo(mx, centerY - diamondRadius)
                lineTo(mx + diamondRadius, centerY)
                lineTo(mx, centerY + diamondRadius)
                lineTo(mx - diamondRadius, centerY)
                close()
            }
            drawPath(path = diamondPath, color = fillColor)
            drawPath(
                path = diamondPath,
                color = borderColor,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )

            // Inner spark dot for unlocked/next milestones
            if (marker.isClaimed || marker.isClaimable || marker.isNextMilestone) {
                drawCircle(
                    color = if (marker.isClaimable) ObsidianVoid else Color.White,
                    radius = 2.2.dp.toPx(),
                    center = Offset(mx, centerY),
                )
            }
        }
    }
}

@Composable
private fun HighlightedMilestoneChip(
    marker: SeasonalMilestoneMarker,
    onClick: () -> Unit,
) {
    val accent = categoryAccent(marker.rankDef.category)
    val borderColor = when {
        marker.isClaimed -> SuccessGreen.copy(alpha = 0.75f)
        marker.isClaimable -> MorphinGold
        marker.isNextMilestone -> RangerYellow
        else -> BorderSteel
    }
    val bgColor = when {
        marker.isClaimed -> SuccessGreen.copy(alpha = 0.14f)
        marker.isClaimable -> CommandYellowDim
        marker.isNextMilestone -> SteelElevated
        else -> ObsidianVoid.copy(alpha = 0.88f)
    }

    Surface(
        onClick = onClick,
        color = bgColor,
        border = BorderStroke(
            width = if (marker.isClaimable || marker.isNextMilestone) 1.5.dp else 1.dp,
            color = borderColor,
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .heightIn(min = 52.dp)
            .width(134.dp)
            .testTag("seasonal_pass_milestone_chip_${marker.rankDef.rank}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            marker.isClaimed -> SuccessGreen.copy(alpha = 0.25f)
                            marker.isClaimable -> MorphinGold
                            else -> accent.copy(alpha = 0.18f)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    marker.isClaimed -> Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Tier ${marker.rankDef.rank} claimed",
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp),
                    )
                    marker.isClaimable -> Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Claim Tier ${marker.rankDef.rank}",
                        tint = ObsidianVoid,
                        modifier = Modifier.size(16.dp),
                    )
                    marker.isNextMilestone -> Icon(
                        imageVector = categoryIcon(marker.rankDef.category),
                        contentDescription = marker.shortLabel,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    else -> Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked Tier ${marker.rankDef.rank}",
                        tint = MetallicSilver,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = "T${marker.rankDef.rank} • ${marker.shortLabel}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (marker.isClaimable) MorphinGold else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when {
                        marker.isClaimed -> "CLAIMED"
                        marker.isClaimable -> "TAP TO CLAIM"
                        marker.isNextMilestone -> "${marker.remainingXp} XP LEFT"
                        else -> "${marker.rankDef.requiredXp} XP"
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        marker.isClaimed -> SuccessGreen
                        marker.isClaimable -> RangerYellow
                        marker.isNextMilestone -> MorphinGold
                        else -> MetallicSilver
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Compact Seasonal Event Pass visual progression card surfaced on the Command Center Home screen.
 */
@Composable
fun CompactSeasonalPassProgressBanner(
    snapshot: SeasonalPassProgressSnapshot,
    totalClaimableCount: Int,
    onOpenPass: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedSeasonFraction by animateFloatAsState(
        targetValue = snapshot.seasonProgressFraction,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "compactSeasonProgressAnim",
    )
    val pulseTransition = rememberInfiniteTransition(label = "compactPassPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "compactBeaconAlpha",
    )

    Card(
        onClick = onOpenPass,
        colors = CardDefaults.cardColors(containerColor = SteelSurface.copy(alpha = 0.9f)),
        border = BorderStroke(
            width = if (totalClaimableCount > 0) 1.5.dp else 1.dp,
            color = if (totalClaimableCount > 0) MorphinGold else BorderSteel,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("command_seasonal_pass_banner"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = MorphinGold,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = if (snapshot.isPrestigeActive && snapshot.prestigeRanks > 0) {
                                "LV.${BattlePassCatalog.MAX_BASE_RANK}+${snapshot.prestigeRanks}"
                            } else {
                                "LV.${snapshot.currentLevel}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianVoid,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "SEASONAL EVENT PASS",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = BattlePassCatalog.SEASON_TITLE,
                            fontSize = 10.sp,
                            color = MetallicSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (totalClaimableCount > 0) {
                        Surface(
                            color = DragonEmerald.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, DragonEmerald),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "$totalClaimableCount READY",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DragonEmerald,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open Seasonal Event Pass",
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            SeasonMilestoneTrackCanvas(
                seasonFraction = animatedSeasonFraction,
                markers = snapshot.milestoneMarkers,
                pulseAlpha = pulseAlpha,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val nextLabel = snapshot.nextTierReward?.let { "Tier ${it.rank}: ${it.title}" }
                    ?: "Prestige Lv.${snapshot.nextTierLevel}: +25 Grid Creds"
                Text(
                    text = "NEXT • $nextLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${snapshot.remainingXpForNextTier} XP LEFT",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = RangerYellow,
                )
            }
        }
    }
}
