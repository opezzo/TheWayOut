package com.example.combat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.UltimateCinematicStage
import com.example.combat.vfx.VfxPaletteTokens
import com.example.combat.vfx.VfxSpriteSheetRef
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.pixel.PixelUltimateCinematicBackdropRenderer
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.model.UltimateCinematicStyle
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.theme.MorphinGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Full-screen animated Ultimate Cinematic overlay triggered when a Ranger with a
 * Level 50 Signature Weapon reaches 100 Ultimate Energy and unleashes their Ultimate Attack.
 *
 * Strictly follows the Master Combat VFX Framework (HD Pixel Art with Cinematic Lighting):
 * - Plays the registered Ultimate's bundled HD pixel-art PNG sprite sheet (`FilterQuality.None`)
 *   dynamically sized to the viewport and cleared from top/bottom cinematic UI banners.
 * - Uses crisp pixel-snapped stepped rays, `#05070C` ink outlines, stepped highlight cores,
 *   and controlled localized bloom aligned with the 8 [UltimateCinematicStage]s.
 * - Triggers the Ranger's [HdRangerAnimState.ULTIMATE_ABILITY] animation when available.
 */
@Composable
fun UltimateCinematicOverlay(
    cinematic: UltimateCinematicState,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val progress = remember(cinematic.id) { Animatable(0f) }
    val registeredUltSpec = remember(cinematic.cinematicStyle) {
        CombatVfxRegistry.getById("vfx_ult_${cinematic.cinematicStyle.name.lowercase()}")
    }
    val ultSheetBitmap = remember(context, registeredUltSpec?.spriteSheet?.drawableResName) {
        val resName = registeredUltSpec?.spriteSheet?.drawableResName
        if (!resName.isNullOrBlank()) VfxSpriteSheetStore.resolve(context, resName) else null
    }
    val backdropBuffer = remember(cinematic.id) { PixelVfxBuffer(160, 90) }
    val totalDurationMs = registeredUltSpec?.timing?.totalDurationMs?.toInt() ?: 1600

    LaunchedEffect(cinematic.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = totalDurationMs, easing = LinearEasing),
        )
    }

    val p = progress.value
    val activeStage = UltimateCinematicStage.at(p)
    val fadeEnvelope = when {
        p < 0.10f -> p / 0.10f
        p > 0.88f -> ((1f - p) / 0.12f).coerceIn(0f, 1f)
        else -> 1f
    }
    val rangerScale = 0.88f + (0.20f * FastOutSlowInEasing.transform(p.coerceIn(0f, 0.55f) / 0.55f))
    val flashCap = (registeredUltSpec?.lightingConfig?.screenFlashCapAlpha ?: 0.44f).coerceAtMost(0.46f)
    val flashAlpha = when (activeStage) {
        UltimateCinematicStage.CLIMACTIC_IMPACT -> (1f - ((p - 0.68f) / 0.14f)).coerceIn(0f, 1f) * flashCap
        UltimateCinematicStage.ACTIVATION_FLASH -> (1f - (p / 0.10f)).coerceIn(0f, 1f) * (flashCap * 0.42f)
        else -> 0f
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .alpha(fadeEnvelope)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        cinematic.primaryColor.copy(alpha = 0.38f),
                        Color(0xFF060914).copy(alpha = 0.96f),
                        Color(0xFF02040A),
                    ),
                ),
            )
            .testTag("ultimate_cinematic_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        val heroPreviewSize = (minOf(maxWidth.value, maxHeight.value) * 0.46f).coerceIn(156f, 236f).dp

        // Dynamic Full-Screen HD Pixel-Art VFX Backdrop & Bundled Ultimate Sprite Sheet
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawHdPixelUltimateBackdrop(
                style = cinematic.cinematicStyle,
                primary = cinematic.primaryColor,
                accent = cinematic.accentColor,
                progress = p,
                stage = activeStage,
                sheetBitmap = ultSheetBitmap,
                sheetRef = registeredUltSpec?.spriteSheet,
                pixelBuffer = backdropBuffer,
                context = context,
                rangerId = cinematic.rangerId,
                suitFormId = cinematic.suitFormId,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Role & Signature Weapon Crest
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = cinematic.primaryColor.copy(alpha = 0.25f),
                    modifier = Modifier.border(
                        1.5.dp,
                        MorphinGold.copy(alpha = 0.85f),
                        RoundedCornerShape(999.dp),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Ultimate",
                            tint = MorphinGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "LV.50 ULTIMATE • ${cinematic.role.label.uppercase()}",
                            color = MorphinGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${cinematic.rangerName.uppercase()}  •  ${cinematic.weaponName.uppercase()}",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                )
            }

            // Center Heroic Ranger Focus (plays HD Ultimate Animation when available)
            Box(
                modifier = Modifier
                    .size(heroPreviewSize)
                    .scale(rangerScale),
                contentAlignment = Alignment.Center,
            ) {
                Hd2dRangerSpritePreview(
                    rangerId = cinematic.rangerId,
                    rangerName = cinematic.rangerName,
                    suitFormId = cinematic.suitFormId,
                    equippedAlternateWeaponId = cinematic.equippedAlternateWeaponId,
                    animCategory = RangerAnimCategory.SIGNATURE_ATTACK,
                    hdRangerAnimState = HdRangerAnimState.ULTIMATE_ABILITY,
                    interactiveTapFlourish = false,
                    showPedestal = false,
                    modifier = Modifier.size(heroPreviewSize * 0.95f),
                )
            }

            // Bottom Ultimate Title & Tagline Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xCC070D1D),
                                Color(0xE60B152C),
                                Color(0xCC070D1D),
                                Color.Transparent,
                            ),
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                cinematic.primaryColor.copy(alpha = 0.8f),
                                MorphinGold,
                                cinematic.primaryColor.copy(alpha = 0.8f),
                                Color.Transparent,
                            ),
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = cinematic.ultimateName.uppercase(),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp,
                        textAlign = TextAlign.Center,
                    )
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = cinematic.tagline,
                    color = MorphinGold.copy(alpha = 0.92f),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Peak impact localized radial flash overlay (capped so title remains legible)
        if (flashAlpha > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = flashAlpha),
                            cinematic.primaryColor.copy(alpha = flashAlpha * 0.45f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.48f),
                        radius = size.minDimension * 0.68f,
                    ),
                    radius = size.minDimension * 0.68f,
                    center = Offset(size.width * 0.5f, size.height * 0.48f),
                )
            }
        }
    }
}

