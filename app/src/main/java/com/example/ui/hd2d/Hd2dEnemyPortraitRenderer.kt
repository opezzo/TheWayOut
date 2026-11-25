package com.example.ui.hd2d

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

private enum class EnemyPixelArchetype {
    LORD_ZEDD,
    GOLDAR,
    PUTTY,
    TENGA,
    MESOGOG,
    TYRANNODRONE,
    KRYBOT,
    GRUUMM,
    KELZAK,
    PSYCHO,
    ECLIPTOR,
    DRAKKON,
    MORTO_MYSTIC,
    KAIJU_COLOSSUS,
}

private fun classifyEnemyPixelArchetype(enemyKey: String, name: String): EnemyPixelArchetype {
    val raw = "${enemyKey.lowercase()} ${name.lowercase()}"
    return when {
        "zedd" in raw -> EnemyPixelArchetype.LORD_ZEDD
        "goldar" in raw -> EnemyPixelArchetype.GOLDAR
        "putty" in raw || "z_putty" in raw -> EnemyPixelArchetype.PUTTY
        "tenga" in raw -> EnemyPixelArchetype.TENGA
        "mesogog" in raw -> EnemyPixelArchetype.MESOGOG
        "tyrannodrone" in raw || "zeltrax" in raw -> EnemyPixelArchetype.TYRANNODRONE
        "krybot" in raw -> EnemyPixelArchetype.KRYBOT
        "gruumm" in raw || "mora" in raw -> EnemyPixelArchetype.GRUUMM
        "kelzak" in raw || "zurgane" in raw || "lothor" in raw -> EnemyPixelArchetype.KELZAK
        "psycho" in raw -> EnemyPixelArchetype.PSYCHO
        "ecliptor" in raw || "astronema" in raw || "specter" in raw -> EnemyPixelArchetype.ECLIPTOR
        "drakkon" in raw -> EnemyPixelArchetype.DRAKKON
        "morticon" in raw || "koragg" in raw || "hidiac" in raw || "octomus" in raw -> EnemyPixelArchetype.MORTO_MYSTIC
        "colossus" in raw || "giant" in raw || "kaiju" in raw || "cyclopsis" in raw || "vile" in raw -> EnemyPixelArchetype.KAIJU_COLOSSUS
        else -> EnemyPixelArchetype.KAIJU_COLOSSUS
    }
}

/**
 * Framed 24x24 HD Pixel-Art Enemy / Elite / Boss Portrait used throughout the Combat Codex,
 * Mission Enemy Previews, and Battle Tower Boss Briefings.
 * Renders unmistakable faction-accurate silhouettes with bold dark pixel outlines and stepped shading.
 */
