package com.example.combat.vfx.pixel

import android.content.Context
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import com.example.R
import java.util.concurrent.ConcurrentHashMap

/**
 * Metadata descriptor for one verified bundled HD pixel-art VFX animation strip (`vfx_sheet_*_8f.png`)
 * located in `res/drawable-nodpi/`. All 32 strips are transparent RGBA8888 512x64 horizontal strips
 * containing 8 crisp black-outlined pixel-art frames (64x64 each).
 */
data class PixelVfxAssetEntry(
    val assetKey: String,
    @param:DrawableRes val drawableResId: Int,
    val frameWidth: Int = 64,
    val frameHeight: Int = 64,
    val columns: Int = 8,
    val rows: Int = 1,
    val visualArchetype: String,
    val nativeDirectionRight: Boolean = true,
)

/**
 * Authoritative registry and zero-reallocation cache for all 32 bundled HD pixel-art 8-frame VFX
 * animation strips (`vfx_sheet_*_8f.png`) used as the visual foundation inside [PixelVfxEngine].
 *
 * Also documents the 24 MIT-licensed Sprite Fusion pixel-art VFX source packs verified in
 * `public/assets/aistudio/` (Copyright 2026 Hugo Duprez) from which multi-layer pixel-buffer
 * modules (`power-up`, `holy-light`, `shield`, `rain`) are directly adapted.
 */
object PixelVfxAssetLibrary {

    // Verified 32 transparent RGBA8888 512x64 (8 x 64x64) HD pixel-art strips in res/drawable-nodpi/
    const val SWORD_SLASH = "vfx_sheet_sword_slash_8f"
    const val HEAVY_CLEAVE = "vfx_sheet_heavy_cleave_8f"
    const val SPEAR_THRUST = "vfx_sheet_spear_thrust_8f"
    const val DAGGER_FLURRY = "vfx_sheet_dagger_flurry_8f"
    const val CLAW_RAKE = "vfx_sheet_claw_rake_8f"
    const val MUZZLE_FLASH = "vfx_sheet_muzzle_flash_8f"
    const val ENERGY_BOLT = "vfx_sheet_energy_bolt_8f"
    const val ENERGY_BEAM = "vfx_sheet_energy_beam_8f"
    const val FIRE_BURST = "vfx_sheet_fire_burst_8f"
    const val LIGHTNING_ARC = "vfx_sheet_lightning_arc_8f"
    const val ICE_SHATTER = "vfx_sheet_ice_shatter_8f"
    const val WATER_TIDAL = "vfx_sheet_water_tidal_8f"
    const val WIND_CYCLONE = "vfx_sheet_wind_cyclone_8f"
    const val EARTH_SEISMIC = "vfx_sheet_earth_seismic_8f"
    const val DARK_VOID = "vfx_sheet_dark_void_8f"
    const val DEBUFF_HEX = "vfx_sheet_debuff_hex_8f"
    const val POISON_MIASMA = "vfx_sheet_poison_miasma_8f"
    const val CORROSIVE_ACID = "vfx_sheet_corrosive_acid_8f"
    const val HEAL_FOUNTAIN = "vfx_sheet_heal_fountain_8f"
    const val SHIELD_DOME = "vfx_sheet_shield_dome_8f"
    const val MORPH_GRID = "vfx_sheet_morph_grid_8f"
    const val BUFF_CHEVRON = "vfx_sheet_buff_chevron_8f"
    const val GRID_SURGE = "vfx_sheet_grid_surge_8f"
    const val HIT_SPARKS = "vfx_sheet_hit_sparks_8f"
    const val LIGHT_PRISM = "vfx_sheet_light_prism_8f"
    const val VICTORY_BURST = "vfx_sheet_victory_burst_8f"
    const val CRIT_BURST = "vfx_sheet_crit_burst_8f"
    const val ZORD_CANNON = "vfx_sheet_zord_cannon_8f"
    const val MISSILE_BARRAGE = "vfx_sheet_missile_barrage_8f"
    const val ZORD_EXPLOSION = "vfx_sheet_zord_explosion_8f"
    const val MEGAZORD_FINISHER = "vfx_sheet_megazord_finisher_8f"
    const val DEFEAT_DISSOLVE = "vfx_sheet_defeat_dissolve_8f"

