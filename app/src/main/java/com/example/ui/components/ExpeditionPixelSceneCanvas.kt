package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExpeditionBiome
import com.example.model.GameCatalog
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.Hd2dRangerAnimPose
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
 * Modernized Ranger Saga HD-2D Expedition diorama canvas featuring:
 * - Atmospheric 4-stop biome sky with glowing celestial body & volumetric horizon haze
 * - Unique multi-layer parallax biome landmarks for every expedition location
 * - Reflective Morphin energy highway with perspective grid rails & ground halo pedestals
 * - Featured Mission Ranger always visible on the left alongside any Player-Deployed Ranger & Zord
 * - Golden Partnership Resonance energy beam when Ranger + Partner Zord are paired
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
    modifier: Modifier = Modifier.height(132.dp),
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val isDeployed = !deployedRangerId.isNullOrBlank()
    val featuredDef = remember(featuredRangerId) { GameCatalog.getRanger(featuredRangerId) }
    val deployedDef = remember(deployedRangerId) { deployedRangerId?.let { GameCatalog.getRanger(it) } }
    val deployedZordDef = remember(deployedZordId) { deployedZordId?.let { GameCatalog.getZord(it) } }

    val featuredHasHd = remember(featuredRangerId, featuredRangerSuitId) {
        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(featuredRangerId, featuredRangerSuitId) != null
    }
    val deployedHasHd = remember(deployedRangerId, deployedRangerSuitId) {
        deployedRangerId != null &&
            com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(deployedRangerId, deployedRangerSuitId) != null
    }
    val deployedZordHasHd = remember(deployedZordDef?.id, deployedZordFormId) {
        deployedZordDef != null &&
            com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(deployedZordDef.id, deployedZordFormId) != null
    }

    val palette = remember(biome) { biomePalette(biome) }

    val transition = rememberInfiniteTransition(label = "expedition_scene_$expeditionId")
    val scrollPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isDeployed) 1300 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scroll_phase",
    )
    val idleWave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isDeployed) 700 else 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idle_wave",
    )
    val hdRangerLoopPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isReadyToClaim) 1200 else 980, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hd_ranger_loop_phase",
    )
    val hdZordLoopPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isReadyToClaim) 1200 else if (isDeployed) 1110 else 1410, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hd_zord_loop_phase",
    )

    val sceneShape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(sceneShape)
            .border(1.2.dp, palette.accentRoad.copy(alpha = 0.65f), sceneShape)
            .testTag("expedition_pixel_scene_$expeditionId"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val px = (h / 34f).coerceAtLeast(2.4f)
            val horizonY = h * 0.65f

            // 1. Atmospheric 4-stop HD-2D Sky + Horizon Bloom
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.skyTop,
                        palette.skyMid,
                        palette.horizonGlow.copy(alpha = 0.72f),
                        palette.groundTop,
                    ),
                    startY = 0f,
                    endY = horizonY,
                ),
                size = Size(w, horizonY),
            )

            // Celestial Orb / Sun / Deep-Sea Sonar Beacon
            val orbCenter = Offset(w * 0.76f, h * 0.24f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.celestialColor.copy(alpha = 0.55f),
                        palette.celestialColor.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = orbCenter,
                    radius = h * 0.36f,
                ),
                radius = h * 0.36f,
                center = orbCenter,
            )
            drawCircle(
                color = palette.celestialColor.copy(alpha = 0.85f),
                radius = px * 3.1f,
                center = orbCenter,
            )

            // Twinkling atmospheric starfield / embers / deep-sea motes
            for (s in 0..15) {
                val sx = ((s * 59f + (1f - scrollPhase) * 28f) % w)
                val sy = px * (1.8f + (s % 6) * 1.9f)
                val twinkle = if ((s + (idleWave * 4).toInt()) % 2 == 0) 0.78f else 0.28f
                drawCircle(
                    color = if (s % 3 == 0) palette.accentRoad.copy(alpha = twinkle) else Color.White.copy(alpha = twinkle),
                    radius = px * 0.45f,
                    center = Offset(sx, sy),
                )
            }

            // 2. Biome-Specific Multi-Layer Parallax Landmarks
            drawBiomeLandmarks(
                biome = biome,
                palette = palette,
                w = w,
                horizonY = horizonY,
                px = px,
                scrollPhase = scrollPhase,
                idleWave = idleWave,
            )

            // 3. Reflective Perspective Ground & Morphin Highway Deck
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.groundTop, palette.groundBot),
                    startY = horizonY,
                    endY = h,
                ),
                topLeft = Offset(0f, horizonY),
                size = Size(w, h - horizonY),
            )
            // Horizon luminous conduit line
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        palette.accentRoad.copy(alpha = 0.35f),
                        palette.accentRoad.copy(alpha = 0.95f),
                        palette.accentRoad.copy(alpha = 0.35f),
                    ),
                ),
                start = Offset(0f, horizonY),
                end = Offset(w, horizonY),
                strokeWidth = px * 0.95f,
            )
            // Perspective grid rails for HD-2D stage depth
            val perspectiveCount = 7
            for (p in 0..perspectiveCount) {
                val frac = p.toFloat() / perspectiveCount.toFloat()
                val topX = w * (0.14f + frac * 0.72f)
                val botX = w * (-0.18f + frac * 1.36f)
                drawLine(
                    color = palette.accentRoad.copy(alpha = 0.16f),
                    start = Offset(topX, horizonY),
                    end = Offset(botX, h),
                    strokeWidth = 1.1f,
                )
            }

            // Scrolling energy highway dashes
            val roadY = h * 0.80f
            val dashSpacing = px * 11f
            val dashOffset = scrollPhase * dashSpacing
            var x = -dashOffset
            while (x < w + dashSpacing) {
                drawRect(
                    color = palette.accentRoad.copy(alpha = if (isDeployed) 0.88f else 0.44f),
                    topLeft = Offset(x, roadY),
                    size = Size(px * 4.8f, px * 1.15f),
                )
                x += dashSpacing
            }

            // Motion speed streaks when actively deployed
            if (isDeployed && !isReadyToClaim) {
                for (lane in 0..3) {
                    val streakX = w - ((scrollPhase * w * 1.65f + lane * 97f) % (w + 90f))
                    val streakY = h * (0.26f + lane * 0.12f)
                    drawRect(
                        color = palette.accentRoad.copy(alpha = 0.34f),
                        topLeft = Offset(streakX, streakY),
                        size = Size(px * 7.5f, px * 0.75f),
                    )
                }
            }

            val bob = (sin(idleWave * PI).toFloat()) * (if (isDeployed) 3.2f else 1.4f)
            val spriteScale = (h / 122f).coerceIn(0.82f, 1.16f)

            // 4. Featured Mission Ranger (Left stage + subtle ground glow halo)
            val featuredCenter = Offset(
                x = when {
                    isDeployed -> w * 0.24f
                    deployedZordDef != null -> w * 0.30f
                    else -> w * 0.38f
                },
                y = if (featuredHasHd) h * 0.67f else h * 0.67f - bob,
            )
            drawStageHalo(
                center = Offset(featuredCenter.x, h * 0.84f),
                radiusX = px * 7.5f,
                color = featuredDef?.color ?: palette.accentRoad,
            )
            val featuredPose = when {
                isReadyToClaim -> Hd2dRangerAnimPose.VICTORY
                isDeployed && idleWave > 0.62f -> Hd2dRangerAnimPose.SELECTED
                else -> Hd2dRangerAnimPose.IDLE
            }
            val featuredAnimCategory = when {
                isReadyToClaim -> com.example.ui.hd2d.RangerAnimCategory.VICTORY
                isDeployed -> com.example.ui.hd2d.RangerAnimCategory.MOVEMENT
                else -> com.example.ui.hd2d.RangerAnimCategory.IDLE
            }
            val featuredHdState = if (featuredHasHd) {
                when {
                    isReadyToClaim -> com.example.ui.hd2d.anim.HdRangerAnimState.VICTORY
                    isDeployed -> com.example.ui.hd2d.anim.HdRangerAnimState.BATTLE_IDLE
                    else -> com.example.ui.hd2d.anim.HdRangerAnimState.STANDARD_IDLE
                }
            } else {
                null
            }
            drawHd2dRangerBattleSprite(
                center = featuredCenter,
                rangerId = featuredRangerId,
                fallbackDef = featuredDef,
                idleWave = if (featuredHasHd) hdRangerLoopPhase else idleWave,
                scale = spriteScale,
                pose = featuredPose,
                suitFormId = featuredRangerSuitId,
                animCategory = featuredAnimCategory,
                hdRangerAnimState = featuredHdState,
            )

            // 5. Player-Deployed Assisting Ranger (Center stage when deployed)
            val deployedCenter = if (isDeployed && deployedRangerId != null) {
                val center = Offset(
                    x = if (deployedZordDef != null) w * 0.52f else w * 0.63f,
                    y = if (deployedHasHd) h * 0.68f else h * 0.68f - (bob * 1.2f),
                )
                drawStageHalo(
                    center = Offset(center.x, h * 0.85f),
                    radiusX = px * 7.8f,
                    color = deployedDef?.color ?: CyberCyan,
                )
                val deployedPose = when {
                    isReadyToClaim -> Hd2dRangerAnimPose.VICTORY
                    idleWave > 0.55f -> Hd2dRangerAnimPose.ATTACK_MELEE
                    else -> Hd2dRangerAnimPose.SELECTED
                }
                val deployedAnimCategory = when {
                    isReadyToClaim -> com.example.ui.hd2d.RangerAnimCategory.VICTORY
                    idleWave > 0.65f -> com.example.ui.hd2d.RangerAnimCategory.WEAPON_ATTACK
                    else -> com.example.ui.hd2d.RangerAnimCategory.MOVEMENT
                }
                val deployedHdState = if (deployedHasHd) {
                    when {
                        isReadyToClaim -> com.example.ui.hd2d.anim.HdRangerAnimState.VICTORY
                        else -> com.example.ui.hd2d.anim.HdRangerAnimState.BATTLE_IDLE
                    }
                } else {
                    null
                }
                drawHd2dRangerBattleSprite(
                    center = center,
                    rangerId = deployedRangerId,
                    fallbackDef = deployedDef,
                    idleWave = if (deployedHasHd) (hdRangerLoopPhase + 0.35f) % 1f else 1f - idleWave,
                    scale = spriteScale * 1.03f,
                    pose = deployedPose,
                    suitFormId = deployedRangerSuitId,
                    animCategory = deployedAnimCategory,
                    hdRangerAnimState = deployedHdState,
                )
                center
            } else {
                featuredCenter
            }

            // 6. Deployed Zord or Completed Partner Turbo Zord (Right stage)
            if (deployedZordDef != null) {
                val zordCenter = Offset(
                    x = if (isDeployed) w * 0.81f else w * 0.74f,
                    y = if (deployedZordHasHd) h * 0.58f else h * 0.58f - (bob * 0.8f),
                )
                drawStageHalo(
                    center = Offset(zordCenter.x, h * 0.85f),
                    radiusX = px * 10.5f,
                    color = if (partnershipActive) MorphinGold else deployedZordDef.accentColor,
                )
                if (partnershipActive) {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(MorphinGold, CyberCyan, MorphinGold),
                            startX = deployedCenter.x,
                            endX = zordCenter.x,
                        ),
                        start = Offset(deployedCenter.x + 12f, deployedCenter.y - 8f),
                        end = Offset(zordCenter.x - 16f, zordCenter.y),
                        strokeWidth = px * (1.25f + idleWave * 0.75f),
                    )
                }
                val zordScale = (h / 185f).coerceIn(0.46f, 0.82f)
                if (partnershipActive || isReadyToClaim) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(MorphinGold.copy(alpha = 0.38f + idleWave * 0.16f), Color.Transparent),
                            center = zordCenter,
                            radius = px * 12f,
                        ),
                        radius = px * 12f,
                        center = zordCenter,
                    )
                }
                val hdZordState = if (deployedZordHasHd) {
                    when {
                        isReadyToClaim -> com.example.ui.hd2d.anim.HdZordAnimState.VICTORY
                        isDeployed -> com.example.ui.hd2d.anim.HdZordAnimState.MOVEMENT_WALK
                        else -> com.example.ui.hd2d.anim.HdZordAnimState.IDLE_MECHANICAL
                    }
                } else {
                    null
                }
                drawHd2dZordSprite(
                    center = zordCenter,
                    zordId = deployedZordDef.id,
                    primaryColor = deployedZordDef.color,
                    accentColor = deployedZordDef.accentColor,
                    isHit = false,
                    isAttacking = isReadyToClaim,
                    idleWave = if (deployedZordHasHd) hdZordLoopPhase else idleWave,
                    scale = zordScale,
                    formId = deployedZordFormId,
                    hdZordAnimState = hdZordState,
                )
            }
        }

        // Sleek Modernized Top HUD Telemetry Chips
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
                border = BorderStroke(1.dp, palette.accentRoad.copy(alpha = 0.80f)),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    text = biome.label.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 8.5.sp,
                    color = palette.accentRoad,
                    fontWeight = FontWeight.ExtraBold,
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
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

