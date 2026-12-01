package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.PlatePatternStyle
import com.example.model.ProfilePlateDef
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Reusable animated procedural plate pattern drawing for the Command Centerpiece
 * (taking full advantage of the open right and bottom-right stage), the Player Plate
 * Pop-Up Dialog, and compact swatches.
 */
fun DrawScope.drawProfilePlatePattern(
    plate: ProfilePlateDef,
    animationPhase: Float = 0f,
) {
    val w = size.width
    val h = size.height
    val accent = plate.accentColor
    val border = plate.borderColor
    val twoPi = 2f * PI.toFloat()
    val pulse = 0.72f + 0.28f * sin(animationPhase * twoPi)
    val isSwatch = w < 200f || h < 120f
    val emblemCenter = Offset(w * 0.80f, h * 0.72f)
    val emblemRadius = min(w, h) * (if (isSwatch) 0.34f else 0.25f)

    // Universal subtle corner energy flare in the open bottom-right space
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accent.copy(alpha = 0.22f * pulse),
                border.copy(alpha = 0.12f * pulse),
                Color.Transparent,
            ),
            center = emblemCenter,
            radius = emblemRadius * 2.2f,
        ),
        radius = emblemRadius * 2.2f,
        center = emblemCenter,
    )

    when (plate.pattern) {
        PlatePatternStyle.COMMAND_GRID -> {
            val step = if (isSwatch) 14f else 28f
            val shift = (animationPhase * step) % step
            var x = shift
            while (x < w) {
                drawLine(accent.copy(alpha = 0.09f * pulse), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(accent.copy(alpha = 0.09f * pulse), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }
            // Sweeping horizontal telemetry scanline
            val scanY = h * ((animationPhase * 1.2f) % 1f)
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, accent.copy(alpha = 0.42f), Color.White.copy(alpha = 0.35f), Color.Transparent),
                ),
                start = Offset(w * 0.25f, scanY),
                end = Offset(w, scanY),
                strokeWidth = if (isSwatch) 1.4f else 2.2f,
            )
            // Rotating hexagonal command node in bottom-right
            drawHexCrest(
                center = emblemCenter,
                radius = emblemRadius,
                rotationDeg = animationPhase * 60f,
                color = accent.copy(alpha = 0.38f * pulse),
                strokeWidth = if (isSwatch) 1.4f else 2.2f,
            )
            drawHexCrest(
                center = emblemCenter,
                radius = emblemRadius * 0.62f,
                rotationDeg = -animationPhase * 90f,
                color = border.copy(alpha = 0.45f * pulse),
                strokeWidth = if (isSwatch) 1.0f else 1.8f,
            )
            drawOrbitingMotes(emblemCenter, emblemRadius * 1.25f, animationPhase, 4, accent, Color.White, isSwatch)
        }

        PlatePatternStyle.TYRANNO_FLAME -> {
            // Dynamic sweeping jagged Morphin lightning bolt on the right stage
            val jitter = sin(animationPhase * twoPi * 3f) * (w * 0.012f)
            val bolt = Path().apply {
                moveTo(w * 0.78f + jitter, 0f)
                lineTo(w * 0.64f - jitter, h * 0.50f)
                lineTo(w * 0.76f, h * 0.50f)
                lineTo(w * 0.60f + jitter, h)
                lineTo(w * 0.90f - jitter, h * 0.42f)
                lineTo(w * 0.78f, h * 0.42f)
                close()
            }
            drawPath(bolt, color = accent.copy(alpha = 0.22f * pulse))
            drawPath(bolt, color = Color.White.copy(alpha = 0.14f * pulse), style = Stroke(if (isSwatch) 1f else 1.8f))

            // Animated rising flame crests along bottom-right
            for (i in 0 until 5) {
                val t = (animationPhase * 1.3f + i * 0.20f) % 1f
                val fx = w * (0.58f + i * 0.085f)
                val flameH = h * (0.16f + 0.18f * sin(t * PI.toFloat()))
                val flame = Path().apply {
                    moveTo(fx - w * 0.03f, h)
                    quadraticTo(fx - w * 0.01f, h - flameH * 0.6f, fx + sin((animationPhase + i) * twoPi) * 6f, h - flameH)
                    quadraticTo(fx + w * 0.02f, h - flameH * 0.5f, fx + w * 0.035f, h)
                    close()
                }
                drawPath(
                    flame,
                    color = (if (i % 2 == 0) accent else border).copy(alpha = (0.34f * sin(t * PI.toFloat())).coerceAtLeast(0.08f)),
                )
            }
            drawRisingSparks(
                originX = w * 0.54f,
                spanX = w * 0.44f,
                h = h,
                phase = animationPhase,
                count = if (isSwatch) 4 else 8,
                primary = accent,
                secondary = Color.White,
                isSwatch = isSwatch,
            )
        }

        PlatePatternStyle.DRAGON_SCALES -> {
            val colStep = if (isSwatch) 18f else 54f
            val rowStep = if (isSwatch) 13f else 36f
            val waveX = w * ((animationPhase * 1.4f) - 0.2f)
            val cols = (w / colStep).toInt() + 2
            val rows = (h / rowStep).toInt() + 2
            for (row in 0..rows) {
                for (col in 0..cols) {
                    val cx = col * colStep + if (row % 2 == 1) colStep * 0.5f else 0f
                    val cy = row * rowStep
                    val distFactor = (1f - kotlin.math.abs(cx - waveX) / (w * 0.35f)).coerceIn(0f, 1f)
                    val alpha = (0.09f + 0.22f * distFactor) * pulse
                    drawCircle(
                        color = accent.copy(alpha = alpha),
                        radius = (colStep * 0.40f) + distFactor * (if (isSwatch) 1f else 2.5f),
                        center = Offset(cx, cy),
                        style = Stroke(if (isSwatch) 1.0f else 1.8f),
                    )
                }
            }
            // Armored Dragon Shield chevron crest in bottom-right
            val crest = Path().apply {
                moveTo(emblemCenter.x, emblemCenter.y - emblemRadius * 0.9f)
                lineTo(emblemCenter.x + emblemRadius * 0.85f, emblemCenter.y - emblemRadius * 0.2f)
                lineTo(emblemCenter.x + emblemRadius * 0.55f, emblemCenter.y + emblemRadius * 0.8f)
                lineTo(emblemCenter.x, emblemCenter.y + emblemRadius * 1.05f)
                lineTo(emblemCenter.x - emblemRadius * 0.55f, emblemCenter.y + emblemRadius * 0.8f)
                lineTo(emblemCenter.x - emblemRadius * 0.85f, emblemCenter.y - emblemRadius * 0.2f)
                close()
            }
            drawPath(crest, color = border.copy(alpha = 0.20f * pulse))
            drawPath(crest, color = accent.copy(alpha = 0.44f * pulse), style = Stroke(if (isSwatch) 1.2f else 2.2f, join = StrokeJoin.Round))
            drawRisingSparks(w * 0.56f, w * 0.40f, h, animationPhase, if (isSwatch) 3 else 7, accent, border, isSwatch)
        }

        PlatePatternStyle.ASTRO_STARS -> {
            // Warp speed parallax streaks toward the right
            for (i in 0 until (if (isSwatch) 4 else 8)) {
                val t = (animationPhase * 1.5f + i * 0.13f) % 1f
                val y = h * (0.12f + (i * 0.11f) % 0.82f)
                val xStart = w * (0.35f + t * 0.65f)
                val len = w * (0.06f + (i % 3) * 0.04f)
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.45f * sin(t * PI.toFloat()))),
                        startX = xStart - len,
                        endX = xStart,
                    ),
                    start = Offset(xStart - len, y),
                    end = Offset(xStart, y),
                    strokeWidth = if (isSwatch) 1f else 1.8f,
                    cap = StrokeCap.Round,
                )
            }
            // Rotating orbital planet rings in bottom-right
            val orbitCenter = Offset(w * 0.82f, h * 0.68f)
            drawCircle(
                color = accent.copy(alpha = 0.26f * pulse),
                radius = emblemRadius * 0.85f,
                center = orbitCenter,
                style = Stroke(if (isSwatch) 1.4f else 2.6f),
            )
            rotate(degrees = -18f + sin(animationPhase * twoPi) * 4f, pivot = orbitCenter) {
                drawOval(
                    color = Color.White.copy(alpha = 0.34f * pulse),
                    topLeft = Offset(orbitCenter.x - emblemRadius * 1.45f, orbitCenter.y - emblemRadius * 0.34f),
                    size = Size(emblemRadius * 2.9f, emblemRadius * 0.68f),
                    style = Stroke(if (isSwatch) 1f else 1.8f),
                )
            }
            val stars = listOf(0.14f to 0.22f, 0.34f to 0.72f, 0.54f to 0.18f, 0.72f to 0.62f, 0.88f to 0.24f, 0.64f to 0.84f, 0.92f to 0.80f)
            stars.forEachIndexed { idx, (fx, fy) ->
                val starPulse = 0.45f + 0.55f * sin((animationPhase * twoPi * 2f + idx).toFloat())
                val c = Offset(w * fx, h * fy)
                drawCircle(Color.White.copy(alpha = 0.55f * starPulse), radius = if (isSwatch) 1.4f else 2.5f, center = c)
            }
            drawOrbitingMotes(orbitCenter, emblemRadius * 1.35f, animationPhase, 3, Color.White, accent, isSwatch)
        }

        PlatePatternStyle.TEMPLE_SCROLL -> {
            // Double shinobi calligraphy frame
            val padX = w * 0.035f
            val padY = h * 0.085f
            drawRoundRect(
                color = accent.copy(alpha = 0.16f * pulse),
                topLeft = Offset(padX, padY),
                size = Size(w - padX * 2f, h - padY * 2f),
                cornerRadius = CornerRadius(if (isSwatch) 4f else 10f),
                style = Stroke(if (isSwatch) 1.2f else 2f),
            )
            // Rotating 4-blade Ninjor shuriken seal in open bottom-right
            val sealCenter = Offset(w * 0.81f, h * 0.72f)
            rotate(degrees = animationPhase * 180f, pivot = sealCenter) {
                for (b in 0 until 4) {
                    rotate(degrees = b * 90f, pivot = sealCenter) {
                        val blade = Path().apply {
                            moveTo(sealCenter.x, sealCenter.y - emblemRadius * 1.05f)
                            lineTo(sealCenter.x + emblemRadius * 0.34f, sealCenter.y - emblemRadius * 0.22f)
                            lineTo(sealCenter.x, sealCenter.y)
                            lineTo(sealCenter.x - emblemRadius * 0.22f, sealCenter.y - emblemRadius * 0.34f)
                            close()
                        }
                        drawPath(blade, color = accent.copy(alpha = 0.28f * pulse))
                        drawPath(blade, color = border.copy(alpha = 0.40f * pulse), style = Stroke(if (isSwatch) 0.9f else 1.5f))
                    }
                }
            }
            drawCircle(accent.copy(alpha = 0.42f * pulse), radius = emblemRadius * 0.22f, center = sealCenter)
            drawRisingSparks(w * 0.55f, w * 0.40f, h, animationPhase, if (isSwatch) 3 else 7, accent, border, isSwatch)
        }

        PlatePatternStyle.DELTA_SCANNER -> {
            // Slanted kinetic patrol bars sweeping smoothly right
            val barCount = 6
            val shift = (animationPhase * 0.16f)
            for (i in -1..barCount) {
                val x = w * (0.48f + ((i * 0.09f + shift) % 0.63f))
                drawLine(
                    color = accent.copy(alpha = 0.14f * pulse),
                    start = Offset(x, 0f),
                    end = Offset(x - h * 0.34f, h),
                    strokeWidth = if (isSwatch) 2.2f else 5.5f,
                )
            }
            // Sweeping radar cone & holographic target reticle in bottom-right
            val target = Offset(w * 0.81f, h * 0.71f)
            drawCircle(accent.copy(alpha = 0.32f * pulse), radius = emblemRadius, center = target, style = Stroke(if (isSwatch) 1.2f else 2f))
            drawCircle(border.copy(alpha = 0.42f * pulse), radius = emblemRadius * 0.58f, center = target, style = Stroke(if (isSwatch) 1f else 1.6f))
            rotate(degrees = animationPhase * 360f, pivot = target) {
                drawArc(
                    color = Color.White.copy(alpha = 0.45f),
                    startAngle = 0f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(target.x - emblemRadius * 1.18f, target.y - emblemRadius * 1.18f),
                    size = Size(emblemRadius * 2.36f, emblemRadius * 2.36f),
                    style = Stroke(if (isSwatch) 1.2f else 2.2f, cap = StrokeCap.Round),
                )
            }
            drawLine(accent.copy(alpha = 0.40f), Offset(target.x - emblemRadius * 1.3f, target.y), Offset(target.x + emblemRadius * 1.3f, target.y), 1.4f)
            drawLine(accent.copy(alpha = 0.40f), Offset(target.x, target.y - emblemRadius * 1.3f), Offset(target.x, target.y + emblemRadius * 1.3f), 1.4f)
        }

        PlatePatternStyle.SOLARIS_RUNES -> {
            val center = Offset(w * 0.81f, h * 0.69f)
            val r = emblemRadius * 1.15f
            drawCircle(accent.copy(alpha = 0.28f * pulse), radius = r, center = center, style = Stroke(if (isSwatch) 1.3f else 2.4f))
            drawCircle(border.copy(alpha = 0.34f * pulse), radius = r * 0.68f, center = center, style = Stroke(if (isSwatch) 1f else 1.8f))
            val rot = animationPhase * 360f
            rotate(degrees = rot * 0.25f, pivot = center) {
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    val inner = Offset(center.x + cos(a).toFloat() * (r * 0.38f), center.y + sin(a).toFloat() * (r * 0.38f))
                    val outer = Offset(center.x + cos(a).toFloat() * (r * 1.18f), center.y + sin(a).toFloat() * (r * 1.18f))
                    drawLine(accent.copy(alpha = 0.32f * pulse), inner, outer, strokeWidth = if (isSwatch) 1f else 1.9f)
                    drawCircle(Color.White.copy(alpha = 0.45f * pulse), radius = if (isSwatch) 1.3f else 2.4f, center = outer)
                }
            }
            drawOrbitingMotes(center, r * 1.3f, animationPhase, 5, accent, Color.White, isSwatch)
        }

        PlatePatternStyle.MORPHIN_CROWN -> {
            val center = Offset(w * 0.81f, h * 0.69f)
            // Expanding Morphin shockwave rings
            for (ring in 0..2) {
                val waveT = (animationPhase + ring * 0.33f) % 1f
                val ringR = emblemRadius * (0.45f + waveT * 1.45f)
                val waveAlpha = (1f - waveT) * 0.38f
                drawCircle(
                    color = accent.copy(alpha = waveAlpha),
                    radius = ringR,
                    center = center,
                    style = Stroke(if (isSwatch) 1.2f else 2.4f),
                )
            }
            // Rotating 8-point Command Starburst / Power Coin crest
            rotate(degrees = animationPhase * 120f, pivot = center) {
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val len = if (i % 2 == 0) emblemRadius * 1.05f else emblemRadius * 0.65f
                    drawLine(
                        color = accent.copy(alpha = 0.48f * pulse),
                        start = center,
                        end = Offset(center.x + cos(angle).toFloat() * len, center.y + sin(angle).toFloat() * len),
                        strokeWidth = if (isSwatch) 1.3f else 2.4f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            drawCircle(Color.White.copy(alpha = 0.45f * pulse), radius = emblemRadius * 0.24f, center = center)
            drawOrbitingMotes(center, emblemRadius * 1.35f, animationPhase, 6, accent, Color.White, isSwatch)
        }

        PlatePatternStyle.THUNDER_BEETLE -> {
            // Dual Crimson & Navy opposing voltage arcs converging into the Thunder Beetle Crest in bottom-right
            val center = Offset(w * 0.80f, h * 0.69f)
            val crimsonArc = Color(0xFFEF4444)
            val navyArc = Color(0xFF38BDF8)

            // Animated jagged lightning crackles across the right half
            val j1 = sin(animationPhase * twoPi * 4f) * (h * 0.045f)
            val j2 = cos(animationPhase * twoPi * 5f) * (h * 0.045f)
            val topBolt = Path().apply {
                moveTo(w * 0.46f, h * 0.14f)
                lineTo(w * 0.62f, h * 0.32f + j1)
                lineTo(w * 0.70f, h * 0.26f - j2)
                lineTo(center.x, center.y)
            }
            drawPath(topBolt, color = crimsonArc.copy(alpha = 0.46f * pulse), style = Stroke(if (isSwatch) 1.3f else 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            val botBolt = Path().apply {
                moveTo(w * 0.50f, h * 0.94f)
                lineTo(w * 0.64f, h * 0.80f - j1)
                lineTo(w * 0.72f, h * 0.86f + j2)
                lineTo(center.x, center.y)
            }
            drawPath(botBolt, color = navyArc.copy(alpha = 0.48f * pulse), style = Stroke(if (isSwatch) 1.3f else 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Dual Beetle Horns Crest (Y-horn Crimson upper + curved Stag pincers Navy lower)
            val r = emblemRadius * 0.95f
            drawCircle(accent.copy(alpha = 0.34f * pulse), radius = r, center = center, style = Stroke(if (isSwatch) 1.3f else 2.4f))
            val horns = Path().apply {
                moveTo(center.x - r * 0.55f, center.y - r * 0.95f)
                lineTo(center.x, center.y - r * 0.30f)
                lineTo(center.x + r * 0.55f, center.y - r * 0.95f)
                moveTo(center.x - r * 0.85f, center.y + r * 0.25f)
                quadraticTo(center.x - r * 0.75f, center.y + r * 0.95f, center.x - r * 0.15f, center.y + r * 0.85f)
                moveTo(center.x + r * 0.85f, center.y + r * 0.25f)
                quadraticTo(center.x + r * 0.75f, center.y + r * 0.95f, center.x + r * 0.15f, center.y + r * 0.85f)
            }
            drawPath(horns, color = accent.copy(alpha = 0.56f * pulse), style = Stroke(if (isSwatch) 1.4f else 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawOrbitingMotes(center, r * 1.38f, animationPhase, 6, crimsonArc, navyArc, isSwatch)
        }

        PlatePatternStyle.MACHINE_MOON_FORGE -> {
            val gearCenter = Offset(w * 0.80f, h * 0.69f)
            val gearR = emblemRadius * 0.96f
            rotate(degrees = animationPhase * 90f, pivot = gearCenter) {
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    val tx = gearCenter.x + cos(a).toFloat() * gearR
                    val ty = gearCenter.y + sin(a).toFloat() * gearR
                    drawCircle(accent.copy(alpha = 0.42f * pulse), radius = if (isSwatch) 2.0f else 4.2f, center = Offset(tx, ty))
                }
            }
            drawCircle(accent.copy(alpha = 0.34f * pulse), radius = gearR * 0.82f, center = gearCenter, style = Stroke(if (isSwatch) 1.5f else 3.0f))
            drawCircle(border.copy(alpha = 0.48f * pulse), radius = gearR * 0.44f, center = gearCenter, style = Stroke(if (isSwatch) 1.1f else 2.0f))
            drawRisingSparks(w * 0.52f, w * 0.44f, h, animationPhase, if (isSwatch) 4 else 8, accent, border, isSwatch)
        }

        PlatePatternStyle.SUPER_ZEO_PRISM -> {
            val center = Offset(w * 0.80f, h * 0.68f)
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) emblemRadius * 1.15f else emblemRadius * 0.50f
                    val a = (-90.0 + i * 36.0) * PI / 180.0
                    val x = center.x + (rad * cos(a)).toFloat()
                    val y = center.y + (rad * sin(a)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, color = border.copy(alpha = 0.25f * pulse))
            drawPath(star, color = accent.copy(alpha = 0.52f * pulse), style = Stroke(if (isSwatch) 1.2f else 2.2f))
            val gemColors = listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFFACC15), Color(0xFFEC4899))
            for (i in 0 until 5) {
                val a = (-90.0 + i * 72.0 + animationPhase * 36.0) * PI / 180.0
                val gx = center.x + (emblemRadius * 1.28f * cos(a)).toFloat()
                val gy = center.y + (emblemRadius * 1.28f * sin(a)).toFloat()
                drawCircle(gemColors[i].copy(alpha = 0.70f), radius = if (isSwatch) 1.5f else 3.0f, center = Offset(gx, gy))
            }
        }

        PlatePatternStyle.EARTH_PRIME_DRAGON -> {
            val center = Offset(w * 0.80f, h * 0.68f)
            for (i in -2..2) {
                val yOffset = i * emblemRadius * 0.34f
                val arc = Path().apply {
                    moveTo(center.x - emblemRadius * 1.3f, center.y + yOffset)
                    quadraticTo(center.x, center.y + yOffset - emblemRadius * 0.55f, center.x + emblemRadius * 1.3f, center.y + yOffset)
                }
                drawPath(arc, color = accent.copy(alpha = 0.28f * pulse), style = Stroke(if (isSwatch) 1.2f else 2.2f, cap = StrokeCap.Round))
            }
            drawRisingSparks(w * 0.54f, w * 0.42f, h, animationPhase, if (isSwatch) 4 else 8, border, accent, isSwatch)
        }

        PlatePatternStyle.GALAXY_STRATOFORCE -> {
            val center = Offset(w * 0.80f, h * 0.68f)
            val wings = Path().apply {
                moveTo(center.x, center.y - emblemRadius * 0.72f)
                lineTo(center.x + emblemRadius * 1.38f, center.y - emblemRadius * 0.16f)
                lineTo(center.x + emblemRadius * 0.60f, center.y + emblemRadius * 0.84f)
                lineTo(center.x, center.y + emblemRadius * 0.36f)
                lineTo(center.x - emblemRadius * 0.60f, center.y + emblemRadius * 0.84f)
                lineTo(center.x - emblemRadius * 1.38f, center.y - emblemRadius * 0.16f)
                close()
            }
            drawPath(wings, color = accent.copy(alpha = 0.24f * pulse))
            drawPath(wings, color = border.copy(alpha = 0.48f * pulse), style = Stroke(if (isSwatch) 1.2f else 2.2f, join = StrokeJoin.Round))
            drawOrbitingMotes(center, emblemRadius * 1.25f, animationPhase, 5, border, accent, isSwatch)
        }

        PlatePatternStyle.PRISMATIC_COLOR_PASS -> {
            val center = Offset(w * 0.80f, h * 0.68f)
            val spectrum = listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFFACC15), Color(0xFFA855F7), Color(0xFFF59E0B))
            spectrum.forEachIndexed { idx, col ->
                val shiftX = w * (0.48f + idx * 0.08f)
                drawLine(
                    color = col.copy(alpha = 0.24f * pulse),
                    start = Offset(shiftX, 0f),
                    end = Offset(shiftX - h * 0.35f, h),
                    strokeWidth = if (isSwatch) 2.2f else 5.0f,
                )
            }
            drawHexCrest(center, emblemRadius, animationPhase * 90f, Color.White.copy(alpha = 0.45f * pulse), if (isSwatch) 1.2f else 2.2f)
        }

        PlatePatternStyle.SANCTUARY_MASTERS -> {
            val center = Offset(w * 0.80f, h * 0.68f)
            drawHexCrest(center, emblemRadius * 1.15f, 0f, border.copy(alpha = 0.38f * pulse), if (isSwatch) 1.3f else 2.4f)
            drawHexCrest(center, emblemRadius * 0.72f, 30f, accent.copy(alpha = 0.48f * pulse), if (isSwatch) 1.0f else 1.8f)
            drawOrbitingMotes(center, emblemRadius * 1.15f, animationPhase, 6, accent, border, isSwatch)
        }

        PlatePatternStyle.SHADOW_SIRIUS_BADGE -> {
            val center = Offset(w * 0.80f, h * 0.68f)
            val slashX = w * ((animationPhase * 1.4f) % 1f)
            drawLine(
                color = border.copy(alpha = 0.42f * pulse),
                start = Offset(w * 0.56f, h * 0.85f),
                end = Offset(w * 0.94f, h * 0.20f),
                strokeWidth = if (isSwatch) 1.8f else 3.6f,
                cap = StrokeCap.Round,
            )
            drawCircle(accent.copy(alpha = 0.26f * pulse), radius = emblemRadius, center = center, style = Stroke(if (isSwatch) 1.2f else 2.0f))
            drawCircle(Color.White.copy(alpha = 0.35f), radius = if (isSwatch) 1.5f else 2.6f, center = Offset((w * 0.5f + slashX * 0.4f).coerceAtMost(w * 0.95f), h * 0.52f))
        }

        PlatePatternStyle.TITANIUM_RESCUE -> {
            val center = Offset(w * 0.80f, h * 0.68f)
            val tBarW = emblemRadius * 1.5f
            val tStemW = emblemRadius * 0.42f
            drawRect(border.copy(alpha = 0.28f * pulse), Offset(center.x - tBarW * 0.5f, center.y - emblemRadius * 0.8f), Size(tBarW, tStemW))
            drawRect(border.copy(alpha = 0.28f * pulse), Offset(center.x - tStemW * 0.5f, center.y - emblemRadius * 0.4f), Size(tStemW, emblemRadius * 1.25f))
            drawHexCrest(center, emblemRadius * 1.1f, animationPhase * 45f, accent.copy(alpha = 0.38f * pulse), if (isSwatch) 1.1f else 2.0f)
        }
    }
}

