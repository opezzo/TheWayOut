package com.example.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.combat.ZordArtPreview
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.RangerDef
import com.example.model.TowerProgressSnapshot
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Maps each Battle Tower to its bespoke Option B CPS-2 / Neo Geo 16:9 pixel-art backdrop.
 */
@DrawableRes
fun towerBackdropRes(tower: BattleTowerId): Int = when (tower) {
    BattleTowerId.STANDARD -> R.drawable.img_tower_bg_standard
    BattleTowerId.ADVANCED -> R.drawable.img_tower_bg_advanced
    BattleTowerId.EXPERT_LORD_ZEDD -> R.drawable.img_tower_bg_expert_zedd
    BattleTowerId.GALAXY_STRATOFORCE -> R.drawable.img_expedition_bg_starlight_dunes
    BattleTowerId.AQUITAR_RED_SPIRE -> R.drawable.img_tower_bg_standard
    BattleTowerId.AQUITAR_BLACK_ABYSS -> R.drawable.img_tower_bg_advanced
    BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> R.drawable.img_expedition_bg_starlight_dunes
    BattleTowerId.ASTRO_SPACE_SPIRE -> R.drawable.img_bg_act3_deep_space_transit
}

/**
 * Full-bleed ambient animated backdrop rendered behind an active Battle Tower Blade frame.
 * Gently drifts the Tower's bespoke pixel-art vista with a deep readability scrim and
 * subtle rising energy particles matching the Tower & featured Ranger theme.
 */
@Composable
fun TowerBladeAmbientBackdrop(
    tower: BattleTowerId,
    style: EarthPrimeBladeStyle,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "tower_blade_ambient_${tower.key}")
    val driftPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ambient_drift",
    )
    val particlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_particles",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("tower_blade_ambient_backdrop_${tower.key}"),
    ) {
        Image(
            painter = painterResource(id = towerBackdropRes(tower)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.12f
                    scaleY = 1.12f
                    translationX = (driftPhase - 0.5f) * 18f
                    translationY = (0.5f - driftPhase) * 10f
                },
        )

        // Deep blade readability vignette preserving each Tower's signature palette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to style.bodyTopColor.copy(alpha = 0.58f),
                        0.45f to style.bodyMidColor.copy(alpha = 0.72f),
                        1.0f to style.bodyBottomColor.copy(alpha = 0.90f),
                    ),
                ),
        )

        // Subtle rising ambient motes across the entire blade
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val seeds = listOf(0.08f, 0.22f, 0.39f, 0.58f, 0.76f, 0.91f)
            seeds.forEachIndexed { idx, fx ->
                val t = (particlePhase + idx * 0.17f) % 1f
                val y = h * (1.0f - t)
                val x = w * fx + sin((t * 2f * PI + idx).toDouble()).toFloat() * 8f
                val alpha = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.34f
                val col = if (idx % 2 == 0) style.accentColor else style.secondaryAccent
                drawCircle(
                    color = col.copy(alpha = alpha),
                    radius = if (idx % 3 == 0) 3.0f else 2.0f,
                    center = Offset(x, y),
                )
            }
        }
    }
}

/**
 * Interactive animated Ranger & Tower diorama window embedded as the centerpiece of each
 * Battle Tower Blade. Incorporates live Option B Ranger animation, themed Tower VFX,
 * active Zord readiness, Milestones menu trigger, optional Expert Modifiers indicator,
 * and a sleek segmented Floor Progress Bar + Checkpoint telemetry directly inside the window.
 */