private fun DrawScope.drawStageHalo(
    center: Offset,
    radiusX: Float,
    color: Color,
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.38f), Color.Transparent),
            center = center,
            radius = radiusX,
        ),
        topLeft = Offset(center.x - radiusX, center.y - radiusX * 0.32f),
        size = Size(radiusX * 2f, radiusX * 0.64f),
    )
}

private fun DrawScope.drawBiomeLandmarks(
    biome: ExpeditionBiome,
    palette: BiomePalette,
    w: Float,
    horizonY: Float,
    px: Float,
    scrollPhase: Float,
    idleWave: Float,
) {
    val farShift = (scrollPhase * px * 18f) % (px * 18f)
    val nearShift = (scrollPhase * px * 32f) % (px * 16f)

    when (biome) {
        ExpeditionBiome.ANGEL_GROVE_HIGHWAY -> {
            // Angel Grove skyline towers + glowing cyber windows
            for (i in -1..10) {
                val bx = i * (px * 16f) - nearShift
                val bHeight = px * (7f + ((i * 5 + 3) % 7))
                val bWidth = px * 11f
                drawRect(
                    color = palette.landmarkDark,
                    topLeft = Offset(bx, horizonY - bHeight),
                    size = Size(bWidth, bHeight),
                )
                drawRect(
                    color = palette.accentRoad.copy(alpha = 0.25f),
                    topLeft = Offset(bx + px * 2f, horizonY - bHeight + px * 1.5f),
                    size = Size(px * 2.2f, px * 1.2f),
                )
                drawRect(
                    color = MorphinGold.copy(alpha = 0.22f),
                    topLeft = Offset(bx + px * 6f, horizonY - bHeight + px * 3.8f),
                    size = Size(px * 2.2f, px * 1.2f),
                )
            }
        }

        ExpeditionBiome.TURBO_SPEEDWAY -> {
            // Racing grandstands & neon crimson speedway gantry arches
            for (i in -1..8) {
                val ax = i * (px * 22f) - nearShift
                val archH = px * 11f
                drawRect(
                    color = palette.landmarkDark,
                    topLeft = Offset(ax, horizonY - archH),
                    size = Size(px * 2.2f, archH),
                )
                drawRect(
                    color = palette.accentRoad.copy(alpha = 0.55f),
                    topLeft = Offset(ax - px, horizonY - archH),
                    size = Size(px * 14f, px * 1.8f),
                )
                // Speedway floodlight glow
                drawCircle(
                    color = MorphinGold.copy(alpha = 0.45f + idleWave * 0.25f),
                    radius = px * 1.6f,
                    center = Offset(ax + px * 1.1f, horizonY - archH - px),
                )
            }
        }

        ExpeditionBiome.MOUNTAIN_CANYON -> {
            // Layered canyon mesas with glowing energy waterfall streaks
            for (i in -1..8) {
                val mx = i * (px * 20f) - farShift
                val mH = px * (8f + (i % 4) * 2.5f)
                val mesa = Path().apply {
                    moveTo(mx, horizonY)
                    lineTo(mx + px * 4f, horizonY - mH)
                    lineTo(mx + px * 14f, horizonY - mH)
                    lineTo(mx + px * 18f, horizonY)
                    close()
                }
                drawPath(mesa, color = palette.landmarkDark)
                if (i % 2 == 0) {
                    drawRect(
                        color = CyberCyan.copy(alpha = 0.48f),
                        topLeft = Offset(mx + px * 8.2f, horizonY - mH),
                        size = Size(px * 1.6f, mH),
                    )
                }
            }
        }

        ExpeditionBiome.DESERT_FOUNDRY -> {
            // Industrial foundry smokestacks & glowing emerald-amber smelter vents
            for (i in -1..9) {
                val fx = i * (px * 18f) - nearShift
                val fH = px * (8f + (i % 3) * 3f)
                drawRect(
                    color = palette.landmarkDark,
                    topLeft = Offset(fx, horizonY - fH),
                    size = Size(px * 12f, fH),
                )
                drawRect(
                    color = palette.landmarkDark.copy(alpha = 0.9f),
                    topLeft = Offset(fx + px * 2f, horizonY - fH - px * 4f),
                    size = Size(px * 2.6f, px * 4f),
                )
                drawRect(
                    color = DragonEmerald.copy(alpha = 0.45f + idleWave * 0.2f),
                    topLeft = Offset(fx + px * 3f, horizonY - px * 3.5f),
                    size = Size(px * 6f, px * 2.2f),
                )
            }
        }

        ExpeditionBiome.STARLIGHT_DUNES -> {
            // Golden pyramids & terraced desert dunes
            for (i in -1..7) {
                val dx = i * (px * 22f) - farShift
                val pH = px * (8f + (i % 3) * 2.8f)
                val pyramid = Path().apply {
                    moveTo(dx, horizonY)
                    lineTo(dx + px * 9f, horizonY - pH)
                    lineTo(dx + px * 18f, horizonY)
                    close()
                }
                drawPath(pyramid, color = palette.landmarkDark)
                drawLine(
                    color = MorphinGold.copy(alpha = 0.55f),
                    start = Offset(dx + px * 9f, horizonY - pH),
                    end = Offset(dx + px * 18f, horizonY),
                    strokeWidth = 1.6f,
                )
            }
        }

        ExpeditionBiome.COASTAL_WIND_CLIFFS -> {
            // Dramatic coastal cliffs + sweeping lighthouse beacon
            for (i in -1..7) {
                val cx = i * (px * 22f) - farShift
                val cH = px * (7f + (i % 3) * 3f)
                val cliff = Path().apply {
                    moveTo(cx, horizonY)
                    lineTo(cx + px * 3f, horizonY - cH)
                    lineTo(cx + px * 15f, horizonY - cH * 0.85f)
                    lineTo(cx + px * 19f, horizonY)
                    close()
                }
                drawPath(cliff, color = palette.landmarkDark)
            }
            // Sweeping magenta/gold lighthouse beam
            val beamOrigin = Offset(w * 0.16f, horizonY - px * 10f)
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(palette.accentRoad.copy(alpha = 0.48f), Color.Transparent),
                    startX = beamOrigin.x,
                    endX = beamOrigin.x + w * 0.55f,
                ),
                start = beamOrigin,
                end = Offset(beamOrigin.x + w * 0.55f, beamOrigin.y - px * (2f - idleWave * 4f)),
                strokeWidth = px * 2.5f,
            )
        }

        ExpeditionBiome.SUBCRAFT_VAULT -> {
            // Submerged command arches + expanding sonar rings
            for (i in -1..7) {
                val sx = i * (px * 22f) - farShift
                drawArc(
                    color = CyberCyan.copy(alpha = 0.34f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(sx, horizonY - px * 10f),
                    size = Size(px * 18f, px * 20f),
                    style = Stroke(width = px * 1.1f),
                )
            }
            val sonarRadius = px * (4f + scrollPhase * 16f)
            drawCircle(
                color = CyberCyan.copy(alpha = (1f - scrollPhase) * 0.45f),
                radius = sonarRadius,
                center = Offset(w * 0.76f, size.height * 0.24f),
                style = Stroke(width = 1.6f),
            )
        }
    }
}