private fun DrawScope.drawHexCrest(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
    strokeWidth: Float,
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val hex = Path().apply {
            for (i in 0 until 6) {
                val a = i * (PI / 3.0)
                val x = center.x + cos(a).toFloat() * radius
                val y = center.y + sin(a).toFloat() * radius
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(hex, color = color, style = Stroke(strokeWidth, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawOrbitingMotes(
    center: Offset,
    radius: Float,
    phase: Float,
    count: Int,
    primary: Color,
    secondary: Color,
    isSwatch: Boolean,
) {
    val twoPi = 2f * PI.toFloat()
    for (i in 0 until count) {
        val angle = phase * twoPi + i * (twoPi / count)
        val wobble = 0.86f + 0.14f * sin(phase * twoPi * 2f + i)
        val mx = center.x + cos(angle).toFloat() * radius * wobble
        val my = center.y + sin(angle).toFloat() * radius * wobble
        val col = if (i % 2 == 0) primary else secondary
        drawCircle(
            color = col.copy(alpha = 0.58f),
            radius = if (isSwatch) 1.3f else 2.8f,
            center = Offset(mx, my),
        )
    }
}

private fun DrawScope.drawRisingSparks(
    originX: Float,
    spanX: Float,
    h: Float,
    phase: Float,
    count: Int,
    primary: Color,
    secondary: Color,
    isSwatch: Boolean,
) {
    for (i in 0 until count) {
        val t = (phase + i / count.toFloat()) % 1f
        val fx = originX + ((i * 0.37f + 0.11f) % 1f) * spanX + sin(t * 2f * PI.toFloat() + i) * (if (isSwatch) 2f else 6f)
        val fy = h * (0.94f - t * 0.78f)
        val alpha = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.65f
        val col = if (i % 2 == 0) primary else secondary
        drawCircle(
            color = col.copy(alpha = alpha),
            radius = if (isSwatch) 1.2f else if (i % 2 == 0) 2.7f else 1.9f,
            center = Offset(fx, fy),
        )
    }
}
