package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RangerDef
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dZordSprite
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid

/**
 * Unified HD Pixel-Art drawable fallback mapping retained for compatibility.
 * Primary Ranger cards, avatars, Codex portraits, and sprites render via the extensible
 * 24x24 / 32x32 HD Pixel-Art engine in [com.example.ui.hd2d.Hd2dRangerRegistry].
 */
@DrawableRes
fun rangerPortraitRes(rangerId: String): Int = when {
    rangerId.startsWith("in_space_") || rangerId == "mmpr_ninjor" -> R.drawable.img_pixel_events_banner
    rangerId.startsWith("spd_") || rangerId.startsWith("turbo_") -> R.drawable.img_pixel_arena_cityscape
    rangerId == "ninja_crimson" || rangerId == "ninja_navy" -> R.drawable.img_pixel_pass_banner
    else -> R.drawable.img_pixel_command_backdrop
}

/**
 * Framed square tactical Ranger Profile ID portrait used across Roster, Ranger Detail,
 * Squad, Events, Battle, Leaderboard, and Profile customization.
 * Retains each Ranger's individual bust artwork with unified tactical ID framing.
 */
@Composable
fun RangerPortraitThumbnail(
    rangerId: String,
    rangerName: String,
    accentColor: Color,
    size: Dp = 56.dp,
    locked: Boolean = false,
    fallbackDef: RangerDef? = null,
    suitFormId: String? = null,
    modifier: Modifier = Modifier,
) {
    val shape = ArcadePixelShapeSmall
    val effectiveBorder = if (locked) accentColor.copy(alpha = 0.45f) else accentColor
    val cornerColor = if (locked) accentColor.copy(alpha = 0.55f) else MorphinGold.copy(alpha = 0.90f)

    Surface(
        color = ArcadePixelOutline,
        border = BorderStroke(2.dp, effectiveBorder),
        shape = shape,
        modifier = modifier.size(size),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .padding(1.5.dp),
        ) {
            Hd2dRangerHelmetArtwork(
                rangerId = rangerId,
                rangerName = rangerName,
                fallbackDef = fallbackDef,
                locked = locked,
                animated = false,
                compact = true,
                suitFormId = suitFormId,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
            )
            // Uniform tactical ID photo overlay: subtle scanlines + corner reticle brackets
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                val tickLen = (minOf(w, h) * 0.16f).coerceIn(3f, 9f)
                val stroke = (minOf(w, h) * 0.032f).coerceIn(1f, 2f)

                // Subtle CRT ID photo scanlines
                val step = (h / 8f).coerceAtLeast(3f)
                var y = step
                while (y < h) {
                    drawRect(
                        color = Color.White.copy(alpha = if (locked) 0.025f else 0.045f),
                        topLeft = Offset(0f, y),
                        size = Size(w, 1f),
                    )
                    y += step
                }

                // Inner bezel hairline
                drawRect(
                    color = effectiveBorder.copy(alpha = if (locked) 0.22f else 0.36f),
                    topLeft = Offset(1f, 1f),
                    size = Size((w - 2f).coerceAtLeast(0f), (h - 2f).coerceAtLeast(0f)),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f),
                )

                // 4 corner tactical ID brackets
                val inset = 2f
                // Top-left
                drawLine(cornerColor, Offset(inset, inset), Offset(inset + tickLen, inset), stroke)
                drawLine(cornerColor, Offset(inset, inset), Offset(inset, inset + tickLen), stroke)
                // Top-right
                drawLine(cornerColor, Offset(w - inset - tickLen, inset), Offset(w - inset, inset), stroke)
                drawLine(cornerColor, Offset(w - inset, inset), Offset(w - inset, inset + tickLen), stroke)
                // Bottom-left
                drawLine(cornerColor, Offset(inset, h - inset), Offset(inset + tickLen, h - inset), stroke)
                drawLine(cornerColor, Offset(inset, h - inset - tickLen), Offset(inset, h - inset), stroke)
                // Bottom-right
                drawLine(cornerColor, Offset(w - inset - tickLen, h - inset), Offset(w - inset, h - inset), stroke)
                drawLine(cornerColor, Offset(w - inset, h - inset - tickLen), Offset(w - inset, h - inset), stroke)
            }
        }
    }
}

/**
 * Framed square 1990s Arcade HD Pixel-Art Zord & Megazord thumbnail used across
 * the Codex, Zord Hangar, Event Dossiers, and Expedition Partnerships.
 */
@Composable
fun ZordPixelPortraitThumbnail(
    zordId: String,
    zordName: String,
    primaryColor: Color,
    accentColor: Color = MorphinGold,
    formId: String = "",
    size: Dp = 64.dp,
    locked: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val shape = ArcadePixelShapeSmall
    Surface(
        color = ArcadePixelOutline,
        border = BorderStroke(2.dp, if (locked) accentColor.copy(alpha = 0.42f) else accentColor),
        shape = shape,
        modifier = modifier.size(size),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .padding(2.dp),
        ) {
            Hd2dZordSprite(
                zordId = zordId,
                zordName = zordName,
                primaryColor = primaryColor,
                accentColor = accentColor,
                formId = formId,
                locked = locked,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