@Composable
fun TowerBladeAnimatedWindow(
    tower: BattleTowerId,
    style: EarthPrimeBladeStyle,
    snapshot: TowerProgressSnapshot,
    showcaseRanger: RangerDef,
    showcaseSuitFormId: String?,
    activeZordId: String,
    activeZordName: String,
    activeZordPrimary: Color,
    activeZordAccent: Color,
    claimedMilestoneCount: Int,
    totalMilestoneCount: Int,
    selectedModifierIds: List<String>,
    onOpenMilestones: () -> Unit,
    onOpenModifiers: () -> Unit,
    modifier: Modifier = Modifier,
    companionShowcaseRanger: RangerDef? = null,
    companionShowcaseSuitFormId: String? = null,
) {
    val transition = rememberInfiniteTransition(label = "tower_window_${tower.key}")
    val parallax by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "window_parallax",
    )
    val fxPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "window_fx",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.62f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "window_pulse",
    )

    val progressFraction = (snapshot.currentFloor.toFloat() / tower.maxFloor.toFloat()).coerceIn(0f, 1f)
    val allThreeModsArmed = tower == BattleTowerId.EXPERT_LORD_ZEDD &&
        BattleTowerCatalog.hasAllThreeModifiers(selectedModifierIds)

    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 216.dp, max = 258.dp)
            .clip(shape)
            .border(
                width = 1.6.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        style.accentColor.copy(alpha = 0.72f + 0.28f * pulse),
                        style.secondaryAccent.copy(alpha = 0.55f),
                        style.accentColor.copy(alpha = 0.85f),
                    ),
                ),
                shape = shape,
            )
            .testTag("tower_animated_window_${tower.key}"),
    ) {
        // Layer 1: Bespoke 16:9 Option B Pixel-Art Tower Backdrop with slow parallax camera drift
        Image(
            painter = painterResource(id = towerBackdropRes(tower)),
            contentDescription = "${tower.title} animated stage backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = 1.09f
                    scaleY = 1.09f
                    translationX = (parallax - 0.5f) * 20f
                    translationY = (0.5f - parallax) * 6f
                },
        )

        // Layer 2: Cinematic contrast scrim so sprites and integrated HUD stay crisp
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid.copy(alpha = 0.66f),
                        0.26f to ObsidianVoid.copy(alpha = 0.18f),
                        0.66f to ObsidianVoid.copy(alpha = 0.22f),
                        1.0f to ObsidianVoid.copy(alpha = 0.88f),
                    ),
                ),
        )

        // Layer 3: Bespoke Ranger + Tower Atmospheric VFX Canvas
        Canvas(modifier = Modifier.matchParentSize()) {
            when (tower) {
                BattleTowerId.STANDARD -> drawWolfPagodaVfx(fxPhase, pulse)
                BattleTowerId.ADVANCED -> drawGoldZeoPyramidVfx(fxPhase, pulse)
                BattleTowerId.EXPERT_LORD_ZEDD -> drawLordZeddCitadelVfx(
                    phase = fxPhase,
                    pulse = pulse,
                    armedModifierCount = selectedModifierIds.size,
                    allThreeArmed = allThreeModsArmed,
                )
                BattleTowerId.GALAXY_STRATOFORCE -> drawGalaxyStratoforceVfx(fxPhase, pulse)
                BattleTowerId.AQUITAR_RED_SPIRE -> drawGalaxyStratoforceVfx(fxPhase, pulse)
                BattleTowerId.AQUITAR_BLACK_ABYSS -> drawWolfPagodaVfx(fxPhase, pulse)
                BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> drawGalaxyStratoforceVfx(fxPhase, pulse)
                BattleTowerId.ASTRO_SPACE_SPIRE -> drawAstroStarlightDuoVfx(fxPhase, pulse)
            }
        }

        // Layer 4: Live Foreground Stage (Animated Featured Ranger / Duo Showcase + Active Zord Pod)
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 42.dp, bottom = 58.dp, start = 10.dp, end = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left/Center-Left: Live Animated Option B Ranger Showcase (or Duo Showcase when companionShowcaseRanger != null)
            Box(
                modifier = Modifier
                    .weight(if (companionShowcaseRanger != null) 1.35f else 1.1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (companionShowcaseRanger != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tower_duo_ranger_showcase_${tower.key}"),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Hd2dRangerSpritePreview(
                                rangerId = showcaseRanger.id,
                                rangerName = showcaseRanger.name,
                                fallbackDef = showcaseRanger,
                                suitFormId = showcaseSuitFormId,
                                animCategory = RangerAnimCategory.IDLE,
                                interactiveTapFlourish = true,
                                showPedestal = true,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("tower_showcase_ranger_${showcaseRanger.id}"),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Hd2dRangerSpritePreview(
                                rangerId = companionShowcaseRanger.id,
                                rangerName = companionShowcaseRanger.name,
                                fallbackDef = companionShowcaseRanger,
                                suitFormId = companionShowcaseSuitFormId,
                                animCategory = RangerAnimCategory.IDLE,
                                interactiveTapFlourish = true,
                                showPedestal = true,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("tower_showcase_ranger_${companionShowcaseRanger.id}"),
                            )
                        }
                    }
                } else {
                    Hd2dRangerSpritePreview(
                        rangerId = showcaseRanger.id,
                        rangerName = showcaseRanger.name,
                        fallbackDef = showcaseRanger,
                        suitFormId = showcaseSuitFormId,
                        animCategory = RangerAnimCategory.IDLE,
                        interactiveTapFlourish = true,
                        showPedestal = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tower_showcase_ranger_${showcaseRanger.id}"),
                    )
                }
            }

            // Right Stage Column: Tower Lore Callout + Active Zord Readiness Hologram
            Column(
                modifier = Modifier
                    .weight(if (companionShowcaseRanger != null) 0.85f else 0.95f)
                    .fillMaxHeight()
                    .padding(start = 6.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                // Compact Tower Rules / Lore Pill inside the animation window
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = when (tower) {
                            BattleTowerId.STANDARD ->
                                "100-FL survival climb. Defeat resets to FL 1."
                            BattleTowerId.ADVANCED ->
                                "100-FL elite ascent • CP every 10 floors."
                            BattleTowerId.EXPERT_LORD_ZEDD ->
                                if (allThreeModsArmed) {
                                    "FL 50 Serpentera Titan ARMED!"
                                } else {
                                    "50-FL siege • CP every 5 • Secret FL 50 Boss."
                                }
                            BattleTowerId.GALAXY_STRATOFORCE ->
                                "100-FL Galaxy climb • CP every 10 • Stratoforce & Phoenix Pass."
                            BattleTowerId.AQUITAR_RED_SPIRE ->
                                "100-FL Aquitar Waterfall climb • CP every 10 • Red Alien Pass."
                            BattleTowerId.AQUITAR_BLACK_ABYSS ->
                                "100-FL Aquitar Trench climb • CP every 10 • Black Alien Pass."
                            BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE ->
                                "100-FL Hartford Overdrive climb • CP every 10 • Blue Overdrive Battlizer Pass."
                            BattleTowerId.ASTRO_SPACE_SPIRE ->
                                "100-FL Deep-Space climb • CP every 10 • In Space Yellow (R150) & Pink (R200)."
                        },
                        fontSize = 8.5.sp,
                        lineHeight = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (allThreeModsArmed) MorphinGold else TextPrimary.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                    )
                }

                // Active Zord Pod + Optional Quick Modifiers Chip on Expert
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (tower == BattleTowerId.EXPERT_LORD_ZEDD) {
                        Surface(
                            onClick = onOpenModifiers,
                            color = ObsidianVoid.copy(alpha = 0.82f),
                            border = BorderStroke(
                                1.2.dp,
                                if (allThreeModsArmed) MorphinGold else RangerCrimson.copy(alpha = 0.85f),
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("tower_window_modifiers_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "Zedd Modifiers",
                                    tint = if (allThreeModsArmed) MorphinGold else RangerCrimson,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "${selectedModifierIds.size}/3",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (allThreeModsArmed) MorphinGold else TextPrimary,
                                )
                            }
                        }
                    }

                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(9.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            ZordArtPreview(
                                zordId = activeZordId,
                                zordName = activeZordName,
                                primaryColor = activeZordPrimary,
                                accentColor = activeZordAccent,
                                modifier = Modifier.size(28.dp),
                            )
                            Column {
                                Text(
                                    text = "ZORD READY",
                                    fontSize = 6.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                )
                                Text(
                                    text = activeZordName,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(64.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Layer 5: TOP INCORPORATED MENU BAR (Tower Theme Identity + Milestones Menu Trigger)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(7.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(style.accentColor.copy(alpha = 0.7f + 0.3f * pulse)),
                    )
                    Text(
                        text = when (tower) {
                            BattleTowerId.STANDARD -> "WOLF RANGER GAUNTLET"
                            BattleTowerId.ADVANCED -> "GOLD ZEO SOVEREIGN"
                            BattleTowerId.EXPERT_LORD_ZEDD -> "LORD ZEDD CITADEL"
                            BattleTowerId.GALAXY_STRATOFORCE -> "GALAXY STRATOFORCE SPIRE"
                            BattleTowerId.AQUITAR_RED_SPIRE -> "AQUITAR CRIMSON WATERFALL"
                            BattleTowerId.AQUITAR_BLACK_ABYSS -> "AQUITAR OBSIDIAN TRENCH"
                            BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> "HARTFORD OVERDRIVE GYRO-SPIRE"
                            BattleTowerId.ASTRO_SPACE_SPIRE -> "ASTRO STARLIGHT SPIRE"
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Milestones menu control integrated cleanly into the animated window header
            Surface(
                onClick = onOpenMilestones,
                color = ObsidianVoid.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.82f)),
                shape = RoundedCornerShape(7.dp),
                modifier = Modifier.testTag("tower_milestones_button_${tower.key}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Tower Milestones",
                        tint = MorphinGold,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "MILESTONES $claimedMilestoneCount/$totalMilestoneCount",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                        maxLines = 1,
                    )
                }
            }
        }

        // Layer 6: BOTTOM INCORPORATED HUD STRIP (Progress Bar, Checkpoints, Best Floor & Clears)
        Surface(
            color = ObsidianVoid.copy(alpha = 0.84f),
            border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(bottomStart = 13.dp, bottomEnd = 13.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .testTag("tower_window_progress_hud_${tower.key}"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "NEXT FLOOR ${snapshot.currentFloor} / ${tower.maxFloor}",
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    Text(
                        text = "BEST FL ${snapshot.highestFloor} • ${snapshot.clearCount} CLEARS",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DragonEmerald,
                    )
                }

                // Illuminated Arcade Floor Progress Bar with Checkpoint Pips
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                ) {
                    val w = size.width
                    val h = size.height
                    // Track
                    drawRoundRect(
                        color = Color(0xFF121622),
                        cornerRadius = CornerRadius(h * 0.5f, h * 0.5f),
                    )
                    // Animated glowing fill
                    val fillW = (w * progressFraction).coerceAtLeast(if (progressFraction > 0f) h else 0f)
                    if (fillW > 0f) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    style.accentColor,
                                    style.secondaryAccent,
                                    Color.White.copy(alpha = 0.75f * pulse),
                                ),
                                endX = fillW,
                            ),
                            size = Size(fillW, h),
                            cornerRadius = CornerRadius(h * 0.5f, h * 0.5f),
                        )
                    }
                    // Checkpoint tick markers along the bar (when tower has checkpoints)
                    if (tower.checkpointInterval > 0) {
                        val steps = tower.maxFloor / tower.checkpointInterval
                        for (s in 1 until steps) {
                            val tx = w * (s.toFloat() / steps.toFloat())
                            val reached = (s * tower.checkpointInterval) <= snapshot.checkpointFloor
                            drawLine(
                                color = if (reached) MorphinGold else MetallicSilver.copy(alpha = 0.40f),
                                start = Offset(tx, 1f),
                                end = Offset(tx, h - 1f),
                                strokeWidth = 1.6f,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (tower.checkpointInterval <= 0) Icons.Filled.Warning else Icons.Filled.Flag,
                            contentDescription = null,
                            tint = if (tower.checkpointInterval <= 0) RangerCrimson else CyberCyan,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = if (tower.checkpointInterval <= 0) {
                                "NO CHECKPOINTS • HIGHEST FLOOR SAVED"
                            } else {
                                "CHECKPOINT: FLOOR ${snapshot.checkpointFloor}"
                            },
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tower.checkpointInterval <= 0) RangerCrimson else CyberCyan,
                        )
                    }
                    Text(
                        text = if (companionShowcaseRanger != null) {
                            "${showcaseRanger.name.uppercase()} & ${companionShowcaseRanger.name.uppercase()}"
                        } else {
                            showcaseRanger.name.uppercase()
                        },
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawWolfPagodaVfx(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height

    // Moonlit Pai Zhuq violet-cyan spirit aura behind the Wolf Ranger
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                ShadowViolet.copy(alpha = 0.34f * pulse),
                CyberCyan.copy(alpha = 0.14f * pulse),
                Color.Transparent,
            ),
            center = Offset(w * 0.30f, h * 0.56f),
            radius = h * 0.44f,
        ),
        radius = h * 0.44f,
        center = Offset(w * 0.30f, h * 0.56f),
    )

    // Swirling spirit rings around the pagoda floor
    val ringRadius = h * (0.16f + 0.10f * phase)
    drawCircle(
        color = CyberCyan.copy(alpha = (1f - phase) * 0.35f),
        radius = ringRadius,
        center = Offset(w * 0.30f, h * 0.66f),
        style = Stroke(width = 2.0f),
    )

    // Rising spirit wisps & violet embers
    for (i in 0 until 8) {
        val t = (phase + i * 0.125f) % 1f
        val x = w * (0.08f + (i * 0.12f)) + sin((t * 2f * PI + i).toDouble()).toFloat() * 10f
        val y = h * (0.82f - t * 0.68f)
        val a = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.72f
        val col = if (i % 2 == 0) ShadowViolet else CyberCyan
        drawCircle(color = col.copy(alpha = a), radius = if (i % 3 == 0) 3.4f else 2.2f, center = Offset(x, y))
    }
}

