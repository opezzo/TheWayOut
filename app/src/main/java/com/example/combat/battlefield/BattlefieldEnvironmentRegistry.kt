package com.example.combat.battlefield

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.model.BattleTowerId
import com.example.model.EndlessArenaKind

/**
 * Audit classification for each existing battlefield environment in Ranger Saga.
 */
enum class BattlefieldReworkClassification {
    RETAIN,
    ADAPT,
    REDESIGN,
}

/**
 * Surface shading and perspective floor pattern matched to each environment's material language.
 */
enum class GroundSurfaceMaterial {
    ASPHALT_GRID,
    METAL_DECK,
    FOUNDRY_GRATE,
    CANYON_ROCK,
    COSMIC_SAND,
    COASTAL_STONE,
    CITADEL_OBSIDIAN,
    VAULT_CONDUIT,
}

/**
 * Animated midground architectural landmarks layered in front of the far backdrop.
 */
enum class MidgroundLandmarkKind {
    CITY_SKYLINE_BEACONS,
    TOWER_PYLONS,
    REACTOR_CONDUITS,
    ZEDD_LIGHTNING_SPIRES,
    FOUNDRY_SMELTERS,
    THRONE_MONOLITHS,
    HIGHWAY_GANTRIES,
    SPEEDWAY_NEON_ARCHES,
    CANYON_MESAS,
    COSMIC_STARS_RINGS,
    COASTAL_LIGHTHOUSE,
    SUBCRAFT_BULKHEADS,
}

/**
 * Restrained foreground/midground atmospheric particle signature per environment.
 */
enum class AtmosphereParticleKind {
    NEON_MOTE,
    SPARK_EMBER,
    ENERGY_STATIC,
    DUST_DRIFT,
    STAR_SHIMMER,
    SEA_MIST,
    STEAM_PLUME,
}

/**
 * Complete dimensional presentation specification for one existing Ranger Saga battlefield.
 * Preserves each environment's recognizable artwork, landmarks, palette, and lighting mood
 * while elevating it into a 5-layer 90s Arcade HD Pixel Art stage with cinematic lighting.
 */
data class BattlefieldEnvironmentSpec(
    val id: String,
    val displayName: String,
    @param:DrawableRes val backdropResId: Int,
    val classification: BattlefieldReworkClassification,
    val classificationSummary: String,
    val horizonFractionStandard: Float,
    val horizonFractionColossal: Float,
    val skyZenithColor: Color,
    val horizonGlowColor: Color,
    val ambientFogColor: Color,
    val rimLightColor: Color,
    val groundNearColor: Color,
    val groundFarColor: Color,
    val groundGridAccent: Color,
    val lightShaftColor: Color,
    val lightShaftAlpha: Float,
    val surfaceMaterial: GroundSurfaceMaterial,
    val landmarkKind: MidgroundLandmarkKind,
    val atmosphereKind: AtmosphereParticleKind,
    val parallaxIntensity: Float = 1.0f,
)

/**
 * Authoritative registry covering EVERY existing battlefield background asset in Ranger Saga.
 * Maps explicit backdrop drawables (e.g., Grid Dungeon rooms) and every combat mode/tower/mission
 * theme cleanly to its dimensional 5-layer environment profile without replacing existing identities.
 */
object BattlefieldEnvironmentRegistry {

    val ANGEL_GROVE_CITYSCAPE = BattlefieldEnvironmentSpec(
        id = "env_angel_grove_cityscape",
        displayName = "Angel Grove Neon Plaza",
        backdropResId = R.drawable.img_pixel_arena_cityscape,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on fighting stage over Angel Grove neon cityscape; parallax skyline beacons, crisp street curb, and shallow fighting-plane asphalt deck.",
        horizonFractionStandard = 0.56f,
        horizonFractionColossal = 0.50f,
        skyZenithColor = Color(0xFF070B18),
        horizonGlowColor = Color(0xFF38BDF8),
        ambientFogColor = Color(0xFF101B36),
        rimLightColor = Color(0xFF22D3EE),
        groundNearColor = Color(0xFF0C1222),
        groundFarColor = Color(0xFF172540),
        groundGridAccent = Color(0xFF38BDF8),
        lightShaftColor = Color(0xFF38BDF8),
        lightShaftAlpha = 0.14f,
        surfaceMaterial = GroundSurfaceMaterial.ASPHALT_GRID,
        landmarkKind = MidgroundLandmarkKind.CITY_SKYLINE_BEACONS,
        atmosphereKind = AtmosphereParticleKind.NEON_MOTE,
        parallaxIntensity = 1.0f,
    )

