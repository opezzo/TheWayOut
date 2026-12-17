package com.example.ui.hd2d

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecOpsTacticalProfile
import com.example.model.SpecialOpsWeaponCatalog
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadePixelShapeSmall
import kotlin.math.sin

/**
 * Registry mapping every Ranger in [SignatureWeaponCatalog.allWeapons] to an explicit,
 * series-authentic HD 2D pixel-art weapon sprite definition.
 *
 * Strictly visual — never alters signature weapon stats, levels, abilities, or combat math.
 */
object Hd2dSignatureWeaponRegistry {

    private val rangerToStyle: Map<String, Hd2dWeaponStyle> = mapOf(
        // Mighty Morphin Power Rangers
        "mmpr_red" to Hd2dWeaponStyle.POWER_SWORD,
        "mmpr_green" to Hd2dWeaponStyle.DRAGON_DAGGER,
        "mmpr_blue" to Hd2dWeaponStyle.POWER_LANCE,
        "mmpr_pink" to Hd2dWeaponStyle.POWER_BOW,
        "mmpr_white" to Hd2dWeaponStyle.SABA_SABER,
        "mmpr_ninjor" to Hd2dWeaponStyle.TEMPLE_NINJA_SWORD,
        // Dino Thunder
        "dino_red" to Hd2dWeaponStyle.TYRANNO_STAFF,
        "dino_black" to Hd2dWeaponStyle.BRACHIO_STAFF,
        "dino_yellow" to Hd2dWeaponStyle.PTERA_GRIPS,
        "dino_white" to Hd2dWeaponStyle.DRAGO_SWORD,
        // S.P.D.
        "spd_red" to Hd2dWeaponStyle.DELTA_BLASTER,
        "spd_blue" to Hd2dWeaponStyle.DELTA_BATON,
        "spd_green" to Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
        "spd_shadow" to Hd2dWeaponStyle.SHADOW_SABER,
        // Ninja Storm
        "ninja_red" to Hd2dWeaponStyle.HAWK_BLASTER,
        "ninja_blue" to Hd2dWeaponStyle.SONIC_FIN,
        "ninja_yellow" to Hd2dWeaponStyle.LION_HAMMER,
        "ninja_crimson" to Hd2dWeaponStyle.CRIMSON_BLASTER,
        "ninja_navy" to Hd2dWeaponStyle.THUNDER_STAFF,
        "ninja_green" to Hd2dWeaponStyle.SAMURAI_SABER,
        // Mystic Force
        "mystic_red" to Hd2dWeaponStyle.MAGI_STAFF,
        "mystic_blue" to Hd2dWeaponStyle.MERMAID_HYDRO_STAFF,
        "mystic_green" to Hd2dWeaponStyle.MAGI_AXE,
        "mystic_gold" to Hd2dWeaponStyle.SOLARIS_LASER,
        // In Space
        "in_space_red" to Hd2dWeaponStyle.SPIRAL_SABER,
        "in_space_blue" to Hd2dWeaponStyle.ASTRO_AXE,
        "in_space_black" to Hd2dWeaponStyle.LUNAR_LANCE,
        "in_space_yellow" to Hd2dWeaponStyle.STAR_SLINGER,
        "in_space_pink" to Hd2dWeaponStyle.SATELLITE_STUNNER,
        "in_space_silver" to Hd2dWeaponStyle.SILVERIZER,
        // Lost Galaxy (Earth Prime Act II Story Campaign & Template Asset)
        "lost_galaxy_green" to Hd2dWeaponStyle.QUASAR_SABER,
        "lost_galaxy_phoenix" to Hd2dWeaponStyle.PHOENIX_QUASAR_SABER,
        "lost_galaxy_magna_defender" to Hd2dWeaponStyle.MAGNA_BLASTER,
        // Alien Rangers of Aquitar
        "alien_white" to Hd2dWeaponStyle.AQUITIAN_SABER,
        "alien_red" to Hd2dWeaponStyle.AQUITIAN_APE_KATANA,
        "alien_blue" to Hd2dWeaponStyle.AQUITIAN_LASER,
        "alien_yellow" to Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET,
        "alien_black" to Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI,
        // Battle Tower Exclusives
        "jungle_purple" to Hd2dWeaponStyle.WOLF_MORPHER_CLAW,
        "zeo_gold" to Hd2dWeaponStyle.GOLDEN_POWER_STAFF,
        "zeo_auric" to Hd2dWeaponStyle.SWORD_OF_AURIC,
        // Power Rangers Turbo
        "turbo_red" to Hd2dWeaponStyle.TURBO_LIGHTNING_SWORD,
        "turbo_blue" to Hd2dWeaponStyle.TURBO_HAND_BLASTERS,
        "turbo_green" to Hd2dWeaponStyle.TURBO_THUNDER_CANNON,
        "turbo_yellow" to Hd2dWeaponStyle.TURBO_STAR_CHARGERS,
        "turbo_pink" to Hd2dWeaponStyle.TURBO_WIND_FIRE,
        "turbo_blue_centurion" to Hd2dWeaponStyle.CENTURION_SYNERGIZER,
        // Terra Venture Master Council Chosen
        "ranger_turtle" to Hd2dWeaponStyle.HERMES_SHIELD,
        "ranger_titanium" to Hd2dWeaponStyle.TITANIUM_LASER,
        "ranger_phantom" to Hd2dWeaponStyle.PHANTOM_NAVIGATOR,
        // Earth Prime Campaign Act I — Dairanger Red
        "dairanger_red" to Hd2dWeaponStyle.STAR_SWORD_DAIREN_ROD,
        // Operation Overdrive
        "overdrive_blue" to Hd2dWeaponStyle.DRIVE_DEFENDER,
        // Time Force
        "time_force_pink" to Hd2dWeaponStyle.CHRONO_SABERS,
    )

    fun hasExplicitSprite(rangerId: String): Boolean = rangerToStyle.containsKey(rangerId)

    fun styleForRanger(rangerId: String, suitFormId: String? = null): Hd2dWeaponStyle =
        if (!suitFormId.isNullOrBlank()) {
            Hd2dRangerRegistry.resolve(rangerId, suitFormId = suitFormId).weaponStyle
        } else {
            rangerToStyle[rangerId] ?: Hd2dRangerRegistry.resolve(rangerId).weaponStyle
        }

    fun defaultVictoryPoseFor(weaponStyle: Hd2dWeaponStyle, slotIndex: Int): Hd2dVictoryPoseVariant {
        if (slotIndex == 0) return Hd2dVictoryPoseVariant.LEADER_SALUTE
        return when (weaponStyle.choreography()) {
            Hd2dWeaponChoreography.BLASTER_AIM -> Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH
            Hd2dWeaponChoreography.LANCE_THRUST,
            Hd2dWeaponChoreography.STAFF_CHANNEL,
            -> Hd2dVictoryPoseVariant.POLEARM_PLANT
            Hd2dWeaponChoreography.DAGGER_SPIN -> Hd2dVictoryPoseVariant.DUAL_STRIKE
            Hd2dWeaponChoreography.HAMMER_SLAM -> Hd2dVictoryPoseVariant.GUARD_STANCE
            Hd2dWeaponChoreography.SWORD_CLEAVE ->
                if (slotIndex % 2 == 1) Hd2dVictoryPoseVariant.GUARD_STANCE else Hd2dVictoryPoseVariant.MARTIAL_CREST
        }
    }
}

/**
 * Crisp transparent-background HD 2D pixel-art signature weapon sprite for item cards,
 * Ranger profiles, Combat Codex entries, Loot Pod rewards, and Global Reward Notifications.
 */
