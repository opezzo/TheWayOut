package com.example.combat

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicAlloy
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

enum class RetroAbilityIconKind(
    @DrawableRes val drawableRes: Int,
    val primaryTint: Color,
    val secondaryTint: Color,
    val retroLabel: String,
) {
    BLASTER(
        drawableRes = R.drawable.ic_ability_blaster,
        primaryTint = CyberCyan,
        secondaryTint = MorphinGold,
        retroLabel = "Blade Blaster",
    ),
    POWER_SWORD(
        drawableRes = R.drawable.ic_ability_power_sword,
        primaryTint = MorphinGold,
        secondaryTint = RangerCrimson,
        retroLabel = "Power Sword",
    ),
    DRAGON_DAGGER(
        drawableRes = R.drawable.ic_ability_dragon_dagger,
        primaryTint = DragonEmerald,
        secondaryTint = MorphinGold,
        retroLabel = "Dragon Dagger",
    ),
    MARTIAL_STRIKE(
        drawableRes = R.drawable.ic_ability_martial_kick,
        primaryTint = RangerYellow,
        secondaryTint = DragonEmerald,
        retroLabel = "Martial Strike",
    ),
    DINO_CREST(
        drawableRes = R.drawable.ic_ability_dino_roar,
        primaryTint = RangerCrimson,
        secondaryTint = MorphinGold,
        retroLabel = "Dino Crest",
    ),
    STAFF_QUAKE(
        drawableRes = R.drawable.ic_ability_staff_quake,
        primaryTint = MorphinGold,
        secondaryTint = MetallicChrome,
        retroLabel = "Battle Staff",
    ),
    FIRESTORM(
        drawableRes = R.drawable.ic_ability_firestorm,
        primaryTint = RangerCrimson,
        secondaryTint = RangerYellow,
        retroLabel = "Supernova Flame",
    ),
    LIGHTNING(
        drawableRes = R.drawable.ic_ability_lightning,
        primaryTint = RangerYellow,
        secondaryTint = CyberCyan,
        retroLabel = "Morphin Bolt",
    ),
    SCANNER_LOCK(
        drawableRes = R.drawable.ic_ability_scanner_lock,
        primaryTint = CyberCyan,
        secondaryTint = RangerBlue,
        retroLabel = "Judgment Scanner",
    ),
    SHIELD_CREST(
        drawableRes = R.drawable.ic_ability_shield_crest,
        primaryTint = MorphinGold,
        secondaryTint = DragonEmerald,
        retroLabel = "Grid Shield",
    ),
    SOLAR_RUNE(
        drawableRes = R.drawable.ic_ability_solar_rune,
        primaryTint = MorphinGold,
        secondaryTint = ShadowViolet,
        retroLabel = "Solar Rune",
    ),
    DRILL_MISSILE(
        drawableRes = R.drawable.ic_ability_drill_missile,
        primaryTint = DragonEmerald,
        secondaryTint = RangerCrimson,
        retroLabel = "Mecha Drill",
    ),
}

data class RetroAbilityIconSpec(
    val abilityName: String,
    val kind: RetroAbilityIconKind,
    @DrawableRes val drawableRes: Int,
    val primaryTint: Color,
    val secondaryTint: Color,
    val contentDescription: String,
)