    val TOWER_STANDARD_SPIRE = BattlefieldEnvironmentSpec(
        id = "env_tower_standard_spire",
        displayName = "Battle Tower Command Spire",
        backdropResId = R.drawable.img_tower_bg_standard,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on command spire deck preserving Standard Tower / Aquitar art with flanking energy pylons and brushed steel fighting floor.",
        horizonFractionStandard = 0.56f,
        horizonFractionColossal = 0.50f,
        skyZenithColor = Color(0xFF081020),
        horizonGlowColor = Color(0xFF22D3EE),
        ambientFogColor = Color(0xFF0F2238),
        rimLightColor = Color(0xFF60A5FA),
        groundNearColor = Color(0xFF0B1322),
        groundFarColor = Color(0xFF172A46),
        groundGridAccent = Color(0xFF60A5FA),
        lightShaftColor = Color(0xFF38BDF8),
        lightShaftAlpha = 0.15f,
        surfaceMaterial = GroundSurfaceMaterial.METAL_DECK,
        landmarkKind = MidgroundLandmarkKind.TOWER_PYLONS,
        atmosphereKind = AtmosphereParticleKind.ENERGY_STATIC,
        parallaxIntensity = 0.95f,
    )

    val TOWER_ADVANCED_ABYSS = BattlefieldEnvironmentSpec(
        id = "env_tower_advanced_abyss",
        displayName = "Advanced Tower Reactor Deck",
        backdropResId = R.drawable.img_tower_bg_advanced,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on reactor fighting stage preserving Advanced Tower / Aquitar Abyss art with pulsing plasma conduits and violet-cyan rim lighting.",
        horizonFractionStandard = 0.55f,
        horizonFractionColossal = 0.49f,
        skyZenithColor = Color(0xFF0B071C),
        horizonGlowColor = Color(0xFFA855F7),
        ambientFogColor = Color(0xFF1D1038),
        rimLightColor = Color(0xFFC084FC),
        groundNearColor = Color(0xFF0F0B1E),
        groundFarColor = Color(0xFF231642),
        groundGridAccent = Color(0xFFC084FC),
        lightShaftColor = Color(0xFFA855F7),
        lightShaftAlpha = 0.16f,
        surfaceMaterial = GroundSurfaceMaterial.METAL_DECK,
        landmarkKind = MidgroundLandmarkKind.REACTOR_CONDUITS,
        atmosphereKind = AtmosphereParticleKind.ENERGY_STATIC,
        parallaxIntensity = 1.0f,
    )

    val TOWER_EXPERT_ZEDD_CITADEL = BattlefieldEnvironmentSpec(
        id = "env_tower_expert_zedd_citadel",
        displayName = "Lord Zedd's Crimson Citadel",
        backdropResId = R.drawable.img_tower_bg_expert_zedd,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on crimson citadel fighting stage with upright lightning spires, dark obsidian altar floor, and dramatic storm embers.",
        horizonFractionStandard = 0.55f,
        horizonFractionColossal = 0.49f,
        skyZenithColor = Color(0xFF14050A),
        horizonGlowColor = Color(0xFFEF4444),
        ambientFogColor = Color(0xFF2D0A14),
        rimLightColor = Color(0xFFF59E0B),
        groundNearColor = Color(0xFF13080D),
        groundFarColor = Color(0xFF2B0E18),
        groundGridAccent = Color(0xFFEF4444),
        lightShaftColor = Color(0xFFF97316),
        lightShaftAlpha = 0.17f,
        surfaceMaterial = GroundSurfaceMaterial.CITADEL_OBSIDIAN,
        landmarkKind = MidgroundLandmarkKind.ZEDD_LIGHTNING_SPIRES,
        atmosphereKind = AtmosphereParticleKind.SPARK_EMBER,
        parallaxIntensity = 1.05f,
    )

