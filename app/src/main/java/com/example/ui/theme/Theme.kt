package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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

private val RangerShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun RangerSagaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RangerColorScheme,
        typography = RangerTypography,
        shapes = RangerShapes,
        content = content,
    )
}
