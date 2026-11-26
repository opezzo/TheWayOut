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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.UltimateCinematicStage
import com.example.model.UltimateCinematicStyle
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.MorphinGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen animated Ultimate Cinematic overlay triggered when a Ranger with a
 * Level 50 Signature Weapon reaches 100 Ultimate Energy and unleashes their Ultimate Attack.
 *
 * Showcases:
 * - The Ranger's visual identity (full-body sprite with active suit form)
 * - Their Signature Weapon & Ultimate Attack title + tactical role
 * - 8-stage Ultimate VFX progression aligned with [CombatVfxRegistry]
 * - Bespoke full-screen Canvas energy choreography per [UltimateCinematicStyle]
 * - Smooth peak impact flash and seamless hand-off back to live combat.
 */
@Composable
fun UltimateCinematicOverlay(
    cinematic: UltimateCinematicState,
    modifier: Modifier = Modifier,
) {
    val progress = remember(cinematic.id) { Animatable(0f) }
    val registeredUltSpec = remember(cinematic.cinematicStyle) {
        CombatVfxRegistry.getById("vfx_ult_${cinematic.cinematicStyle.name.lowercase()}")
    }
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
    val rangerScale = 0.86f + (0.24f * FastOutSlowInEasing.transform(p.coerceIn(0f, 0.55f) / 0.55f))
    val flashCap = registeredUltSpec?.lightingConfig?.screenFlashCapAlpha ?: 0.48f
    val flashAlpha = when (activeStage) {
        UltimateCinematicStage.CLIMACTIC_IMPACT -> (1f - ((p - 0.68f) / 0.14f)).coerceIn(0f, 1f) * flashCap
        UltimateCinematicStage.ACTIVATION_FLASH -> (1f - (p / 0.10f)).coerceIn(0f, 1f) * (flashCap * 0.45f)
        else -> 0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(fadeEnvelope)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        cinematic.primaryColor.copy(alpha = 0.42f),
                        Color(0xFF060914).copy(alpha = 0.96f),
                        Color(0xFF02040A),
                    ),
                ),
            )
            .testTag("ultimate_cinematic_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // Dynamic Full-Screen Style Choreography
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawUltimateCinematicBackdrop(
                style = cinematic.cinematicStyle,
                primary = cinematic.primaryColor,
                accent = cinematic.accentColor,
                progress = p,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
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

            // Center Heroic Ranger Focus
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .scale(rangerScale),
                contentAlignment = Alignment.Center,
            ) {
                Hd2dRangerSpritePreview(
                    rangerId = cinematic.rangerId,
                    rangerName = cinematic.rangerName,
                    suitFormId = cinematic.suitFormId,
                    animCategory = RangerAnimCategory.SIGNATURE_ATTACK,
                    interactiveTapFlourish = false,
                    modifier = Modifier.size(210.dp),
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
                        shape = RoundedCornerShape(16.dp),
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
                        shape = RoundedCornerShape(16.dp),
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp),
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
                        fontSize = 22.sp,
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Peak impact flash overlay
        if (flashAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha)),
            )
        }
    }
}

