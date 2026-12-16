package com.example.ui.presentation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.combat.vfx.VfxPaletteTokens
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.anim.drawHdAnimatedSpriteFrame
import com.example.ui.hd2d.anim.drawHdSpriteVfxCue
import com.example.ui.hd2d.anim.drawRangerChoreographyVfxCue
import com.example.ui.presentation.PresentationEnvironmentComposer.drawPresentationEnvironmentLayers
import com.example.ui.theme.ObsidianVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Shared 9-Layer HD Pixel-Art Living Graphic Novel Scene Compositor.
 *
 * Used across Levels 2, 3, and 4 (and upgraded Campaign / Machine Moon Base overlays) to render:
 * 1. Camera zoom / pan / impact shake transform
 * 2. Authentic gameplay environment backdrop (`FilterQuality.None` pixel-crisp)
 * 3. Shared living environment ambient midground + presentation-only Machine Moon Base machinery
 * 4. Dramatic volumetric lighting, horizon glow, and atmospheric particles
 * 5. Ground contact spotlight & rim shadow
 * 6. Secondary subject (e.g., Signature Weapon or ally) via 4-tier fallback resolver
 * 7. Primary subject via live `HdSpriteAnimController` + `HdSpriteAtlasStore` (`FilterQuality.None`,
 *    fixed `HdPivotPoint`, uniform non-Auric sizing), approved static artwork, or safe emblem
 * 8. Character-attached & scene-timed pixel-art VFX beats (100% isolated from `CombatVfxManager`)
 * 9. Graphic-novel `#05070C` ink vignette & dramatic frame accents
 */
