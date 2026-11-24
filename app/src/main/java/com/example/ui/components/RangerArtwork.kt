package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.ObsidianVoid

/**
 * Legacy drawable fallback mapping retained for compatibility. Primary Ranger cards,
 * avatars, and sprites render via the extensible HD-2D Helmet & Sprite engine in
 * [com.example.ui.hd2d.Hd2dRangerRegistry].
 */
@DrawableRes
fun rangerPortraitRes(rangerId: String): Int = when (rangerId) {
    "mmpr_red" -> R.drawable.img_loading_red_ranger
    "mmpr_green" -> R.drawable.img_loading_green_ranger
    "mmpr_blue" -> R.drawable.img_loading_red_ranger
    "dino_red" -> R.drawable.img_ranger_dino_red
    "dino_black" -> R.drawable.img_ranger_dino_black
    "dino_yellow" -> R.drawable.img_ranger_dino_red
    "spd_red" -> R.drawable.img_ranger_spd_red
    "spd_shadow" -> R.drawable.img_ranger_spd_shadow
    "spd_blue" -> R.drawable.img_ranger_spd_red
    "ninja_red" -> R.drawable.img_ranger_wind_red
    "ninja_blue" -> R.drawable.img_ranger_ninja_navy
    "ninja_crimson" -> R.drawable.img_ranger_ninja_crimson
    "ninja_navy" -> R.drawable.img_ranger_ninja_navy
    "ninja_yellow" -> R.drawable.img_ranger_wind_red
    "mystic_red" -> R.drawable.img_ranger_mystic_red
    "mystic_gold" -> R.drawable.img_ranger_mystic_gold
    "mystic_green" -> R.drawable.img_ranger_mystic_red
    "in_space_blue" -> R.drawable.img_event_in_space_blue_banner
    "in_space_red" -> R.drawable.img_event_in_space_blue_banner
    "in_space_silver" -> R.drawable.img_event_in_space_silver_banner
    "mmpr_ninjor" -> R.drawable.img_event_ninjor_banner
    else -> R.drawable.img_loading_red_ranger
}

@DrawableRes
fun zordArtworkRes(zordId: String): Int? = when (zordId) {
    "zord_crimson_beetle" -> R.drawable.img_zord_crimson_beetle
    "zord_navy_beetle" -> R.drawable.img_zord_navy_beetle
    "combo_ninja_thunder_megazord" -> R.drawable.img_megazord_thunder_ninja
    else -> null
}

/**
 * Framed square HD-2D Ranger Helmet thumbnail used on compact squad cards, locked Ranger rows,
 * active battle command decks, pair combo badges, and event reward dossiers.
 * Automatically renders any current or future Ranger via [com.example.ui.hd2d.Hd2dRangerRegistry].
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
    val shape = RoundedCornerShape(12.dp)

    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.5.dp, if (locked) accentColor.copy(alpha = 0.5f) else accentColor),
        shape = shape,
        modifier = modifier.size(size),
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
