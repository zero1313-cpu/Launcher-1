package com.karal.terminalos.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.karal.terminalos.model.ClockFormat
import com.karal.terminalos.model.LauncherPreferences
import com.karal.terminalos.model.TerminalFontFamily
import com.karal.terminalos.model.TerminalThemePreset
import com.karal.terminalos.model.WallpaperMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.karalDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "karal_terminal_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val CUSTOM_ACCENT_HEX = stringPreferencesKey("custom_accent_hex")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val BOOT_ANIMATION_ENABLED = booleanPreferencesKey("boot_animation_enabled")
        val BOOT_GREETING = stringPreferencesKey("boot_greeting")
        val CLOCK_FORMAT = stringPreferencesKey("clock_format")
        val SHOW_SYSTEM_INFO = booleanPreferencesKey("show_system_info")
        val WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val WALLPAPER_OVERLAY_ALPHA = floatPreferencesKey("wallpaper_overlay_alpha")
        val RECENT_PACKAGES = stringPreferencesKey("recent_packages_csv")
        val LAUNCH_COUNTS = stringPreferencesKey("launch_counts_map")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.karalDataStore.data.map { prefs ->
        val themePreset = prefs[Keys.THEME_PRESET]
            ?.let { runCatching { TerminalThemePreset.valueOf(it) }.getOrNull() }
            ?: TerminalThemePreset.GREEN

        val fontFamily = prefs[Keys.FONT_FAMILY]
            ?.let { runCatching { TerminalFontFamily.valueOf(it) }.getOrNull() }
            ?: TerminalFontFamily.MONOSPACE

        val clockFormat = prefs[Keys.CLOCK_FORMAT]
            ?.let { runCatching { ClockFormat.valueOf(it) }.getOrNull() }
            ?: ClockFormat.HOUR_24

        val wallpaperMode = prefs[Keys.WALLPAPER_MODE]
            ?.let { runCatching { WallpaperMode.valueOf(it) }.getOrNull() }
            ?: WallpaperMode.SOLID

        val recentList = prefs[Keys.RECENT_PACKAGES]
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        val launchCounts = prefs[Keys.LAUNCH_COUNTS]
            ?.split("|")
            ?.mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) {
                    val count = parts[1].toIntOrNull()
                    if (parts[0].isNotBlank() && count != null) parts[0] to count else null
                } else null
            }
            ?.toMap()
            ?: emptyMap()

        LauncherPreferences(
            themePreset = themePreset,
            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: "#00E676",
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 13f).coerceIn(10f, 20f),
            fontFamily = fontFamily,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            bootAnimationEnabled = prefs[Keys.BOOT_ANIMATION_ENABLED] ?: true,
            bootGreeting = prefs[Keys.BOOT_GREETING]
                ?: "Welcome back. Touch any module to begin.",
            clockFormat = clockFormat,
            showSystemInfo = prefs[Keys.SHOW_SYSTEM_INFO] ?: true,
            wallpaperMode = wallpaperMode,
            wallpaperOverlayAlpha = (prefs[Keys.WALLPAPER_OVERLAY_ALPHA] ?: 0.82f)
                .coerceIn(0.35f, 1f),
            recentPackageHistory = recentList,
            launchCounts = launchCounts
        )
    }

    suspend fun updateTheme(preset: TerminalThemePreset) {
        context.karalDataStore.edit { it[Keys.THEME_PRESET] = preset.name }
    }

    suspend fun updateCustomAccentHex(hex: String) {
        val sanitized = if (Regex("^#[0-9A-Fa-f]{6}$").matches(hex)) hex.uppercase() else "#00E676"
        context.karalDataStore.edit {
            it[Keys.CUSTOM_ACCENT_HEX] = sanitized
            it[Keys.THEME_PRESET] = TerminalThemePreset.CUSTOM.name
        }
    }

    suspend fun updateDarkMode(isDark: Boolean) {
        context.karalDataStore.edit { it[Keys.DARK_MODE] = isDark }
    }

    suspend fun updateFontSize(sizeSp: Float) {
        context.karalDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(10f, 20f) }
    }

    suspend fun updateFontFamily(family: TerminalFontFamily) {
        context.karalDataStore.edit { it[Keys.FONT_FAMILY] = family.name }
    }

    suspend fun updateAnimationsEnabled(enabled: Boolean) {
        context.karalDataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun updateBootAnimationEnabled(enabled: Boolean) {
        context.karalDataStore.edit { it[Keys.BOOT_ANIMATION_ENABLED] = enabled }
    }

    suspend fun updateBootGreeting(greeting: String) {
        context.karalDataStore.edit { it[Keys.BOOT_GREETING] = greeting.take(120) }
    }

    suspend fun updateClockFormat(format: ClockFormat) {
        context.karalDataStore.edit { it[Keys.CLOCK_FORMAT] = format.name }
    }

    suspend fun updateShowSystemInfo(show: Boolean) {
        context.karalDataStore.edit { it[Keys.SHOW_SYSTEM_INFO] = show }
    }

    suspend fun updateWallpaperMode(mode: WallpaperMode) {
        context.karalDataStore.edit { it[Keys.WALLPAPER_MODE] = mode.name }
    }

    suspend fun updateWallpaperOverlayAlpha(alpha: Float) {
        context.karalDataStore.edit { it[Keys.WALLPAPER_OVERLAY_ALPHA] = alpha.coerceIn(0.35f, 1f) }
    }

    suspend fun recordAppLaunch(packageName: String) {
        context.karalDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_PACKAGES]
                ?.split("|")
                ?.filter { it.isNotBlank() && it != packageName }
                ?: emptyList()
            val updated = (listOf(packageName) + current).take(20)
            prefs[Keys.RECENT_PACKAGES] = updated.joinToString("|")

            val countMap = prefs[Keys.LAUNCH_COUNTS]
                ?.split("|")
                ?.mapNotNull { entry ->
                    val parts = entry.split("=")
                    if (parts.size == 2) {
                        parts[1].toIntOrNull()?.let { count -> parts[0] to count }
                    } else null
                }
                ?.toMap()
                ?.toMutableMap()
                ?: mutableMapOf()
            countMap[packageName] = (countMap[packageName] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNTS] = countMap.entries.joinToString("|") { "${it.key}=${it.value}" }
        }
    }

    suspend fun clearRecentHistory() {
        context.karalDataStore.edit {
            it.remove(Keys.RECENT_PACKAGES)
            it.remove(Keys.LAUNCH_COUNTS)
        }
    }

    suspend fun resetAllSettings() {
        context.karalDataStore.edit { it.clear() }
    }
}