@Composable
fun LivingGraphicNovelSceneCanvas(
    scene: PresentationSceneBeat,
    sceneElapsedMs: Long,
    totalElapsedMs: Long,
    normalizedProgress: Float,
    modifier: Modifier = Modifier,
    showLetterboxInkFrame: Boolean = true,
    stageVerticalSafeBand: Pair<Float, Float> = 0.0f to 1.0f,
) {
    val context = LocalContext.current
    val clockSec = (totalElapsedMs / 1000f).coerceAtLeast(0f)

    // Ensure HdSpriteAtlasStore is initialized whenever a Compose Context is available
    remember(context) {
        HdSpriteAtlasStore.init(context)
        true
    }

    // Only tick environment layout resolution at 6Hz for animated MMB machinery; static backdrops avoid per-frame churn
    val mmbClockBucket = if (scene.environment.machineMoonBaseFloor != null) (clockSec * 6f).toInt() else 0
    val resolvedEnv = remember(scene.environment, mmbClockBucket) {
        PresentationEnvironmentComposer.resolveEnvironment(
            directive = scene.environment,
            presentationClockSec = clockSec,
        )
    }

    // Cache LivingEnvironmentController per environment ID and step incrementally rather than replaying from 0 on each frame
    val livingController = remember(resolvedEnv.spec.id) {
        com.example.combat.battlefield.living.LivingEnvironmentController(resolvedEnv.spec.id)
    }
    val lastClockRef = remember(resolvedEnv.spec.id) { floatArrayOf(0f) }

    val primaryAsset = remember(scene.primarySubject, scene.preferredAnimStateKey) {
        scene.primarySubject?.let {
            PresentationAssetResolver.resolve(it, scene.preferredAnimStateKey)
        }
    }
    val secondaryAsset = remember(scene.secondarySubject) {
        scene.secondarySubject?.let {
            PresentationAssetResolver.resolve(it)
        }
    }
    val ensembleAssets = remember(scene.ensembleSubjects, scene.preferredAnimStateKey) {
        scene.ensembleSubjects.map { subject ->
            PresentationAssetResolver.resolve(subject, subject.preferredAnimStateKey ?: scene.preferredAnimStateKey)
        }
    }

    val backdropBitmap = rememberCrispDrawableBitmap(resolvedEnv.spec.backdropResId)
    val primaryStaticBitmap = rememberCrispDrawableBitmap(primaryAsset?.staticDrawableRes ?: 0)
    val secondaryStaticBitmap = rememberCrispDrawableBitmap(secondaryAsset?.staticDrawableRes ?: 0)
    val ensembleStaticBitmaps = remember(ensembleAssets, context) {
        ensembleAssets.map { asset ->
            decodeCrispDrawableBitmap(context, asset.staticDrawableRes)
        }
    }

    val safeTopFrac = stageVerticalSafeBand.first.coerceIn(0f, 0.85f)
    val safeBottomFrac = stageVerticalSafeBand.second.coerceIn((safeTopFrac + 0.15f).coerceAtMost(1f), 1f)

    Box(
        modifier = modifier
            .background(ObsidianVoid)
            .testTag("lgn_scene_canvas"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val prevClock = lastClockRef[0]
            val dt = if (clockSec >= prevClock) (clockSec - prevClock).coerceAtMost(0.05f) else 0.016f
            if (dt > 0.0005f) {
                livingController.advanceFrame(realDeltaSec = dt, combatSpeedMultiplier = 1, isIntenseCombat = false)
                lastClockRef[0] = clockSec
            }

            val t = normalizedProgress.coerceIn(0f, 1f)
            val smoothT = t * t * (3f - 2f * t)
            val cam = scene.camera
            val zoom = lerp(cam.startZoom, cam.endZoom, smoothT).coerceIn(0.85f, 1.35f)
            val panX = lerp(cam.startPanX, cam.endPanX, smoothT) * size.width
            val panY = lerp(cam.startPanY, cam.endPanY, smoothT) * size.height
            val shakeAmp = cam.shakeIntensity.coerceIn(0f, 1f) * (1f - t * 0.65f) * 5.5f
            val shakeX = if (shakeAmp > 0.1f) sin(clockSec * 42f) * shakeAmp else 0f
            val shakeY = if (shakeAmp > 0.1f) cos(clockSec * 37f) * shakeAmp * 0.7f else 0f

            withTransform({
                scale(scaleX = zoom, scaleY = zoom, pivot = Offset(size.width * 0.5f, size.height * 0.5f))
                translate(left = panX + shakeX, top = panY + shakeY)
            }) {
                // Layer 1 & 2: Authentic Gameplay Environment Backdrop (pixel-exact FilterQuality.None)
                drawEnvironmentBackdrop(
                    bitmap = backdropBitmap,
                    skyZenith = resolvedEnv.spec.skyZenithColor,
                    horizonGlow = resolvedEnv.spec.horizonGlowColor,
                    groundNear = resolvedEnv.spec.groundNearColor,
                )

                // Layer 3 & 4: Shared Living Environment Midground + Presentation-Only MMB Machinery + Lighting
                drawPresentationEnvironmentLayers(
                    resolvedEnv = resolvedEnv,
                    clockSec = clockSec,
                    lightingTint = scene.environment.lightingTint,
                    lightingIntensity = scene.environment.lightingIntensity,
                    panOffsetPx = panX * 0.35f,
                    cachedLivingController = livingController,
                )

                val drawContactShadow = !resolvedEnv.spec.isZeroGravitySpaceOrSky

                // Layer 5, 6 & 7: Coordinated Multi-Ranger Ensemble Formation OR Secondary + Primary Subject
                if (ensembleAssets.isNotEmpty()) {
                    val depthSortedIndices = ensembleAssets.indices.sortedBy { ensembleAssets[it].subject.stageGroundY }
                    depthSortedIndices.forEach { idx ->
                        val asset = ensembleAssets[idx]
                        val slotScale = (scene.ensembleScaleMultipliers.getOrNull(idx) ?: 0.72f).coerceIn(0.42f, 1.05f)
                        val phaseOffset = scene.ensemblePhaseOffsetsMs.getOrNull(idx) ?: 0L
                        drawResolvedPresentationSubject(
                            asset = asset,
                            staticBitmap = ensembleStaticBitmaps.getOrNull(idx),
                            sceneElapsedMs = sceneElapsedMs + phaseOffset,
                            clockSec = clockSec + (phaseOffset / 1000f),
                            normalizedProgress = t,
                            isSecondary = false,
                            scaleMultiplier = slotScale,
                            safeTopFrac = safeTopFrac,
                            safeBottomFrac = safeBottomFrac,
                            drawContactShadow = drawContactShadow,
                        )
                    }
                } else {
                    secondaryAsset?.let { asset ->
                        drawResolvedPresentationSubject(
                            asset = asset,
                            staticBitmap = secondaryStaticBitmap,
                            sceneElapsedMs = sceneElapsedMs,
                            clockSec = clockSec,
                            normalizedProgress = t,
                            isSecondary = true,
                            safeTopFrac = safeTopFrac,
                            safeBottomFrac = safeBottomFrac,
                            drawContactShadow = drawContactShadow,
                        )
                    }

                    primaryAsset?.let { asset ->
                        drawResolvedPresentationSubject(
                            asset = asset,
                            staticBitmap = primaryStaticBitmap,
                            sceneElapsedMs = sceneElapsedMs,
                            clockSec = clockSec,
                            normalizedProgress = t,
                            isSecondary = false,
                            safeTopFrac = safeTopFrac,
                            safeBottomFrac = safeBottomFrac,
                            drawContactShadow = drawContactShadow,
                        )
                    }
                }

                // Layer 8: Scene-Timed Presentation-Owned VFX Beats (100% isolated from CombatVfxManager)
                val bandHeightPx = (safeBottomFrac - safeTopFrac) * size.height
                val vfxAnchorX = (primaryAsset?.subject?.stageAnchorX ?: 0.50f) * size.width
                val vfxAnchorY = if (safeTopFrac > 0.01f || safeBottomFrac < 0.99f) {
                    (safeTopFrac + (safeBottomFrac - safeTopFrac) * 0.50f) * size.height
                } else {
                    (primaryAsset?.subject?.stageGroundY ?: 0.80f) * size.height - size.height * 0.24f
                }
                val vfxScaleRef = min(size.width, bandHeightPx.coerceAtLeast(size.height * 0.35f)) * 0.58f
                scene.vfxBeats.forEach { beat ->
                    if (t in beat.startFraction..beat.endFraction) {
                        val span = (beat.endFraction - beat.startFraction).coerceAtLeast(0.01f)
                        val beatPhase = ((t - beat.startFraction) / span).coerceIn(0f, 1f)
                        val envelope = sin(beatPhase * PI).toFloat().coerceIn(0.25f, 1f)
                        drawRangerChoreographyVfxCue(
                            cue = beat.cueType,
                            anchor = Offset(vfxAnchorX, vfxAnchorY),
                            drawWidthPx = vfxScaleRef,
                            primaryColor = beat.primaryColor,
                            accentColor = beat.accentColor,
                            intensity = beat.intensity * envelope,
                            phase = beatPhase,
                        )
                    }
                }
            }

            // Layer 9: Graphic-Novel Ink Vignette & Crisp Border Accents
            drawGraphicNovelInkOverlay(
                accentColor = scene.accentColor,
                showLetterbox = showLetterboxInkFrame,
            )
        }
    }
}