private val exactAbilityIconMap: Map<String, RetroAbilityIconKind> = mapOf(
    // Mighty Morphin Rangers
    "blade blaster shot" to RetroAbilityIconKind.BLASTER,
    "tyranno power slash" to RetroAbilityIconKind.POWER_SWORD,
    "crimson tyrannosaurus strike" to RetroAbilityIconKind.DINO_CREST,
    "dragon kick flurry" to RetroAbilityIconKind.MARTIAL_STRIKE,
    "dragon dagger melody" to RetroAbilityIconKind.DRAGON_DAGGER,
    "emerald dragon flare" to RetroAbilityIconKind.DRAGON_DAGGER,

    // Dino Thunder Rangers
    "thundermax laser" to RetroAbilityIconKind.BLASTER,
    "tyranno staff impact" to RetroAbilityIconKind.STAFF_QUAKE,
    "triassic supernova" to RetroAbilityIconKind.FIRESTORM,
    "brachio pulse" to RetroAbilityIconKind.DINO_CREST,
    "brachio staff quake" to RetroAbilityIconKind.STAFF_QUAKE,
    "orbital dino roar" to RetroAbilityIconKind.DINO_CREST,

    // S.P.D. Rangers
    "delta blaster twin-shot" to RetroAbilityIconKind.BLASTER,
    "swat batons rush" to RetroAbilityIconKind.MARTIAL_STRIKE,
    "delta enforcer barrage" to RetroAbilityIconKind.SCANNER_LOCK,
    "shadow edge" to RetroAbilityIconKind.POWER_SWORD,
    "100-slash shadow blitz" to RetroAbilityIconKind.POWER_SWORD,
    "judgment scanner containment" to RetroAbilityIconKind.SCANNER_LOCK,

    // Ninja Storm Rangers
    "hawk laser bolt" to RetroAbilityIconKind.BLASTER,
    "ninja sword cyclone" to RetroAbilityIconKind.POWER_SWORD,
    "crimson firestorm gale" to RetroAbilityIconKind.FIRESTORM,
    "thunder staff spark" to RetroAbilityIconKind.LIGHTNING,
    "navy antler crusher" to RetroAbilityIconKind.STAFF_QUAKE,
    "megavolt storm surge" to RetroAbilityIconKind.LIGHTNING,

    // Mystic Force Rangers
    "magi spark bolt" to RetroAbilityIconKind.LIGHTNING,
    "phoenix fire slash" to RetroAbilityIconKind.POWER_SWORD,
    "legend phoenix inferno" to RetroAbilityIconKind.FIRESTORM,
    "laser lamp shot" to RetroAbilityIconKind.BLASTER,
    "solaris guard strike" to RetroAbilityIconKind.SHIELD_CREST,
    "astral dawn sanctuary" to RetroAbilityIconKind.SOLAR_RUNE,

    // Power Rangers In Space
    "astro blaster bolt" to RetroAbilityIconKind.BLASTER,
    "astro axe cyclone" to RetroAbilityIconKind.POWER_SWORD,
    "galaxy pulse rifle" to RetroAbilityIconKind.BLASTER,
    "spiral saber overdrive" to RetroAbilityIconKind.LIGHTNING,

    // Ninjor (Temple of Power)
    "temple katana flurry" to RetroAbilityIconKind.POWER_SWORD,
    "cloud mist slumber strike" to RetroAbilityIconKind.SOLAR_RUNE,
    "venom scroll fang" to RetroAbilityIconKind.DRAGON_DAGGER,
    "battle mode dragon blade" to RetroAbilityIconKind.DINO_CREST,

    // Expanded Slot-2 Tactical Moves
    "power cannon salvo" to RetroAbilityIconKind.BLASTER,
    "emerald beam wave" to RetroAbilityIconKind.DRAGON_DAGGER,
    "tyranno flame shot" to RetroAbilityIconKind.FIRESTORM,
    "brachio sonic wave" to RetroAbilityIconKind.DINO_CREST,
    "patrol stun burst" to RetroAbilityIconKind.SCANNER_LOCK,
    "shadow fang cross-cut" to RetroAbilityIconKind.POWER_SWORD,
    "wind shuriken storm" to RetroAbilityIconKind.LIGHTNING,
    "thunder lance throw" to RetroAbilityIconKind.LIGHTNING,
    "phoenix ember volley" to RetroAbilityIconKind.FIRESTORM,
    "solaris beam prism" to RetroAbilityIconKind.SOLAR_RUNE,

    // Signature Pair Combos
    "crimson-emerald dragon cannon" to RetroAbilityIconKind.DRAGON_DAGGER,
    "triassic meteor nova" to RetroAbilityIconKind.FIRESTORM,
    "delta judgment strike" to RetroAbilityIconKind.SCANNER_LOCK,
    "hurricane storm vortex" to RetroAbilityIconKind.LIGHTNING,
    "solaris rune cataclysm" to RetroAbilityIconKind.SOLAR_RUNE,
    "temple scroll power beam" to RetroAbilityIconKind.SOLAR_RUNE,
    "morphin cross-strike" to RetroAbilityIconKind.POWER_SWORD,

    // Megazord Skills
    "mastodon shield bash" to RetroAbilityIconKind.SHIELD_CREST,
    "tricera cranial laser" to RetroAbilityIconKind.BLASTER,
    "power sword final slash" to RetroAbilityIconKind.POWER_SWORD,
    "drill tail slam" to RetroAbilityIconKind.DRILL_MISSILE,
    "finger missile salvo" to RetroAbilityIconKind.DRILL_MISSILE,
    "dragonzord fighting mode overdrive" to RetroAbilityIconKind.DRAGON_DAGGER,
    "tricera drill charge" to RetroAbilityIconKind.DRILL_MISSILE,
    "tyranno flame cannon" to RetroAbilityIconKind.DINO_CREST,
    "dino drill extinction" to RetroAbilityIconKind.DRILL_MISSILE,
    "cyber cuffs grapple" to RetroAbilityIconKind.SCANNER_LOCK,
    "delta judgment blaster" to RetroAbilityIconKind.BLASTER,
    "swat megazord containment" to RetroAbilityIconKind.SCANNER_LOCK,
    "locomotive steam ram" to RetroAbilityIconKind.STAFF_QUAKE,
    "solar furnace burst" to RetroAbilityIconKind.FIRESTORM,
    "ancient mystic solar flare" to RetroAbilityIconKind.SOLAR_RUNE,
)

