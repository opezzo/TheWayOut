package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcadeBevelDark
import com.example.ui.theme.ArcadeBevelLight
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.LocalFontFamilyMode
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.PressStart2PFamily
import com.example.ui.theme.TextPrimary

/**
 * Shared 1990s HD Pixel-Art Arcade Design Standards for Ranger Saga.
 *
 * Asset & Sprite Standards:
 * - Helmet / Portrait Pixel Grid: 24x24 virtual pixels with 1-px dark outer outline + 3-step shading.
 * - Ranger Battle Sprite Grid: 32x32 virtual pixels (consistent proportion across all 41 Rangers).
 * - Zord Battle Sprite Grid: 40x40 virtual pixels; Megazords render at 48x48 virtual pixels (1.25x scale).
 * - Enemy / Boss Codex Portraits: 24x24 virtual pixels with faction-accurate silhouettes.
 * - Idle / Pulse Animation Frame Cadence: 140 ms discrete stepped cadence for authentic arcade snap.
 * - UI Panel Bevel: 2 dp outer obsidian pixel frame + 1.5 dp inner neon/metallic highlight lip.
 */
object PixelArtDesignSpec {
    const val PORTRAIT_GRID_PX = 24
    const val RANGER_SPRITE_GRID_PX = 32
    const val ZORD_SPRITE_GRID_PX = 40
    const val MEGAZORD_SPRITE_GRID_PX = 48
    const val ARCADE_ANIMATION_STEP_MS = 140L
    val BORDER_OUTER_DP = 2.dp
    val BORDER_INNER_DP = 1.5.dp
    val MIN_TOUCH_TARGET_DP = 48.dp
}

/**
 * Draws a crisp 1990s arcade pixel-beveled border with:
 * - Outer 2dp obsidian pixel outline
 * - Top & left bright neon/metallic bevel pixel edge
 * - Bottom & right deep shadow bevel edge
 * - Optional corner pixel rivets for authentic arcade cabinet framing
 */
fun Modifier.arcadePixelFrame(
    borderColor: Color = BorderSteel,
    backgroundColor: Color = ArcadePanelDeep,
    showCornerRivets: Boolean = true,
    topHighlightAlpha: Float = 0.85f,
): Modifier = this
    .background(backgroundColor, ArcadePixelShapeSmall)
    .drawWithContent {
        drawContent()
        val px = 2.dp.toPx()
        val inner = 1.5.dp.toPx()
        val w = size.width
        val h = size.height

        // Outer dark pixel outline
        drawRect(
            color = ArcadePixelOutline,
            topLeft = Offset.Zero,
            size = Size(w, px),
        )
        drawRect(
            color = ArcadePixelOutline,
            topLeft = Offset(0f, h - px),
            size = Size(w, px),
        )
        drawRect(
            color = ArcadePixelOutline,
            topLeft = Offset.Zero,
            size = Size(px, h),
        )
        drawRect(
            color = ArcadePixelOutline,
            topLeft = Offset(w - px, 0f),
            size = Size(px, h),
        )

        // Inner top & left neon/bevel highlight lip
        drawRect(
            color = borderColor.copy(alpha = topHighlightAlpha),
            topLeft = Offset(px, px),
            size = Size((w - px * 2f).coerceAtLeast(0f), inner),
        )
        drawRect(
            color = borderColor.copy(alpha = topHighlightAlpha * 0.72f),
            topLeft = Offset(px, px),
            size = Size(inner, (h - px * 2f).coerceAtLeast(0f)),
        )

        // Inner bottom & right darker bevel lip
        drawRect(
            color = borderColor.copy(alpha = 0.42f),
            topLeft = Offset(px, h - px - inner),
            size = Size((w - px * 2f).coerceAtLeast(0f), inner),
        )
        drawRect(
            color = borderColor.copy(alpha = 0.42f),
            topLeft = Offset(w - px - inner, px),
            size = Size(inner, (h - px * 2f).coerceAtLeast(0f)),
        )

        // Stepped 3x3 pixel corner rivets
        if (showCornerRivets && w > px * 8 && h > px * 8) {
            val rivetSize = (px * 1.4f).coerceAtLeast(3f)
            val rivetOffset = px + inner
            val rivetColor = borderColor.copy(alpha = 0.95f)
            drawRect(rivetColor, Offset(rivetOffset, rivetOffset), Size(rivetSize, rivetSize))
            drawRect(rivetColor, Offset(w - rivetOffset - rivetSize, rivetOffset), Size(rivetSize, rivetSize))
            drawRect(rivetColor, Offset(rivetOffset, h - rivetOffset - rivetSize), Size(rivetSize, rivetSize))
            drawRect(rivetColor, Offset(w - rivetOffset - rivetSize, h - rivetOffset - rivetSize), Size(rivetSize, rivetSize))
        }
    }

