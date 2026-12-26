package com.jsacademy.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand Accents
val JsPurple = Color(0xFF8B5CF6)
val JsPurpleLight = Color(0xFFA78BFA)
val JsPurpleDark = Color(0xFF6D28D9)
val JsPurpleContainerDark = Color(0xFF231942)
val JsPurpleContainerLight = Color(0xFFEDE9FE)

val JsBlue = Color(0xFF38BDF8)
val JsBlueLight = Color(0xFF7DD3FC)
val JsBlueDark = Color(0xFF0284C7)
val JsBlueContainerDark = Color(0xFF0E2940)
val JsBlueContainerLight = Color(0xFFE0F2FE)

// Dark Surfaces (Deep Charcoal)
val DarkBackground = Color(0xFF0B0D12)
val DarkSurface = Color(0xFF11141C)
val DarkSurfaceElevated = Color(0xFF171B26)
val DarkSurfaceHigh = Color(0xFF1E2433)
val DarkSurfaceBorder = Color(0xFF272E42)
val DarkTextPrimary = Color(0xFFF1F5F9)
val DarkTextSecondary = Color(0xFF94A3B8)
val DarkTextMuted = Color(0xFF64748B)

// Light Surfaces
val LightBackground = Color(0xFFF6F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFF1F3F9)
val LightSurfaceHigh = Color(0xFFE8ECF5)
val LightSurfaceBorder = Color(0xFFD9DFEE)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
val LightTextMuted = Color(0xFF64748B)

// Semantic Colors
val SuccessGreen = Color(0xFF22C55E)
val SuccessGreenDark = Color(0xFF15803D)
val SuccessContainerDark = Color(0xFF0E2A1B)
val SuccessContainerLight = Color(0xFFDCFCE7)

val WarningAmber = Color(0xFFF59E0B)
val WarningAmberDark = Color(0xFFB45309)
val WarningContainerDark = Color(0xFF2E210A)
val WarningContainerLight = Color(0xFFFEF3C7)

val ErrorRose = Color(0xFFF43F5E)
val ErrorRoseDark = Color(0xFFBE123C)
val ErrorContainerDark = Color(0xFF33111B)
val ErrorContainerLight = Color(0xFFFFE4E6)

val StreakOrange = Color(0xFFFB923C)

@Immutable
data class SyntaxColors(
    val background: Color,
    val gutterBackground: Color,
    val lineNumber: Color,
    val plain: Color,
    val keyword: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val function: Color,
    val typeOrBuiltIn: Color,
    val operator: Color,
    val booleanOrNull: Color,
    val consoleLog: Color,
    val consoleWarn: Color,
    val consoleError: Color,
    val consoleInfo: Color,
    val border: Color
)

val DarkSyntaxColors = SyntaxColors(
    background = Color(0xFF0D1017),
    gutterBackground = Color(0xFF090C12),
    lineNumber = Color(0xFF475569),
    plain = Color(0xFFE2E8F0),
    keyword = Color(0xFFC084FC),
    string = Color(0xFF4ADE80),
    number = Color(0xFFFB923C),
    comment = Color(0xFF64748B),
    function = Color(0xFF38BDF8),
    typeOrBuiltIn = Color(0xFFFBBF24),
    operator = Color(0xFF94A3B8),
    booleanOrNull = Color(0xFFF472B6),
    consoleLog = Color(0xFFE2E8F0),
    consoleWarn = Color(0xFFFBBF24),
    consoleError = Color(0xFFFB7185),
    consoleInfo = Color(0xFF38BDF8),
    border = Color(0xFF1F2638)
)

val LightSyntaxColors = SyntaxColors(
    background = Color(0xFFF8FAFC),
    gutterBackground = Color(0xFFF1F5F9),
    lineNumber = Color(0xFF94A3B8),
    plain = Color(0xFF1E293B),
    keyword = Color(0xFF7C3AED),
    string = Color(0xFF15803D),
    number = Color(0xFFC2410C),
    comment = Color(0xFF64748B),
    function = Color(0xFF0369A1),
    typeOrBuiltIn = Color(0xFFB45309),
    operator = Color(0xFF475569),
    booleanOrNull = Color(0xFFBE185D),
    consoleLog = Color(0xFF0F172A),
    consoleWarn = Color(0xFFB45309),
    consoleError = Color(0xFFBE123C),
    consoleInfo = Color(0xFF0369A1),
    border = Color(0xFFCBD5E1)
)

@Immutable
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val streak: Color,
    val cardBorder: Color,
    val textMuted: Color
)

val DarkSemanticColors = SemanticColors(
    success = SuccessGreen,
    successContainer = SuccessContainerDark,
    warning = WarningAmber,
    warningContainer = WarningContainerDark,
    error = ErrorRose,
    errorContainer = ErrorContainerDark,
    streak = StreakOrange,
    cardBorder = DarkSurfaceBorder,
    textMuted = DarkTextMuted
)

val LightSemanticColors = SemanticColors(
    success = SuccessGreenDark,
    successContainer = SuccessContainerLight,
    warning = WarningAmberDark,
    warningContainer = WarningContainerLight,
    error = ErrorRoseDark,
    errorContainer = ErrorContainerLight,
    streak = Color(0xFFEA580C),
    cardBorder = LightSurfaceBorder,
    textMuted = LightTextMuted
)

val LocalSyntaxColors = staticCompositionLocalOf { DarkSyntaxColors }
val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }
