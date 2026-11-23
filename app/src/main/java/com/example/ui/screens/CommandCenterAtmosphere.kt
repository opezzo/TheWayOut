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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed living Command Center interior backdrop with pulsing plasma tube light,
 * rising Morphin Grid energy motes, blinking console indicators, and retro CRT scanlines.
 */
@Composable
fun CommandCenterLiveBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "commandCenterAlive")
    val pillarPulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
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
            painter = painterResource(id = R.drawable.img_command_center_interior),
            contentDescription = "Command Center Interior",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Atmospheric readability gradient preserving the glowing plasma tube & Viewing Globe
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianVoid.copy(alpha = 0.42f),
                            0.35f to ObsidianVoid.copy(alpha = 0.56f),
                            0.72f to ObsidianVoid.copy(alpha = 0.76f),
                            1.0f to ObsidianVoid.copy(alpha = 0.90f),
                        ),
                    ),
                ),
        )

        // Living animated energy pillar shimmer, floating motes, and twinkling console LEDs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Pulsing energy aura around central plasma pillar
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MorphinGold.copy(alpha = 0.20f * pillarPulse),
                        DragonEmerald.copy(alpha = 0.14f * pillarPulse),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.50f, h * 0.24f),
                    radius = w * 0.65f,
                ),
            )

            // Subtle horizontal Command Center monitor scanlines
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f,
                )
                y += 10f
            }

            // Rising Morphin Grid energy motes floating inside the Command Center
            for (i in 0 until 16) {
                val seedX = ((i * 67 + 23) % 100) / 100f
                val progress = (motePhase + i * 0.0625f) % 1f
                val mx = w * seedX + sin(progress * PI * 2.0 + i).toFloat() * 14f
                val my = h * (1f - progress)
                val alpha = sin(progress * PI).toFloat().coerceIn(0f, 1f) * 0.65f
                val moteColor = when (i % 3) {
                    0 -> MorphinGold
                    1 -> DragonEmerald
                    else -> RangerYellow
                }
                drawCircle(
                    color = moteColor.copy(alpha = alpha),
                    radius = 2.5f + (i % 3) * 1.3f,
                    center = Offset(mx, my),
                )
            }

            // Twinkling retro console LEDs near bottom console perimeter
            val ledColors = listOf(RangerCrimson, MorphinGold, DragonEmerald, RangerYellow)
            for (i in 0 until 8) {
                val lx = w * (0.10f + i * 0.115f)
                val ly = h * (0.86f + (i % 2) * 0.03f)
                val on = ((blinkPhase * 8f).toInt() + i) % 3 != 0
                drawCircle(
                    color = ledColors[i % ledColors.size].copy(alpha = if (on) 0.72f else 0.15f),
                    radius = 4f,
                    center = Offset(lx, ly),
                )
            }
        }
    }
}

/**
 * Interactive Command Center Console Card featuring an animated Viewing Globe radar sweep,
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
            if (activeClanName != null) "CLAN LINK: [$activeClanName] War Room relay online" else "COMMAND LINK: Join a Clan to activate shared Clan Zord",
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

    Surface(
        color = CommandDeck.copy(alpha = 0.84f),
        border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { feedIndex = (feedIndex + 1) % ambientFeed.size }
            .testTag("command_center_live_console"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Live Telemetry Strip: Blinking Command Center LEDs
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
                            .clip(CircleShape)
                            .background(DragonEmerald.copy(alpha = blipPulse)),
                    )
                    Text(
                        text = "COMMAND CENTER • LIVE BRIDGE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = DragonEmerald,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    ConsoleStatusLed("GRID", DragonEmerald, blipPulse > 0.35f)
                    ConsoleStatusLed("ZORD", MorphinGold, blipPulse < 0.85f)
                    ConsoleStatusLed("ALERT", RangerCrimson, blipPulse > 0.55f)
                }
            }

            // Main Console Row: Commander Identity + Live Animated Viewing Globe Radar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = RangerCrimson,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "LV.${profile.level} COMMANDER",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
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
                    LinearProgressIndicator(
                        progress = { (profile.xp.toFloat() / 200f).coerceIn(0f, 1f) },
                        color = MorphinGold,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                    Text(
                        text = "XP ${profile.xp}/200 • Missions Cleared: ${profile.completedMissions}",
                        fontSize = 10.sp,
                        color = TextSecondary,
                    )
                }

                // Live Animated Viewing Globe Radar
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(ObsidianVoid.copy(alpha = 0.88f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.44f

                        drawCircle(DragonEmerald.copy(alpha = 0.45f), radius = r, center = Offset(cx, cy), style = Stroke(2f))
                        drawCircle(DragonEmerald.copy(alpha = 0.30f), radius = r * 0.65f, center = Offset(cx, cy), style = Stroke(1.5f))
                        drawCircle(DragonEmerald.copy(alpha = 0.25f), radius = r * 0.32f, center = Offset(cx, cy), style = Stroke(1.2f))

                        // Crosshairs
                        drawLine(DragonEmerald.copy(alpha = 0.25f), Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1f)
                        drawLine(DragonEmerald.copy(alpha = 0.25f), Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1f)

                        // Sweeping golden-emerald radar beam
                        val rad = radarAngle * (PI / 180.0)
                        val ex = cx + cos(rad).toFloat() * r
                        val ey = cy + sin(rad).toFloat() * r
                        drawLine(MorphinGold.copy(alpha = 0.9f), Offset(cx, cy), Offset(ex, ey), strokeWidth = 2.5f)

                        // Pulsing threat & ally blips
                        drawCircle(
                            color = RangerCrimson.copy(alpha = blipPulse),
                            radius = 4.5f,
                            center = Offset(cx + r * 0.42f, cy - r * 0.28f),
                        )
                        drawCircle(
                            color = MorphinGold.copy(alpha = 0.9f),
                            radius = 3.5f,
                            center = Offset(cx - r * 0.32f, cy + r * 0.30f),
                        )
                    }
                }
            }

            // Rotating Live Alpha-5 / Viewing Globe Telemetry Ticker
            Surface(
                color = SteelSurface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(10.dp),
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsoleStatusLed(label: String, color: Color, lit: Boolean) {
    Surface(
        color = color.copy(alpha = if (lit) 0.22f else 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = if (lit) 0.85f else 0.3f)),
        shape = RoundedCornerShape(4.dp),
    ) {
        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (lit) color else TextSecondary.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}
