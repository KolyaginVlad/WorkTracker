package ru.kolyagin.worktracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val darkColorPalette = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimaryHighEmphasis,
    primaryContainer = Primary,
    onPrimaryContainer = OnPrimaryHighEmphasis,
    secondary = Secondary,
    onSecondary = OnPrimaryHighEmphasis,
    secondaryContainer = Secondary,
    onSecondaryContainer = OnPrimaryHighEmphasis,
    tertiary = Secondary,
    onTertiary = OnPrimaryHighEmphasis,
    background = Background,
    onBackground = SurfaceHighEmphasis,
    surface = OnPrimaryHighEmphasis,
    onSurface = SurfaceHighEmphasis,
    surfaceVariant = Background,
    onSurfaceVariant = SurfaceMediumEmphasis,
    outline = PrimaryVariantDisabled,
    error = Red,
    onError = OnPrimaryHighEmphasis
)

private val lightColorPalette = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimaryHighEmphasis,
    primaryContainer = Primary,
    onPrimaryContainer = OnPrimaryHighEmphasis,
    secondary = Secondary,
    onSecondary = OnPrimaryHighEmphasis,
    secondaryContainer = Secondary,
    onSecondaryContainer = OnPrimaryHighEmphasis,
    tertiary = Secondary,
    onTertiary = OnPrimaryHighEmphasis,
    background = Background,
    onBackground = SurfaceHighEmphasis,
    surface = OnPrimaryHighEmphasis,
    onSurface = SurfaceHighEmphasis,
    surfaceVariant = Background,
    onSurfaceVariant = SurfaceMediumEmphasis,
    outline = PrimaryVariantDisabled,
    error = Red,
    onError = OnPrimaryHighEmphasis
    /* Other default colors to override
    background = Color.White,
    surface = Color.White,

    onBackground = Color.Black,
    onSurface = Color.Black,
    */
)

@Composable
fun WorkTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkColorPalette
    } else {
        lightColorPalette
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
