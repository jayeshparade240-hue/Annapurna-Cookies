package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = CarePointPrimary,
    onPrimary = Color.White,
    primaryContainer = CarePointPrimaryContainer,
    onPrimaryContainer = CarePointOnPrimaryContainer,
    secondary = CarePointSecondary,
    onSecondary = Color.White,
    secondaryContainer = CarePointSecondaryContainer,
    onSecondaryContainer = CarePointOnSecondaryContainer,
    tertiary = CarePointTertiary,
    onTertiary = Color.White,
    tertiaryContainer = CarePointTertiaryContainer,
    onTertiaryContainer = CarePointOnTertiaryContainer,
    background = CarePointBackground,
    onBackground = CarePointOnBackground,
    surface = CarePointSurface,
    onSurface = CarePointOnSurface,
    surfaceVariant = CarePointSurfaceContainerHigh,
    onSurfaceVariant = CarePointOnSurfaceVariant,
    outline = CarePointOutline,
    outlineVariant = CarePointOutlineVariant,
    error = CarePointError,
    onError = Color.White,
    errorContainer = CarePointErrorContainer,
    onErrorContainer = Color(0xFF7A1710)
)

private val DarkColorScheme = darkColorScheme(
    primary = ButterYellow,
    onPrimary = DeepChocolate,
    primaryContainer = WarmCocoa,
    onPrimaryContainer = Cream,
    secondary = Caramel,
    onSecondary = DeepChocolate,
    secondaryContainer = Color(0xFF4F342A),
    onSecondaryContainer = ButterYellow,
    tertiary = Caramel,
    onTertiary = DeepChocolate,
    background = Color(0xFF1E1310),
    onBackground = Cream,
    surface = Color(0xFF1E1310),
    onSurface = Cream,
    surfaceVariant = Color(0xFF33211B),
    onSurfaceVariant = SoftBeige,
    outline = Color(0xFF9C8479),
    outlineVariant = Color(0xFF4B352D)
)

private val CarePointShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun CarePointTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CarePointTypography,
        shapes = CarePointShapes,
        content = content
    )
}