    val MOON_FOUNDRY_DECK = BattlefieldEnvironmentSpec(
        id = "env_moon_foundry_deck",
        displayName = "Machine Moon Base Foundry",
        backdropResId = R.drawable.img_dungeon_moon_foundry,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Machine Moon Foundry fighting deck preserving dungeon identity with smelter furnaces, industrial grate floor, and forge embers.",
        horizonFractionStandard = 0.58f,
        horizonFractionColossal = 0.52f,
        skyZenithColor = Color(0xFF120B0A),
        horizonGlowColor = Color(0xFFF97316),
        ambientFogColor = Color(0xFF291610),
        rimLightColor = Color(0xFFFB923C),
        groundNearColor = Color(0xFF120E10),
        groundFarColor = Color(0xFF261C1B),
        groundGridAccent = Color(0xFFF97316),
        lightShaftColor = Color(0xFFFB923C),
        lightShaftAlpha = 0.15f,
        surfaceMaterial = GroundSurfaceMaterial.FOUNDRY_GRATE,
        landmarkKind = MidgroundLandmarkKind.FOUNDRY_SMELTERS,
        atmosphereKind = AtmosphereParticleKind.SPARK_EMBER,
        parallaxIntensity = 0.90f,
    )

    val MOON_THRONE_SANCTUM = BattlefieldEnvironmentSpec(
        id = "env_moon_throne_sanctum",
        displayName = "Machine Empire Throne Sanctum",
        backdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Machine Empire Throne Sanctum stage with imperial energy monoliths, polished obsidian fighting deck, and gold-crimson throne shafts.",
        horizonFractionStandard = 0.57f,
        horizonFractionColossal = 0.51f,
        skyZenithColor = Color(0xFF110714),
        horizonGlowColor = Color(0xFFFACC15),
        ambientFogColor = Color(0xFF271029),
        rimLightColor = Color(0xFFFACC15),
        groundNearColor = Color(0xFF120B17),
        groundFarColor = Color(0xFF241630),
        groundGridAccent = Color(0xFFFACC15),
        lightShaftColor = Color(0xFFFACC15),
        lightShaftAlpha = 0.16f,
        surfaceMaterial = GroundSurfaceMaterial.CITADEL_OBSIDIAN,
        landmarkKind = MidgroundLandmarkKind.THRONE_MONOLITHS,
        atmosphereKind = AtmosphereParticleKind.ENERGY_STATIC,
        parallaxIntensity = 0.92f,
    )

    val MOON_BASE_APPROACH = BattlefieldEnvironmentSpec(
        id = "env_moon_base_approach",
        displayName = "Machine Moon Exterior Catwalk",
        backdropResId = R.drawable.img_dungeon_blade_machine_moon_base,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Machine Moon exterior catwalk stage with upright beacon towers, riveted steel fighting deck, and lunar dust drift.",
        horizonFractionStandard = 0.56f,
        horizonFractionColossal = 0.50f,
        skyZenithColor = Color(0xFF070A16),
        horizonGlowColor = Color(0xFF60A5FA),
        ambientFogColor = Color(0xFF131C30),
        rimLightColor = Color(0xFF93C5FD),
        groundNearColor = Color(0xFF0E131F),
        groundFarColor = Color(0xFF1D273B),
        groundGridAccent = Color(0xFF60A5FA),
        lightShaftColor = Color(0xFF60A5FA),
        lightShaftAlpha = 0.13f,
        surfaceMaterial = GroundSurfaceMaterial.METAL_DECK,
        landmarkKind = MidgroundLandmarkKind.TOWER_PYLONS,
        atmosphereKind = AtmosphereParticleKind.DUST_DRIFT,
        parallaxIntensity = 1.0f,
    )

    val ANGEL_GROVE_HIGHWAY = BattlefieldEnvironmentSpec(
        id = "env_angel_grove_highway",
        displayName = "Angel Grove Coastal Highway",
        backdropResId = R.drawable.img_expedition_bg_angel_grove_highway,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Angel Grove Highway fighting stage with overhead gantries, coastal parapet curb, asphalt lane slab, and warm dusk sunbeams.",
        horizonFractionStandard = 0.58f,
        horizonFractionColossal = 0.52f,
        skyZenithColor = Color(0xFF0B1328),
        horizonGlowColor = Color(0xFFF59E0B),
        ambientFogColor = Color(0xFF20223B),
        rimLightColor = Color(0xFFFBBF24),
        groundNearColor = Color(0xFF141824),
        groundFarColor = Color(0xFF262A3C),
        groundGridAccent = Color(0xFFFBBF24),
        lightShaftColor = Color(0xFFF59E0B),
        lightShaftAlpha = 0.15f,
        surfaceMaterial = GroundSurfaceMaterial.ASPHALT_GRID,
        landmarkKind = MidgroundLandmarkKind.HIGHWAY_GANTRIES,
        atmosphereKind = AtmosphereParticleKind.DUST_DRIFT,
        parallaxIntensity = 1.05f,
    )

