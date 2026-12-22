package io.github.prateekthakur272.magnet.app.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ActionGreen,
    onPrimary = InkPrimary,
    secondary = HighlightAmber,
    onSecondary = InkPrimary,
    tertiary = StickerBlue,
    onTertiary = Color.White,
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkCanvas,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkInkPrimary,
    outlineVariant = DarkInkRule,
    error = AlertRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = ActionGreen,
    onPrimary = InkPrimary,
    secondary = HighlightAmber,
    onSecondary = InkPrimary,
    tertiary = StickerBlue,
    onTertiary = Color.White,
    background = PaperCanvas,
    onBackground = InkPrimary,
    surface = PaperCanvas,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurface,
    onSurfaceVariant = InkSecondary,
    outline = InkPrimary,
    outlineVariant = InkRule,
    error = AlertRed,
    onError = Color.White
)

object MagnetThemeTokens {
    val colors: MagnetExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMagnetColors.current
}

@Composable
fun MagnetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkMagnetColors else LightMagnetColors

    CompositionLocalProvider(LocalMagnetColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MagnetShapes,
            content = content
        )
    }
}
