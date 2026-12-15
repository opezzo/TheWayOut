package com.example.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private val RangerColorScheme = darkColorScheme(
    primary = RangerCrimson,
    onPrimary = Color.White,
    primaryContainer = RangerCrimsonDark,
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = DragonEmerald,
    onSecondary = ObsidianVoid,
    secondaryContainer = Color(0xFF0A4720),
    onSecondaryContainer = Color(0xFFB8F7CC),
    tertiary = MorphinGold,
    onTertiary = ObsidianVoid,
    tertiaryContainer = Color(0xFF574600),
    onTertiaryContainer = Color(0xFFFFF0A6),
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = CommandDeck,
    onSurface = TextPrimary,
    surfaceVariant = SteelSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SteelSurface,
    surfaceContainerHigh = SteelElevated,
    outline = BorderSteel,
    error = DangerRed,
    onError = Color.White,
)

val ArcadePixelShapeSmall = RoundedCornerShape(2.dp)
val ArcadePixelShapeMedium = CutCornerShape(4.dp)
val ArcadePixelShapeLarge = CutCornerShape(6.dp)

private val RangerShapes = Shapes(
    extraSmall = ArcadePixelShapeSmall,
    small = ArcadePixelShapeSmall,
    medium = ArcadePixelShapeMedium,
    large = ArcadePixelShapeLarge,
    extraLarge = ArcadePixelShapeLarge,
)

private val LocalRootSystemFontScale = staticCompositionLocalOf<Float?> { null }
val LocalFontFamilyMode = staticCompositionLocalOf { "arcade" }

const val MIN_PLAYER_FONT_SCALE: Float = 0.85f
const val MAX_PLAYER_FONT_SCALE: Float = 1.35f
const val MIN_EFFECTIVE_FONT_SCALE: Float = 0.75f
const val MAX_EFFECTIVE_FONT_SCALE: Float = 1.65f

/**
 * Single authoritative font-scale resolver combining Android's system accessibility
 * [systemFontScale] with the player's in-game [playerFontSizeScale] preference.
 */
fun resolveEffectiveFontScale(
    systemFontScale: Float,
    playerFontSizeScale: Float,
): Float {
    val safeSystem = systemFontScale.takeIf { it.isFinite() && it > 0f }?.coerceIn(0.80f, 1.50f) ?: 1.0f
    val safePlayer = playerFontSizeScale.takeIf { it.isFinite() && it > 0f }
        ?.coerceIn(MIN_PLAYER_FONT_SCALE, MAX_PLAYER_FONT_SCALE) ?: 1.0f
    return (safeSystem * safePlayer).coerceIn(MIN_EFFECTIVE_FONT_SCALE, MAX_EFFECTIVE_FONT_SCALE)
}

fun createScaledTypography(scale: Float, familyMode: String): Typography {
    val displayFamily = if (familyMode == "clean") FontFamily.Default else PixelifySansFamily
    val bodyFamily = if (familyMode == "clean") FontFamily.Default else ChakraPetchFamily
    val monoFamily = if (familyMode == "clean") FontFamily.Default else JetBrainsMonoFamily

    fun scaleStyle(style: TextStyle, fam: FontFamily): TextStyle {
        return style.copy(
            fontFamily = fam,
            fontSize = style.fontSize * scale,
            lineHeight = style.lineHeight * scale,
        )
    }

    return Typography(
        displaySmall = scaleStyle(RangerTypography.displaySmall, displayFamily),
        headlineMedium = scaleStyle(RangerTypography.headlineMedium, displayFamily),
        headlineSmall = scaleStyle(RangerTypography.headlineSmall, displayFamily),
        titleLarge = scaleStyle(RangerTypography.titleLarge, displayFamily),
        titleMedium = scaleStyle(RangerTypography.titleMedium, displayFamily),
        titleSmall = scaleStyle(RangerTypography.titleSmall, displayFamily),
        bodyLarge = scaleStyle(RangerTypography.bodyLarge, bodyFamily),
        bodyMedium = scaleStyle(RangerTypography.bodyMedium, bodyFamily),
        bodySmall = scaleStyle(RangerTypography.bodySmall, bodyFamily),
        labelLarge = scaleStyle(RangerTypography.labelLarge, displayFamily),
        labelMedium = scaleStyle(RangerTypography.labelMedium, monoFamily),
        labelSmall = scaleStyle(RangerTypography.labelSmall, bodyFamily),
    )
}

@Composable
fun RangerSagaTheme(
    fontSizeScale: Float = 1.0f,
    textFontFamily: String = "arcade",
    content: @Composable () -> Unit,
) {
    val currentDensity = LocalDensity.current
    val rootSystemFontScale = LocalRootSystemFontScale.current ?: currentDensity.fontScale
    val effectiveFontScale = remember(rootSystemFontScale, fontSizeScale) {
        resolveEffectiveFontScale(
            systemFontScale = rootSystemFontScale,
            playerFontSizeScale = fontSizeScale,
        )
    }
    val scaledDensity = remember(currentDensity.density, effectiveFontScale) {
        Density(
            density = currentDensity.density,
            fontScale = effectiveFontScale,
        )
    }
    // Keep MaterialTheme.typography at scale = 1.0f because LocalDensity.fontScale
    // uniformly scales every sp unit (both MaterialTheme styles and explicit sp styles).
    val typography = remember(textFontFamily) {
        createScaledTypography(1.0f, textFontFamily)
    }
    CompositionLocalProvider(
        LocalRootSystemFontScale provides rootSystemFontScale,
        LocalFontFamilyMode provides textFontFamily,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = RangerColorScheme,
            typography = typography,
            shapes = RangerShapes,
            content = content,
        )
    }
}
