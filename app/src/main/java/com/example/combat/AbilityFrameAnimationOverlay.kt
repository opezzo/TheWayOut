package com.example.combat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbilityEffectType
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class FrameAnimationPattern {
    STRIKE_FRAMES,
    SLASH_FRAMES,
    BURST_FRAMES,
    COMBO_FRAMES,
}

data class AbilityFrameSpec(
    val resourceName: String,
    val pattern: FrameAnimationPattern,
    val totalFrames: Int,
    val frameDurationMs: Long,
    val sequenceTag: String,
)

/**
 * Resolves a discrete sprite-sheet / frame-sequence placeholder spec from
 * [com.example.model.Ability.animationResourceName].
 */
fun resolveAbilityFrameSpec(animationResourceName: String): AbilityFrameSpec {
    val normalized = animationResourceName.trim().lowercase()
    return when {
        normalized.contains("physical_strike") -> AbilityFrameSpec(
            resourceName = animationResourceName,
            pattern = FrameAnimationPattern.STRIKE_FRAMES,
            totalFrames = 6,
            frameDurationMs = 95L,
            sequenceTag = "6-FRAME STRIKE",
        )
        normalized.contains("melee_slash") -> AbilityFrameSpec(
            resourceName = animationResourceName,
            pattern = FrameAnimationPattern.SLASH_FRAMES,
            totalFrames = 8,
            frameDurationMs = 78L,
            sequenceTag = "8-FRAME SLASH",
        )
        normalized.contains("special_burst") -> AbilityFrameSpec(
            resourceName = animationResourceName,
            pattern = FrameAnimationPattern.BURST_FRAMES,
            totalFrames = 10,
            frameDurationMs = 92L,
            sequenceTag = "10-FRAME BURST",
        )
        else -> AbilityFrameSpec(
            resourceName = animationResourceName,
            pattern = FrameAnimationPattern.COMBO_FRAMES,
            totalFrames = 12,
            frameDurationMs = 98L,
            sequenceTag = "12-FRAME COMBO",
        )
    }
}

/**
 * Frame-based ability animation placeholder that plays discrete keyframe steps
 * keyed off [com.example.model.Ability.animationResourceName] whenever a Ranger performs an ability.
 */