private fun DrawScope.drawGoldZeoPyramidVfx(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height

    // Radiant Triforian golden pyramid sunbeams sweeping from the upper-center spire
    val apex = Offset(w * 0.54f, h * 0.14f)
    for (i in 0 until 3) {
        val sweep = sin((phase * 2f * PI + i * 2.1).toDouble()).toFloat()
        val targetX = w * (0.18f + i * 0.32f) + sweep * w * 0.08f
        val beamPath = Path().apply {
            moveTo(apex.x, apex.y)
            lineTo(targetX - 28f, h * 0.85f)
            lineTo(targetX + 28f, h * 0.85f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    MorphinGold.copy(alpha = 0.22f * pulse),
                    CyberCyan.copy(alpha = 0.07f),
                    Color.Transparent,
                ),
            ),
        )
    }

    // Golden Zeo crystal glow behind Gold Ranger
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                MorphinGold.copy(alpha = 0.34f * pulse),
                Color.White.copy(alpha = 0.10f * pulse),
                Color.Transparent,
            ),
            center = Offset(w * 0.30f, h * 0.56f),
            radius = h * 0.42f,
        ),
        radius = h * 0.42f,
        center = Offset(w * 0.30f, h * 0.56f),
    )

    // Floating Triforian diamond motes
    for (i in 0 until 9) {
        val t = (phase + i * 0.11f) % 1f
        val x = w * (0.06f + i * 0.11f)
        val y = h * (0.84f - t * 0.66f)
        val a = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.78f
        val col = if (i % 3 == 0) CyberCyan else MorphinGold
        drawCircle(color = col.copy(alpha = a), radius = if (i % 2 == 0) 3.0f else 2.0f, center = Offset(x, y))
    }
}