    val TURBO_SPEEDWAY = BattlefieldEnvironmentSpec(
        id = "env_turbo_speedway",
        displayName = "Turbo Neon Speedway",
        backdropResId = R.drawable.img_expedition_bg_turbo_speedway,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Turbo Neon Speedway stage with illuminated circuit arches, crisp track curb, and kinetic neon motes.",
        horizonFractionStandard = 0.57f,
        horizonFractionColossal = 0.51f,
        skyZenithColor = Color(0xFF090D1E),
        horizonGlowColor = Color(0xFFEF4444),
        ambientFogColor = Color(0xFF1A1533),
        rimLightColor = Color(0xFF38BDF8),
        groundNearColor = Color(0xFF101321),
        groundFarColor = Color(0xFF1F223A),
        groundGridAccent = Color(0xFFEF4444),
        lightShaftColor = Color(0xFF38BDF8),
        lightShaftAlpha = 0.16f,
        surfaceMaterial = GroundSurfaceMaterial.ASPHALT_GRID,
        landmarkKind = MidgroundLandmarkKind.SPEEDWAY_NEON_ARCHES,
        atmosphereKind = AtmosphereParticleKind.NEON_MOTE,
        parallaxIntensity = 1.10f,
    )

    val MOUNTAIN_CANYON = BattlefieldEnvironmentSpec(
        id = "env_mountain_canyon",
        displayName = "Command Center Quarry Canyon",
        backdropResId = R.drawable.img_expedition_bg_mountain_canyon,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on quarry canyon fighting stage with layered mesa ridges, rugged rocky strata floor, and sun-lit canyon dust.",
        horizonFractionStandard = 0.58f,
        horizonFractionColossal = 0.52f,
        skyZenithColor = Color(0xFF121524),
        horizonGlowColor = Color(0xFFEA580C),
        ambientFogColor = Color(0xFF2C1E1A),
        rimLightColor = Color(0xFFFB923C),
        groundNearColor = Color(0xFF1B1412),
        groundFarColor = Color(0xFF33241E),
        groundGridAccent = Color(0xFFF59E0B),
        lightShaftColor = Color(0xFFFDBA74),
        lightShaftAlpha = 0.15f,
        surfaceMaterial = GroundSurfaceMaterial.CANYON_ROCK,
        landmarkKind = MidgroundLandmarkKind.CANYON_MESAS,
        atmosphereKind = AtmosphereParticleKind.DUST_DRIFT,
        parallaxIntensity = 1.0f,
    )

    val DESERT_FOUNDRY = BattlefieldEnvironmentSpec(
        id = "env_desert_foundry",
        displayName = "Scorched Desert Foundry",
        backdropResId = R.drawable.img_expedition_bg_desert_foundry,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Desert Foundry fighting stage with industrial chimneys, riveted floor grates, and drifting embers.",
        horizonFractionStandard = 0.57f,
        horizonFractionColossal = 0.51f,
        skyZenithColor = Color(0xFF170D0A),
        horizonGlowColor = Color(0xFFF97316),
        ambientFogColor = Color(0xFF311B12),
        rimLightColor = Color(0xFFFBBF24),
        groundNearColor = Color(0xFF1A120E),
        groundFarColor = Color(0xFF342218),
        groundGridAccent = Color(0xFFF97316),
        lightShaftColor = Color(0xFFF59E0B),
        lightShaftAlpha = 0.16f,
        surfaceMaterial = GroundSurfaceMaterial.FOUNDRY_GRATE,
        landmarkKind = MidgroundLandmarkKind.FOUNDRY_SMELTERS,
        atmosphereKind = AtmosphereParticleKind.SPARK_EMBER,
        parallaxIntensity = 0.98f,
    )

    val STARLIGHT_DUNES = BattlefieldEnvironmentSpec(
        id = "env_starlight_dunes",
        displayName = "Starlight Cosmic Dunes",
        backdropResId = R.drawable.img_expedition_bg_starlight_dunes,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Starlight Dunes / Galaxy Stratoforce stage with celestial horizon rings, shimmering dune plane, and starlight motes.",
        horizonFractionStandard = 0.55f,
        horizonFractionColossal = 0.49f,
        skyZenithColor = Color(0xFF06091B),
        horizonGlowColor = Color(0xFF6366F1),
        ambientFogColor = Color(0xFF15193C),
        rimLightColor = Color(0xFF67E8F9),
        groundNearColor = Color(0xFF0D1126),
        groundFarColor = Color(0xFF1E254D),
        groundGridAccent = Color(0xFF818CF8),
        lightShaftColor = Color(0xFF67E8F9),
        lightShaftAlpha = 0.14f,
        surfaceMaterial = GroundSurfaceMaterial.COSMIC_SAND,
        landmarkKind = MidgroundLandmarkKind.COSMIC_STARS_RINGS,
        atmosphereKind = AtmosphereParticleKind.STAR_SHIMMER,
        parallaxIntensity = 1.05f,
    )

