package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BluePrimaryLight,
    onPrimary = OnBluePrimaryLight,
    primaryContainer = BlueContainerLight,
    onPrimaryContainer = OnBlueContainerLight,
    secondary = CyanSecondaryLight,
    onSecondary = OnCyanSecondaryLight,
    secondaryContainer = CyanContainerLight,
    onSecondaryContainer = OnCyanContainerLight,
    tertiary = TealTertiaryLight,
    onTertiary = OnTealTertiaryLight,
    tertiaryContainer = TealContainerLight,
    onTertiaryContainer = OnTealContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FBFF),
    surfaceContainer = SurfaceCardLight,
    surfaceContainerHigh = SurfaceVariantLight,
    surfaceContainerHighest = Color(0xFFDAE9FA),
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = OnBluePrimaryDark,
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = OnBlueContainerDark,
    secondary = CyanSecondaryDark,
    onSecondary = OnCyanSecondaryDark,
    secondaryContainer = CyanContainerDark,
    onSecondaryContainer = OnCyanContainerDark,
    tertiary = TealTertiaryDark,
    onTertiary = OnTealTertiaryDark,
    tertiaryContainer = TealContainerDark,
    onTertiaryContainer = OnTealContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = BrandBlackBg,
    surfaceContainerLow = Color(0xFF0A0E16),
    surfaceContainer = SurfaceCardDark,
    surfaceContainerHigh = SurfaceVariantDark,
    surfaceContainerHighest = Color(0xFF1E2B44),
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

data class BibliotecaExtras(
    val starColor: Color,
    val successColor: Color,
    val promptBoxColor: Color,
    val outlineDeep: Color,
    val whiteText: Color,
    val brandGradient: Brush,
    val headerGradient: Brush,
    val softBlueGradient: Brush,
)

private val DefaultBrandGradient = Brush.linearGradient(
    colors = listOf(BrandBlueBright, BrandBlueLogo, BrandBlueMain, BrandBlueMid),
)

private val DefaultHeaderGradient = Brush.horizontalGradient(
    colors = listOf(BrandBlueBright, BrandBlueLogo, BrandBlueMid),
)

private val LightSoftBlueGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFFFFF), Color(0xFFEEF5FF)),
)

private val DarkSoftBlueGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF111A2B), Color(0xFF0B111E)),
)

val LocalBibliotecaExtras = staticCompositionLocalOf {
    BibliotecaExtras(
        starColor = StarAmberLight,
        successColor = SuccessGreenLight,
        promptBoxColor = PromptBoxLight,
        outlineDeep = BrandBlueOutline,
        whiteText = BrandWhiteText,
        brandGradient = DefaultBrandGradient,
        headerGradient = DefaultHeaderGradient,
        softBlueGradient = LightSoftBlueGradient,
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun BibliotecaIATheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = BibliotecaExtras(
        starColor = if (darkTheme) StarAmberDark else StarAmberLight,
        successColor = if (darkTheme) SuccessGreenDark else SuccessGreenLight,
        promptBoxColor = if (darkTheme) PromptBoxDark else PromptBoxLight,
        outlineDeep = BrandBlueOutline,
        whiteText = BrandWhiteText,
        brandGradient = DefaultBrandGradient,
        headerGradient = DefaultHeaderGradient,
        softBlueGradient = if (darkTheme) DarkSoftBlueGradient else LightSoftBlueGradient,
    )

    CompositionLocalProvider(LocalBibliotecaExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
