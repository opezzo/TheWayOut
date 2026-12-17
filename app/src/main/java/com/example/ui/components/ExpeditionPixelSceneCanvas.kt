package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ExpeditionBiome
import com.example.model.GameCatalog
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.hd2d.drawHd2dZordSprite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.sin

/**
 * Art Bible Option B (CPS-2 / Neo Geo 16:9 HD Pixel Art) Expedition Diorama Canvas:
 * - Bespoke pre-rendered 16:9 HD pixel-art backdrops for all 7 expedition biomes with smooth
 *   harmonic parallax drift and biome-anchored atmospheric accents.
 * - Viewport-proportional scale calibration via [ExpeditionBannerComposition] so Rangers,
 *   Turbo vehicles, and Megazords appear prominent, cohesive, and firmly grounded across all
 *   Android display densities without clipping or floating.
 * - Deferred state reads (`graphicsLayer` + `drawWithCache`) keep per-frame composable
 *   recomposition at zero while harmonic loop periods ([ExpeditionBannerMotionClock]) eliminate
 *   60-second wrap seams and alpha flickering.
 */
@Composable
fun ExpeditionPixelSceneCanvas(
    expeditionId: String,
    biome: ExpeditionBiome,
    featuredRangerId: String,
    deployedRangerId: String?,
    deployedZordId: String?,
    featuredRangerSuitId: String? = null,
    deployedRangerSuitId: String? = null,
    deployedZordFormId: String = "",
    partnershipActive: Boolean = false,
    isReadyToClaim: Boolean = false,
    modifier: Modifier = Modifier.height(148.dp),
) {
    val context = LocalContext.current
    remember(context) {
        ApprovedRangerBitmapStore.init(context)
        HdSpriteAtlasStore.init(context)
        true
    }
    val isDeployed = !deployedRangerId.isNullOrBlank()
    val featuredDef = remember(featuredRangerId) { GameCatalog.getRanger(featuredRangerId) }
    val deployedDef = remember(deployedRangerId) { deployedRangerId?.let { GameCatalog.getRanger(it) } }
    val deployedZordDef = remember(deployedZordId) { deployedZordId?.let { GameCatalog.getZord(it) } }

    val featuredHdPkg = remember(featuredRangerId, featuredRangerSuitId) {
        HdSpriteAnimationRegistry.resolveRangerPackage(featuredRangerId, featuredRangerSuitId)
    }
    val deployedHdPkg = remember(deployedRangerId, deployedRangerSuitId) {
        deployedRangerId?.let { HdSpriteAnimationRegistry.resolveRangerPackage(it, deployedRangerSuitId) }
    }
    val deployedZordHdPkg = remember(deployedZordDef?.id, deployedZordFormId) {
        deployedZordDef?.let { HdSpriteAnimationRegistry.resolveZordPackage(it.id, deployedZordFormId) }
    }

    val featuredHasHd = featuredHdPkg != null
    val deployedHasHd = deployedHdPkg != null
    val deployedZordHasHd = deployedZordHdPkg != null

    val palette = remember(biome) { biomePalette(biome) }
    val backdropRes = remember(biome) { biomeBackdropDrawable(biome) }

    // Monotonic millisecond animation clock kept as a State<Float> so reading `.value` happens
    // strictly inside graphicsLayer and draw phases (zero per-frame composable recomposition).
    val sceneClock = rememberInfiniteTransition(label = "exp_scene_clock_$expeditionId")
    val elapsedMsState = sceneClock.animateFloat(
        initialValue = 0f,
        targetValue = ExpeditionBannerMotionClock.MASTER_LOOP_MS.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = ExpeditionBannerMotionClock.MASTER_LOOP_MS.toInt(),
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "exp_elapsed_ms",
    )

    val sceneShape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(sceneShape)
            .border(1.2.dp, palette.accentRoad.copy(alpha = 0.72f), sceneShape)
            .testTag("expedition_pixel_scene_$expeditionId"),
    ) {
        // 1. Bespoke 16:9 Art Bible CPS-2 / Neo Geo HD Pixel-Art Biome Backdrop
        Image(
            painter = painterResource(id = backdropRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val frame = ExpeditionBannerMotionClock.evaluate(
                        elapsedMs = elapsedMsState.value.toLong(),
                        isDeployed = isDeployed,
                        isReadyToClaim = isReadyToClaim,
                    )
                    scaleX = ExpeditionBannerComposition.BACKDROP_SCALE_X
                    scaleY = ExpeditionBannerComposition.BACKDROP_SCALE_Y
                    translationX = size.width * frame.backdropPanFraction
                },
        )

        // 2. Cached Framing Gradients + Live Atmospheric VFX + Grounded HD Sprites
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val px = (h / 34f).coerceAtLeast(2.4f)
                    val horizonY = h * 0.68f

                    val layout = ExpeditionBannerComposition.computeLayout(
                        widthPx = w,
                        heightPx = h,
                        featuredRangerId = featuredRangerId,
                        featuredRangerSuitId = featuredRangerSuitId,
                        deployedRangerId = deployedRangerId,
                        deployedRangerSuitId = deployedRangerSuitId,
                        zordId = deployedZordDef?.id,
                        zordFormId = deployedZordFormId,
                        zordHasHdAtlas = deployedZordHasHd,
                    )

                    // Pre-cached size-dependent framing brushes (zero per-frame shader allocations).
                    val topVignetteBrush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.44f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = h * 0.24f,
                    )
                    val bottomGroundBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.groundBot.copy(alpha = 0.36f),
                            ObsidianVoid.copy(alpha = 0.56f),
                        ),
                        startY = horizonY,
                        endY = h,
                    )
                    val focalPoint = ExpeditionBannerComposition.biomeAmbientFocalPoint(biome)
                    val coastalBeamStart = Offset(w * focalPoint.x, h * focalPoint.y)
                    val coastalBeamBrush = if (biome == ExpeditionBiome.COASTAL_WIND_CLIFFS) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                MorphinGold.copy(alpha = 0.26f),
                                palette.accentRoad.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            startX = coastalBeamStart.x,
                            endX = coastalBeamStart.x + w * 0.46f,
                        )
                    } else {
                        null
                    }
                    val featuredHaloColor = featuredDef?.color ?: palette.accentRoad
                    val deployedHaloColor = deployedDef?.color ?: CyberCyan
                    val zordHaloColor = if (partnershipActive) {
                        MorphinGold
                    } else {
                        deployedZordDef?.accentColor ?: palette.accentRoad
                    }

                    onDrawBehind {
                        val motion = ExpeditionBannerMotionClock.evaluate(
                            elapsedMs = elapsedMsState.value.toLong(),
                            isDeployed = isDeployed,
                            isReadyToClaim = isReadyToClaim,
                        )
                        val elapsedMs = motion.elapsedMs
                        val scrollPhase = motion.scrollPhase
                        val idleWave = motion.idleWave
                        val isActiveRun = isDeployed && !isReadyToClaim

                        // Subtle top & bottom framing gradients so HUD badges pop and sprites ground naturally
                        drawRect(
                            brush = topVignetteBrush,
                            size = Size(w, h * 0.24f),
                        )
                        drawRect(
                            brush = bottomGroundBrush,
                            topLeft = Offset(0f, horizonY),
                            size = Size(w, h - horizonY),
                        )

                        // Biome-specific continuous atmospheric accents
                        drawBiomeAtmosphericOverlay(
                            biome = biome,
                            palette = palette,
                            w = w,
                            h = h,
                            horizonY = horizonY,
                            px = px,
                            scrollPhase = scrollPhase,
                            idleWave = idleWave,
                            focalPoint = focalPoint,
                            coastalBeamBrush = coastalBeamBrush,
                            isDeployed = isActiveRun,
                        )

                        // Luminous Morphin highway dash pulses near the road deck (exact wrap continuity)
                        val roadY = h * 0.92f
                        val dashSpacing = px * 11.5f
                        val dashOffset = scrollPhase * dashSpacing
                        var dashX = -dashOffset
                        val dashAlpha = if (isActiveRun) 0.48f else 0.18f
                        while (dashX < w + dashSpacing) {
                            drawRect(
                                color = palette.accentRoad.copy(alpha = dashAlpha),
                                topLeft = Offset(dashX, roadY),
                                size = Size(px * 4.2f, px * 0.65f),
                            )
                            dashX += dashSpacing
                        }

                        // Crisp horizontal arcade speed streaks when actively deployed (exact integer wraps)
                        if (isActiveRun) {
                            val span = w + px * 12f
                            for (lane in 0..2) {
                                val rawProgress = (scrollPhase * 2f + lane * 0.33f) % 1f
                                val streakX = w - rawProgress * span
                                val streakY = h * (0.28f + lane * 0.16f)
                                drawRect(
                                    color = palette.accentRoad.copy(alpha = 0.30f),
                                    topLeft = Offset(streakX, streakY),
                                    size = Size(px * 7.6f, px * 0.48f),
                                )
                                drawRect(
                                    color = Color.White.copy(alpha = 0.24f),
                                    topLeft = Offset(streakX + px * 1.8f, streakY),
                                    size = Size(px * 3.8f, px * 0.26f),
                                )
                            }
                        }

                        val subtleBob = (idleWave - 0.5f) * (if (isDeployed) px * 0.42f else px * 0.20f)
                        val spriteScale = layout.rangerScale

                        // 3. Deployed Zord or Showcase Turbo Vehicle (drawn behind foreground Rangers for clean depth)
                        val zordBaseCenter = layout.zordCenter
                        if (deployedZordDef != null && zordBaseCenter != null) {
                            val rushOffset = motion.zordBurstEnvelope * px * 2.1f
                            val zordCenter = Offset(
                                x = zordBaseCenter.x + rushOffset,
                                y = if (deployedZordHasHd) zordBaseCenter.y else zordBaseCenter.y - subtleBob * 0.6f,
                            )
                            drawStageHalo(
                                center = Offset(zordCenter.x, layout.zordGroundY),
                                radiusX = layout.zordShadowRadiusX,
                                color = zordHaloColor,
                            )
                            if (partnershipActive || isReadyToClaim) {
                                drawCircle(
                                    color = MorphinGold.copy(alpha = 0.14f + idleWave * 0.08f),
                                    radius = layout.zordDrawSizePx * 0.40f,
                                    center = Offset(zordCenter.x, zordCenter.y - layout.zordDrawSizePx * 0.06f),
                                )
                            }
                            val hdZordState = if (deployedZordHasHd) {
                                when {
                                    isReadyToClaim -> HdZordAnimState.VICTORY
                                    motion.zordIsTurboRush -> HdZordAnimState.BASIC_ATTACK
                                    isDeployed -> HdZordAnimState.MOVEMENT_WALK
                                    else -> HdZordAnimState.IDLE_MECHANICAL
                                }
                            } else {
                                null
                            }
                            val zordPhase = if (deployedZordHasHd && hdZordState != null) {
                                if (motion.zordIsTurboRush) {
                                    motion.zordBurstPhase
                                } else {
                                    ExpeditionBannerMotionClock.harmonicSequenceLoopPhase(
                                        elapsedMs = elapsedMs,
                                        sequenceDurationMs = deployedZordHdPkg.sequenceFor(hdZordState).totalDurationMs,
                                        staggerFraction = 0.19f,
                                        fallbackLoopPhase = scrollPhase,
                                    )
                                }
                            } else {
                                idleWave
                            }
                            drawHd2dZordSprite(
                                center = zordCenter,
                                zordId = deployedZordDef.id,
                                primaryColor = deployedZordDef.color,
                                accentColor = deployedZordDef.accentColor,
                                isHit = false,
                                isAttacking = isReadyToClaim || motion.zordIsTurboRush,
                                idleWave = zordPhase,
                                scale = layout.zordScale,
                                formId = deployedZordFormId,
                                hdZordAnimState = hdZordState,
                                isMoving = isDeployed && !isReadyToClaim && !motion.zordIsTurboRush,
                                isVictory = isReadyToClaim,
                                inCombat = motion.zordIsTurboRush,
                            )
                        }

                        // 4. Featured Mission Ranger (Left stage + grounded contact shadow & harmonic HD playback)
                        val featuredLunge = motion.featuredBurstEnvelope * px * 1.4f
                        val featuredCenter = Offset(
                            x = layout.featuredCenter.x + featuredLunge,
                            y = if (featuredHasHd) layout.featuredCenter.y else layout.featuredCenter.y - subtleBob,
                        )
                        drawStageHalo(
                            center = Offset(featuredCenter.x, layout.featuredGroundY),
                            radiusX = layout.featuredShadowRadiusX,
                            color = featuredHaloColor,
                        )
                        val featuredHdState = if (featuredHasHd) {
                            when {
                                isReadyToClaim -> HdRangerAnimState.VICTORY
                                motion.featuredIsSkirmishBurst -> HdRangerAnimState.BASIC_GRID_ATTACK
                                isDeployed -> HdRangerAnimState.BATTLE_IDLE
                                else -> HdRangerAnimState.STANDARD_IDLE
                            }
                        } else {
                            null
                        }
                        val featuredPhase = if (featuredHasHd && featuredHdState != null) {
                            if (motion.featuredIsSkirmishBurst) {
                                motion.featuredBurstPhase
                            } else {
                                ExpeditionBannerMotionClock.harmonicSequenceLoopPhase(
                                    elapsedMs = elapsedMs,
                                    sequenceDurationMs = featuredHdPkg.sequenceFor(featuredHdState).totalDurationMs,
                                    staggerFraction = 0.08f,
                                    fallbackLoopPhase = scrollPhase,
                                )
                            }
                        } else {
                            idleWave
                        }
                        val featuredPose = when {
                            isReadyToClaim -> Hd2dRangerAnimPose.VICTORY
                            motion.featuredIsSkirmishBurst -> Hd2dRangerAnimPose.ATTACK_MELEE
                            isDeployed && idleWave > 0.60f -> Hd2dRangerAnimPose.SELECTED
                            else -> Hd2dRangerAnimPose.IDLE
                        }
                        val featuredAnimCategory = when {
                            isReadyToClaim -> RangerAnimCategory.VICTORY
                            motion.featuredIsSkirmishBurst -> RangerAnimCategory.BASIC_ATTACK
                            isDeployed -> RangerAnimCategory.MOVEMENT
                            else -> RangerAnimCategory.IDLE
                        }
                        drawHd2dRangerBattleSprite(
                            center = featuredCenter,
                            rangerId = featuredRangerId,
                            fallbackDef = featuredDef,
                            isAttacking = motion.featuredIsSkirmishBurst,
                            idleWave = featuredPhase,
                            scale = spriteScale,
                            pose = featuredPose,
                            suitFormId = featuredRangerSuitId,
                            animCategory = featuredAnimCategory,
                            hdRangerAnimState = featuredHdState,
                        )

                        // 5. Player-Deployed Assisting Ranger (Center stage with smooth signature weapon skirmish)
                        val deployedAnchor = if (isDeployed && layout.deployedCenter != null) {
                            val lungeShift = motion.deployedBurstEnvelope * px * 2.0f
                            val center = Offset(
                                x = layout.deployedCenter.x + lungeShift,
                                y = if (deployedHasHd) layout.deployedCenter.y else layout.deployedCenter.y - subtleBob * 1.1f,
                            )
                            drawStageHalo(
                                center = Offset(center.x, layout.deployedGroundY),
                                radiusX = layout.deployedShadowRadiusX,
                                color = deployedHaloColor,
                            )
                            val deployedHdState = if (deployedHasHd) {
                                when {
                                    isReadyToClaim -> HdRangerAnimState.VICTORY
                                    motion.deployedIsSkirmishBurst -> HdRangerAnimState.WEAPON_ATTACK
                                    else -> HdRangerAnimState.BATTLE_IDLE
                                }
                            } else {
                                null
                            }
                            val deployedPhase = if (deployedHasHd && deployedHdState != null) {
                                if (motion.deployedIsSkirmishBurst) {
                                    motion.deployedBurstPhase
                                } else {
                                    ExpeditionBannerMotionClock.harmonicSequenceLoopPhase(
                                        elapsedMs = elapsedMs,
                                        sequenceDurationMs = deployedHdPkg.sequenceFor(deployedHdState).totalDurationMs,
                                        staggerFraction = 0.37f,
                                        fallbackLoopPhase = scrollPhase,
                                    )
                                }
                            } else {
                                1f - idleWave
                            }
                            val deployedPose = when {
                                isReadyToClaim -> Hd2dRangerAnimPose.VICTORY
                                motion.deployedIsSkirmishBurst -> Hd2dRangerAnimPose.ATTACK_MELEE
                                else -> Hd2dRangerAnimPose.SELECTED
                            }
                            val deployedAnimCategory = when {
                                isReadyToClaim -> RangerAnimCategory.VICTORY
                                motion.deployedIsSkirmishBurst -> RangerAnimCategory.WEAPON_ATTACK
                                else -> RangerAnimCategory.MOVEMENT
                            }
                            drawHd2dRangerBattleSprite(
                                center = center,
                                rangerId = deployedRangerId,
                                fallbackDef = deployedDef,
                                isAttacking = motion.deployedIsSkirmishBurst,
                                idleWave = deployedPhase,
                                scale = spriteScale,
                                pose = deployedPose,
                                suitFormId = deployedRangerSuitId,
                                animCategory = deployedAnimCategory,
                                hdRangerAnimState = deployedHdState,
                            )
                            // Smooth eased impact glint during active weapon slash peak
                            if (motion.deployedBurstEnvelope > 0.35f) {
                                val sparkIntensity = ((motion.deployedBurstEnvelope - 0.35f) / 0.65f).coerceIn(0f, 1f)
                                val sparkCenter = Offset(
                                    x = center.x + layout.deployedRangerDrawSizePx * 0.34f,
                                    y = center.y - layout.deployedRangerDrawSizePx * 0.08f,
                                )
                                drawCircle(
                                    color = deployedHaloColor.copy(alpha = 0.36f * sparkIntensity),
                                    radius = px * (2.6f + 2.2f * sparkIntensity),
                                    center = sparkCenter,
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.72f * sparkIntensity),
                                    radius = px * (1.2f + 1.0f * sparkIntensity),
                                    center = sparkCenter,
                                )
                            }
                            center
                        } else {
                            featuredCenter
                        }

                        // 6. Golden Partnership Resonance Tether (only when canonical Ranger+Zord sync is active)
                        if (partnershipActive && deployedZordDef != null && zordBaseCenter != null) {
                            drawPartnershipResonanceTether(
                                start = Offset(
                                    x = deployedAnchor.x + layout.featuredRangerDrawSizePx * 0.22f,
                                    y = deployedAnchor.y - layout.featuredRangerDrawSizePx * 0.08f,
                                ),
                                end = Offset(
                                    x = zordBaseCenter.x - layout.zordDrawSizePx * 0.24f,
                                    y = zordBaseCenter.y + layout.zordDrawSizePx * 0.04f,
                                ),
                                scrollPhase = scrollPhase,
                                idleWave = idleWave,
                                px = px,
                            )
                        }

                        // 7. Celebratory pixel starlight bursts when Mission is Ready to Claim
                        if (isReadyToClaim) {
                            for (i in 0..7) {
                                val sx = w * (0.12f + i * 0.11f)
                                val sy = h * (0.24f + ((i * 3) % 4) * 0.11f) - (idleWave * px * 1.2f)
                                val pulse = ExpeditionBannerMotionClock.smoothPulse(
                                    phase = scrollPhase * 2f + i * 0.25f,
                                    minAlpha = 0f,
                                    maxAlpha = 1f,
                                )
                                if (pulse > 0.12f) {
                                    val r = px * (1.1f + 1.3f * pulse)
                                    drawLine(
                                        color = MorphinGold.copy(alpha = 0.82f * pulse),
                                        start = Offset(sx - r, sy),
                                        end = Offset(sx + r, sy),
                                        strokeWidth = px * 0.50f,
                                        cap = StrokeCap.Round,
                                    )
                                    drawLine(
                                        color = MorphinGold.copy(alpha = 0.82f * pulse),
                                        start = Offset(sx, sy - r),
                                        end = Offset(sx, sy + r),
                                        strokeWidth = px * 0.50f,
                                        cap = StrokeCap.Round,
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.90f * pulse),
                                        radius = px * 0.42f,
                                        center = Offset(sx, sy),
                                    )
                                }
                            }
                        }
                    }
                },
        )

        // Sleek Modernized Top HUD Telemetry Chips (single-line ellipsized & font-scale safe)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, palette.accentRoad.copy(alpha = 0.82f)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 6.dp),
            ) {
                Text(
                    text = biome.label.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 8.5.sp,
                    color = palette.accentRoad,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Surface(
                color = ObsidianVoid.copy(alpha = 0.86f),
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        isReadyToClaim -> SuccessGreen
                        partnershipActive -> MorphinGold
                        isDeployed -> DragonEmerald
                        else -> Color.White.copy(alpha = 0.35f)
                    },
                ),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    text = when {
                        isReadyToClaim -> "MISSION COMPLETE!"
                        partnershipActive -> "PARTNER SYNC ACTIVE"
                        isDeployed -> "ASSIST DEPLOYED"
                        else -> "IDLE PATROL"
                    },
                    fontFamily = PixelifySansFamily,
                    fontSize = 8.5.sp,
                    color = when {
                        isReadyToClaim -> SuccessGreen
                        partnershipActive -> MorphinGold
                        isDeployed -> DragonEmerald
                        else -> TextPrimary
                    },
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@DrawableRes
internal fun biomeBackdropDrawable(biome: ExpeditionBiome): Int = when (biome) {
    ExpeditionBiome.ANGEL_GROVE_HIGHWAY -> R.drawable.img_expedition_bg_angel_grove_highway
    ExpeditionBiome.TURBO_SPEEDWAY -> R.drawable.img_expedition_bg_turbo_speedway
    ExpeditionBiome.MOUNTAIN_CANYON -> R.drawable.img_expedition_bg_mountain_canyon
    ExpeditionBiome.DESERT_FOUNDRY -> R.drawable.img_expedition_bg_desert_foundry
    ExpeditionBiome.STARLIGHT_DUNES -> R.drawable.img_expedition_bg_starlight_dunes
    ExpeditionBiome.COASTAL_WIND_CLIFFS -> R.drawable.img_expedition_bg_coastal_wind_cliffs
    ExpeditionBiome.SUBCRAFT_VAULT -> R.drawable.img_expedition_bg_subcraft_vault
}

private fun DrawScope.drawStageHalo(
    center: Offset,
    radiusX: Float,
    color: Color,
) {
    if (radiusX <= 0f) return
    // Tightly grounded contact shadow ellipse + subtle Morphin rim accent (zero per-frame Brush allocation)
    drawOval(
        color = color.copy(alpha = 0.24f),
        topLeft = Offset(center.x - radiusX, center.y - radiusX * 0.26f),
        size = Size(radiusX * 2f, radiusX * 0.52f),
    )
    drawOval(
        color = ObsidianVoid.copy(alpha = 0.62f),
        topLeft = Offset(center.x - radiusX * 0.86f, center.y - radiusX * 0.20f),
        size = Size(radiusX * 1.72f, radiusX * 0.40f),
    )
}

private fun DrawScope.drawPartnershipResonanceTether(
    start: Offset,
    end: Offset,
    scrollPhase: Float,
    idleWave: Float,
    px: Float,
) {
    drawLine(
        color = MorphinGold.copy(alpha = 0.34f + idleWave * 0.14f),
        start = start,
        end = end,
        strokeWidth = px * (1.9f + idleWave * 0.7f),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = CyberCyan.copy(alpha = 0.72f),
        start = start,
        end = end,
        strokeWidth = px * 0.72f,
        cap = StrokeCap.Round,
    )
    // Traveling Morphin resonance packets (exact integer 2x wraps over scrollPhase [0, 1))
    for (p in 0..2) {
        val frac = (scrollPhase * 2f + p / 3f) % 1f
        val pxPos = start.x + (end.x - start.x) * frac
        val pyPos = start.y + (end.y - start.y) * frac
        drawCircle(
            color = if (p % 2 == 0) MorphinGold else CyberCyan,
            radius = px * 1.15f,
            center = Offset(pxPos, pyPos),
        )
        drawCircle(
            color = Color.White,
            radius = px * 0.48f,
            center = Offset(pxPos, pyPos),
        )
    }
}

private fun DrawScope.drawBiomeAtmosphericOverlay(
    biome: ExpeditionBiome,
    palette: BiomePalette,
    w: Float,
    h: Float,
    horizonY: Float,
    px: Float,
    scrollPhase: Float,
    idleWave: Float,
    focalPoint: Offset,
    coastalBeamBrush: Brush?,
    isDeployed: Boolean,
) {
    val wrapCycles = if (isDeployed) 2f else 1f
    when (biome) {
        ExpeditionBiome.ANGEL_GROVE_HIGHWAY -> {
            // Smoothly pulsing neon data motes with exact horizontal loop wrap (zero binary flicker)
            for (s in 0..7) {
                val baseFrac = (s * 0.137f) % 1f
                val fracX = ((baseFrac - scrollPhase * wrapCycles) % 1f + 1f) % 1f
                val sx = fracX * w
                val sy = h * (0.20f + (s % 4) * 0.11f)
                val alpha = ExpeditionBannerMotionClock.smoothPulse(
                    phase = scrollPhase + s * 0.19f,
                    minAlpha = 0.22f,
                    maxAlpha = 0.56f,
                )
                drawCircle(
                    color = if (s % 2 == 0) CyberCyan.copy(alpha = alpha) else DragonEmerald.copy(alpha = alpha),
                    radius = px * 0.40f,
                    center = Offset(sx, sy),
                )
            }
        }

        ExpeditionBiome.TURBO_SPEEDWAY -> {
            // Drifting crimson-gold nitro embers with exact seamless wrap
            for (s in 0..8) {
                val baseFrac = (s * 0.123f) % 1f
                val fracX = ((baseFrac - scrollPhase * wrapCycles) % 1f + 1f) % 1f
                val sx = fracX * w
                val sy = h * (0.34f + (s % 4) * 0.11f) - (idleWave * px * 0.7f)
                val alpha = ExpeditionBannerMotionClock.smoothPulse(
                    phase = scrollPhase + s * 0.14f,
                    minAlpha = 0.30f,
                    maxAlpha = 0.62f,
                )
                drawRect(
                    color = if (s % 3 == 0) MorphinGold.copy(alpha = alpha) else RangerCrimson.copy(alpha = alpha * 0.85f),
                    topLeft = Offset(sx, sy),
                    size = Size(px * 1.35f, px * 0.50f),
                )
            }
        }

        ExpeditionBiome.MOUNTAIN_CANYON -> {
            // Drifting cyan waterfall mist particles across the canyon vista
            for (s in 0..7) {
                val baseFrac = (s * 0.141f) % 1f
                val fracX = (baseFrac + scrollPhase) % 1f
                val sx = fracX * w
                val sy = h * (0.28f + (s % 4) * 0.09f) + sin((scrollPhase + s * 0.21f) * 2f * PI).toFloat() * px * 0.85f
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.28f + idleWave * 0.16f),
                    radius = px * (0.50f + (s % 2) * 0.25f),
                    center = Offset(sx, sy),
                )
            }
        }

        ExpeditionBiome.DESERT_FOUNDRY -> {
            // Rising emerald-gold smelter sparks with exact vertical wrap
            val travelH = h * 0.52f
            for (s in 0..8) {
                val baseX = ((s * 0.119f + 0.07f) % 0.88f) * w
                val sx = (baseX + sin((scrollPhase + s * 0.18f) * 2f * PI).toFloat() * px * 1.6f).coerceIn(0f, w)
                val fracY = (scrollPhase + s * 0.13f) % 1f
                val sy = horizonY - fracY * travelH
                val fade = sin(fracY * PI).toFloat().coerceIn(0f, 1f)
                drawRect(
                    color = if (s % 2 == 0) {
                        MorphinGold.copy(alpha = 0.64f * fade)
                    } else {
                        DragonEmerald.copy(alpha = 0.56f * fade)
                    },
                    topLeft = Offset(sx, sy),
                    size = Size(px * 0.65f, px * 0.65f),
                )
            }
        }

        ExpeditionBiome.STARLIGHT_DUNES -> {
            // Twinkling golden desert stars with smooth continuous shimmer
            for (s in 0..9) {
                val sx = ((s * 0.107f + 0.05f) % 0.92f) * w
                val sy = h * (0.14f + (s % 4) * 0.08f)
                val twinkle = ExpeditionBannerMotionClock.smoothPulse(
                    phase = scrollPhase + s * 0.17f,
                    minAlpha = 0.22f,
                    maxAlpha = 0.78f,
                )
                drawCircle(
                    color = if (s % 3 == 0) MorphinGold.copy(alpha = twinkle) else Color.White.copy(alpha = twinkle),
                    radius = px * 0.40f,
                    center = Offset(sx, sy),
                )
            }
        }

        ExpeditionBiome.COASTAL_WIND_CLIFFS -> {
            // Subtle shimmer anchored directly to the painted lighthouse lantern in the 16:9 artwork
            val beamOrigin = Offset(w * focalPoint.x, h * focalPoint.y)
            val sweepY = beamOrigin.y - px * (0.8f - idleWave * 1.8f)
            if (coastalBeamBrush != null) {
                drawLine(
                    brush = coastalBeamBrush,
                    start = beamOrigin,
                    end = Offset(beamOrigin.x + w * 0.46f, sweepY),
                    strokeWidth = px * (2.0f + idleWave * 0.8f),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(
                color = MorphinGold.copy(alpha = 0.34f + idleWave * 0.24f),
                radius = px * (0.9f + idleWave * 0.4f),
                center = beamOrigin,
            )
        }

        ExpeditionBiome.SUBCRAFT_VAULT -> {
            // Expanding cyan deep-sea sonar ring centered on the main subcraft viewport + rising bubbles
            val sonarCenter = Offset(w * focalPoint.x, h * focalPoint.y)
            val sonarRadius = px * (2.5f + scrollPhase * 11.5f)
            val sonarFade = sin(scrollPhase * PI).toFloat().coerceIn(0f, 1f)
            drawCircle(
                color = CyberCyan.copy(alpha = sonarFade * 0.38f),
                radius = sonarRadius,
                center = sonarCenter,
                style = Stroke(width = 1.5f),
            )
            val bubbleSpanH = h * 0.72f
            for (b in 0..6) {
                val bx = ((b * 0.143f + 0.09f) % 0.86f) * w
                val fracY = (scrollPhase + b * 0.16f) % 1f
                val by = h * 0.88f - fracY * bubbleSpanH
                val bubbleFade = sin(fracY * PI).toFloat().coerceIn(0f, 1f)
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.38f * bubbleFade),
                    radius = px * (0.42f + (b % 2) * 0.22f),
                    center = Offset(bx, by),
                    style = Stroke(width = 1.0f),
                )
            }
        }
    }
}

