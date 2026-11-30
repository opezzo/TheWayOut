package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * - Bespoke pre-rendered 16:9 HD pixel-art backdrops for all 7 expedition biomes with gentle
 *   parallax camera drift and crisp biome-tailored atmospheric effects.
 * - Monotonic sequence-paced HD sprite-sheet playback (`withFrameMillis` +
 *   [HdSpriteAnimationRegistry.resolveLoopPhaseForSequence]) across all HD-registered Rangers,
 *   Turbozords, Robo Racer forms, Samurai Star forms, and Megazords.
 * - Live mission choreography: Idle Patrol (`STANDARD_IDLE` / `IDLE_MECHANICAL`), Active
 *   Deployment (`BATTLE_IDLE` + periodic `WEAPON_ATTACK` / `BASIC_GRID_ATTACK` skirmish bursts,
 *   Zord `MOVEMENT_WALK` + periodic `BASIC_ATTACK` turbo rushes), Golden Partnership Resonance
 *   energy tether, and celebratory `VICTORY` animations when ready to claim.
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

    // Monotonic millisecond animation clock driven by Compose's InfiniteTransition (60 FPS + test-clock safe)
    val sceneClock = rememberInfiniteTransition(label = "exp_scene_clock_$expeditionId")
    val elapsedMsFloat by sceneClock.animateFloat(
        initialValue = 0f,
        targetValue = 60_000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "exp_elapsed_ms",
    )
    val elapsedMs = elapsedMsFloat.toLong()

    // Derived normalized phases from the monotonic clock (no jump on recomposition)
    val scrollCycleMs = if (isDeployed && !isReadyToClaim) 1350.0 else 3800.0
    val scrollPhase = ((elapsedMs.toDouble() / scrollCycleMs) % 1.0).toFloat()
    val idleCycleMs = if (isDeployed) 740.0 else 1420.0
    val rawIdleWave = ((elapsedMs.toDouble() / idleCycleMs) % 2.0).toFloat()
    val idleWave = if (rawIdleWave <= 1f) rawIdleWave else 2f - rawIdleWave

    // Periodic live Expedition skirmish choreography while actively deployed (smooth loop, zero stall)
    val deployedBurstCycleMs = 4200L
    val deployedBurstMod = elapsedMs % deployedBurstCycleMs
    val deployedAttackWindowMs = 1120L
    val deployedIsSkirmishBurst = isDeployed && !isReadyToClaim && deployedBurstMod < deployedAttackWindowMs
    val deployedBurstPhase = (deployedBurstMod.toFloat() / deployedAttackWindowMs.toFloat()).coerceIn(0f, 0.999f)

    val featuredBurstMod = (elapsedMs + 2100L) % 4800L
    val featuredAttackWindowMs = 1040L
    val featuredIsSkirmishBurst = isDeployed && !isReadyToClaim && featuredBurstMod < featuredAttackWindowMs
    val featuredBurstPhase = (featuredBurstMod.toFloat() / featuredAttackWindowMs.toFloat()).coerceIn(0f, 0.999f)

    val zordBurstMod = (elapsedMs + 1150L) % 5200L
    val zordAttackWindowMs = 1260L
    val zordIsTurboRush = isDeployed && !isReadyToClaim && zordBurstMod < zordAttackWindowMs
    val zordBurstPhase = (zordBurstMod.toFloat() / zordAttackWindowMs.toFloat()).coerceIn(0f, 0.999f)

    // Subtle seamless horizontal parallax sway on the 16:9 HD pixel-art backdrop
    val panRadians = (elapsedMs.toDouble() / if (isDeployed && !isReadyToClaim) 3600.0 else 9200.0) * 2.0 * PI
    val backdropPanFraction = sin(panRadians).toFloat() * (if (isDeployed && !isReadyToClaim) 0.032f else 0.012f)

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
                    scaleX = 1.09f
                    scaleY = 1.04f
                    translationX = size.width * backdropPanFraction
                },
        )

        // 2. Live Atmospheric VFX, Ground Conduit Sheen, Partnership Resonance & HD Sprites
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val px = (h / 34f).coerceAtLeast(2.4f)
            val horizonY = h * 0.66f

            // Subtle top & bottom framing gradients so HUD badges pop and sprites ground naturally
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ObsidianVoid.copy(alpha = 0.56f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = h * 0.28f,
                ),
                size = Size(w, h * 0.28f),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.groundBot.copy(alpha = 0.52f),
                        ObsidianVoid.copy(alpha = 0.72f),
                    ),
                    startY = horizonY,
                    endY = h,
                ),
                topLeft = Offset(0f, horizonY),
                size = Size(w, h - horizonY),
            )

            // Biome-specific live animated atmospheric accents (embers, waterfall mist, lighthouse sweep, sonar)
            drawBiomeAtmosphericOverlay(
                biome = biome,
                palette = palette,
                w = w,
                h = h,
                horizonY = horizonY,
                px = px,
                scrollPhase = scrollPhase,
                idleWave = idleWave,
                isDeployed = isDeployed && !isReadyToClaim,
            )

            // Subtle luminous Morphin highway dash pulses near the road deck
            val roadY = h * 0.88f
            val dashSpacing = px * 11.5f
            val dashOffset = scrollPhase * dashSpacing
            var x = -dashOffset
            while (x < w + dashSpacing) {
                drawRect(
                    color = palette.accentRoad.copy(alpha = if (isDeployed && !isReadyToClaim) 0.56f else 0.22f),
                    topLeft = Offset(x, roadY),
                    size = Size(px * 4.4f, px * 0.75f),
                )
                x += dashSpacing
            }

            // Crisp horizontal arcade speed streaks when actively deployed
            if (isDeployed && !isReadyToClaim) {
                for (lane in 0..3) {
                    val streakX = w - ((scrollPhase * w * 1.75f + lane * 97f) % (w + 96f))
                    val streakY = h * (0.28f + lane * 0.13f)
                    drawRect(
                        color = palette.accentRoad.copy(alpha = 0.36f),
                        topLeft = Offset(streakX, streakY),
                        size = Size(px * 8.2f, px * 0.55f),
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.30f),
                        topLeft = Offset(streakX + px * 2f, streakY),
                        size = Size(px * 4.2f, px * 0.30f),
                    )
                }
            }

            val bob = (sin(idleWave * PI).toFloat()) * (if (isDeployed) 3.0f else 1.3f)
            val spriteScale = (h / 120f).coerceIn(0.84f, 1.18f)

            // 3. Featured Mission Ranger (Left stage + grounded contact shadow & sequence-paced HD playback)
            val featuredCenter = Offset(
                x = when {
                    isDeployed -> w * 0.23f
                    deployedZordDef != null -> w * 0.30f
                    else -> w * 0.38f
                },
                y = if (featuredHasHd) h * 0.68f else h * 0.68f - bob,
            )
            drawStageHalo(
                center = Offset(featuredCenter.x, h * 0.87f),
                radiusX = px * 7.8f,
                color = featuredDef?.color ?: palette.accentRoad,
            )
            val featuredHdState = if (featuredHasHd) {
                when {
                    isReadyToClaim -> HdRangerAnimState.VICTORY
                    featuredIsSkirmishBurst -> HdRangerAnimState.BASIC_GRID_ATTACK
                    isDeployed -> HdRangerAnimState.BATTLE_IDLE
                    else -> HdRangerAnimState.STANDARD_IDLE
                }
            } else {
                null
            }
            val featuredPhase = if (featuredHasHd && featuredHdPkg != null && featuredHdState != null) {
                if (featuredIsSkirmishBurst) {
                    featuredBurstPhase
                } else {
                    HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                        sequence = featuredHdPkg.sequenceFor(featuredHdState),
                        elapsedMs = elapsedMs,
                        staggerFraction = 0.08f,
                        fallbackLoopPhase = scrollPhase,
                    )
                }
            } else {
                idleWave
            }
            val featuredPose = when {
                isReadyToClaim -> Hd2dRangerAnimPose.VICTORY
                featuredIsSkirmishBurst -> Hd2dRangerAnimPose.ATTACK_MELEE
                isDeployed && idleWave > 0.60f -> Hd2dRangerAnimPose.SELECTED
                else -> Hd2dRangerAnimPose.IDLE
            }
            val featuredAnimCategory = when {
                isReadyToClaim -> RangerAnimCategory.VICTORY
                featuredIsSkirmishBurst -> RangerAnimCategory.BASIC_ATTACK
                isDeployed -> RangerAnimCategory.MOVEMENT
                else -> RangerAnimCategory.IDLE
            }
            drawHd2dRangerBattleSprite(
                center = featuredCenter,
                rangerId = featuredRangerId,
                fallbackDef = featuredDef,
                isAttacking = featuredIsSkirmishBurst,
                idleWave = featuredPhase,
                scale = spriteScale,
                pose = featuredPose,
                suitFormId = featuredRangerSuitId,
                animCategory = featuredAnimCategory,
                hdRangerAnimState = featuredHdState,
            )

            // 4. Player-Deployed Assisting Ranger (Center stage with periodic signature weapon skirmish)
            val deployedCenter = if (isDeployed && deployedRangerId != null) {
                val lungeShift = if (deployedIsSkirmishBurst) {
                    sin(deployedBurstPhase * PI).toFloat() * px * 2.2f
                } else {
                    0f
                }
                val center = Offset(
                    x = (if (deployedZordDef != null) w * 0.51f else w * 0.63f) + lungeShift,
                    y = if (deployedHasHd) h * 0.69f else h * 0.69f - (bob * 1.15f),
                )
                drawStageHalo(
                    center = Offset(center.x, h * 0.88f),
                    radiusX = px * 8.2f,
                    color = deployedDef?.color ?: CyberCyan,
                )
                val deployedHdState = if (deployedHasHd) {
                    when {
                        isReadyToClaim -> HdRangerAnimState.VICTORY
                        deployedIsSkirmishBurst -> HdRangerAnimState.WEAPON_ATTACK
                        else -> HdRangerAnimState.BATTLE_IDLE
                    }
                } else {
                    null
                }
                val deployedPhase = if (deployedHasHd && deployedHdPkg != null && deployedHdState != null) {
                    if (deployedIsSkirmishBurst) {
                        deployedBurstPhase
                    } else {
                        HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                            sequence = deployedHdPkg.sequenceFor(deployedHdState),
                            elapsedMs = elapsedMs,
                            staggerFraction = 0.37f,
                            fallbackLoopPhase = scrollPhase,
                        )
                    }
                } else {
                    1f - idleWave
                }
                val deployedPose = when {
                    isReadyToClaim -> Hd2dRangerAnimPose.VICTORY
                    deployedIsSkirmishBurst -> Hd2dRangerAnimPose.ATTACK_MELEE
                    else -> Hd2dRangerAnimPose.SELECTED
                }
                val deployedAnimCategory = when {
                    isReadyToClaim -> RangerAnimCategory.VICTORY
                    deployedIsSkirmishBurst -> RangerAnimCategory.WEAPON_ATTACK
                    else -> RangerAnimCategory.MOVEMENT
                }
                drawHd2dRangerBattleSprite(
                    center = center,
                    rangerId = deployedRangerId,
                    fallbackDef = deployedDef,
                    isAttacking = deployedIsSkirmishBurst,
                    idleWave = deployedPhase,
                    scale = spriteScale * 1.04f,
                    pose = deployedPose,
                    suitFormId = deployedRangerSuitId,
                    animCategory = deployedAnimCategory,
                    hdRangerAnimState = deployedHdState,
                )
                // Crisp impact flash glint during active weapon slash peak
                if (deployedIsSkirmishBurst && deployedBurstPhase in 0.32f..0.62f) {
                    val sparkCenter = Offset(center.x + px * 8.5f, center.y - px * 2.0f)
                    val sparkColor = deployedDef?.color ?: palette.accentRoad
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.82f), sparkColor.copy(alpha = 0.42f), Color.Transparent),
                            center = sparkCenter,
                            radius = px * 5.2f,
                        ),
                        radius = px * 5.2f,
                        center = sparkCenter,
                    )
                }
                center
            } else {
                featuredCenter
            }

            // 5. Deployed Zord or Partner Turbo Zord (Right stage with HD movement/attack/victory sheets)
            if (deployedZordDef != null) {
                val rushOffset = if (zordIsTurboRush) sin(zordBurstPhase * PI).toFloat() * px * 2.4f else 0f
                val zordCenter = Offset(
                    x = (if (isDeployed) w * 0.81f else w * 0.74f) + rushOffset,
                    y = if (deployedZordHasHd) h * 0.60f else h * 0.60f - (bob * 0.75f),
                )
                drawStageHalo(
                    center = Offset(zordCenter.x, h * 0.88f),
                    radiusX = px * 11.2f,
                    color = if (partnershipActive) MorphinGold else deployedZordDef.accentColor,
                )
                if (partnershipActive) {
                    drawPartnershipResonanceTether(
                        start = Offset(deployedCenter.x + px * 3.5f, deployedCenter.y - px * 2.0f),
                        end = Offset(zordCenter.x - px * 5.5f, zordCenter.y + px * 0.5f),
                        scrollPhase = scrollPhase,
                        idleWave = idleWave,
                        px = px,
                    )
                }
                val zordScale = (h / 182f).coerceIn(0.48f, 0.84f)
                if (partnershipActive || isReadyToClaim) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(MorphinGold.copy(alpha = 0.34f + idleWave * 0.14f), Color.Transparent),
                            center = zordCenter,
                            radius = px * 12.5f,
                        ),
                        radius = px * 12.5f,
                        center = zordCenter,
                    )
                }
                val hdZordState = if (deployedZordHasHd) {
                    when {
                        isReadyToClaim -> HdZordAnimState.VICTORY
                        zordIsTurboRush -> HdZordAnimState.BASIC_ATTACK
                        isDeployed -> HdZordAnimState.MOVEMENT_WALK
                        else -> HdZordAnimState.IDLE_MECHANICAL
                    }
                } else {
                    null
                }
                val zordPhase = if (deployedZordHasHd && deployedZordHdPkg != null && hdZordState != null) {
                    if (zordIsTurboRush) {
                        zordBurstPhase
                    } else {
                        HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                            sequence = deployedZordHdPkg.sequenceFor(hdZordState),
                            elapsedMs = elapsedMs,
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
                    isAttacking = isReadyToClaim || zordIsTurboRush,
                    idleWave = zordPhase,
                    scale = zordScale,
                    formId = deployedZordFormId,
                    hdZordAnimState = hdZordState,
                )
            }

            // 6. Celebratory pixel starlight bursts when Mission is Ready to Claim
            if (isReadyToClaim) {
                for (i in 0..7) {
                    val sx = w * (0.12f + i * 0.11f)
                    val sy = h * (0.24f + ((i * 3) % 4) * 0.11f) - (idleWave * px * 1.4f)
                    val pulse = sin(((scrollPhase * 2f + i * 0.25f) % 1f) * PI).toFloat().coerceAtLeast(0f)
                    if (pulse > 0.15f) {
                        val r = px * (1.2f + 1.4f * pulse)
                        drawLine(
                            color = MorphinGold.copy(alpha = 0.85f * pulse),
                            start = Offset(sx - r, sy),
                            end = Offset(sx + r, sy),
                            strokeWidth = px * 0.55f,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = MorphinGold.copy(alpha = 0.85f * pulse),
                            start = Offset(sx, sy - r),
                            end = Offset(sx, sy + r),
                            strokeWidth = px * 0.55f,
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.92f * pulse),
                            radius = px * 0.45f,
                            center = Offset(sx, sy),
                        )
                    }
                }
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
                border = BorderStroke(1.dp, palette.accentRoad.copy(alpha = 0.82f)),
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
    // Grounded contact shadow ellipse + subtle Morphin rim glow
    drawOval(
        color = ObsidianVoid.copy(alpha = 0.58f),
        topLeft = Offset(center.x - radiusX * 0.92f, center.y - radiusX * 0.24f),
        size = Size(radiusX * 1.84f, radiusX * 0.48f),
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.42f), Color.Transparent),
            center = center,
            radius = radiusX,
        ),
        topLeft = Offset(center.x - radiusX, center.y - radiusX * 0.30f),
        size = Size(radiusX * 2f, radiusX * 0.60f),
    )
}