    val entries: List<PixelVfxAssetEntry> = listOf(
        PixelVfxAssetEntry(SWORD_SLASH, R.drawable.vfx_sheet_sword_slash_8f, visualArchetype = "Diagonal flaming crescent sword slash"),
        PixelVfxAssetEntry(HEAVY_CLEAVE, R.drawable.vfx_sheet_heavy_cleave_8f, visualArchetype = "Heavy crescent axe/cleave wave with spark droplets"),
        PixelVfxAssetEntry(SPEAR_THRUST, R.drawable.vfx_sheet_spear_thrust_8f, visualArchetype = "Piercing lance/spear directional energy thrust"),
        PixelVfxAssetEntry(DAGGER_FLURRY, R.drawable.vfx_sheet_dagger_flurry_8f, visualArchetype = "Fast cross-slash dagger flurry"),
        PixelVfxAssetEntry(CLAW_RAKE, R.drawable.vfx_sheet_claw_rake_8f, visualArchetype = "Triple crimson diagonal beast/enemy claw rake"),
        PixelVfxAssetEntry(MUZZLE_FLASH, R.drawable.vfx_sheet_muzzle_flash_8f, visualArchetype = "Directional 5-prong blaster muzzle flare"),
        PixelVfxAssetEntry(ENERGY_BOLT, R.drawable.vfx_sheet_energy_bolt_8f, visualArchetype = "Sleek directional plasma energy bolt"),
        PixelVfxAssetEntry(ENERGY_BEAM, R.drawable.vfx_sheet_energy_beam_8f, visualArchetype = "Segmented high-intensity energy beam core"),
        PixelVfxAssetEntry(FIRE_BURST, R.drawable.vfx_sheet_fire_burst_8f, visualArchetype = "Animated roaring pixel-art flame plume"),
        PixelVfxAssetEntry(LIGHTNING_ARC, R.drawable.vfx_sheet_lightning_arc_8f, visualArchetype = "Crackling jagged electric lightning arc"),
        PixelVfxAssetEntry(ICE_SHATTER, R.drawable.vfx_sheet_ice_shatter_8f, visualArchetype = "Crystalline 6-branch frost snowflake shatter"),
        PixelVfxAssetEntry(WATER_TIDAL, R.drawable.vfx_sheet_water_tidal_8f, visualArchetype = "Swirling azure hydro tidal vortex"),
        PixelVfxAssetEntry(WIND_CYCLONE, R.drawable.vfx_sheet_wind_cyclone_8f, visualArchetype = "Swirling teal emerald wind cyclone vortex"),
        PixelVfxAssetEntry(EARTH_SEISMIC, R.drawable.vfx_sheet_earth_seismic_8f, visualArchetype = "Seismic crescent ground shockwave and debris"),
        PixelVfxAssetEntry(DARK_VOID, R.drawable.vfx_sheet_dark_void_8f, visualArchetype = "Swirling dark violet void vortex"),
        PixelVfxAssetEntry(DEBUFF_HEX, R.drawable.vfx_sheet_debuff_hex_8f, visualArchetype = "Swirling hex curse vortex (shares visual strip with dark_void)"),
        PixelVfxAssetEntry(POISON_MIASMA, R.drawable.vfx_sheet_poison_miasma_8f, visualArchetype = "Toxic miasma poison burst"),
        PixelVfxAssetEntry(CORROSIVE_ACID, R.drawable.vfx_sheet_corrosive_acid_8f, visualArchetype = "Corrosive acid splash burst"),
        PixelVfxAssetEntry(HEAL_FOUNTAIN, R.drawable.vfx_sheet_heal_fountain_8f, visualArchetype = "Swirling emerald restorative healing vortex"),
        PixelVfxAssetEntry(SHIELD_DOME, R.drawable.vfx_sheet_shield_dome_8f, visualArchetype = "Crystalline 6-point defensive barrier prism"),
        PixelVfxAssetEntry(MORPH_GRID, R.drawable.vfx_sheet_morph_grid_8f, visualArchetype = "Golden crackling Morphin Grid / mystic rune surge"),
        PixelVfxAssetEntry(BUFF_CHEVRON, R.drawable.vfx_sheet_buff_chevron_8f, visualArchetype = "8-point golden radiant starburst flare"),
        PixelVfxAssetEntry(GRID_SURGE, R.drawable.vfx_sheet_grid_surge_8f, visualArchetype = "8-point golden grid surge flare (shares strip with buff_chevron)"),
        PixelVfxAssetEntry(HIT_SPARKS, R.drawable.vfx_sheet_hit_sparks_8f, visualArchetype = "8-point impact hit spark starburst (shares strip with buff_chevron)"),
        PixelVfxAssetEntry(LIGHT_PRISM, R.drawable.vfx_sheet_light_prism_8f, visualArchetype = "8-point solar light prism burst (shares strip with buff_chevron)"),
        PixelVfxAssetEntry(VICTORY_BURST, R.drawable.vfx_sheet_victory_burst_8f, visualArchetype = "8-point victory celebration burst (shares strip with buff_chevron)"),
        PixelVfxAssetEntry(CRIT_BURST, R.drawable.vfx_sheet_crit_burst_8f, visualArchetype = "Explosive high-impact critical flash star"),
        PixelVfxAssetEntry(ZORD_CANNON, R.drawable.vfx_sheet_zord_cannon_8f, visualArchetype = "Heavy mecha Zord cannon beam/shell burst"),
        PixelVfxAssetEntry(MISSILE_BARRAGE, R.drawable.vfx_sheet_missile_barrage_8f, visualArchetype = "Mecha missile salvo directional trail/flare"),
        PixelVfxAssetEntry(ZORD_EXPLOSION, R.drawable.vfx_sheet_zord_explosion_8f, visualArchetype = "Expanding crimson-gold ringed explosion shockwave"),
        PixelVfxAssetEntry(MEGAZORD_FINISHER, R.drawable.vfx_sheet_megazord_finisher_8f, visualArchetype = "Colossal ringed solar-gold Megazord finisher blast"),
        PixelVfxAssetEntry(DEFEAT_DISSOLVE, R.drawable.vfx_sheet_defeat_dissolve_8f, visualArchetype = "Dissolving particle shatter dissipation strip"),
    )

