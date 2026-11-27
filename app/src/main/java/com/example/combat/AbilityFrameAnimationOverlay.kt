package com.example.combat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbilityEffectType
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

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
 * Resolves discrete ability timing metadata from [com.example.model.Ability.animationResourceName].
 * Visual VFX rendering is handled exclusively by the Master Combat VFX Framework
 * ([com.example.combat.vfx.CombatVfxManager] + [com.example.combat.vfx.HdPixelVfxCanvasRenderer]).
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
 * Clean 90s Tokusatsu Ability Cut-In Pill docked cleanly beneath the top sky telemetry strip so
 * ability titles flow smoothly with the battlefield HUD without overlapping telemetry pills or
 * drawing legacy placeholder vector VFX. All combat VFX render strictly through the centralized
 * HD Pixel-Art VFX Framework in [CombatStageCanvas].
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
    val latestHitStopped by rememberUpdatedState(isHitStopped)

    LaunchedEffect(triggerKey, animationResourceName) {
        repeat(spec.totalFrames) {
            delay(spec.frameDurationMs)
            while (latestHitStopped) {
                delay(16L)
            }
        }
        onAnimationComplete?.invoke()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ability_frame_animation_overlay"),
    ) {
        // Sleek Tokusatsu Ability Cut-In Pill cleared below the top sky telemetry bar
        Surface(
            color = ObsidianVoid.copy(alpha = 0.88f),
            border = BorderStroke(1.5.dp, if (isHitStopped) MorphinGold else primaryColor.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 34.dp, start = 12.dp, end = 12.dp),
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
