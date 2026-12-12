package com.example.ui.hd2d

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.model.GameCatalog
import com.example.model.RangerDef
import com.example.model.RangerSeason
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow

/**
 * Distinct pixel-art helmet geometry templates used by both the HD-2D Helmet Cards
 * and the HD-2D Battle Sprites. Future Rangers automatically inherit an appropriate
 * style from their season or can specify a custom override.
 */
enum class Hd2dHelmetStyle {
    TYRANNO_CROWN,
    DRAGON_CREST,
    DINO_TYRANNO,
    DINO_BRACHIO,
    SPD_PATROL,
    SPD_SHADOW,
    NINJA_HAWK,
    NINJA_BEETLE,
    MYSTIC_PHOENIX,
    SOLARIS_SUN,
    ASTRO_SPACE,
    NINJOR_TEMPLE,
    TRICERA_HORNS,
    PTERA_CREST,
    SPD_ENFORCER,
    NINJA_LION,
    MYSTIC_MINOTAUR,
    ASTRO_RED_VISOR,
    WHITE_TIGER,
    DINO_DRAGO,
    SPD_RECON,
    NINJA_SAMURAI,
    MYSTIC_MERMAID,
    ASTRO_LUNAR,
    ASTRO_SILVER,
    ALIEN_WHITE_CRANE,
    ALIEN_RED_APE,
    ALIEN_BLUE_WOLF,
    ALIEN_YELLOW_BEAR,
    ALIEN_BLACK_FROG,
    JUNGLE_WOLF,
    ZEO_GOLD,
    MMPR_PTERA,
    TURBO_RED_LIGHTNING,
    TURBO_BLUE_BLASTER,
    TURBO_GREEN_THUNDER,
    TURBO_YELLOW_STAR,
    TURBO_PINK_CHASER,
    CENTURION_VISOR,
    NINJA_WATER_DOLPHIN,
    NINJA_THUNDER_CRIMSON_BEETLE,
    ZEO_AURIC,
    TURTLE_CARAPACE,
    DAIRANGER_RYU,
    ASTRO_YELLOW,
    ASTRO_PINK,
    LOST_GALAXY_GREEN,
    LOST_GALAXY_PHOENIX,
    TITANIUM_VISOR,
    OVERDRIVE_BLUE_HELMET,
    TIME_FORCE_PINK,
    PHANTOM_ELTARIAN,
    MAGNA_DEFENDER_TAURUS,
}

enum class Hd2dChestStyle {
    MMPR_DIAMOND,
    DRAGON_SHIELD,
    DINO_CHEVRON,
    SPD_BADGE,
    SHADOW_CHEST,
    NINJA_SASH,
    MYSTIC_RUNE,
    SOLARIS_PLATE,
    IN_SPACE_STRIPES,
    NINJOR_ARMOR,
    WHITE_TIGER_SHIELD,
    SAMURAI_SHIELD,
    SILVER_SPACE_ARMOR,
    AQUITIAN_SHINOBI,
    JUNGLE_WOLF_GI,
    ZEO_KING_SHIELD,
    TURTLE_CARAPACE_SHIELD,
    TURBO_CHEVRON,
    CENTURION_ARMOR,
    TIME_FORCE_ARROW,
}

enum class Hd2dCapeStyle {
    NONE,
    NINJA_SCARF,
    MYSTIC_CAPE,
    SOLARIS_CAPE,
}

enum class Hd2dWeaponStyle {
    POWER_SWORD,
    DRAGON_DAGGER,
    TYRANNO_STAFF,
    BRACHIO_STAFF,
    DELTA_BLASTER,
    SHADOW_SABER,
    NINJA_KATANA,
    THUNDER_STAFF,
    MAGI_STAFF,
    SOLARIS_LASER,
    ASTRO_AXE,
    TEMPLE_NINJA_SWORD,
    POWER_LANCE,
    PTERA_GRIPS,
    DELTA_BATON,
    LION_HAMMER,
    MAGI_AXE,
    SPIRAL_SABER,
    SABA_SABER,
    DRAGO_SWORD,
    SAMURAI_SABER,
    LUNAR_LANCE,
    SILVERIZER,
    AQUITIAN_SABER,
    AQUITIAN_LASER,
    DELTA_SCANNER_BLASTER,
    MERMAID_HYDRO_STAFF,
    AQUITIAN_APE_KATANA,
    AQUITIAN_BEAR_GAUNTLET,
    AQUITIAN_FROG_KUNAI,
    WOLF_MORPHER_CLAW,
    GOLDEN_POWER_STAFF,
    POWER_BOW,
    TURBO_LIGHTNING_SWORD,
    TURBO_HAND_BLASTERS,
    TURBO_THUNDER_CANNON,
    TURBO_STAR_CHARGERS,
    TURBO_WIND_FIRE,
    CENTURION_SYNERGIZER,
    HAWK_BLASTER,
    SONIC_FIN,
    CRIMSON_BLASTER,
    SWORD_OF_AURIC,
    HERMES_SHIELD,
    STAR_SWORD_DAIREN_ROD,
    STAR_SLINGER,
    SATELLITE_STUNNER,
    QUASAR_SABER,
    PHOENIX_QUASAR_SABER,
    TITANIUM_LASER,
    DRIVE_DEFENDER,
    CHRONO_SABERS,
    V5_VECTOR_WEAPON,
    PHANTOM_NAVIGATOR,
    MAGNA_BLASTER,
}

enum class Hd2dVictoryPoseVariant {
    LEADER_SALUTE,
    GUARD_STANCE,
    BLASTER_AIM_HIGH,
    POLEARM_PLANT,
    DUAL_STRIKE,
    MARTIAL_CREST,
}

enum class Hd2dWeaponChoreography {
    SWORD_CLEAVE,
    LANCE_THRUST,
    BLASTER_AIM,
    DAGGER_SPIN,
    HAMMER_SLAM,
    STAFF_CHANNEL,
}

enum class Hd2dRangerAnimPose {
    IDLE,
    SELECTED,
    ATTACK_MELEE,
    ATTACK_RANGED,
    ATTACK_SPECIAL,
    ATTACK_SUPPORT,
    HIT,
    VICTORY,
    DEFEAT,
}

