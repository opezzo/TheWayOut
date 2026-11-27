package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.sin

/**
 * Animated retro pixel-art Expedition scene displaying:
 * - Biome-specific scrolling pixel environment (Angel Grove Highway, Turbo Speedway, Canyon, Foundry, Dunes, Cliffs, Subcraft Vault)
 * - Featured Mission Ranger always visible on the left
 * - Player-Deployed Ranger assisting side-by-side (not replacing!) in active motion when deployed
 * - Deployed Zord retro pixel mecha icon/unit & golden Partnership link pulse when partnership passive is active
 * - Standard idle patrol animation when undeployed
 */
@Composable
fun ExpeditionPixelSceneCanvas(
    expeditionId: String,
    biome: ExpeditionBiome,
    featuredRangerId: String,
    deployedRangerId: String?,
    deployedZordId: String?,
    deployedRangerSuitId: String? = null,
    partnershipActive: Boolean = false,
    isReadyToClaim: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val isDeployed = !deployedRangerId.isNullOrBlank()
    val featuredDef = remember(featuredRangerId) { GameCatalog.getRanger(featuredRangerId) }
    val deployedDef = remember(deployedRangerId) { deployedRangerId?.let { GameCatalog.getRanger(it) } }
    val deployedZordDef = remember(deployedZordId) { deployedZordId?.let { GameCatalog.getZord(it) } }

    val featuredHasHd = remember(featuredRangerId) {
        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(featuredRangerId, null) != null
    }
    val deployedHasHd = remember(deployedRangerId, deployedRangerSuitId) {
        deployedRangerId != null &&
            com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(deployedRangerId, deployedRangerSuitId) != null
    }
    val deployedZordHasHd = remember(deployedZordDef?.id) {
        deployedZordDef != null &&
            com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(deployedZordDef.id, "") != null
    }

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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(12.dp))
            .testTag("expedition_pixel_scene_$expeditionId"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val px = (h / 32f).coerceAtLeast(2.5f)

            // 1. Biome Sky & Horizon Backdrop
            val (skyTop, skyMid, groundTop, groundBot, accentRoad) = biomePalette(biome)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(skyTop, skyMid, groundTop),
                    startY = 0f,
                    endY = h * 0.68f,
                ),
                size = Size(w, h * 0.68f),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(groundTop, groundBot),
                    startY = h * 0.68f,
                    endY = h,
                ),
                topLeft = Offset(0f, h * 0.68f),
                size = Size(w, h * 0.32f),
            )

            // 2. Retro Pixel Horizon Silhouettes (parallax scrolling)
            val parallaxShift = scrollPhase * (px * 24f)
            val silhouetteColor = skyMid.copy(alpha = 0.72f)
            for (i in -1..14) {
                val baseX = i * (px * 12f) - (parallaxShift % (px * 12f))
                val peakH = px * (5f + ((i * 7) % 5).coerceAtLeast(1))
                drawRect(
                    color = silhouetteColor,
                    topLeft = Offset(baseX, h * 0.68f - peakH),
                    size = Size(px * 9f, peakH),
                )
                drawRect(
                    color = accentRoad.copy(alpha = 0.22f),
                    topLeft = Offset(baseX + px * 2f, h * 0.68f - peakH + px),
                    size = Size(px * 2f, px),
                )
            }

            // 3. Pixel Stars / Energy Motes in upper sky
            for (s in 0..11) {
                val sx = ((s * 67f + (1f - scrollPhase) * 32f) % w)
                val sy = px * (2f + (s % 5) * 2.1f)
                val twinkle = if ((s + (idleWave * 4).toInt()) % 2 == 0) 0.75f else 0.3f
                drawRect(
                    color = Color.White.copy(alpha = twinkle),
                    topLeft = Offset(sx, sy),
                    size = Size(px * 0.9f, px * 0.9f),
                )
            }

            // 4. Scrolling Pixel Track / Highway Dash Lines
            val roadY = h * 0.80f
            drawRect(
                color = accentRoad.copy(alpha = 0.35f),
                topLeft = Offset(0f, h * 0.68f),
                size = Size(w, px * 1.1f),
            )
            val dashSpacing = px * 10f
            val dashOffset = (scrollPhase * dashSpacing)
            var x = -dashOffset
            while (x < w + dashSpacing) {
                drawRect(
                    color = accentRoad.copy(alpha = if (isDeployed) 0.85f else 0.40f),
                    topLeft = Offset(x, roadY),
                    size = Size(px * 4.5f, px * 1.2f),
                )
                x += dashSpacing
            }

            // Motion speed streaks when actively deployed
            if (isDeployed && !isReadyToClaim) {
                for (lane in 0..3) {
                    val streakX = ((w - ((scrollPhase * w * 1.6f + lane * 97f) % (w + 90f))))
                    val streakY = h * (0.28f + lane * 0.14f)
                    drawRect(
                        color = accentRoad.copy(alpha = 0.32f),
                        topLeft = Offset(streakX, streakY),
                        size = Size(px * 7f, px * 0.8f),
                    )
                }
            }

            val bob = (sin(idleWave * PI).toFloat()) * (if (isDeployed) 3.5f else 1.5f)
            val spriteScale = (h / 118f).coerceIn(0.82f, 1.12f)

            // 5. Featured Mission Ranger (Always present on left; leads patrol or co-operates when assisted)
            val featuredCenter = Offset(
                x = if (isDeployed) w * 0.25f else w * 0.36f,
                y = if (featuredHasHd) h * 0.67f else h * 0.67f - bob,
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
                animCategory = featuredAnimCategory,
                hdRangerAnimState = featuredHdState,
            )

            // 6. Player-Deployed Assisting Ranger (Side-by-side assisting, never replacing Featured Ranger)
            if (isDeployed && deployedRangerId != null) {
                val deployedCenter = Offset(
                    x = if (deployedZordDef != null) w * 0.52f else w * 0.62f,
                    y = if (deployedHasHd) h * 0.68f else h * 0.68f - (bob * 1.25f),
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
                    center = deployedCenter,
                    rangerId = deployedRangerId,
                    fallbackDef = deployedDef,
                    idleWave = if (deployedHasHd) (hdRangerLoopPhase + 0.35f) % 1f else 1f - idleWave,
                    scale = spriteScale * 1.03f,
                    pose = deployedPose,
                    suitFormId = deployedRangerSuitId,
                    animCategory = deployedAnimCategory,
                    hdRangerAnimState = deployedHdState,
                )

                // 7. Deployed Zord Pixel Unit + Partnership Resonance Link
                if (deployedZordDef != null) {
                    val zordCenter = Offset(
                        x = w * 0.81f,
                        y = if (deployedZordHasHd) h * 0.58f else h * 0.58f - (bob * 0.8f),
                    )
                    if (partnershipActive) {
                        // Golden resonance link between Player Ranger and Partner Zord
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(MorphinGold, CyberCyan, MorphinGold),
                                startX = deployedCenter.x,
                                endX = zordCenter.x,
                            ),
                            start = Offset(deployedCenter.x + 12f, deployedCenter.y - 8f),
                            end = Offset(zordCenter.x - 16f, zordCenter.y),
                            strokeWidth = px * (1.2f + idleWave * 0.8f),
                        )
                    }
                    val zordScale = (h / 185f).coerceIn(0.46f, 0.78f)
                    if (partnershipActive || isReadyToClaim) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(MorphinGold.copy(alpha = 0.34f + idleWave * 0.16f), Color.Transparent),
                                center = zordCenter,
                                radius = px * 11f,
                            ),
                            radius = px * 11f,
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
                        hdZordAnimState = hdZordState,
                    )
                }
            }
        }

        // Non-obstructive top HUD chips (aligned to upper edges above sprites)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    text = biome.label.uppercase(),
                    fontSize = 9.sp,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Surface(
                color = ObsidianVoid.copy(alpha = 0.85f),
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
                    fontSize = 9.sp,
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

private data class BiomePalette(
    val skyTop: Color,
    val skyMid: Color,
    val groundTop: Color,
    val groundBot: Color,
    val accentRoad: Color,
)

private fun biomePalette(biome: ExpeditionBiome): BiomePalette = when (biome) {
    ExpeditionBiome.ANGEL_GROVE_HIGHWAY -> BiomePalette(
        skyTop = Color(0xFF0B1426),
        skyMid = Color(0xFF1B3358),
        groundTop = Color(0xFF1D2738),
        groundBot = Color(0xFF0E131D),
        accentRoad = DragonEmerald,
    )
    ExpeditionBiome.TURBO_SPEEDWAY -> BiomePalette(
        skyTop = Color(0xFF1A0B18),
        skyMid = Color(0xFF4B1426),
        groundTop = Color(0xFF241B29),
        groundBot = Color(0xFF110D16),
        accentRoad = RangerCrimson,
    )
    ExpeditionBiome.MOUNTAIN_CANYON -> BiomePalette(
        skyTop = Color(0xFF091B2D),
        skyMid = Color(0xFF17446E),
        groundTop = Color(0xFF282D3B),
        groundBot = Color(0xFF131822),
        accentRoad = CyberCyan,
    )
    ExpeditionBiome.DESERT_FOUNDRY -> BiomePalette(
        skyTop = Color(0xFF101F18),
        skyMid = Color(0xFF1F4733),
        groundTop = Color(0xFF2D271E),
        groundBot = Color(0xFF17130E),
        accentRoad = DragonEmerald,
    )
    ExpeditionBiome.STARLIGHT_DUNES -> BiomePalette(
        skyTop = Color(0xFF1E1709),
        skyMid = Color(0xFF4F3B12),
        groundTop = Color(0xFF3A2C16),
        groundBot = Color(0xFF1C140A),
        accentRoad = MorphinGold,
    )
    ExpeditionBiome.COASTAL_WIND_CLIFFS -> BiomePalette(
        skyTop = Color(0xFF1E0D24),
        skyMid = Color(0xFF541E4A),
        groundTop = Color(0xFF241F35),
        groundBot = Color(0xFF120F1C),
        accentRoad = Color(0xFFEC4899),
    )
    ExpeditionBiome.SUBCRAFT_VAULT -> BiomePalette(
        skyTop = Color(0xFF081421),
        skyMid = Color(0xFF143554),
        groundTop = Color(0xFF172536),
        groundBot = Color(0xFF091018),
        accentRoad = CyberCyan,
    )
}
