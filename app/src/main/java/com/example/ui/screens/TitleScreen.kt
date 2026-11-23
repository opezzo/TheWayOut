package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Futuristic Command Center Title Screen shown at launch before entering the main Command Hub.
 * Features animated holographic radar rings, Morphin Grid energy beams, scanlines,
 * bold RANGER SAGA emblem, and an accessible pulsing TAP TO PLAY trigger.
 */
@Composable
fun TitleScreen(
    isInitializing: Boolean,
    errorMessage: String? = null,
    onTapToPlay: () -> Unit,
    onRetryInit: (() -> Unit)? = null,
    onSwitchOffline: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "titleScreenAnim")
    val radarPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radarPhase",
    )
    val scanlinePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scanlinePhase",
    )
    val ctaPulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ctaPulse",
    )

    val screenTapSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .clickable(
                interactionSource = screenTapSource,
                indication = null,
                enabled = !isInitializing && errorMessage == null,
                onClickLabel = "Tap to play Ranger Saga",
                onClick = onTapToPlay,
            )
            .testTag("title_screen_root"),
    ) {
        // 1. High-Res 9:16 Command Center Illustration Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_title_command_center),
            contentDescription = "Command Center holographic bridge",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // 2. Dramatic Depth Vignette for Crisp Typography Contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianVoid.copy(alpha = 0.72f),
                            0.26f to ObsidianVoid.copy(alpha = 0.24f),
                            0.55f to ObsidianVoid.copy(alpha = 0.18f),
                            0.78f to ObsidianVoid.copy(alpha = 0.74f),
                            1.0f to ObsidianVoid.copy(alpha = 0.94f),
                        ),
                    ),
                ),
        )

        // 3. Animated Holographic Radar Rings, Morphin Light Beams & Sweeping Scanlines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val globeCenter = Offset(w * 0.5f, h * 0.30f)
            val baseR = min(w, h) * 0.30f

            // Volumetric Morphin Grid Glow Halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CyberCyan.copy(alpha = 0.24f * ctaPulse),
                        MorphinGold.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = globeCenter,
                    radius = baseR * 1.65f,
                ),
                radius = baseR * 1.65f,
                center = globeCenter,
            )

            // Concentric Rotating Holographic Radar Rings
            drawCircle(
                color = CyberCyan.copy(alpha = 0.42f),
                radius = baseR * 0.94f,
                center = globeCenter,
                style = Stroke(width = 1.8f),
            )
            drawCircle(
                color = MorphinGold.copy(alpha = 0.34f),
                radius = baseR * 1.12f,
                center = globeCenter,
                style = Stroke(width = 1.4f),
            )

            // Rotating Orbital Nodes on Outer Ring
            for (i in 0 until 6) {
                val angle = radarPhase + i * (PI / 3.0).toFloat()
                val rx = globeCenter.x + cos(angle) * baseR * 1.12f
                val ry = globeCenter.y + sin(angle) * baseR * 1.12f
                drawCircle(
                    color = if (i % 2 == 0) MorphinGold else CyberCyan,
                    radius = if (i % 2 == 0) 4.2f else 3.2f,
                    center = Offset(rx, ry),
                )
            }

            // Counter-rotating Inner Radar Arc Ticks
            for (i in 0 until 8) {
                val angle = -radarPhase * 1.3f + i * (PI / 4.0).toFloat()
                val sx = globeCenter.x + cos(angle) * baseR * 0.88f
                val sy = globeCenter.y + sin(angle) * baseR * 0.88f
                val ex = globeCenter.x + cos(angle) * baseR * 1.00f
                val ey = globeCenter.y + sin(angle) * baseR * 1.00f
                drawLine(
                    color = CyberCyan.copy(alpha = 0.55f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = 2f,
                )
            }

            // Sweeping Horizontal Holographic Scanline
            val scanY = h * scanlinePhase
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        CyberCyan.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    startY = scanY - 26f,
                    endY = scanY + 26f,
                ),
                topLeft = Offset(0f, scanY - 26f),
                size = Size(w, 52f),
            )

            // Ambient Twinkling Command Console Particles
            val particles = listOf(
                Triple(0.14f, 0.22f, 0.0f),
                Triple(0.86f, 0.20f, 0.3f),
                Triple(0.18f, 0.62f, 0.6f),
                Triple(0.82f, 0.58f, 0.8f),
                Triple(0.28f, 0.44f, 0.45f),
                Triple(0.74f, 0.41f, 0.15f),
            )
            particles.forEach { (fx, fy, offset) ->
                val p = (scanlinePhase + offset) % 1f
                val alpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.72f
                drawCircle(
                    color = if (offset > 0.4f) MorphinGold.copy(alpha = alpha) else CyberCyan.copy(alpha = alpha),
                    radius = 3.5f,
                    center = Offset(w * fx, h * fy - p * 18f),
                )
            }

            // Sleek HUD Corner Frame Brackets
            val pad = 26f
            val len = 30f
            val bracketColor = CyberCyan.copy(alpha = 0.55f)
            drawLine(bracketColor, Offset(pad, pad), Offset(pad + len, pad), 2.5f)
            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + len), 2.5f)
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad - len, pad), 2.5f)
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + len), 2.5f)
        }

        // 4. Foreground Title Emblem & Interactive TAP TO PLAY Deck
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Upper-Center: Bold RANGER SAGA Title Emblem
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 18.dp),
            ) {
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.80f),
                    border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MorphinGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "COMMAND CENTER UPLINK ONLINE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                            color = CyberCyan,
                        )
                    }
                }

                // Metallic Morphin Lightning Crest
                Canvas(modifier = Modifier.size(44.dp)) {
                    val bolt = Path().apply {
                        moveTo(size.width * 0.58f, 0f)
                        lineTo(size.width * 0.20f, size.height * 0.54f)
                        lineTo(size.width * 0.48f, size.height * 0.54f)
                        lineTo(size.width * 0.36f, size.height)
                        lineTo(size.width * 0.82f, size.height * 0.42f)
                        lineTo(size.width * 0.54f, size.height * 0.42f)
                        close()
                    }
                    drawPath(bolt, color = MorphinGold)
                    drawPath(bolt, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 1.8f))
                }

                Text(
                    text = "RANGER SAGA",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.8.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("title_screen_logo"),
                )

                Surface(
                    color = RangerCrimson.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "MORPHIN GRID • TACTICAL 6v6 RPG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }

            // Lower-Center: Pulsing TAP TO PLAY CTA & Initialization Status
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(bottom = 14.dp),
            ) {
                if (errorMessage != null) {
                    Surface(
                        color = SteelSurface.copy(alpha = 0.94f),
                        border = BorderStroke(1.2.dp, RangerCrimson),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (onRetryInit != null) {
                                    Button(
                                        onClick = onRetryInit,
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Text("RETRY", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                if (onSwitchOffline != null) {
                                    OutlinedButton(
                                        onClick = onSwitchOffline,
                                        border = BorderStroke(1.dp, MorphinGold),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Text("OFFLINE MODE", color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        onClick = { if (!isInitializing) onTapToPlay() },
                        enabled = !isInitializing,
                        color = ObsidianVoid.copy(alpha = 0.86f),
                        border = BorderStroke(2.dp, MorphinGold.copy(alpha = ctaPulse)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .semantics {
                                contentDescription = if (isInitializing) {
                                    "Initializing Ranger Saga Command Center"
                                } else {
                                    "Tap to play Ranger Saga"
                                }
                            }
                            .testTag("title_screen_tap_to_play"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            if (isInitializing) {
                                CircularProgressIndicator(
                                    color = CyberCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "INITIALIZING COMMAND GRID...",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.4.sp,
                                    color = CyberCyan,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = MorphinGold.copy(alpha = ctaPulse),
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "TAP TO PLAY",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.2.sp,
                                    color = MorphinGold.copy(alpha = ctaPulse),
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isInitializing) {
                            "Syncing Rangers, Zords & Battle Tower telemetry"
                        } else {
                            "Tap anywhere to enter the Command Center"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isInitializing) DragonEmerald else TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
