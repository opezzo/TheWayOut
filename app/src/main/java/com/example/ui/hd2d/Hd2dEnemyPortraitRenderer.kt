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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.ObsidianVoid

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
 * Framed 64x64 Option B HD Pixel-Art Enemy / Elite / Boss Portrait used throughout the Combat Codex,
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
                val sidePx = minOf(w, h) * 0.90f

                // Arcade portrait backdrop
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0D18),
                            if (discovered) accentColor.copy(alpha = 0.28f) else Color(0xFF171C28),
                            Color(0xFF05070E),
                        ),
                    ),
                )

                val key = "optB_ep64:${archetype.name}:${if (discovered) 1 else 0}:${accentColor.hashCode()}"
                val bitmap = OptionBSpriteBitmapCache.getOrRender(key) {
                    OptionBEnemyRenderer.renderEnemyPortraitCanvas(
                        enemyKey = enemyKey,
                        enemyName = enemyName,
                        accentColor = accentColor,
                        discovered = discovered,
                    )
                }
                drawOptionBPixelBitmap(
                    bitmap = bitmap,
                    center = Offset(w * 0.50f, h * 0.52f),
                    drawWidthPx = sidePx,
                    drawHeightPx = sidePx,
                )

                // Glowing arcade eyes remain faintly visible even on undiscovered silhouettes
                if (!discovered) {
                    val eyeW = sidePx * 0.14f
                    val eyeH = sidePx * 0.08f
                    drawRect(accentColor.copy(alpha = 0.82f), Offset(w * 0.30f, h * 0.48f), Size(eyeW, eyeH))
                    drawRect(accentColor.copy(alpha = 0.82f), Offset(w * 0.56f, h * 0.48f), Size(eyeW, eyeH))
                }
            }
        }
    }
}

