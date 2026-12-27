package com.karal.terminalos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.karal.terminalos.model.LauncherPreferences
import com.karal.terminalos.model.TerminalFontFamily
import com.karal.terminalos.model.TerminalThemePreset

@Immutable
data class TerminalPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val primary: Color,
    val primaryDim: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val divider: Color,
    val warning: Color,
    val error: Color,
    val isDark: Boolean,
    val fontFamily: FontFamily,
    val baseFontSizeSp: Float,
    val animationsEnabled: Boolean
)

val LocalTerminalPalette = staticCompositionLocalOf {
    TerminalPalette(
        background = Color.Black,
        surface = Color(0xFF070D0A),
        surfaceElevated = Color(0xFF0E1712),
        primary = Color(0xFF00E676),
        primaryDim = Color(0xFF00E676).copy(alpha = 0.25f),
        textPrimary = Color(0xFFD6FFE8),
        textMuted = Color(0xFF6B8F7B),
        divider = Color(0xFF00E676).copy(alpha = 0.24f),
        warning = Color(0xFFFFB300),
        error = Color(0xFFFF5252),
        isDark = true,
        fontFamily = FontFamily.Monospace,
        baseFontSizeSp = 13f,
        animationsEnabled = true
    )
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF00E676)): Color = runCatching {
    val clean = hex.removePrefix("#")
    val value = clean.toLong(16)
    when (clean.length) {
        6 -> Color(0xFF000000L or value)
        8 -> Color(value)
        else -> fallback
    }
}.getOrDefault(fallback)

@Composable
fun KaralTerminalTheme(
    preferences: LauncherPreferences,
    content: @Composable () -> Unit
) {
    val preset = preferences.themePreset
    val rawAccent = if (preset == TerminalThemePreset.CUSTOM) {
        parseHexColor(preferences.customAccentHex)
    } else {
        parseHexColor(preset.primaryHex)
    }

    val isDark = preferences.isDarkMode
    val background = if (isDark) {
        parseHexColor(preset.darkBackgroundHex, Color.Black)
    } else {
        parseHexColor(preset.lightBackgroundHex, Color(0xFFF5F5F5))
    }
    val surface = if (isDark) {
        parseHexColor(preset.darkSurfaceHex, Color(0xFF090D0B))
    } else {
        parseHexColor(preset.lightSurfaceHex, Color.White)
    }
    val surfaceElevated = if (isDark) {
        Color(
            red = (surface.red + 0.04f).coerceAtMost(1f),
            green = (surface.green + 0.04f).coerceAtMost(1f),
            blue = (surface.blue + 0.04f).coerceAtMost(1f),
            alpha = 1f
        )
    } else {
        Color(0xFFECEFF1)
    }

    // Ensure high contrast on light backgrounds
    val accent = if (isDark) {
        rawAccent
    } else {
        if (preset == TerminalThemePreset.WHITE) Color(0xFF1F2937)
        else rawAccent.copy(
            red = rawAccent.red * 0.55f,
            green = rawAccent.green * 0.55f,
            blue = rawAccent.blue * 0.55f
        )
    }

    val fontFamily = when (preferences.fontFamily) {
        TerminalFontFamily.MONOSPACE -> FontFamily.Monospace
        TerminalFontFamily.SANS_MONO -> FontFamily.SansSerif
        TerminalFontFamily.SERIF_MONO -> FontFamily.Serif
    }

    val palette = TerminalPalette(
        background = background,
        surface = surface,
        surfaceElevated = surfaceElevated,
        primary = accent,
        primaryDim = accent.copy(alpha = if (isDark) 0.16f else 0.12f),
        textPrimary = if (isDark) accent else Color(0xFF0F172A),
        textMuted = if (isDark) accent.copy(alpha = 0.62f) else Color(0xFF475569),
        divider = accent.copy(alpha = if (isDark) 0.25f else 0.22f),
        warning = if (isDark) Color(0xFFFFB300) else Color(0xFFB45309),
        error = if (isDark) Color(0xFFFF5252) else Color(0xFFB91C1C),
        isDark = isDark,
        fontFamily = fontFamily,
        baseFontSizeSp = preferences.fontSizeSp,
        animationsEnabled = preferences.animationsEnabled
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.primary,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color.Black,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(LocalTerminalPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
