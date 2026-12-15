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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.ArcadeScanlineOverlay
import com.example.viewmodel.StartupRecoveryUiState
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.PressStart2PFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/**
 * 1990s HD Pixel-Art Arcade Title Screen shown at launch before entering the Command Hub.
 * Features HD pixel Command Center artwork, stepped arcade radar/particles, CRT scanlines,
 * retro arcade marquee logo, and blinking PRESS START / TAP TO PLAY trigger.
 */
@Composable
fun TitleScreen(
    isInitializing: Boolean,
    errorMessage: String? = null,
    recoveryState: StartupRecoveryUiState = StartupRecoveryUiState.Initializing,
    onTapToPlay: () -> Unit,
    onRetryInit: (() -> Unit)? = null,
    onSwitchOffline: (() -> Unit)? = null,
    onRequestSignIn: (() -> Unit)? = null,
    onReturnToTitle: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "titleScreenAnim")
    val radarPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radarPhase",
    )
    val scanlinePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scanlinePhase",
    )
    val ctaPulse by transition.animateFloat(
        initialValue = 0.50f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ctaPulse",
    )

    val screenTapSource = remember { MutableInteractionSource() }
    var dismissedToTitlePreview by remember(recoveryState, errorMessage) { mutableStateOf(false) }
    val hasBlockingRecoveryError = recoveryState.isBlockingError || errorMessage != null
    val showRecoveryCard = hasBlockingRecoveryError && !dismissedToTitlePreview
    val effectiveInitializing = isInitializing && !hasBlockingRecoveryError

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .then(
                if (!effectiveInitializing && !showRecoveryCard) {
                    Modifier.clickable(
                        interactionSource = screenTapSource,
                        indication = null,
                        onClickLabel = "Tap to play Ranger Saga",
                        onClick = {
                            dismissedToTitlePreview = false
                            onTapToPlay()
                        },
                    )
                } else {
                    Modifier
                },
            )
            .testTag("title_screen_root"),
    ) {
        // 1. HD 32-Bit Pixel-Art Command Center Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_pixel_title_command_center),
            contentDescription = "Command Center HD pixel-art bridge",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // 2. High-Contrast Arcade Vignette for Crisp Marquee Readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianVoid.copy(alpha = 0.78f),
                            0.28f to ObsidianVoid.copy(alpha = 0.28f),
                            0.55f to ObsidianVoid.copy(alpha = 0.22f),
                            0.78f to ObsidianVoid.copy(alpha = 0.78f),
                            1.0f to ObsidianVoid.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )

        // 3. Stepped Pixel-Art Radar Overlay, Neon Spark Squares & Arcade Corner Frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val px = 4.dp.toPx()
            val globeCenter = Offset(w * 0.5f, h * 0.31f)
            val baseR = min(w, h) * 0.29f

            // Pixel-snapped holographic Morphin Grid glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ArcadeNeonCyan.copy(alpha = 0.22f * ctaPulse),
                        ArcadeNeonGold.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = globeCenter,
                    radius = baseR * 1.55f,
                ),
                radius = baseR * 1.55f,
                center = globeCenter,
            )

            // Concentric retro arcade target rings
            drawCircle(
                color = ArcadeNeonCyan.copy(alpha = 0.48f),
                radius = baseR * 0.94f,
                center = globeCenter,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = ArcadeNeonGold.copy(alpha = 0.40f),
                radius = baseR * 1.12f,
                center = globeCenter,
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // Rotating pixel-square orbital nodes
            for (i in 0 until 6) {
                val angle = radarPhase + i * (PI / 3.0).toFloat()
                val rx = floor((globeCenter.x + cos(angle) * baseR * 1.12f) / px) * px
                val ry = floor((globeCenter.y + sin(angle) * baseR * 1.12f) / px) * px
                drawRect(
                    color = ArcadePixelOutline,
                    topLeft = Offset(rx - px, ry - px),
                    size = Size(px * 2.5f, px * 2.5f),
                )
                drawRect(
                    color = if (i % 2 == 0) ArcadeNeonGold else ArcadeNeonCyan,
                    topLeft = Offset(rx - px * 0.6f, ry - px * 0.6f),
                    size = Size(px * 1.6f, px * 1.6f),
                )
            }

            // Sweeping horizontal arcade CRT beam
            val scanY = floor((h * scanlinePhase) / px) * px
            drawRect(
                color = ArcadeNeonCyan.copy(alpha = 0.12f),
                topLeft = Offset(0f, scanY),
                size = Size(w, px * 2f),
            )

            // Rising pixel energy squares
            val particles = listOf(
                Triple(0.14f, 0.24f, 0.0f),
                Triple(0.86f, 0.22f, 0.3f),
                Triple(0.16f, 0.64f, 0.6f),
                Triple(0.84f, 0.60f, 0.8f),
                Triple(0.28f, 0.45f, 0.45f),
                Triple(0.74f, 0.42f, 0.15f),
            )
            particles.forEach { (fx, fy, offset) ->
                val p = (scanlinePhase + offset) % 1f
                val alpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.85f
                val sx = floor((w * fx) / px) * px
                val sy = floor((h * fy - p * 22f) / px) * px
                drawRect(
                    color = if (offset > 0.4f) ArcadeNeonGold.copy(alpha = alpha) else ArcadeNeonCyan.copy(alpha = alpha),
                    topLeft = Offset(sx, sy),
                    size = Size(px * 1.4f, px * 1.4f),
                )
            }

            // Classic 1990s Arcade Corner Brackets
            val pad = 18.dp.toPx()
            val len = 24.dp.toPx()
            val thick = 3.dp.toPx()
            val bracketColor = ArcadeNeonCyan.copy(alpha = 0.72f)
            drawRect(bracketColor, Offset(pad, pad), Size(len, thick))
            drawRect(bracketColor, Offset(pad, pad), Size(thick, len))
            drawRect(bracketColor, Offset(w - pad - len, pad), Size(len, thick))
            drawRect(bracketColor, Offset(w - pad - thick, pad), Size(thick, len))
        }

        ArcadeScanlineOverlay(lineAlpha = 0.08f, spacingDp = 4.dp)

        // 4. Foreground Retro Arcade Title Marquee & Blinking TAP TO PLAY Deck
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = if (onOpenSettings != null) 46.dp else 14.dp),
            ) {
                ArcadePixelPanel(
                    borderColor = ArcadeNeonCyan,
                    backgroundColor = ObsidianVoid.copy(alpha = 0.88f),
                    showCornerRivets = false,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = ArcadeNeonGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "1P COMMAND CENTER • UPLINK ONLINE",
                            fontFamily = PixelifySansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            color = ArcadeNeonCyan,
                        )
                    }
                }

                // Pixel-Edged Morphin Lightning Crest
                Canvas(modifier = Modifier.size(46.dp)) {
                    val bolt = Path().apply {
                        moveTo(size.width * 0.58f, 0f)
                        lineTo(size.width * 0.18f, size.height * 0.54f)
                        lineTo(size.width * 0.48f, size.height * 0.54f)
                        lineTo(size.width * 0.34f, size.height)
                        lineTo(size.width * 0.84f, size.height * 0.40f)
                        lineTo(size.width * 0.54f, size.height * 0.40f)
                        close()
                    }
                    drawPath(bolt, color = ArcadePixelOutline, style = Stroke(width = 6f))
                    drawPath(bolt, color = ArcadeNeonGold)
                    drawPath(bolt, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.6f))
                }

                // Classic Arcade Layered Shadow Title Logo
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "RANGER SAGA",
                        fontFamily = PressStart2PFamily,
                        fontSize = 24.sp,
                        letterSpacing = 1.5.sp,
                        color = RangerCrimson,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.offset(x = 3.dp, y = 4.dp),
                    )
                    Text(
                        text = "RANGER SAGA",
                        fontFamily = PressStart2PFamily,
                        fontSize = 24.sp,
                        letterSpacing = 1.5.sp,
                        color = ArcadeNeonGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("title_screen_logo"),
                    )
                }

                ArcadePixelBadge(
                    text = "HD PIXEL ARCADE • 6v6 MORPHIN GRID RPG",
                    accent = ArcadeNeonGold,
                    backgroundColor = RangerCrimson.copy(alpha = 0.92f),
                    textColor = Color.White,
                    fontSize = 10.sp,
                )
            }

            // Lower-Center: Blinking Arcade PRESS START / TAP TO PLAY Trigger
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(bottom = 14.dp),
            ) {
                if (showRecoveryCard) {
                    val cardTitle = when (recoveryState) {
                        is StartupRecoveryUiState.CorruptedAllSlots ->
                            stringResource(R.string.save_recovery_corrupted_title)
                        is StartupRecoveryUiState.UnsupportedVersion ->
                            stringResource(R.string.save_recovery_unsupported_title)
                        is StartupRecoveryUiState.StartupWriteFailed ->
                            stringResource(R.string.save_recovery_write_failed_title)
                        else ->
                            stringResource(R.string.save_recovery_retryable_title)
                    }
                    val cardBody = when (recoveryState) {
                        is StartupRecoveryUiState.CorruptedAllSlots -> buildString {
                            append(stringResource(R.string.save_recovery_corrupted_body))
                            if (recoveryState.quarantineFailed) {
                                append("\n")
                                append(
                                    recoveryState.quarantineFailureReason
                                        ?: stringResource(R.string.save_recovery_corrupted_quarantine_failed_note),
                                )
                            }
                        }
                        is StartupRecoveryUiState.UnsupportedVersion -> stringResource(
                            R.string.save_recovery_unsupported_body,
                            recoveryState.foundVersion,
                            recoveryState.maxSupportedVersion,
                        )
                        is StartupRecoveryUiState.StartupWriteFailed -> buildString {
                            append(stringResource(R.string.save_recovery_write_failed_body))
                            if (recoveryState.message.isNotBlank()) {
                                append("\n")
                                append(recoveryState.message)
                            }
                        }
                        is StartupRecoveryUiState.RetryableFailure -> recoveryState.message
                        else -> errorMessage.orEmpty()
                    }
                    // Retrying an older app build against a newer unsupported save format cannot succeed;
                    // omit Retry for UnsupportedVersion so players receive accurate guidance.
                    val allowRetry = onRetryInit != null &&
                        recoveryState !is StartupRecoveryUiState.UnsupportedVersion

                    ArcadePixelPanel(
                        borderColor = RangerCrimson,
                        backgroundColor = SteelSurface.copy(alpha = 0.96f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("startup_recovery_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = cardTitle,
                                fontFamily = PressStart2PFamily,
                                fontSize = 11.sp,
                                color = ArcadeNeonGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("startup_recovery_title"),
                            )
                            Text(
                                text = cardBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("startup_recovery_body"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (allowRetry) {
                                    Button(
                                        onClick = onRetryInit,
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                        shape = ArcadePixelShapeSmall,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("recovery_retry_button"),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.save_recovery_action_retry),
                                            color = ObsidianVoid,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                                if (onRequestSignIn != null) {
                                    OutlinedButton(
                                        onClick = onRequestSignIn,
                                        border = BorderStroke(1.5.dp, MorphinGold),
                                        shape = ArcadePixelShapeSmall,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("recovery_sign_in_button"),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.save_recovery_action_sign_in),
                                            color = MorphinGold,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                } else if (onSwitchOffline != null) {
                                    OutlinedButton(
                                        onClick = onSwitchOffline,
                                        border = BorderStroke(1.5.dp, MorphinGold),
                                        shape = ArcadePixelShapeSmall,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("recovery_offline_mode_button"),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.save_recovery_action_offline_mode),
                                            color = MorphinGold,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }
                            if (onReturnToTitle != null) {
                                OutlinedButton(
                                    onClick = {
                                        dismissedToTitlePreview = true
                                        onReturnToTitle()
                                    },
                                    border = BorderStroke(1.5.dp, TextSecondary),
                                    shape = ArcadePixelShapeSmall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("recovery_return_title_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.save_recovery_action_return_title),
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    ArcadePixelPanel(
                        borderColor = ArcadeNeonGold.copy(alpha = ctaPulse),
                        backgroundColor = ObsidianVoid.copy(alpha = 0.90f),
                        onClick = {
                            if (!effectiveInitializing) {
                                dismissedToTitlePreview = false
                                onTapToPlay()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .semantics {
                                contentDescription = if (effectiveInitializing) {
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
                            if (effectiveInitializing) {
                                CircularProgressIndicator(
                                    color = ArcadeNeonCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "BOOTING GRID OS...",
                                    fontFamily = PressStart2PFamily,
                                    fontSize = 11.sp,
                                    color = ArcadeNeonCyan,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = ArcadeNeonGold.copy(alpha = ctaPulse),
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "PRESS START",
                                    fontFamily = PressStart2PFamily,
                                    fontSize = 14.sp,
                                    letterSpacing = 1.4.sp,
                                    color = ArcadeNeonGold.copy(alpha = ctaPulse),
                                )
                            }
                        }
                    }

                    Text(
                        text = if (effectiveInitializing) {
                            "SYNCING RANGERS, ZORDS & BATTLE TOWER TELEMETRY..."
                        } else {
                            "TAP ANYWHERE TO ENTER COMMAND CENTER"
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (effectiveInitializing) DragonEmerald else TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        if (onOpenSettings != null) {
            Surface(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(10.dp),
                color = ObsidianVoid.copy(alpha = 0.90f),
                border = BorderStroke(1.5.dp, ArcadeNeonGold.copy(alpha = 0.78f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .size(48.dp)
                    .testTag("title_settings_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Open Settings",
                        tint = ArcadeNeonGold,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