private fun DrawScope.drawLordZeddCitadelVfx(
    phase: Float,
    pulse: Float,
    armedModifierCount: Int,
    allThreeArmed: Boolean,
) {
    val w = size.width
    val h = size.height

    // Blood-crimson Dark Citadel aura + eclipse flare
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                RangerCrimson.copy(alpha = (if (allThreeArmed) 0.42f else 0.28f) * pulse),
                if (allThreeArmed) MorphinGold.copy(alpha = 0.14f * pulse) else Color.Transparent,
                Color.Transparent,
            ),
            center = Offset(w * 0.68f, h * 0.38f),
            radius = h * 0.48f,
        ),
        radius = h * 0.48f,
        center = Offset(w * 0.68f, h * 0.38f),
    )

    // Crackling jagged crimson Z-lightning bolts across the upper dark citadel
    val boltActive = sin(phase * 6f * PI).toFloat() > 0.15f
    if (boltActive) {
        val boltColor = if (allThreeArmed) MorphinGold else RangerCrimson
        val bolt = Path().apply {
            val sx = w * (0.62f + 0.12f * sin(phase * 2f * PI).toFloat())
            moveTo(sx, h * 0.10f)
            lineTo(sx - 18f, h * 0.28f)
            lineTo(sx + 10f, h * 0.42f)
            lineTo(sx - 14f, h * 0.62f)
        }
        drawPath(
            path = bolt,
            color = boltColor.copy(alpha = 0.55f * pulse),
            style = Stroke(width = 4.2f, cap = StrokeCap.Round),
        )
        drawPath(
            path = bolt,
            color = Color.White.copy(alpha = 0.72f * pulse),
            style = Stroke(width = 1.5f, cap = StrokeCap.Round),
        )
    }

    // 3 Orbiting Modifier Resonance Orbs visualizing Lord Zedd's armed challenge seals
    val orbCenter = Offset(w * 0.68f, h * 0.36f)
    for (i in 0 until 3) {
        val angle = (phase * 2f * PI + i * (2f * PI / 3f)).toDouble()
        val ox = orbCenter.x + cos(angle).toFloat() * 24f
        val oy = orbCenter.y + sin(angle).toFloat() * 11f
        val armed = i < armedModifierCount
        val col = when {
            allThreeArmed -> MorphinGold
            armed -> RangerCrimson
            else -> MetallicSilver.copy(alpha = 0.30f)
        }
        if (armed) {
            drawCircle(
                color = col.copy(alpha = 0.35f * pulse),
                radius = 7.5f,
                center = Offset(ox, oy),
            )
        }
        drawCircle(
            color = col,
            radius = if (armed) 3.8f else 2.5f,
            center = Offset(ox, oy),
        )
    }

    // Rising crimson cinders
    for (i in 0 until 8) {
        val t = (phase + i * 0.13f) % 1f
        val x = w * (0.10f + i * 0.11f) + sin((t * 3f * PI + i).toDouble()).toFloat() * 8f
        val y = h * (0.84f - t * 0.68f)
        val a = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.76f
        val col = if (allThreeArmed && i % 2 == 0) MorphinGold else RangerCrimson
        drawCircle(color = col.copy(alpha = a), radius = if (i % 2 == 0) 3.0f else 2.0f, center = Offset(x, y))
    }
}

