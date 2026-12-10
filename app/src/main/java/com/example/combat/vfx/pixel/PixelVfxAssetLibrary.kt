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

    // Group A approved multi-frame RGBA8888 VFX sheets packed from public/assets/aistudio/ (8x2 = 16 frames @ 96x96)
    const val GA_ANIME_IMPACT = "vfx_ga_anime_impact_16f"
    const val GA_FORCE_FIELD_DOME = "vfx_ga_force_field_dome_16f"
    const val GA_ATTACK_DOWN = "vfx_ga_attack_down_16f"
    const val GA_BEAST_CLAW = "vfx_ga_beast_claw_16f"
    const val GA_BLAZING_COMBO = "vfx_ga_blazing_combo_16f"
    const val GA_DEFENSE_DOWN = "vfx_ga_defense_down_16f"
    const val GA_EARTH_SPIKES = "vfx_ga_earth_spikes_16f"
    const val GA_FIRE_SHIELD = "vfx_ga_fire_shield_16f"
    const val GA_GREATSWORD_SWEEP = "vfx_ga_greatsword_sweep_16f"
    const val GA_GREEN_HEAL_BURST = "vfx_ga_green_heal_burst_16f"
    const val GA_STUN_CONFUSION = "vfx_ga_stun_confusion_16f"

    // Group C — 24 Sprite Fusion MIT-licensed pixel-art VFX converted from public/assets/aistudio/*.txt (8x2 = 16 frames @ 96x96)
    const val SF_BLACK_HOLE = "vfx_sf_black_hole_16f"
    const val SF_BUBBLES = "vfx_sf_bubbles_16f"
    const val SF_EMBERS = "vfx_sf_embers_16f"
    const val SF_ENERGY = "vfx_sf_energy_16f"
    const val SF_EXPLOSION = "vfx_sf_explosion_16f"
    const val SF_FALLING_LEAVES = "vfx_sf_falling_leaves_16f"
    const val SF_FIRE = "vfx_sf_fire_16f"
    const val SF_FIREFLIES = "vfx_sf_fireflies_16f"
    const val SF_FOG = "vfx_sf_fog_16f"
    const val SF_HEAL = "vfx_sf_heal_16f"
    const val SF_HOLY_LIGHT = "vfx_sf_holy_light_16f"
    const val SF_ICE = "vfx_sf_ice_16f"
    const val SF_IMPACT = "vfx_sf_impact_16f"
    const val SF_LIGHTNING = "vfx_sf_lightning_16f"
    const val SF_MOVEMENT = "vfx_sf_movement_16f"
    const val SF_MUZZLE_FLASH = "vfx_sf_muzzle_flash_16f"
    const val SF_PICKUP = "vfx_sf_pickup_16f"
    const val SF_POISON = "vfx_sf_poison_16f"
    const val SF_POWER_UP = "vfx_sf_power_up_16f"
    const val SF_RAIN = "vfx_sf_rain_16f"
    const val SF_SHIELD = "vfx_sf_shield_16f"
    const val SF_SLASH = "vfx_sf_slash_16f"
    const val SF_SNOW = "vfx_sf_snow_16f"
    const val SF_SPARKLE = "vfx_sf_sparkle_16f"

    // Time Force Pink (Jen Scotts) signature 16-frame 96x96 (8x2 = 768x192) RGBA8888 VFX strips
    const val TF_CHRONO_SCAN = "vfx_tf_chrono_scan_16f"
    const val TF_CLOCK_STRIKE = "vfx_tf_clock_strike_16f"
    const val TF_SABER_SLASH = "vfx_tf_saber_slash_16f"
    const val TF_VECTOR_BLAST = "vfx_tf_vector_blast_16f"

    // Group D — 14 uploaded multi-frame sprite sheets packed into 16-frame 96x96 (8x2 = 768x192) RGBA8888 strips
    const val GD_BIG_HIT = "vfx_gd_big_hit_16f"
    const val GD_BLOOD_IMPACT = "vfx_gd_blood_impact_16f"
    const val GD_CHARGE = "vfx_gd_charge_16f"
    const val GD_DITHERED_FIRE = "vfx_gd_dithered_fire_16f"
    const val GD_ELECTRIC_RING = "vfx_gd_electric_ring_16f"
    const val GD_EXPLOSION = "vfx_gd_explosion_16f"
    const val GD_FIRE_POINT = "vfx_gd_fire_point_16f"
    const val GD_FIRE_RING = "vfx_gd_fire_ring_16f"
    const val GD_IMPACT_WHITE = "vfx_gd_impact_white_16f"
    const val GD_LIGHTSTREAKS = "vfx_gd_lightstreaks_16f"
    const val GD_STAR_EXPLOSION = "vfx_gd_star_explosion_16f"
    const val GD_VORTEX = "vfx_gd_vortex_16f"
    const val GD_WAVY_BLUE = "vfx_gd_wavy_blue_16f"
    const val GD_WAVY_PURPLE = "vfx_gd_wavy_purple_16f"

    // Alpha & Opaque Effect Families — 15 animated 16-frame 96x96 (8x2 = 768x192) RGBA8888 sheets packed from 93 uploaded masks
    const val AL_CIRCLE_RING = "vfx_al_circle_ring_16f"
    const val AL_DIRT_SPLATTER = "vfx_al_dirt_splatter_16f"
    const val AL_RADIAL_EFFECT = "vfx_al_radial_effect_16f"
    const val AL_FLAME_PLUME = "vfx_al_flame_plume_16f"
    const val AL_FLARE_LIGHT = "vfx_al_flare_light_16f"
    const val AL_MAGIC_SIGIL = "vfx_al_magic_sigil_16f"
    const val AL_MUZZLE_BURST = "vfx_al_muzzle_burst_16f"
    const val AL_SCORCH_MARK = "vfx_al_scorch_mark_16f"
    const val AL_SLASH_SCRATCH = "vfx_al_slash_scratch_16f"
    const val AL_SMOKE_CLOUD = "vfx_al_smoke_cloud_16f"
    const val AL_SPARK_ARC = "vfx_al_spark_arc_16f"
    const val AL_SPOTLIGHT_BEAM = "vfx_al_spotlight_beam_16f"
    const val AL_STAR_GLINT = "vfx_al_star_glint_16f"
    const val AL_TRACE_BEAM = "vfx_al_trace_beam_16f"
    const val AL_TWIRL_VORTEX = "vfx_al_twirl_vortex_16f"

    // Villain Exclusive Rework — 22 bespoke 16-frame 96x96 (8x2 = 768x192) RGBA8888 sheets
    const val VILLAIN_PUTTY_CLAY = "vfx_villain_putty_clay_16f"
    const val VILLAIN_TENGA_FEATHER = "vfx_villain_tenga_feather_16f"
    const val VILLAIN_EYE_OPTIC = "vfx_villain_eye_optic_16f"
    const val VILLAIN_SERPENT_VENOM = "vfx_villain_serpent_venom_16f"
    const val VILLAIN_GOLDAR_SABER = "vfx_villain_goldar_saber_16f"
    const val VILLAIN_ZEDD_ZSTAFF = "vfx_villain_zedd_zstaff_16f"
    const val VILLAIN_SERPENTERA_MAW = "vfx_villain_serpentera_maw_16f"
    const val VILLAIN_SONIC_FLUTE = "vfx_villain_sonic_flute_16f"
    const val VILLAIN_SALIGUANA_FLAME = "vfx_villain_saliguana_flame_16f"
    const val VILLAIN_SCORPINA_BOOMERANG = "vfx_villain_scorpina_boomerang_16f"
    const val VILLAIN_TROOBIAN_LASER = "vfx_villain_troobian_laser_16f"
    const val VILLAIN_MORGANA_RIBBON = "vfx_villain_morgana_ribbon_16f"
    const val VILLAIN_GRUUMM_SCEPTER = "vfx_villain_gruumm_scepter_16f"
    const val VILLAIN_SHATTERED_GRID = "vfx_villain_shattered_grid_16f"
    const val VILLAIN_DARK_BOW = "vfx_villain_dark_bow_16f"
    const val VILLAIN_PSYCHO_FRENZY = "vfx_villain_psycho_frenzy_16f"
    const val VILLAIN_ALCHEMICAL_VOID = "vfx_villain_alchemical_void_16f"
    const val VILLAIN_MYSTIC_UNDERWORLD = "vfx_villain_mystic_underworld_16f"
    const val VILLAIN_MACHINE_COGWORK = "vfx_villain_machine_cogwork_16f"
    const val VILLAIN_ROYAL_MACHINE = "vfx_villain_royal_machine_16f"
    const val VILLAIN_RIFT_SINGULARITY = "vfx_villain_rift_singularity_16f"
    const val VILLAIN_PHANTOM_SHOGUN = "vfx_villain_phantom_shogun_16f"

    val entries: List<PixelVfxAssetEntry> = listOf(
        // Group B — 32 approved 8-frame strips (64x64)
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
        PixelVfxAssetEntry(DEBUFF_HEX, R.drawable.vfx_sheet_debuff_hex_8f, visualArchetype = "Swirling hex curse vortex"),
        PixelVfxAssetEntry(POISON_MIASMA, R.drawable.vfx_sheet_poison_miasma_8f, visualArchetype = "Toxic miasma poison burst"),
        PixelVfxAssetEntry(CORROSIVE_ACID, R.drawable.vfx_sheet_corrosive_acid_8f, visualArchetype = "Corrosive acid splash burst"),
        PixelVfxAssetEntry(HEAL_FOUNTAIN, R.drawable.vfx_sheet_heal_fountain_8f, visualArchetype = "Swirling emerald restorative healing vortex"),
        PixelVfxAssetEntry(SHIELD_DOME, R.drawable.vfx_sheet_shield_dome_8f, visualArchetype = "Crystalline 6-point defensive barrier prism"),
        PixelVfxAssetEntry(MORPH_GRID, R.drawable.vfx_sheet_morph_grid_8f, visualArchetype = "Golden crackling Morphin Grid / mystic rune surge"),
        PixelVfxAssetEntry(BUFF_CHEVRON, R.drawable.vfx_sheet_buff_chevron_8f, visualArchetype = "8-point golden radiant starburst flare"),
        PixelVfxAssetEntry(GRID_SURGE, R.drawable.vfx_sheet_grid_surge_8f, visualArchetype = "8-point golden grid surge flare"),
        PixelVfxAssetEntry(HIT_SPARKS, R.drawable.vfx_sheet_hit_sparks_8f, visualArchetype = "8-point impact hit spark starburst"),
        PixelVfxAssetEntry(LIGHT_PRISM, R.drawable.vfx_sheet_light_prism_8f, visualArchetype = "8-point solar light prism burst"),
        PixelVfxAssetEntry(VICTORY_BURST, R.drawable.vfx_sheet_victory_burst_8f, visualArchetype = "8-point victory celebration burst"),
        PixelVfxAssetEntry(CRIT_BURST, R.drawable.vfx_sheet_crit_burst_8f, visualArchetype = "Explosive high-impact critical flash star"),
        PixelVfxAssetEntry(ZORD_CANNON, R.drawable.vfx_sheet_zord_cannon_8f, visualArchetype = "Heavy mecha Zord cannon beam/shell burst"),
        PixelVfxAssetEntry(MISSILE_BARRAGE, R.drawable.vfx_sheet_missile_barrage_8f, visualArchetype = "Mecha missile salvo directional trail/flare"),
        PixelVfxAssetEntry(ZORD_EXPLOSION, R.drawable.vfx_sheet_zord_explosion_8f, visualArchetype = "Expanding crimson-gold ringed explosion shockwave"),
        PixelVfxAssetEntry(MEGAZORD_FINISHER, R.drawable.vfx_sheet_megazord_finisher_8f, visualArchetype = "Colossal ringed solar-gold Megazord finisher blast"),
        PixelVfxAssetEntry(DEFEAT_DISSOLVE, R.drawable.vfx_sheet_defeat_dissolve_8f, visualArchetype = "Dissolving particle shatter dissipation strip"),
        // Group A — 10 approved newly integrated PNG VFX sheets + Stun Confusion dizzy-stars halo (96x96, 8x2 = 16 frames)
        PixelVfxAssetEntry(GA_ANIME_IMPACT, R.drawable.vfx_ga_anime_impact_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "High-contrast anime impact flash frame"),
        PixelVfxAssetEntry(GA_FORCE_FIELD_DOME, R.drawable.vfx_ga_force_field_dome_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Spherical translucent pixel-art force field dome"),
        PixelVfxAssetEntry(GA_ATTACK_DOWN, R.drawable.vfx_ga_attack_down_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Shattering sword with crimson downward Attack Down chevrons"),
        PixelVfxAssetEntry(GA_BEAST_CLAW, R.drawable.vfx_ga_beast_claw_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Blazing triple beast claw rend slash"),
        PixelVfxAssetEntry(GA_BLAZING_COMBO, R.drawable.vfx_ga_blazing_combo_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Multi-hit blazing combo slash arcs"),
        PixelVfxAssetEntry(GA_DEFENSE_DOWN, R.drawable.vfx_ga_defense_down_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Shattering shield with crimson downward Defense Down chevrons"),
        PixelVfxAssetEntry(GA_EARTH_SPIKES, R.drawable.vfx_ga_earth_spikes_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Erupting jagged seismic rock spikes and ground fissure"),
        PixelVfxAssetEntry(GA_FIRE_SHIELD, R.drawable.vfx_ga_fire_shield_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Orbiting flame ring fire-shield / burn aura"),
        PixelVfxAssetEntry(GA_GREATSWORD_SWEEP, R.drawable.vfx_ga_greatsword_sweep_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Wide sweeping greatsword shockwave arc with sparks"),
        PixelVfxAssetEntry(GA_GREEN_HEAL_BURST, R.drawable.vfx_ga_green_heal_burst_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Emerald restorative healing pillar burst and ground rings"),
        PixelVfxAssetEntry(GA_STUN_CONFUSION, R.drawable.vfx_ga_stun_confusion_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Orbiting golden dizzy stars confusion halo for Stun status"),
        // Group C — 24 Sprite Fusion pixel-art VFX converted to 16-frame 96x96 RGBA8888 sheets
        PixelVfxAssetEntry(SF_BLACK_HOLE, R.drawable.vfx_sf_black_hole_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Gravitational singularity accretion disk black hole vortex"),
        PixelVfxAssetEntry(SF_BUBBLES, R.drawable.vfx_sf_bubbles_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Rising translucent hydro pixel-art bubbles and foam"),
        PixelVfxAssetEntry(SF_EMBERS, R.drawable.vfx_sf_embers_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Drifting glowing fire embers and rising cinders"),
        PixelVfxAssetEntry(SF_ENERGY, R.drawable.vfx_sf_energy_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Converging plasma charge core expanding into an energy orb"),
        PixelVfxAssetEntry(SF_EXPLOSION, R.drawable.vfx_sf_explosion_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Fiery shockwave explosion burst with debris and smoke plume"),
        PixelVfxAssetEntry(SF_FALLING_LEAVES, R.drawable.vfx_sf_falling_leaves_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Fluttering wind-swept autumn pixel leaves"),
        PixelVfxAssetEntry(SF_FIRE, R.drawable.vfx_sf_fire_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Roaring organic pixel-art flame plume with tongues and sparks"),
        PixelVfxAssetEntry(SF_FIREFLIES, R.drawable.vfx_sf_fireflies_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Softly pulsing golden-emerald drifting fireflies"),
        PixelVfxAssetEntry(SF_FOG, R.drawable.vfx_sf_fog_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Layered rolling atmospheric pixel-art mist banks"),
        PixelVfxAssetEntry(SF_HEAL, R.drawable.vfx_sf_heal_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Ascending emerald healing crosses and restorative sparkles"),
        PixelVfxAssetEntry(SF_HOLY_LIGHT, R.drawable.vfx_sf_holy_light_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Celestial golden light pillar beam with ground shockwave rings"),
        PixelVfxAssetEntry(SF_ICE, R.drawable.vfx_sf_ice_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Expanding frost nova shattering into jagged ice crystal spikes"),
        PixelVfxAssetEntry(SF_IMPACT, R.drawable.vfx_sf_impact_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Crisp arcade hit-ring impact flash with directional spark spray"),
        PixelVfxAssetEntry(SF_LIGHTNING, R.drawable.vfx_sf_lightning_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Descending jagged electric lightning strike and arc burst"),
        PixelVfxAssetEntry(SF_MOVEMENT, R.drawable.vfx_sf_movement_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "High-speed directional dash speedlines and kinetic afterimage"),
        PixelVfxAssetEntry(SF_MUZZLE_FLASH, R.drawable.vfx_sf_muzzle_flash_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Directional blaster muzzle flame cone with sparks and gunsmoke"),
        PixelVfxAssetEntry(SF_PICKUP, R.drawable.vfx_sf_pickup_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Hovering luminous crystal gem bursting into a radial ring"),
        PixelVfxAssetEntry(SF_POISON, R.drawable.vfx_sf_poison_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Bubbling emerald toxic poison cloud and corrosive droplets"),
        PixelVfxAssetEntry(SF_POWER_UP, R.drawable.vfx_sf_power_up_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Ascending power-up energy aura pillar with radial streaks"),
        PixelVfxAssetEntry(SF_RAIN, R.drawable.vfx_sf_rain_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Slanted pixel-art rainfall streaks with ground splashes"),
        PixelVfxAssetEntry(SF_SHIELD, R.drawable.vfx_sf_shield_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Hexagonal spherical energy barrier dome with deflection flash"),
        PixelVfxAssetEntry(SF_SLASH, R.drawable.vfx_sf_slash_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Sweeping crescent sword slash arc with specular glint and sparks"),
        PixelVfxAssetEntry(SF_SNOW, R.drawable.vfx_sf_snow_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Drifting multi-depth pixel-art snowflakes"),
        PixelVfxAssetEntry(SF_SPARKLE, R.drawable.vfx_sf_sparkle_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Shimmering golden-white star flares and arcane glints"),
        // Time Force signature 16-frame 96x96 RGBA8888 VFX strips
        PixelVfxAssetEntry(TF_CHRONO_SCAN, R.drawable.vfx_tf_chrono_scan_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Time Force digital targeting reticle and temporal scan distortion rings"),
        PixelVfxAssetEntry(TF_CLOCK_STRIKE, R.drawable.vfx_tf_clock_strike_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Signature Time Force glowing pink-magenta clock-face Time Strike finisher"),
        PixelVfxAssetEntry(TF_SABER_SLASH, R.drawable.vfx_tf_saber_slash_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Directional pink-magenta Chrono Saber twin-blade crescent trail"),
        PixelVfxAssetEntry(TF_VECTOR_BLAST, R.drawable.vfx_tf_vector_blast_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "High-velocity directional V5 Vector cannon & Vector Cycle pink plasma blast"),
        // Group D — 14 uploaded multi-frame sprite sheets packed into 16-frame 96x96 RGBA8888 strips
        PixelVfxAssetEntry(GD_BIG_HIT, R.drawable.vfx_gd_big_hit_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Heavy multi-ring impact shockwave and radial burst"),
        PixelVfxAssetEntry(GD_BLOOD_IMPACT, R.drawable.vfx_gd_blood_impact_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Crimson physical hit-splatter burst"),
        PixelVfxAssetEntry(GD_CHARGE, R.drawable.vfx_gd_charge_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Converging energy charge sphere and intake particles"),
        PixelVfxAssetEntry(GD_DITHERED_FIRE, R.drawable.vfx_gd_dithered_fire_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Bayer-dithered pixel-art fire eruption plume"),
        PixelVfxAssetEntry(GD_ELECTRIC_RING, R.drawable.vfx_gd_electric_ring_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Expanding crackling electric lightning ring"),
        PixelVfxAssetEntry(GD_EXPLOSION, R.drawable.vfx_gd_explosion_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Rolling fireball explosion cloud and ember burst"),
        PixelVfxAssetEntry(GD_FIRE_POINT, R.drawable.vfx_gd_fire_point_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Focused pinpoint flame ignition burst"),
        PixelVfxAssetEntry(GD_FIRE_RING, R.drawable.vfx_gd_fire_ring_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Expanding concentric ring of fire"),
        PixelVfxAssetEntry(GD_IMPACT_WHITE, R.drawable.vfx_gd_impact_white_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Crisp white shockwave impact flash"),
        PixelVfxAssetEntry(GD_LIGHTSTREAKS, R.drawable.vfx_gd_lightstreaks_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "High-velocity radial light streaks and speed lines"),
        PixelVfxAssetEntry(GD_STAR_EXPLOSION, R.drawable.vfx_gd_star_explosion_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Nova star explosion burst with sparkling shards"),
        PixelVfxAssetEntry(GD_VORTEX, R.drawable.vfx_gd_vortex_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Swirling dimensional energy vortex"),
        PixelVfxAssetEntry(GD_WAVY_BLUE, R.drawable.vfx_gd_wavy_blue_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Undulating azure wave energy pulse"),
        PixelVfxAssetEntry(GD_WAVY_PURPLE, R.drawable.vfx_gd_wavy_purple_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Undulating violet dark-energy wave pulse"),
        // Alpha & Opaque Effect Families — 15 animated 16-frame 96x96 RGBA8888 sheets
        PixelVfxAssetEntry(AL_CIRCLE_RING, R.drawable.vfx_al_circle_ring_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Expanding concentric shockwave circle rings"),
        PixelVfxAssetEntry(AL_DIRT_SPLATTER, R.drawable.vfx_al_dirt_splatter_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Erupting ground debris and dirt splatter particles"),
        PixelVfxAssetEntry(AL_RADIAL_EFFECT, R.drawable.vfx_al_radial_effect_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Radial speedline and impact burst"),
        PixelVfxAssetEntry(AL_FLAME_PLUME, R.drawable.vfx_al_flame_plume_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Roaring multi-tongue fire and flame plume"),
        PixelVfxAssetEntry(AL_FLARE_LIGHT, R.drawable.vfx_al_flare_light_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Luminous lens flare and radial core glow"),
        PixelVfxAssetEntry(AL_MAGIC_SIGIL, R.drawable.vfx_al_magic_sigil_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Rotating arcane magic sigil and glyph emblem"),
        PixelVfxAssetEntry(AL_MUZZLE_BURST, R.drawable.vfx_al_muzzle_burst_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Directional blaster muzzle flash sequence"),
        PixelVfxAssetEntry(AL_SCORCH_MARK, R.drawable.vfx_al_scorch_mark_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Searing ground scorch and blast crater mark"),
        PixelVfxAssetEntry(AL_SLASH_SCRATCH, R.drawable.vfx_al_slash_scratch_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Crescent blade slash and claw scratch sequence"),
        PixelVfxAssetEntry(AL_SMOKE_CLOUD, R.drawable.vfx_al_smoke_cloud_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Billowing smoke cloud and expanding vapor ring"),
        PixelVfxAssetEntry(AL_SPARK_ARC, R.drawable.vfx_al_spark_arc_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Crackling electric spark and branching lightning arc"),
        PixelVfxAssetEntry(AL_SPOTLIGHT_BEAM, R.drawable.vfx_al_spotlight_beam_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Prism spotlight cone and structured grid light"),
        PixelVfxAssetEntry(AL_STAR_GLINT, R.drawable.vfx_al_star_glint_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Twinkling star burst and specular glint"),
        PixelVfxAssetEntry(AL_TRACE_BEAM, R.drawable.vfx_al_trace_beam_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "High-velocity laser trace beam streak"),
        PixelVfxAssetEntry(AL_TWIRL_VORTEX, R.drawable.vfx_al_twirl_vortex_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Spiraling cyclone twirl and vortex"),
        // Villain Exclusive 16-frame 96x96 RGBA8888 sheets
        PixelVfxAssetEntry(VILLAIN_PUTTY_CLAY, R.drawable.vfx_villain_putty_clay_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Stone-clay boulder fist shatter and lunar dust impact"),
        PixelVfxAssetEntry(VILLAIN_TENGA_FEATHER, R.drawable.vfx_villain_tenga_feather_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Dark obsidian feather flurry and diving talon cleave"),
        PixelVfxAssetEntry(VILLAIN_EYE_OPTIC, R.drawable.vfx_villain_eye_optic_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Floating multi-eye optic laser blast and iris ring"),
        PixelVfxAssetEntry(VILLAIN_SERPENT_VENOM, R.drawable.vfx_villain_serpent_venom_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Venomous cobra arrow splash and toxic bio-lash"),
        PixelVfxAssetEntry(VILLAIN_GOLDAR_SABER, R.drawable.vfx_villain_goldar_saber_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Goldar crescent greatsword cleave and winged shockwave"),
        PixelVfxAssetEntry(VILLAIN_ZEDD_ZSTAFF, R.drawable.vfx_villain_zedd_zstaff_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Lord Zedd jagged crimson Z-lightning bolt and dark sigil"),
        PixelVfxAssetEntry(VILLAIN_SERPENTERA_MAW, R.drawable.vfx_villain_serpentera_maw_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Colossal Serpentera dragon plasma breath annihilation maw"),
        PixelVfxAssetEntry(VILLAIN_SONIC_FLUTE, R.drawable.vfx_villain_sonic_flute_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Pirantishead cascading cyan-cobalt sonic disruption waves"),
        PixelVfxAssetEntry(VILLAIN_SALIGUANA_FLAME, R.drawable.vfx_villain_saliguana_flame_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Saliguana roaring molten flame breath and cinder surge"),
        PixelVfxAssetEntry(VILLAIN_SCORPINA_BOOMERANG, R.drawable.vfx_villain_scorpina_boomerang_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Scorpina spinning crescent boomerang blade and stinger slash"),
        PixelVfxAssetEntry(VILLAIN_TROOBIAN_LASER, R.drawable.vfx_villain_troobian_laser_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Troobian dual plasma carbine bolts and tactical hex lock"),
        PixelVfxAssetEntry(VILLAIN_MORGANA_RIBBON, R.drawable.vfx_villain_morgana_ribbon_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Morgana spiraling magenta-violet ribbon whip and hex seal"),
        PixelVfxAssetEntry(VILLAIN_GRUUMM_SCEPTER, R.drawable.vfx_villain_gruumm_scepter_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Emperor Gruumm cobalt-crimson imperial scepter orbital lance"),
        PixelVfxAssetEntry(VILLAIN_SHATTERED_GRID, R.drawable.vfx_villain_shattered_grid_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Lord Drakkon fractured Morphin crystal shards and Saba-Dragon cleave"),
        PixelVfxAssetEntry(VILLAIN_DARK_BOW, R.drawable.vfx_villain_dark_bow_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Ranger Slayer & Archerina shadow-violet energy arrow snipe"),
        PixelVfxAssetEntry(VILLAIN_PSYCHO_FRENZY, R.drawable.vfx_villain_psycho_frenzy_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Psycho Ranger chaotic crimson-black berserker multi-slash"),
        PixelVfxAssetEntry(VILLAIN_ALCHEMICAL_VOID, R.drawable.vfx_villain_alchemical_void_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Finster-5 bubbling violet alchemy corruption vortex"),
        PixelVfxAssetEntry(VILLAIN_MYSTIC_UNDERWORLD, R.drawable.vfx_villain_mystic_underworld_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Underworld spectral wolf rune slash and necromantic embers"),
        PixelVfxAssetEntry(VILLAIN_MACHINE_COGWORK, R.drawable.vfx_villain_machine_cogwork_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Machine Empire spinning saw-cog strike and capacitor lightning"),
        PixelVfxAssetEntry(VILLAIN_ROYAL_MACHINE, R.drawable.vfx_villain_royal_machine_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "King Mondo Sword of Damocles thunder and Queen Machina royal crest"),
        PixelVfxAssetEntry(VILLAIN_RIFT_SINGULARITY, R.drawable.vfx_villain_rift_singularity_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Rift black-hole gravity tear and dimensional eclipse pulse"),
        PixelVfxAssetEntry(VILLAIN_PHANTOM_SHOGUN, R.drawable.vfx_villain_phantom_shogun_16f, frameWidth = 96, frameHeight = 96, columns = 8, rows = 2, visualArchetype = "Dai Shi phantom beast roar shockwave and shogun claw slash"),
    )

    val byKey: Map<String, PixelVfxAssetEntry> = entries.associateBy { it.assetKey }
    val ALL_ASSET_KEYS: List<String> = entries.map { it.assetKey }
    val GROUP_A_ASSET_KEYS: List<String> = listOf(
        GA_ANIME_IMPACT,
        GA_FORCE_FIELD_DOME,
        GA_ATTACK_DOWN,
        GA_BEAST_CLAW,
        GA_BLAZING_COMBO,
        GA_DEFENSE_DOWN,
        GA_EARTH_SPIKES,
        GA_FIRE_SHIELD,
        GA_GREATSWORD_SWEEP,
        GA_GREEN_HEAL_BURST,
        GA_STUN_CONFUSION,
    )
    val SPRITE_FUSION_ASSET_KEYS: List<String> = listOf(
        SF_BLACK_HOLE,
        SF_BUBBLES,
        SF_EMBERS,
        SF_ENERGY,
        SF_EXPLOSION,
        SF_FALLING_LEAVES,
        SF_FIRE,
        SF_FIREFLIES,
        SF_FOG,
        SF_HEAL,
        SF_HOLY_LIGHT,
        SF_ICE,
        SF_IMPACT,
        SF_LIGHTNING,
        SF_MOVEMENT,
        SF_MUZZLE_FLASH,
        SF_PICKUP,
        SF_POISON,
        SF_POWER_UP,
        SF_RAIN,
        SF_SHIELD,
        SF_SLASH,
        SF_SNOW,
        SF_SPARKLE,
    )
    val TIME_FORCE_ASSET_KEYS: List<String> = listOf(
        TF_CHRONO_SCAN,
        TF_CLOCK_STRIKE,
        TF_SABER_SLASH,
        TF_VECTOR_BLAST,
    )
    val GROUP_D_ASSET_KEYS: List<String> = listOf(
        GD_BIG_HIT,
        GD_BLOOD_IMPACT,
        GD_CHARGE,
        GD_DITHERED_FIRE,
        GD_ELECTRIC_RING,
        GD_EXPLOSION,
        GD_FIRE_POINT,
        GD_FIRE_RING,
        GD_IMPACT_WHITE,
        GD_LIGHTSTREAKS,
        GD_STAR_EXPLOSION,
        GD_VORTEX,
        GD_WAVY_BLUE,
        GD_WAVY_PURPLE,
    )
    val ALPHA_EFFECT_ASSET_KEYS: List<String> = listOf(
        AL_CIRCLE_RING,
        AL_DIRT_SPLATTER,
        AL_RADIAL_EFFECT,
        AL_FLAME_PLUME,
        AL_FLARE_LIGHT,
        AL_MAGIC_SIGIL,
        AL_MUZZLE_BURST,
        AL_SCORCH_MARK,
        AL_SLASH_SCRATCH,
        AL_SMOKE_CLOUD,
        AL_SPARK_ARC,
        AL_SPOTLIGHT_BEAM,
        AL_STAR_GLINT,
        AL_TRACE_BEAM,
        AL_TWIRL_VORTEX,
    )
    val VILLAIN_VFX_ASSET_KEYS: List<String> = listOf(
        VILLAIN_PUTTY_CLAY,
        VILLAIN_TENGA_FEATHER,
        VILLAIN_EYE_OPTIC,
        VILLAIN_SERPENT_VENOM,
        VILLAIN_GOLDAR_SABER,
        VILLAIN_ZEDD_ZSTAFF,
        VILLAIN_SERPENTERA_MAW,
        VILLAIN_SONIC_FLUTE,
        VILLAIN_SALIGUANA_FLAME,
        VILLAIN_SCORPINA_BOOMERANG,
        VILLAIN_TROOBIAN_LASER,
        VILLAIN_MORGANA_RIBBON,
        VILLAIN_GRUUMM_SCEPTER,
        VILLAIN_SHATTERED_GRID,
        VILLAIN_DARK_BOW,
        VILLAIN_PSYCHO_FRENZY,
        VILLAIN_ALCHEMICAL_VOID,
        VILLAIN_MYSTIC_UNDERWORLD,
        VILLAIN_MACHINE_COGWORK,
        VILLAIN_ROYAL_MACHINE,
        VILLAIN_RIFT_SINGULARITY,
        VILLAIN_PHANTOM_SHOGUN,
    )
    val GROUP_B_ASSET_KEYS: List<String> = ALL_ASSET_KEYS -
        GROUP_A_ASSET_KEYS.toSet() -
        SPRITE_FUSION_ASSET_KEYS.toSet() -
        TIME_FORCE_ASSET_KEYS.toSet() -
        GROUP_D_ASSET_KEYS.toSet() -
        ALPHA_EFFECT_ASSET_KEYS.toSet() -
        VILLAIN_VFX_ASSET_KEYS.toSet()

    @Volatile
    private var appContext: Context? = null
    private const val MAX_VFX_SHEET_CACHE_BYTES = 16 * 1024 * 1024 // 16 MB bounded ceiling
    private val sheetCacheLock = Any()
    private val sheetCache = object : android.util.LruCache<String, PixelVfxSpriteSheet>(MAX_VFX_SHEET_CACHE_BYTES) {
        override fun sizeOf(key: String, value: PixelVfxSpriteSheet): Int {
            val bytes = value.bitmap.width.toLong() * value.bitmap.height.toLong() * 4L
            return bytes.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
        }
    }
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
        synchronized(sheetCacheLock) {
            sheetCache.get(assetKey)?.let { return it }
        }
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
                synchronized(sheetCacheLock) {
                    sheetCache.put(assetKey, sheet)
                }
                sheet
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
        synchronized(sheetCacheLock) {
            sheetCache.put(assetKey, sheet)
        }
    }

    fun loadedSheetCount(): Int = synchronized(sheetCacheLock) {
        sheetCache.snapshot().size
    }

    fun clearCache() {
        synchronized(sheetCacheLock) {
            sheetCache.evictAll()
        }
        failedKeys.clear()
    }
}
