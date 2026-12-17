package com.example.ui.hd2d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Classifies each Special Ops weapon's original primary surface color so that ONLY that
 * primary color is converted to shaded obsidian-black while every non-primary detail
 * (gold trims, jewels, eyes, emblems, secondary metals, stripes, grips, and dark outlines)
 * remains byte-for-byte identical to the original approved weapon sprite.
 */
enum class SpecOpsPrimaryColorRule {
    RED,
    GREEN,
    NAVY_BLUE,
    GOLD_YELLOW,
    SILVER_STEEL,
    WHITE_SILVER,
    CHARCOAL_BLACK,
}

/**
 * Cached processed Special Ops weapon sprite paired with its exact tight opaque pixel bounds
 * so UI frames can present every weapon at full readable scale without clipping or aspect distortion.
 */
data class ProcessedSpecOpsWeaponAsset(
    val weaponId: String,
    val rule: SpecOpsPrimaryColorRule,
    val imageBitmap: ImageBitmap,
    val sourceWidth: Int,
    val sourceHeight: Int,
    val opaqueBounds: IntRect,
)

/**
 * Runtime primary-color-only black treatment & readability backing helper for Special Ops
 * exclusive weapons.
 *
 * Strictly visual: never alters weapon stats, perks, unlocks, drop tables, or equipment logic,
 * and never mutates the original approved PNG drawables on disk.
 */
object SpecOpsWeaponIconProcessor {

    /**
     * Illuminated cool tactical slate backing palette used inside Special Ops weapon icon frames
     * so both `#000000` pixel outlines and obsidian-black primary weapon surfaces separate cleanly
     * from dark UI panels (`ObsidianVoid`, `SteelSurface`, `CommandDeck`).
     */
    val TacticalBackingFrameColor: Color = Color(0xFF253147)
    val TacticalBackingSpotlightCenter: Color = Color(0xFF6B80A3)
    val TacticalBackingSpotlightMid: Color = Color(0xFF435573)
    val TacticalBackingSpotlightEdge: Color = Color(0xFF222D42)
    val TacticalSilhouetteRimColor: Color = Color(0xFFC8DBF2)
    val TacticalSilhouetteRimFilter: ColorFilter = ColorFilter.tint(
        color = TacticalSilhouetteRimColor,
        blendMode = BlendMode.SrcIn,
    )

    private const val ALPHA_OPAQUE_THRESHOLD = 16
    private const val OUTLINE_VALUE_THRESHOLD = 0.14f

    private val weaponPrimaryRules: Map<String, SpecOpsPrimaryColorRule> = mapOf(
        // Red / Crimson primary weapons (preserve silver blades, gold crests/wings, white trim, gems)
        "weapon_specops_mmpr_red" to SpecOpsPrimaryColorRule.RED,
        "weapon_specops_spd_red" to SpecOpsPrimaryColorRule.RED,
        "weapon_specops_ninja_red" to SpecOpsPrimaryColorRule.RED,
        "weapon_specops_ninja_crimson" to SpecOpsPrimaryColorRule.RED,
        "weapon_specops_dino_red" to SpecOpsPrimaryColorRule.RED,
        "weapon_specops_turbo_red" to SpecOpsPrimaryColorRule.RED,
        // Green primary weapon (Samurai Saber: green diamond hilt wrap/accents -> black; gold/silver blade preserved)
        "weapon_specops_ninja_green" to SpecOpsPrimaryColorRule.GREEN,
        // Navy/Blue primary weapon (Navy Antler: cobalt-navy pincers -> black; gold inlays/medallions preserved)
        "weapon_specops_ninja_navy" to SpecOpsPrimaryColorRule.NAVY_BLUE,
        // Gold/Yellow primary weapons (preserve ruby gems, emerald accents, navy stripes, silver barrels)
        "weapon_specops_mystic_gold" to SpecOpsPrimaryColorRule.GOLD_YELLOW,
        "weapon_specops_mmpr_green" to SpecOpsPrimaryColorRule.GOLD_YELLOW,
        "weapon_specops_zeo_gold" to SpecOpsPrimaryColorRule.GOLD_YELLOW,
        // Silver / Cool-Steel primary blades & chassis (preserve crimson stripes/rings, gold bands/fullers, emerald gems)
        "weapon_specops_in_space_red" to SpecOpsPrimaryColorRule.SILVER_STEEL,
        "weapon_specops_mystic_red" to SpecOpsPrimaryColorRule.SILVER_STEEL,
        "weapon_specops_in_space_silver" to SpecOpsPrimaryColorRule.SILVER_STEEL,
        "weapon_specops_spd_shadow" to SpecOpsPrimaryColorRule.SILVER_STEEL,
        // White / Bright-Silver primary blades & bodies (preserve gold sash/wings/tsuba/coins, crimson eyes, aura glint)
        "weapon_specops_alien_white" to SpecOpsPrimaryColorRule.WHITE_SILVER,
        "weapon_specops_lost_galaxy_green" to SpecOpsPrimaryColorRule.WHITE_SILVER,
        "weapon_specops_black_saba" to SpecOpsPrimaryColorRule.WHITE_SILVER,
        // Already black/charcoal primary (Brachio Staff: keep sleek obsidian tone; preserve gold belly/rings, silver spines, crimson eyes)
        "weapon_specops_dino_black" to SpecOpsPrimaryColorRule.CHARCOAL_BLACK,
    )

