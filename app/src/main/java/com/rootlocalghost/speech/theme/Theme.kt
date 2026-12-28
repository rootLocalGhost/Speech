package com.rootlocalghost.speech.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rootlocalghost.speech.data.AppFontOption
import com.rootlocalghost.speech.data.ThemeMode

val LocalSpeechExtendedColors = staticCompositionLocalOf { LightExtendedColors }

object SpeechThemeTokens {
    val extendedColors: SpeechExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSpeechExtendedColors.current
}

private val SpeechLightColorScheme = expressiveLightColorScheme().copy(
    primary = LightLimeAccent,
    onPrimary = LightOnLime,
    primaryContainer = LightLimeSoft,
    onPrimaryContainer = LightLimeText,
    secondary = LightLimeText,
    onSecondary = Color.White,
    secondaryContainer = LightBgElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightLimeText,
    onTertiary = Color.White,
    tertiaryContainer = LightLimeSoft,
    onTertiaryContainer = LightLimeText,
    error = LightDanger,
    onError = Color.White,
    errorContainer = Color(0xFFFFEAEA),
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBgCanvas,
    onBackground = LightTextPrimary,
    surface = LightBgCanvas,
    onSurface = LightTextPrimary,
    surfaceVariant = LightBgElevated,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightBgSurface,
    surfaceContainerLow = LightBgSurface,
    surfaceContainer = LightBgElevated,
    surfaceContainerHigh = Color(0xFFE4ECE0),
    surfaceContainerHighest = Color(0xFFDCE5D2),
    outline = Color(0xFF6B7B5C),
    outlineVariant = LightBorder
)

private val SpeechDarkColorScheme = darkColorScheme(
    primary = DarkLimeAccent,
    onPrimary = DarkOnLime,
    primaryContainer = DarkLimeSoft,
    onPrimaryContainer = DarkLimeText,
    secondary = DarkLimeText,
    onSecondary = DarkOnLime,
    secondaryContainer = DarkBgElevated,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkLimeHover,
    onTertiary = DarkOnLime,
    tertiaryContainer = DarkLimeSoft,
    onTertiaryContainer = DarkLimeText,
    error = DarkDanger,
    onError = Color(0xFF2B0B0B),
    errorContainer = Color(0xFF421414),
    onErrorContainer = Color(0xFFFFC2C2),
    background = DarkBgCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkBgCanvas,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkBgElevated,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF090C07),
    surfaceContainerLow = DarkBgSurface,
    surfaceContainer = DarkBgElevated,
    surfaceContainerHigh = Color(0xFF27341E),
    surfaceContainerHighest = Color(0xFF304026),
    outline = Color(0xFF5D724D),
    outlineVariant = DarkBorder
)

private val SpeechBlackColorScheme = darkColorScheme(
    primary = BlackLimeAccent,
    onPrimary = BlackOnLime,
    primaryContainer = BlackLimeSoft,
    onPrimaryContainer = BlackLimeText,
    secondary = BlackLimeText,
    onSecondary = BlackOnLime,
    secondaryContainer = BlackBgElevated,
    onSecondaryContainer = BlackTextPrimary,
    tertiary = BlackLimeHover,
    onTertiary = BlackOnLime,
    tertiaryContainer = BlackLimeSoft,
    onTertiaryContainer = BlackLimeText,
    error = BlackDanger,
    onError = Color(0xFF2B0B0B),
    errorContainer = Color(0xFF381010),
    onErrorContainer = Color(0xFFFFC2C2),
    background = BlackBgCanvas,
    onBackground = BlackTextPrimary,
    surface = BlackBgCanvas,
    onSurface = BlackTextPrimary,
    surfaceVariant = BlackBgElevated,
    onSurfaceVariant = BlackTextSecondary,
    surfaceContainerLowest = BlackBgCanvas,
    surfaceContainerLow = BlackBgSurface,
    surfaceContainer = BlackBgElevated,
    surfaceContainerHigh = Color(0xFF1D1D1D),
    surfaceContainerHighest = Color(0xFF262626),
    outline = Color(0xFF525252),
    outlineVariant = BlackBorder
)

val SpeechShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SpeechTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontOption: AppFontOption = AppFontOption.GOOGLE_SANS_FLEX,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val effectiveMode = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) ThemeMode.DARK else ThemeMode.LIGHT
        else -> themeMode
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            when (effectiveMode) {
                ThemeMode.BLACK -> dynamicDarkColorScheme(context).copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = BlackBgSurface,
                    surfaceContainer = BlackBgElevated
                )
                ThemeMode.DARK -> dynamicDarkColorScheme(context)
                else -> dynamicLightColorScheme(context)
            }
        }
        effectiveMode == ThemeMode.BLACK -> SpeechBlackColorScheme
        effectiveMode == ThemeMode.DARK -> SpeechDarkColorScheme
        else -> SpeechLightColorScheme
    }

    val extendedColors = when (effectiveMode) {
        ThemeMode.BLACK -> BlackExtendedColors
        ThemeMode.DARK -> DarkExtendedColors
        else -> LightExtendedColors
    }

    val typography = remember(fontOption) { buildSpeechTypography(fontOption) }

    CompositionLocalProvider(LocalSpeechExtendedColors provides extendedColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = SpeechShapes,
            motionScheme = MotionScheme.expressive(),
            content = content
        )
    }
}
