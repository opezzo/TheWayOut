package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.InsigniaEmblemStyle
import com.example.model.ProfileInsigniaDef
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.ObsidianVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Illuminated Option B arcade crest medallion rendering any earned [ProfileInsigniaDef]
 * with a hexagonal metallic bevel, pulsing halo, and bespoke emblem iconography.
 * Used identically across the Favorite Ranger Card, Insignia Selection Dialog, and Leaderboards.
 */
@Composable
fun ProfileInsigniaCrest(
    insignia: ProfileInsigniaDef,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    animated: Boolean = true,
    locked: Boolean = false,
) {
    val glowPulse = if (animated && !locked) {
        val transition = rememberInfiniteTransition(label = "insignia_crest_${insignia.id}")
        val pulse by transition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "insignia_glow_pulse",
        )
        pulse
    } else {
        0.78f
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${insignia.name} Insignia" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val radius = minOf(w, h) * 0.44f

            // Ambient radial energy halo behind the hexagonal crest
            if (!locked) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            insignia.primaryColor.copy(alpha = 0.44f * glowPulse),
                            insignia.secondaryColor.copy(alpha = 0.16f * glowPulse),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = minOf(w, h) * 0.50f,
                    ),
                    radius = minOf(w, h) * 0.50f,
                    center = Offset(cx, cy),
                )
            }

            // Outer chamfered hexagonal badge silhouette
            val hexPath = buildHexPath(cx, cy, radius)
            drawPath(
                path = hexPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ObsidianVoid,
                        insignia.primaryColor.copy(alpha = if (locked) 0.18f else 0.38f),
                        ObsidianVoid,
                    ),
                    start = Offset(cx - radius, cy - radius),
                    end = Offset(cx + radius, cy + radius),
                ),
            )

            // Crisp metallic rim border + inner bevel
            val borderColor = if (locked) MetallicChrome.copy(alpha = 0.42f) else insignia.secondaryColor
            drawPath(
                path = hexPath,
                color = borderColor.copy(alpha = 0.92f),
                style = Stroke(width = (radius * 0.11f).coerceAtLeast(1.8f)),
            )
            val innerHex = buildHexPath(cx, cy, radius * 0.84f)
            drawPath(
                path = innerHex,
                color = insignia.primaryColor.copy(alpha = if (locked) 0.22f else 0.55f * glowPulse),
                style = Stroke(width = (radius * 0.045f).coerceAtLeast(1.0f)),
            )

            // Bespoke insignia emblem art centered inside the hex
            val primary = if (locked) MetallicChrome.copy(alpha = 0.48f) else insignia.primaryColor
            val secondary = if (locked) MetallicChrome.copy(alpha = 0.35f) else insignia.secondaryColor
            val accent = if (locked) Color.White.copy(alpha = 0.35f) else insignia.accentColor
            drawInsigniaEmblem(
                style = insignia.emblemStyle,
                cx = cx,
                cy = cy,
                r = radius * 0.66f,
                primary = primary,
                secondary = secondary,
                accent = accent,
            )
        }
    }
}

/**
 * Subtle hollow crest slot displayed on the Favorite Ranger Card when no insignia is equipped yet.
 */
