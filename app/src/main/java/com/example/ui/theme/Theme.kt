package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = FantaOrange,
    onPrimary = Color.White,
    primaryContainer = FantaOrangeDark,
    onPrimaryContainer = Color.White,
    secondary = FantaYellow,
    onSecondary = Color.Black,
    tertiary = FantaBlue,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF38384A)
)

private val LightColorScheme = darkColorScheme( // We enforce vibrant dark mode as default for sleek calculator design
    primary = FantaOrange,
    onPrimary = Color.White,
    primaryContainer = FantaOrangeDark,
    onPrimaryContainer = Color.White,
    secondary = FantaYellow,
    onSecondary = Color.Black,
    tertiary = FantaBlue,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF38384A)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set false to preserve our custom vibrant Fanta branding
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