@Composable
fun AbilityFrameAnimationPlaceholder(
    triggerKey: Long,
    animationResourceName: String,
    abilityName: String,
    effectType: AbilityEffectType?,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    isHitStopped: Boolean = false,
    onAnimationComplete: (() -> Unit)? = null,
) {
    val spec = remember(animationResourceName) { resolveAbilityFrameSpec(animationResourceName) }
    var currentFrame by remember(triggerKey, animationResourceName) { mutableIntStateOf(0) }
    val latestHitStopped by rememberUpdatedState(isHitStopped)

    LaunchedEffect(triggerKey, animationResourceName) {
        for (frame in 0 until spec.totalFrames) {
            currentFrame = frame
            delay(spec.frameDurationMs)
            while (latestHitStopped) {
                delay(16L)
            }
        }
        onAnimationComplete?.invoke()
    }

    val frameProgress = (currentFrame + 1f) / spec.totalFrames.toFloat()

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ability_frame_animation_overlay"),
    ) {
        // Keyframed Canvas visual placeholder synced to discrete animation frames
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (spec.pattern) {
                FrameAnimationPattern.STRIKE_FRAMES ->
                    drawStrikeKeyframe(currentFrame, frameProgress, primaryColor, secondaryColor)
                FrameAnimationPattern.SLASH_FRAMES ->
                    drawSlashKeyframe(currentFrame, frameProgress, primaryColor, secondaryColor)
                FrameAnimationPattern.BURST_FRAMES ->
                    drawBurstKeyframe(currentFrame, frameProgress, primaryColor, secondaryColor)
                FrameAnimationPattern.COMBO_FRAMES ->
                    drawComboKeyframe(currentFrame, frameProgress, primaryColor, secondaryColor)
            }
        }

        // Clean 90s Tokusatsu Ability Cut-In Pill anchored at top-center sky margin
        Surface(
            color = ObsidianVoid.copy(alpha = 0.88f),
            border = BorderStroke(1.5.dp, if (isHitStopped) MorphinGold else primaryColor.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 10.dp, vertical = 3.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RetroAbilityIcon(
                    abilityName = abilityName,
                    size = 18.dp,
                )
                Text(
                    text = abilityName.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (effectType != null) {
                    Surface(
                        color = primaryColor.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = effectType.label.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStrikeKeyframe(
    frame: Int,
    p: Float,
    primary: Color,
    secondary: Color,
) {
    val cx = size.width * 0.72f
    val cy = size.height * 0.60f
    val radius = 28f + frame * 16f
    drawCircle(
        color = primary.copy(alpha = (1f - p * 0.65f).coerceIn(0.15f, 0.9f)),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = 7f),
    )
    val streakOffset = (frame % 3) * 18f
    drawLine(
        color = MorphinGold,
        start = Offset(cx - 75f + streakOffset, cy - 34f),
        end = Offset(cx + 42f, cy + 16f),
        strokeWidth = 9f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = secondary,
        start = Offset(cx - 60f, cy + 22f - streakOffset),
        end = Offset(cx + 48f, cy - 12f),
        strokeWidth = 6f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawSlashKeyframe(
    frame: Int,
    p: Float,
    primary: Color,
    secondary: Color,
) {
    val cx = size.width * 0.72f
    val cy = size.height * 0.58f
    val slashSpan = 48f + (frame * 12f)
    if (frame % 2 == 0) {
        drawLine(
            color = primary,
            start = Offset(cx - slashSpan, cy - slashSpan * 0.75f),
            end = Offset(cx + slashSpan, cy + slashSpan * 0.75f),
            strokeWidth = 12f,
            cap = StrokeCap.Round,
        )
    } else {
        drawLine(
            color = MorphinGold,
            start = Offset(cx + slashSpan, cy - slashSpan * 0.75f),
            end = Offset(cx - slashSpan, cy + slashSpan * 0.75f),
            strokeWidth = 12f,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(
        color = secondary.copy(alpha = (1f - p * 0.55f).coerceIn(0.2f, 0.85f)),
        radius = 36f + frame * 11f,
        center = Offset(cx, cy),
        style = Stroke(width = 5f),
    )
}

private fun DrawScope.drawBurstKeyframe(
    frame: Int,
    p: Float,
    primary: Color,
    secondary: Color,
) {
    val cx = size.width * 0.65f
    val cy = size.height * 0.56f
    val outer = 34f + frame * 16f

    // Expanding MMPR Diamond Crest
    val diamond = Path().apply {
        moveTo(cx, cy - outer)
        lineTo(cx + outer * 0.85f, cy)
        lineTo(cx, cy + outer)
        lineTo(cx - outer * 0.85f, cy)
        close()
    }
    drawPath(diamond, color = MorphinGold.copy(alpha = (1f - p * 0.5f).coerceIn(0.2f, 0.9f)), style = Stroke(width = 6f))
    drawCircle(
        color = primary.copy(alpha = 0.32f),
        radius = outer * 0.7f,
        center = Offset(cx, cy),
    )
    for (ray in 0..5) {
        val angle = (ray * 60f + frame * 15f) * (PI / 180.0)
        drawLine(
            color = if (ray % 2 == 0) primary else secondary,
            start = Offset(cx + cos(angle).toFloat() * 18f, cy + sin(angle).toFloat() * 18f),
            end = Offset(cx + cos(angle).toFloat() * outer, cy + sin(angle).toFloat() * outer),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawComboKeyframe(
    frame: Int,
    p: Float,
    primary: Color,
    secondary: Color,
) {
    val cx = size.width * 0.55f
    val cy = size.height * 0.55f
    val pulseRadius = 40f + frame * 14f

    drawRect(
        color = primary.copy(alpha = 0.14f),
        topLeft = Offset.Zero,
        size = Size(size.width, size.height),
    )
    drawCircle(
        color = MorphinGold.copy(alpha = (1f - p * 0.4f).coerceIn(0.25f, 0.95f)),
        radius = pulseRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 8f),
    )
    drawCircle(
        color = secondary.copy(alpha = 0.8f),
        radius = pulseRadius * 0.62f,
        center = Offset(cx, cy),
        style = Stroke(width = 5f),
    )
    for (spoke in 0..7) {
        val angle = (spoke * 45f + frame * 20f) * (PI / 180.0)
        drawLine(
            color = if (spoke % 2 == 0) RangerCrimson else DragonEmerald,
            start = Offset(cx, cy),
            end = Offset(cx + cos(angle).toFloat() * pulseRadius * 1.15f, cy + sin(angle).toFloat() * pulseRadius * 1.15f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )
    }
}
