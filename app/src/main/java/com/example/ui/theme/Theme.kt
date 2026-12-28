package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// Modo Claro — Azul-Névoa Fosco (ZERO branco puro)
private val MistLightColorScheme = lightColorScheme(
    primary = MistPrimaryBtnBgLight,
    onPrimary = MistPrimaryBtnTextLight,
    primaryContainer = MistSecondaryBtnBgLight,
    onPrimaryContainer = MistSecondaryBtnTextLight,
    secondary = MistPillBgLight,
    onSecondary = MistPillTextLight,
    secondaryContainer = MistSubBlockLight,
    onSecondaryContainer = MistTextPrimaryLight,
    tertiary = MistAccentLight,
    onTertiary = MistPrimaryBtnTextLight,
    tertiaryContainer = MistImageBadgeBgLight,
    onTertiaryContainer = MistImageBadgeTextLight,
    background = MistBgLight,
    onBackground = MistTextPrimaryLight,
    surface = MistCardLight,
    onSurface = MistTextPrimaryLight,
    surfaceVariant = MistSubBlockLight,
    onSurfaceVariant = MistTextSecondaryLight,
    surfaceContainerLowest = MistInputLight,
    surfaceContainerLow = MistHeaderLight,
    surfaceContainer = MistCardLight,
    surfaceContainerHigh = MistHeaderLight,
    surfaceContainerHighest = MistSecondaryBtnBgLight,
    outline = MistBorderLight,
    outlineVariant = MistBorderLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

// Modo Escuro — Azul Cobalto/Marinho Rico
private val CobaltDarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryBtnBgDark,
    onPrimary = CobaltPrimaryBtnTextDark,
    primaryContainer = CobaltSecondaryBtnBgDark,
    onPrimaryContainer = CobaltSecondaryBtnTextDark,
    secondary = CobaltAccentDark,
    onSecondary = CobaltPrimaryBtnTextDark,
    secondaryContainer = CobaltSubBlockDark,
    onSecondaryContainer = CobaltTextPrimaryDark,
    tertiary = CobaltVarHighlightDark,
    onTertiary = CobaltPrimaryBtnTextDark,
    tertiaryContainer = CobaltImageBadgeBgDark,
    onTertiaryContainer = CobaltImageBadgeTextDark,
    background = CobaltBgDark,
    onBackground = CobaltTextPrimaryDark,
    surface = CobaltCardDark,
    onSurface = CobaltTextPrimaryDark,
    surfaceVariant = CobaltSubBlockDark,
    onSurfaceVariant = CobaltTextSecondaryDark,
    surfaceContainerLowest = CobaltInputDark,
    surfaceContainerLow = CobaltHeaderDark,
    surfaceContainer = CobaltCardDark,
    surfaceContainerHigh = CobaltHeaderDark,
    surfaceContainerHighest = CobaltSecondaryBtnBgDark,
    outline = CobaltBorderDark,
    outlineVariant = CobaltBorderDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

data class BibliotecaExtras(
    val isGlassBlue: Boolean,
    val isDark: Boolean,
    val appBg: Color,
    val headerBg: Color,
    val cardBg: Color,
    val subBlockBg: Color,
    val inputBg: Color,
    val cardBorder: Color,
    val cardAccentBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primaryBtnBg: Color,
    val primaryBtnText: Color,
    val secondaryBtnBg: Color,
    val secondaryBtnText: Color,
    val secondaryBtnBorder: Color,
    val pillBg: Color,
    val pillText: Color,
    val pillBorder: Color,
    val imageBadgeBg: Color,
    val imageBadgeText: Color,
    val varHighlight: Color,
    val starColor: Color,
    val starInactiveColor: Color,
    val successColor: Color,
    val promptBoxColor: Color,
    val modalSurface: Color,
    val outlineDeep: Color,
    val whiteText: Color,
    val descriptionText: Color,
    val brandGradient: Brush,
    val commandTagGradient: Brush,
    val headerGradient: Brush,
    val pageBackgroundGradient: Brush,
    val softBlueGradient: Brush,
    val commandCardGradient: Brush,
)

private fun lightExtras(): BibliotecaExtras = BibliotecaExtras(
    isGlassBlue = false,
    isDark = false,
    appBg = MistBgLight,
    headerBg = MistHeaderLight,
    cardBg = MistCardLight,
    subBlockBg = MistSubBlockLight,
    inputBg = MistInputLight,
    cardBorder = MistBorderLight,
    cardAccentBorder = MistAccentLight,
    textPrimary = MistTextPrimaryLight,
    textSecondary = MistTextSecondaryLight,
    textMuted = MistTextMutedLight,
    primaryBtnBg = MistPrimaryBtnBgLight,
    primaryBtnText = MistPrimaryBtnTextLight,
    secondaryBtnBg = MistSecondaryBtnBgLight,
    secondaryBtnText = MistSecondaryBtnTextLight,
    secondaryBtnBorder = MistSecondaryBtnBorderLight,
    pillBg = MistPillBgLight,
    pillText = MistPillTextLight,
    pillBorder = MistPillBorderLight,
    imageBadgeBg = MistImageBadgeBgLight,
    imageBadgeText = MistImageBadgeTextLight,
    varHighlight = MistVarHighlightLight,
    starColor = MistStarActiveLight,
    starInactiveColor = MistStarInactiveLight,
    successColor = SuccessGreenLight,
    promptBoxColor = MistSubBlockLight,
    modalSurface = MistCardLight,
    outlineDeep = MistAccentLight,
    whiteText = MistTextPrimaryLight,
    descriptionText = MistTextSecondaryLight,
    brandGradient = Brush.horizontalGradient(listOf(MistPrimaryBtnBgLight, MistPrimaryBtnBgLight)),
    commandTagGradient = Brush.horizontalGradient(listOf(MistPillBgLight, MistPillBgLight)),
    headerGradient = Brush.verticalGradient(listOf(MistHeaderLight, MistHeaderLight)),
    pageBackgroundGradient = Brush.verticalGradient(listOf(MistBgLight, MistBgLight)),
    softBlueGradient = Brush.verticalGradient(listOf(MistSecondaryBtnBgLight, MistSecondaryBtnBgLight)),
    commandCardGradient = Brush.verticalGradient(listOf(MistCardLight, MistCardLight)),
)

private fun darkExtras(): BibliotecaExtras = BibliotecaExtras(
    isGlassBlue = false,
    isDark = true,
    appBg = CobaltBgDark,
    headerBg = CobaltHeaderDark,
    cardBg = CobaltCardDark,
    subBlockBg = CobaltSubBlockDark,
    inputBg = CobaltInputDark,
    cardBorder = CobaltBorderDark,
    cardAccentBorder = CobaltAccentDark,
    textPrimary = CobaltTextPrimaryDark,
    textSecondary = CobaltTextSecondaryDark,
    textMuted = CobaltTextMutedDark,
    primaryBtnBg = CobaltPrimaryBtnBgDark,
    primaryBtnText = CobaltPrimaryBtnTextDark,
    secondaryBtnBg = CobaltSecondaryBtnBgDark,
    secondaryBtnText = CobaltSecondaryBtnTextDark,
    secondaryBtnBorder = CobaltSecondaryBtnBorderDark,
    pillBg = CobaltPillBgDark,
    pillText = CobaltPillTextDark,
    pillBorder = CobaltPillBorderDark,
    imageBadgeBg = CobaltImageBadgeBgDark,
    imageBadgeText = CobaltImageBadgeTextDark,
    varHighlight = CobaltVarHighlightDark,
    starColor = CobaltStarActiveDark,
    starInactiveColor = CobaltStarInactiveDark,
    successColor = SuccessGreenDark,
    promptBoxColor = CobaltSubBlockDark,
    modalSurface = CobaltHeaderDark,
    outlineDeep = CobaltAccentDark,
    whiteText = CobaltTextPrimaryDark,
    descriptionText = CobaltTextSecondaryDark,
    brandGradient = Brush.horizontalGradient(listOf(CobaltPrimaryBtnBgDark, CobaltPrimaryBtnBgDark)),
    commandTagGradient = Brush.horizontalGradient(listOf(CobaltPillBgDark, CobaltPillBgDark)),
    headerGradient = Brush.verticalGradient(listOf(CobaltHeaderDark, CobaltHeaderDark)),
    pageBackgroundGradient = Brush.verticalGradient(listOf(CobaltBgDark, CobaltBgDark)),
    softBlueGradient = Brush.verticalGradient(listOf(CobaltSecondaryBtnBgDark, CobaltSecondaryBtnBgDark)),
    commandCardGradient = Brush.verticalGradient(listOf(CobaltCardDark, CobaltCardDark)),
)

val LocalBibliotecaExtras = staticCompositionLocalOf { lightExtras() }

private val AppShapes = Shapes(
    small = RoundedCornerShape(7.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun BibliotecaIATheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) CobaltDarkColorScheme else MistLightColorScheme
    val extras = if (darkTheme) darkExtras() else lightExtras()
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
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
