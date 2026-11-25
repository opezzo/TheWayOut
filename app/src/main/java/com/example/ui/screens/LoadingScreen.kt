package com.example.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameCatalog
import com.example.model.RangerDef
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.ArcadeScanlineOverlay
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dZordSprite
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.PressStart2PFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

enum class LoadingSlideKind {
    RANGER_SPOTLIGHT,
    SQUAD_ACTION,
}

data class LoadingMovePreview(
    val name: String,
    val tag: String,
    val accent: Color,
)

data class LoadingSlide(
    val id: String,
    val kind: LoadingSlideKind,
    @DrawableRes val imageRes: Int,
    val rangerId: String? = null,
    val zordId: String? = null,
    val badgeText: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val stats: List<Pair<String, Int>> = emptyList(),
    val moves: List<LoadingMovePreview> = emptyList(),
    val tacticalTip: String,
)

fun buildLoadingSlides(): List<LoadingSlide> {
    val red = GameCatalog.getRanger("mmpr_red") ?: GameCatalog.rangers.first()
    val green = GameCatalog.getRanger("mmpr_green") ?: GameCatalog.rangers.last()
    val dragonCombo = GameCatalog.comboAttacks.firstOrNull()
    val dinoZord = GameCatalog.getZord("zord_dino_megazord") ?: GameCatalog.zords.first()

    fun rangerSlide(
        id: String,
        @DrawableRes img: Int,
        ranger: RangerDef,
        tip: String,
    ): LoadingSlide = LoadingSlide(
        id = id,
        kind = LoadingSlideKind.RANGER_SPOTLIGHT,
        imageRes = img,
        rangerId = ranger.id,
        badgeText = "${ranger.season.badgeCode} • ${ranger.role.uppercase()}",
        title = ranger.name.uppercase(),
        subtitle = ranger.title,
        accentColor = ranger.color,
        stats = listOf(
            "HP" to ranger.baseHp,
            "ATK" to ranger.baseAtk,
            "DEF" to ranger.baseDef,
            "SPD" to ranger.baseSpd,
        ),
        moves = listOf(
            LoadingMovePreview(ranger.physical.name, "MELEE • +${ranger.physical.epGain} EP", DragonEmerald),
            LoadingMovePreview(ranger.melee.name, "STRIKE • ${ranger.melee.epCost} EP", MorphinGold),
            LoadingMovePreview(ranger.special.name, "SPECIAL • ${ranger.special.epCost} EP", RangerCrimson),
        ),
        tacticalTip = tip,
    )

    return listOf(
        rangerSlide(
            id = "slide_red_tyranno",
            img = R.drawable.img_pixel_arena_cityscape,
            ranger = red,
            tip = "TIP: Chain Tyranno Power Slash to shatter enemy armor before unleashing Special finishers.",
        ),
        LoadingSlide(
            id = "slide_squad_action",
            kind = LoadingSlideKind.SQUAD_ACTION,
            imageRes = R.drawable.img_pixel_events_banner,
            zordId = dinoZord.id,
            badgeText = "ZORD HANGAR • MEGAZORD LINK",
            title = dinoZord.name.uppercase(),
            subtitle = dragonCombo?.name ?: "Signature Pair Combo Ready",
            accentColor = MorphinGold,
            stats = listOf(
                "ZORD HP" to dinoZord.baseHp,
                "ZORD ATK" to dinoZord.baseAtk,
                "COMBO" to 285,
                "SYNERGY" to 100,
            ),
            moves = listOf(
                LoadingMovePreview(
                    dragonCombo?.name ?: "Dragon Cannon",
                    "PAIR COMBO • 100%",
                    MorphinGold,
                ),
                LoadingMovePreview(
                    dinoZord.beamCannon.name,
                    "ZORD BEAM • 40 CHG",
                    DragonEmerald,
                ),
                LoadingMovePreview(
                    dinoZord.finisher.name,
                    "MEGAZORD FINISHER",
                    RangerCrimson,
                ),
            ),
            tacticalTip = "TIP: Deploy paired same-era Rangers to unlock devastating signature Pair Combos at 100% gauge.",
        ),
        rangerSlide(
            id = "slide_green_dragon",
            img = R.drawable.img_pixel_command_backdrop,
            ranger = green,
            tip = "TIP: Dragon Dagger Melody activates a Dragon Shield while building your team's Pair Combo meter.",
        ),
    )
}

/**
 * Full-screen 1990s HD Pixel-Art Arcade Loading Screen showcasing crisp HD pixel Ranger/Zord
 * spotlight art, segmented arcade stat gauges, signature move list, and CRT scanlines.
 */
