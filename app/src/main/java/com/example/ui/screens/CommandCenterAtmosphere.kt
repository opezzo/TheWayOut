package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PlayerProfile
import com.example.model.StoryEpisodeDef
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.ArcadeScanlineOverlay
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Full-bleed HD 32-bit pixel-art Command Center backdrop with pulsing plasma conduits,
 * rising pixel-snapped Morphin Grid motes, blinking arcade console LEDs, and subtle CRT scanlines.
 */
@Composable
fun CommandCenterLiveBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "commandCenterAlive")
    val pillarPulse by transition.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.68f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pillarPulse",
    )
    val motePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "motePhase",
    )
    val blinkPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "blinkPhase",
    )

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_pixel_command_backdrop),
            contentDescription = "Command Center HD Pixel Interior",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianVoid.copy(alpha = 0.50f),
                            0.35f to ObsidianVoid.copy(alpha = 0.64f),
                            0.72f to ObsidianVoid.copy(alpha = 0.80f),
                            1.0f to ObsidianVoid.copy(alpha = 0.92f),
                        ),
                    ),
                ),
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val px = 3.dp.toPx()

            // Pulsing central neon Morphin aura
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ArcadeNeonCyan.copy(alpha = 0.16f * pillarPulse),
                        ArcadeNeonGold.copy(alpha = 0.10f * pillarPulse),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.50f, h * 0.22f),
                    radius = w * 0.65f,
                ),
            )

            // Pixel-snapped rising Morphin Grid energy squares
            for (i in 0 until 14) {
                val seedX = ((i * 67 + 23) % 100) / 100f
                val progress = (motePhase + i * 0.071f) % 1f
                val rawX = w * seedX + sin(progress * PI * 2.0 + i).toFloat() * 10f
                val rawY = h * (1f - progress)
                val sx = floor(rawX / px) * px
                val sy = floor(rawY / px) * px
                val alpha = sin(progress * PI).toFloat().coerceIn(0f, 1f) * 0.62f
                val moteColor = when (i % 3) {
                    0 -> ArcadeNeonGold
                    1 -> ArcadeNeonCyan
                    else -> DragonEmerald
                }
                drawRect(
                    color = moteColor.copy(alpha = alpha),
                    topLeft = Offset(sx, sy),
                    size = Size(px * 1.4f, px * 1.4f),
                )
            }

            // Twinkling square arcade LEDs along perimeter
            val ledColors = listOf(RangerCrimson, ArcadeNeonGold, DragonEmerald, ArcadeNeonCyan)
            for (i in 0 until 8) {
                val lx = floor((w * (0.08f + i * 0.12f)) / px) * px
                val ly = floor((h * (0.88f + (i % 2) * 0.025f)) / px) * px
                val on = ((blinkPhase * 8f).toInt() + i) % 3 != 0
                drawRect(
                    color = ledColors[i % ledColors.size].copy(alpha = if (on) 0.72f else 0.14f),
                    topLeft = Offset(lx, ly),
                    size = Size(px * 1.6f, px * 1.6f),
                )
            }
        }

        ArcadeScanlineOverlay(lineAlpha = 0.06f, spacingDp = 4.dp)
    }
}

/**
 * Interactive Command Center Console Card featuring an animated pixel-art Viewing Globe radar sweep,
 * live rotating Zordon/Alpha telemetry feed, blinking status lights, and Commander rank bar.
 */