    val byKey: Map<String, PixelVfxAssetEntry> = entries.associateBy { it.assetKey }
    val ALL_ASSET_KEYS: List<String> = entries.map { it.assetKey }

    @Volatile
    private var appContext: Context? = null
    private val sheetCache = ConcurrentHashMap<String, PixelVfxSpriteSheet>()
    private val failedKeys = ConcurrentHashMap.newKeySet<String>()

    /**
     * Binds an application [Context] so [PixelVfxEngine] can decode bundled `vfx_sheet_*_8f.png`
     * transparent pixel-art strips directly into [PixelVfxBuffer] without Compose-layer PNG duplicates.
     */
    fun bindContext(context: Context?) {
        if (context != null) {
            appContext = context.applicationContext ?: context
        }
    }

    /**
     * Resolves and caches a verified [PixelVfxSpriteSheet] for [assetKey].
     * Always decodes with `inScaled = false` so original 512x64 (8x64x64) pixel dimensions and
     * RGBA transparency are preserved faithfully with zero Android density distortion.
     */
    fun getSheet(assetKey: String, contextOverride: Context? = null): PixelVfxSpriteSheet? {
        sheetCache[assetKey]?.let { return it }
        if (failedKeys.contains(assetKey)) return null

        val ctx = contextOverride?.applicationContext ?: contextOverride ?: appContext ?: return null
        val entry = byKey[assetKey] ?: return null
        return try {
            val opts = BitmapFactory.Options().apply {
                inScaled = false
            }
            val bmp = BitmapFactory.decodeResource(ctx.resources, entry.drawableResId, opts)
            if (bmp == null) {
                failedKeys.add(assetKey)
                null
            } else {
                val cols = (bmp.width / entry.frameWidth).coerceAtLeast(1)
                val rows = (bmp.height / entry.frameHeight).coerceAtLeast(1)
                val sheet = PixelVfxSpriteSheet(
                    bitmap = bmp,
                    frameWidth = entry.frameWidth,
                    frameHeight = entry.frameHeight,
                    columns = cols,
                    rows = rows,
                    assetKey = assetKey,
                )
                sheetCache.putIfAbsent(assetKey, sheet) ?: sheet
            }
        } catch (_: Throwable) {
            failedKeys.add(assetKey)
            null
        }
    }

    /**
     * Registers an in-memory [PixelVfxSpriteSheet] for deterministic JVM unit tests without Android Resources.
     */
    fun registerTestSheet(assetKey: String, sheet: PixelVfxSpriteSheet) {
        failedKeys.remove(assetKey)
        sheetCache[assetKey] = sheet
    }

    fun loadedSheetCount(): Int = sheetCache.size

    fun clearCache() {
        sheetCache.clear()
        failedKeys.clear()
    }
}