private data class BiomePalette(
    val skyTop: Color,
    val skyMid: Color,
    val horizonGlow: Color,
    val groundTop: Color,
    val groundBot: Color,
    val accentRoad: Color,
    val landmarkDark: Color,
    val celestialColor: Color,
)

private fun biomePalette(biome: ExpeditionBiome): BiomePalette = when (biome) {
    ExpeditionBiome.ANGEL_GROVE_HIGHWAY -> BiomePalette(
        skyTop = Color(0xFF071124),
        skyMid = Color(0xFF153159),
        horizonGlow = Color(0xFF1F636B),
        groundTop = Color(0xFF1A2538),
        groundBot = Color(0xFF0B111C),
        accentRoad = DragonEmerald,
        landmarkDark = Color(0xFF0E1D34),
        celestialColor = CyberCyan,
    )
    ExpeditionBiome.TURBO_SPEEDWAY -> BiomePalette(
        skyTop = Color(0xFF1A0714),
        skyMid = Color(0xFF51132A),
        horizonGlow = Color(0xFF8C1E33),
        groundTop = Color(0xFF261829),
        groundBot = Color(0xFF110B16),
        accentRoad = RangerCrimson,
        landmarkDark = Color(0xFF280C1B),
        celestialColor = MorphinGold,
    )
    ExpeditionBiome.MOUNTAIN_CANYON -> BiomePalette(
        skyTop = Color(0xFF08172B),
        skyMid = Color(0xFF154372),
        horizonGlow = Color(0xFF2474A1),
        groundTop = Color(0xFF242D3E),
        groundBot = Color(0xFF111722),
        accentRoad = CyberCyan,
        landmarkDark = Color(0xFF13263E),
        celestialColor = Color(0xFF7DD3FC),
    )
    ExpeditionBiome.DESERT_FOUNDRY -> BiomePalette(
        skyTop = Color(0xFF0C1E15),
        skyMid = Color(0xFF1C4730),
        horizonGlow = Color(0xFF3E6937),
        groundTop = Color(0xFF2B271D),
        groundBot = Color(0xFF15120D),
        accentRoad = DragonEmerald,
        landmarkDark = Color(0xFF14281E),
        celestialColor = Color(0xFF6EE7B7),
    )
    ExpeditionBiome.STARLIGHT_DUNES -> BiomePalette(
        skyTop = Color(0xFF1D1306),
        skyMid = Color(0xFF563A0D),
        horizonGlow = Color(0xFF8E6216),
        groundTop = Color(0xFF3A2A13),
        groundBot = Color(0xFF1A1208),
        accentRoad = MorphinGold,
        landmarkDark = Color(0xFF2C1D09),
        celestialColor = Color(0xFFFDE68A),
    )
    ExpeditionBiome.COASTAL_WIND_CLIFFS -> BiomePalette(
        skyTop = Color(0xFF1C0A25),
        skyMid = Color(0xFF561B52),
        horizonGlow = Color(0xFF9E2B6E),
        groundTop = Color(0xFF241D37),
        groundBot = Color(0xFF110D1B),
        accentRoad = Color(0xFFEC4899),
        landmarkDark = Color(0xFF250F2F),
        celestialColor = Color(0xFFF9A8D4),
    )
    ExpeditionBiome.SUBCRAFT_VAULT -> BiomePalette(
        skyTop = Color(0xFF05101F),
        skyMid = Color(0xFF0E3052),
        horizonGlow = Color(0xFF14587B),
        groundTop = Color(0xFF142436),
        groundBot = Color(0xFF080F18),
        accentRoad = CyberCyan,
        landmarkDark = Color(0xFF0A1D32),
        celestialColor = Color(0xFF38BDF8),
    )
}
