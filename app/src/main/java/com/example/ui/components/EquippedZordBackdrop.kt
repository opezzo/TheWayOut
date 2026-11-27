package com.example.ui.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.model.OwnedZord
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.hd2d.ZordVisualForm
import com.example.ui.hd2d.drawHd2dZordSprite
import com.example.ui.hd2d.zordVisualFormFor
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/**
 * Shared animated HD-2D Equipped Zord / Combined Megazord background layer used on:
 * 1. The Fighting-Game Formation Showcase Arena
 * 2. The Ranger Select / Roster Screen backdrop
 */
@Composable
fun EquippedZordBackdropAnimation(
    activeZordId: String,
    activeCombinedZordId: String = "",
    ownedZords: List<OwnedZord> = emptyList(),
    spotlightColor: Color = ArcadeNeonCyan,
    dimAlpha: Float = 0.56f,
    zordAlpha: Float = 0.58f,
    alignmentBiasX: Float = 0.52f,
    alignmentBiasY: Float = 0.58f,
    showWatermarkChip: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    remember(context) { com.example.ui.hd2d.ApprovedRangerBitmapStore.init(context) }
    val combinedDef = remember(activeCombinedZordId) {
        activeCombinedZordId.takeIf { it.isNotBlank() }?.let { ZordCombinationCatalog.getCombination(it) }
    }
    val resolvedZordId = remember(activeZordId, combinedDef) {
        combinedDef?.id ?: activeZordId.ifBlank { GameCatalog.zords.first().id }
    }
    val zordDef = remember(resolvedZordId, combinedDef) {
        if (combinedDef != null) null else GameCatalog.getZord(resolvedZordId) ?: GameCatalog.zords.first()
    }
    val ownedZord = remember(ownedZords, resolvedZordId, combinedDef) {
        if (combinedDef != null) null else ownedZords.find { it.zordId == resolvedZordId }
    }
    val activeFormId = remember(resolvedZordId, ownedZord?.selectedFormId) {
        ownedZord?.selectedFormId.orEmpty()
    }
    val activeFormSpec = remember(resolvedZordId, activeFormId) {
        ZordTransformationCatalog.activeFormFor(resolvedZordId, activeFormId)
    }

    val zordName = combinedDef?.name ?: zordDef?.name ?: "Dino Megazord"
    val primaryColor = combinedDef?.primaryColor ?: zordDef?.color ?: RangerCrimson
    val accentColor = activeFormSpec?.accentColor ?: combinedDef?.accentColor ?: zordDef?.accentColor ?: ArcadeNeonGold
    val visualForm = remember(resolvedZordId, activeFormId) {
        zordVisualFormFor(resolvedZordId, activeFormId)
    }

    val hdZordPkg = remember(resolvedZordId, activeFormId) {
        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(resolvedZordId, activeFormId)
    }
    val transition = rememberInfiniteTransition(label = "equippedZordBackdrop_${resolvedZordId}_${activeFormId}")
    val idleWave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zordIdleWave",
    )
    val hdZordIdleMs = remember(hdZordPkg) {
        hdZordPkg?.sequenceFor(com.example.ui.hd2d.anim.HdZordAnimState.IDLE_MECHANICAL)
            ?.totalDurationMs?.coerceIn(900, 2200) ?: 1410
    }
    val hdZordPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = hdZordIdleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zordHdPhase",
    )
    val energySweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zordEnergySweep",
    )

    Box(
        modifier = modifier
            .background(ObsidianVoid)
            .testTag("equipped_zord_backdrop")
            .semantics {
                contentDescription = "Animated $zordName background"
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val px = 3.dp.toPx()

            // Deep fighting-stage atmospheric gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF060913),
                        0.45f to primaryColor.copy(alpha = 0.24f),
                        0.82f to spotlightColor.copy(alpha = 0.16f),
                        1.0f to Color(0xFF04060D),
                    ),
                ),
            )

            // Twin fighting-stage radial spotlights
            val center = Offset(w * alignmentBiasX, h * alignmentBiasY)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.28f + idleWave * 0.12f),
                        primaryColor.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = min(w, h) * 0.72f,
                ),
                center = center,
                radius = min(w, h) * 0.72f,
            )

            // Subtle retro arcade hangar floor perspective grid
            val horizonY = h * 0.68f
            val gridColor = accentColor.copy(alpha = 0.20f)
            drawLine(gridColor, Offset(0f, horizonY), Offset(w, horizonY), strokeWidth = 1.5f)
            for (row in 1..3) {
                val frac = row / 3f
                val ry = horizonY + (h - horizonY) * (frac * frac)
                drawLine(gridColor.copy(alpha = 0.14f), Offset(0f, ry), Offset(w, ry), strokeWidth = 1f)
            }
            for (col in -3..3) {
                val topX = w * 0.5f + col * (w * 0.08f)
                val botX = w * 0.5f + col * (w * 0.24f)
                drawLine(gridColor.copy(alpha = 0.13f), Offset(topX, horizonY), Offset(botX, h), strokeWidth = 1f)
            }

            // Live HD-2D Zord / Megazord sprite in stage backdrop (ground-pinned for HD sprite sheets)
            val hasHdZord = hdZordPkg != null
            val bobPx = if (hasHdZord) 0f else sin(idleWave * PI).toFloat() * 4.dp.toPx()
            val scaleFactor = (min(w, h) / 140f).coerceIn(0.65f, 2.35f) *
                when (visualForm) {
                    ZordVisualForm.COMBINED_MEGAZORD -> 1.04f
                    ZordVisualForm.DINOSAUR -> 1.00f
                    ZordVisualForm.ANIMAL, ZordVisualForm.VEHICLE -> 0.96f
                    ZordVisualForm.HUMANOID_MECHA -> 1.00f
                }

            drawHd2dZordSprite(
                center = Offset(center.x, center.y - bobPx),
                zordId = resolvedZordId,
                primaryColor = primaryColor,
                accentColor = accentColor,
                isHit = false,
                isAttacking = false,
                idleWave = if (hasHdZord) hdZordPhase else idleWave,
                scale = scaleFactor,
                isStaggered = false,
                isBracing = false,
                formId = activeFormId,
                hdZordAnimState = if (hasHdZord) com.example.ui.hd2d.anim.HdZordAnimState.IDLE_MECHANICAL else null,
            )

            // Rising pixel energy motes synced to Zord reactor color
            for (i in 0 until 10) {
                val seedX = ((i * 73 + 19) % 100) / 100f
                val progress = (energySweep + i * 0.10f) % 1f
                val mx = floor((w * seedX + sin(progress * PI * 2 + i).toFloat() * 8f) / px) * px
                val my = floor((h * (1f - progress)) / px) * px
                val alpha = sin(progress * PI).toFloat().coerceIn(0f, 1f) * 0.55f
                val moteColor = if (i % 2 == 0) accentColor else spotlightColor
                drawRect(
                    color = moteColor.copy(alpha = alpha),
                    topLeft = Offset(mx, my),
                    size = Size(px * 1.25f, px * 1.25f),
                )
            }

            // Atmospheric veil to ensure foreground Rangers/Cards maintain crisp readability
            drawRect(
                color = ObsidianVoid.copy(alpha = (1f - zordAlpha).coerceIn(0.18f, 0.78f) * dimAlpha + 0.14f),
            )
        }

        ArcadeScanlineOverlay(lineAlpha = 0.05f, spacingDp = 4.dp)

        if (showWatermarkChip) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.76f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(accentColor),
                    )
                    Text(
                        text = buildString {
                            append("ZORD • ")
                            append(zordName.uppercase())
                            if (activeFormSpec != null) {
                                append(" (${activeFormSpec.shortLabel})")
                            }
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