private fun decodeCrispDrawableBitmap(
    context: android.content.Context,
    @DrawableRes drawableRes: Int,
): ImageBitmap? {
    if (drawableRes == 0) return null
    return runCatching {
        val opts = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        BitmapFactory.decodeResource(context.resources, drawableRes, opts)?.asImageBitmap()
    }.getOrNull()
}

@Composable
private fun rememberCrispDrawableBitmap(@DrawableRes drawableRes: Int): ImageBitmap? {
    val context = LocalContext.current
    return remember(drawableRes, context) {
        decodeCrispDrawableBitmap(context, drawableRes)
    }
}

private fun DrawScope.drawEnvironmentBackdrop(
    bitmap: ImageBitmap?,
    skyZenith: Color,
    horizonGlow: Color,
    groundNear: Color,
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(skyZenith, horizonGlow.copy(alpha = 0.55f), groundNear),
        ),
    )
    if (bitmap == null || bitmap.width <= 0 || bitmap.height <= 0) return

    val canvasRatio = size.width / size.height.coerceAtLeast(1f)
    val bmpRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
    val (dstW, dstH) = if (bmpRatio > canvasRatio) {
        val h = size.height
        (h * bmpRatio) to h
    } else {
        val w = size.width
        w to (w / bmpRatio)
    }
    val dstLeft = ((size.width - dstW) * 0.5f).roundToInt()
    val dstTop = ((size.height - dstH) * 0.5f).roundToInt()

    drawImage(
        image = bitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bitmap.width, bitmap.height),
        dstOffset = IntOffset(dstLeft, dstTop),
        dstSize = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1)),
        filterQuality = FilterQuality.None,
    )
}

