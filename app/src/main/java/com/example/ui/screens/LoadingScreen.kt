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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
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
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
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
            LoadingMovePreview(ranger.physical.name, "PHYS • +${ranger.physical.epGain} EP", DragonEmerald),
            LoadingMovePreview(ranger.melee.name, "MELEE • ${ranger.melee.epCost} EP", MorphinGold),
            LoadingMovePreview(ranger.special.name, "SPECIAL • ${ranger.special.epCost} EP", RangerCrimson),
        ),
        tacticalTip = tip,
    )

    return listOf(
        rangerSlide(
            id = "slide_red_tyranno",
            img = R.drawable.img_loading_red_ranger,
            ranger = red,
            tip = "TIP: Chain Tyranno Power Slash to shatter enemy armor before unleashing Special finishers.",
        ),
        LoadingSlide(
            id = "slide_squad_action",
            kind = LoadingSlideKind.SQUAD_ACTION,
            imageRes = R.drawable.img_loading_squad_action,
            badgeText = "SQUAD SYNERGY • TEAM ACTION",
            title = "MIGHTY MORPHIN STRIKE FORCE",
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
            img = R.drawable.img_loading_green_ranger,
            ranger = green,
            tip = "TIP: Dragon Dagger Melody activates a Dragon Shield while building your team's Pair Combo meter.",
        ),
    )
}

/**
 * Full-screen 90s Tokusatsu Loading Screen featuring heroic Ranger & Squad action stills,
 * live stats/moves dossiers, Ken Burns motion, and animated Morphin Grid progress.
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
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kenBurns",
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
        // Full-bleed Heroic Ranger / Squad Action Still with subtle Ken Burns zoom
        AnimatedContent(
            targetState = slide,
            transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(320)) },
            label = "loadingArtwork",
        ) { activeSlide ->
            Image(
                painter = painterResource(id = activeSlide.imageRes),
                contentDescription = activeSlide.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = kenBurnsScale
                        scaleY = kenBurnsScale
                    },
            )
        }

        // Dramatic top & bottom dark readability vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianVoid.copy(alpha = 0.78f),
                            0.28f to ObsidianVoid.copy(alpha = 0.18f),
                            0.52f to ObsidianVoid.copy(alpha = 0.58f),
                            0.74f to ObsidianVoid.copy(alpha = 0.92f),
                            1.0f to ObsidianVoid.copy(alpha = 0.98f),
                        ),
                    ),
                ),
        )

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
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, slide.accentColor),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .rotate(45f)
                                .background(slide.accentColor),
                        )
                        Text(
                            text = slide.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            maxLines = 1,
                        )
                    }
                }

                if (onSkip != null) {
                    Surface(
                        color = RangerCrimson,
                        shape = RoundedCornerShape(10.dp),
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
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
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
                    // Slide dots indicator
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        slides.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == slideIndex) 9.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == slideIndex) MorphinGold else TextMuted),
                            )
                        }
                    }
                }
            }

            // Bottom Dossier Panel: Ranger/Squad Name, Stats, Moves & Loading Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                    )
                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                    )
                }

                // Stats & Signature Moves Dossier Card
                Surface(
                    color = CommandDeck.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, slide.accentColor.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Stat Bars Row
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
                                    LinearProgressIndicator(
                                        progress = { (value / maxRef).coerceIn(0.15f, 1f) },
                                        color = slide.accentColor,
                                        trackColor = ObsidianVoid,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                    )
                                }
                            }
                        }

                        // Moves / Abilities Showcase
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            slide.moves.forEach { move ->
                                Surface(
                                    color = SteelSurface.copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, move.accent.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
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
                Surface(
                    color = CommandDeck.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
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
                        LinearProgressIndicator(
                            progress = { sweepProgress },
                            color = MorphinGold,
                            trackColor = ObsidianVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                        )
                    }
                }
            }
        }
    }
}

private fun Int.floorMod(mod: Int): Int = ((this % mod) + mod) % mod
