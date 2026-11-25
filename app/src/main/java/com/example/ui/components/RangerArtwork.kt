package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * Unified HD Pixel-Art Zord backdrop helper — returns null so callers always render
 * live crisp HD Pixel-Art Zord & Megazord sprites via [Hd2dZordSprite].
 */
@DrawableRes
fun zordArtworkRes(zordId: String): Int? = null

/**
 * Framed square 1990s Arcade HD Pixel-Art Ranger Helmet thumbnail used on compact squad cards,
 * locked Ranger rows, active battle command decks, Codex dossiers, and event reward panels.
 * Automatically renders all 41 Rangers with distinct season-accurate helmets via
 * [com.example.ui.hd2d.Hd2dRangerRegistry].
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

    Surface(
        color = ArcadePixelOutline,
        border = BorderStroke(2.dp, if (locked) accentColor.copy(alpha = 0.45f) else accentColor),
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
