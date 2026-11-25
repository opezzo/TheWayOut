package com.example.ui.hd2d

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.RangerDef
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Full HD-2D Helmet Diorama artwork used on Ranger Roster Cards, Active Squad Cards,
 * Event Reward Dossiers, and Ranger Detail banners.
 * Combines a crisp 24x24 pixel-art Ranger helmet with volumetric HD-2D bloom,
 * subtle floor grid bounce light, floating Morphin motes, and an animated visor glint.
 */
@Composable
fun Hd2dRangerHelmetArtwork(
    rangerId: String,
    rangerName: String,
    fallbackDef: RangerDef? = null,
    locked: Boolean = false,
    animated: Boolean = true,
    compact: Boolean = false,
    suitFormId: String? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val spec = remember(rangerId, fallbackDef, suitFormId) {
        Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
    }
    val approvedSpec = remember(rangerId, suitFormId) {
        ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitFormId)
    }

    val shimmerPhase: Float
    val hoverWave: Float
    if (animated && !locked) {
        val transition = rememberInfiniteTransition(label = "hd2dHelmet_$rangerId")
        val s by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "visorGlint",
        )
        val h by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "helmetBob",
        )
        shimmerPhase = s
        hoverWave = h
    } else {
        shimmerPhase = 0.25f
        hoverWave = 0.5f
    }

    val effectivePalette = remember(spec, locked) {
        if (!locked) {
            spec.palette
        } else {
            spec.palette.copy(
                highlight = lerp(spec.palette.highlight, Color(0xFF6B7482), 0.72f),
                base = lerp(spec.palette.base, Color(0xFF424854), 0.75f),
                midShadow = lerp(spec.palette.midShadow, Color(0xFF282D36), 0.75f),
                deepShadow = Color(0xFF161920),
                trim = lerp(spec.palette.trim, Color(0xFF848D9B), 0.75f),
                trimHighlight = Color(0xFF9EA7B5),
                bloomAccent = Color(0xFF545E6E),
            )
        }
    }

    Box(
        modifier = modifier.semantics {
            contentDescription = if (locked) "$rangerName locked HD-2D helmet" else "$rangerName HD-2D helmet"
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. HD-2D Atmospheric Diorama Backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0E18),
                        lerp(ObsidianVoid, effectivePalette.bloomAccent, if (locked) 0.10f else 0.22f),
                        Color(0xFF080B12),
                    ),
                ),
            )

            // 2. Volumetric Radial Bloom Halo behind the pixel helmet
            val haloCenter = Offset(w * 0.5f, h * (if (compact) 0.50f else 0.45f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        effectivePalette.bloomAccent.copy(alpha = if (locked) 0.22f else 0.52f),
                        effectivePalette.trim.copy(alpha = if (locked) 0.06f else 0.16f),
                        Color.Transparent,
                    ),
                    center = haloCenter,
                    radius = min(w, h) * 0.58f,
                ),
                radius = min(w, h) * 0.58f,
                center = haloCenter,
            )

            // 3. Subtle 2.5D Morphin Grid Floor Lines (card diorama depth)
            if (!compact) {
                val floorY = h * 0.74f
                drawLine(
                    color = effectivePalette.bloomAccent.copy(alpha = 0.30f),
                    start = Offset(0f, floorY),
                    end = Offset(w, floorY),
                    strokeWidth = 1.5f,
                )
                for (i in 0..4) {
                    val x = w * (i / 4f)
                    drawLine(
                        color = MorphinGold.copy(alpha = 0.14f),
                        start = Offset(w * 0.5f + (x - w * 0.5f) * 0.42f, floorY),
                        end = Offset(x, h),
                        strokeWidth = 1.1f,
                    )
                }
                // Soft elliptical shadow on the diorama floor
                drawOval(
                    color = Color.Black.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.24f, h * 0.76f),
                    size = Size(w * 0.52f, h * 0.09f),
                )
            }

            // 4. Exact Locked Approved Helmet Crop (e.g. MMPR Jason Option B) or 64x64 Option B Fallback
            val gridScale = if (compact) 0.90f else 0.72f
            val sidePx = min(w, h) * gridScale
            val cell = (sidePx / 24f).coerceAtLeast(1f)
            val bobOffsetPx = if (animated && !locked && !compact) sin(hoverWave * PI).toFloat() * (cell * 0.55f) else 0f
            val approvedBitmap = approvedSpec?.let { ApprovedRangerBitmapStore.loadDrawable(it.spriteDrawableRes) }
            if (approvedSpec != null && approvedBitmap != null) {
                drawApprovedPixelAsset(
                    bitmap = approvedBitmap,
                    centerX = w * 0.50f,
                    centerY = h * (if (compact) 0.51f else 0.44f) - bobOffsetPx,
                    drawWidthPx = sidePx * 1.06f,
                    drawHeightPx = sidePx * 1.06f,
                    srcOffset = approvedSpec.helmetSrcOffset,
                    srcSize = approvedSpec.helmetSrcSize,
                    alpha = if (locked) 0.62f else 1f,
                    colorFilter = if (locked) ApprovedRangerBitmapStore.lockedDesaturationFilter else null,
                )
            } else {
                val glintBucket = if (animated && !locked) ((shimmerPhase * 4f).toInt().coerceIn(0, 3)) else 1
                val helmetKey = "optB_h64:${spec.rangerId}:${spec.suitFormId ?: "std"}:${if (locked) 1 else 0}:$glintBucket"
                val helmetBitmap = OptionBSpriteBitmapCache.getOrRender(helmetKey) {
                    OptionBRangerChibiRenderer.renderHelmetPortraitCanvas(
                        spec = spec,
                        locked = locked,
                        glintPhase = glintBucket / 4f,
                    )
                }
                drawOptionBPixelBitmap(
                    bitmap = helmetBitmap,
                    center = Offset(
                        x = w * 0.50f,
                        y = h * (if (compact) 0.51f else 0.44f) - bobOffsetPx,
                    ),
                    drawWidthPx = sidePx,
                    drawHeightPx = sidePx,
                )
            }

            // 5. Floating HD-2D Pixel Motes (ambient Morphin energy dust)
            if (!compact && !locked) {
                val moteSize = (cell * 0.75f).coerceIn(2f, 5f)
                val motes = listOf(
                    Triple(0.16f, 0.28f, 0.0f),
                    Triple(0.84f, 0.24f, 0.35f),
                    Triple(0.20f, 0.66f, 0.70f),
                    Triple(0.82f, 0.60f, 0.50f),
                )
                motes.forEach { (fx, fy, offset) ->
                    val phase = (shimmerPhase + offset) % 1f
                    val lift = phase * h * 0.12f
                    val alpha = sin(phase * PI).toFloat().coerceIn(0f, 1f) * 0.75f
                    drawRect(
                        color = if (offset > 0.4f) MorphinGold.copy(alpha = alpha) else effectivePalette.highlight.copy(alpha = alpha),
                        topLeft = Offset(w * fx, h * fy - lift),
                        size = Size(moteSize, moteSize),
                    )
                }
            }
        }

        if (locked) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "$rangerName locked",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(if (compact) 18.dp else 28.dp),
            )
        }
    }
}

