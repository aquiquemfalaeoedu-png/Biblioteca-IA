package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Sampled directly from user's frosted blue glass reference image
val GlassBlueDeep = Color(0xFF185CC7)
val GlassBlueTop = Color(0xFF1F6EDF)
val GlassBlueMid = Color(0xFF226EDE)
val GlassBlueBright = Color(0xFF2875E3)
val GlassBlueLight = Color(0xFF3381EB)
val GlassBlueHighlight = Color(0xFF4794F2)

// Deep royal blue for high-contrast command tags & active pills
val BrandBlueStrong = Color(0xFF0E449E)
val BrandBlueStrongDark = Color(0xFF09327A)
val BrandBlueOutline = Color(0xFF002060)
val BrandWhiteText = Color(0xFFFFFFFF)
val BrandSoftWhite = Color(0xFFF0F4FF)
val BrandBlackBg = Color(0xFF010101)

// Default theme = Luminous Frosted Blue Glass (ZERO white background!)
val BluePrimaryLight = Color(0xFFFFFFFF)
val OnBluePrimaryLight = BrandBlueStrongDark
val BlueContainerLight = Color(0x4D09327A) // crisp cobalt tint for chips/badges
val OnBlueContainerLight = Color(0xFFFFFFFF)

val CyanSecondaryLight = Color(0xFFE0EEFF)
val OnCyanSecondaryLight = BrandBlueStrongDark
val CyanContainerLight = Color(0x4709327A)
val OnCyanContainerLight = Color(0xFFFFFFFF)

val TealTertiaryLight = Color(0xFFD6E9FF)
val OnTealTertiaryLight = BrandBlueStrongDark
val TealContainerLight = Color(0x4209327A)
val OnTealContainerLight = Color(0xFFFFFFFF)

val BackgroundLight = GlassBlueMid
val SurfaceLight = GlassBlueTop
val SurfaceCardLight = Color(0x29FFFFFF) // translucent frosted card over blue canvas
val SurfaceDialogLight = Color(0xFF1A5AC4) // opaque rich blue for modals/menus/dialogs
val SurfaceVariantLight = Color(0x45072866) // deep cobalt translucent box (high contrast for white text)
val OnSurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceVariantLight = Color(0xEBF0F6FF)
val OutlineLight = Color(0x66FFFFFF) // crisp frosted white glass edge
val OutlineVariantLight = Color(0x40FFFFFF)

val ErrorLight = Color(0xFFFFB4B4)
val OnErrorLight = Color(0xFF5C0A0A)
val ErrorContainerLight = Color(0xFF991B1B)
val OnErrorContainerLight = Color(0xFFFFFFFF)

// Semantic accents
val StarAmberLight = Color(0xFFFDE047)
val StarAmberDark = Color(0xFFFBBF24)
val SuccessGreenLight = Color(0xFF4ADE80)
val SuccessGreenDark = Color(0xFF34D399)
val PromptBoxLight = Color(0x47072866)
val PromptBoxDark = Color(0xFF121824)

// Optional Dark theme (#010101 black mode matching logo)
val BluePrimaryDark = Color(0xFF2875E3)
val OnBluePrimaryDark = Color(0xFFFFFFFF)
val BlueContainerDark = Color(0xFF003B8E)
val OnBlueContainerDark = Color(0xFFFFFFFF)

val CyanSecondaryDark = Color(0xFF226EDE)
val OnCyanSecondaryDark = Color(0xFFFFFFFF)
val CyanContainerDark = Color(0xFF003175)
val OnCyanContainerDark = Color(0xFFFFFFFF)

val TealTertiaryDark = Color(0xFF1F6EDF)
val OnTealTertiaryDark = Color(0xFFFFFFFF)
val TealContainerDark = Color(0xFF002961)
val OnTealContainerDark = Color(0xFFFFFFFF)

val BackgroundDark = BrandBlackBg
val SurfaceDark = Color(0xFF080A0F)
val SurfaceCardDark = Color(0xFF0F141E)
val SurfaceDialogDark = Color(0xFF0F141E)
val SurfaceVariantDark = Color(0xFF182235)
val OnSurfaceDark = Color(0xFFF0F0F0)
val OnSurfaceVariantDark = Color(0xFFB8CCE8)
val OutlineDark = BrandBlueOutline
val OutlineVariantDark = Color(0xFF1B3361)

val ErrorDark = Color(0xFFFF7A7A)
val OnErrorDark = Color(0xFF010101)
val ErrorContainerDark = Color(0xFF7F1D1D)
val OnErrorContainerDark = Color(0xFFFFFFFF)
