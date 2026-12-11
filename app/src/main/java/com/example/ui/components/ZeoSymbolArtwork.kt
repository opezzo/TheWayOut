package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Faithful vector/Canvas reproductions of the supplied Zeo Ranger Medallion & Zeo Crystal Insignia
 * references:
 * - Digit 1: Pink horizontal faceted oval
 * - Digit 2: Yellow two stacked horizontal rounded capsules
 * - Digit 3: Blue faceted triangle
 * - Digit 4: Green faceted horizontal rectangle
 * - Digit 5: Red faceted five-point star
 * - Gold Zeo Ranger symbol: Antique gold & obsidian inlaid geometric 王 ("King") glyph
 * - Zeo Crystal Insignia: Circular antique-gold medallion with diagonal X-ribs, corner notches,
 *   central ring + 5-point star, top inverted triangle, right rectangle, bottom double bars, left oval.
 */
@Composable
fun ZeoSymbolIcon(
    digit: Int,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    withMedallionFrame: Boolean = true,
    hollow: Boolean = false,
) {
    val label = when (digit) {
        1 -> "Pink Zeo Oval Symbol"
        2 -> "Yellow Zeo Double Bar Symbol"
        3 -> "Blue Zeo Triangle Symbol"
        4 -> "Green Zeo Rectangle Symbol"
        5 -> "Red Zeo Star Symbol"
        else -> "Zeo Symbol"
    }
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = label },
    ) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = minOf(this.size.width, this.size.height) * 0.46f

        if (withMedallionFrame) {
            drawAntiqueZeoMedallionBase(cx, cy, r)
        }

        val symR = if (withMedallionFrame) r * 0.64f else r * 0.90f
        drawZeoShape(digit = digit, cx = cx, cy = cy, r = symR, hollow = hollow)
    }
}

/**
 * Faithful reproduction of the Gold Zeo Ranger medallion symbol (geometric 王 "King" glyph
 * inlaid in obsidian/gold within a fluted antique-gold medallion disc).
 */
@Composable
fun GoldZeoSymbolIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    withMedallionFrame: Boolean = true,
    hollow: Boolean = false,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Gold Zeo Ranger Symbol" },
    ) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = minOf(this.size.width, this.size.height) * 0.46f
        drawGoldZeoCrestGlyph(
            cx = cx,
            cy = cy,
            radius = r,
            withMedallionFrame = withMedallionFrame,
            hollow = hollow,
        )
    }
}

/**
 * Reusable DrawScope helper to render the authentic Zeo Ranger symbol (digits 1–5) directly
 * onto battlefield monitors, consoles, switches, and boss arena stations.
 */
internal fun DrawScope.drawZeoSymbolGlyph(
    digit: Int,
    cx: Float,
    cy: Float,
    radius: Float,
    withMedallionFrame: Boolean = true,
    hollow: Boolean = false,
) {
    if (withMedallionFrame) {
        drawAntiqueZeoMedallionBase(cx, cy, radius)
    }
    val symR = if (withMedallionFrame) radius * 0.64f else radius * 0.90f
    drawZeoShape(digit = digit, cx = cx, cy = cy, r = symR, hollow = hollow)
}

/**
 * Reusable DrawScope helper to render the authentic Gold Zeo Ranger symbol (王) directly onto
 * wall-mounted facility monitors and resonating weapon pedestals.
 */
