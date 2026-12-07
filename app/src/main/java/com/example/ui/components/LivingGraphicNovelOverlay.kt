package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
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

@Composable
fun LivingGraphicNovelOverlay(
    presentation: LivingGraphicNovelPresentation?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = presentation != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        val active = presentation ?: return@AnimatedVisibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid.copy(alpha = 0.72f))
                .clickable(onClick = onDismiss)
                .padding(18.dp)
                .testTag("living_graphic_novel_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = CommandDeck,
                border = BorderStroke(2.dp, active.accentColor),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = active.kicker.uppercase(),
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
                    Spacer(modifier = Modifier.height(4.dp))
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
    }
}