/**
 * Draws the sculpted 24x24 pixel-art Ranger Helmet on [DrawScope] with 4-tone dome shading,
 * season-specific crest/horns/ears, custom glossy visor, silver mouthplate, and animated glint.
 */
fun DrawScope.drawHd2dHelmetPixels(
    origin: Offset,
    cell: Float,
    style: Hd2dHelmetStyle,
    palette: Hd2dColorPalette,
    glintProgress: Float = 0.3f,
    suitFormId: String? = null,
) {
    fun px(x: Int, y: Int, color: Color) {
        if (x in 0..23 && y in 0..23) {
            drawRect(
                color = color,
                topLeft = Offset(origin.x + x * cell, origin.y + y * cell),
                size = Size(cell + 0.4f, cell + 0.4f),
            )
        }
    }

    fun run(xStart: Int, xEnd: Int, y: Int, color: Color) {
        if (y !in 0..23) return
        val s = xStart.coerceIn(0, 23)
        val e = xEnd.coerceIn(0, 23)
        if (s > e) return
        drawRect(
            color = color,
            topLeft = Offset(origin.x + s * cell, origin.y + y * cell),
            size = Size((e - s + 1) * cell + 0.4f, cell + 0.4f),
        )
    }

    fun mirrorPx(x: Int, y: Int, color: Color) {
        px(x, y, color)
        px(23 - x, y, color)
    }

    // --- 1. Outer Dark Silhouette & Sculpted Helmet Dome (rows 3..21) ---
    val domeWidths = mapOf(
        3 to (8 to 15),
        4 to (6 to 17),
        5 to (5 to 18),
        6 to (4 to 19),
        7 to (3 to 20),
        8 to (3 to 20),
        9 to (3 to 20),
        10 to (2 to 21),
        11 to (2 to 21),
        12 to (2 to 21),
        13 to (3 to 20),
        14 to (3 to 20),
        15 to (4 to 19),
        16 to (4 to 19),
        17 to (5 to 18),
        18 to (6 to 17),
        19 to (7 to 16),
        20 to (8 to 15),
        21 to (9 to 14),
    )

    // Draw dark 1px outline around dome
    domeWidths.forEach { (y, span) ->
        val (l, r) = span
        run(l - 1, r + 1, y, palette.outline)
    }
    run(8, 15, 2, palette.outline)
    run(9, 14, 22, palette.outline)

    // Fill 3-tone curved pixel shading across dome
    domeWidths.forEach { (y, span) ->
        val (l, r) = span
        for (x in l..r) {
            val shade = when {
                y <= 5 && x in (l + 1)..(l + 5) -> palette.highlight
                y in 6..8 && x in (l + 1)..(l + 3) -> palette.highlight
                x >= r - 2 || y >= 19 -> palette.deepShadow
                x >= r - 4 || y >= 17 -> if ((x + y) % 2 == 0) palette.midShadow else palette.base
                else -> palette.base
            }
            px(x, y, shade)
        }
    }

    // Ear pods (subtle side armor tabs on rows 11..14)
    mirrorPx(1, 11, palette.outline)
    mirrorPx(1, 12, palette.outline)
    mirrorPx(1, 13, palette.outline)
    mirrorPx(2, 11, palette.trim)
    mirrorPx(2, 12, palette.mouthSilver)
    mirrorPx(2, 13, palette.mouthShadow)

    // --- 2. Style-Specific Horns / Ears / Crown Crests ---
    when (style) {
        Hd2dHelmetStyle.TYRANNO_CROWN -> {
            // Iconic T-Rex snout brow ridge + white side fangs
            run(8, 15, 4, palette.highlight)
            run(7, 16, 5, palette.highlight)
            mirrorPx(5, 8, palette.trim)
            mirrorPx(6, 7, palette.trimHighlight)
            // Classic Tyrannosaurus gold/silver forehead ridge
            run(10, 13, 6, palette.trimHighlight)
            run(11, 12, 5, palette.trim)
            // White jaw/teeth trim flanking visor
            mirrorPx(4, 13, Color.White)
            mirrorPx(5, 14, Color.White)
        }
        Hd2dHelmetStyle.DRAGON_CREST -> {
            // Iconic Green Ranger gold/silver winged forehead crest + emerald crystal gem
            run(9, 14, 3, MorphinGold)
            run(7, 16, 4, palette.mouthSilver)
            run(8, 15, 5, palette.mouthSilver)
            run(10, 13, 6, MorphinGold)
            px(11, 5, Color(0xFF00E676))
            px(12, 5, Color(0xFF69F0AE))
            // Gold brow wings
            mirrorPx(6, 6, MorphinGold)
            mirrorPx(5, 7, MorphinGold)
        }
        Hd2dHelmetStyle.DINO_TYRANNO -> {
            // Sharp angular Dino Thunder center crest fin + white jaw teeth
            run(11, 12, 1, palette.outline)
            run(10, 13, 2, palette.trim)
            run(10, 13, 3, palette.highlight)
            run(11, 12, 4, Color.White)
            run(11, 12, 5, Color.White)
            mirrorPx(5, 13, Color.White)
            mirrorPx(6, 14, Color.White)
            mirrorPx(7, 14, Color.White)
        }
        Hd2dHelmetStyle.DINO_BRACHIO -> {
            // Sweeping Gold Brachio Crest + Gold Brow Armor
            run(9, 14, 2, palette.outline)
            run(9, 14, 3, MorphinGold)
            run(8, 15, 4, palette.trimHighlight)
            run(7, 16, 5, MorphinGold)
            run(10, 13, 6, MorphinGold)
            mirrorPx(5, 8, MorphinGold)
            mirrorPx(4, 9, MorphinGold)
            mirrorPx(4, 13, MorphinGold)
            mirrorPx(5, 14, MorphinGold)
        }
        Hd2dHelmetStyle.SPD_PATROL -> {
            // S.P.D. forehead patrol beacon lightbar + sleek silver cheek vents
            run(9, 14, 4, palette.mouthSilver)
            run(10, 13, 5, CyberCyan)
            px(11, 5, Color.White)
            mirrorPx(6, 5, palette.mouthSilver)
            mirrorPx(5, 6, palette.mouthSilver)
            mirrorPx(4, 14, palette.mouthSilver)
            mirrorPx(5, 15, palette.mouthSilver)
        }
        Hd2dHelmetStyle.SPD_SHADOW -> {
            // Iconic Tall Pointed Canine Ears + Cyan Forehead Badge
            for (earY in 0..5) {
                val earX = 4 + (5 - earY) / 2
                mirrorPx(earX - 1, earY, palette.outline)
                mirrorPx(earX, earY, palette.base)
                mirrorPx(earX + 1, earY, palette.highlight)
                mirrorPx(earX + 2, earY, palette.outline)
            }
            run(10, 13, 5, CyberCyan)
            run(11, 12, 6, Color.White)
            mirrorPx(4, 12, CyberCyan)
            mirrorPx(5, 13, CyberCyan)
        }
        Hd2dHelmetStyle.NINJA_HAWK -> {
            // Sleek Wind Ninja Gold Hawk Emblem on forehead + black ninja cowl side bands
            run(10, 13, 3, MorphinGold)
            run(8, 15, 4, MorphinGold)
            run(9, 14, 5, palette.trimHighlight)
            run(11, 12, 6, MorphinGold)
            mirrorPx(4, 7, palette.outline)
            mirrorPx(4, 8, palette.outline)
        }
        Hd2dHelmetStyle.NINJA_BEETLE -> {
            // Dramatic Twin Stag-Beetle Horns rising above helmet
            for (hY in 0..4) {
                mirrorPx(6 + hY / 2, hY, palette.outline)
                mirrorPx(7 + hY / 2, hY, MorphinGold)
                mirrorPx(8 + hY / 2, hY, palette.trimHighlight)
            }
            run(9, 14, 5, MorphinGold)
            run(10, 13, 6, palette.trimHighlight)
        }
        Hd2dHelmetStyle.MYSTIC_PHOENIX -> {
            // Flowing Phoenix Wing Brow + Golden Mystic Crest
            run(11, 12, 2, MorphinGold)
            run(10, 13, 3, MorphinGold)
            run(8, 15, 4, palette.trimHighlight)
            mirrorPx(6, 5, MorphinGold)
            mirrorPx(5, 6, MorphinGold)
            mirrorPx(4, 7, MorphinGold)
            mirrorPx(6, 13, MorphinGold)
        }
        Hd2dHelmetStyle.SOLARIS_SUN -> {
            // Sunburst Crown Rays + Royal Navy Face Guard
            run(11, 12, 1, palette.outline)
            run(11, 12, 2, Color(0xFFFFF59D))
            mirrorPx(7, 2, MorphinGold)
            mirrorPx(8, 3, Color(0xFFFFF59D))
            run(9, 14, 4, Color(0xFFFFF59D))
            run(7, 16, 5, palette.trim)
            run(8, 15, 6, palette.trim)
        }
        Hd2dHelmetStyle.ASTRO_SPACE -> {
            // Classic In Space Forehead Square Crest + Crisp White Visor Rim
            run(10, 13, 4, Color.White)
            run(10, 13, 5, Color.White)
            run(11, 12, 4, MorphinGold)
            run(11, 12, 5, CyberCyan)
            // Crisp white brow band above visor
            run(5, 18, 7, Color.White)
        }
        Hd2dHelmetStyle.NINJOR_TEMPLE -> {
            // Iconic Ninjor Temple of Power Golden Crest + Crimson Shinobi Headband + Cheek Guards
            run(11, 12, 1, palette.outline)
            run(10, 13, 2, MorphinGold)
            run(9, 14, 3, Color(0xFFFFF59D))
            run(8, 15, 4, MorphinGold)
            run(6, 17, 6, palette.trim)
            run(7, 16, 7, MorphinGold)
            px(11, 4, CyberCyan)
            px(12, 4, Color.White)
            mirrorPx(4, 13, MorphinGold)
            mirrorPx(5, 14, palette.trim)
        }
        Hd2dHelmetStyle.TRICERA_HORNS -> {
            // Iconic Blue Triceratops twin silver-white forehead horns + flared frill brow
            mirrorPx(7, 2, palette.outline)
            mirrorPx(8, 2, Color.White)
            mirrorPx(8, 3, Color.White)
            mirrorPx(9, 4, palette.mouthSilver)
            mirrorPx(9, 5, Color.White)
            run(10, 13, 6, palette.mouthSilver)
            mirrorPx(4, 7, palette.highlight)
            mirrorPx(5, 13, Color.White)
        }
        Hd2dHelmetStyle.PTERA_CREST -> {
            // Sleek Pterodactyl swept-back aerodynamic golden-white crest
            run(11, 12, 1, palette.outline)
            run(10, 13, 2, Color.White)
            run(9, 14, 3, palette.highlight)
            run(10, 13, 4, Color.White)
            mirrorPx(6, 6, Color.White)
            mirrorPx(5, 7, palette.mouthSilver)
            mirrorPx(5, 13, Color.White)
        }
        Hd2dHelmetStyle.SPD_ENFORCER -> {
            // S.P.D. Blue Patrol dual-bar visor light + armored forehead number crest
            run(8, 15, 4, Color.White)
            run(9, 14, 5, CyberCyan)
            px(11, 5, Color.White)
            px(12, 5, Color.White)
            mirrorPx(5, 6, palette.mouthSilver)
            mirrorPx(4, 14, Color.White)
            mirrorPx(5, 15, CyberCyan)
        }
        Hd2dHelmetStyle.NINJA_LION -> {
            // Earth Yellow Ninja Storm sculpted Lion Mane brow + dark tactical head-band
            run(8, 15, 3, MorphinGold)
            run(6, 17, 4, Color(0xFFFFF59D))
            mirrorPx(5, 5, MorphinGold)
            mirrorPx(4, 6, palette.outline)
            run(9, 14, 6, palette.outline)
            px(11, 5, palette.outline)
            px(12, 5, palette.outline)
        }
        Hd2dHelmetStyle.MYSTIC_MINOTAUR -> {
            // Mystic Green sweeping golden Minotaur horns + emerald forest rune
            mirrorPx(5, 2, palette.outline)
            mirrorPx(6, 2, MorphinGold)
            mirrorPx(6, 3, Color(0xFFFFF59D))
            mirrorPx(7, 4, MorphinGold)
            run(9, 14, 5, MorphinGold)
            px(11, 5, Color(0xFF69F0AE))
            px(12, 5, Color(0xFF69F0AE))
            mirrorPx(5, 13, MorphinGold)
        }
        Hd2dHelmetStyle.ASTRO_RED_VISOR -> {
            // Iconic Red Space Ranger rectangular forehead emitter + dual-silver star crest
            run(10, 13, 3, Color.White)
            run(9, 14, 4, Color.White)
            run(10, 13, 4, MorphinGold)
            run(11, 12, 5, Color(0xFFFF8A65))
            run(5, 18, 7, Color.White)
        }
        Hd2dHelmetStyle.WHITE_TIGER -> {
            // Iconic MMPR White Tiger golden tiger-crown + black stripes + crimson forehead gem
            run(9, 14, 2, palette.outline)
            run(9, 14, 3, MorphinGold)
            run(7, 16, 4, Color(0xFFFFF59D))
            run(6, 17, 5, MorphinGold)
            px(11, 4, Color(0xFFE53935))
            px(12, 4, Color(0xFFFF5252))
            // Distinct black tiger stripes flanking crown & cheeks
            mirrorPx(5, 6, palette.outline)
            mirrorPx(6, 7, palette.outline)
            mirrorPx(4, 14, palette.outline)
            mirrorPx(5, 15, MorphinGold)
        }
        Hd2dHelmetStyle.DINO_DRAGO -> {
            // Dino Thunder White Ranger jagged black-edged Drago crest + crimson brow trim
            run(11, 12, 1, palette.outline)
            run(10, 13, 2, Color(0xFF1A1E28))
            run(9, 14, 3, Color.White)
            run(10, 13, 4, Color(0xFFE53935))
            mirrorPx(6, 5, Color(0xFF1A1E28))
            mirrorPx(5, 6, Color(0xFF1A1E28))
            mirrorPx(4, 7, Color(0xFF1A1E28))
            mirrorPx(5, 13, Color(0xFF1A1E28))
            mirrorPx(6, 14, Color(0xFF1A1E28))
        }
        Hd2dHelmetStyle.SPD_RECON -> {
            // S.P.D. Green Ranger emerald patrol beacon + dual chrome cheek vents
            run(9, 14, 4, palette.mouthSilver)
            run(10, 13, 5, Color(0xFF69F0AE))
            px(11, 5, Color.White)
            mirrorPx(5, 6, Color.White)
            mirrorPx(4, 14, palette.mouthSilver)
            mirrorPx(5, 15, Color(0xFF69F0AE))
        }
        Hd2dHelmetStyle.NINJA_SAMURAI -> {
            // Green Samurai iconic sweeping golden kabuto crescent horns + jade jewel
            mirrorPx(6, 1, palette.outline)
            mirrorPx(7, 1, MorphinGold)
            mirrorPx(7, 2, Color(0xFFFFF59D))
            mirrorPx(8, 3, MorphinGold)
            run(9, 14, 4, MorphinGold)
            run(8, 15, 5, Color(0xFFFFF59D))
            px(11, 4, Color(0xFF00E676))
            px(12, 4, Color(0xFF69F0AE))
            mirrorPx(4, 7, MorphinGold)
            mirrorPx(4, 13, MorphinGold)
        }
        Hd2dHelmetStyle.MYSTIC_MERMAID -> {
            // Mystic Mermaid sculpted golden mermaid wave-fin crest + cyan gem
            run(11, 12, 2, MorphinGold)
            run(9, 14, 3, Color(0xFFFFF59D))
            run(7, 16, 4, MorphinGold)
            mirrorPx(5, 5, CyberCyan)
            mirrorPx(5, 6, MorphinGold)
            px(11, 4, CyberCyan)
            px(12, 4, Color.White)
            mirrorPx(6, 13, MorphinGold)
        }
        Hd2dHelmetStyle.ASTRO_LUNAR -> {
            // In Space Black sleek lunar square emitter + bright white visor halo
            run(10, 13, 4, Color.White)
            run(10, 13, 5, Color.White)
            run(11, 12, 4, Color(0xFF80D8FF))
            run(11, 12, 5, MorphinGold)
            run(5, 18, 7, Color.White)
        }
        Hd2dHelmetStyle.ASTRO_SILVER -> {
            // In Space Silver metallic solar emitter + golden side aero-fins
            run(9, 14, 3, MorphinGold)
            run(10, 13, 4, Color.White)
            run(11, 12, 4, CyberCyan)
            run(11, 12, 5, MorphinGold)
            run(5, 18, 7, MorphinGold)
            mirrorPx(3, 9, MorphinGold)
            mirrorPx(3, 10, Color(0xFFFFF59D))
        }
        Hd2dHelmetStyle.ALIEN_WHITE_CRANE -> {
            // Aquitian White Crane shinobi cowl + crisp golden-red crane forehead crest
            run(6, 17, 5, palette.outline)
            run(7, 16, 6, MorphinGold)
            run(10, 13, 3, MorphinGold)
            run(9, 14, 4, Color(0xFFFFF59D))
            px(11, 4, Color(0xFFE53935))
            px(12, 4, Color(0xFFE53935))
            mirrorPx(4, 12, palette.outline)
        }
        Hd2dHelmetStyle.ALIEN_RED_APE -> {
            // Aquitian Red Ape shinobi cowl + white brow wrap + gold ape crest
            run(6, 17, 6, Color.White)
            run(10, 13, 3, MorphinGold)
            run(9, 14, 4, MorphinGold)
            run(10, 13, 5, Color(0xFFFFF59D))
            mirrorPx(4, 12, Color.White)
        }
        Hd2dHelmetStyle.ALIEN_BLUE_WOLF -> {
            // Aquitian Blue Wolf shinobi cowl + sleek silver wolf fang crest
            run(6, 17, 6, Color.White)
            mirrorPx(9, 3, Color.White)
            run(10, 13, 4, CyberCyan)
            run(10, 13, 5, Color.White)
            mirrorPx(4, 12, Color.White)
        }
        Hd2dHelmetStyle.ALIEN_YELLOW_BEAR -> {
            // Aquitian Yellow Bear shinobi cowl + bold golden-white bear emblem
            run(6, 17, 6, Color.White)
            run(9, 14, 3, Color.White)
            run(8, 15, 4, MorphinGold)
            run(10, 13, 5, Color.White)
            mirrorPx(4, 12, Color.White)
        }
        Hd2dHelmetStyle.ALIEN_BLACK_FROG -> {
            // Aquitian Black Frog shinobi cowl + emerald-gold frog temple seal
            run(6, 17, 6, Color.White)
            run(9, 14, 3, MorphinGold)
            run(10, 13, 4, Color(0xFF69F0AE))
            run(9, 14, 5, MorphinGold)
            mirrorPx(4, 12, Color.White)
        }
        Hd2dHelmetStyle.JUNGLE_WOLF -> {
            // Fierce Wolf snout brow + silver-violet Animal Spirit wolf ears
            mirrorPx(7, 2, Color.White)
            mirrorPx(7, 3, palette.highlight)
            mirrorPx(8, 3, Color.White)
            run(8, 15, 5, Color.White)
            run(9, 14, 6, palette.highlight)
            run(10, 13, 4, Color(0xFFE9D5FF))
            mirrorPx(4, 11, Color.White)
        }
        Hd2dHelmetStyle.ZEO_GOLD -> {
            // Iconic King Mondo / Pyramidis black-and-gold pharaoh helm with Kanji King visor emblem
            run(7, 16, 3, MorphinGold)
            run(6, 17, 4, MorphinGold)
            run(5, 18, 5, Color(0xFFFFF59D))
            run(6, 17, 6, MorphinGold)
            run(10, 13, 7, MorphinGold)
            mirrorPx(4, 10, MorphinGold)
            mirrorPx(4, 11, MorphinGold)
            mirrorPx(3, 12, Color(0xFFFFF59D))
        }
        Hd2dHelmetStyle.MMPR_PTERA -> {
            // Iconic Mighty Morphin Pink Pterodactyl forehead wing crest + white wingtips & brow ridge
            run(11, 12, 2, Color.White)
            run(9, 14, 3, Color.White)
            run(7, 16, 4, palette.highlight)
            run(10, 13, 5, Color.White)
            mirrorPx(5, 5, Color.White)
            mirrorPx(4, 6, Color.White)
            mirrorPx(5, 7, palette.mouthSilver)
            mirrorPx(4, 13, Color.White)
        }
        Hd2dHelmetStyle.TURBO_RED_LIGHTNING,
        Hd2dHelmetStyle.TURBO_BLUE_BLASTER,
        Hd2dHelmetStyle.TURBO_GREEN_THUNDER,
        Hd2dHelmetStyle.TURBO_YELLOW_STAR,
        Hd2dHelmetStyle.TURBO_PINK_CHASER,
        -> {
            // Turbo automotive headlamp grille & chrome racing stripe crest
            run(8, 15, 3, Color.White)
            run(7, 16, 4, palette.mouthSilver)
            run(10, 13, 5, MorphinGold)
            mirrorPx(6, 5, Color(0xFFFFF59D))
            mirrorPx(5, 6, Color.White)
            mirrorPx(4, 12, palette.mouthSilver)
        }
        Hd2dHelmetStyle.CENTURION_VISOR -> {
            // Blue Centurion intergalactic police siren crest (red/blue dual beacons) & chrome badge
            run(9, 14, 2, Color.White)
            run(7, 10, 3, RangerCrimson)
            run(13, 16, 3, CyberCyan)
            run(8, 15, 4, palette.mouthSilver)
            run(10, 13, 5, MorphinGold)
            mirrorPx(5, 6, Color.White)
        }
        Hd2dHelmetStyle.NINJA_WATER_DOLPHIN -> {
            // Water Blue Wind Academy sculpted Dolphin dorsal fin + aqua wave crest
            run(11, 12, 1, palette.outline)
            run(10, 13, 2, CyberCyan)
            run(9, 14, 3, Color.White)
            run(8, 15, 4, MorphinGold)
            px(11, 4, CyberCyan)
            px(12, 4, Color.White)
            mirrorPx(5, 6, CyberCyan)
            mirrorPx(4, 7, palette.outline)
        }
        Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE -> {
            // Crimson Thunder armored Rhinoceros-Beetle central gold horn + obsidian thunder crest
            run(11, 12, 0, palette.outline)
            run(10, 13, 1, MorphinGold)
            run(10, 13, 2, Color(0xFFFFF59D))
            run(9, 14, 3, MorphinGold)
            run(7, 16, 4, palette.outline)
            run(8, 15, 5, MorphinGold)
            mirrorPx(5, 6, MorphinGold)
            mirrorPx(4, 8, palette.outline)
        }
    }

    // --- 3. Sculpted Pixel Visor (tailored silhouette per style) ---
    val visorRows: List<Triple<Int, Int, Int>> = when (style) {
        Hd2dHelmetStyle.SPD_SHADOW -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 5, 18),
            Triple(11, 6, 17),
        )
        Hd2dHelmetStyle.MYSTIC_PHOENIX -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 5, 18),
            Triple(11, 7, 16),
            Triple(12, 9, 14),
        )
        Hd2dHelmetStyle.ASTRO_SPACE,
        Hd2dHelmetStyle.ASTRO_RED_VISOR,
        Hd2dHelmetStyle.ASTRO_LUNAR,
        Hd2dHelmetStyle.ASTRO_SILVER,
        -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 4, 19),
            Triple(11, 4, 19),
            Triple(12, 5, 18),
        )
        Hd2dHelmetStyle.WHITE_TIGER -> listOf(
            Triple(8, 6, 17),
            Triple(9, 4, 19),
            Triple(10, 4, 19),
            Triple(11, 6, 17),
            Triple(12, 9, 14),
        )
        Hd2dHelmetStyle.DINO_DRAGO -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 5, 18),
            Triple(11, 6, 17),
            Triple(12, 8, 15),
        )
        Hd2dHelmetStyle.NINJA_SAMURAI -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 4, 19),
            Triple(11, 5, 18),
            Triple(12, 8, 15),
        )
        Hd2dHelmetStyle.ALIEN_WHITE_CRANE,
        Hd2dHelmetStyle.ALIEN_RED_APE,
        Hd2dHelmetStyle.ALIEN_BLUE_WOLF,
        Hd2dHelmetStyle.ALIEN_YELLOW_BEAR,
        Hd2dHelmetStyle.ALIEN_BLACK_FROG,
        -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 4, 19),
            Triple(11, 5, 18),
            Triple(12, 6, 17),
        )
        Hd2dHelmetStyle.TRICERA_HORNS -> listOf(
            Triple(8, 6, 17),
            Triple(9, 4, 19),
            Triple(10, 4, 19),
            Triple(11, 5, 18),
            Triple(12, 6, 17),
        )
        Hd2dHelmetStyle.PTERA_CREST, Hd2dHelmetStyle.MMPR_PTERA, Hd2dHelmetStyle.MYSTIC_MERMAID -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 5, 18),
            Triple(11, 7, 16),
            Triple(12, 9, 14),
        )
        Hd2dHelmetStyle.MYSTIC_MINOTAUR -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 4, 19),
            Triple(11, 6, 17),
            Triple(12, 8, 15),
        )
        Hd2dHelmetStyle.SOLARIS_SUN -> listOf(
            Triple(8, 6, 17),
            Triple(9, 5, 18),
            Triple(10, 5, 18),
            Triple(11, 6, 17),
            Triple(12, 8, 15),
        )
        Hd2dHelmetStyle.ZEO_GOLD -> listOf(
            Triple(8, 7, 16),
            Triple(9, 5, 18),
            Triple(10, 5, 18),
            Triple(11, 7, 16),
            Triple(12, 9, 14),
        )
        Hd2dHelmetStyle.JUNGLE_WOLF -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 5, 18),
            Triple(11, 6, 17),
            Triple(12, 9, 14),
        )
        else -> listOf(
            Triple(8, 5, 18),
            Triple(9, 4, 19),
            Triple(10, 4, 19),
            Triple(11, 5, 18),
            Triple(12, 7, 16),
        )
    }

    // Visor border trim for high-contrast styles
    if (style == Hd2dHelmetStyle.ASTRO_SPACE ||
        style == Hd2dHelmetStyle.ASTRO_RED_VISOR ||
        style == Hd2dHelmetStyle.ASTRO_LUNAR ||
        style == Hd2dHelmetStyle.ASTRO_SILVER ||
        style == Hd2dHelmetStyle.SPD_PATROL ||
        style == Hd2dHelmetStyle.SPD_ENFORCER ||
        style == Hd2dHelmetStyle.SPD_RECON ||
        style == Hd2dHelmetStyle.DINO_BRACHIO ||
        style == Hd2dHelmetStyle.WHITE_TIGER ||
        style == Hd2dHelmetStyle.NINJA_SAMURAI
    ) {
        val rimCol = when (style) {
            Hd2dHelmetStyle.DINO_BRACHIO,
            Hd2dHelmetStyle.WHITE_TIGER,
            Hd2dHelmetStyle.NINJA_SAMURAI,
            Hd2dHelmetStyle.ASTRO_SILVER,
            -> MorphinGold
            else -> Color.White
        }
        run(5, 18, 13, rimCol)
    }

    visorRows.forEach { (y, l, r) ->
        run(l, r, y, palette.visorDark)
        // Subtle inner glossy sheen band
        if (y == 9 || y == 10) {
            run(l + 1, r - 2, y, palette.visorMid)
        }
    }

    // Signature glowing eye/visor details
    when (style) {
        Hd2dHelmetStyle.SPD_SHADOW -> {
            run(7, 9, 9, CyberCyan)
            run(14, 16, 9, CyberCyan)
            px(8, 9, Color.White)
            px(15, 9, Color.White)
        }
        Hd2dHelmetStyle.NINJOR_TEMPLE -> {
            run(7, 9, 9, MorphinGold)
            run(14, 16, 9, MorphinGold)
            px(8, 9, Color.White)
            px(15, 9, Color.White)
            run(6, 17, 13, MorphinGold)
        }
        Hd2dHelmetStyle.DINO_DRAGO -> {
            // Iconic glowing crimson Drago eyes inside black visor frame
            run(6, 17, 7, Color(0xFF1A1E28))
            run(7, 9, 10, Color(0xFFFF5252))
            run(14, 16, 10, Color(0xFFFF5252))
        }
        else -> Unit
    }

    // Animated diagonal HD-2D specular visor glint
    val glintColX = (4 + (glintProgress * 16f).toInt()).coerceIn(5, 18)
    visorRows.forEachIndexed { idx, (y, l, r) ->
        val gx = glintColX - idx
        if (gx in (l + 1)..(r - 1)) {
            px(gx, y, palette.visorGlint.copy(alpha = 0.90f))
            if (gx + 1 in (l + 1)..(r - 1) && idx in 0..2) {
                px(gx + 1, y, palette.visorGlint.copy(alpha = 0.45f))
            }
        }
    }
    // Crisp static upper-left visor catchlight
    px(6, 9, Color.White.copy(alpha = 0.85f))
    px(7, 9, Color.White.copy(alpha = 0.55f))

    // --- 4. Iconic Tokusatsu Silver Mouthplate, Shinobi Mask & Chin Sculpting (rows 14..19) ---
    val isAlienShinobi = style == Hd2dHelmetStyle.ALIEN_WHITE_CRANE ||
        style == Hd2dHelmetStyle.ALIEN_RED_APE ||
        style == Hd2dHelmetStyle.ALIEN_BLUE_WOLF ||
        style == Hd2dHelmetStyle.ALIEN_YELLOW_BEAR ||
        style == Hd2dHelmetStyle.ALIEN_BLACK_FROG
    val hasMouthplate = style != Hd2dHelmetStyle.NINJA_HAWK &&
        style != Hd2dHelmetStyle.NINJA_WATER_DOLPHIN &&
        style != Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE &&
        style != Hd2dHelmetStyle.NINJA_BEETLE &&
        style != Hd2dHelmetStyle.NINJA_LION &&
        style != Hd2dHelmetStyle.NINJA_SAMURAI &&
        style != Hd2dHelmetStyle.MYSTIC_PHOENIX &&
        style != Hd2dHelmetStyle.MYSTIC_MINOTAUR &&
        style != Hd2dHelmetStyle.MYSTIC_MERMAID &&
        style != Hd2dHelmetStyle.NINJOR_TEMPLE &&
        !isAlienShinobi

    when {
        hasMouthplate -> {
            run(8, 15, 15, palette.mouthSilver)
            run(8, 15, 16, palette.mouthSilver)
            run(9, 14, 17, palette.mouthShadow)
            run(10, 13, 18, palette.mouthShadow)
            run(9, 14, 16, palette.outline.copy(alpha = 0.35f))
            px(9, 15, Color.White)
            px(10, 15, Color.White)
        }
        style == Hd2dHelmetStyle.NINJOR_TEMPLE -> {
            // Ninjor's crimson shinobi face mask with gold temple seal
            run(8, 15, 14, palette.trim)
            run(8, 15, 15, palette.trim)
            run(9, 14, 16, MorphinGold)
            run(9, 14, 17, palette.trim)
            run(10, 13, 18, palette.deepShadow)
        }
        isAlienShinobi -> {
            // Iconic Alien Ranger white/dark shinobi cowl wrap across lower face
            val wrapCol = if (style == Hd2dHelmetStyle.ALIEN_WHITE_CRANE) Color(0xFF1A202C) else Color.White
            val wrapShade = if (style == Hd2dHelmetStyle.ALIEN_WHITE_CRANE) Color(0xFF0E131B) else palette.mouthShadow
            run(6, 17, 14, wrapCol)
            run(7, 16, 15, wrapCol)
            run(8, 15, 16, wrapShade)
            run(9, 14, 17, MorphinGold)
            run(10, 13, 18, wrapShade)
        }
        else -> {
            // Ninja/Samurai/Mystic armored chin crest
            run(9, 14, 15, palette.trim)
            run(10, 13, 16, palette.midShadow)
            run(10, 13, 17, palette.trim)
        }
    }

    // Chin highlight & neck collar rim
    run(9, 14, 20, palette.deepShadow)
    run(10, 13, 21, palette.trim.copy(alpha = 0.85f))

    // --- 5. Alternate Suit Form Helmet Details ---
    when (suitFormId) {
        "suit_mmpr_red_dragon_shield" -> {
            // Golden Dragon Shield shoulder rim & crown highlight
            run(8, 15, 3, MorphinGold)
            run(9, 14, 21, MorphinGold)
            mirrorPx(3, 18, MorphinGold)
        }
        "suit_mmpr_green_metallic", "suit_mmpr_red_metallic" -> {
            // Crisp metallic chrome edge glints
            px(7, 4, Color.White)
            px(8, 4, Color.White)
            px(16, 6, palette.trimHighlight)
            run(9, 14, 21, Color.White)
        }
        "suit_dino_black_super" -> {
            // Awakened Super Dino fiery gold forehead spikes
            mirrorPx(7, 1, Color(0xFFFF6E40))
            mirrorPx(8, 2, MorphinGold)
            px(11, 5, Color(0xFFFF6E40))
            px(12, 5, MorphinGold)
        }
        "suit_spd_shadow_swat" -> {
            // S.P.D. SWAT tactical visor HUD beacon & comms ear antenna
            px(2, 6, Color(0xFF69F0AE))
            px(2, 7, Color(0xFF90A4AE))
            px(2, 8, Color(0xFF90A4AE))
            run(6, 9, 10, Color(0xFF69F0AE))
            run(14, 17, 10, MorphinGold)
        }
        "suit_jungle_purple_master" -> {
            // Pai Zhuq white-and-violet Jungle Master trim & glowing ears
            mirrorPx(7, 1, Color(0xFFE9D5FF))
            run(8, 15, 20, Color.White)
            run(9, 14, 21, Color(0xFF7C3AED))
        }
        "suit_zeo_gold_sovereign" -> {
            // Triforian Sovereign radiant cyan-gold brow jewel
            px(11, 4, CyberCyan)
            px(12, 4, Color.White)
            mirrorPx(5, 7, CyberCyan)
        }
        "suit_ninja_red_battlizer" -> {
            // Karmanian Winged Wind Hawk Battlizer crest trim
            run(9, 14, 3, MorphinGold)
            mirrorPx(6, 5, Color(0xFFFFD54F))
            run(10, 13, 21, Color.White)
        }
        "suit_ninja_crimson_plate" -> {
            // Thunder Academy reinforced crimson-gold horn highlights
            mirrorPx(7, 2, MorphinGold)
            mirrorPx(8, 3, Color(0xFFFF6E40))
            run(9, 14, 21, MorphinGold)
        }
    }
}