fun Hd2dWeaponStyle.choreography(): Hd2dWeaponChoreography = when (this) {
    Hd2dWeaponStyle.POWER_LANCE,
    Hd2dWeaponStyle.LUNAR_LANCE,
    -> Hd2dWeaponChoreography.LANCE_THRUST

    Hd2dWeaponStyle.DELTA_BLASTER,
    Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
    Hd2dWeaponStyle.SOLARIS_LASER,
    Hd2dWeaponStyle.SILVERIZER,
    Hd2dWeaponStyle.AQUITIAN_LASER,
    Hd2dWeaponStyle.POWER_BOW,
    Hd2dWeaponStyle.TURBO_HAND_BLASTERS,
    Hd2dWeaponStyle.TURBO_THUNDER_CANNON,
    Hd2dWeaponStyle.TURBO_WIND_FIRE,
    Hd2dWeaponStyle.CENTURION_SYNERGIZER,
    Hd2dWeaponStyle.HAWK_BLASTER,
    Hd2dWeaponStyle.SONIC_FIN,
    Hd2dWeaponStyle.CRIMSON_BLASTER,
    Hd2dWeaponStyle.STAR_SLINGER,
    Hd2dWeaponStyle.SATELLITE_STUNNER,
    Hd2dWeaponStyle.TITANIUM_LASER,
    Hd2dWeaponStyle.V5_VECTOR_WEAPON,
    Hd2dWeaponStyle.PHANTOM_NAVIGATOR,
    Hd2dWeaponStyle.MAGNA_BLASTER,
    -> Hd2dWeaponChoreography.BLASTER_AIM

    Hd2dWeaponStyle.DRAGON_DAGGER,
    Hd2dWeaponStyle.PTERA_GRIPS,
    Hd2dWeaponStyle.DELTA_BATON,
    Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI,
    Hd2dWeaponStyle.CHRONO_SABERS,
    -> Hd2dWeaponChoreography.DAGGER_SPIN

    Hd2dWeaponStyle.ASTRO_AXE,
    Hd2dWeaponStyle.LION_HAMMER,
    Hd2dWeaponStyle.MAGI_AXE,
    Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET,
    Hd2dWeaponStyle.TURBO_STAR_CHARGERS,
    -> Hd2dWeaponChoreography.HAMMER_SLAM

    Hd2dWeaponStyle.TYRANNO_STAFF,
    Hd2dWeaponStyle.BRACHIO_STAFF,
    Hd2dWeaponStyle.THUNDER_STAFF,
    Hd2dWeaponStyle.MAGI_STAFF,
    Hd2dWeaponStyle.MERMAID_HYDRO_STAFF,
    Hd2dWeaponStyle.GOLDEN_POWER_STAFF,
    -> Hd2dWeaponChoreography.STAFF_CHANNEL

    else -> Hd2dWeaponChoreography.SWORD_CLEAVE
}

/**
 * Multi-tone pixel-art shading ramp + HD-2D volumetric lighting colors for any Ranger.
 */
data class Hd2dColorPalette(
    val highlight: Color,
    val base: Color,
    val midShadow: Color,
    val deepShadow: Color,
    val outline: Color,
    val trim: Color,
    val trimHighlight: Color,
    val visorDark: Color,
    val visorMid: Color,
    val visorGlint: Color,
    val mouthSilver: Color,
    val mouthShadow: Color,
    val weaponBlade: Color,
    val weaponGlow: Color,
    val bloomAccent: Color,
)

data class Hd2dRangerVisualSpec(
    val rangerId: String,
    val helmetStyle: Hd2dHelmetStyle,
    val chestStyle: Hd2dChestStyle,
    val capeStyle: Hd2dCapeStyle,
    val weaponStyle: Hd2dWeaponStyle,
    val palette: Hd2dColorPalette,
    val suitFormId: String? = null,
    val isMetallic: Boolean = false,
    val hasShoulderSpikes: Boolean = false,
    val hasDragonArmorCuffs: Boolean = false,
    val hasSwatTacticalVest: Boolean = false,
    val hasWhiteTigerTrim: Boolean = false,
    val hasSovereignAura: Boolean = false,
    val hasWolfSpiritAura: Boolean = false,
)

/**
 * Generates an authentic Option B (Classic 90s Arcade Chibi) 3-step cel-pixel color ramp
 * with vibrant saturated CPS-2/Neo Geo contrast, bold ink-black outlines, and a punchy
 * electric-cyan arcade visor slash.
 */
fun buildHd2dPalette(
    baseSuit: Color,
    trimColor: Color = Color.White,
    visorColor: Color = Color(0xFF0A1220),
    weaponGlow: Color = MorphinGold,
    bloomAccent: Color = baseSuit,
): Hd2dColorPalette {
    val isDarkSuit = (baseSuit.red * 0.299f + baseSuit.green * 0.587f + baseSuit.blue * 0.114f) < 0.22f
    val highlight = if (isDarkSuit) {
        lerp(baseSuit, Color(0xFF8AA4C2), 0.50f)
    } else {
        lerp(baseSuit, Color.White, 0.40f)
    }
    val midShadow = if (isDarkSuit) {
        lerp(baseSuit, Color(0xFF070910), 0.45f)
    } else {
        lerp(baseSuit, Color(0xFF0E1220), 0.36f)
    }
    val deepShadow = lerp(baseSuit, Color(0xFF05070D), 0.68f)

    return Hd2dColorPalette(
        highlight = highlight,
        base = baseSuit,
        midShadow = midShadow,
        deepShadow = deepShadow,
        outline = Color(0xFF06080E),
        trim = trimColor,
        trimHighlight = lerp(trimColor, Color.White, 0.52f),
        visorDark = lerp(visorColor, Color(0xFF04070D), 0.52f),
        visorMid = lerp(visorColor, Color(0xFF1E4C78), 0.45f),
        visorGlint = Color(0xFF38F6FF),
        mouthSilver = Color(0xFFE6EEF6),
        mouthShadow = Color(0xFF7D8FA6),
        weaponBlade = Color(0xFFF4FAFF),
        weaponGlow = weaponGlow,
        bloomAccent = bloomAccent,
    )
}

/**
 * Centralized HD-2D style registry for all current Rangers with deterministic,
 * season-aware automatic derivation for any future Rangers added to [GameCatalog].
 */
object Hd2dRangerRegistry {

