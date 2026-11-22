package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF042218),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldLight,
    secondary = IndigoLight,
    onSecondary = Color(0xFF101340),
    secondaryContainer = IndigoContainerDark,
    onSecondaryContainer = IndigoLight,
    tertiary = GoldBright,
    onTertiary = Color(0xFF2B1700),
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = GoldBright,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = CardSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = ElevatedCardDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDark,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = Color(0xFF022C22),
    secondary = IndigoSecondary,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainerLight,
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = GoldAccent,
    onTertiary = Color(0xFF2B1700),
    tertiaryContainer = GoldContainerLight,
    onTertiaryContainer = Color(0xFF451A03),
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = CardSurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = Color(0xFFEEF2F9),
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

val BrainBucksShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BrainBucksTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BrainBucksShapes,
        content = content
    )
}