private data class BiomePalette(
    val groundBot: Color,
    val accentRoad: Color,
)

private fun biomePalette(biome: ExpeditionBiome): BiomePalette = when (biome) {
    ExpeditionBiome.ANGEL_GROVE_HIGHWAY -> BiomePalette(
        groundBot = Color(0xFF0B111C),
        accentRoad = DragonEmerald,
    )
    ExpeditionBiome.TURBO_SPEEDWAY -> BiomePalette(
        groundBot = Color(0xFF110B16),
        accentRoad = RangerCrimson,
    )
    ExpeditionBiome.MOUNTAIN_CANYON -> BiomePalette(
        groundBot = Color(0xFF111722),
        accentRoad = CyberCyan,
    )
    ExpeditionBiome.DESERT_FOUNDRY -> BiomePalette(
        groundBot = Color(0xFF15120D),
        accentRoad = DragonEmerald,
    )
    ExpeditionBiome.STARLIGHT_DUNES -> BiomePalette(
        groundBot = Color(0xFF1A1208),
        accentRoad = MorphinGold,
    )
    ExpeditionBiome.COASTAL_WIND_CLIFFS -> BiomePalette(
        groundBot = Color(0xFF110D1B),
        accentRoad = Color(0xFFEC4899),
    )
    ExpeditionBiome.SUBCRAFT_VAULT -> BiomePalette(
        groundBot = Color(0xFF080F18),
        accentRoad = CyberCyan,
    )
}
