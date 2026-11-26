package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StatusEffectRegistry
import com.example.model.StatusEffectType
import com.example.model.ZordMoveClassification
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow

enum class CombatMetricKind(val label: String, val accentColor: Color) {
    HP("Health Points", DragonEmerald),
    EP("Energy Points", RangerYellow),
    ULT("Ultimate Gauge", MorphinGold),
    WEAKNESS("Confirmed Weakness", MorphinGold),
    RESISTANCE("Status Resistance", CyberCyan),
    COMPONENT_INTEGRITY("Component Integrity", DragonEmerald),
}

/**
 * Crisp geometric vector/pixel-cluster icon for Quick / Heavy / Guard Zord move classifications.
 * Shared across Battle Deck, Stage Resolution Badges, Hangar Cards, Zord Overhaul, and Combat Codex.
 */
@Composable
fun ZordMoveClassIcon(
    classification: ZordMoveClassification,
    tint: Color = classification.accentColor,
    size: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${classification.label} classification" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (w * 0.14f).coerceAtLeast(1.4f)
        when (classification) {
            ZordMoveClassification.QUICK -> {
                // Triple speed chevrons + spark edge
                val c1 = Path().apply {
                    moveTo(w * 0.18f, h * 0.24f)
                    lineTo(w * 0.48f, h * 0.50f)
                    lineTo(w * 0.18f, h * 0.76f)
                }
                val c2 = Path().apply {
                    moveTo(w * 0.50f, h * 0.18f)
                    lineTo(w * 0.86f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.82f)
                }
                drawPath(c1, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter))
                drawPath(c2, color = tint, style = Stroke(width = stroke * 1.1f, cap = StrokeCap.Square, join = StrokeJoin.Miter))
            }
            ZordMoveClassification.HEAVY -> {
                // Impact warhammer / heavy cleave silhouette
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.16f),
                    size = Size(w * 0.64f, h * 0.30f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.42f),
                    end = Offset(w * 0.50f, h * 0.88f),
                    strokeWidth = stroke * 1.25f,
                    cap = StrokeCap.Square,
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.30f, h * 0.78f),
                    end = Offset(w * 0.70f, h * 0.78f),
                    strokeWidth = stroke * 0.9f,
                    cap = StrokeCap.Square,
                )
            }
            ZordMoveClassification.GUARD -> {
                // Crested hexagonal armored shield
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.26f)
                    lineTo(w * 0.80f, h * 0.62f)
                    lineTo(w * 0.50f, h * 0.88f)
                    lineTo(w * 0.20f, h * 0.62f)
                    lineTo(w * 0.16f, h * 0.26f)
                    close()
                }
                drawPath(shield, color = tint.copy(alpha = 0.26f))
                drawPath(shield, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Miter))
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.24f),
                    end = Offset(w * 0.50f, h * 0.74f),
                    strokeWidth = stroke * 0.85f,
                )
            }
        }
    }
}