/**
 * Core 1990s Arcade Panel container used across Home Command Center, Codex, Combat, and Hub cards.
 */
@Composable
fun ArcadePixelPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSteel,
    backgroundColor: Color = ArcadePanelDeep,
    showCornerRivets: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = borderColor),
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(ArcadePixelShapeSmall)
            .arcadePixelFrame(
                borderColor = borderColor,
                backgroundColor = backgroundColor,
                showCornerRivets = showCornerRivets,
            )
            .then(clickableMod),
        content = content,
    )
}

/**
 * Tactile 1990s Arcade Push-Button with crisp pixel shadow lip, highlight bevel,
 * and guaranteed >= 48dp accessible touch target.
 */
@Composable
fun ArcadeActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MorphinGold,
    contentColor: Color = ObsidianVoid,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    minHeight: Dp = PixelArtDesignSpec.MIN_TOUCH_TARGET_DP,
    fontSize: TextUnit = 12.sp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val effectiveBg = if (enabled) accentColor else BorderSteel.copy(alpha = 0.45f)
    val effectiveFg = if (enabled) contentColor else TextPrimary.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(ArcadePixelShapeSmall)
            .drawBehind {
                val px = 2.dp.toPx()
                // Outer dark arcade outline
                drawRect(ArcadePixelOutline)
                // Main button fill
                drawRect(
                    color = effectiveBg,
                    topLeft = Offset(px, px),
                    size = Size((size.width - px * 2f).coerceAtLeast(0f), (size.height - px * 2f).coerceAtLeast(0f)),
                )
                // Top pixel highlight shine
                drawRect(
                    color = Color.White.copy(alpha = if (enabled) 0.34f else 0.10f),
                    topLeft = Offset(px, px),
                    size = Size((size.width - px * 2f).coerceAtLeast(0f), px * 1.15f),
                )
                // Bottom pixel pressed shadow lip
                drawRect(
                    color = Color.Black.copy(alpha = 0.36f),
                    topLeft = Offset(px, size.height - px * 2.4f),
                    size = Size((size.width - px * 2f).coerceAtLeast(0f), px * 1.4f),
                )
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        val activeDisplayFamily = if (LocalFontFamilyMode.current == "clean") {
            FontFamily.Default
        } else {
            PixelifySansFamily
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text.uppercase(),
                fontFamily = activeDisplayFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = effectiveFg,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/**
 * Crisp 1990s Arcade Segmented Pixel Gauge for HP, EP, Shield, XP, and Season Pass progress.
 * Draws discrete pixel blocks with a dark arcade frame and top specular gleam.
 */
@Composable
fun ArcadeSegmentedBar(
    progress: Float,
    fillColor: Color,
    modifier: Modifier = Modifier,
    segments: Int = 12,
    height: Dp = 9.dp,
    trackColor: Color = ObsidianVoid,
    borderColor: Color = ArcadeBevelLight.copy(alpha = 0.7f),
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val w = size.width
        val h = size.height
        val px = 1.5.dp.toPx()

        // Outer border
        drawRect(ArcadePixelOutline, Offset.Zero, Size(w, h))
        drawRect(borderColor, Offset(px * 0.5f, px * 0.5f), Size((w - px).coerceAtLeast(0f), (h - px).coerceAtLeast(0f)))
        drawRect(trackColor, Offset(px, px), Size((w - px * 2f).coerceAtLeast(0f), (h - px * 2f).coerceAtLeast(0f)))

        val innerW = (w - px * 2f).coerceAtLeast(1f)
        val innerH = (h - px * 2f).coerceAtLeast(1f)
        val segCount = segments.coerceIn(4, 24)
        val gap = 1.5.dp.toPx()
        val segW = ((innerW - gap * (segCount - 1)) / segCount).coerceAtLeast(2f)
        val filledFloat = clamped * segCount

        for (i in 0 until segCount) {
            val sx = px + i * (segW + gap)
            val fillFrac = (filledFloat - i).coerceIn(0f, 1f)
            if (fillFrac > 0.02f) {
                val drawW = segW * fillFrac
                drawRect(fillColor, Offset(sx, px), Size(drawW, innerH))
                // Top pixel highlight gleam
                drawRect(
                    color = Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(sx, px),
                    size = Size(drawW, (innerH * 0.32f).coerceAtLeast(1f)),
                )
            } else {
                drawRect(
                    color = ArcadeBevelDark,
                    topLeft = Offset(sx, px),
                    size = Size(segW, innerH),
                )
            }
        }
    }
}

/**
 * Compact 1990s arcade tag pill with sharp pixel border and optional icon.
 */
@Composable
fun ArcadePixelBadge(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
    backgroundColor: Color = accent.copy(alpha = 0.20f),
    textColor: Color = accent,
    fontSize: TextUnit = 8.5.sp,
) {
    Box(
        modifier = modifier
            .background(backgroundColor, ArcadePixelShapeSmall)
            .drawWithContent {
                drawContent()
                val stroke = 1.dp.toPx()
                drawRect(ArcadePixelOutline, Offset.Zero, Size(size.width, stroke))
                drawRect(ArcadePixelOutline, Offset(0f, size.height - stroke), Size(size.width, stroke))
                drawRect(accent.copy(alpha = 0.9f), Offset(0f, stroke), Size(stroke * 1.5f, (size.height - stroke * 2f).coerceAtLeast(0f)))
                drawRect(accent.copy(alpha = 0.9f), Offset(size.width - stroke * 1.5f, stroke), Size(stroke * 1.5f, (size.height - stroke * 2f).coerceAtLeast(0f)))
            }
            .padding(horizontal = 5.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        val activeDisplayFamily = if (LocalFontFamilyMode.current == "clean") {
            FontFamily.Default
        } else {
            PixelifySansFamily
        }
        Text(
            text = text.uppercase(),
            fontFamily = activeDisplayFamily,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Subtle CRT horizontal scanline overlay for authentic 1990s arcade cabinet feel
 * without reducing text contrast.
 */
@Composable
fun ArcadeScanlineOverlay(
    modifier: Modifier = Modifier,
    lineAlpha: Float = 0.07f,
    spacingDp: Dp = 4.dp,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = spacingDp.toPx().coerceAtLeast(3f)
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = Color.Black.copy(alpha = lineAlpha),
                topLeft = Offset(0f, y),
                size = Size(size.width, 1.dp.toPx()),
            )
            y += step
        }
    }
}

/**
 * Standardized arcade section banner header with glowing pixel pip, PressStart/Pixelify title,
 * and neon scanline rule.
 */
@Composable
fun ArcadeSectionHeader(
    title: String,
    accent: Color = ArcadeNeonGold,
    trailingBadge: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val activeDisplayFamily = if (LocalFontFamilyMode.current == "clean") {
            FontFamily.Default
        } else {
            PixelifySansFamily
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(accent),
                )
                Text(
                    text = title.uppercase(),
                    fontFamily = activeDisplayFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    color = accent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!trailingBadge.isNullOrBlank()) {
                ArcadePixelBadge(text = trailingBadge, accent = accent)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = 0.9f),
                            ArcadeNeonCyan.copy(alpha = 0.45f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
    }
}

/**
 * Authentic 8-bit/16-bit arcade marquee title text helper using Press Start 2P for major banners.
 */
@Composable
fun ArcadeMarqueeTitle(
    text: String,
    color: Color = ArcadeNeonGold,
    fontSize: TextUnit = 16.sp,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        fontFamily = PressStart2PFamily,
        fontSize = fontSize,
        color = color,
        letterSpacing = 1.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
