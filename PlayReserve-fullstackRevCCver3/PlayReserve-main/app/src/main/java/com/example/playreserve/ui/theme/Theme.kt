package com.example.playreserve.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkSurface = Color(0xFF1E293B)
private val DarkSurfaceVariant = Color(0xFF334155)

private val DarkColorScheme = darkColorScheme(
    primary = PlayGreen,
    onPrimary = PlayBlueDark,
    primaryContainer = PlayGreenDark,
    onPrimaryContainer = PlayGreenLight,

    secondary = PlayBlueLight,
    onSecondary = PlayBlueDark,
    secondaryContainer = PlayBlue,
    onSecondaryContainer = PlayBlueLight,

    tertiary = PlayOrange,
    onTertiary = PlayBlueDark,
    tertiaryContainer = PlayOrange,
    onTertiaryContainer = PlayOrangeLight,

    error = PlayRedLight,
    onError = PlayBlueDark,
    errorContainer = PlayRed,
    onErrorContainer = PlayRedLight,

    background = PlayBlueDark,
    onBackground = PlaySurface,

    surface = DarkSurface,
    onSurface = PlaySurface,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = PlaySurfaceVariant,

    outline = PlaySurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = PlayGreen,
    onPrimary = PlaySurface,
    primaryContainer = PlayGreenLight,
    onPrimaryContainer = PlayGreenDark,

    secondary = PlayBlue,
    onSecondary = PlaySurface,
    secondaryContainer = PlayBlueLight,
    onSecondaryContainer = PlayBlueDark,

    tertiary = PlayOrange,
    onTertiary = PlaySurface,
    tertiaryContainer = PlayOrangeLight,
    onTertiaryContainer = PlayOrange,

    error = PlayRed,
    onError = PlaySurface,
    errorContainer = PlayRedLight,
    onErrorContainer = PlayRed,

    background = PlayGrayBackground,
    onBackground = PlayTextDark,

    surface = PlaySurface,
    onSurface = PlayTextDark,

    surfaceVariant = PlaySurfaceVariant,
    onSurfaceVariant = PlayTextMuted,

    outline = PlayTextMuted
)

@Composable
fun PlayReserveTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current

    if (!view.isInEditMode) {
        val window = (view.context as Activity).window

        window.statusBarColor = colorScheme.background.toArgb()
        window.navigationBarColor = colorScheme.background.toArgb()

        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}