@Composable
fun Hd2dEnemyPixelPortrait(
    enemyKey: String,
    enemyName: String,
    accentColor: Color,
    discovered: Boolean = true,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val archetype = classifyEnemyPixelArchetype(enemyKey, enemyName)
    Surface(
        color = ArcadePixelOutline,
        border = BorderStroke(2.dp, if (discovered) accentColor else accentColor.copy(alpha = 0.42f)),
        shape = ArcadePixelShapeSmall,
        modifier = modifier.size(size),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .padding(1.5.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        contentDescription = if (discovered) "$enemyName HD pixel portrait" else "Undiscovered enemy silhouette"
                    },
            ) {
                val w = this.size.width
                val h = this.size.height
                val cell = (minOf(w, h) / 24f).coerceAtLeast(1f)
                val ox = (w - cell * 24f) * 0.5f
                val oy = (h - cell * 24f) * 0.5f

                // Arcade portrait backdrop
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0D18),
                            if (discovered) accentColor.copy(alpha = 0.25f) else Color(0xFF171C28),
                            Color(0xFF05070E),
                        ),
                    ),
                )

                fun px(x: Int, y: Int, pw: Int = 1, ph: Int = 1, color: Color) {
                    val effective = if (discovered) color else {
                        if (color == ArcadePixelOutline) ArcadePixelOutline else Color(0xFF2B3242)
                    }
                    drawRect(
                        color = effective,
                        topLeft = Offset(ox + x * cell, oy + y * cell),
                        size = Size(pw * cell + 0.4f, ph * cell + 0.4f),
                    )
                }

                when (archetype) {
                    EnemyPixelArchetype.LORD_ZEDD -> drawLordZeddPixelPortrait(::px)
                    EnemyPixelArchetype.GOLDAR -> drawGoldarPixelPortrait(::px)
                    EnemyPixelArchetype.PUTTY -> drawPuttyPixelPortrait(::px)
                    EnemyPixelArchetype.TENGA -> drawTengaPixelPortrait(::px)
                    EnemyPixelArchetype.MESOGOG -> drawMesogogPixelPortrait(::px)
                    EnemyPixelArchetype.TYRANNODRONE -> drawTyrannodronePixelPortrait(::px)
                    EnemyPixelArchetype.KRYBOT -> drawKrybotPixelPortrait(::px)
                    EnemyPixelArchetype.GRUUMM -> drawGruummPixelPortrait(::px)
                    EnemyPixelArchetype.KELZAK -> drawKelzakPixelPortrait(::px)
                    EnemyPixelArchetype.PSYCHO -> drawPsychoPixelPortrait(::px, accentColor)
                    EnemyPixelArchetype.ECLIPTOR -> drawEcliptorPixelPortrait(::px)
                    EnemyPixelArchetype.DRAKKON -> drawDrakkonPixelPortrait(::px)
                    EnemyPixelArchetype.MORTO_MYSTIC -> drawMysticBossPixelPortrait(::px, accentColor)
                    EnemyPixelArchetype.KAIJU_COLOSSUS -> drawColossusPixelPortrait(::px, accentColor)
                }

                // Glowing eyes remain faintly visible even on undiscovered silhouettes for arcade mystery
                if (!discovered) {
                    drawRect(accentColor.copy(alpha = 0.8f), Offset(ox + 8 * cell, oy + 11 * cell), Size(3 * cell, 2 * cell))
                    drawRect(accentColor.copy(alpha = 0.8f), Offset(ox + 13 * cell, oy + 11 * cell), Size(3 * cell, 2 * cell))
                }
            }
        }
    }
}

private typealias PixelPlotter = (x: Int, y: Int, pw: Int, ph: Int, color: Color) -> Unit

private fun drawLordZeddPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val crimson = Color(0xFFC81B2C)
    val crimsonDark = Color(0xFF7B0E1A)
    val chrome = Color(0xFFDCE4F2)
    val chromeShadow = Color(0xFF7E8BA3)
    val brain = Color(0xFFE58C9A)
    val visor = Color(0xFFFF2438)

    px(6, 2, 12, 19, outline)
    // Exposed cranium + Z-crest
    px(8, 3, 8, 4, brain)
    px(10, 2, 4, 2, chrome)
    px(7, 6, 10, 13, crimson)
    px(7, 13, 10, 6, crimsonDark)
    // Chrome jaw & skull ribs
    px(6, 7, 12, 3, chrome)
    px(7, 10, 10, 3, outline)
    // Glowing red visor slit
    px(8, 11, 8, 2, visor)
    px(10, 11, 4, 1, Color(0xFFFFB0B8))
    // Chrome faceplate grille
    px(7, 14, 10, 6, chrome)
    px(8, 15, 8, 4, chromeShadow)
    px(9, 16, 6, 1, outline)
    px(9, 18, 6, 1, outline)
    // Z-staff glint corner
    px(19, 3, 3, 2, MorphinGold)
    px(18, 5, 3, 2, MorphinGold)
    px(19, 7, 2, 12, chromeShadow)
}