/**
 * Dynamically maps an ability name to a stylized, 90s retro-themed icon specification.
 * Uses exact catalog mapping first, then intelligent keyword fallback for custom or future skills.
 */
fun resolveRetroAbilityIcon(abilityName: String): RetroAbilityIconSpec {
    val cleanName = abilityName.trim()
    val key = cleanName.lowercase()
    val kind = exactAbilityIconMap[key] ?: when {
        key.contains("dagger") || key.contains("dragon") -> RetroAbilityIconKind.DRAGON_DAGGER
        key.contains("drill") || key.contains("missile") || key.contains("salvo") -> RetroAbilityIconKind.DRILL_MISSILE
        key.contains("scanner") || key.contains("judgment") || key.contains("containment") || key.contains("barrage") || key.contains("grapple") -> RetroAbilityIconKind.SCANNER_LOCK
        key.contains("shield") || key.contains("guard") || key.contains("bash") || key.contains("zord strike") -> RetroAbilityIconKind.SHIELD_CREST
        key.contains("blaster") || key.contains("laser") || key.contains("shot") || key.contains("beam") -> RetroAbilityIconKind.BLASTER
        key.contains("sword") || key.contains("slash") || key.contains("edge") || key.contains("blitz") || key.contains("cross-strike") -> RetroAbilityIconKind.POWER_SWORD
        key.contains("solar") || key.contains("astral") || key.contains("rune") || key.contains("sanctuary") -> RetroAbilityIconKind.SOLAR_RUNE
        key.contains("inferno") || key.contains("nova") || key.contains("fire") || key.contains("flame") || key.contains("meteor") || key.contains("furnace") -> RetroAbilityIconKind.FIRESTORM
        key.contains("thunder") || key.contains("volt") || key.contains("spark") || key.contains("storm") || key.contains("vortex") || key.contains("hurricane") -> RetroAbilityIconKind.LIGHTNING
        key.contains("staff") || key.contains("quake") || key.contains("crusher") || key.contains("ram") -> RetroAbilityIconKind.STAFF_QUAKE
        key.contains("tyranno") || key.contains("dino") || key.contains("roar") || key.contains("brachio") -> RetroAbilityIconKind.DINO_CREST
        key.contains("kick") || key.contains("flurry") || key.contains("baton") || key.contains("rush") || key.contains("physical") -> RetroAbilityIconKind.MARTIAL_STRIKE
        else -> RetroAbilityIconKind.LIGHTNING
    }

    return RetroAbilityIconSpec(
        abilityName = cleanName.ifBlank { kind.retroLabel },
        kind = kind,
        drawableRes = kind.drawableRes,
        primaryTint = kind.primaryTint,
        secondaryTint = kind.secondaryTint,
        contentDescription = "${cleanName.ifBlank { kind.retroLabel }} retro icon",
    )
}

