package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val GfgDarkColorScheme = darkColorScheme(
    primary = GfgGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GfgGreenTint,
    onPrimaryContainer = GfgGreenMint,
    secondary = GfgGreenBright,
    onSecondary = Color(0xFF07150B),
    secondaryContainer = GfgSurfaceElevated,
    onSecondaryContainer = GfgTextPrimary,
    tertiary = GfgHashtagBlue,
    onTertiary = Color.White,
    tertiaryContainer = GfgHashtagBlueTint,
    onTertiaryContainer = GfgHashtagBlueLight,
    background = GfgCanvas,
    onBackground = GfgTextPrimary,
    surface = GfgSurfaceCard,
    onSurface = GfgTextPrimary,
    surfaceVariant = GfgSurfaceElevated,
    onSurfaceVariant = GfgTextSecondary,
    surfaceContainerLowest = GfgCanvas,
    surfaceContainerLow = GfgSurfaceNav,
    surfaceContainer = GfgSurfaceCard,
    surfaceContainerHigh = GfgSurfaceElevated,
    surfaceContainerHighest = Color(0xFF21342C),
    outline = GfgBorderHairline,
    outlineVariant = GfgBorderSubtle,
    error = GfgErrorRed,
    onError = Color.White,
    errorContainer = GfgErrorTint,
    onErrorContainer = GfgErrorRed,
)

val GfgShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun GfgConnectTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = GfgDarkColorScheme,
        typography = GfgTypography,
        shapes = GfgShapes,
        content = content,
    )
}