private fun DrawScope.drawUltimateCinematicBackdrop(
    style: UltimateCinematicStyle,
    primary: Color,
    accent: Color,
    progress: Float,
) {
    val cx = size.width / 2f
    val cy = size.height * 0.48f
    val maxR = size.maxDimension * 0.65f

    // Speed-line burst shared across styles, modulated by style
    val rayCount = when (style) {
        UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION -> 28
        UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION, UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL -> 16
        else -> 20
    }
    for (i in 0 until rayCount) {
        val angle = (i.toFloat() / rayCount) * 2f * PI.toFloat() + progress * 1.4f
        val innerR = maxR * (0.12f + 0.08f * sin(progress * 8f + i))
        val outerR = maxR * (0.65f + 0.35f * ((progress * 2f + i * 0.1f) % 1f))
        drawLine(
            color = if (i % 2 == 0) primary.copy(alpha = 0.38f) else MorphinGold.copy(alpha = 0.28f),
            start = Offset(cx + cos(angle) * innerR, cy + sin(angle) * innerR),
            end = Offset(cx + cos(angle) * outerR, cy + sin(angle) * outerR),
            strokeWidth = if (i % 3 == 0) 6f else 3f,
            cap = StrokeCap.Round,
        )
    }

    when (style) {
        UltimateCinematicStyle.CRIMSON_SLASH_NOVA, UltimateCinematicStyle.EMERALD_DRAGON_STORM -> {
            // Sweeping twin crescent energy arcs
            for (ring in 0..2) {
                val r = maxR * (0.24f + ring * 0.14f + progress * 0.28f)
                rotate(degrees = progress * 240f + ring * 55f, pivot = Offset(cx, cy)) {
                    drawArc(
                        color = if (ring == 1) MorphinGold.copy(alpha = 0.72f) else primary.copy(alpha = 0.58f),
                        startAngle = -55f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = androidx.compose.ui.geometry.Size(r * 2f, r * 2f),
                        style = Stroke(width = 14f - ring * 3f, cap = StrokeCap.Round),
                    )
                }
            }
        }

        UltimateCinematicStyle.CYBER_JUDGMENT_LOCK, UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE -> {
            // Horizontal orbital beam convergence + target reticle rings
            val beamWidth = size.height * (0.04f + 0.16f * progress)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, primary.copy(alpha = 0.65f), Color.White.copy(alpha = 0.85f), primary.copy(alpha = 0.65f), Color.Transparent),
                    startY = cy - beamWidth,
                    endY = cy + beamWidth,
                ),
                topLeft = Offset(0f, cy - beamWidth),
                size = androidx.compose.ui.geometry.Size(size.width, beamWidth * 2f),
            )
            val reticleR = maxR * (0.45f - progress * 0.25f).coerceAtLeast(0.14f)
            drawCircle(
                color = MorphinGold.copy(alpha = 0.8f),
                radius = reticleR,
                center = Offset(cx, cy),
                style = Stroke(width = 5f),
            )
        }

        UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION, UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE -> {
            // Rapid criss-cross dimensional slash lines
            val slashes = 7
            for (s in 0 until slashes) {
                val t = ((progress * 2.2f) - s * 0.12f).coerceIn(0f, 1f)
                if (t > 0f) {
                    val x1 = size.width * ((s * 0.19f) % 1f)
                    val y1 = size.height * (0.12f + (s % 3) * 0.24f)
                    val x2 = size.width - x1
                    val y2 = size.height - y1
                    drawLine(
                        color = if (s % 2 == 0) Color.White.copy(alpha = (1f - t) * 0.9f) else primary.copy(alpha = (1f - t) * 0.85f),
                        start = Offset(x1, y1),
                        end = Offset(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t),
                        strokeWidth = 9f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL, UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE -> {
            // Expanding sacred Morphin geometric seal rings
            for (k in 1..3) {
                val r = maxR * (0.15f * k + progress * 0.22f)
                drawCircle(
                    color = if (k == 2) MorphinGold.copy(alpha = 0.72f) else primary.copy(alpha = 0.55f),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 6f),
                )
            }
            val hex = Path()
            val hexR = maxR * (0.26f + progress * 0.12f)
            for (v in 0..5) {
                val a = (v * 60f + progress * 120f) * PI.toFloat() / 180f
                val px = cx + cos(a) * hexR
                val py = cy + sin(a) * hexR
                if (v == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
            }
            hex.close()
            drawPath(hex, color = MorphinGold.copy(alpha = 0.65f), style = Stroke(width = 4f))
        }

        UltimateCinematicStyle.TURBO_REDLINE_BLITZ, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION -> {
            // Concentric shockwave rings + golden Morphin lightning bolt
            for (ring in 0..3) {
                val wave = ((progress * 1.8f + ring * 0.25f) % 1f)
                val r = maxR * wave
                drawCircle(
                    color = if (ring % 2 == 0) primary.copy(alpha = (1f - wave) * 0.75f) else accent.copy(alpha = (1f - wave) * 0.6f),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 10f * (1f - wave) + 2f),
                )
            }
        }
    }
}