@Composable
fun LiveViewingGlobeConsole(
    profile: PlayerProfile,
    currentEpisode: StoryEpisodeDef,
    activeZordName: String,
    activeClanName: String?,
    modifier: Modifier = Modifier,
) {
    val ambientFeed = remember(currentEpisode.episodeNumber, activeZordName, activeClanName, profile.supplyKeys) {
        listOf(
            "ALPHA 5: Morphin Grid harmonics at 99.8% — ready to teleport!",
            "VIEWING GLOBE: Tracking seismic spike in ${currentEpisode.title}",
            "ZORD HANGAR: $activeZordName reactor core idling at peak charge",
            if (activeClanName != null) "CLAN LINK: [$activeClanName] War Room relay online" else "COMMAND LINK: Expeditions & Battle Towers active",
            "SUPPLY TELEPORT: ${profile.supplyKeys} Supply Pod keys ready in Vault",
        )
    }
    var feedIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(ambientFeed.size) {
        while (true) {
            delay(3800L)
            feedIndex = (feedIndex + 1) % ambientFeed.size
        }
    }

    val radarTransition = rememberInfiniteTransition(label = "viewingGlobe")
    val radarAngle by radarTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radarAngle",
    )
    val blipPulse by radarTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "blipPulse",
    )

    ArcadePixelPanel(
        borderColor = ArcadeNeonGold.copy(alpha = 0.85f),
        backgroundColor = ArcadePanelDeep.copy(alpha = 0.90f),
        onClick = { feedIndex = (feedIndex + 1) % ambientFeed.size },
        modifier = modifier
            .fillMaxWidth()
            .testTag("command_center_live_console"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(DragonEmerald.copy(alpha = blipPulse)),
                    )
                    Text(
                        text = "COMMAND CENTER • LIVE BRIDGE",
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DragonEmerald,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ConsoleStatusLed("GRID", DragonEmerald, blipPulse > 0.35f)
                    ConsoleStatusLed("ZORD", MorphinGold, blipPulse < 0.85f)
                    ConsoleStatusLed("ALERT", RangerCrimson, blipPulse > 0.55f)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ArcadePixelBadge(
                            text = "LV.${profile.level} CMD",
                            accent = RangerCrimson,
                            backgroundColor = RangerCrimson,
                            textColor = Color.White,
                        )
                        Text(
                            text = "${profile.completedMissions} OPS CLEARED",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = profile.callsign.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ArcadeSegmentedBar(
                        progress = (profile.xp.toFloat() / 200f).coerceIn(0f, 1f),
                        fillColor = MorphinGold,
                        segments = 12,
                        height = 8.dp,
                    )
                    Text(
                        text = "XP ${profile.xp}/200 • Missions Cleared: ${profile.completedMissions}",
                        fontSize = 10.sp,
                        color = TextSecondary,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .background(ObsidianVoid.copy(alpha = 0.92f), ArcadePixelShapeSmall),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.42f
                        drawRect(ArcadePixelOutline, Offset.Zero, size, style = Stroke(3f))
                        drawCircle(DragonEmerald.copy(alpha = 0.45f), radius = r, center = Offset(cx, cy), style = Stroke(2f))
                        drawCircle(DragonEmerald.copy(alpha = 0.30f), radius = r * 0.65f, center = Offset(cx, cy), style = Stroke(1.5f))
                        drawLine(DragonEmerald.copy(alpha = 0.25f), Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1f)
                        drawLine(DragonEmerald.copy(alpha = 0.25f), Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1f)

                        val rad = radarAngle * (PI / 180.0)
                        val ex = cx + cos(rad).toFloat() * r
                        val ey = cy + sin(rad).toFloat() * r
                        drawLine(MorphinGold.copy(alpha = 0.9f), Offset(cx, cy), Offset(ex, ey), strokeWidth = 2.5f)
                        drawRect(
                            color = RangerCrimson.copy(alpha = blipPulse),
                            topLeft = Offset(cx + r * 0.38f, cy - r * 0.32f),
                            size = Size(6f, 6f),
                        )
                        drawRect(
                            color = MorphinGold.copy(alpha = 0.9f),
                            topLeft = Offset(cx - r * 0.36f, cy + r * 0.28f),
                            size = Size(5f, 5f),
                        )
                    }
                }
            }

            Surface(
                color = SteelSurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BorderSteel),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = ambientFeed[feedIndex],
                    transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
                    label = "ambientTicker",
                ) { tickerText ->
                    Text(
                        text = tickerText,
                        style = MaterialTheme.typography.labelSmall,
                        color = RangerYellow,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsoleStatusLed(label: String, color: Color, lit: Boolean) {
    Surface(
        color = color.copy(alpha = if (lit) 0.24f else 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = if (lit) 0.9f else 0.3f)),
        shape = ArcadePixelShapeSmall,
    ) {
        Text(
            text = label,
            fontFamily = PixelifySansFamily,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (lit) color else TextSecondary.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}