internal fun DrawScope.drawGoldZeoCrestGlyph(
    cx: Float,
    cy: Float,
    radius: Float,
    withMedallionFrame: Boolean = true,
    hollow: Boolean = false,
) {
    if (withMedallionFrame) {
        drawAntiqueZeoMedallionBase(cx, cy, radius)
    }

    val g = if (withMedallionFrame) radius * 0.66f else radius * 0.88f
    val goldHighlight = Color(0xFFFDE047)
    val goldMid = Color(0xFFD4AF37)
    val obsidianInlay = Color(0xFF14181F)
    val strokeW = (g * 0.16f).coerceAtLeast(2.0f)

    val kanjiPath = Path().apply {
        moveTo(cx - g * 0.78f, cy - g * 0.76f)
        lineTo(cx + g * 0.78f, cy - g * 0.76f)
        lineTo(cx + g * 0.60f, cy - g * 0.48f)
        lineTo(cx + g * 0.15f, cy - g * 0.48f)
        lineTo(cx + g * 0.15f, cy - g * 0.14f)
        lineTo(cx + g * 0.62f, cy - g * 0.14f)
        lineTo(cx + g * 0.52f, cy + g * 0.14f)
        lineTo(cx + g * 0.15f, cy + g * 0.14f)
        lineTo(cx + g * 0.15f, cy + g * 0.48f)
        lineTo(cx + g * 0.60f, cy + g * 0.48f)
        lineTo(cx + g * 0.78f, cy + g * 0.76f)
        lineTo(cx - g * 0.78f, cy + g * 0.76f)
        lineTo(cx - g * 0.60f, cy + g * 0.48f)
        lineTo(cx - g * 0.15f, cy + g * 0.48f)
        lineTo(cx - g * 0.15f, cy + g * 0.14f)
        lineTo(cx - g * 0.52f, cy + g * 0.14f)
        lineTo(cx - g * 0.62f, cy - g * 0.14f)
        lineTo(cx - g * 0.15f, cy - g * 0.14f)
        lineTo(cx - g * 0.15f, cy - g * 0.48f)
        lineTo(cx - g * 0.60f, cy - g * 0.48f)
        close()
    }

    if (hollow) {
        drawPath(
            path = kanjiPath,
            color = goldHighlight,
            style = Stroke(width = (strokeW * 0.65f).coerceAtLeast(1.6f), join = StrokeJoin.Miter),
        )
    } else {
        drawPath(path = kanjiPath, color = obsidianInlay)
        drawPath(
            path = kanjiPath,
            brush = Brush.linearGradient(
                colors = listOf(goldHighlight, goldMid, goldHighlight),
                start = Offset(cx - g, cy - g),
                end = Offset(cx + g, cy + g),
            ),
            style = Stroke(width = (strokeW * 0.55f).coerceAtLeast(1.6f), join = StrokeJoin.Miter),
        )
    }
}

/**
 * Faithful Canvas reproduction of the circular gold Zeo Crystal Master Medallion Insignia
 * (diagonal X-ribs, 4 quadrants with corner notches, central ring + 5-point star,
 * top downward triangle, right rectangle/square, bottom twin bars, left circle/oval).
 */
@Composable
fun ZeoCrystalInsigniaCanvas(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    unlocked: Boolean = true,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Zeo Crystal Insignia Medallion" },
    ) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = minOf(this.size.width, this.size.height) * 0.47f
        drawZeoCrystalInsigniaGlyph(cx = cx, cy = cy, radius = r, unlocked = unlocked)
    }
}