private fun drawGoldarPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val gold = Color(0xFFFFCA28)
    val goldDark = Color(0xFFB28000)
    val blueFace = Color(0xFF4267B2)
    val ruby = Color(0xFFFF2A4B)
    // Wing silhouettes
    px(1, 5, 4, 12, outline)
    px(2, 6, 3, 9, goldDark)
    px(19, 5, 4, 12, outline)
    px(19, 6, 3, 9, goldDark)
    // Helmet dome
    px(5, 3, 14, 18, outline)
    px(6, 4, 12, 6, gold)
    px(10, 2, 4, 4, gold)
    px(11, 3, 2, 2, ruby)
    // Fierce blue face & fangs
    px(7, 10, 10, 8, blueFace)
    px(8, 11, 3, 2, ruby)
    px(13, 11, 3, 2, ruby)
    px(8, 15, 8, 3, outline)
    px(9, 15, 2, 2, Color.White)
    px(13, 15, 2, 2, Color.White)
    px(6, 18, 12, 3, goldDark)
}

private fun drawPuttyPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val clay = Color(0xFF9EA5B0)
    val clayLight = Color(0xFFC8D0DC)
    val clayDark = Color(0xFF626A78)
    px(6, 3, 12, 18, outline)
    px(7, 4, 10, 15, clay)
    px(8, 4, 7, 4, clayLight)
    px(7, 14, 10, 5, clayDark)
    // Hollow dark eyes & blank mask seams
    px(8, 10, 3, 2, outline)
    px(13, 10, 3, 2, outline)
    px(10, 15, 4, 1, outline)
    // Z-Putty chest medallion hint
    px(9, 19, 6, 3, Color(0xFF282D38))
    px(10, 20, 4, 1, Color.White)
}

private fun drawTengaPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val feather = Color(0xFF3E3552)
    val featherHi = Color(0xFF6B5D8A)
    val beak = Color(0xFFFFB300)
    px(5, 3, 14, 18, outline)
    px(6, 4, 12, 14, feather)
    px(7, 4, 10, 4, featherHi)
    // Sharp eyes
    px(7, 9, 3, 2, Color(0xFFFF4D4D))
    px(14, 9, 3, 2, Color(0xFFFF4D4D))
    // Hooked golden beak
    px(9, 11, 6, 5, beak)
    px(10, 16, 4, 2, Color(0xFFD48800))
}

private fun drawMesogogPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val scale = Color(0xFF7B8E4C)
    val scaleHi = Color(0xFFA9BE6B)
    val scaleDark = Color(0xFF47572A)
    val jaw = Color(0xFFD6C89A)
    px(5, 3, 14, 18, outline)
    // Crest frills
    px(4, 4, 3, 6, scaleDark)
    px(17, 4, 3, 6, scaleDark)
    px(6, 4, 12, 14, scale)
    px(8, 5, 8, 4, scaleHi)
    // Reptilian eyes
    px(8, 10, 3, 2, ArcadeNeonGold)
    px(13, 10, 3, 2, ArcadeNeonGold)
    px(9, 10, 1, 2, outline)
    px(14, 10, 1, 2, outline)
    // Snout & teeth
    px(7, 14, 10, 5, jaw)
    px(8, 16, 8, 2, outline)
    px(9, 16, 1, 2, Color.White)
    px(11, 16, 2, 2, Color.White)
    px(14, 16, 1, 2, Color.White)
}

private fun drawTyrannodronePixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val hide = Color(0xFF5D6A4A)
    val bone = Color(0xFFD8D0B8)
    px(6, 4, 12, 17, outline)
    px(7, 5, 10, 14, hide)
    px(8, 6, 8, 4, bone)
    px(8, 11, 3, 2, RangerCrimson)
    px(13, 11, 3, 2, RangerCrimson)
    px(8, 15, 8, 3, bone)
    px(9, 16, 6, 1, outline)
}

private fun drawKrybotPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val steel = Color(0xFF6B7B94)
    val steelHi = Color(0xFFB5C7E0)
    px(6, 3, 12, 18, outline)
    px(7, 4, 10, 15, steel)
    px(8, 5, 8, 3, steelHi)
    // Single Cyclops glowing optic
    px(7, 9, 10, 4, outline)
    px(8, 10, 8, 2, ArcadeNeonCyan)
    px(11, 10, 2, 2, Color.White)
    px(8, 15, 8, 3, Color(0xFF3E4B61))
}