private fun DrawScope.drawPartnershipResonanceTether(
    start: Offset,
    end: Offset,
    scrollPhase: Float,
    idleWave: Float,
    px: Float,
) {
    // Outer Morphin gold glow beam
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(MorphinGold.copy(alpha = 0.45f), CyberCyan.copy(alpha = 0.55f), MorphinGold.copy(alpha = 0.45f)),
            startX = start.x,
            endX = end.x,
        ),
        start = start,
        end = end,
        strokeWidth = px * (2.2f + idleWave * 0.9f),
        cap = StrokeCap.Round,
    )
    // Crisp bright inner core
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(MorphinGold, Color.White, CyberCyan),
            startX = start.x,
            endX = end.x,
        ),
        start = start,
        end = end,
        strokeWidth = px * 0.85f,
        cap = StrokeCap.Round,
    )
    // Traveling Morphin resonance packets from Ranger to Zord
    for (p in 0..2) {
        val frac = (scrollPhase * 1.5f + p * 0.33f) % 1f
        val pxPos = start.x + (end.x - start.x) * frac
        val pyPos = start.y + (end.y - start.y) * frac
        drawCircle(
            color = if (p % 2 == 0) MorphinGold else CyberCyan,
            radius = px * 1.35f,
            center = Offset(pxPos, pyPos),
        )
        drawCircle(
            color = Color.White,
            radius = px * 0.55f,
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
    isDeployed: Boolean,
) {
    val speedMult = if (isDeployed) 1.45f else 0.7f
    when (biome) {
        ExpeditionBiome.ANGEL_GROVE_HIGHWAY -> {
            // Floating neon data motes & subtle skyline twilight glints
            for (s in 0..9) {
                val sx = ((s * 67f + (1f - scrollPhase) * w * 0.35f * speedMult) % w)
                val sy = h * (0.18f + (s % 5) * 0.10f)
                val a = if ((s + (idleWave * 4).toInt()) % 2 == 0) 0.58f else 0.22f
                drawCircle(
                    color = if (s % 2 == 0) CyberCyan.copy(alpha = a) else DragonEmerald.copy(alpha = a),
                    radius = px * 0.42f,
                    center = Offset(sx, sy),
                )
            }
        }

        ExpeditionBiome.TURBO_SPEEDWAY -> {
            // Drifting crimson-gold nitro embers & grandstand spotlight glint
            for (s in 0..10) {
                val sx = w - ((scrollPhase * w * 1.15f * speedMult + s * 61f) % w)
                val sy = h * (0.34f + (s % 5) * 0.11f) - (idleWave * px * 0.8f)
                drawRect(
                    color = if (s % 3 == 0) MorphinGold.copy(alpha = 0.65f) else RangerCrimson.copy(alpha = 0.52f),
                    topLeft = Offset(sx, sy),
                    size = Size(px * 1.4f, px * 0.55f),
                )
            }
        }

        ExpeditionBiome.MOUNTAIN_CANYON -> {
            // Drifting cyan waterfall mist particles across the canyon vista
            for (s in 0..9) {
                val sx = ((s * 73f + scrollPhase * w * 0.25f) % w)
                val sy = h * (0.28f + (s % 5) * 0.09f) + sin((scrollPhase * 2f + s) * PI).toFloat() * px
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.36f + idleWave * 0.18f),
                    radius = px * (0.55f + (s % 2) * 0.3f),
                    center = Offset(sx, sy),
                )
            }
        }

        ExpeditionBiome.DESERT_FOUNDRY -> {
            // Rising emerald-gold smelter sparks
            for (s in 0..11) {
                val sx = ((s * 59f + sin((scrollPhase * 2f + s) * PI).toFloat() * px * 2f) % w).let { if (it < 0f) it + w else it }
                val sy = horizonY - ((scrollPhase * h * 0.58f + s * 23f) % (h * 0.56f))
                drawRect(
                    color = if (s % 2 == 0) MorphinGold.copy(alpha = 0.66f) else DragonEmerald.copy(alpha = 0.58f),
                    topLeft = Offset(sx, sy),
                    size = Size(px * 0.7f, px * 0.7f),
                )
            }
        }

        ExpeditionBiome.STARLIGHT_DUNES -> {
            // Twinkling golden desert stars & warm sand glints
            for (s in 0..11) {
                val sx = ((s * 63f + (1f - scrollPhase) * 24f) % w)
                val sy = h * (0.14f + (s % 4) * 0.09f)
                val twinkle = 0.28f + 0.58f * sin(((scrollPhase * 2f + s * 0.3f) % 1f) * PI).toFloat()
                drawCircle(
                    color = if (s % 3 == 0) MorphinGold.copy(alpha = twinkle) else Color.White.copy(alpha = twinkle),
                    radius = px * 0.44f,
                    center = Offset(sx, sy),
                )
            }
        }

        ExpeditionBiome.COASTAL_WIND_CLIFFS -> {
            // Sweeping translucent magenta-gold lighthouse beacon over the pixel cliffs
            val beamOrigin = Offset(w * 0.14f, h * 0.28f)
            val sweepY = beamOrigin.y - px * (1.8f - idleWave * 4.4f)
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(palette.accentRoad.copy(alpha = 0.36f), MorphinGold.copy(alpha = 0.16f), Color.Transparent),
                    startX = beamOrigin.x,
                    endX = beamOrigin.x + w * 0.60f,
                ),
                start = beamOrigin,
                end = Offset(beamOrigin.x + w * 0.60f, sweepY),
                strokeWidth = px * 3.2f,
                cap = StrokeCap.Round,
            )
        }

        ExpeditionBiome.SUBCRAFT_VAULT -> {
            // Expanding cyan deep-sea sonar rings & rising bioluminescent bubbles
            val sonarCenter = Offset(w * 0.78f, h * 0.26f)
            val sonarRadius = px * (3.5f + scrollPhase * 15f)
            drawCircle(
                color = CyberCyan.copy(alpha = (1f - scrollPhase) * 0.44f),
                radius = sonarRadius,
                center = sonarCenter,
                style = Stroke(width = 1.6f),
            )
            for (b in 0..7) {
                val bx = ((b * 79f + 22f) % w)
                val by = h - ((scrollPhase * h * 0.85f + b * 31f) % (h * 0.85f))
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.42f),
                    radius = px * (0.45f + (b % 2) * 0.25f),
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