internal fun DrawScope.drawZeoCrystalInsigniaGlyph(
    cx: Float,
    cy: Float,
    radius: Float,
    unlocked: Boolean = true,
) {
        val r = radius

        val goldLight = if (unlocked) Color(0xFFFFF176) else Color(0xFF94A3B8)
        val goldMid = if (unlocked) Color(0xFFD9A326) else Color(0xFF64748B)
        val goldDark = if (unlocked) Color(0xFF784E0B) else Color(0xFF334155)

        // Outer metallic gold disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(goldLight, goldMid, goldDark),
                center = Offset(cx - r * 0.18f, cy - r * 0.18f),
                radius = r * 1.25f,
            ),
            radius = r,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = goldDark,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = (r * 0.06f).coerceAtLeast(1.5f)),
        )
        drawCircle(
            color = goldLight.copy(alpha = 0.85f),
            radius = r * 0.90f,
            center = Offset(cx, cy),
            style = Stroke(width = (r * 0.045f).coerceAtLeast(1.2f)),
        )

        val innerRingR = r * 0.40f
        val diagEnd = r * 0.64f
        val diagStart = innerRingR * 0.74f

        // Diagonal X-ribs
        val ribW = (r * 0.10f).coerceAtLeast(2.4f)
        listOf(
            Offset(-1f, -1f),
            Offset(1f, -1f),
            Offset(-1f, 1f),
            Offset(1f, 1f),
        ).forEach { dir ->
            drawLine(
                color = goldDark,
                start = Offset(cx + dir.x * diagStart, cy + dir.y * diagStart),
                end = Offset(cx + dir.x * diagEnd, cy + dir.y * diagEnd),
                strokeWidth = ribW + 2f,
                cap = StrokeCap.Butt,
            )
            drawLine(
                color = goldLight,
                start = Offset(cx + dir.x * diagStart, cy + dir.y * diagStart),
                end = Offset(cx + dir.x * diagEnd, cy + dir.y * diagEnd),
                strokeWidth = ribW * 0.65f,
                cap = StrokeCap.Butt,
            )
        }

        // Central ring + 5-point Star
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(goldMid, goldDark),
                center = Offset(cx, cy),
                radius = innerRingR,
            ),
            radius = innerRingR,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = goldLight,
            radius = innerRingR,
            center = Offset(cx, cy),
            style = Stroke(width = (r * 0.075f).coerceAtLeast(1.8f)),
        )

        val starPath = Path().apply {
            for (i in 0 until 10) {
                val rad = if (i % 2 == 0) innerRingR * 0.72f else innerRingR * 0.30f
                val ang = (-90.0 + i * 36.0) * PI / 180.0
                val sx = cx + (rad * cos(ang)).toFloat()
                val sy = cy + (rad * sin(ang)).toFloat()
                if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
            }
            close()
        }
        drawPath(starPath, color = goldLight)
        drawPath(starPath, color = goldDark, style = Stroke(width = 1.4f))

        // Top quadrant: downward-pointing Triangle
        val tri = Path().apply {
            moveTo(cx - r * 0.16f, cy - r * 0.78f)
            lineTo(cx + r * 0.16f, cy - r * 0.78f)
            lineTo(cx, cy - r * 0.50f)
            close()
        }
        drawPath(tri, color = goldLight)
        drawPath(tri, color = goldDark, style = Stroke(width = 1.4f))

        // Right quadrant: Square/Rectangle
        drawRect(
            color = goldLight,
            topLeft = Offset(cx + r * 0.53f, cy - r * 0.14f),
            size = Size(r * 0.27f, r * 0.27f),
        )
        drawRect(
            color = goldDark,
            topLeft = Offset(cx + r * 0.53f, cy - r * 0.14f),
            size = Size(r * 0.27f, r * 0.27f),
            style = Stroke(width = 1.4f),
        )

        // Bottom quadrant: Two stacked horizontal bars (=)
        listOf(cy + r * 0.55f, cy + r * 0.69f).forEach { barY ->
            drawRoundRect(
                color = goldLight,
                topLeft = Offset(cx - r * 0.18f, barY),
                size = Size(r * 0.36f, r * 0.08f),
                cornerRadius = CornerRadius(2f, 2f),
            )
            drawRoundRect(
                color = goldDark,
                topLeft = Offset(cx - r * 0.18f, barY),
                size = Size(r * 0.36f, r * 0.08f),
                cornerRadius = CornerRadius(2f, 2f),
                style = Stroke(width = 1.1f),
            )
        }

        // Left quadrant: Circle / Oval
        drawCircle(color = goldLight, radius = r * 0.14f, center = Offset(cx - r * 0.67f, cy))
        drawCircle(
            color = goldDark,
            radius = r * 0.14f,
            center = Offset(cx - r * 0.67f, cy),
            style = Stroke(width = 1.4f),
        )
}

private fun DrawScope.drawAntiqueZeoMedallionBase(cx: Float, cy: Float, r: Float) {
    val brassOuter = Color(0xFFB89B5E)
    val brassDark = Color(0xFF3E3320)
    val brassMid = Color(0xFF7A6338)

    // Fluted mechanical coin rim
    drawCircle(color = brassDark, radius = r * 1.04f, center = Offset(cx, cy))
    for (i in 0 until 24) {
        val a = i * (2.0 * PI / 24.0)
        val x1 = cx + (cos(a) * r * 0.90f).toFloat()
        val y1 = cy + (sin(a) * r * 0.90f).toFloat()
        val x2 = cx + (cos(a) * r * 1.02f).toFloat()
        val y2 = cy + (sin(a) * r * 1.02f).toFloat()
        drawLine(color = brassOuter, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = 1.4f)
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(brassMid, brassDark),
            center = Offset(cx - r * 0.15f, cy - r * 0.15f),
            radius = r * 0.95f,
        ),
        radius = r * 0.90f,
        center = Offset(cx, cy),
    )
    drawCircle(
        color = brassOuter,
        radius = r * 0.90f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.4f),
    )
}

