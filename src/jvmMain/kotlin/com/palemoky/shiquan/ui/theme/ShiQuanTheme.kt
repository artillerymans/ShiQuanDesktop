package com.palemoky.shiquan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ══════════════════════════════════════════════════════════════════
//  M3 ColorScheme — 完整语义色，无硬编码
// ══════════════════════════════════════════════════════════════════

private val LightScheme = lightColorScheme(
    primary = InkPalette.DaiGreen,
    onPrimary = Color.White,
    primaryContainer = InkPalette.DaiGreenSurface,
    onPrimaryContainer = InkPalette.DaiGreen,
    secondary = InkPalette.Zheshi,
    onSecondary = Color.White,
    secondaryContainer = InkPalette.ZheshiSurface,
    onSecondaryContainer = InkPalette.Zheshi,
    tertiary = InkPalette.Cinnabar,
    onTertiary = Color.White,
    tertiaryContainer = InkPalette.CinnabarSurface,
    onTertiaryContainer = InkPalette.Cinnabar,
    error = InkPalette.Cinnabar,
    onError = Color.White,
    errorContainer = InkPalette.CinnabarSurface,
    onErrorContainer = InkPalette.Cinnabar,
    background = InkPalette.RicePaper,
    onBackground = InkPalette.Ink,
    surface = InkPalette.RicePaper,
    onSurface = InkPalette.Ink,
    surfaceVariant = InkPalette.SurfaceVariantLight,
    onSurfaceVariant = InkPalette.MutedLight,
    outline = InkPalette.OutlineLight,
    outlineVariant = Color(0xFFCAC4CF),
    inverseSurface = InkPalette.Ink,
    inverseOnSurface = InkPalette.RicePaper,
    surfaceTint = InkPalette.DaiGreen,
    scrim = Color.Black,
)

private val DarkScheme = darkColorScheme(
    primary = InkPalette.DaiGreenLight,
    onPrimary = InkPalette.RicePaperDark,
    primaryContainer = InkPalette.DaiGreen,
    onPrimaryContainer = InkPalette.DaiGreenSurface,
    secondary = InkPalette.ZheshiLight,
    onSecondary = InkPalette.RicePaperDark,
    secondaryContainer = InkPalette.Zheshi,
    onSecondaryContainer = InkPalette.ZheshiSurface,
    tertiary = InkPalette.CinnabarLight,
    onTertiary = InkPalette.RicePaperDark,
    tertiaryContainer = InkPalette.Cinnabar,
    onTertiaryContainer = InkPalette.CinnabarSurface,
    error = InkPalette.CinnabarLight,
    onError = InkPalette.RicePaperDark,
    errorContainer = InkPalette.Cinnabar,
    onErrorContainer = InkPalette.CinnabarSurface,
    background = InkPalette.RicePaperDark,
    onBackground = InkPalette.InkOnDark,
    surface = InkPalette.RicePaperDark,
    onSurface = InkPalette.InkOnDark,
    surfaceVariant = InkPalette.SurfaceVariantDark,
    onSurfaceVariant = InkPalette.MutedDark,
    outline = InkPalette.OutlineDark,
    outlineVariant = Color(0xFF49454F),
    inverseSurface = InkPalette.InkOnDark,
    inverseOnSurface = InkPalette.Ink,
    surfaceTint = InkPalette.DaiGreenLight,
    scrim = Color.Black,
)

// ══════════════════════════════════════════════════════════════════
//  M3 Typography — 宋体衬线用于诗词正文，系统无衬线用于 UI
// ══════════════════════════════════════════════════════════════════

private val SerifFont = FontFamily.Serif

private val ShiQuanTypography = androidx.compose.material3.Typography(
    displayLarge = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.SemiBold, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.SemiBold, fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.Medium, fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = SerifFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
)

// ══════════════════════════════════════════════════════════════════
//  Theme entry
// ══════════════════════════════════════════════════════════════════

@Composable
fun ShiQuanTheme(
    useDark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val scheme = if (useDark) DarkScheme else LightScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = ShiQuanTypography,
        content = content,
    )
}
