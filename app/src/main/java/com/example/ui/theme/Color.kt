package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Always-White Frosted Glassmorphism Palette
val PureWhite = Color(0xFFFFFFFF)
val PearlWhiteBg = Color(0xFFF7F9FC)
val IceGlassSurface = Color(0xCCFFFFFF)
val IceGlassStrong = Color(0xEBFFFFFF)
val IceGlassTint = Color(0xB8EDF3FA)
val GlassBorderOuter = Color(0xFFD6E0EC)
val GlassBorderSpecular = Color(0xFFFFFFFF)
val GlassOrbMint = Color(0x55A7F3D0)
val GlassOrbSky = Color(0x55BAE6FD)

val SlateTextPrimary = Color(0xFF0F172A)
val SlateTextSecondary = Color(0xFF475569)

val EmeraldSignal = Color(0xFF059669)
val EmeraldTint = Color(0xFFD1FAE5)
val SkyFlex = Color(0xFF0284C7)
val SkyFlexTint = Color(0xFFE0F2FE)
val AmberLock = Color(0xFFD97706)
val AmberLockTint = Color(0xFFFEF3C7)

data class KeyboardGlassPalette(
    val trayGradientTop: Color,
    val trayGradientBottom: Color,
    val stripGlass: Color,
    val keyGlass: Color,
    val keyPressedGlass: Color,
    val keyBorderOuter: Color,
    val keyBorderSpecular: Color,
    val keyText: Color,
    val keySecondaryText: Color,
    val modifierKeyGlass: Color,
    val modifierKeyText: Color,
    val latchedBackground: Color,
    val latchedText: Color,
    val toggledBackground: Color,
    val toggledText: Color,
    val flexBackground: Color,
    val flexText: Color,
    val popupGlass: Color,
    val popupText: Color
)

val WhiteGlassKeyboardPalette = KeyboardGlassPalette(
    trayGradientTop = Color(0xF5FFFFFF),
    trayGradientBottom = Color(0xECF0F5FC),
    stripGlass = Color(0xD9F4F8FD),
    keyGlass = Color(0xEBFFFFFF),
    keyPressedGlass = Color(0xFFDCE7F5),
    keyBorderOuter = Color(0xFFD4DFEC),
    keyBorderSpecular = Color(0xFFFFFFFF),
    keyText = Color(0xFF0F172A),
    keySecondaryText = Color(0xFF64748B),
    modifierKeyGlass = Color(0xD6E7EEF8),
    modifierKeyText = Color(0xFF1E293B),
    latchedBackground = Color(0xFF059669),
    latchedText = Color(0xFFFFFFFF),
    toggledBackground = Color(0xFF0284C7),
    toggledText = Color(0xFFFFFFFF),
    flexBackground = Color(0xFF0284C7),
    flexText = Color(0xFFFFFFFF),
    popupGlass = Color(0xFAFFFFFF),
    popupText = Color(0xFF0F172A)
)