    val COASTAL_WIND_CLIFFS = BattlefieldEnvironmentSpec(
        id = "env_coastal_wind_cliffs",
        displayName = "Coastal Wind Cliffs",
        backdropResId = R.drawable.img_expedition_bg_coastal_wind_cliffs,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Coastal Wind Cliffs stage with sweeping lighthouse beam, weathered cliffside stone ledge, and drifting sea mist.",
        horizonFractionStandard = 0.57f,
        horizonFractionColossal = 0.51f,
        skyZenithColor = Color(0xFF081420),
        horizonGlowColor = Color(0xFF14B8A6),
        ambientFogColor = Color(0xFF132C3B),
        rimLightColor = Color(0xFF5EEAD4),
        groundNearColor = Color(0xFF101C24),
        groundFarColor = Color(0xFF1D3442),
        groundGridAccent = Color(0xFF2DD4BF),
        lightShaftColor = Color(0xFF5EEAD4),
        lightShaftAlpha = 0.14f,
        surfaceMaterial = GroundSurfaceMaterial.COASTAL_STONE,
        landmarkKind = MidgroundLandmarkKind.COASTAL_LIGHTHOUSE,
        atmosphereKind = AtmosphereParticleKind.SEA_MIST,
        parallaxIntensity = 1.02f,
    )

    val SUBCRAFT_VAULT = BattlefieldEnvironmentSpec(
        id = "env_subcraft_vault",
        displayName = "Subcraft Hydro Vault",
        backdropResId = R.drawable.img_expedition_bg_subcraft_vault,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Straight-on Subcraft Vault fighting stage with reinforced bulkhead ribs, hydro conduit floor slab, and rising pressurized steam.",
        horizonFractionStandard = 0.58f,
        horizonFractionColossal = 0.52f,
        skyZenithColor = Color(0xFF06131C),
        horizonGlowColor = Color(0xFF0EA5E9),
        ambientFogColor = Color(0xFF0D2638),
        rimLightColor = Color(0xFF38BDF8),
        groundNearColor = Color(0xFF091520),
        groundFarColor = Color(0xFF132D42),
        groundGridAccent = Color(0xFF0EA5E9),
        lightShaftColor = Color(0xFF38BDF8),
        lightShaftAlpha = 0.15f,
        surfaceMaterial = GroundSurfaceMaterial.VAULT_CONDUIT,
        landmarkKind = MidgroundLandmarkKind.SUBCRAFT_BULKHEADS,
        atmosphereKind = AtmosphereParticleKind.STEAM_PLUME,
        parallaxIntensity = 0.90f,
    )

    /**
     * Complete ordered inventory of every existing battlefield environment in the codebase.
     */
    val allEnvironments: List<BattlefieldEnvironmentSpec> = listOf(
        ANGEL_GROVE_CITYSCAPE,
        TOWER_STANDARD_SPIRE,
        TOWER_ADVANCED_ABYSS,
        TOWER_EXPERT_ZEDD_CITADEL,
        MOON_FOUNDRY_DECK,
        MOON_THRONE_SANCTUM,
        MOON_BASE_APPROACH,
        ANGEL_GROVE_HIGHWAY,
        TURBO_SPEEDWAY,
        MOUNTAIN_CANYON,
        DESERT_FOUNDRY,
        STARLIGHT_DUNES,
        COASTAL_WIND_CLIFFS,
        SUBCRAFT_VAULT,
    )

    private val byDrawableRes: Map<Int, BattlefieldEnvironmentSpec> =
        allEnvironments.associateBy { it.backdropResId }

    private val byId: Map<String, BattlefieldEnvironmentSpec> =
        allEnvironments.associateBy { it.id }

    fun specForDrawableRes(@DrawableRes resId: Int): BattlefieldEnvironmentSpec =
        byDrawableRes[resId] ?: ANGEL_GROVE_CITYSCAPE