private fun DrawScope.drawGalaxyStratoforceVfx(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height

    // Lights of Orion golden-crimson phoenix aura + cobalt Stratoforce slipstream
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                CyberCyan.copy(alpha = 0.30f * pulse),
                MorphinGold.copy(alpha = 0.18f * pulse),
                Color.Transparent,
            ),
            center = Offset(w * 0.30f, h * 0.54f),
            radius = h * 0.44f,
        ),
        radius = h * 0.44f,
        center = Offset(w * 0.30f, h * 0.54f),
    )

    for (i in 0 until 8) {
        val t = (phase + i * 0.125f) % 1f
        val x = w * (0.08f + i * 0.115f) + sin((t * 2f * PI + i).toDouble()).toFloat() * 9f
        val y = h * (0.84f - t * 0.68f)
        val a = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.75f
        val col = when (i % 3) {
            0 -> CyberCyan
            1 -> MorphinGold
            else -> RangerCrimson
        }
        drawCircle(color = col.copy(alpha = a), radius = if (i % 2 == 0) 3.2f else 2.1f, center = Offset(x, y))
    }
}

private fun DrawScope.drawAstroStarlightDuoVfx(phase: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    val astroPink = Color(0xFFF472B6)

    // Twin Astro Starlight auras behind In Space Pink Ranger (left) and In Space Yellow Ranger (next to her)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                astroPink.copy(alpha = 0.32f * pulse),
                CyberCyan.copy(alpha = 0.14f * pulse),
                Color.Transparent,
            ),
            center = Offset(w * 0.19f, h * 0.54f),
            radius = h * 0.38f,
        ),
        radius = h * 0.38f,
        center = Offset(w * 0.19f, h * 0.54f),
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                MorphinGold.copy(alpha = 0.32f * pulse),
                astroPink.copy(alpha = 0.14f * pulse),
                Color.Transparent,
            ),
            center = Offset(w * 0.42f, h * 0.54f),
            radius = h * 0.38f,
        ),
        radius = h * 0.38f,
        center = Offset(w * 0.42f, h * 0.54f),
    )

    for (i in 0 until 9) {
        val t = (phase + i * 0.11f) % 1f
        val x = w * (0.07f + i * 0.105f) + sin((t * 2f * PI + i).toDouble()).toFloat() * 8f
        val y = h * (0.84f - t * 0.68f)
        val a = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.78f
        val col = when (i % 3) {
            0 -> astroPink
            1 -> MorphinGold
            else -> CyberCyan
        }
        drawCircle(color = col.copy(alpha = a), radius = if (i % 2 == 0) 3.2f else 2.1f, center = Offset(x, y))
    }
}