@Composable
fun Hd2dSignatureWeaponSprite(
    rangerId: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    showArcadeFrame: Boolean = true,
    accentOverride: Color? = null,
    animateGlow: Boolean = true,
    suitFormId: String? = null,
    alternateWeaponId: String? = null,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val specOpsFromRangerArg = remember(rangerId, alternateWeaponId) {
        if (alternateWeaponId.isNullOrBlank()) SpecialOpsWeaponCatalog.byId(rangerId) else null
    }
    val effectiveRangerId = specOpsFromRangerArg?.rangerId ?: rangerId
    val effectiveAlternateWeaponId = alternateWeaponId?.takeIf { it.isNotBlank() } ?: specOpsFromRangerArg?.id
    val weaponDef = remember(effectiveRangerId) { SignatureWeaponCatalog.weaponFor(effectiveRangerId) }
    val weaponStyle = remember(effectiveRangerId, suitFormId) { Hd2dSignatureWeaponRegistry.styleForRanger(effectiveRangerId, suitFormId) }
    val approvedWeaponSpec = remember(effectiveRangerId, suitFormId) { ApprovedRangerArtworkRegistry.resolveForWeapon(effectiveRangerId, suitFormId) }
    val challengeWeapon = remember(effectiveAlternateWeaponId) {
        effectiveAlternateWeaponId?.let { GridDungeonChallengeCatalog.challengeWeaponById(it) }
    }
    val specOpsWeapon = remember(effectiveAlternateWeaponId) {
        effectiveAlternateWeaponId?.let { SpecialOpsWeaponCatalog.byId(it) }
    }
    val machineWeapon = remember(effectiveAlternateWeaponId) {
        effectiveAlternateWeaponId?.let { com.example.model.MachineWeaponCatalog.weaponById(it) }
    }
    val innateWeapon = remember(effectiveAlternateWeaponId) {
        effectiveAlternateWeaponId?.let { com.example.model.InnateLoadoutWeaponCatalog.weaponById(it) }
    }
    val accent = accentOverride
        ?: challengeWeapon?.auraStyle?.secondaryColor
        ?: specOpsWeapon?.accentColor
        ?: machineWeapon?.accentColor
        ?: innateWeapon?.accentColor
        ?: weaponDef.accentColor
    val contentLabel = challengeWeapon?.name
        ?: specOpsWeapon?.name
        ?: machineWeapon?.name
        ?: innateWeapon?.name
        ?: weaponDef.name

    val glowPhase = if (animateGlow) {
        val transition = rememberInfiniteTransition(label = "sig_weapon_glow_${rangerId}_${alternateWeaponId ?: "base"}")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 6.2831855f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sig_weapon_phase",
        )
        phase
    } else {
        0.7f
    }

    val canvasContent: @Composable () -> Unit = {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = "$contentLabel weapon sprite" },
        ) {
            val side = minOf(this.size.width, this.size.height)
            val origin = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
            val pulse = 0.5f + 0.5f * sin(glowPhase)
            val center = Offset(origin.x + side * 0.5f, origin.y + side * 0.5f)
            val px = side / 20f

            if (challengeWeapon != null) {
                val auraPrimary = challengeWeapon.auraStyle.primaryColor
                val auraSecondary = challengeWeapon.auraStyle.secondaryColor
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            auraPrimary.copy(alpha = 0.34f + 0.16f * pulse),
                            auraSecondary.copy(alpha = 0.18f + 0.10f * pulse),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = side * 0.52f,
                    ),
                    radius = side * 0.52f,
                    center = center,
                )
            }

            if (specOpsWeapon != null) {
                val originalRes = specOpsWeapon.originalWeaponDrawableRes
                val processedSpecOpsAsset = SpecOpsWeaponIconProcessor.loadProcessedWeapon(
                    context = context,
                    weaponId = specOpsWeapon.id,
                    originalDrawableRes = originalRes,
                )
                if (processedSpecOpsAsset != null) {
                    // Illuminated cool tactical slate spotlight so black primary surfaces and
                    // #000000 pixel outlines separate cleanly against dark UI containers.
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                SpecOpsWeaponIconProcessor.TacticalBackingSpotlightCenter.copy(
                                    alpha = 0.90f + 0.06f * pulse,
                                ),
                                SpecOpsWeaponIconProcessor.TacticalBackingSpotlightMid.copy(alpha = 0.78f),
                                SpecOpsWeaponIconProcessor.TacticalBackingSpotlightEdge.copy(alpha = 0.36f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = side * 0.56f,
                        ),
                        radius = side * 0.56f,
                        center = center,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.16f + 0.08f * pulse),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = side * 0.50f,
                        ),
                        radius = side * 0.50f,
                        center = center,
                    )
                    val bounds = processedSpecOpsAsset.opaqueBounds
                    val (drawW, drawH) = SpecOpsWeaponIconProcessor.computeAspectPreservingDrawSize(
                        opaqueBounds = bounds,
                        fitSidePx = side * 0.88f,
                    )
                    val srcOffset = SpecOpsWeaponIconProcessor.sourceOffset(bounds)
                    val srcSize = SpecOpsWeaponIconProcessor.sourceSize(bounds)
                    // Subtle light-steel silhouette halo strictly behind the original sprite
                    // so outer #000000 outlines remain crisp at 40dp-58dp without altering sprite pixels.
                    val rimOffsetPx = (side * 0.022f).coerceIn(1f, 2.2f)
                    val rimFilter = SpecOpsWeaponIconProcessor.TacticalSilhouetteRimFilter
                    drawApprovedPixelAsset(
                        bitmap = processedSpecOpsAsset.imageBitmap,
                        centerX = center.x - rimOffsetPx,
                        centerY = center.y,
                        drawWidthPx = drawW,
                        drawHeightPx = drawH,
                        srcOffset = srcOffset,
                        srcSize = srcSize,
                        alpha = 0.34f,
                        colorFilter = rimFilter,
                    )
                    drawApprovedPixelAsset(
                        bitmap = processedSpecOpsAsset.imageBitmap,
                        centerX = center.x + rimOffsetPx,
                        centerY = center.y,
                        drawWidthPx = drawW,
                        drawHeightPx = drawH,
                        srcOffset = srcOffset,
                        srcSize = srcSize,
                        alpha = 0.34f,
                        colorFilter = rimFilter,
                    )
                    drawApprovedPixelAsset(
                        bitmap = processedSpecOpsAsset.imageBitmap,
                        centerX = center.x,
                        centerY = center.y - rimOffsetPx,
                        drawWidthPx = drawW,
                        drawHeightPx = drawH,
                        srcOffset = srcOffset,
                        srcSize = srcSize,
                        alpha = 0.34f,
                        colorFilter = rimFilter,
                    )
                    drawApprovedPixelAsset(
                        bitmap = processedSpecOpsAsset.imageBitmap,
                        centerX = center.x,
                        centerY = center.y + rimOffsetPx,
                        drawWidthPx = drawW,
                        drawHeightPx = drawH,
                        srcOffset = srcOffset,
                        srcSize = srcSize,
                        alpha = 0.34f,
                        colorFilter = rimFilter,
                    )
                    // Draw the original weapon sprite with ONLY its primary color converted to black.
                    drawApprovedPixelAsset(
                        bitmap = processedSpecOpsAsset.imageBitmap,
                        centerX = center.x,
                        centerY = center.y,
                        drawWidthPx = drawW,
                        drawHeightPx = drawH,
                        srcOffset = srcOffset,
                        srcSize = srcSize,
                    )
                } else {
                    drawSpecOpsTacticalWeaponSprite(
                        spec = specOpsWeapon,
                        topLeft = origin,
                        sizePx = side,
                        pulse = pulse,
                    )
                }
            } else {
                val weaponDrawableRes = when (alternateWeaponId) {
                    "wpn_time_force_pink_v5" -> com.example.R.drawable.img_weapon_time_force_pink_v5_option_b
                    "wpn_lost_galaxy_magna_defender_sword" -> com.example.R.drawable.img_weapon_lost_galaxy_magna_defender_sword_option_b
                    "wpn_zord_torozord_axe" -> com.example.R.drawable.img_weapon_zord_torozord_axe_option_b
                    "wpn_zord_torozord_sword" -> com.example.R.drawable.img_weapon_zord_torozord_sword_option_b
                    else -> approvedWeaponSpec?.weaponDrawableRes
                }
                val approvedWeaponBitmap = weaponDrawableRes?.let {
                    ApprovedRangerBitmapStore.loadDrawable(it)
                }
                if (approvedWeaponBitmap != null) {
                    val weaponScaleMultiplier = if (rangerId == "mmpr_green" || alternateWeaponId == "wpn_mmpr_green" || weaponStyle == Hd2dWeaponStyle.DRAGON_DAGGER) {
                        1.45f
                    } else {
                        0.96f
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.24f + 0.12f * pulse),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = side * 0.48f,
                        ),
                        radius = side * 0.48f,
                        center = center,
                    )
                    drawApprovedPixelAsset(
                        bitmap = approvedWeaponBitmap,
                        centerX = center.x,
                        centerY = center.y,
                        drawWidthPx = side * weaponScaleMultiplier,
                        drawHeightPx = side * weaponScaleMultiplier,
                    )
                } else {
                    drawSignatureWeaponSprite(
                        style = weaponStyle,
                        accentColor = accent,
                        topLeft = origin,
                        sizePx = side,
                        glowPhase = glowPhase,
                    )
                }
            }

            if (challengeWeapon != null) {
                val aura1 = challengeWeapon.auraStyle.primaryColor
                val aura2 = challengeWeapon.auraStyle.secondaryColor
                val p1 = Color.White.copy(alpha = 0.85f)
                val step = if (pulse > 0.5f) 1 else 0
                drawRect(aura1, Offset(origin.x + (2 + step) * px, origin.y + 3 * px), Size(px * 1.6f, px * 1.6f))
                drawRect(aura2, Offset(origin.x + 15 * px, origin.y + (2 + step) * px), Size(px * 1.6f, px * 1.6f))
                drawRect(aura2, Offset(origin.x + (3 - step) * px, origin.y + 15 * px), Size(px * 1.5f, px * 1.5f))
                drawRect(p1, Offset(origin.x + 16 * px, origin.y + (14 - step) * px), Size(px * 1.4f, px * 1.4f))
                drawRect(aura1.copy(alpha = 0.9f), Offset(origin.x + px, origin.y + px), Size(px * 3f, px * 0.8f))
                drawRect(aura2.copy(alpha = 0.9f), Offset(origin.x + 16 * px, origin.y + 18.2f * px), Size(px * 3f, px * 0.8f))
            }
        }
    }

    if (showArcadeFrame) {
        val frameContainerColor = if (specOpsWeapon != null) {
            SpecOpsWeaponIconProcessor.TacticalBackingFrameColor
        } else {
            ArcadeCabinetDark
        }
        val framePadding = if (specOpsWeapon != null) 2.dp else 3.dp
        Surface(
            color = frameContainerColor,
            border = BorderStroke(if (challengeWeapon != null) 2.dp else 1.5.dp, accent.copy(alpha = 0.90f)),
            shape = ArcadePixelShapeSmall,
            modifier = modifier.size(size),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(framePadding),
                contentAlignment = Alignment.Center,
            ) {
                canvasContent()
            }
        }
    } else {
        Box(
            modifier = modifier.size(size),
            contentAlignment = Alignment.Center,
        ) {
            canvasContent()
        }
    }
}

