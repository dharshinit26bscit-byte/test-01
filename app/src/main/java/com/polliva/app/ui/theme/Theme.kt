package com.polliva.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

val LocalPollivaDarkMode = staticCompositionLocalOf { false }

private val PollivaLightColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = PureWhite,
    primaryContainer = VioletMist,
    onPrimaryContainer = DeepPurple,
    secondary = ElectricBlue,
    onSecondary = PureWhite,
    secondaryContainer = IceBlue,
    onSecondaryContainer = ElectricBlue,
    tertiary = LuminousViolet,
    onTertiary = PureWhite,
    background = SoftAlabaster,
    onBackground = IndigoInk,
    surface = PureWhite,
    onSurface = IndigoInk,
    surfaceVariant = VioletMist,
    onSurfaceVariant = SlateViolet,
    outline = LavenderBorder,
    outlineVariant = LavenderBorder
)

private val PollivaDarkColorScheme = darkColorScheme(
    primary = LuminousViolet,
    onPrimary = PureWhite,
    primaryContainer = DeepPurple,
    onPrimaryContainer = CrispFrostText,
    secondary = SkyBlue,
    onSecondary = PureWhite,
    secondaryContainer = DeepIndigoCard,
    onSecondaryContainer = CrispFrostText,
    tertiary = SoftViolet,
    onTertiary = MidnightObsidian,
    background = MidnightObsidian,
    onBackground = CrispFrostText,
    surface = DeepIndigoCard,
    onSurface = CrispFrostText,
    surfaceVariant = DeepIndigoCard,
    onSurfaceVariant = MutedLavenderText,
    outline = DarkVioletBorder,
    outlineVariant = DarkVioletBorder
)

@Composable
fun PollivaTheme(
    darkTheme: Boolean = false,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = (if (darkTheme) MidnightObsidian else SoftAlabaster).toArgb()
            window.navigationBarColor = (if (darkTheme) DeepIndigoCard else PureWhite).toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val currentDensity = LocalDensity.current
    CompositionLocalProvider(
        LocalPollivaDarkMode provides darkTheme,
        LocalDensity provides Density(
            density = currentDensity.density,
            fontScale = currentDensity.fontScale * fontScale
        )
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) PollivaDarkColorScheme else PollivaLightColorScheme,
            typography = scaledPollivaTypography(fontScale),
            content = content
        )
    }
}
