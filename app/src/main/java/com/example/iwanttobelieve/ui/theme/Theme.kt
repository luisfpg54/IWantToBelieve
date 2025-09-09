package com.example.iwanttobelieve.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Esquema de cores dark (sempre escuro)
private val DarkColors = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimary,
    secondary = SecondaryDark,
    onSecondary = OnSecondary,
    background = BackgroundDark,
    onBackground = OnBackground,
    surface = SurfaceDark,
    onSurface = OnSurface,
    error = ErrorDark,
    onError = OnError
)

// Esquema de cores claro (opcional, mas mantido para fallback)
private val LightColors = lightColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimary,
    secondary = SecondaryDark,
    onSecondary = OnSecondary,
    background = BackgroundDark,
    onBackground = OnBackground,
    surface = SurfaceDark,
    onSurface = OnSurface,
    error = ErrorDark,
    onError = OnError
)

@Composable
fun IWantToBelieveTheme(
    darkTheme: Boolean = true,    // Sempre escuro
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