private fun drawGruummPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val bone = Color(0xFFD9C7B0)
    val armor = Color(0xFF422C54)
    // Curved horns
    px(2, 2, 4, 6, bone)
    px(18, 2, 4, 6, bone)
    px(6, 4, 12, 17, outline)
    px(7, 5, 10, 14, armor)
    px(8, 7, 8, 7, bone)
    px(8, 10, 3, 2, RangerCrimson)
    px(13, 10, 3, 2, RangerCrimson)
    px(8, 15, 8, 3, outline)
}

private fun drawKelzakPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val hood = Color(0xFF282E42)
    val trim = Color(0xFF8C2D46)
    px(5, 3, 14, 18, outline)
    px(6, 4, 12, 16, hood)
    px(6, 5, 12, 2, trim)
    px(8, 10, 8, 3, outline)
    px(9, 11, 2, 1, ArcadeNeonGold)
    px(13, 11, 2, 1, ArcadeNeonGold)
    px(8, 15, 8, 4, Color(0xFF495470))
}

private fun drawPsychoPixelPortrait(px: PixelPlotter, accent: Color) {
    val outline = ArcadePixelOutline
    val visor = Color(0xFF0A0D16)
    px(5, 3, 14, 18, outline)
    px(6, 4, 12, 16, accent)
    // Jagged Psycho crest
    px(9, 2, 6, 3, Color.White)
    px(7, 9, 10, 5, visor)
    px(8, 10, 3, 2, ArcadeNeonGold)
    px(13, 10, 3, 2, ArcadeNeonGold)
    // Dark jagged jawplate
    px(8, 15, 8, 4, Color(0xFF242A3A))
    px(9, 16, 6, 1, Color.White)
}

private fun drawEcliptorPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val armor = Color(0xFF1D2330)
    val circuit = DragonEmerald
    px(5, 3, 14, 18, outline)
    px(6, 4, 12, 16, armor)
    // Neon green cybernetic lines
    px(8, 5, 2, 5, circuit)
    px(14, 5, 2, 5, circuit)
    px(7, 10, 10, 3, outline)
    px(8, 11, 3, 2, RangerCrimson)
    px(13, 11, 3, 2, RangerCrimson)
    px(9, 15, 6, 3, circuit.copy(alpha = 0.7f))
}

private fun drawDrakkonPixelPortrait(px: PixelPlotter) {
    val outline = ArcadePixelOutline
    val white = Color(0xFFEFF3FA)
    val green = DragonEmerald
    val gold = ArcadeNeonGold
    px(5, 3, 14, 18, outline)
    px(6, 4, 12, 15, white)
    // Split Green/Gold Dragon Crown
    px(7, 4, 10, 4, green)
    px(9, 3, 6, 3, gold)
    px(7, 10, 10, 4, outline)
    px(8, 11, 8, 2, Color(0xFF1A1F2E))
    px(9, 11, 2, 1, gold)
    px(13, 11, 2, 1, gold)
    px(8, 16, 8, 3, gold)
}

private fun drawMysticBossPixelPortrait(px: PixelPlotter, accent: Color) {
    val outline = ArcadePixelOutline
    val armor = Color(0xFF3A1E54)
    px(5, 2, 14, 19, outline)
    px(7, 2, 2, 5, accent)
    px(15, 2, 2, 5, accent)
    px(6, 5, 12, 15, armor)
    px(8, 10, 3, 2, ArcadeNeonCyan)
    px(13, 10, 3, 2, ArcadeNeonCyan)
    px(8, 14, 8, 4, accent.copy(alpha = 0.85f))
}

private fun drawColossusPixelPortrait(px: PixelPlotter, accent: Color) {
    val outline = ArcadePixelOutline
    val steel = Color(0xFF354159)
    px(4, 3, 16, 18, outline)
    px(5, 4, 14, 16, steel)
    px(6, 5, 12, 4, accent)
    // Glowing reactor visor
    px(6, 10, 12, 4, outline)
    px(7, 11, 10, 2, CyberCyan)
    px(10, 11, 4, 2, Color.White)
    // Heavy steel mandible
    px(7, 15, 10, 4, Color(0xFF566785))
    px(8, 17, 8, 1, outline)
}