private fun DrawScope.drawHdPixelUltimateBackdrop(
    style: UltimateCinematicStyle,
    primary: Color,
    accent: Color,
    progress: Float,
    stage: UltimateCinematicStage,
    sheetBitmap: ImageBitmap?,
    sheetRef: VfxSpriteSheetRef?,
    pixelBuffer: PixelVfxBuffer? = null,
    context: android.content.Context? = null,
    rangerId: String? = null,
    suitFormId: String? = null,
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.48f
    val safeSpan = min(size.width, size.height)
    val px = (safeSpan / 92f).coerceIn(3.0f, 6.5f)
    val maxR = safeSpan * 0.52f

    // 1. Controlled localized radial energy bloom behind the Ranger focus
    val bloomScale = when (stage) {
        UltimateCinematicStage.CLIMACTIC_IMPACT,
        UltimateCinematicStage.ATTACK_EXECUTION,
        -> 1.18f
        else -> 0.92f
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                primary.copy(alpha = 0.40f),
                accent.copy(alpha = 0.16f),
                Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = maxR * bloomScale,
        ),
        radius = maxR * bloomScale,
        center = Offset(cx, cy),
    )

    // 2. PixelVfxEngine stepped radial rays & 16-frame 96x96 HD VFX sheets (with uniform aspect ratio)
    var renderedViaPixelBuffer = false
    if (pixelBuffer != null) {
        try {
            val maxDim = maxOf(size.width, size.height).coerceAtLeast(1f)
            val bufScale = (288f / maxDim).coerceIn(0.10f, 0.45f)
            val targetBufW = (size.width * bufScale).roundToInt().coerceAtLeast(64)
            val targetBufH = (size.height * bufScale).roundToInt().coerceAtLeast(64)
            if (pixelBuffer.width != targetBufW || pixelBuffer.height != targetBufH) {
                pixelBuffer.resize(targetBufW, targetBufH)
            }
            val primArgb = android.graphics.Color.argb(
                (primary.alpha * 255).toInt(),
                (primary.red * 255).toInt(),
                (primary.green * 255).toInt(),
                (primary.blue * 255).toInt(),
            )
            val accArgb = android.graphics.Color.argb(
                (accent.alpha * 255).toInt(),
                (accent.red * 255).toInt(),
                (accent.green * 255).toInt(),
                (accent.blue * 255).toInt(),
            )
            PixelUltimateCinematicBackdropRenderer.renderBackdrop(
                buffer = pixelBuffer,
                style = style,
                primaryColor = primArgb,
                accentColor = accArgb,
                progress = progress,
                stage = stage,
                context = context,
                rangerId = rangerId,
                suitFormId = suitFormId,
            )
            val img = pixelBuffer.updateBitmap()
            drawImage(
                image = img,
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
                filterQuality = FilterQuality.None,
            )
            renderedViaPixelBuffer = true
        } catch (_: Exception) {
            renderedViaPixelBuffer = false
        }
    }

    if (!renderedViaPixelBuffer) {
        val rayCount = when (style) {
            UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION -> 20
            UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION, UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL -> 14
            else -> 16
        }
        for (i in 0 until rayCount) {
            val angle = (i.toFloat() / rayCount) * 2f * PI.toFloat() + progress * 1.15f
            val innerR = maxR * (0.24f + 0.06f * sin(progress * 8f + i))
            val outerR = maxR * (0.72f + 0.28f * ((progress * 2f + i * 0.11f) % 1f))
            val sx = floor((cx + cos(angle) * innerR) / px) * px
            val sy = floor((cy + sin(angle) * innerR) / px) * px
            val ex = floor((cx + cos(angle) * outerR) / px) * px
            val ey = floor((cy + sin(angle) * outerR) / px) * px
            val col = if (i % 2 == 0) primary.copy(alpha = 0.42f) else MorphinGold.copy(alpha = 0.34f)
            drawLine(
                color = VfxPaletteTokens.InkOutline.copy(alpha = 0.55f),
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = px * (if (i % 3 == 0) 2.4f else 1.5f),
                cap = StrokeCap.Square,
            )
            drawLine(
                color = col,
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = px * (if (i % 3 == 0) 1.4f else 0.85f),
                cap = StrokeCap.Square,
            )
        }
    }

    // 3. Fallback Bundled HD Pixel-Art Ultimate Sprite Sheet when PixelVfxBuffer composite is unavailable
    if ((!renderedViaPixelBuffer || context == null) && sheetBitmap != null && sheetRef != null && progress >= 0.14f) {
        val sheetP = ((progress - 0.14f) / 0.78f).coerceIn(0f, 1f)
        val cols = sheetRef.columns.coerceAtLeast(1)
        val rows = sheetRef.rows.coerceAtLeast(1)
        val frameIdx = (sheetP * sheetRef.frameCount).toInt().coerceIn(0, (sheetRef.frameCount - 1).coerceAtLeast(0))
        val col = frameIdx % cols
        val row = (frameIdx / cols).coerceAtMost(rows - 1)
        val srcW = (sheetBitmap.width / cols).coerceAtLeast(1)
        val srcH = (sheetBitmap.height / rows).coerceAtLeast(1)

        val aspect = srcW.toFloat() / srcH.toFloat()
        val major = (safeSpan * (0.64f + 0.14f * sheetP)).coerceAtMost(size.height * 0.58f)
        val dstW = (if (aspect >= 1f) major else major * aspect).roundToInt().coerceAtLeast(64)
        val dstH = (if (aspect >= 1f) major / aspect else major).roundToInt().coerceAtLeast(64)
        val dstLeft = (cx - dstW * sheetRef.originNormalized.x).roundToInt()
        val dstTop = (cy - dstH * sheetRef.originNormalized.y).roundToInt()
        val sheetAlpha = if (progress > 0.82f) ((1f - progress) / 0.18f).coerceIn(0f, 1f) else 0.92f

        drawImage(
            image = sheetBitmap,
            srcOffset = IntOffset(col * srcW, row * srcH),
            srcSize = IntSize(srcW, srcH),
            dstOffset = IntOffset(dstLeft, dstTop),
            dstSize = IntSize(dstW, dstH),
            alpha = sheetAlpha,
            filterQuality = FilterQuality.None,
        )
    }

    // 4. Fallback Style-Distinct Foreground Accent Clusters when PixelVfxBuffer was unavailable
    if (!renderedViaPixelBuffer) {
        val safeBandTop = size.height * 0.22f
        val safeBandBottom = size.height * 0.76f
        when (style) {
            UltimateCinematicStyle.CYBER_JUDGMENT_LOCK, UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE -> {
                val beamH = (safeSpan * (0.045f + 0.085f * progress)).coerceAtMost(safeSpan * 0.14f)
                val snapY = floor((cy - beamH * 0.5f) / px) * px
                drawRect(VfxPaletteTokens.InkOutline.copy(alpha = 0.72f), Offset(0f, snapY - px), Size(size.width, beamH + px * 2f))
                drawRect(primary.copy(alpha = 0.55f), Offset(0f, snapY), Size(size.width, beamH))
                drawRect(Color.White.copy(alpha = 0.78f), Offset(0f, floor((cy - px) / px) * px), Size(size.width, px * 2f))
            }

            UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION, UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE -> {
                for (s in 0 until 5) {
                    val t = ((progress * 2.0f) - s * 0.14f).coerceIn(0f, 1f)
                    if (t in 0.05f..0.95f) {
                        val yStart = (safeBandTop + (safeBandBottom - safeBandTop) * ((s * 0.23f) % 1f))
                        val yEnd = safeBandBottom - (yStart - safeBandTop)
                        val xStart = size.width * 0.12f
                        val xEnd = xStart + (size.width * 0.76f) * t
                        val alpha = (1f - t) * 0.88f
                        drawLine(VfxPaletteTokens.InkOutline.copy(alpha = alpha * 0.8f), Offset(xStart, yStart), Offset(xEnd, yStart + (yEnd - yStart) * t), strokeWidth = px * 2.4f, cap = StrokeCap.Square)
                        drawLine((if (s % 2 == 0) Color.White else primary).copy(alpha = alpha), Offset(xStart, yStart), Offset(xEnd, yStart + (yEnd - yStart) * t), strokeWidth = px * 1.1f, cap = StrokeCap.Square)
                    }
                }
            }

            else -> {
                for (i in 0 until 12) {
                    val a = (i * 30.0 + progress * 165.0) * PI / 180.0
                    val dist = maxR * (0.44f + (i % 3) * 0.13f + progress * 0.14f)
                    val sx = floor((cx + cos(a).toFloat() * dist) / px) * px
                    val sy = floor((cy + sin(a).toFloat() * dist).coerceIn(safeBandTop, safeBandBottom) / px) * px
                    val col = if (i % 3 == 0) Color.White else if (i % 2 == 0) MorphinGold else primary
                    drawRect(VfxPaletteTokens.InkOutline.copy(alpha = 0.80f), Offset(sx - px * 0.4f, sy - px * 0.4f), Size(px * 2.1f, px * 2.1f))
                    drawRect(col.copy(alpha = 0.90f), Offset(sx, sy), Size(px * 1.25f, px * 1.25f))
                }
            }
        }
    }
}
