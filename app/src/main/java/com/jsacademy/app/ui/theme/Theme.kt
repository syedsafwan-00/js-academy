package com.jsacademy.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.jsacademy.app.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = JsPurple,
    onPrimary = Color.White,
    primaryContainer = JsPurpleContainerDark,
    onPrimaryContainer = JsPurpleLight,
    secondary = JsBlue,
    onSecondary = Color(0xFF042233),
    secondaryContainer = JsBlueContainerDark,
    onSecondaryContainer = JsBlueLight,
    tertiary = SuccessGreen,
    onTertiary = Color(0xFF052E16),
    tertiaryContainer = SuccessContainerDark,
    onTertiaryContainer = SuccessGreen,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceElevated,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF252D40),
    outline = DarkSurfaceBorder,
    outlineVariant = Color(0xFF1E2433),
    error = ErrorRose,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFDA4AF)
)

private val LightColorScheme = lightColorScheme(
    primary = JsPurpleDark,
    onPrimary = Color.White,
    primaryContainer = JsPurpleContainerLight,
    onPrimaryContainer = JsPurpleDark,
    secondary = JsBlueDark,
    onSecondary = Color.White,
    secondaryContainer = JsBlueContainerLight,
    onSecondaryContainer = JsBlueDark,
    tertiary = SuccessGreenDark,
    onTertiary = Color.White,
    tertiaryContainer = SuccessContainerLight,
    onTertiaryContainer = SuccessGreenDark,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurfaceElevated,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDDE3F0),
    outline = LightSurfaceBorder,
    outlineVariant = Color(0xFFE5EAF4),
    error = ErrorRoseDark,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorRoseDark
)

@Composable
fun JSAcademyTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val syntaxColors = if (darkTheme) DarkSyntaxColors else LightSyntaxColors
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalSyntaxColors provides syntaxColors,
        LocalSemanticColors provides semanticColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JSAcademyTypography,
            shapes = JSAcademyShapes,
            content = content
        )
    }
}

object JSAcademyThemeExtras {
    val syntax: SyntaxColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSyntaxColors.current

    val semantic: SemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSemanticColors.current
}