    private val processedCache = object : LruCache<String, ProcessedSpecOpsWeaponAsset>(32) {}

    fun ruleForWeapon(weaponId: String): SpecOpsPrimaryColorRule =
        weaponPrimaryRules[weaponId] ?: SpecOpsPrimaryColorRule.SILVER_STEEL

    fun hasExplicitRule(weaponId: String): Boolean = weaponPrimaryRules.containsKey(weaponId)

    /**
     * Returns true iff [argb] belongs to the weapon's designated original primary color region
     * (excluding transparent pixels and original dark pixel outlines).
     */
    fun isPrimaryColorPixel(argb: Int, rule: SpecOpsPrimaryColorRule): Boolean {
        val a = AndroidColor.alpha(argb)
        if (a < ALPHA_OPAQUE_THRESHOLD) return false

        val r = AndroidColor.red(argb) / 255f
        val g = AndroidColor.green(argb) / 255f
        val b = AndroidColor.blue(argb) / 255f

        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val v = maxC
        if (v < OUTLINE_VALUE_THRESHOLD) return false

        val delta = maxC - minC
        val s = if (maxC <= 0f) 0f else delta / maxC
        val hueDeg = computeHueDegrees(r, g, b, maxC, delta)

        return when (rule) {
            SpecOpsPrimaryColorRule.RED ->
                s >= 0.30f && (hueDeg <= 18f || hueDeg >= 332f)
            SpecOpsPrimaryColorRule.GREEN ->
                s >= 0.25f && hueDeg in 80f..165f
            SpecOpsPrimaryColorRule.NAVY_BLUE ->
                s >= 0.26f && hueDeg in 195f..260f
            SpecOpsPrimaryColorRule.GOLD_YELLOW ->
                s >= 0.30f && hueDeg in 25f..65f && v >= 0.20f
            SpecOpsPrimaryColorRule.SILVER_STEEL ->
                (s <= 0.24f && v >= 0.22f) || (s <= 0.42f && hueDeg in 185f..250f && v >= 0.22f)
            SpecOpsPrimaryColorRule.WHITE_SILVER ->
                (s <= 0.24f && v >= 0.24f) || (s <= 0.38f && hueDeg in 185f..245f && v >= 0.24f)
            SpecOpsPrimaryColorRule.CHARCOAL_BLACK ->
                s <= 0.42f && v in OUTLINE_VALUE_THRESHOLD..0.36f
        }
    }

    /**
     * Converts ONLY primary-color pixels to a shaded matte obsidian-black tonal ramp that
     * preserves original shading, highlights, bevel contours, and alpha.
     *
     * Every non-primary pixel (including outlines, secondary colors, gold/silver details, gems,
     * emblems, and transparent pixels) is returned untouched.
     */
    fun transformPrimaryColorPixel(argb: Int, rule: SpecOpsPrimaryColorRule): Int {
        if (!isPrimaryColorPixel(argb, rule)) return argb

        val a = AndroidColor.alpha(argb)
        val r = AndroidColor.red(argb)
        val g = AndroidColor.green(argb)
        val b = AndroidColor.blue(argb)

        val perceivedLum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
        val norm = ((perceivedLum - OUTLINE_VALUE_THRESHOLD) / (1f - OUTLINE_VALUE_THRESHOLD))
            .coerceIn(0f, 1f)

        // Monotonic obsidian-black tonal curve:
        // - Deep shadows stay distinct from #000000 pixel outlines (~20..28)
        // - Midtones read cleanly as matte black armor/steel (~34..50)
        // - Specular bevel highlights preserve crisp edge geometry (~66..96)
        val curved = if (norm < 0.72f) {
            norm * 0.62f
        } else {
            0.4464f + ((norm - 0.72f) / 0.28f) * 0.5536f
        }

        val baseTone = (20f + curved * 72f).coerceIn(18f, 96f)
        val outR = (baseTone * 0.90f).roundToInt().coerceIn(16, 88)
        val outG = (baseTone * 0.98f).roundToInt().coerceIn(18, 96)
        val outB = (baseTone * 1.12f).roundToInt().coerceIn(22, 110)

        return AndroidColor.argb(a, outR, outG, outB)
    }