@Composable
fun ZordMoveClassBadge(
    classification: ZordMoveClassification,
    compact: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val accent = if (enabled) classification.accentColor else classification.accentColor.copy(alpha = 0.45f)
    Surface(
        color = ObsidianVoid.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 7.dp,
                vertical = if (compact) 2.dp else 3.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ZordMoveClassIcon(
                classification = classification,
                tint = accent,
                size = if (compact) 11.dp else 13.dp,
            )
            Text(
                text = if (compact) classification.shortLabel else classification.label.uppercase(),
                fontSize = if (compact) 8.sp else 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

/**
 * Unified crisp geometric icon set for ALL 17 [StatusEffectType] values.
 * Never relies purely on color — each status has an unmistakable silhouette.
 */
@Composable
fun StatusEffectIcon(
    type: StatusEffectType,
    tint: Color = StatusEffectRegistry.specFor(type).accentColor,
    size: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${type.label} icon" },
    ) {
        drawStatusGlyph(type = type, tint = tint)
    }
}

private fun DrawScope.drawStatusGlyph(type: StatusEffectType, tint: Color) {
    val w = size.width
    val h = size.height
    val stroke = (w * 0.13f).coerceAtLeast(1.3f)

    when (type) {
        StatusEffectType.ATK_UP -> {
            val p = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.84f, h * 0.52f)
                lineTo(w * 0.64f, h * 0.52f)
                lineTo(w * 0.64f, h * 0.86f)
                lineTo(w * 0.36f, h * 0.86f)
                lineTo(w * 0.36f, h * 0.52f)
                lineTo(w * 0.16f, h * 0.52f)
                close()
            }
            drawPath(p, color = tint)
        }
        StatusEffectType.DEF_UP -> {
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.84f, h * 0.28f)
                lineTo(w * 0.76f, h * 0.68f)
                lineTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.24f, h * 0.68f)
                lineTo(w * 0.16f, h * 0.28f)
                close()
            }
            drawPath(shield, color = tint, style = Stroke(width = stroke))
            drawLine(tint, Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.68f), strokeWidth = stroke)
            drawLine(tint, Offset(w * 0.34f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), strokeWidth = stroke)
        }
        StatusEffectType.SHIELD -> {
            val hex = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.85f, h * 0.32f)
                lineTo(w * 0.85f, h * 0.68f)
                lineTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.15f, h * 0.68f)
                lineTo(w * 0.15f, h * 0.32f)
                close()
            }
            drawPath(hex, color = tint.copy(alpha = 0.28f))
            drawPath(hex, color = tint, style = Stroke(width = stroke))
        }
        StatusEffectType.EVASION_UP -> {
            val wing = Path().apply {
                moveTo(w * 0.16f, h * 0.74f)
                lineTo(w * 0.52f, h * 0.18f)
                lineTo(w * 0.86f, h * 0.42f)
                lineTo(w * 0.56f, h * 0.52f)
                lineTo(w * 0.78f, h * 0.76f)
            }
            drawPath(wing, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        StatusEffectType.BURN -> {
            val flame = Path().apply {
                moveTo(w * 0.52f, h * 0.12f)
                lineTo(w * 0.78f, h * 0.48f)
                lineTo(w * 0.72f, h * 0.78f)
                lineTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.26f, h * 0.76f)
                lineTo(w * 0.22f, h * 0.46f)
                lineTo(w * 0.40f, h * 0.32f)
                lineTo(w * 0.44f, h * 0.50f)
                close()
            }
            drawPath(flame, color = tint)
        }
        StatusEffectType.POISON -> {
            drawCircle(tint.copy(alpha = 0.25f), radius = w * 0.28f, center = Offset(w * 0.48f, h * 0.58f))
            drawCircle(tint, radius = w * 0.28f, center = Offset(w * 0.48f, h * 0.58f), style = Stroke(width = stroke))
            drawCircle(tint, radius = w * 0.12f, center = Offset(w * 0.74f, h * 0.26f))
            drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.22f))
        }
        StatusEffectType.CORRUPTION -> {
            val spire = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.70f, h * 0.38f)
                lineTo(w * 0.88f, h * 0.52f)
                lineTo(w * 0.66f, h * 0.68f)
                lineTo(w * 0.50f, h * 0.90f)
                lineTo(w * 0.34f, h * 0.68f)
                lineTo(w * 0.12f, h * 0.52f)
                lineTo(w * 0.30f, h * 0.38f)
                close()
            }
            drawPath(spire, color = tint.copy(alpha = 0.3f))
            drawPath(spire, color = tint, style = Stroke(width = stroke))
        }
        StatusEffectType.STUN -> {
            val star = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.61f, h * 0.38f)
                lineTo(w * 0.88f, h * 0.38f)
                lineTo(w * 0.67f, h * 0.58f)
                lineTo(w * 0.75f, h * 0.86f)
                lineTo(w * 0.50f, h * 0.69f)
                lineTo(w * 0.25f, h * 0.86f)
                lineTo(w * 0.33f, h * 0.58f)
                lineTo(w * 0.12f, h * 0.38f)
                lineTo(w * 0.39f, h * 0.38f)
                close()
            }
            drawPath(star, color = tint)
        }
        StatusEffectType.SLEEP -> {
            val z1 = Path().apply {
                moveTo(w * 0.22f, h * 0.24f)
                lineTo(w * 0.58f, h * 0.24f)
                lineTo(w * 0.22f, h * 0.58f)
                lineTo(w * 0.58f, h * 0.58f)
            }
            val z2 = Path().apply {
                moveTo(w * 0.54f, h * 0.48f)
                lineTo(w * 0.82f, h * 0.48f)
                lineTo(w * 0.54f, h * 0.78f)
                lineTo(w * 0.82f, h * 0.78f)
            }
            drawPath(z1, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Square))
            drawPath(z2, color = tint, style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Square))
        }
        StatusEffectType.ARMOR_BREAK -> {
            val left = Path().apply {
                moveTo(w * 0.44f, h * 0.14f)
                lineTo(w * 0.16f, h * 0.28f)
                lineTo(w * 0.24f, h * 0.68f)
                lineTo(w * 0.44f, h * 0.86f)
            }
            val right = Path().apply {
                moveTo(w * 0.56f, h * 0.14f)
                lineTo(w * 0.84f, h * 0.28f)
                lineTo(w * 0.76f, h * 0.68f)
                lineTo(w * 0.56f, h * 0.86f)
            }
            drawPath(left, color = tint, style = Stroke(width = stroke))
            drawPath(right, color = tint, style = Stroke(width = stroke))
            drawLine(tint, Offset(w * 0.54f, h * 0.22f), Offset(w * 0.42f, h * 0.52f), strokeWidth = stroke)
            drawLine(tint, Offset(w * 0.42f, h * 0.52f), Offset(w * 0.58f, h * 0.78f), strokeWidth = stroke)
        }
        StatusEffectType.WEAKEN -> {
            val down = Path().apply {
                moveTo(w * 0.50f, h * 0.86f)
                lineTo(w * 0.16f, h * 0.48f)
                lineTo(w * 0.36f, h * 0.48f)
                lineTo(w * 0.36f, h * 0.14f)
                lineTo(w * 0.64f, h * 0.14f)
                lineTo(w * 0.64f, h * 0.48f)
                lineTo(w * 0.84f, h * 0.48f)
                close()
            }
            drawPath(down, color = tint)
        }
        StatusEffectType.ACCURACY_DOWN -> {
            drawCircle(tint, radius = w * 0.30f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(width = stroke))
            drawLine(tint, Offset(w * 0.20f, h * 0.80f), Offset(w * 0.80f, h * 0.20f), strokeWidth = stroke * 1.1f)
        }
        StatusEffectType.ENERGY_DISRUPTION -> {
            val bolt = Path().apply {
                moveTo(w * 0.58f, h * 0.12f)
                lineTo(w * 0.28f, h * 0.52f)
                lineTo(w * 0.52f, h * 0.52f)
                lineTo(w * 0.40f, h * 0.88f)
                lineTo(w * 0.74f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.44f)
                close()
            }
            drawPath(bolt, color = tint.copy(alpha = 0.4f))
            drawPath(bolt, color = tint, style = Stroke(width = stroke * 0.8f))
            drawLine(DangerRed, Offset(w * 0.18f, h * 0.20f), Offset(w * 0.82f, h * 0.80f), strokeWidth = stroke)
        }
        StatusEffectType.GRID_SUPPRESSION -> {
            drawRect(tint, topLeft = Offset(w * 0.16f, h * 0.16f), size = Size(w * 0.68f, h * 0.68f), style = Stroke(width = stroke))
            drawLine(tint, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), strokeWidth = stroke * 0.8f)
            drawLine(tint, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.84f), strokeWidth = stroke * 0.8f)
            drawLine(DangerRed, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.78f, h * 0.22f), strokeWidth = stroke * 1.15f)
        }
        StatusEffectType.MORPH_DISRUPTION -> {
            val wave = Path().apply {
                moveTo(w * 0.14f, h * 0.56f)
                lineTo(w * 0.34f, h * 0.26f)
                lineTo(w * 0.50f, h * 0.72f)
                lineTo(w * 0.68f, h * 0.26f)
                lineTo(w * 0.86f, h * 0.56f)
            }
            drawPath(wave, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Square))
        }
        StatusEffectType.ENERGY_DRAIN -> {
            drawCircle(tint, radius = w * 0.32f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(width = stroke))
            drawCircle(tint.copy(alpha = 0.35f), radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.50f))
            drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.82f), strokeWidth = stroke * 0.8f)
        }
        StatusEffectType.COMBAT_LOCKDOWN -> {
            drawArc(
                color = tint,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.28f, h * 0.14f),
                size = Size(w * 0.44f, h * 0.38f),
                style = Stroke(width = stroke),
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.20f, h * 0.44f),
                size = Size(w * 0.60f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            )
        }
    }
}