private fun DrawScope.drawSpecOpsTacticalWeaponSprite(
    spec: com.example.model.SpecOpsExclusiveWeaponDef,
    topLeft: Offset,
    sizePx: Float,
    pulse: Float,
) {
    val px = sizePx / 20f
    val outline = Color(0xFF05070C)
    val obsidianDark = Color(0xFF11151E)
    val obsidianMid = Color(0xFF232A38)
    val gunmetalHighlight = Color(0xFF475569)
    val accent = spec.accentColor
    val trim = spec.secondaryAccentColor

    fun p(x: Int, y: Int, w: Int = 1, h: Int = 1, c: Color) {
        drawRect(
            color = c,
            topLeft = Offset(topLeft.x + x * px, topLeft.y + y * px),
            size = Size(w * px + 0.35f, h * px + 0.35f),
        )
    }

    val center = Offset(topLeft.x + sizePx * 0.5f, topLeft.y + sizePx * 0.5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.26f + 0.10f * pulse), Color.Transparent),
            center = center,
            radius = sizePx * 0.48f,
        ),
        radius = sizePx * 0.48f,
        center = center,
    )

    if (spec.id == SpecialOpsWeaponCatalog.BLACK_SABA_ID) {
        for (i in 0..11) {
            val bx = 6 + i
            val by = 13 - i
            p(bx - 1, by - 1, 3, 3, outline)
            p(bx, by, 2, 2, obsidianMid)
            p(bx + 1, by, 1, 1, gunmetalHighlight)
            if (i % 3 == 0) p(bx, by + 1, 1, 1, trim)
        }
        p(17, 1, 2, 2, Color.White)
        p(4, 10, 6, 5, outline)
        p(5, 11, 4, 3, obsidianDark)
        p(5, 11, 4, 1, trim)
        p(2, 14, 4, 4, outline)
        p(3, 15, 2, 2, obsidianMid)
        p(1, 16, 3, 3, outline)
        p(2, 17, 1, 1, trim)
        p(1, 17, 1, 1, Color(0xFFFF3B30))
        return
    }

    when (spec.tacticalProfile) {
        SpecOpsTacticalProfile.HEAVY_TACTICAL_SWORD,
        SpecOpsTacticalProfile.TACTICAL_SABER_LONG,
        -> {
            for (i in 0..10) {
                val bx = 6 + i
                val by = 13 - i
                p(bx - 1, by - 1, 3, 3, outline)
                p(bx, by, 2, 2, obsidianMid)
                p(bx + 1, by, 1, 1, if (i % 2 == 0) accent else gunmetalHighlight)
            }
            p(16, 2, 2, 2, Color.White)
            p(4, 11, 6, 4, outline); p(5, 12, 4, 2, obsidianDark); p(6, 12, 2, 1, trim)
            p(2, 14, 4, 4, outline); p(3, 15, 2, 2, accent)
        }
        SpecOpsTacticalProfile.TACTICAL_CARBINE_RIFLE -> {
            p(2, 8, 16, 6, outline)
            p(3, 9, 14, 4, obsidianDark)
            p(4, 9, 12, 1, gunmetalHighlight)
            p(6, 6, 6, 3, outline); p(7, 7, 4, 1, accent)
            p(15, 9, 3, 2, trim)
            p(4, 13, 3, 4, outline); p(5, 14, 1, 2, obsidianMid)
            p(9, 13, 3, 4, outline); p(10, 14, 1, 2, accent)
        }
        SpecOpsTacticalProfile.REINFORCED_POLEARM -> {
            for (i in 0..12) {
                val pxPos = 3 + i
                val pyPos = 16 - i
                p(pxPos - 1, pyPos - 1, 2, 2, outline)
                p(pxPos, pyPos, 1, 1, obsidianMid)
            }
            p(13, 2, 5, 5, outline); p(14, 3, 3, 3, accent); p(15, 3, 1, 2, Color.White)
            p(1, 15, 4, 4, outline); p(2, 16, 2, 2, trim)
        }
        SpecOpsTacticalProfile.STEALTH_DAGGER_CLAW -> {
            for (i in 0..7) {
                val dx = 7 + i
                val dy = 12 - i
                p(dx - 1, dy - 1, 3, 3, outline)
                p(dx, dy, 2, 2, obsidianMid)
                p(dx + 1, dy, 1, 1, accent)
            }
            p(4, 11, 5, 5, outline); p(5, 12, 3, 3, obsidianDark); p(5, 13, 2, 1, trim)
            p(2, 14, 3, 3, outline); p(3, 15, 1, 1, accent)
        }
    }
    if (pulse > 0.6f) {
        p(14, 4, 1, 1, Color.White)
    }
}