    private val explicitSpecs: Map<String, Hd2dRangerVisualSpec> = mapOf(
        "mmpr_red" to Hd2dRangerVisualSpec(
            rangerId = "mmpr_red",
            helmetStyle = Hd2dHelmetStyle.TYRANNO_CROWN,
            chestStyle = Hd2dChestStyle.MMPR_DIAMOND,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.POWER_SWORD,
            palette = buildHd2dPalette(
                baseSuit = RangerCrimson,
                trimColor = Color.White,
                visorColor = Color(0xFF101820),
                weaponGlow = MorphinGold,
                bloomAccent = RangerCrimson,
            ),
        ),
        "mmpr_green" to Hd2dRangerVisualSpec(
            rangerId = "mmpr_green",
            helmetStyle = Hd2dHelmetStyle.DRAGON_CREST,
            chestStyle = Hd2dChestStyle.DRAGON_SHIELD,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.DRAGON_DAGGER,
            palette = buildHd2dPalette(
                baseSuit = DragonEmerald,
                trimColor = MorphinGold,
                visorColor = Color(0xFF0E1B16),
                weaponGlow = MorphinGold,
                bloomAccent = DragonEmerald,
            ),
        ),
        "dino_red" to Hd2dRangerVisualSpec(
            rangerId = "dino_red",
            helmetStyle = Hd2dHelmetStyle.DINO_TYRANNO,
            chestStyle = Hd2dChestStyle.DINO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.TYRANNO_STAFF,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD62828),
                trimColor = Color.White,
                visorColor = Color(0xFF121822),
                weaponGlow = Color(0xFFFF9800),
                bloomAccent = Color(0xFFD62828),
            ),
        ),
        "dino_black" to Hd2dRangerVisualSpec(
            rangerId = "dino_black",
            helmetStyle = Hd2dHelmetStyle.DINO_BRACHIO,
            chestStyle = Hd2dChestStyle.DINO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.BRACHIO_STAFF,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF232833),
                trimColor = MorphinGold,
                visorColor = Color(0xFF11161F),
                weaponGlow = MorphinGold,
                bloomAccent = MorphinGold,
            ),
        ),
        "spd_red" to Hd2dRangerVisualSpec(
            rangerId = "spd_red",
            helmetStyle = Hd2dHelmetStyle.SPD_PATROL,
            chestStyle = Hd2dChestStyle.SPD_BADGE,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.DELTA_BLASTER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFE53935),
                trimColor = Color(0xFFDCE7F2),
                visorColor = Color(0xFF0E1A2A),
                weaponGlow = CyberCyan,
                bloomAccent = Color(0xFFE53935),
            ),
        ),
        "spd_shadow" to Hd2dRangerVisualSpec(
            rangerId = "spd_shadow",
            helmetStyle = Hd2dHelmetStyle.SPD_SHADOW,
            chestStyle = Hd2dChestStyle.SHADOW_CHEST,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.SHADOW_SABER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1D2C44),
                trimColor = CyberCyan,
                visorColor = Color(0xFF082032),
                weaponGlow = CyberCyan,
                bloomAccent = CyberCyan,
            ),
        ),
        "ninja_red" to Hd2dRangerVisualSpec(
            rangerId = "ninja_red",
            helmetStyle = Hd2dHelmetStyle.NINJA_HAWK,
            chestStyle = Hd2dChestStyle.NINJA_SASH,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.HAWK_BLASTER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFE53935),
                trimColor = MorphinGold,
                visorColor = Color(0xFF10151E),
                weaponGlow = Color(0xFFFFCA28),
                bloomAccent = Color(0xFFFF5252),
            ),
        ),
        "ninja_blue" to Hd2dRangerVisualSpec(
            rangerId = "ninja_blue",
            helmetStyle = Hd2dHelmetStyle.NINJA_WATER_DOLPHIN,
            chestStyle = Hd2dChestStyle.NINJA_SASH,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.SONIC_FIN,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF0288D1),
                trimColor = Color(0xFFE0F7FA),
                visorColor = Color(0xFF0A1B2E),
                weaponGlow = CyberCyan,
                bloomAccent = Color(0xFF29B6F6),
            ),
        ),
        "ninja_crimson" to Hd2dRangerVisualSpec(
            rangerId = "ninja_crimson",
            helmetStyle = Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE,
            chestStyle = Hd2dChestStyle.NINJA_SASH,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.CRIMSON_BLASTER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF8E1424),
                trimColor = MorphinGold,
                visorColor = Color(0xFF190A10),
                weaponGlow = Color(0xFFFF5252),
                bloomAccent = Color(0xFFD50000),
            ),
        ),
        "ninja_navy" to Hd2dRangerVisualSpec(
            rangerId = "ninja_navy",
            helmetStyle = Hd2dHelmetStyle.NINJA_BEETLE,
            chestStyle = Hd2dChestStyle.NINJA_SASH,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.THUNDER_STAFF,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1A3A7A),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0B1426),
                weaponGlow = CyberCyan,
                bloomAccent = Color(0xFF2979FF),
            ),
        ),
        "mystic_red" to Hd2dRangerVisualSpec(
            rangerId = "mystic_red",
            helmetStyle = Hd2dHelmetStyle.MYSTIC_PHOENIX,
            chestStyle = Hd2dChestStyle.MYSTIC_RUNE,
            capeStyle = Hd2dCapeStyle.MYSTIC_CAPE,
            weaponStyle = Hd2dWeaponStyle.MAGI_STAFF,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFB71C1C),
                trimColor = MorphinGold,
                visorColor = Color(0xFF1A0F14),
                weaponGlow = Color(0xFFFF7043),
                bloomAccent = Color(0xFFFF5722),
            ),
        ),
        "mystic_gold" to Hd2dRangerVisualSpec(
            rangerId = "mystic_gold",
            helmetStyle = Hd2dHelmetStyle.SOLARIS_SUN,
            chestStyle = Hd2dChestStyle.SOLARIS_PLATE,
            capeStyle = Hd2dCapeStyle.SOLARIS_CAPE,
            weaponStyle = Hd2dWeaponStyle.SOLARIS_LASER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD4A017),
                trimColor = Color(0xFF1B3A70),
                visorColor = Color(0xFF10203E),
                weaponGlow = Color(0xFFFFF176),
                bloomAccent = MorphinGold,
            ),
        ),
        "in_space_blue" to Hd2dRangerVisualSpec(
            rangerId = "in_space_blue",
            helmetStyle = Hd2dHelmetStyle.ASTRO_SPACE,
            chestStyle = Hd2dChestStyle.IN_SPACE_STRIPES,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.ASTRO_AXE,
            palette = buildHd2dPalette(
                baseSuit = RangerBlue,
                trimColor = Color.White,
                visorColor = Color(0xFF081424),
                weaponGlow = CyberCyan,
                bloomAccent = RangerBlue,
            ),
        ),
        "mmpr_ninjor" to Hd2dRangerVisualSpec(
            rangerId = "mmpr_ninjor",
            helmetStyle = Hd2dHelmetStyle.NINJOR_TEMPLE,
            chestStyle = Hd2dChestStyle.NINJOR_ARMOR,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.TEMPLE_NINJA_SWORD,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF394072),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0A1424),
                weaponGlow = MorphinGold,
                bloomAccent = CyberCyan,
            ),
        ),
        "mmpr_blue" to Hd2dRangerVisualSpec(
            rangerId = "mmpr_blue",
            helmetStyle = Hd2dHelmetStyle.TRICERA_HORNS,
            chestStyle = Hd2dChestStyle.MMPR_DIAMOND,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.POWER_LANCE,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1976D2),
                trimColor = Color.White,
                visorColor = Color(0xFF0B1626),
                weaponGlow = CyberCyan,
                bloomAccent = Color(0xFF29B6F6),
            ),
        ),
        "dino_yellow" to Hd2dRangerVisualSpec(
            rangerId = "dino_yellow",
            helmetStyle = Hd2dHelmetStyle.PTERA_CREST,
            chestStyle = Hd2dChestStyle.DINO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.PTERA_GRIPS,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFFBC02D),
                trimColor = Color.White,
                visorColor = Color(0xFF1A160B),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ),
        ),
        "spd_blue" to Hd2dRangerVisualSpec(
            rangerId = "spd_blue",
            helmetStyle = Hd2dHelmetStyle.SPD_ENFORCER,
            chestStyle = Hd2dChestStyle.SPD_BADGE,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.DELTA_BATON,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1E88E5),
                trimColor = Color(0xFFE3F2FD),
                visorColor = Color(0xFF0B1829),
                weaponGlow = CyberCyan,
                bloomAccent = Color(0xFF42A5F5),
            ),
        ),
        "ninja_yellow" to Hd2dRangerVisualSpec(
            rangerId = "ninja_yellow",
            helmetStyle = Hd2dHelmetStyle.NINJA_LION,
            chestStyle = Hd2dChestStyle.NINJA_SASH,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.LION_HAMMER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFFFB300),
                trimColor = Color(0xFF263238),
                visorColor = Color(0xFF14120C),
                weaponGlow = Color(0xFFFFE082),
                bloomAccent = Color(0xFFFFCA28),
            ),
        ),
        "mystic_green" to Hd2dRangerVisualSpec(
            rangerId = "mystic_green",
            helmetStyle = Hd2dHelmetStyle.MYSTIC_MINOTAUR,
            chestStyle = Hd2dChestStyle.MYSTIC_RUNE,
            capeStyle = Hd2dCapeStyle.MYSTIC_CAPE,
            weaponStyle = Hd2dWeaponStyle.MAGI_AXE,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF2E7D32),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0B1C10),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = DragonEmerald,
            ),
        ),
        "in_space_red" to Hd2dRangerVisualSpec(
            rangerId = "in_space_red",
            helmetStyle = Hd2dHelmetStyle.ASTRO_RED_VISOR,
            chestStyle = Hd2dChestStyle.IN_SPACE_STRIPES,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.SPIRAL_SABER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD32F2F),
                trimColor = Color.White,
                visorColor = Color(0xFF12121E),
                weaponGlow = Color(0xFFFF8A65),
                bloomAccent = RangerCrimson,
            ),
        ),
        "mmpr_white" to Hd2dRangerVisualSpec(
            rangerId = "mmpr_white",
            helmetStyle = Hd2dHelmetStyle.WHITE_TIGER,
            chestStyle = Hd2dChestStyle.WHITE_TIGER_SHIELD,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.SABA_SABER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFF2F5FA),
                trimColor = MorphinGold,
                visorColor = Color(0xFF12161E),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ),
        ),
        "dino_white" to Hd2dRangerVisualSpec(
            rangerId = "dino_white",
            helmetStyle = Hd2dHelmetStyle.DINO_DRAGO,
            chestStyle = Hd2dChestStyle.DINO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.DRAGO_SWORD,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFECEFF4),
                trimColor = Color(0xFF1A1E28),
                visorColor = Color(0xFFB71C1C),
                weaponGlow = Color(0xFF80D8FF),
                bloomAccent = Color(0xFFFF5252),
            ),
        ),
        "spd_green" to Hd2dRangerVisualSpec(
            rangerId = "spd_green",
            helmetStyle = Hd2dHelmetStyle.SPD_RECON,
            chestStyle = Hd2dChestStyle.SPD_BADGE,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF2E7D32),
                trimColor = Color(0xFFE8F5E9),
                visorColor = Color(0xFF0A1D12),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = DragonEmerald,
            ),
        ),
        "ninja_green" to Hd2dRangerVisualSpec(
            rangerId = "ninja_green",
            helmetStyle = Hd2dHelmetStyle.NINJA_SAMURAI,
            chestStyle = Hd2dChestStyle.SAMURAI_SHIELD,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.SAMURAI_SABER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1B8A4C),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0E1A14),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = MorphinGold,
            ),
        ),
        "mystic_blue" to Hd2dRangerVisualSpec(
            rangerId = "mystic_blue",
            helmetStyle = Hd2dHelmetStyle.MYSTIC_MERMAID,
            chestStyle = Hd2dChestStyle.MYSTIC_RUNE,
            capeStyle = Hd2dCapeStyle.MYSTIC_CAPE,
            weaponStyle = Hd2dWeaponStyle.MERMAID_HYDRO_STAFF,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1565C0),
                trimColor = MorphinGold,
                visorColor = Color(0xFF09182E),
                weaponGlow = CyberCyan,
                bloomAccent = CyberCyan,
            ),
        ),
        "in_space_black" to Hd2dRangerVisualSpec(
            rangerId = "in_space_black",
            helmetStyle = Hd2dHelmetStyle.ASTRO_LUNAR,
            chestStyle = Hd2dChestStyle.IN_SPACE_STRIPES,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.LUNAR_LANCE,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF222733),
                trimColor = Color.White,
                visorColor = Color(0xFF0A101C),
                weaponGlow = Color(0xFF80D8FF),
                bloomAccent = Color(0xFF90CAF9),
            ),
        ),
        "in_space_silver" to Hd2dRangerVisualSpec(
            rangerId = "in_space_silver",
            helmetStyle = Hd2dHelmetStyle.ASTRO_SILVER,
            chestStyle = Hd2dChestStyle.SILVER_SPACE_ARMOR,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.SILVERIZER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFC5CFD9),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0C1829),
                weaponGlow = Color(0xFF80F2FF),
                bloomAccent = Color(0xFFE0F7FA),
            ),
        ),
        "alien_white" to Hd2dRangerVisualSpec(
            rangerId = "alien_white",
            helmetStyle = Hd2dHelmetStyle.ALIEN_WHITE_CRANE,
            chestStyle = Hd2dChestStyle.AQUITIAN_SHINOBI,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.AQUITIAN_SABER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFF3F6FA),
                trimColor = MorphinGold,
                visorColor = Color(0xFF111824),
                weaponGlow = Color(0xFF80DEEA),
                bloomAccent = Color(0xFFB2EBF2),
            ),
        ),
        "alien_red" to Hd2dRangerVisualSpec(
            rangerId = "alien_red",
            helmetStyle = Hd2dHelmetStyle.ALIEN_RED_APE,
            chestStyle = Hd2dChestStyle.AQUITIAN_SHINOBI,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.AQUITIAN_APE_KATANA,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD32F2F),
                trimColor = Color.White,
                visorColor = Color(0xFF1A1014),
                weaponGlow = Color(0xFFFF8A65),
                bloomAccent = RangerCrimson,
            ),
        ),
        "alien_blue" to Hd2dRangerVisualSpec(
            rangerId = "alien_blue",
            helmetStyle = Hd2dHelmetStyle.ALIEN_BLUE_WOLF,
            chestStyle = Hd2dChestStyle.AQUITIAN_SHINOBI,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.AQUITIAN_LASER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1976D2),
                trimColor = Color.White,
                visorColor = Color(0xFF0A1526),
                weaponGlow = CyberCyan,
                bloomAccent = CyberCyan,
            ),
        ),
        "alien_yellow" to Hd2dRangerVisualSpec(
            rangerId = "alien_yellow",
            helmetStyle = Hd2dHelmetStyle.ALIEN_YELLOW_BEAR,
            chestStyle = Hd2dChestStyle.AQUITIAN_SHINOBI,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFFBC02D),
                trimColor = Color.White,
                visorColor = Color(0xFF1B160B),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ),
        ),
        "alien_black" to Hd2dRangerVisualSpec(
            rangerId = "alien_black",
            helmetStyle = Hd2dHelmetStyle.ALIEN_BLACK_FROG,
            chestStyle = Hd2dChestStyle.AQUITIAN_SHINOBI,
            capeStyle = Hd2dCapeStyle.NINJA_SCARF,
            weaponStyle = Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF212630),
                trimColor = Color.White,
                visorColor = Color(0xFF0A1218),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = Color(0xFF80CBC4),
            ),
        ),
        "jungle_purple" to Hd2dRangerVisualSpec(
            rangerId = "jungle_purple",
            helmetStyle = Hd2dHelmetStyle.JUNGLE_WOLF,
            chestStyle = Hd2dChestStyle.JUNGLE_WOLF_GI,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.WOLF_MORPHER_CLAW,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF6D28D9),
                trimColor = Color.White,
                visorColor = Color(0xFF150B24),
                weaponGlow = Color(0xFFD8B4FE),
                bloomAccent = Color(0xFF9333EA),
            ),
        ),
        "zeo_gold" to Hd2dRangerVisualSpec(
            rangerId = "zeo_gold",
            helmetStyle = Hd2dHelmetStyle.ZEO_GOLD,
            chestStyle = Hd2dChestStyle.ZEO_KING_SHIELD,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.GOLDEN_POWER_STAFF,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF181A24),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0E121B),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ),
        ),
        "zeo_auric" to Hd2dRangerVisualSpec(
            rangerId = "zeo_auric",
            helmetStyle = Hd2dHelmetStyle.ZEO_AURIC,
            chestStyle = Hd2dChestStyle.ZEO_KING_SHIELD,
            capeStyle = Hd2dCapeStyle.SOLARIS_CAPE,
            weaponStyle = Hd2dWeaponStyle.SWORD_OF_AURIC,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1D4ED8),
                trimColor = MorphinGold,
                visorColor = Color(0xFFB91C1C),
                weaponGlow = Color(0xFFFFE082),
                bloomAccent = MorphinGold,
            ),
        ),
        "mmpr_pink" to Hd2dRangerVisualSpec(
            rangerId = "mmpr_pink",
            helmetStyle = Hd2dHelmetStyle.MMPR_PTERA,
            chestStyle = Hd2dChestStyle.MMPR_DIAMOND,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.POWER_BOW,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEC4899),
                trimColor = Color.White,
                visorColor = Color(0xFF1A0E17),
                weaponGlow = Color(0xFFF9A8D4),
                bloomAccent = Color(0xFFF472B6),
            ),
        ),
        "turbo_red" to Hd2dRangerVisualSpec(
            rangerId = "turbo_red",
            helmetStyle = Hd2dHelmetStyle.TURBO_RED_LIGHTNING,
            chestStyle = Hd2dChestStyle.TURBO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.TURBO_LIGHTNING_SWORD,
            palette = buildHd2dPalette(
                baseSuit = RangerCrimson,
                trimColor = Color.White,
                visorColor = Color(0xFF0F172A),
                weaponGlow = MorphinGold,
                bloomAccent = RangerCrimson,
            ),
        ),
        "turbo_blue" to Hd2dRangerVisualSpec(
            rangerId = "turbo_blue",
            helmetStyle = Hd2dHelmetStyle.TURBO_BLUE_BLASTER,
            chestStyle = Hd2dChestStyle.TURBO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.TURBO_HAND_BLASTERS,
            palette = buildHd2dPalette(
                baseSuit = RangerBlue,
                trimColor = Color.White,
                visorColor = Color(0xFF0C1829),
                weaponGlow = CyberCyan,
                bloomAccent = RangerBlue,
            ),
        ),
        "turbo_green" to Hd2dRangerVisualSpec(
            rangerId = "turbo_green",
            helmetStyle = Hd2dHelmetStyle.TURBO_GREEN_THUNDER,
            chestStyle = Hd2dChestStyle.TURBO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.TURBO_THUNDER_CANNON,
            palette = buildHd2dPalette(
                baseSuit = DragonEmerald,
                trimColor = Color.White,
                visorColor = Color(0xFF0A1D16),
                weaponGlow = MorphinGold,
                bloomAccent = DragonEmerald,
            ),
        ),
        "turbo_yellow" to Hd2dRangerVisualSpec(
            rangerId = "turbo_yellow",
            helmetStyle = Hd2dHelmetStyle.TURBO_YELLOW_STAR,
            chestStyle = Hd2dChestStyle.TURBO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.TURBO_STAR_CHARGERS,
            palette = buildHd2dPalette(
                baseSuit = RangerYellow,
                trimColor = Color.White,
                visorColor = Color(0xFF1F1A08),
                weaponGlow = MorphinGold,
                bloomAccent = RangerYellow,
            ),
        ),
        "turbo_pink" to Hd2dRangerVisualSpec(
            rangerId = "turbo_pink",
            helmetStyle = Hd2dHelmetStyle.TURBO_PINK_CHASER,
            chestStyle = Hd2dChestStyle.TURBO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.TURBO_WIND_FIRE,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEC4899),
                trimColor = Color.White,
                visorColor = Color(0xFF280B1C),
                weaponGlow = Color(0xFFF9A8D4),
                bloomAccent = Color(0xFFF472B6),
            ),
        ),
        "turbo_blue_centurion" to Hd2dRangerVisualSpec(
            rangerId = "turbo_blue_centurion",
            helmetStyle = Hd2dHelmetStyle.CENTURION_VISOR,
            chestStyle = Hd2dChestStyle.CENTURION_ARMOR,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.CENTURION_SYNERGIZER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF0284C7),
                trimColor = Color(0xFFF8FAFC),
                visorColor = Color(0xFF0A192F),
                weaponGlow = CyberCyan,
                bloomAccent = CyberCyan,
            ),
        ),
        "ranger_turtle" to Hd2dRangerVisualSpec(
            rangerId = "ranger_turtle",
            helmetStyle = Hd2dHelmetStyle.TURTLE_CARAPACE,
            chestStyle = Hd2dChestStyle.TURTLE_CARAPACE_SHIELD,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.HERMES_SHIELD,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF0F5A38),
                trimColor = Color(0xFFD4AF37),
                visorColor = Color(0xFF101820),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = Color(0xFF0F5A38),
            ),
        ),
        "dairanger_red" to Hd2dRangerVisualSpec(
            rangerId = "dairanger_red",
            helmetStyle = Hd2dHelmetStyle.DAIRANGER_RYU,
            chestStyle = Hd2dChestStyle.WHITE_TIGER_SHIELD,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.STAR_SWORD_DAIREN_ROD,
            palette = buildHd2dPalette(
                baseSuit = RangerCrimson,
                trimColor = MorphinGold,
                visorColor = Color(0xFF101820),
                weaponGlow = MorphinGold,
                bloomAccent = RangerCrimson,
            ),
        ),
        "in_space_yellow" to Hd2dRangerVisualSpec(
            rangerId = "in_space_yellow",
            helmetStyle = Hd2dHelmetStyle.ASTRO_YELLOW,
            chestStyle = Hd2dChestStyle.IN_SPACE_STRIPES,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.STAR_SLINGER,
            palette = buildHd2dPalette(
                baseSuit = RangerYellow,
                trimColor = Color.White,
                visorColor = Color(0xFF1A1606),
                weaponGlow = CyberCyan,
                bloomAccent = RangerYellow,
            ),
        ),
        "in_space_pink" to Hd2dRangerVisualSpec(
            rangerId = "in_space_pink",
            helmetStyle = Hd2dHelmetStyle.ASTRO_PINK,
            chestStyle = Hd2dChestStyle.IN_SPACE_STRIPES,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.SATELLITE_STUNNER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEC4899),
                trimColor = Color.White,
                visorColor = Color(0xFF280B1C),
                weaponGlow = Color(0xFFF9A8D4),
                bloomAccent = Color(0xFFF472B6),
            ),
        ),
        "lost_galaxy_green" to Hd2dRangerVisualSpec(
            rangerId = "lost_galaxy_green",
            helmetStyle = Hd2dHelmetStyle.LOST_GALAXY_GREEN,
            chestStyle = Hd2dChestStyle.DINO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.QUASAR_SABER,
            palette = buildHd2dPalette(
                baseSuit = DragonEmerald,
                trimColor = Color.White,
                visorColor = Color(0xFF0A1D16),
                weaponGlow = MorphinGold,
                bloomAccent = DragonEmerald,
            ),
        ),
        "lost_galaxy_phoenix" to Hd2dRangerVisualSpec(
            rangerId = "lost_galaxy_phoenix",
            helmetStyle = Hd2dHelmetStyle.LOST_GALAXY_PHOENIX,
            chestStyle = Hd2dChestStyle.DINO_CHEVRON,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.PHOENIX_QUASAR_SABER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1D4ED8),
                trimColor = Color.White,
                visorColor = Color(0xFF0A1424),
                weaponGlow = Color(0xFFFACC15),
                bloomAccent = Color(0xFFF97316),
            ),
        ),
        "ranger_titanium" to Hd2dRangerVisualSpec(
            rangerId = "ranger_titanium",
            helmetStyle = Hd2dHelmetStyle.TITANIUM_VISOR,
            chestStyle = Hd2dChestStyle.SOLARIS_PLATE,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.TITANIUM_LASER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF94A3B8),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0A101A),
                weaponGlow = CyberCyan,
                bloomAccent = MorphinGold,
            ),
        ),
        "time_force_pink" to Hd2dRangerVisualSpec(
            rangerId = "time_force_pink",
            helmetStyle = Hd2dHelmetStyle.TIME_FORCE_PINK,
            chestStyle = Hd2dChestStyle.TIME_FORCE_ARROW,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.CHRONO_SABERS,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEC4899),
                trimColor = Color.White,
                visorColor = Color(0xFF0B0E18),
                weaponGlow = Color(0xFFF9A8D4),
                bloomAccent = Color(0xFFEC4899),
            ).copy(
                visorGlint = Color(0xFFF9A8D4),
            ),
        ),
        "ranger_phantom" to Hd2dRangerVisualSpec(
            rangerId = "ranger_phantom",
            helmetStyle = Hd2dHelmetStyle.PHANTOM_ELTARIAN,
            chestStyle = Hd2dChestStyle.SOLARIS_PLATE,
            capeStyle = Hd2dCapeStyle.NONE,
            weaponStyle = Hd2dWeaponStyle.PHANTOM_NAVIGATOR,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1A1F2B),
                trimColor = Color(0xFFCBD5E1),
                visorColor = Color(0xFF05070C),
                weaponGlow = Color(0xFFDC2626),
                bloomAccent = Color(0xFFDC2626),
            ).copy(
                visorGlint = Color(0xFFEF4444),
            ),
        ),
        "lost_galaxy_magna_defender" to Hd2dRangerVisualSpec(
            rangerId = "lost_galaxy_magna_defender",
            helmetStyle = Hd2dHelmetStyle.MAGNA_DEFENDER_TAURUS,
            chestStyle = Hd2dChestStyle.SOLARIS_PLATE,
            capeStyle = Hd2dCapeStyle.MYSTIC_CAPE,
            weaponStyle = Hd2dWeaponStyle.MAGNA_BLASTER,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1A1E28),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0A1424),
                weaponGlow = DragonEmerald,
                bloomAccent = RangerCrimson,
            ).copy(
                visorGlint = DragonEmerald,
            ),
        ),
    )

    /**
     * Resolves the HD-2D visual spec for any current or future Ranger, applying equipped
     * [suitFormId] structural armor, helmet, weapon, metallic sheen, and palette transformations.
     */
    fun resolve(
        rangerId: String,
        fallbackDef: RangerDef? = null,
        suitFormId: String? = null,
    ): Hd2dRangerVisualSpec {
        val baseSpec = explicitSpecs[rangerId] ?: run {
            val def = fallbackDef ?: GameCatalog.getRangerOrStoryTemplate(rangerId)
            val season = def?.season ?: RangerSeason.MMPR
            val suitColor = def?.color ?: RangerCrimson
            val visorColor = def?.visorColor ?: Color(0xFF101820)

            val (helmet, chest, cape, weapon) = when (season) {
                RangerSeason.MMPR -> Quad(
                    Hd2dHelmetStyle.TYRANNO_CROWN,
                    Hd2dChestStyle.MMPR_DIAMOND,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.POWER_SWORD,
                )
                RangerSeason.DINO_THUNDER -> Quad(
                    Hd2dHelmetStyle.DINO_TYRANNO,
                    Hd2dChestStyle.DINO_CHEVRON,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.TYRANNO_STAFF,
                )
                RangerSeason.SPD -> Quad(
                    Hd2dHelmetStyle.SPD_PATROL,
                    Hd2dChestStyle.SPD_BADGE,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.DELTA_BLASTER,
                )
                RangerSeason.NINJA_STORM -> Quad(
                    Hd2dHelmetStyle.NINJA_HAWK,
                    Hd2dChestStyle.NINJA_SASH,
                    Hd2dCapeStyle.NINJA_SCARF,
                    Hd2dWeaponStyle.NINJA_KATANA,
                )
                RangerSeason.MYSTIC_FORCE -> Quad(
                    Hd2dHelmetStyle.MYSTIC_PHOENIX,
                    Hd2dChestStyle.MYSTIC_RUNE,
                    Hd2dCapeStyle.MYSTIC_CAPE,
                    Hd2dWeaponStyle.MAGI_STAFF,
                )
                RangerSeason.IN_SPACE -> Quad(
                    Hd2dHelmetStyle.ASTRO_SPACE,
                    Hd2dChestStyle.IN_SPACE_STRIPES,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.ASTRO_AXE,
                )
                RangerSeason.ALIEN -> Quad(
                    Hd2dHelmetStyle.ALIEN_RED_APE,
                    Hd2dChestStyle.AQUITIAN_SHINOBI,
                    Hd2dCapeStyle.NINJA_SCARF,
                    Hd2dWeaponStyle.AQUITIAN_SABER,
                )
                RangerSeason.JUNGLE_FURY -> Quad(
                    Hd2dHelmetStyle.JUNGLE_WOLF,
                    Hd2dChestStyle.JUNGLE_WOLF_GI,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.WOLF_MORPHER_CLAW,
                )
                RangerSeason.ZEO -> Quad(
                    Hd2dHelmetStyle.ZEO_GOLD,
                    Hd2dChestStyle.ZEO_KING_SHIELD,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.GOLDEN_POWER_STAFF,
                )
                RangerSeason.TURBO -> Quad(
                    Hd2dHelmetStyle.TURBO_RED_LIGHTNING,
                    Hd2dChestStyle.IN_SPACE_STRIPES,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.TURBO_LIGHTNING_SWORD,
                )
                RangerSeason.DAIRANGER -> Quad(
                    Hd2dHelmetStyle.DAIRANGER_RYU,
                    Hd2dChestStyle.WHITE_TIGER_SHIELD,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.STAR_SWORD_DAIREN_ROD,
                )
                RangerSeason.LOST_GALAXY -> Quad(
                    Hd2dHelmetStyle.LOST_GALAXY_GREEN,
                    Hd2dChestStyle.DINO_CHEVRON,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.QUASAR_SABER,
                )
                RangerSeason.LIGHTSPEED_RESCUE -> Quad(
                    Hd2dHelmetStyle.TITANIUM_VISOR,
                    Hd2dChestStyle.SOLARIS_PLATE,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.TITANIUM_LASER,
                )
                RangerSeason.OPERATION_OVERDRIVE -> Quad(
                    Hd2dHelmetStyle.OVERDRIVE_BLUE_HELMET,
                    Hd2dChestStyle.SOLARIS_PLATE,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.DRIVE_DEFENDER,
                )
                RangerSeason.TIME_FORCE -> Quad(
                    Hd2dHelmetStyle.TIME_FORCE_PINK,
                    Hd2dChestStyle.TIME_FORCE_ARROW,
                    Hd2dCapeStyle.NONE,
                    Hd2dWeaponStyle.CHRONO_SABERS,
                )
            }

            Hd2dRangerVisualSpec(
                rangerId = rangerId,
                helmetStyle = helmet,
                chestStyle = chest,
                capeStyle = cape,
                weaponStyle = weapon,
                palette = buildHd2dPalette(
                    baseSuit = suitColor,
                    trimColor = season.accent,
                    visorColor = visorColor,
                    weaponGlow = MorphinGold,
                    bloomAccent = suitColor,
                ),
            )
        }

        if (suitFormId.isNullOrBlank()) return baseSpec
        return applySuitForm(baseSpec, suitFormId)
    }

    private fun applySuitForm(
        base: Hd2dRangerVisualSpec,
        suitFormId: String,
    ): Hd2dRangerVisualSpec = when (suitFormId) {
        "suit_mmpr_red_dragon_shield" -> base.copy(
            suitFormId = suitFormId,
            chestStyle = Hd2dChestStyle.DRAGON_SHIELD,
            hasDragonArmorCuffs = true,
            palette = buildHd2dPalette(
                baseSuit = RangerCrimson,
                trimColor = MorphinGold,
                visorColor = Color(0xFF101820),
                weaponGlow = MorphinGold,
                bloomAccent = MorphinGold,
            ),
        )
        "suit_mmpr_green_metallic" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF00C853),
                trimColor = Color(0xFFE0F7FA),
                visorColor = Color(0xFF0A1D16),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = Color(0xFF00E676),
            ).copy(
                highlight = Color(0xFFB9F6CA),
                trimHighlight = Color.White,
            ),
        )
        "suit_dino_black_super" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1A1E28),
                trimColor = MorphinGold,
                visorColor = Color(0xFF280D0D),
                weaponGlow = Color(0xFFFF6E40),
                bloomAccent = MorphinGold,
            ).copy(
                visorGlint = Color(0xFFFFD54F),
            ),
        )
        "suit_mmpr_green_white_tiger" -> base.copy(
            suitFormId = suitFormId,
            helmetStyle = Hd2dHelmetStyle.WHITE_TIGER,
            chestStyle = Hd2dChestStyle.WHITE_TIGER_SHIELD,
            weaponStyle = Hd2dWeaponStyle.SABA_SABER,
            hasWhiteTigerTrim = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFF3F6FC),
                trimColor = MorphinGold,
                visorColor = Color(0xFF12161E),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ),
        )
        "suit_mmpr_red_metallic" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFE53935),
                trimColor = Color(0xFFE8F1FA),
                visorColor = Color(0xFF101820),
                weaponGlow = Color(0xFFFFE082),
                bloomAccent = Color(0xFFFF8A80),
            ).copy(
                highlight = Color(0xFFFFCDD2),
                trimHighlight = Color.White,
            ),
        )
        "suit_spd_shadow_swat" -> base.copy(
            suitFormId = suitFormId,
            hasSwatTacticalVest = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF132238),
                trimColor = MorphinGold,
                visorColor = Color(0xFF062328),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = DragonEmerald,
            ).copy(
                visorMid = Color(0xFF00838F),
                visorGlint = Color(0xFF69F0AE),
            ),
        )
        "suit_jungle_purple_master" -> base.copy(
            suitFormId = suitFormId,
            hasWolfSpiritAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEDE9FE),
                trimColor = Color(0xFF7C3AED),
                visorColor = Color(0xFF1E1035),
                weaponGlow = Color(0xFFE9D5FF),
                bloomAccent = Color(0xFF9333EA),
            ).copy(
                midShadow = Color(0xFF9333EA),
                deepShadow = Color(0xFF5B21B6),
            ),
        )
        "suit_zeo_gold_sovereign" -> base.copy(
            suitFormId = suitFormId,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD4A017),
                trimColor = CyberCyan,
                visorColor = Color(0xFF0C1A2A),
                weaponGlow = CyberCyan,
                bloomAccent = MorphinGold,
            ).copy(
                highlight = Color(0xFFFFF59D),
                trimHighlight = Color.White,
            ),
        )
        "suit_turbo_red_phantom" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF231118),
                trimColor = RangerCrimson,
                visorColor = Color(0xFF0B1320),
                weaponGlow = MorphinGold,
                bloomAccent = RangerCrimson,
            ).copy(
                highlight = Color(0xFFFF8A80),
                trimHighlight = MorphinGold,
            ),
        )
        "suit_turbo_blue_hydraulic" -> base.copy(
            suitFormId = suitFormId,
            hasSwatTacticalVest = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF0D47A1),
                trimColor = CyberCyan,
                visorColor = Color(0xFF061B2E),
                weaponGlow = CyberCyan,
                bloomAccent = CyberCyan,
            ),
        )
        "suit_turbo_green_overclock" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF00897B),
                trimColor = MorphinGold,
                visorColor = Color(0xFF061C18),
                weaponGlow = MorphinGold,
                bloomAccent = DragonEmerald,
            ),
        )
        "suit_turbo_pink_slipstream" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFF472B6),
                trimColor = Color.White,
                visorColor = Color(0xFF2B0B20),
                weaponGlow = Color.White,
                bloomAccent = Color(0xFFF9A8D4),
            ),
        )
        "suit_centurion_marshal" -> base.copy(
            suitFormId = suitFormId,
            hasSwatTacticalVest = true,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFE0F2FE),
                trimColor = MorphinGold,
                visorColor = Color(0xFF082F49),
                weaponGlow = CyberCyan,
                bloomAccent = MorphinGold,
            ),
        )
        "suit_ninja_crimson_plate" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF7F1D1D),
                trimColor = MorphinGold,
                visorColor = Color(0xFF1A080C),
                weaponGlow = Color(0xFFFF6E40),
                bloomAccent = MorphinGold,
            ).copy(
                visorGlint = Color(0xFFFFD54F),
                trimHighlight = Color.White,
            ),
        )
        "suit_dino_red_super" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD50000),
                trimColor = Color.White,
                visorColor = Color(0xFF120C14),
                weaponGlow = Color(0xFFFFAB40),
                bloomAccent = RangerCrimson,
            ).copy(
                visorGlint = Color(0xFFFFD54F),
                trimHighlight = Color.White,
            ),
        )
        "suit_dino_yellow_super" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFFFC107),
                trimColor = Color.White,
                visorColor = Color(0xFF1A1408),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ).copy(
                visorGlint = Color.White,
                trimHighlight = Color.White,
            ),
        )
        "suit_dino_white_super" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFF8FAFC),
                trimColor = Color(0xFF1E1B24),
                visorColor = Color(0xFF280B10),
                weaponGlow = RangerCrimson,
                bloomAccent = MorphinGold,
            ).copy(
                visorGlint = Color(0xFFFF8A80),
                trimHighlight = MorphinGold,
            ),
        )
        "suit_mmpr_blue_metallic" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1E88E5),
                trimColor = Color(0xFFE3F2FD),
                visorColor = Color(0xFF0A192F),
                weaponGlow = CyberCyan,
                bloomAccent = Color(0xFF64B5F6),
            ).copy(
                highlight = Color(0xFFBBDEFB),
                trimHighlight = Color.White,
            ),
        )
        "suit_mmpr_pink_metallic" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEC407A),
                trimColor = Color(0xFFFCE4EC),
                visorColor = Color(0xFF26091A),
                weaponGlow = Color(0xFFFF80AB),
                bloomAccent = Color(0xFFF48FB1),
            ).copy(
                highlight = Color(0xFFF8BBD0),
                trimHighlight = Color.White,
            ),
        )
        "suit_mmpr_white_metallic" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            hasWhiteTigerTrim = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFF4F7FB),
                trimColor = MorphinGold,
                visorColor = Color(0xFF111827),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ).copy(
                highlight = Color.White,
                trimHighlight = Color.White,
            ),
        )
        "suit_mmpr_ninjor_battle" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFC62828),
                trimColor = MorphinGold,
                visorColor = Color(0xFF1C0A0A),
                weaponGlow = MorphinGold,
                bloomAccent = RangerCrimson,
            ).copy(
                visorGlint = Color(0xFFFFD54F),
                trimHighlight = Color.White,
            ),
        )
        "suit_mmpr_ninjor_classic_shinobi" -> base.copy(
            suitFormId = suitFormId,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1565C0),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0A1424),
                weaponGlow = MorphinGold,
                bloomAccent = CyberCyan,
            ).copy(
                trimHighlight = Color.White,
            ),
        )
        "suit_spd_red_swat" -> base.copy(
            suitFormId = suitFormId,
            hasSwatTacticalVest = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFB71C1C),
                trimColor = CyberCyan,
                visorColor = Color(0xFF0A1A24),
                weaponGlow = CyberCyan,
                bloomAccent = RangerCrimson,
            ).copy(
                visorGlint = CyberCyan,
            ),
        )
        "suit_spd_blue_swat" -> base.copy(
            suitFormId = suitFormId,
            hasSwatTacticalVest = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF0D47A1),
                trimColor = CyberCyan,
                visorColor = Color(0xFF071929),
                weaponGlow = CyberCyan,
                bloomAccent = RangerBlue,
            ).copy(
                visorGlint = CyberCyan,
            ),
        )
        "suit_spd_green_swat" -> base.copy(
            suitFormId = suitFormId,
            hasSwatTacticalVest = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1B5E20),
                trimColor = CyberCyan,
                visorColor = Color(0xFF08211C),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = DragonEmerald,
            ).copy(
                visorGlint = CyberCyan,
            ),
        )
        "suit_mystic_green_legend" -> base.copy(
            suitFormId = suitFormId,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF15803D),
                trimColor = MorphinGold,
                visorColor = Color(0xFF071A12),
                weaponGlow = MorphinGold,
                bloomAccent = DragonEmerald,
            ).copy(
                trimHighlight = Color.White,
            ),
        )
        "suit_mystic_blue_legend" -> base.copy(
            suitFormId = suitFormId,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1D4ED8),
                trimColor = MorphinGold,
                visorColor = Color(0xFF09142A),
                weaponGlow = CyberCyan,
                bloomAccent = MorphinGold,
            ).copy(
                trimHighlight = Color.White,
            ),
        )
        "suit_mystic_red_legend" -> base.copy(
            suitFormId = suitFormId,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFB91C1C),
                trimColor = MorphinGold,
                visorColor = Color(0xFF1F0A0A),
                weaponGlow = Color(0xFFFFD54F),
                bloomAccent = MorphinGold,
            ).copy(
                trimHighlight = Color.White,
            ),
        )
        "suit_turbo_yellow_overdrive" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEAB308),
                trimColor = Color.White,
                visorColor = Color(0xFF1E1605),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ).copy(
                highlight = Color(0xFFFEF08A),
                trimHighlight = Color.White,
            ),
        )
        "suit_ninja_navy_plate" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1E3A8A),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0B142C),
                weaponGlow = CyberCyan,
                bloomAccent = MorphinGold,
            ).copy(
                visorGlint = CyberCyan,
                trimHighlight = Color.White,
            ),
        )
        "suit_ninja_green_super_samurai" -> base.copy(
            suitFormId = suitFormId,
            chestStyle = Hd2dChestStyle.NINJA_SASH,
            capeStyle = Hd2dCapeStyle.NONE,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF16A34A),
                trimColor = MorphinGold,
                visorColor = Color(0xFF08140E),
                weaponGlow = Color(0xFF69F0AE),
                bloomAccent = MorphinGold,
            ).copy(
                highlight = Color(0xFF4ADE80),
                trimHighlight = Color(0xFFFEF08A),
            ),
        )
        "suit_in_space_red_astro" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFC62828),
                trimColor = CyberCyan,
                visorColor = Color(0xFF091526),
                weaponGlow = CyberCyan,
                bloomAccent = RangerCrimson,
            ).copy(
                highlight = Color(0xFFFFCDD2),
                trimHighlight = Color.White,
            ),
        )
        "suit_in_space_silver_megavoyager" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFE2E8F0),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0F172A),
                weaponGlow = MorphinGold,
                bloomAccent = CyberCyan,
            ).copy(
                highlight = Color.White,
                trimHighlight = Color.White,
            ),
        )
        "suit_lost_galaxy_green_orion" -> base.copy(
            suitFormId = suitFormId,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF00C853),
                trimColor = MorphinGold,
                visorColor = Color(0xFF0A1D16),
                weaponGlow = MorphinGold,
                bloomAccent = MorphinGold,
            ).copy(
                highlight = Color(0xFFB9F6CA),
                trimHighlight = Color(0xFFFFF59D),
            ),
        )
        "suit_mystic_gold_ancient_mystic" -> base.copy(
            suitFormId = suitFormId,
            hasSovereignAura = true,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD4AF37),
                trimColor = RangerCrimson,
                visorColor = Color(0xFF1A0F0A),
                weaponGlow = Color(0xFFFFF59D),
                bloomAccent = MorphinGold,
            ).copy(
                highlight = Color(0xFFFFF59D),
                trimHighlight = Color.White,
            ),
        )
        "suit_mystic_red_battlizer" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            hasDragonArmorCuffs = true,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFD50000),
                trimColor = MorphinGold,
                visorColor = Color(0xFF1F0808),
                weaponGlow = Color(0xFFFF6D00),
                bloomAccent = MorphinGold,
            ).copy(
                highlight = Color(0xFFFF8A80),
                trimHighlight = Color(0xFFFFF59D),
            ),
        )
        "suit_overdrive_blue_battlizer" -> base.copy(
            suitFormId = suitFormId,
            hasShoulderSpikes = true,
            hasSovereignAura = true,
            isMetallic = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF1546A0),
                trimColor = Color(0xFF38BDF8),
                visorColor = Color(0xFF0A1424),
                weaponGlow = Color(0xFF38BDF8),
                bloomAccent = Color(0xFF38BDF8),
            ).copy(
                highlight = Color(0xFF7DD3FC),
                trimHighlight = Color.White,
            ),
        )
        "suit_time_force_pink_vector_cycle" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            hasSovereignAura = true,
            weaponStyle = Hd2dWeaponStyle.V5_VECTOR_WEAPON,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFFEC4899),
                trimColor = Color(0xFFF8FAFC),
                visorColor = Color(0xFF090D16),
                weaponGlow = Color(0xFFF9A8D4),
                bloomAccent = Color(0xFFEC4899),
            ).copy(
                highlight = Color(0xFFFBCFE8),
                trimHighlight = Color.White,
                visorGlint = Color(0xFFF9A8D4),
            ),
        )
        "suit_phantom_invisible" -> base.copy(
            suitFormId = suitFormId,
            isMetallic = true,
            hasSovereignAura = true,
            palette = buildHd2dPalette(
                baseSuit = Color(0xFF64748B),
                trimColor = Color(0xFFBAE6FD),
                visorColor = Color(0xFF334155),
                weaponGlow = Color(0xFFDC2626),
                bloomAccent = Color(0xFF93C5FD),
            ).copy(
                highlight = Color(0xFFE0F2FE),
                trimHighlight = Color.White,
                visorGlint = Color(0xFFDC2626),
            ),
        )
        else -> base
    }

    private data class Quad(
        val helmet: Hd2dHelmetStyle,
        val chest: Hd2dChestStyle,
        val cape: Hd2dCapeStyle,
        val weapon: Hd2dWeaponStyle,
    )
}