private fun DrawScope.drawZeoShape(
    digit: Int,
    cx: Float,
    cy: Float,
    r: Float,
    hollow: Boolean,
) {
    val strokeWidth = (r * 0.22f).coerceAtLeast(2.0f)
    when (digit) {
        1 -> {
            // Pink horizontal oval
            val pinkMain = Color(0xFFEC4899)
            val pinkLight = Color(0xFFFF85C2)
            val ovalW = r * 1.88f
            val ovalH = r * 1.18f
            val topLeft = Offset(cx - ovalW * 0.5f, cy - ovalH * 0.5f)
            if (hollow) {
                drawOval(
                    color = pinkMain,
                    topLeft = topLeft,
                    size = Size(ovalW, ovalH),
                    style = Stroke(width = strokeWidth),
                )
            } else {
                drawOval(
                    brush = Brush.linearGradient(
                        colors = listOf(pinkLight, pinkMain, Color(0xFF9D174D)),
                        start = topLeft,
                        end = Offset(topLeft.x + ovalW, topLeft.y + ovalH),
                    ),
                    topLeft = topLeft,
                    size = Size(ovalW, ovalH),
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.72f),
                    topLeft = topLeft,
                    size = Size(ovalW, ovalH),
                    style = Stroke(width = 1.4f),
                )
            }
        }
        2 -> {
            // Yellow two rounded horizontal rectangles stacked
            val yellowMain = Color(0xFFFACC15)
            val yellowLight = Color(0xFFFEF08A)
            val barW = r * 1.82f
            val barH = r * 0.54f
            val gap = r * 0.26f
            val cr = CornerRadius(barH * 0.5f, barH * 0.5f)
            val offsets = listOf(
                Offset(cx - barW * 0.5f, cy - barH - gap * 0.5f),
                Offset(cx - barW * 0.5f, cy + gap * 0.5f),
            )
            offsets.forEach { tl ->
                if (hollow) {
                    drawRoundRect(
                        color = yellowMain,
                        topLeft = tl,
                        size = Size(barW, barH),
                        cornerRadius = cr,
                        style = Stroke(width = (strokeWidth * 0.75f).coerceAtLeast(1.8f)),
                    )
                } else {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(yellowLight, yellowMain, Color(0xFFCA8A04)),
                            start = tl,
                            end = Offset(tl.x + barW, tl.y + barH),
                        ),
                        topLeft = tl,
                        size = Size(barW, barH),
                        cornerRadius = cr,
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.72f),
                        topLeft = tl,
                        size = Size(barW, barH),
                        cornerRadius = cr,
                        style = Stroke(width = 1.3f),
                    )
                }
            }
        }
        3 -> {
            // Blue triangle
            val blueMain = Color(0xFF2563EB)
            val blueLight = Color(0xFF93C5FD)
            val tri = Path().apply {
                moveTo(cx, cy - r * 0.92f)
                lineTo(cx + r * 0.96f, cy + r * 0.76f)
                lineTo(cx - r * 0.96f, cy + r * 0.76f)
                close()
            }
            if (hollow) {
                drawPath(tri, color = blueMain, style = Stroke(width = strokeWidth, join = StrokeJoin.Miter))
            } else {
                drawPath(
                    tri,
                    brush = Brush.linearGradient(
                        colors = listOf(blueLight, blueMain, Color(0xFF1E3A8A)),
                        start = Offset(cx, cy - r),
                        end = Offset(cx + r, cy + r),
                    ),
                )
                drawPath(tri, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 1.4f))
            }
        }
        4 -> {
            // Green rectangle
            val greenMain = Color(0xFF16A34A)
            val greenLight = Color(0xFF86EFAC)
            val rectW = r * 1.80f
            val rectH = r * 1.18f
            val tl = Offset(cx - rectW * 0.5f, cy - rectH * 0.5f)
            if (hollow) {
                drawRect(
                    color = greenMain,
                    topLeft = tl,
                    size = Size(rectW, rectH),
                    style = Stroke(width = strokeWidth),
                )
            } else {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(greenLight, greenMain, Color(0xFF14532D)),
                        start = tl,
                        end = Offset(tl.x + rectW, tl.y + rectH),
                    ),
                    topLeft = tl,
                    size = Size(rectW, rectH),
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.75f),
                    topLeft = tl,
                    size = Size(rectW, rectH),
                    style = Stroke(width = 1.4f),
                )
            }
        }
        else -> {
            // Red five-point star
            val redMain = Color(0xFFDC2626)
            val redLight = Color(0xFFFCA5A5)
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r * 0.98f else r * 0.42f
                    val ang = (-90.0 + i * 36.0) * PI / 180.0
                    val sx = cx + (rad * cos(ang)).toFloat()
                    val sy = cy + (rad * sin(ang)).toFloat()
                    if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
                }
                close()
            }
            if (hollow) {
                drawPath(star, color = redMain, style = Stroke(width = (strokeWidth * 0.85f).coerceAtLeast(1.8f)))
            } else {
                drawPath(
                    star,
                    brush = Brush.radialGradient(
                        colors = listOf(redLight, redMain, Color(0xFF7F1D1D)),
                        center = Offset(cx, cy),
                        radius = r,
                    ),
                )
                drawPath(star, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 1.3f))
            }
        }
    }
}