private fun DrawScope.drawResolvedPresentationSubject(
    asset: ResolvedPresentationAsset,
    staticBitmap: ImageBitmap?,
    sceneElapsedMs: Long,
    clockSec: Float,
    normalizedProgress: Float,
    isSecondary: Boolean,
    scaleMultiplier: Float = 1.0f,
    safeTopFrac: Float = 0.0f,
    safeBottomFrac: Float = 1.0f,
    drawContactShadow: Boolean = true,
) {
    val anchorX = size.width * asset.subject.stageAnchorX
    val isBandConstrained = safeTopFrac > 0.01f || safeBottomFrac < 0.99f
    val bandHeightPx = (safeBottomFrac - safeTopFrac) * size.height
    val groundY = if (isBandConstrained) {
        size.height * (safeBottomFrac - (safeBottomFrac - safeTopFrac) * 0.06f)
    } else {
        size.height * asset.subject.stageGroundY
    }
    val entranceEase = ((normalizedProgress * 4.5f).coerceIn(0f, 1f)).let { p -> 1f - (1f - p) * (1f - p) }
    val slideOffsetPx = (1f - entranceEase) * (if (isSecondary) 22f else -18f)
    val groundCenter = Offset(anchorX + slideOffsetPx, groundY)

    // Uniform base footprint respecting Auric oversized scale, uniform non-Auric sizing,
    // ensemble scale multiplier, and the unobstructed vertical stage band so dialogue NEVER overlaps subjects.
    val maxBandFootprint = if (isBandConstrained) bandHeightPx * 0.84f else size.height * 0.68f
    val maxWidthFootprint = if (isSecondary) size.width * 0.44f else size.width * 0.54f
    val baseFootprint = min(maxWidthFootprint, maxBandFootprint) * (if (isSecondary) 0.78f else 1.0f) * scaleMultiplier
    val drawW = baseFootprint * asset.drawScaleX
    val drawH = baseFootprint * asset.drawScaleY

    // Ground spotlight & soft contact shadow (omitted in zero-gravity space/sky vistas)
    if (drawContactShadow) {
        drawOval(
            color = VfxPaletteTokens.InkOutline.copy(alpha = 0.54f * entranceEase),
            topLeft = Offset(groundCenter.x - drawW * 0.34f, groundCenter.y - drawH * 0.05f),
            size = Size(drawW * 0.68f, drawH * 0.11f),
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                asset.accentColor.copy(alpha = 0.30f * entranceEase),
                Color.Transparent,
            ),
            center = Offset(groundCenter.x, groundCenter.y - drawH * 0.35f),
            radius = drawW * 0.65f,
        ),
        radius = drawW * 0.65f,
        center = Offset(groundCenter.x, groundCenter.y - drawH * 0.35f),
    )

    // Tier 1 & Tier 2: Live Sprite-Sheet Animation Package
    val pkg = asset.animPackage
    val stateKey = asset.resolvedStateKey
    if (pkg != null && !stateKey.isNullOrBlank()) {
        val sequence = pkg.sequenceFor(stateKey)
        val atlasBitmap = HdSpriteAtlasStore.loadAtlas(sequence.atlas.drawableRes)
        if (atlasBitmap != null) {
            val totalMs = sequence.totalDurationMs.toFloat().coerceAtLeast(1f)
            val rawPhase = sceneElapsedMs.toFloat() / totalMs
            val sample = HdSpriteAnimController.sampleNormalized(
                sequence = sequence,
                normalizedPhase = rawPhase,
            )
            drawHdAnimatedSpriteFrame(
                atlasBitmap = atlasBitmap,
                pkg = pkg,
                sample = sample,
                groundCenter = groundCenter,
                drawWidthPx = drawW,
                drawHeightPx = drawH,
                alpha = entranceEase,
                flipHorizontal = asset.subject.facingLeft,
            )
            drawHdSpriteVfxCue(
                sample = sample,
                pkg = pkg,
                groundCenter = groundCenter,
                drawWidthPx = drawW,
                drawHeightPx = drawH,
                primaryColor = asset.accentColor,
                flipHorizontal = asset.subject.facingLeft,
            )
            return
        }
    }

    // Tier 3: Approved Static Drawable Artwork with Crisp Pixel Framing & Subtle Motion
    if (staticBitmap != null && staticBitmap.width > 0 && staticBitmap.height > 0) {
        val hoverY = sin(clockSec * 2.6f) * (size.height * 0.012f)
        val bmpRatio = staticBitmap.width.toFloat() / staticBitmap.height.toFloat()
        val fitH = drawH * 0.92f
        val fitW = (fitH * bmpRatio).coerceAtMost(size.width * 0.78f)
        val finalH = (fitW / bmpRatio).coerceAtMost(fitH)
        val dstLeft = (groundCenter.x - fitW * 0.5f).roundToInt()
        val dstTop = (groundCenter.y - finalH + hoverY).roundToInt()
        drawImage(
            image = staticBitmap,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(staticBitmap.width, staticBitmap.height),
            dstOffset = IntOffset(dstLeft, dstTop),
            dstSize = IntSize(fitW.roundToInt().coerceAtLeast(1), finalH.roundToInt().coerceAtLeast(1)),
            alpha = entranceEase,
            filterQuality = FilterQuality.None,
        )
        return
    }

    // Tier 4: Safe Presentation Morphin Crest Emblem Fallback
    drawMorphinCrestFallback(
        center = Offset(groundCenter.x, groundCenter.y - drawH * 0.42f),
        radius = min(drawW, drawH) * 0.24f,
        accent = asset.accentColor,
        clockSec = clockSec,
        alpha = entranceEase,
    )
}

