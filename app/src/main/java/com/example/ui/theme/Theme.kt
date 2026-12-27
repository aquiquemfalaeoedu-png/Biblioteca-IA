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

// Luminous frosted blue glass scheme (default — replaces white background)
private val BlueGlassColorScheme = lightColorScheme(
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
    surface = SurfaceDialogLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = GlassBlueDeep,
    surfaceContainerLow = GlassBlueTop,
    surfaceContainer = SurfaceCardLight,
    surfaceContainerHigh = SurfaceDialogLight,
    surfaceContainerHighest = GlassBlueBright,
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
    surface = SurfaceDialogDark,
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
    val isGlassBlue: Boolean,
    val starColor: Color,
    val successColor: Color,
    val promptBoxColor: Color,
    val modalSurface: Color,
    val outlineDeep: Color,
    val cardBorder: Color,
    val whiteText: Color,
    val descriptionText: Color,
    val brandGradient: Brush,
    val commandTagGradient: Brush,
    val headerGradient: Brush,
    val pageBackgroundGradient: Brush,
    val softBlueGradient: Brush,
    val commandCardGradient: Brush,
)

private val DefaultBrandGradient = Brush.linearGradient(
    colors = listOf(BrandBlueStrong, BrandBlueStrongDark),
)

private val DefaultCommandTagGradient = Brush.horizontalGradient(
    colors = listOf(BrandBlueStrong, BrandBlueStrongDark),
)

private val GlassHeaderGradient = Brush.horizontalGradient(
    colors = listOf(GlassBlueDeep, GlassBlueTop, GlassBlueBright),
)

private val GlassPageGradient = Brush.verticalGradient(
    colors = listOf(GlassBlueTop, GlassBlueMid, GlassBlueBright, GlassBlueLight),
)

private val GlassCardSoftGradient = Brush.verticalGradient(
    colors = listOf(Color(0x36FFFFFF), Color(0x21FFFFFF)),
)

// ~20% lighter/softer blue tone strictly for command cards background
private val GlassCommandCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0x4CFFFFFF), Color(0x3AFFFFFF)),
)

private val DarkPageGradient = Brush.verticalGradient(
    colors = listOf(BrandBlackBg, Color(0xFF070B12)),
)

private val DarkSoftBlueGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF111A2B), Color(0xFF0B111E)),
)

private val DarkCommandCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF182235), Color(0xFF131B2B)),
)

val LocalBibliotecaExtras = staticCompositionLocalOf {
    BibliotecaExtras(
        isGlassBlue = true,
        starColor = StarAmberLight,
        successColor = SuccessGreenLight,
        promptBoxColor = PromptBoxLight,
        modalSurface = SurfaceDialogLight,
        outlineDeep = OutlineLight,
        cardBorder = OutlineLight,
        whiteText = BrandWhiteText,
        descriptionText = BrandWhiteText,
        brandGradient = DefaultBrandGradient,
        commandTagGradient = DefaultCommandTagGradient,
        headerGradient = GlassHeaderGradient,
        pageBackgroundGradient = GlassPageGradient,
        softBlueGradient = GlassCardSoftGradient,
        commandCardGradient = GlassCommandCardGradient,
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
    val colorScheme = if (darkTheme) DarkColorScheme else BlueGlassColorScheme
    val extras = if (darkTheme) {
        BibliotecaExtras(
            isGlassBlue = false,
            starColor = StarAmberDark,
            successColor = SuccessGreenDark,
            promptBoxColor = PromptBoxDark,
            modalSurface = SurfaceDialogDark,
            outlineDeep = BrandBlueOutline,
            cardBorder = OutlineVariantDark,
            whiteText = BrandSoftWhite,
            descriptionText = BrandSoftWhite,
            brandGradient = Brush.linearGradient(listOf(GlassBlueBright, GlassBlueMid, BrandBlueStrong)),
            commandTagGradient = DefaultCommandTagGradient,
            headerGradient = Brush.horizontalGradient(listOf(GlassBlueBright, GlassBlueMid, BrandBlueStrong)),
            pageBackgroundGradient = DarkPageGradient,
            softBlueGradient = DarkSoftBlueGradient,
            commandCardGradient = DarkCommandCardGradient,
        )
    } else {
        BibliotecaExtras(
            isGlassBlue = true,
            starColor = StarAmberLight,
            successColor = SuccessGreenLight,
            promptBoxColor = PromptBoxLight,
            modalSurface = SurfaceDialogLight,
            outlineDeep = Color(0x88FFFFFF),
            cardBorder = Color(0x5EFFFFFF),
            whiteText = BrandWhiteText,
            descriptionText = BrandWhiteText,
            brandGradient = DefaultBrandGradient,
            commandTagGradient = DefaultCommandTagGradient,
            headerGradient = GlassHeaderGradient,
            pageBackgroundGradient = GlassPageGradient,
            softBlueGradient = GlassCardSoftGradient,
            commandCardGradient = GlassCommandCardGradient,
        )
    }

    CompositionLocalProvider(LocalBibliotecaExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