/**
 * 20x20 transparent-background HD 2D pixel-art weapon sprite renderer.
 * Every single one of the 41 Rangers' weapons has bespoke silhouette, proportions,
 * palette, outline, shading, and specular highlight pixels matching its Power Rangers design.
 */
fun DrawScope.drawSignatureWeaponSprite(
    style: Hd2dWeaponStyle,
    accentColor: Color,
    topLeft: Offset,
    sizePx: Float,
    glowPhase: Float = 0f,
) {
    val px = sizePx / 20f
    val pulse = 0.5f + 0.5f * sin(glowPhase)

    // Subtle transparent radial energy halo behind the weapon (no opaque background box)
    val center = Offset(topLeft.x + sizePx * 0.5f, topLeft.y + sizePx * 0.5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.24f + 0.12f * pulse),
                Color.Transparent,
            ),
            center = center,
            radius = sizePx * 0.48f,
        ),
        radius = sizePx * 0.48f,
        center = center,
    )

    val outline = Color(0xFF0A0D14)
    val steelBright = Color(0xFFF3F8FF)
    val steelMid = Color(0xFFB8C9DC)
    val steelDark = Color(0xFF5D728A)
    val goldBright = Color(0xFFFFF1A8)
    val goldBase = Color(0xFFFFC83D)
    val goldDark = Color(0xFFA66E12)
    val crimson = Color(0xFFE52521)
    val crimsonDark = Color(0xFF8B1218)
    val emerald = Color(0xFF10B981)
    val emeraldBright = Color(0xFF6EE7B7)
    val cobalt = Color(0xFF2563EB)
    val cyan = Color(0xFF38BDF8)
    val pink = Color(0xFFEC4899)
    val pinkBright = Color(0xFFF9A8D4)
    val yellow = Color(0xFFFACC15)
    val purple = Color(0xFF9333EA)
    val purpleBright = Color(0xFFD8B4FE)
    val obsidian = Color(0xFF1E2430)
    val ivory = Color(0xFFF8FAFC)

    fun p(x: Int, y: Int, w: Int = 1, h: Int = 1, color: Color) {
        drawRect(
            color = color,
            topLeft = Offset(topLeft.x + x * px, topLeft.y + y * px),
            size = Size(w * px + 0.35f, h * px + 0.35f),
        )
    }

    fun diagBlade(
        startX: Int,
        startY: Int,
        steps: Int,
        dx: Int,
        dy: Int,
        core: Color,
        edge: Color,
        thickness: Int = 2,
    ) {
        for (i in 0 until steps) {
            val cx = startX + i * dx
            val cy = startY + i * dy
            p(cx - 1, cy, 1, 1, outline)
            p(cx + thickness, cy, 1, 1, outline)
            p(cx, cy - 1, thickness, 1, outline)
            p(cx, cy + 1, thickness, 1, outline)
        }
        for (i in 0 until steps) {
            val cx = startX + i * dx
            val cy = startY + i * dy
            p(cx, cy, thickness, 1, core)
            p(cx, cy, 1, 1, edge)
        }
    }

    when (style) {
        Hd2dWeaponStyle.POWER_SWORD -> {
            // MMPR Red Power Sword: broad crimson-gold winged crossguard, Tyrannosaurus gem, silver diamond blade
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelMid, edge = steelBright, thickness = 2)
            p(16, 2, 2, 2, steelBright) // blade tip
            // Crimson-gold broad crossguard
            p(4, 10, 6, 4, outline)
            p(5, 11, 4, 2, crimson)
            p(4, 10, 2, 2, goldBase)
            p(8, 13, 2, 2, goldBase)
            p(6, 11, 2, 2, goldBright) // Tyrannosaurus Power Coin crest
            // Grip & gold pommel
            p(3, 14, 3, 3, outline)
            p(4, 14, 2, 2, crimsonDark)
            p(2, 16, 3, 3, outline)
            p(3, 17, 1, 1, goldBright)
        }

        Hd2dWeaponStyle.DRAGON_DAGGER -> {
            // MMPR Green Dragon Dagger: enlarged gold flute-dagger with silver dragon-tooth blade, red mouthpiece grip, green gem
            diagBlade(startX = 7, startY = 12, steps = 11, dx = 1, dy = -1, core = steelMid, edge = steelBright, thickness = 3)
            p(17, 2, 2, 2, steelBright) // blade tip
            // Golden flute body with silver finger keys & dragon crest
            p(4, 10, 6, 6, outline)
            p(5, 11, 4, 4, goldBase)
            p(6, 11, 3, 3, goldBright)
            p(8, 10, 2, 2, emeraldBright) // Dragon coin jewel
            // Curved dragon wing guard
            p(5, 8, 4, 3, goldDark)
            p(9, 12, 3, 3, goldBase)
            // Red flute mouthpiece hilt
            p(2, 14, 4, 4, outline)
            p(3, 15, 2, 2, crimson)
            p(2, 17, 2, 2, goldBright)
        }

        Hd2dWeaponStyle.POWER_LANCE -> {
            // MMPR Blue Power Lance: double-ended cobalt-silver trident polearm
            // Diagonal cobalt shaft
            for (i in 0..11) {
                val x = 4 + i
                val y = 15 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, cobalt)
                if (i % 3 == 0) p(x, y, 1, 1, cyan)
            }
            // Upper 3-prong trident head
            p(14, 2, 4, 4, outline)
            p(15, 2, 2, 3, steelBright)
            p(13, 3, 2, 1, cyan)
            p(16, 5, 2, 1, cyan)
            p(15, 4, 1, 1, goldBase)
            // Lower twin-prong trident tail
            p(2, 14, 4, 4, outline)
            p(2, 16, 2, 2, steelBright)
            p(3, 15, 2, 1, cobalt)
            p(4, 17, 2, 1, cyan)
        }

        Hd2dWeaponStyle.POWER_BOW -> {
            // MMPR Pink Power Bow: curved pink-white aero bow with glowing cyan-pink energy arrow
            // Bow limbs (curved arc)
            p(5, 3, 4, 2, outline); p(6, 3, 2, 2, pink)
            p(4, 5, 3, 3, outline); p(5, 5, 2, 3, pinkBright)
            p(4, 8, 3, 4, outline); p(5, 8, 2, 4, ivory) // grip
            p(5, 12, 3, 3, outline); p(6, 12, 2, 3, pinkBright)
            p(7, 15, 4, 2, outline); p(8, 15, 2, 2, pink)
            // Bowstring
            for (y in 4..15) p(9, y, 1, 1, steelMid.copy(alpha = 0.85f))
            // Nocked energy arrow pointing up-right
            p(6, 9, 10, 2, outline)
            p(7, 9, 8, 1, pinkBright)
            p(15, 8, 3, 3, outline)
            p(15, 9, 2, 1, Color.White)
            p(14, 8, 1, 3, pink)
        }

        Hd2dWeaponStyle.SABA_SABER -> {
            // MMPR White Saba: white-gold talking tiger-head saber with red eyes & curved silver blade
            diagBlade(startX = 8, startY = 11, steps = 9, dx = 1, dy = -1, core = steelBright, edge = Color.White, thickness = 2)
            // Ornate gold knuckle guard & crosspiece
            p(5, 10, 5, 4, outline)
            p(6, 11, 3, 2, goldBase)
            p(7, 10, 2, 1, goldBright)
            // White Tiger Head pommel with red eyes & black stripes
            p(2, 14, 5, 4, outline)
            p(3, 15, 3, 2, ivory)
            p(3, 15, 1, 1, crimson) // Tiger eye
            p(5, 15, 1, 1, goldBase)
            p(4, 16, 1, 1, obsidian) // stripe
        }

        Hd2dWeaponStyle.TEMPLE_NINJA_SWORD -> {
            // Ninjor's Temple Ninja Katana: crimson-gold temple wrap & blue-silver sacred blade
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = cyan, edge = steelBright, thickness = 2)
            // Circular gold tsuba (guard)
            p(5, 11, 4, 4, outline)
            p(6, 12, 2, 2, goldBright)
            // Crimson tsuka grip
            p(3, 14, 3, 4, outline)
            p(4, 15, 2, 2, crimson)
            p(3, 17, 1, 1, goldBase)
        }

        Hd2dWeaponStyle.TYRANNO_STAFF -> {
            // Dino Thunder Red Tyranno Staff: red-gold T-Rex skull spearhead + black-red polearm
            for (i in 0..10) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, if (i % 2 == 0) crimson else obsidian)
            }
            // Golden T-Rex crest jaw spearhead
            p(12, 2, 6, 6, outline)
            p(13, 3, 4, 4, crimson)
            p(14, 2, 3, 2, goldBase)
            p(15, 3, 2, 1, goldBright) // T-Rex eye crest
            p(13, 6, 3, 1, ivory) // teeth
        }

        Hd2dWeaponStyle.BRACHIO_STAFF -> {
            // Dino Thunder Black Brachio Staff: obsidian-gold staff crowned with glowing golden elemental orb
            for (i in 0..10) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, obsidian)
                if (i % 3 == 0) p(x, y, 1, 1, goldBase)
            }
            // Gold Brachio crescent prongs + elemental orb
            p(12, 2, 6, 6, outline)
            p(13, 3, 4, 4, goldBase)
            p(14, 4, 2, 2, goldBright) // Elemental jewel
            p(16, 2, 2, 2, ivory)
            p(12, 5, 2, 2, goldDark)
        }

        Hd2dWeaponStyle.PTERA_GRIPS -> {
            // Dino Thunder Yellow Ptera Grips: twin winged yellow-white sonic blade gauntlets
            // Left grip wing
            p(3, 6, 6, 8, outline)
            p(4, 7, 4, 6, yellow)
            p(5, 6, 3, 2, ivory)
            p(4, 10, 3, 2, obsidian)
            // Right grip wing (mirrored/staggered)
            p(11, 5, 6, 8, outline)
            p(12, 6, 4, 6, yellow)
            p(12, 5, 3, 2, ivory)
            p(13, 9, 3, 2, obsidian)
            // Sonic wing-edge highlights
            p(3, 8, 1, 4, steelBright)
            p(16, 7, 1, 4, steelBright)
        }

        Hd2dWeaponStyle.DRAGO_SWORD -> {
            // Dino Thunder White Drago Sword: white-black quill feather blade with crimson wing guard
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = ivory, edge = cyan, thickness = 2)
            // Feather quill barbs along blade
            p(10, 7, 2, 1, crimson)
            p(13, 4, 2, 1, crimson)
            // Black-crimson Drago wing hilt
            p(4, 11, 5, 4, outline)
            p(5, 12, 3, 2, obsidian)
            p(5, 11, 2, 1, crimson)
            p(3, 15, 3, 3, outline)
            p(4, 16, 1, 1, goldBase)
        }

        Hd2dWeaponStyle.DELTA_BLASTER -> {
            // S.P.D. Red Twin Delta Blasters: dual red-silver tactical sidearms (01 & 02)
            // Upper blaster
            p(3, 4, 11, 5, outline)
            p(4, 5, 8, 2, crimson)
            p(12, 5, 2, 2, cyan) // muzzle
            p(5, 7, 3, 2, obsidian) // grip
            p(6, 5, 2, 1, ivory) // badge stripe
            // Lower blaster offset
            p(6, 11, 11, 5, outline)
            p(7, 12, 8, 2, steelMid)
            p(15, 12, 2, 2, cyan) // muzzle
            p(8, 14, 3, 2, obsidian)
            p(9, 12, 3, 1, crimson)
        }

        Hd2dWeaponStyle.DELTA_BATON -> {
            // S.P.D. Blue Delta Barrier Baton: cobalt-silver extendable police baton with energy shield emitter
            diagBlade(startX = 7, startY = 12, steps = 9, dx = 1, dy = -1, core = cobalt, edge = cyan, thickness = 2)
            // Tonfa side handle & blue forcefield ring
            p(6, 13, 5, 3, outline)
            p(7, 14, 3, 1, steelBright)
            p(4, 14, 3, 4, outline)
            p(5, 15, 1, 2, obsidian)
            p(14, 3, 3, 3, cyan.copy(alpha = 0.8f)) // barrier emitter tip
        }

        Hd2dWeaponStyle.DELTA_SCANNER_BLASTER -> {
            // S.P.D. Green Delta Psychometric Baton: emerald-silver scanner baton with glowing optic lens
            diagBlade(startX = 7, startY = 12, steps = 9, dx = 1, dy = -1, core = emerald, edge = emeraldBright, thickness = 2)
            // Psychometric scanner pod
            p(5, 10, 5, 5, outline)
            p(6, 11, 3, 3, steelMid)
            p(7, 12, 2, 2, emeraldBright) // green optic lens
            p(4, 15, 3, 3, outline)
            p(5, 16, 1, 1, obsidian)
        }

        Hd2dWeaponStyle.SHADOW_SABER -> {
            // S.P.D. Shadow Ranger's Shadow Saber: sleek obsidian hilt with blazing cyan-white cyber katana blade
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = cyan, edge = Color.White, thickness = 2)
            // Angular "100" cyber handguard
            p(5, 10, 5, 5, outline)
            p(6, 11, 3, 3, obsidian)
            p(7, 11, 2, 1, cyan)
            p(3, 15, 3, 3, outline)
            p(4, 16, 1, 1, steelMid)
        }

        Hd2dWeaponStyle.HAWK_BLASTER -> {
            // Ninja Storm Red Hawk Blaster: crimson-gold winged hawk-beak blaster cannon
            p(3, 7, 14, 6, outline)
            p(4, 8, 9, 4, crimson)
            p(13, 8, 3, 3, goldBase) // hawk beak barrel
            p(15, 9, 2, 1, goldBright)
            p(6, 6, 5, 2, goldBase) // hawk crest fin
            p(5, 13, 3, 4, outline)
            p(6, 13, 2, 3, obsidian)
            p(8, 9, 2, 2, cyan) // power core
        }

        Hd2dWeaponStyle.SONIC_FIN, Hd2dWeaponStyle.NINJA_KATANA -> {
            // Ninja Storm Blue Sonic Fin: cobalt-cyan dolphin-fin hydro megaphone blaster
            p(3, 6, 13, 8, outline)
            p(4, 8, 7, 4, cobalt)
            // Curved dorsal dolphin fin on top
            p(6, 4, 5, 3, outline)
            p(7, 5, 3, 2, cyan)
            // Wide flared hydro megaphone muzzle
            p(11, 6, 5, 8, outline)
            p(12, 7, 3, 6, cyan)
            p(13, 8, 2, 4, steelBright)
            // Grip
            p(5, 14, 3, 3, outline)
            p(6, 14, 2, 2, obsidian)
        }

        Hd2dWeaponStyle.LION_HAMMER -> {
            // Ninja Storm Yellow Lion Hammer: massive yellow-gold lion-mane warhammer
            // Handle
            for (i in 0..8) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, obsidian)
            }
            // Giant Lion head hammer block
            p(9, 2, 9, 8, outline)
            p(10, 3, 7, 6, yellow)
            p(11, 3, 5, 2, goldBright) // lion mane
            p(12, 5, 3, 2, crimson) // lion crest emblem
            p(10, 7, 7, 2, goldDark)
        }

        Hd2dWeaponStyle.CRIMSON_BLASTER -> {
            // Crimson Thunder Ranger's Crimson Blaster: deep crimson horned rhinoceros-beetle assault blaster
            p(2, 7, 15, 6, outline)
            p(3, 8, 10, 4, crimsonDark)
            p(4, 8, 8, 2, crimson)
            // Beetle horn sight & twin muzzle
            p(11, 4, 4, 3, outline)
            p(12, 5, 2, 2, goldBase)
            p(13, 8, 4, 3, goldBase)
            p(16, 9, 1, 1, goldBright)
            p(5, 13, 3, 4, outline)
            p(6, 13, 2, 3, obsidian)
        }

        Hd2dWeaponStyle.THUNDER_STAFF -> {
            // Navy Thunder Ranger's Navy Antler: handheld curved navy-blue stag-beetle pincer weapon
            // Twin curved cobalt-navy pincer blades arching upward
            p(3, 3, 4, 9, outline)
            p(4, 4, 2, 7, Color(0xFF1A3A7A))
            p(5, 3, 2, 3, Color(0xFF2B5CD6))
            p(11, 3, 4, 9, outline)
            p(12, 4, 2, 7, Color(0xFF1A3A7A))
            p(11, 3, 2, 3, Color(0xFF2B5CD6))
            // Gold stag-beetle medallions & horizontal crossbar + bottom knuckle-guard handle
            p(4, 11, 10, 4, outline)
            p(5, 12, 2, 2, goldBase) // left medallion
            p(11, 12, 2, 2, goldBase) // right medallion
            p(7, 12, 4, 2, obsidian) // grip bar
            p(6, 15, 6, 3, outline)
            p(7, 16, 4, 1, goldBase) // curved knuckle guard
        }

        Hd2dWeaponStyle.SAMURAI_SABER -> {
            // Green Samurai Ranger's Samurai Saber: emerald-gold katana with guitar-shaped cyclone guard
            diagBlade(startX = 8, startY = 11, steps = 9, dx = 1, dy = -1, core = emeraldBright, edge = steelBright, thickness = 2)
            // Ornate emerald-gold guitar/cyclone handguard
            p(5, 10, 5, 5, outline)
            p(6, 11, 3, 3, emerald)
            p(7, 12, 2, 2, goldBright)
            p(3, 15, 3, 3, outline)
            p(4, 16, 1, 1, goldBase)
        }

        Hd2dWeaponStyle.MAGI_STAFF -> {
            // Mystic Force Red Magi Staff: phoenix-winged crimson-gold magic wand-blade
            for (i in 0..9) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, goldBase)
            }
            // Crimson phoenix crest & glowing rune crystal
            p(11, 2, 7, 7, outline)
            p(12, 3, 5, 4, crimson)
            p(13, 2, 3, 2, goldBright)
            p(14, 4, 2, 2, Color(0xFFFF7043))
            p(11, 5, 2, 3, goldBase)
        }

        Hd2dWeaponStyle.MERMAID_HYDRO_STAFF -> {
            // Mystic Force Blue Magi Water Staff: cobalt-gold mermaid wave-crest wand
            for (i in 0..9) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, goldBase)
            }
            p(11, 2, 7, 7, outline)
            p(12, 3, 5, 5, cobalt)
            p(13, 4, 3, 3, cyan)
            p(14, 3, 2, 2, steelBright)
            p(12, 6, 3, 2, goldBright)
        }

        Hd2dWeaponStyle.MAGI_AXE -> {
            // Mystic Force Green Magi Vine Axe: emerald-gold minotaur battle axe
            for (i in 0..9) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, goldDark)
            }
            // Broad twin-curve emerald axe blade
            p(10, 2, 8, 8, outline)
            p(11, 3, 6, 6, emerald)
            p(14, 2, 3, 6, steelBright) // razor edge
            p(11, 5, 3, 2, goldBright) // minotaur rune
        }

        Hd2dWeaponStyle.SOLARIS_LASER -> {
            // Solaris Knight's Solaris Laser Lamp: ornate gold-navy genie lamp laser blaster
            p(2, 8, 15, 6, outline)
            p(4, 9, 8, 4, goldBase)
            p(5, 9, 6, 2, goldBright)
            p(6, 7, 4, 2, Color(0xFF1B3A70)) // navy dome cap
            // Spout laser emitter
            p(12, 8, 5, 3, goldBright)
            p(16, 8, 2, 2, cyan)
            // Curved lamp handle
            p(2, 10, 2, 4, goldDark)
            p(6, 14, 4, 2, goldDark)
        }

        Hd2dWeaponStyle.SPIRAL_SABER -> {
            // In Space Red Spiral Saber: red-silver conical corkscrew drill saber
            // Tapered spiral drill blade
            for (i in 0..8) {
                val x = 8 + i
                val y = 11 - i
                p(x - 1, y, 3, 2, outline)
                p(x, y, 2, 1, if (i % 2 == 0) steelBright else crimson)
            }
            p(16, 2, 2, 2, Color.White) // drill tip
            // Silver-red handguard + grip
            p(5, 11, 5, 4, outline)
            p(6, 12, 3, 2, crimson)
            p(7, 11, 2, 1, goldBase)
            p(3, 15, 3, 3, outline)
            p(4, 16, 1, 1, steelMid)
        }

        Hd2dWeaponStyle.ASTRO_AXE -> {
            // In Space Blue Astro Axe: cobalt-silver orbital battle axe
            for (i in 0..9) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, steelMid)
            }
            p(10, 2, 8, 8, outline)
            p(11, 3, 5, 6, cobalt)
            p(15, 3, 2, 6, steelBright)
            p(12, 5, 2, 2, cyan)
        }

        Hd2dWeaponStyle.LUNAR_LANCE -> {
            // In Space Black Lunar Lance: black-silver double-ended crescent lance
            for (i in 0..11) {
                val x = 4 + i
                val y = 15 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, obsidian)
                if (i % 3 == 0) p(x, y, 1, 1, steelBright)
            }
            // Upper crescent lunar blade
            p(13, 2, 5, 5, outline)
            p(14, 2, 3, 4, steelBright)
            p(15, 3, 2, 2, cyan)
            // Lower crescent counter-blade
            p(2, 13, 5, 5, outline)
            p(3, 14, 3, 3, steelMid)
        }

        Hd2dWeaponStyle.SILVERIZER -> {
            // In Space Silver Super Silverizer: silver-gold convertible saber/blaster
            diagBlade(startX = 8, startY = 11, steps = 9, dx = 1, dy = -1, core = steelBright, edge = cyan, thickness = 2)
            // Silverizer blaster housing guard
            p(4, 10, 6, 5, outline)
            p(5, 11, 4, 3, steelMid)
            p(6, 11, 2, 2, goldBase)
            p(3, 15, 3, 3, outline)
            p(4, 16, 1, 1, obsidian)
        }

        Hd2dWeaponStyle.AQUITIAN_SABER -> {
            // White Aquitar Ranger Aquitian Saber: ivory-cyan curved hydro ninja katana
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = ivory, edge = cyan, thickness = 2)
            p(5, 11, 4, 4, outline)
            p(6, 12, 2, 2, goldBase)
            p(3, 15, 3, 3, outline)
            p(4, 16, 1, 1, ivory)
        }

        Hd2dWeaponStyle.AQUITIAN_APE_KATANA -> {
            // Red Aquitar Ranger Aquitian Saber: crimson-gold shogun katana
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelBright, edge = Color(0xFFFF8A65), thickness = 2)
            p(5, 11, 4, 4, outline)
            p(6, 12, 2, 2, crimson)
            p(3, 15, 3, 3, outline)
            p(4, 16, 1, 1, goldBase)
        }

        Hd2dWeaponStyle.AQUITIAN_LASER -> {
            // Blue Aquitar Ranger Aquitian Ninja Star: 4-point silver-gold shuriken with cyan ring
            p(8, 2, 4, 16, outline)
            p(2, 8, 16, 4, outline)
            p(9, 3, 2, 14, steelBright)
            p(3, 9, 14, 2, steelBright)
            p(7, 7, 6, 6, outline)
            p(8, 8, 4, 4, cyan)
            p(9, 9, 2, 2, obsidian)
        }

        Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET -> {
            // Yellow Aquitar Ranger Aquitian Ninja Star: 4-point silver-gold shuriken with gold ring
            p(8, 2, 4, 16, outline)
            p(2, 8, 16, 4, outline)
            p(9, 3, 2, 14, steelBright)
            p(3, 9, 14, 2, steelBright)
            p(7, 7, 6, 6, outline)
            p(8, 8, 4, 4, goldBright)
            p(9, 9, 2, 2, obsidian)
        }

        Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI -> {
            // Black Aquitar Ranger Aquitian Fist: obsidian-emerald wrist emitter & strike bracers
            p(3, 5, 6, 6, outline)
            p(4, 6, 4, 4, obsidian)
            p(5, 6, 2, 2, emeraldBright)
            p(8, 5, 2, 2, steelBright)
            p(10, 9, 6, 6, outline)
            p(11, 10, 4, 4, obsidian)
            p(12, 10, 2, 2, emeraldBright)
            p(15, 9, 2, 2, steelBright)
        }

        Hd2dWeaponStyle.WOLF_MORPHER_CLAW -> {
            // Jungle Fury Wolf Ranger's Wolf Morpher: wrist-mounted black/gold/violet morpher unit + wolf spirit emitter
            p(3, 6, 10, 8, outline)
            p(4, 7, 8, 6, obsidian)
            p(5, 8, 6, 4, purple)
            p(6, 8, 3, 3, goldBase) // Wolf Morpher dial
            p(7, 9, 1, 1, goldBright)
            // Twin wolf-head emitters & violet energy discharge arc (close-range & blaster mode)
            p(13, 7, 4, 6, outline)
            p(13, 8, 3, 4, purpleBright)
            p(15, 9, 2, 2, Color.White)
        }

        Hd2dWeaponStyle.GOLDEN_POWER_STAFF -> {
            // Zeo Gold's Golden Power Staff: black-gold Triforian staff crowned with 3-prong gold pyramid crest
            for (i in 0..9) {
                val x = 3 + i
                val y = 16 - i
                p(x - 1, y, 3, 1, outline)
                p(x, y, 1, 1, if (i % 2 == 0) goldBase else obsidian)
            }
            // Iconic Zeo Gold three-bar pyramid emblem crown
            p(10, 2, 8, 8, outline)
            p(11, 3, 6, 6, goldBase)
            p(12, 4, 4, 4, obsidian)
            p(13, 2, 2, 6, goldBright)
            p(11, 4, 6, 1, goldBright)
            p(12, 7, 4, 1, cyan)
        }

        Hd2dWeaponStyle.TURBO_LIGHTNING_SWORD -> {
            // Turbo Red's Turbo Lightning Sword: red-gold broadblade with twin chrome exhaust guard
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelBright, edge = goldBright, thickness = 2)
            // Exhaust crossguard
            p(4, 10, 6, 4, outline)
            p(5, 11, 4, 2, crimson)
            p(6, 11, 2, 2, goldBright)
            p(3, 14, 3, 4, outline)
            p(4, 15, 1, 2, obsidian)
        }

        Hd2dWeaponStyle.TURBO_HAND_BLASTERS -> {
            // Turbo Blue's Turbo Hand Blasters: dual cobalt-chrome hydraulic hand cannons
            p(3, 4, 11, 5, outline)
            p(4, 5, 7, 3, cobalt)
            p(11, 5, 2, 3, steelBright)
            p(6, 6, 3, 1, cyan)
            p(6, 11, 11, 5, outline)
            p(7, 12, 7, 3, cobalt)
            p(14, 12, 2, 3, steelBright)
            p(9, 13, 3, 1, cyan)
        }

        Hd2dWeaponStyle.TURBO_THUNDER_CANNON -> {
            // Turbo Green's Turbo Thunder Cannon: heavy emerald-gold artillery bazooka launcher
            p(2, 6, 16, 7, outline)
            p(3, 7, 11, 5, emerald)
            p(4, 7, 9, 2, emeraldBright)
            p(14, 6, 3, 7, goldBase) // flared thunder barrel
            p(16, 8, 1, 3, goldBright)
            p(6, 13, 3, 4, outline); p(7, 13, 1, 3, obsidian)
            p(11, 13, 3, 3, outline); p(12, 13, 1, 2, obsidian)
        }

        Hd2dWeaponStyle.TURBO_STAR_CHARGERS -> {
            // Turbo Yellow's Turbo Star Chargers: twin yellow-gold kinetic star-emblem knuckle gauntlets
            p(3, 5, 6, 6, outline)
            p(4, 6, 4, 4, yellow)
            p(5, 7, 2, 2, ivory) // star crest
            p(10, 9, 6, 6, outline)
            p(11, 10, 4, 4, yellow)
            p(12, 11, 2, 2, ivory) // star crest
            p(8, 6, 2, 2, goldBright)
            p(15, 10, 2, 2, goldBright)
        }

        Hd2dWeaponStyle.TURBO_WIND_FIRE -> {
            // Turbo Pink's Turbo Wind Fire: sleek pink-silver slipstream energy bow-blaster
            p(4, 3, 4, 3, outline); p(5, 4, 2, 2, pink)
            p(3, 6, 4, 8, outline); p(4, 7, 2, 6, steelBright)
            p(4, 14, 4, 3, outline); p(5, 14, 2, 2, pink)
            for (y in 5..14) p(8, y, 1, 1, pinkBright)
            p(6, 8, 11, 4, outline)
            p(7, 9, 8, 2, pinkBright)
            p(15, 9, 2, 2, Color.White)
        }

        Hd2dWeaponStyle.CENTURION_SYNERGIZER -> {
            // Blue Centurion's Senturion Synergizer: cobalt-red-silver police baton/blaster hybrid with siren light
            p(3, 6, 14, 6, outline)
            p(4, 7, 9, 4, cobalt)
            p(5, 7, 3, 2, crimson) // red siren
            p(8, 7, 3, 2, cyan) // blue siren
            p(13, 7, 3, 4, steelBright) // muzzle/baton emitter
            p(5, 12, 3, 5, outline)
            p(6, 12, 2, 4, obsidian)
        }

        Hd2dWeaponStyle.SWORD_OF_AURIC -> {
            // Auric the Conqueror's Sword of Auric (Majin Saber): silver broadblade, golden triangular forte, curved gold knuckle-guard
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelBright, edge = Color.White, thickness = 2)
            // Gold triangular forte collar at base of blade
            p(6, 10, 4, 3, goldBase)
            p(7, 10, 2, 2, goldBright)
            // Asymmetrical ornate curved golden knuckle-guard & hilt
            p(3, 10, 5, 5, outline)
            p(4, 11, 3, 3, goldBase)
            p(5, 11, 2, 2, crimson)
            p(2, 13, 3, 4, outline)
            p(3, 14, 1, 2, obsidian)
            p(4, 15, 2, 2, goldBright)
        }

        Hd2dWeaponStyle.HERMES_SHIELD -> {
            // Hermes Sacred Carapace Shield: Hexagonal emerald-gold tortoise aegis with central ruby Qi core
            p(3, 4, 14, 12, outline)
            p(4, 5, 12, 10, Color(0xFF0F5A38))
            p(5, 6, 10, 8, Color(0xFF1E824C))
            // Hexagonal gold border rim
            p(4, 5, 12, 1, Color(0xFFD4AF37))
            p(4, 14, 12, 1, Color(0xFFD4AF37))
            p(4, 6, 1, 8, Color(0xFFD4AF37))
            p(15, 6, 1, 8, Color(0xFFD4AF37))
            // Champagne gold cross-ribs
            p(7, 5, 1, 10, Color(0xFFF3E5AB))
            p(12, 5, 1, 10, Color(0xFFF3E5AB))
            p(4, 9, 12, 2, Color(0xFFF3E5AB))
            // Central Qi ruby core
            p(8, 8, 4, 4, Color(0xFFDC143C))
            p(9, 9, 2, 2, Color.White)
            // Grip bracket on back/edge
            p(2, 8, 2, 4, steelBright)
        }

        Hd2dWeaponStyle.STAR_SWORD_DAIREN_ROD -> {
            // Dairanger Red Star Sword & Dairen Rod: crimson-gold dragon blade with golden guard & crimson tassel
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelBright, edge = Color.White, thickness = 2)
            p(5, 11, 4, 4, outline)
            p(6, 12, 2, 2, goldBright)
            p(3, 14, 3, 4, outline)
            p(4, 15, 2, 2, crimson)
            p(2, 16, 2, 3, crimson)
        }

        Hd2dWeaponStyle.STAR_SLINGER -> {
            // In Space Yellow's Star Slinger: yellow-silver Astro twin-fork slingshot blaster with cyan star core
            p(3, 7, 13, 6, outline)
            p(4, 8, 8, 4, yellow)
            p(5, 9, 4, 2, ivory)
            p(11, 5, 5, 3, outline); p(12, 6, 3, 2, steelBright)
            p(11, 12, 5, 3, outline); p(12, 12, 3, 2, steelBright)
            p(14, 9, 3, 2, cyan)
            p(5, 13, 3, 4, outline)
            p(6, 13, 2, 3, obsidian)
        }

        Hd2dWeaponStyle.SATELLITE_STUNNER -> {
            // In Space Pink's Satellite Stunner: pink-silver parabolic satellite dish blaster with cyan stun array
            p(3, 7, 10, 6, outline)
            p(4, 8, 8, 4, pink)
            p(6, 9, 4, 2, pinkBright)
            // Satellite dish emitter ring
            p(11, 4, 5, 12, outline)
            p(12, 5, 3, 10, steelBright)
            p(13, 7, 2, 6, pinkBright)
            p(15, 9, 3, 2, cyan)
            p(5, 13, 3, 4, outline)
            p(6, 13, 2, 3, obsidian)
        }

        Hd2dWeaponStyle.QUASAR_SABER -> {
            // Lost Galaxy Green's Quasar Saber: silver broadblade with feathered golden crossguard & emerald pommel jewel
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelMid, edge = steelBright, thickness = 2)
            p(16, 2, 2, 2, Color.White)
            // Feathered gold winged Quasar guard
            p(3, 9, 4, 3, outline); p(4, 10, 2, 1, goldBright)
            p(9, 13, 4, 3, outline); p(10, 14, 2, 1, goldBright)
            p(5, 11, 5, 4, outline)
            p(6, 12, 3, 2, goldBase)
            p(7, 12, 1, 1, emeraldBright)
            // Ivory-gold grip + condor emerald pommel
            p(3, 15, 3, 3, outline)
            p(4, 15, 2, 2, ivory)
            p(2, 17, 2, 2, emeraldBright)
        }

        Hd2dWeaponStyle.PHOENIX_QUASAR_SABER -> {
            // Lost Galaxy Phoenix's Phoenix Quasar Saber: solar blade with azure-crimson phoenix wings & flame pommel
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelMid, edge = goldBright, thickness = 2)
            p(16, 2, 2, 2, Color.White)
            // Feathered phoenix winged crossguard with crimson edge & solar glint
            p(3, 9, 4, 3, outline); p(4, 10, 2, 1, crimson)
            p(9, 13, 4, 3, outline); p(10, 14, 2, 1, crimson)
            p(5, 11, 5, 4, outline)
            p(6, 12, 3, 2, goldBase)
            p(7, 12, 1, 1, cyan)
            // Cobalt grip + crimson phoenix flame pommel
            p(3, 15, 3, 3, outline)
            p(4, 15, 2, 2, cobalt)
            p(2, 17, 2, 2, crimson)
        }

        Hd2dWeaponStyle.DRIVE_DEFENDER -> {
            // Operation Overdrive Drive Defender: royal blue and white hydro-blaster body with silver barrel and gold/red energy gauge
            p(3, 11, 10, 5, outline)
            p(4, 12, 8, 3, cobalt)
            p(9, 6, 7, 7, outline)
            p(10, 7, 5, 5, steelMid)
            p(11, 4, 5, 4, outline)
            p(12, 5, 3, 2, goldBright)
            p(15, 8, 2, 2, cyan)
            p(3, 13, 3, 4, outline)
            p(4, 14, 2, 2, ivory)
        }

        Hd2dWeaponStyle.TITANIUM_LASER -> {
            // Titanium Ranger's Titanium Laser (Battle Axe Mode): metallic silver-white handle, charcoal gunmetal receiver, golden axe blade edge & cyan solar emitter
            p(3, 12, 10, 4, outline)
            p(4, 13, 8, 2, ivory)
            p(9, 7, 7, 7, outline)
            p(10, 8, 5, 5, steelMid)
            p(11, 5, 5, 4, outline)
            p(12, 6, 3, 2, goldBright)
            p(15, 9, 2, 2, cyan)
            p(3, 14, 3, 3, outline)
            p(4, 15, 2, 2, goldBase)
        }

        Hd2dWeaponStyle.CHRONO_SABERS -> {
            // Time Force Pink's Dual Chrono Sabers: longer clock-hand blade + shorter dagger + silver/pink triangle guards
            diagBlade(startX = 7, startY = 12, steps = 10, dx = 1, dy = -1, core = steelMid, edge = steelBright, thickness = 2)
            diagBlade(startX = 3, startY = 14, steps = 6, dx = 1, dy = -1, core = pink, edge = pinkBright, thickness = 1)
            p(5, 11, 4, 4, outline)
            p(6, 12, 2, 2, pinkBright)
            p(3, 14, 3, 3, outline)
            p(4, 15, 1, 2, ivory)
        }

        Hd2dWeaponStyle.V5_VECTOR_WEAPON -> {
            // Time Force Pink's V5 Vector Weapon: pink heavy shoulder/two-handed cannon with black muzzle cowling & chrome rail
            p(2, 6, 15, 7, outline)
            p(3, 7, 11, 5, pink)
            p(4, 7, 9, 2, pinkBright)
            p(7, 8, 5, 2, ivory)
            p(13, 7, 3, 5, obsidian)
            p(15, 8, 2, 3, Color.White)
            p(5, 13, 3, 4, outline); p(6, 13, 1, 3, obsidian)
            p(10, 13, 3, 3, outline); p(11, 13, 1, 2, obsidian)
        }

        Hd2dWeaponStyle.PHANTOM_NAVIGATOR -> {
            // Phantom Ranger's Turbo Navigator Blaster: sleek matte obsidian & silver wrist-mounted scanner cannon with crimson Power Ruby core
            p(2, 6, 14, 7, outline)
            p(3, 7, 10, 5, obsidian)
            p(4, 7, 8, 2, steelMid)
            p(12, 7, 3, 5, steelDark)
            p(14, 8, 2, 3, cyan)
            p(7, 8, 2, 2, crimson)
            p(4, 13, 4, 4, outline); p(5, 13, 2, 3, obsidian)
        }

        Hd2dWeaponStyle.MAGNA_BLASTER -> {
            // Magna Defender's transforming Magna Blaster: obsidian-gold heavy bull-horned blaster with emerald energy core & fold-out saber bay
            p(2, 6, 15, 7, outline)
            p(3, 7, 11, 5, obsidian)
            p(4, 7, 9, 2, goldBase)
            p(12, 7, 4, 5, goldBright)
            p(15, 8, 2, 3, emeraldBright)
            p(7, 8, 2, 2, crimson)
            p(4, 13, 4, 4, outline); p(5, 13, 2, 3, obsidian)
        }
    }

    // Animated crisp pixel glint
    if (pulse > 0.65f) {
        p(14, 3, 1, 1, Color.White.copy(alpha = 0.9f))
    }
}