private fun DrawScope.drawMorphinCrestFallback(
    center: Offset,
    radius: Float,
    accent: Color,
    clockSec: Float,
    alpha: Float,
) {
    val pulse = 1f + sin(clockSec * 3.4f) * 0.06f
    val r = radius * pulse
    val diamond = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.85f, center.y)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.85f, center.y)
        close()
    }
    drawPath(diamond, color = VfxPaletteTokens.InkOutline.copy(alpha = 0.85f * alpha))
    drawPath(diamond, color = accent.copy(alpha = 0.28f * alpha))
    drawPath(diamond, color = accent.copy(alpha = 0.92f * alpha), style = Stroke(width = 3.5f))

    val inner = r * 0.52f
    val innerDiamond = Path().apply {
        moveTo(center.x, center.y - inner)
        lineTo(center.x + inner * 0.82f, center.y)
        lineTo(center.x, center.y + inner)
        lineTo(center.x - inner * 0.82f, center.y)
        close()
    }
    drawPath(innerDiamond, color = Color.White.copy(alpha = 0.80f * alpha), style = Stroke(width = 2.2f))
}

private fun DrawScope.drawGraphicNovelInkOverlay(
    accentColor: Color,
    showLetterbox: Boolean,
) {
    // Subtle dramatic top/bottom ink vignette for comic readability
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to VfxPaletteTokens.InkOutline.copy(alpha = 0.48f),
                0.18f to Color.Transparent,
                0.76f to Color.Transparent,
                1.0f to VfxPaletteTokens.InkOutline.copy(alpha = 0.72f),
            ),
        ),
    )
    if (showLetterbox) {
        val barH = (size.height * 0.032f).coerceIn(4f, 14f)
        drawRect(
            color = VfxPaletteTokens.InkOutline,
            topLeft = Offset.Zero,
            size = Size(size.width, barH),
        )
        drawRect(
            color = VfxPaletteTokens.InkOutline,
            topLeft = Offset(0f, size.height - barH),
            size = Size(size.width, barH),
        )
        drawLine(
            color = accentColor.copy(alpha = 0.75f),
            start = Offset(0f, barH),
            end = Offset(size.width, barH),
            strokeWidth = 2f,
        )
        drawLine(
            color = accentColor.copy(alpha = 0.75f),
            start = Offset(0f, size.height - barH),
            end = Offset(size.width, size.height - barH),
            strokeWidth = 2f,
        )
    }
}

private fun lerp(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction
