package com.example.ui.hd2d

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.RangerDef
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Full HD-2D Helmet Diorama artwork used on Ranger Roster Cards, Active Squad Cards,
 * Event Reward Dossiers, and Ranger Detail banners.
 * Combines a crisp 24x24 pixel-art Ranger helmet with volumetric HD-2D bloom,
 * subtle floor grid bounce light, floating Morphin motes, and an animated visor glint.
 */
@Composable
fun Hd2dRangerHelmetArtwork(
    rangerId: String,
    rangerName: String,
    fallbackDef: RangerDef? = null,
    locked: Boolean = false,
    animated: Boolean = true,
    compact: Boolean = false,
    suitFormId: String? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val spec = remember(rangerId, fallbackDef, suitFormId) {
        Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
    }
    val approvedSpec = remember(rangerId, suitFormId) {
        ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitFormId)
    }

    val shimmerPhase: Float
    val hoverWave: Float
    if (animated && !locked) {
        val transition = rememberInfiniteTransition(label = "hd2dHelmet_$rangerId")
        val s by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "visorGlint",
        )
        val h by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "helmetBob",
        )
        shimmerPhase = s
        hoverWave = h
    } else {
        shimmerPhase = 0.25f
        hoverWave = 0.5f
    }

    val effectivePalette = remember(spec, locked) {
        if (!locked) {
            spec.palette
        } else {
            spec.palette.copy(
                highlight = lerp(spec.palette.highlight, Color(0xFF6B7482), 0.72f),
                base = lerp(spec.palette.base, Color(0xFF424854), 0.75f),
                midShadow = lerp(spec.palette.midShadow, Color(0xFF282D36), 0.75f),
                deepShadow = Color(0xFF161920),
                trim = lerp(spec.palette.trim, Color(0xFF848D9B), 0.75f),
                trimHighlight = Color(0xFF9EA7B5),
                bloomAccent = Color(0xFF545E6E),
            )
        }
    }

    Box(
        modifier = modifier.semantics {
            contentDescription = if (locked) "$rangerName locked HD-2D helmet" else "$rangerName HD-2D helmet"
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. HD-2D Atmospheric Diorama Backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0E18),
                        lerp(ObsidianVoid, effectivePalette.bloomAccent, if (locked) 0.10f else 0.22f),
                        Color(0xFF080B12),
                    ),
                ),
            )

            // 2. Volumetric Radial Bloom Halo behind the pixel helmet
            val haloCenter = Offset(w * 0.5f, h * (if (compact) 0.50f else 0.45f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        effectivePalette.bloomAccent.copy(alpha = if (locked) 0.22f else 0.52f),
                        effectivePalette.trim.copy(alpha = if (locked) 0.06f else 0.16f),
                        Color.Transparent,
                    ),
                    center = haloCenter,
                    radius = min(w, h) * 0.58f,
                ),
                radius = min(w, h) * 0.58f,
                center = haloCenter,
            )

            // 3. Subtle 2.5D Morphin Grid Floor Lines (card diorama depth)
            if (!compact) {
                val floorY = h * 0.74f
                drawLine(
                    color = effectivePalette.bloomAccent.copy(alpha = 0.30f),
                    start = Offset(0f, floorY),
                    end = Offset(w, floorY),
                    strokeWidth = 1.5f,
                )
                for (i in 0..4) {
                    val x = w * (i / 4f)
                    drawLine(
                        color = MorphinGold.copy(alpha = 0.14f),
                        start = Offset(w * 0.5f + (x - w * 0.5f) * 0.42f, floorY),
                        end = Offset(x, h),
                        strokeWidth = 1.1f,
                    )
                }
                // Soft elliptical shadow on the diorama floor
                drawOval(
                    color = Color.Black.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.24f, h * 0.76f),
                    size = Size(w * 0.52f, h * 0.09f),
                )
            }

            // 4. Floating Helmet Portrait:
            //    - Approved Option B designs (35 Base Rangers + 9 Approved Alternate Suits) render their
            //      uniform 256x256 CPS-2 floating helmet bust PNG (zero shoulders, zero weapons, zero clipping).
            //    - Unapproved Rangers retain the procedural Option B floating helmet fallback until approved.
            val approvedBustRes = approvedSpec?.helmetBustDrawableRes
            val approvedBustBitmap = approvedBustRes?.let { ApprovedRangerBitmapStore.loadDrawable(it) }
            val minDim = min(w, h)
            val baseCell = (minDim * 0.84f / 24f).coerceAtLeast(1f)
            val bobOffsetPx = if (animated && !locked && !compact) sin(hoverWave * PI).toFloat() * (baseCell * 0.55f) else 0f
            val renderCenter = Offset(
                x = w * 0.50f,
                y = h * (if (compact) 0.50f else 0.44f) - bobOffsetPx,
            )

            if (approvedBustBitmap != null && approvedBustRes != null) {
                val bounds = ApprovedRangerArtworkRegistry.helmetBoundsFor(approvedBustRes)
                val targetHeightFraction = if (compact) 0.79f else 0.71f
                val maxWidthFraction = if (compact) 0.88f else 0.80f
                val normalizedScale = (targetHeightFraction / bounds.heightFraction.coerceAtLeast(0.45f))
                    .coerceAtMost(maxWidthFraction / bounds.widthFraction.coerceAtLeast(0.45f))
                val drawSidePx = minDim * normalizedScale
                val centerShiftX = (0.5f - bounds.centerXFraction) * drawSidePx
                val centerShiftY = (0.5f - bounds.centerYFraction) * drawSidePx

                drawApprovedPixelAsset(
                    bitmap = approvedBustBitmap,
                    centerX = renderCenter.x + centerShiftX,
                    centerY = renderCenter.y + centerShiftY,
                    drawWidthPx = drawSidePx,
                    drawHeightPx = drawSidePx,
                    alpha = if (locked) 0.62f else 1f,
                    colorFilter = if (locked) ApprovedRangerBitmapStore.lockedDesaturationFilter else null,
                )
                // Subtle animated arcade visor-gloss sparkle pulse for unlocked diorama cards
                if (animated && !locked && !compact) {
                    val glintAlpha = (sin(shimmerPhase * PI).toFloat().coerceIn(0f, 1f)) * 0.30f
                    if (glintAlpha > 0.04f) {
                        val glintSide = drawSidePx * 0.84f
                        val glintCenter = Offset(
                            x = renderCenter.x + glintSide * (0.14f + (shimmerPhase - 0.5f) * 0.14f),
                            y = renderCenter.y - glintSide * 0.04f,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = glintAlpha),
                                    effectivePalette.highlight.copy(alpha = glintAlpha * 0.45f),
                                    Color.Transparent,
                                ),
                                center = glintCenter,
                                radius = glintSide * 0.18f,
                            ),
                            radius = glintSide * 0.18f,
                            center = glintCenter,
                        )
                    }
                }
            } else {
                // OptionBRangerChibiRenderer renders a 64x64 oval bust (~72% height, ~74% width).
                // Scale slightly larger so procedural helmets visually match normalized approved busts.
                val proceduralSidePx = minDim * (if (compact) 1.06f else 0.94f)
                val glintBucket = if (animated && !locked) ((shimmerPhase * 4f).toInt().coerceIn(0, 3)) else 1
                val helmetKey = "optB_h64_front:${spec.rangerId}:${spec.suitFormId ?: "std"}:${if (locked) 1 else 0}:$glintBucket"
                val helmetBitmap = OptionBSpriteBitmapCache.getOrRender(helmetKey) {
                    OptionBRangerChibiRenderer.renderHelmetPortraitCanvas(
                        spec = spec,
                        locked = locked,
                        glintPhase = glintBucket / 4f,
                    )
                }
                drawOptionBPixelBitmap(
                    bitmap = helmetBitmap,
                    center = renderCenter,
                    drawWidthPx = proceduralSidePx,
                    drawHeightPx = proceduralSidePx,
                    alpha = if (locked) 0.62f else 1f,
                    colorFilter = if (locked) ApprovedRangerBitmapStore.lockedDesaturationFilter else null,
                )
            }
            val cell = baseCell

            // 5. Floating HD-2D Pixel Motes (ambient Morphin energy dust)
            if (!compact && !locked) {
                val moteSize = (cell * 0.75f).coerceIn(2f, 5f)
                val motes = listOf(
                    Triple(0.16f, 0.28f, 0.0f),
                    Triple(0.84f, 0.24f, 0.35f),
                    Triple(0.20f, 0.66f, 0.70f),
                    Triple(0.82f, 0.60f, 0.50f),
                )
                motes.forEach { (fx, fy, offset) ->
                    val phase = (shimmerPhase + offset) % 1f
                    val lift = phase * h * 0.12f
                    val alpha = sin(phase * PI).toFloat().coerceIn(0f, 1f) * 0.75f
                    drawRect(
                        color = if (offset > 0.4f) MorphinGold.copy(alpha = alpha) else effectivePalette.highlight.copy(alpha = alpha),
                        topLeft = Offset(w * fx, h * fy - lift),
                        size = Size(moteSize, moteSize),
                    )
                }
            }
        }

        if (locked) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "$rangerName locked",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(if (compact) 18.dp else 28.dp),
            )
        }
    }
}