@Composable
fun EmptyInsigniaCrestSlot(
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Equip Insignia Slot" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = this.size.width * 0.5f
            val cy = this.size.height * 0.5f
            val r = minOf(this.size.width, this.size.height) * 0.42f
            val hexPath = buildHexPath(cx, cy, r)
            drawPath(
                path = hexPath,
                color = ObsidianVoid.copy(alpha = 0.72f),
            )
            drawPath(
                path = hexPath,
                color = accentColor.copy(alpha = 0.65f),
                style = Stroke(
                    width = 1.6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f),
                ),
            )
            val cross = r * 0.32f
            drawLine(
                color = accentColor.copy(alpha = 0.80f),
                start = Offset(cx - cross, cy),
                end = Offset(cx + cross, cy),
                strokeWidth = 2.0f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = accentColor.copy(alpha = 0.80f),
                start = Offset(cx, cy - cross),
                end = Offset(cx, cy + cross),
                strokeWidth = 2.0f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun buildHexPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    for (i in 0 until 6) {
        val angle = (-90.0 + i * 60.0) * PI / 180.0
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.drawInsigniaEmblem(
    style: InsigniaEmblemStyle,
    cx: Float,
    cy: Float,
    r: Float,
    primary: Color,
    secondary: Color,
    accent: Color,
) {
    when (style) {
        InsigniaEmblemStyle.MORPHIN_BOLT -> {
            val bolt = Path().apply {
                moveTo(cx + r * 0.14f, cy - r * 0.88f)
                lineTo(cx - r * 0.46f, cy + r * 0.08f)
                lineTo(cx + r * 0.02f, cy + r * 0.08f)
                lineTo(cx - r * 0.16f, cy + r * 0.88f)
                lineTo(cx + r * 0.48f, cy - r * 0.10f)
                lineTo(cx + r * 0.02f, cy - r * 0.10f)
                close()
            }
            drawPath(bolt, color = primary)
            drawPath(bolt, color = accent, style = Stroke(width = (r * 0.09f).coerceAtLeast(1.2f)))
        }

        InsigniaEmblemStyle.VALOR_STAR -> {
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r * 0.90f else r * 0.42f
                    val a = (-90.0 + i * 36.0) * PI / 180.0
                    val x = cx + (rad * cos(a)).toFloat()
                    val y = cy + (rad * sin(a)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, color = primary)
            drawPath(star, color = secondary, style = Stroke(width = (r * 0.10f).coerceAtLeast(1.2f)))
            drawCircle(color = accent, radius = r * 0.18f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.ZORD_WINGS -> {
            val leftWing = Path().apply {
                moveTo(cx - r * 0.12f, cy)
                lineTo(cx - r * 0.92f, cy - r * 0.46f)
                lineTo(cx - r * 0.72f, cy + r * 0.10f)
                lineTo(cx - r * 0.88f, cy + r * 0.30f)
                lineTo(cx - r * 0.12f, cy + r * 0.46f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(cx + r * 0.12f, cy)
                lineTo(cx + r * 0.92f, cy - r * 0.46f)
                lineTo(cx + r * 0.72f, cy + r * 0.10f)
                lineTo(cx + r * 0.88f, cy + r * 0.30f)
                lineTo(cx + r * 0.12f, cy + r * 0.46f)
                close()
            }
            drawPath(leftWing, color = primary)
            drawPath(rightWing, color = primary)
            drawPath(leftWing, color = secondary, style = Stroke(width = 1.2f))
            drawPath(rightWing, color = secondary, style = Stroke(width = 1.2f))
            drawCircle(color = accent, radius = r * 0.24f, center = Offset(cx, cy + r * 0.08f))
        }

        InsigniaEmblemStyle.TURBO_WHEEL -> {
            drawCircle(color = secondary, radius = r * 0.78f, center = Offset(cx, cy), style = Stroke(width = (r * 0.20f).coerceAtLeast(2.2f)))
            drawCircle(color = primary, radius = r * 0.56f, center = Offset(cx, cy), style = Stroke(width = (r * 0.10f).coerceAtLeast(1.4f)))
            for (i in 0 until 6) {
                val a = (i * 60.0) * PI / 180.0
                drawLine(
                    color = secondary,
                    start = Offset(cx, cy),
                    end = Offset(cx + (r * 0.70f * cos(a)).toFloat(), cy + (r * 0.70f * sin(a)).toFloat()),
                    strokeWidth = (r * 0.11f).coerceAtLeast(1.4f),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(color = accent, radius = r * 0.22f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.NINJA_STORM -> {
            for (i in 0 until 4) {
                val a0 = (i * 90.0 - 16.0) * PI / 180.0
                val aTip = (i * 90.0 + 18.0) * PI / 180.0
                val a1 = (i * 90.0 + 52.0) * PI / 180.0
                val blade = Path().apply {
                    moveTo(cx, cy)
                    lineTo(cx + (r * 0.42f * cos(a0)).toFloat(), cy + (r * 0.42f * sin(a0)).toFloat())
                    lineTo(cx + (r * 0.90f * cos(aTip)).toFloat(), cy + (r * 0.90f * sin(aTip)).toFloat())
                    lineTo(cx + (r * 0.36f * cos(a1)).toFloat(), cy + (r * 0.36f * sin(a1)).toFloat())
                    close()
                }
                drawPath(blade, color = if (i % 2 == 0) primary else secondary)
            }
            drawCircle(color = ObsidianVoid, radius = r * 0.22f, center = Offset(cx, cy))
            drawCircle(color = accent, radius = r * 0.22f, center = Offset(cx, cy), style = Stroke(width = 1.6f))
        }

        InsigniaEmblemStyle.TOWER_CROWN -> {
            val crown = Path().apply {
                moveTo(cx - r * 0.72f, cy + r * 0.56f)
                lineTo(cx - r * 0.76f, cy - r * 0.34f)
                lineTo(cx - r * 0.34f, cy + r * 0.04f)
                lineTo(cx, cy - r * 0.78f)
                lineTo(cx + r * 0.34f, cy + r * 0.04f)
                lineTo(cx + r * 0.76f, cy - r * 0.34f)
                lineTo(cx + r * 0.72f, cy + r * 0.56f)
                close()
            }
            drawPath(crown, color = primary)
            drawPath(crown, color = secondary, style = Stroke(width = 1.6f))
            drawCircle(color = accent, radius = r * 0.16f, center = Offset(cx, cy + r * 0.22f))
        }

        InsigniaEmblemStyle.DRAGON_ECLIPSE -> {
            drawCircle(color = primary.copy(alpha = 0.85f), radius = r * 0.74f, center = Offset(cx, cy))
            drawCircle(color = ObsidianVoid, radius = r * 0.54f, center = Offset(cx + r * 0.14f, cy - r * 0.08f))
            val zBolt = Path().apply {
                moveTo(cx - r * 0.44f, cy - r * 0.38f)
                lineTo(cx + r * 0.44f, cy - r * 0.38f)
                lineTo(cx - r * 0.38f, cy + r * 0.38f)
                lineTo(cx + r * 0.44f, cy + r * 0.38f)
            }
            drawPath(zBolt, color = secondary, style = Stroke(width = (r * 0.16f).coerceAtLeast(2.0f), cap = StrokeCap.Round))
        }

        InsigniaEmblemStyle.LOTUS_SEAL -> {
            val angles = listOf(-90.0, -135.0, -45.0, -170.0, -10.0)
            angles.forEachIndexed { idx, deg ->
                val a = deg * PI / 180.0
                val px = cx + (r * 0.46f * cos(a)).toFloat()
                val py = cy + r * 0.26f + (r * 0.48f * sin(a)).toFloat()
                val petal = Path().apply {
                    moveTo(cx, cy + r * 0.48f)
                    quadraticTo(px - r * 0.22f, py, px, py - r * 0.24f)
                    quadraticTo(px + r * 0.22f, py, cx, cy + r * 0.48f)
                    close()
                }
                drawPath(petal, color = if (idx == 0) accent else primary)
                drawPath(petal, color = secondary, style = Stroke(width = 1.2f))
            }
            drawCircle(color = secondary, radius = r * 0.18f, center = Offset(cx, cy + r * 0.32f))
        }

        InsigniaEmblemStyle.ELTAR_TUBE -> {
            val tubeW = r * 0.82f
            val tubeH = r * 1.38f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(accent, primary, secondary)),
                topLeft = Offset(cx - tubeW * 0.5f, cy - tubeH * 0.5f),
                size = Size(tubeW, tubeH),
                cornerRadius = CornerRadius(r * 0.22f, r * 0.22f),
            )
            for (row in -1..1) {
                val y = cy + row * r * 0.34f
                drawLine(
                    color = ObsidianVoid.copy(alpha = 0.65f),
                    start = Offset(cx - tubeW * 0.42f, y),
                    end = Offset(cx + tubeW * 0.42f, y),
                    strokeWidth = 1.8f,
                )
            }
            drawRoundRect(
                color = secondary,
                topLeft = Offset(cx - tubeW * 0.5f, cy - tubeH * 0.5f),
                size = Size(tubeW, tubeH),
                cornerRadius = CornerRadius(r * 0.22f, r * 0.22f),
                style = Stroke(width = 1.6f),
            )
        }

        InsigniaEmblemStyle.GUARDIAN_TOTEM -> {
            val mask = Path().apply {
                moveTo(cx, cy - r * 0.82f)
                lineTo(cx + r * 0.62f, cy - r * 0.28f)
                lineTo(cx + r * 0.44f, cy + r * 0.72f)
                lineTo(cx - r * 0.44f, cy + r * 0.72f)
                lineTo(cx - r * 0.62f, cy - r * 0.28f)
                close()
            }
            drawPath(mask, color = primary)
            drawPath(mask, color = secondary, style = Stroke(width = 1.8f))
            drawCircle(color = accent, radius = r * 0.13f, center = Offset(cx - r * 0.22f, cy - r * 0.06f))
            drawCircle(color = accent, radius = r * 0.13f, center = Offset(cx + r * 0.22f, cy - r * 0.06f))
            drawLine(
                color = ObsidianVoid,
                start = Offset(cx - r * 0.24f, cy + r * 0.34f),
                end = Offset(cx + r * 0.24f, cy + r * 0.34f),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round,
            )
        }

        InsigniaEmblemStyle.ANIMARIUM_CREST -> {
            val drop = Path().apply {
                moveTo(cx, cy - r * 0.82f)
                quadraticTo(cx + r * 0.74f, cy + r * 0.10f, cx, cy + r * 0.78f)
                quadraticTo(cx - r * 0.74f, cy + r * 0.10f, cx, cy - r * 0.82f)
                close()
            }
            drawPath(drop, color = primary)
            drawPath(drop, color = accent, style = Stroke(width = 1.5f))
            drawCircle(color = secondary, radius = r * 0.24f, center = Offset(cx, cy + r * 0.14f))
        }

        InsigniaEmblemStyle.LIGHTS_SIREN -> {
            val arm = r * 0.74f
            val thick = r * 0.30f
            drawRect(color = primary, topLeft = Offset(cx - arm, cy - thick * 0.5f), size = Size(arm * 2f, thick))
            drawRect(color = primary, topLeft = Offset(cx - thick * 0.5f, cy - arm), size = Size(thick, arm * 2f))
            drawCircle(color = secondary, radius = r * 0.30f, center = Offset(cx, cy))
            drawCircle(color = accent, radius = r * 0.12f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.ORACLE_PRISM -> {
            val prism = Path().apply {
                moveTo(cx, cy - r * 0.88f)
                lineTo(cx + r * 0.64f, cy)
                lineTo(cx, cy + r * 0.88f)
                lineTo(cx - r * 0.64f, cy)
                close()
            }
            drawPath(prism, brush = Brush.linearGradient(listOf(primary, secondary), Offset(cx - r, cy - r), Offset(cx + r, cy + r)))
            drawPath(prism, color = accent, style = Stroke(width = 1.6f))
            drawLine(color = accent.copy(alpha = 0.85f), start = Offset(cx, cy - r * 0.84f), end = Offset(cx, cy + r * 0.84f), strokeWidth = 1.2f)
            drawLine(color = accent.copy(alpha = 0.85f), start = Offset(cx - r * 0.60f, cy), end = Offset(cx + r * 0.60f, cy), strokeWidth = 1.2f)
        }

        InsigniaEmblemStyle.MACHINE_COG_CROWN -> {
            drawCircle(color = primary, radius = r * 0.62f, center = Offset(cx, cy), style = Stroke(width = (r * 0.24f).coerceAtLeast(2.4f)))
            for (i in 0 until 8) {
                val a = (i * 45.0) * PI / 180.0
                val x = cx + (r * 0.80f * cos(a)).toFloat()
                val y = cy + (r * 0.80f * sin(a)).toFloat()
                drawCircle(color = accent, radius = r * 0.14f, center = Offset(x, y))
            }
            drawCircle(color = secondary, radius = r * 0.24f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.SUPER_ZEO_STARS -> {
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r * 0.86f else r * 0.40f
                    val a = (-90.0 + i * 36.0) * PI / 180.0
                    val x = cx + (rad * cos(a)).toFloat()
                    val y = cy + (rad * sin(a)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, color = primary)
            drawPath(star, color = secondary, style = Stroke(width = 1.5f))
            drawCircle(color = accent, radius = r * 0.17f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.PRIME_DRAGON_CREST -> {
            val shield = Path().apply {
                moveTo(cx, cy - r * 0.88f)
                lineTo(cx + r * 0.76f, cy - r * 0.24f)
                lineTo(cx + r * 0.48f, cy + r * 0.72f)
                lineTo(cx, cy + r * 0.92f)
                lineTo(cx - r * 0.48f, cy + r * 0.72f)
                lineTo(cx - r * 0.76f, cy - r * 0.24f)
                close()
            }
            drawPath(shield, color = primary)
            drawPath(shield, color = secondary, style = Stroke(width = 1.8f))
            drawCircle(color = accent, radius = r * 0.22f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.STRATOFORCE_WINGS -> {
            val wing = Path().apply {
                moveTo(cx, cy - r * 0.64f)
                lineTo(cx + r * 0.92f, cy - r * 0.14f)
                lineTo(cx + r * 0.46f, cy + r * 0.74f)
                lineTo(cx, cy + r * 0.28f)
                lineTo(cx - r * 0.46f, cy + r * 0.74f)
                lineTo(cx - r * 0.92f, cy - r * 0.14f)
                close()
            }
            drawPath(wing, color = primary)
            drawPath(wing, color = accent, style = Stroke(width = 1.5f))
            drawCircle(color = secondary, radius = r * 0.18f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.PRISMATIC_CRYSTAL -> {
            val hex = buildHexPath(cx, cy, r * 0.78f)
            drawPath(hex, brush = Brush.linearGradient(listOf(primary, secondary, accent), Offset(cx - r, cy - r), Offset(cx + r, cy + r)))
            drawPath(hex, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.5f))
            drawCircle(color = ObsidianVoid.copy(alpha = 0.55f), radius = r * 0.28f, center = Offset(cx, cy))
        }

        InsigniaEmblemStyle.WOLF_MORPHER -> {
            val crest = Path().apply {
                moveTo(cx - r * 0.68f, cy - r * 0.74f)
                lineTo(cx - r * 0.24f, cy - r * 0.24f)
                lineTo(cx + r * 0.24f, cy - r * 0.24f)
                lineTo(cx + r * 0.68f, cy - r * 0.74f)
                lineTo(cx + r * 0.56f, cy + r * 0.46f)
                lineTo(cx, cy + r * 0.86f)
                lineTo(cx - r * 0.56f, cy + r * 0.46f)
                close()
            }
            drawPath(crest, color = primary)
            drawPath(crest, color = secondary, style = Stroke(width = 1.6f))
            drawCircle(color = accent, radius = r * 0.15f, center = Offset(cx - r * 0.22f, cy + r * 0.12f))
            drawCircle(color = accent, radius = r * 0.15f, center = Offset(cx + r * 0.22f, cy + r * 0.12f))
        }

        InsigniaEmblemStyle.TITANIUM_VISOR -> {
            val barH = r * 0.34f
            drawRect(color = primary, topLeft = Offset(cx - r * 0.78f, cy - r * 0.58f), size = Size(r * 1.56f, barH))
            drawRect(color = secondary, topLeft = Offset(cx - r * 0.20f, cy - r * 0.24f), size = Size(r * 0.40f, r * 0.96f))
            drawCircle(color = accent, radius = r * 0.16f, center = Offset(cx, cy - r * 0.41f))
        }

        InsigniaEmblemStyle.SPD_SHADOW_SIRIUS -> {
            val badge = Path().apply {
                moveTo(cx, cy - r * 0.84f)
                lineTo(cx + r * 0.72f, cy + r * 0.14f)
                lineTo(cx, cy + r * 0.84f)
                lineTo(cx - r * 0.72f, cy + r * 0.14f)
                close()
            }
            drawPath(badge, color = primary)
            drawPath(badge, color = secondary, style = Stroke(width = 1.8f))
            drawLine(
                color = accent,
                start = Offset(cx - r * 0.44f, cy + r * 0.44f),
                end = Offset(cx + r * 0.44f, cy - r * 0.44f),
                strokeWidth = (r * 0.16f).coerceAtLeast(2.0f),
                cap = StrokeCap.Round,
            )
        }

        InsigniaEmblemStyle.ZEO_CRYSTAL_MEDALLION -> {
            // Circular gold medallion disc with diagonal X-ribs, central ring + 5-point star,
            // top inverted triangle, right square, bottom double horizontal bars, left oval.
            drawCircle(color = primary.copy(alpha = 0.28f), radius = r * 0.96f, center = Offset(cx, cy))
            drawCircle(color = primary, radius = r * 0.96f, center = Offset(cx, cy), style = Stroke(width = (r * 0.12f).coerceAtLeast(1.8f)))
            val diag = r * 0.68f
            val innerR = r * 0.42f
            drawLine(color = primary, start = Offset(cx - diag, cy - diag), end = Offset(cx - innerR * 0.7f, cy - innerR * 0.7f), strokeWidth = (r * 0.10f).coerceAtLeast(1.4f))
            drawLine(color = primary, start = Offset(cx + diag, cy - diag), end = Offset(cx + innerR * 0.7f, cy - innerR * 0.7f), strokeWidth = (r * 0.10f).coerceAtLeast(1.4f))
            drawLine(color = primary, start = Offset(cx - diag, cy + diag), end = Offset(cx - innerR * 0.7f, cy + innerR * 0.7f), strokeWidth = (r * 0.10f).coerceAtLeast(1.4f))
            drawLine(color = primary, start = Offset(cx + diag, cy + diag), end = Offset(cx + innerR * 0.7f, cy + innerR * 0.7f), strokeWidth = (r * 0.10f).coerceAtLeast(1.4f))
            drawCircle(color = ObsidianVoid.copy(alpha = 0.65f), radius = innerR, center = Offset(cx, cy))
            drawCircle(color = primary, radius = innerR, center = Offset(cx, cy), style = Stroke(width = (r * 0.09f).coerceAtLeast(1.3f)))
            // Central 5-point star
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) innerR * 0.76f else innerR * 0.34f
                    val ang = (-90.0 + i * 36.0) * PI / 180.0
                    val sx = cx + (rad * cos(ang)).toFloat()
                    val sy = cy + (rad * sin(ang)).toFloat()
                    if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
                }
                close()
            }
            drawPath(star, color = accent)
            // Top inverted triangle
            val tri = Path().apply {
                moveTo(cx - r * 0.18f, cy - r * 0.78f)
                lineTo(cx + r * 0.18f, cy - r * 0.78f)
                lineTo(cx, cy - r * 0.50f)
                close()
            }
            drawPath(tri, color = accent, style = Stroke(width = 1.3f))
            // Right square
            drawRect(color = accent, topLeft = Offset(cx + r * 0.52f, cy - r * 0.15f), size = Size(r * 0.28f, r * 0.28f), style = Stroke(width = 1.3f))
            // Bottom stacked double horizontal bars (=)
            drawRoundRect(color = accent, topLeft = Offset(cx - r * 0.18f, cy + r * 0.54f), size = Size(r * 0.36f, r * 0.09f), cornerRadius = CornerRadius(2f, 2f))
            drawRoundRect(color = accent, topLeft = Offset(cx - r * 0.18f, cy + r * 0.68f), size = Size(r * 0.36f, r * 0.09f), cornerRadius = CornerRadius(2f, 2f))
            // Left oval/circle
            drawCircle(color = accent, radius = r * 0.15f, center = Offset(cx - r * 0.66f, cy), style = Stroke(width = 1.3f))
        }
    }
}
