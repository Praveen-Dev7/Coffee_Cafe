package com.example.coffeeapp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = CaramelOrange,
    onPrimary = Color.White,
    primaryContainer = CaramelLight,
    onPrimaryContainer = CaramelOrangeDark,
    secondary = DarkEspresso,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = TextDark,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = CardWhite,
    onSurface = TextDark,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextMuted
)

private val DarkColors = darkColorScheme(
    primary = CaramelOrange,
    onPrimary = Color.White,
    primaryContainer = CardDark,
    onPrimaryContainer = CaramelLight,
    secondary = SoftCream,
    onSecondary = CinematicDark,
    secondaryContainer = SurfaceDark,
    onSecondaryContainer = BackgroundLight,
    background = CinematicDark,
    onBackground = BackgroundLight,
    surface = CardDark,
    onSurface = BackgroundLight,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = SoftCream
)

@Composable
fun CoffeeTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CoffeeTypography,
        content = content
    )
}
