package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val AlwaysWhiteGlassColorScheme = lightColorScheme(
    primary = EmeraldSignal,
    onPrimary = PureWhite,
    primaryContainer = EmeraldTint,
    onPrimaryContainer = EmeraldSignal,
    secondary = SkyFlex,
    onSecondary = PureWhite,
    secondaryContainer = SkyFlexTint,
    onSecondaryContainer = SkyFlex,
    tertiary = AmberLock,
    onTertiary = PureWhite,
    tertiaryContainer = AmberLockTint,
    onTertiaryContainer = AmberLock,
    background = PearlWhiteBg,
    onBackground = SlateTextPrimary,
    surface = PureWhite,
    onSurface = SlateTextPrimary,
    surfaceVariant = IceGlassTint,
    onSurfaceVariant = SlateTextSecondary,
    outline = GlassBorderOuter,
    outlineVariant = GlassBorderSpecular
)

val LocalKeyboardPalette = staticCompositionLocalOf { WhiteGlassKeyboardPalette }

@Composable
fun NullKeyTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalKeyboardPalette provides WhiteGlassKeyboardPalette) {
        MaterialTheme(
            colorScheme = AlwaysWhiteGlassColorScheme,
            typography = NullKeyTypography,
            content = content
        )
    }
}