    /**
     * Produces a new ARGB_8888 [Bitmap] with identical width, height, alpha mask, and pixel grid,
     * applying [transformPrimaryColorPixel] for [weaponId].
     */
    fun createBlackOpsWeaponBitmap(source: Bitmap, weaponId: String): Bitmap {
        val rule = ruleForWeapon(weaponId)
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        for (i in pixels.indices) {
            pixels[i] = transformPrimaryColorPixel(pixels[i], rule)
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    /**
     * Computes the tight bounding rectangle of all opaque pixels (alpha >= [ALPHA_OPAQUE_THRESHOLD])
     * in [bitmap], falling back to full bitmap bounds if empty.
     */
    fun computeTightOpaqueBounds(bitmap: Bitmap): IntRect {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return IntRect(0, 0, 0, 0)

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        var minX = width
        var minY = height
        var maxX = -1
        var maxY = -1

        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                if (AndroidColor.alpha(pixels[rowOffset + x]) >= ALPHA_OPAQUE_THRESHOLD) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        return if (maxX < minX || maxY < minY) {
            IntRect(0, 0, width, height)
        } else {
            IntRect(left = minX, top = minY, right = maxX + 1, bottom = maxY + 1)
        }
    }

    /**
     * Loads, transforms, and caches the Black-Ops weapon sprite for [weaponId] from its original
     * approved drawable [originalDrawableRes].
     */
    fun loadProcessedWeapon(
        context: Context,
        weaponId: String,
        @DrawableRes originalDrawableRes: Int,
    ): ProcessedSpecOpsWeaponAsset? {
        val cacheKey = "${weaponId}_$originalDrawableRes"
        synchronized(processedCache) {
            processedCache.get(cacheKey)?.let { return it }
        }
        return try {
            val opts = BitmapFactory.Options().apply {
                inScaled = false
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeResource(context.resources, originalDrawableRes, opts)
                ?: return null
            val transformed = createBlackOpsWeaponBitmap(decoded, weaponId)
            val bounds = computeTightOpaqueBounds(decoded)
            val asset = ProcessedSpecOpsWeaponAsset(
                weaponId = weaponId,
                rule = ruleForWeapon(weaponId),
                imageBitmap = transformed.asImageBitmap(),
                sourceWidth = decoded.width,
                sourceHeight = decoded.height,
                opaqueBounds = bounds,
            )
            if (decoded !== transformed) {
                decoded.recycle()
            }
            synchronized(processedCache) {
                processedCache.put(cacheKey, asset)
            }
            asset
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Computes uniform aspect-preserving destination dimensions (`width x height` in px) that fit
     * [opaqueBounds] inside a square region of [fitSidePx] without ever distorting proportions
     * or clipping the sprite.
     */
    fun computeAspectPreservingDrawSize(opaqueBounds: IntRect, fitSidePx: Float): Pair<Float, Float> {
        val bw = opaqueBounds.width.coerceAtLeast(1).toFloat()
        val bh = opaqueBounds.height.coerceAtLeast(1).toFloat()
        val scale = min(fitSidePx / bw, fitSidePx / bh)
        return (bw * scale) to (bh * scale)
    }

    fun sourceOffset(opaqueBounds: IntRect): IntOffset = IntOffset(opaqueBounds.left, opaqueBounds.top)

    fun sourceSize(opaqueBounds: IntRect): IntSize = IntSize(opaqueBounds.width, opaqueBounds.height)

    fun clearCache() {
        synchronized(processedCache) {
            processedCache.evictAll()
        }
    }

    private fun computeHueDegrees(r: Float, g: Float, b: Float, maxC: Float, delta: Float): Float {
        if (delta <= 1e-6f) return 0f
        val raw = when (maxC) {
            r -> ((g - b) / delta) % 6f
            g -> ((b - r) / delta) + 2f
            else -> ((r - g) / delta) + 4f
        }
        val deg = raw * 60f
        return if (deg < 0f) deg + 360f else deg
    }
}
