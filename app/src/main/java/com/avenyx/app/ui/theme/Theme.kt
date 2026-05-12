package com.avenyx.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(

    primary = PrimaryGreen,
    secondary = SecondaryGreen,
    tertiary = AccentMint,

    background = Background,
    surface = SurfaceWhite,
    surfaceVariant = Color(0xFFF1F5F9),

    onPrimary = SurfaceWhite,
    onSecondary = SurfaceWhite,

    onBackground = TextPrimary,
    onSurface = TextPrimary,

    outline = CardBorder,

    error = ErrorRed
)

private val DarkColors = darkColorScheme(

    // PREMIUM DARK ACCENTS
    primary = DarkAccent,
    secondary = DarkAccentSoft,
    tertiary = DarkAccentSoft,

    // BACKGROUNDS
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkCard,

    // TEXT
    onPrimary = Color.White,
    onSecondary = Color.White,

    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,

    // BORDERS
    outline = Color(0xFF2A3441),

    error = ErrorRed
)

@Composable
fun AvenyXTheme(

    themeMode: String,

    content: @Composable () -> Unit
) {

    val darkTheme = when (themeMode) {

        ThemePreference.DARK -> true

        ThemePreference.LIGHT -> false

        else -> isSystemInDarkTheme()
    }

    val colors =

        if (darkTheme)
            DarkColors
        else
            LightColors

    MaterialTheme(

        colorScheme = colors,

        typography = Typography,

        content = content
    )
}