    fun specForId(id: String): BattlefieldEnvironmentSpec? = byId[id]

    /**
     * Resolves the authoritative battlefield environment for any active [BattleState].
     * Priority:
     * 1. Explicit [BattleState.customBackdropResId] (e.g., Grid Dungeon room backdrops or curated overrides)
     * 2. Mode-specific authentic environment (Battle Tower spires, Endless Arena, Clan Raid, PvP)
     * 3. Thematic mission/operation title matching against existing environment collection
     * 4. Iconic Angel Grove Neon Plaza fallback
     */
    fun resolveForBattleState(state: BattleState): BattlefieldEnvironmentSpec {
        val explicitRes = state.customBackdropResId
        if (explicitRes != null) {
            return specForDrawableRes(explicitRes)
        }

        if (state.mode == BattleMode.BATTLE_TOWER) {
            return when (state.towerId) {
                BattleTowerId.STANDARD, BattleTowerId.AQUITAR_RED_SPIRE -> TOWER_STANDARD_SPIRE
                BattleTowerId.ADVANCED, BattleTowerId.AQUITAR_BLACK_ABYSS -> TOWER_ADVANCED_ABYSS
                BattleTowerId.EXPERT_LORD_ZEDD -> TOWER_EXPERT_ZEDD_CITADEL
                BattleTowerId.GALAXY_STRATOFORCE, BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> STARLIGHT_DUNES
                null -> TOWER_STANDARD_SPIRE
            }
        }

        if (state.endlessArenaKind != null) {
            return when (state.endlessArenaKind) {
                EndlessArenaKind.SOLO -> TOWER_EXPERT_ZEDD_CITADEL
                EndlessArenaKind.THREE_RANGER -> ANGEL_GROVE_CITYSCAPE
            }
        }

        if (state.mode == BattleMode.CLAN_RAID) {
            return TOWER_EXPERT_ZEDD_CITADEL
        }

        if (state.mode == BattleMode.PVP) {
            return ANGEL_GROVE_CITYSCAPE
        }

        val lowerTitle = state.title.lowercase()
        return when {
            lowerTitle.contains("zedd") || lowerTitle.contains("citadel") || lowerTitle.contains("palace") ||
                lowerTitle.contains("dark fortress") || lowerTitle.contains("drakkon") -> TOWER_EXPERT_ZEDD_CITADEL
            lowerTitle.contains("throne") || lowerTitle.contains("sanctum") || lowerTitle.contains("emperor") -> MOON_THRONE_SANCTUM
            lowerTitle.contains("moon") || lowerTitle.contains("machine empire") -> MOON_FOUNDRY_DECK
            lowerTitle.contains("turbo") || lowerTitle.contains("speedway") || lowerTitle.contains("race") -> TURBO_SPEEDWAY
            lowerTitle.contains("highway") || lowerTitle.contains("freeway") || lowerTitle.contains("overpass") -> ANGEL_GROVE_HIGHWAY
            lowerTitle.contains("canyon") || lowerTitle.contains("quarry") || lowerTitle.contains("mountain") ||
                lowerTitle.contains("ridge") || lowerTitle.contains("command center") -> MOUNTAIN_CANYON
            lowerTitle.contains("foundry") || lowerTitle.contains("desert") || lowerTitle.contains("volcan") ||
                lowerTitle.contains("dino") || lowerTitle.contains("forge") -> DESERT_FOUNDRY
            lowerTitle.contains("space") || lowerTitle.contains("galaxy") || lowerTitle.contains("star") ||
                lowerTitle.contains("cosmic") || lowerTitle.contains("astro") || lowerTitle.contains("orbit") -> STARLIGHT_DUNES
            lowerTitle.contains("coast") || lowerTitle.contains("cliff") || lowerTitle.contains("harbor") ||
                lowerTitle.contains("ninja") || lowerTitle.contains("wind") || lowerTitle.contains("ocean") ||
                lowerTitle.contains("aquitar") -> COASTAL_WIND_CLIFFS
            lowerTitle.contains("vault") || lowerTitle.contains("subcraft") || lowerTitle.contains("bunker") ||
                lowerTitle.contains("hydro") || lowerTitle.contains("underwater") || lowerTitle.contains("reactor") -> SUBCRAFT_VAULT
            state.mode == BattleMode.SPECIAL_OPS -> TOWER_ADVANCED_ABYSS
            else -> ANGEL_GROVE_CITYSCAPE
        }
    }
}
