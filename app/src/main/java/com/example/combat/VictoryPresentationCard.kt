package com.example.combat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.ShadowViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Animated Victory Presentation Showcase (Phase 1.3):
 * Displays ONLY the actual participating Rangers from the completed mission in a live
 * victory formation (Solo Spotlight, Duo, Trio V-Formation, Full Squad, or Special Team)
 * scaled by mission difficulty tier (Normal, Elite, Boss, Special Team).
 */
@Composable
fun VictoryPresentationCard(
    spec: VictoryPresentationSpec,
    modifier: Modifier = Modifier,
) {
    val squadIds = spec.participatingRangerIds.ifEmpty { listOf("mmpr_red") }
    val infinite = rememberInfiniteTransition(label = "victoryShowcase")
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "victoryWave",
    )
    val burstPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "victoryBurst",
    )

    val accentColor = when (spec.difficultyTier) {
        VictoryDifficultyTier.SPECIAL_TEAM -> MorphinGold
        VictoryDifficultyTier.BOSS -> Color(0xFFFF7043)
        VictoryDifficultyTier.ELITE -> CyberCyan
        VictoryDifficultyTier.NORMAL -> DragonEmerald
    }

    val canvasHeight = when (spec.difficultyTier) {
        VictoryDifficultyTier.SPECIAL_TEAM, VictoryDifficultyTier.BOSS -> 224.dp
        VictoryDifficultyTier.ELITE -> 204.dp
        VictoryDifficultyTier.NORMAL -> 192.dp
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("victory_presentation_card"),
        color = ObsidianVoid,
        shape = ArcadePixelShapeSmall,
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.90f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Arcade Banner Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = spec.formationLabel.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                )
                Surface(
                    color = accentColor.copy(alpha = 0.20f),
                    shape = ArcadePixelShapeSmall,
                    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.75f)),
                ) {
                    Text(
                        text = spec.difficultyTier.label.uppercase(),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }

            // Live HD-2D Victory Formation Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(canvasHeight)
                    .semantics {
                        contentDescription = "${spec.formationLabel} animated victory celebration"
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Theatrical backdrop scaled by mission difficulty tier
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A0F1D),
                                accentColor.copy(alpha = if (spec.difficultyTier == VictoryDifficultyTier.NORMAL) 0.16f else 0.28f),
                                Color(0xFF070A12),
                            ),
                        ),
                    )

                    // Morphin Explosion / Victory Crest rays behind team
                    val center = Offset(w * 0.5f, h * 0.42f)
                    val maxR = min(w, h) * 0.72f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (spec.difficultyTier == VictoryDifficultyTier.NORMAL) 0.22f else 0.36f),
                                ShadowViolet.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = maxR,
                        ),
                        radius = maxR,
                        center = center,
                    )
                    if (spec.difficultyTier != VictoryDifficultyTier.NORMAL) {
                        val rayCount = if (spec.difficultyTier == VictoryDifficultyTier.SPECIAL_TEAM) 12 else 8
                        for (i in 0 until rayCount) {
                            val angle = (i * 2.0 * PI / rayCount) + burstPhase * 0.5f
                            val start = Offset(center.x + cos(angle).toFloat() * 14f, center.y + sin(angle).toFloat() * 14f)
                            val end = Offset(center.x + cos(angle).toFloat() * maxR, center.y + sin(angle).toFloat() * maxR)
                            drawLine(
                                color = accentColor.copy(alpha = 0.24f),
                                start = start,
                                end = end,
                                strokeWidth = 3.2f,
                            )
                        }
                    }

                    // Victory pedestal floor line & glow
                    val floorY = h * 0.80f
                    drawLine(
                        color = accentColor.copy(alpha = 0.48f),
                        start = Offset(12f, floorY),
                        end = Offset(w - 12f, floorY),
                        strokeWidth = 2.2f,
                    )

                    // Compute V-formation / squad coordinates for ONLY the participating Rangers
                    val count = squadIds.size.coerceIn(1, 6)
                    val spriteScale = when (count) {
                        1 -> 1.56f
                        2 -> 1.38f
                        3 -> 1.24f
                        4 -> 1.08f
                        else -> 0.96f
                    }
                    val horizontalSpan = w * when (count) {
                        1 -> 0f
                        2 -> 0.40f
                        3 -> 0.60f
                        4 -> 0.72f
                        else -> 0.80f
                    }
                    val startX = w * 0.5f - horizontalSpan * 0.5f
                    val stepX = if (count > 1) horizontalSpan / (count - 1) else 0f

                    // Render back-to-front so center leader stands heroically in front!
                    val midIndex = (count - 1) / 2f
                    val drawOrder = squadIds.indices.sortedByDescending { kotlin.math.abs(it - midIndex) }
                    drawOrder.forEach { idx ->
                        val rangerId = squadIds[idx]
                        val distFromCenter = kotlin.math.abs(idx - midIndex)
                        val x = startX + idx * stepX
                        // Classic sentai V-formation depth: center leader stands slightly forward
                        val y = h * 0.56f - distFromCenter * (if (count >= 3) 8f else 0f)
                        val leaderBoost = if (distFromCenter < 0.6f) 1.06f else 0.96f

                        // Soft vertical spotlight beam behind each hero
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    accentColor.copy(alpha = 0.14f),
                                    MorphinGold.copy(alpha = 0.18f),
                                ),
                                startY = y - 66f * spriteScale,
                                endY = y + 32f * spriteScale,
                            ),
                            topLeft = Offset(x - 24f * spriteScale, y - 66f * spriteScale),
                            size = Size(48f * spriteScale, 98f * spriteScale),
                        )

                        // Individual glowing Morphin pedestal under boots
                        drawOval(
                            color = accentColor.copy(alpha = 0.34f),
                            topLeft = Offset(x - 26f * spriteScale, y + 26f * spriteScale),
                            size = Size(52f * spriteScale, 12f * spriteScale),
                        )
                        drawOval(
                            color = MorphinGold.copy(alpha = 0.65f),
                            topLeft = Offset(x - 26f * spriteScale, y + 26f * spriteScale),
                            size = Size(52f * spriteScale, 12f * spriteScale),
                            style = Stroke(width = 1.6f),
                        )

                        val rangerDef = GameCatalog.getRanger(rangerId)
                        drawHd2dRangerBattleSprite(
                            center = Offset(x, y),
                            rangerId = rangerId,
                            fallbackDef = rangerDef,
                            isActing = true,
                            isHit = false,
                            isAttacking = false,
                            idleWave = (wave + idx * 0.18f) % 1f,
                            scale = spriteScale * leaderBoost,
                            pose = Hd2dRangerAnimPose.VICTORY,
                            suitFormId = spec.equippedSuits[rangerId],
                        )
                    }
                }
            }

            // Participating Squad Names Footer (explicitly confirms actual squad only)
            val names = squadIds.mapNotNull { GameCatalog.getRanger(it)?.name }.joinToString(" • ")
            if (names.isNotBlank()) {
                Text(
                    text = names,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                )
            } else {
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