@Composable
fun MorphinLoadingScreen(
    statusText: String = "CONNECTING TO MORPHIN GRID...",
    subtitleText: String? = null,
    initialSlideIndex: Int = 0,
    onSkip: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val slides = remember { buildLoadingSlides() }
    var slideIndex by remember(initialSlideIndex) {
        mutableIntStateOf(initialSlideIndex.floorMod(slides.size))
    }

    LaunchedEffect(slides.size) {
        while (true) {
            delay(4200L)
            slideIndex = (slideIndex + 1) % slides.size
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "loadingMotion")
    val hoverBob by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pixelHover",
    )
    val sweepProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "loadingSweep",
    )

    val slide = slides[slideIndex]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .clickable { slideIndex = (slideIndex + 1) % slides.size }
            .testTag("morphin_loading_screen"),
    ) {
        // Unified HD Pixel-Art Arcade Backdrop
        AnimatedContent(
            targetState = slide,
            transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(240)) },
            label = "loadingArtwork",
        ) { activeSlide ->
            Image(
                painter = painterResource(id = activeSlide.imageRes),
                contentDescription = activeSlide.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianVoid.copy(alpha = 0.78f),
                            0.30f to ObsidianVoid.copy(alpha = 0.42f),
                            0.58f to ObsidianVoid.copy(alpha = 0.76f),
                            1.0f to ObsidianVoid.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )
        ArcadeScanlineOverlay(lineAlpha = 0.08f, spacingDp = 4.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Header: Slide Category + Cycle / Skip controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadePixelBadge(
                    text = slide.badgeText,
                    accent = slide.accentColor,
                    backgroundColor = ObsidianVoid.copy(alpha = 0.90f),
                    textColor = MorphinGold,
                    fontSize = 10.sp,
                )

                if (onSkip != null) {
                    Surface(
                        color = RangerCrimson,
                        border = BorderStroke(1.5.dp, ArcadeNeonGold),
                        shape = ArcadePixelShapeSmall,
                        onClick = onSkip,
                        modifier = Modifier.testTag("loading_skip_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "DEPLOY NOW",
                                fontFamily = PixelifySansFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Deploy immediately",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        slides.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == slideIndex) 10.dp else 7.dp)
                                    .background(if (idx == slideIndex) ArcadeNeonGold else TextMuted),
                            )
                        }
                    }
                }
            }

            // Center HD Pixel-Art Hero Showcase (Ranger Helmet or Zord Sprite)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                ArcadePixelPanel(
                    borderColor = slide.accentColor,
                    backgroundColor = ObsidianVoid.copy(alpha = 0.78f),
                    modifier = Modifier
                        .size(172.dp)
                        .graphicsLayer { translationY = hoverBob },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (slide.rangerId != null) {
                            Hd2dRangerHelmetArtwork(
                                rangerId = slide.rangerId,
                                rangerName = slide.title,
                                animated = true,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else if (slide.zordId != null) {
                            Hd2dZordSprite(
                                zordId = slide.zordId,
                                zordName = slide.title,
                                primaryColor = slide.accentColor,
                                accentColor = ArcadeNeonGold,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }

            // Bottom Arcade Dossier Panel
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = slide.title,
                        fontFamily = PressStart2PFamily,
                        fontSize = 16.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = slide.subtitle,
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                }

                ArcadePixelPanel(
                    borderColor = slide.accentColor.copy(alpha = 0.90f),
                    backgroundColor = ArcadePanelDeep.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            slide.stats.forEach { (label, value) ->
                                val maxRef = when (label) {
                                    "HP" -> 1200f
                                    "ZORD HP" -> 3200f
                                    "ZORD ATK" -> 400f
                                    "COMBO" -> 300f
                                    "SYNERGY" -> 100f
                                    else -> 200f
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(label, fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("$value", fontSize = 10.sp, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                                    }
                                    ArcadeSegmentedBar(
                                        progress = (value / maxRef).coerceIn(0.15f, 1f),
                                        fillColor = slide.accentColor,
                                        segments = 8,
                                        height = 6.dp,
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            slide.moves.forEach { move ->
                                Surface(
                                    color = SteelSurface.copy(alpha = 0.92f),
                                    border = BorderStroke(1.dp, move.accent.copy(alpha = 0.55f)),
                                    shape = ArcadePixelShapeSmall,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(
                                                imageVector = if (slide.kind == LoadingSlideKind.SQUAD_ACTION) Icons.Filled.AutoAwesome else Icons.Filled.Bolt,
                                                contentDescription = null,
                                                tint = move.accent,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = move.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = move.tag,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = move.accent,
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = slide.tacticalTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                // Morphin Grid Sync Progress Footer
                ArcadePixelPanel(
                    borderColor = ArcadeNeonCyan.copy(alpha = 0.8f),
                    backgroundColor = CommandDeck.copy(alpha = 0.94f),
                    showCornerRivets = false,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = DragonEmerald,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = statusText,
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DragonEmerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "TAP FOR NEXT",
                                fontSize = 9.sp,
                                color = TextMuted,
                            )
                        }
                        if (!subtitleText.isNullOrBlank()) {
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ArcadeSegmentedBar(
                            progress = sweepProgress,
                            fillColor = ArcadeNeonGold,
                            segments = 16,
                            height = 7.dp,
                        )
                    }
                }
            }
        }
    }
}

private fun Int.floorMod(mod: Int): Int = ((this % mod) + mod) % mod