@Composable
fun StatusEffectIconBadge(
    type: StatusEffectType,
    turnsRemaining: Int? = null,
    stacks: Int = 1,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val spec = StatusEffectRegistry.specFor(type)
    val labelText = buildString {
        append(type.shortCode)
        if (stacks > 1) append("x$stacks")
        if (turnsRemaining != null) append(" ${turnsRemaining}T")
    }
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 7.dp,
                vertical = if (compact) 2.dp else 3.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            StatusEffectIcon(
                type = type,
                tint = spec.accentColor,
                size = if (compact) 11.dp else 13.dp,
            )
            Text(
                text = labelText,
                fontSize = if (compact) 8.sp else 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = spec.accentColor,
                maxLines = 1,
            )
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = spec.accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, spec.accentColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(7.dp),
            modifier = modifier,
            content = content,
        )
    } else {
        Surface(
            color = spec.accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, spec.accentColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(7.dp),
            modifier = modifier,
            content = content,
        )
    }
}

@Composable
fun CombatMetricIcon(
    kind: CombatMetricKind,
    tint: Color = kind.accentColor,
    size: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = kind.label },
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (w * 0.13f).coerceAtLeast(1.3f)
        when (kind) {
            CombatMetricKind.HP -> {
                val crossV = Size(w * 0.28f, h * 0.72f)
                val crossH = Size(w * 0.72f, h * 0.28f)
                drawRect(tint, topLeft = Offset((w - crossV.width) / 2f, (h - crossV.height) / 2f), size = crossV)
                drawRect(tint, topLeft = Offset((w - crossH.width) / 2f, (h - crossH.height) / 2f), size = crossH)
            }
            CombatMetricKind.EP -> {
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.10f)
                    lineTo(w * 0.26f, h * 0.54f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.90f)
                    lineTo(w * 0.74f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.44f)
                    close()
                }
                drawPath(bolt, color = tint)
            }
            CombatMetricKind.ULT -> {
                val star = Path().apply {
                    moveTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.62f, h * 0.38f)
                    lineTo(w * 0.92f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.62f)
                    lineTo(w * 0.50f, h * 0.92f)
                    lineTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.08f, h * 0.50f)
                    lineTo(w * 0.38f, h * 0.38f)
                    close()
                }
                drawPath(star, color = tint)
            }
            CombatMetricKind.WEAKNESS -> {
                drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(width = stroke))
                drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
            }
            CombatMetricKind.RESISTANCE -> {
                val hex = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.32f)
                    lineTo(w * 0.84f, h * 0.68f)
                    lineTo(w * 0.50f, h * 0.88f)
                    lineTo(w * 0.16f, h * 0.68f)
                    lineTo(w * 0.16f, h * 0.32f)
                    close()
                }
                drawPath(hex, color = tint, style = Stroke(width = stroke))
            }
            CombatMetricKind.COMPONENT_INTEGRITY -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Stroke(width = stroke),
                )
                drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
            }
        }
    }
}
