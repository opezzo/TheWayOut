package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.PlatePatternStyle
import com.example.model.ProfilePlateDef
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable procedural plate pattern drawing for the Command Centerpiece,
 * the Player Plate Selection Screen, and Terra Venture.
 */
fun DrawScope.drawProfilePlatePattern(
    plate: ProfilePlateDef,
    animationPhase: Float = 0f,
) {
    val w = size.width
    val h = size.height
    val accent = plate.accentColor
    val pulseAlpha = 0.85f + 0.15f * sin(animationPhase * 2f * PI.toFloat())

    when (plate.pattern) {
        PlatePatternStyle.COMMAND_GRID -> {
            val step = 28f
            val shift = (animationPhase * step) % step
            var x = shift
            while (x < w) {
                drawLine(accent.copy(alpha = 0.08f * pulseAlpha), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(accent.copy(alpha = 0.08f * pulseAlpha), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }
        }
        PlatePatternStyle.TYRANNO_FLAME -> {
            val bolt = Path().apply {
                moveTo(w * 0.72f, 0f)
                lineTo(w * 0.60f, h * 0.52f)
                lineTo(w * 0.72f, h * 0.52f)
                lineTo(w * 0.56f, h)
                lineTo(w * 0.84f, h * 0.44f)
                lineTo(w * 0.72f, h * 0.44f)
                close()
            }
            drawPath(bolt, color = accent.copy(alpha = 0.16f * pulseAlpha))
        }
        PlatePatternStyle.DRAGON_SCALES -> {
            for (row in 0..3) {
                for (col in 0..6) {
                    val cx = col * 58f + if (row % 2 == 1) 29f else 0f
                    val cy = row * 38f
                    drawCircle(
                        accent.copy(alpha = 0.10f * pulseAlpha),
                        radius = 22f + 2f * sin((animationPhase + col) * PI.toFloat()),
                        center = Offset(cx, cy),
                        style = Stroke(2f),
                    )
                }
            }
        }
        PlatePatternStyle.ASTRO_STARS -> {
            val stars = listOf(0.14f to 0.22f, 0.34f to 0.72f, 0.52f to 0.18f, 0.74f to 0.65f, 0.88f to 0.26f, 0.65f to 0.82f)
            stars.forEachIndexed { idx, (fx, fy) ->
                val starPulse = 0.5f + 0.5f * sin((animationPhase * 4f + idx).toFloat())
                drawCircle(
                    Color.White.copy(alpha = (0.28f + 0.30f * starPulse) * pulseAlpha),
                    radius = if (idx % 2 == 0) 2.8f else 1.8f,
                    center = Offset(w * fx, h * fy),
                )
            }
            drawCircle(
                accent.copy(alpha = 0.16f * pulseAlpha),
                radius = h * 0.62f,
                center = Offset(w * 0.86f, h * 0.3f),
                style = Stroke(3f),
            )
        }
        PlatePatternStyle.TEMPLE_SCROLL -> {
            drawRect(accent.copy(alpha = 0.10f * pulseAlpha), topLeft = Offset(w * 0.04f, h * 0.10f), size = Size(w * 0.92f, h * 0.80f), style = Stroke(2f))
            drawLine(accent.copy(alpha = 0.16f * pulseAlpha), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1.5f)
        }
        PlatePatternStyle.DELTA_SCANNER -> {
            for (i in 0..5) {
                val x = w * (0.55f + i * 0.08f)
                drawLine(accent.copy(alpha = 0.14f * pulseAlpha), Offset(x, 0f), Offset(x - 36f, h), strokeWidth = 4f)
            }
        }
        PlatePatternStyle.SOLARIS_RUNES -> {
            val center = Offset(w * 0.82f, h * 0.5f)
            val r = h * 0.44f
            drawCircle(accent.copy(alpha = 0.18f * pulseAlpha), radius = r, center = center, style = Stroke(2.2f))
            val rot = animationPhase * 2f * PI.toFloat()
            for (i in 0 until 6) {
                val a = i * (PI / 3.0) + rot * 0.1f
                drawLine(
                    accent.copy(alpha = 0.16f * pulseAlpha),
                    center,
                    Offset(center.x + cos(a).toFloat() * r, center.y + sin(a).toFloat() * r),
                    strokeWidth = 1.6f,
                )
            }
        }
        PlatePatternStyle.MORPHIN_CROWN -> {
            for (ring in 1..3) {
                drawCircle(
                    accent.copy(alpha = (0.14f / ring * 2f) * pulseAlpha),
                    radius = h * (0.28f * ring) + 4f * sin(animationPhase * PI.toFloat()),
                    center = Offset(w * 0.80f, h * 0.50f),
                    style = Stroke(2.5f),
                )
            }
        }
    }
}