/**
 * Lightweight Composable helper that dynamically fetches and renders the retro icon
 * corresponding to [abilityName].
 */
@Composable
fun RetroAbilityIcon(
    abilityName: String,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tintOverride: Color? = null,
) {
    val spec = remember(abilityName) { resolveRetroAbilityIcon(abilityName) }
    Icon(
        painter = painterResource(id = spec.drawableRes),
        contentDescription = spec.contentDescription,
        tint = tintOverride ?: spec.primaryTint,
        modifier = modifier
            .size(size)
            .testTag("ability_icon_${spec.kind.name.lowercase()}"),
    )
}

/**
 * Stylized 90s Command Center / 16-bit arcade ability icon medallion for CombatScreen decks.
 * Dynamically resolves [abilityName] to its retro icon and frames it with CRT scanlines
 * and metallic corner rivets.
 */
@Composable
fun RetroAbilityIconBadge(
    abilityName: String,
    enabled: Boolean = true,
    accentOverride: Color? = null,
    badgeSize: Dp = 30.dp,
    iconSize: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    val spec = remember(abilityName) { resolveRetroAbilityIcon(abilityName) }
    val activeAccent = accentOverride ?: spec.primaryTint
    val borderColor = if (enabled) activeAccent else BorderSteel.copy(alpha = 0.5f)
    val iconTint = if (enabled) spec.primaryTint else MetallicChrome.copy(alpha = 0.6f)
    val scanlineColor = if (enabled) activeAccent.copy(alpha = 0.14f) else MetallicAlloy.copy(alpha = 0.12f)
    val rivetColor = if (enabled) spec.secondaryTint.copy(alpha = 0.85f) else BorderSteel.copy(alpha = 0.45f)

    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.2.dp, borderColor),
        shape = RoundedCornerShape(7.dp),
        modifier = modifier
            .size(badgeSize)
            .testTag("ability_icon_badge_${spec.kind.name.lowercase()}"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (enabled) activeAccent.copy(alpha = 0.22f) else MetallicGunmetal,
                            ObsidianVoid,
                        ),
                    ),
                )
                .drawBehind {
                    // 90s CRT horizontal scanlines inside medallion
                    val step = 3.dp.toPx()
                    var y = 2.dp.toPx()
                    while (y < size.height) {
                        drawLine(
                            color = scanlineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 0.8.dp.toPx(),
                        )
                        y += step
                    }
                    // Retro pixel corner rivets
                    val rivet = 2.dp.toPx()
                    val pad = 2.dp.toPx()
                    drawRect(rivetColor, Offset(pad, pad), Size(rivet, rivet))
                    drawRect(rivetColor, Offset(size.width - pad - rivet, pad), Size(rivet, rivet))
                    drawRect(rivetColor, Offset(pad, size.height - pad - rivet), Size(rivet, rivet))
                    drawRect(rivetColor, Offset(size.width - pad - rivet, size.height - pad - rivet), Size(rivet, rivet))
                }
                .padding(3.dp),
        ) {
            Icon(
                painter = painterResource(id = spec.drawableRes),
                contentDescription = spec.contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}
