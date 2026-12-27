package com.karal.terminalos.model

import androidx.compose.ui.graphics.ImageBitmap

enum class TerminalThemePreset(
    val displayName: String,
    val primaryHex: String,
    val darkBackgroundHex: String,
    val darkSurfaceHex: String,
    val lightBackgroundHex: String,
    val lightSurfaceHex: String
) {
    GREEN(
        displayName = "Green Terminal",
        primaryHex = "#00E676",
        darkBackgroundHex = "#000000",
        darkSurfaceHex = "#070D0A",
        lightBackgroundHex = "#F4F7F5",
        lightSurfaceHex = "#FFFFFF"
    ),
    AMBER(
        displayName = "Amber Terminal",
        primaryHex = "#FFB300",
        darkBackgroundHex = "#000000",
        darkSurfaceHex = "#0D0A04",
        lightBackgroundHex = "#FBF8F1",
        lightSurfaceHex = "#FFFFFF"
    ),
    WHITE(
        displayName = "White Monochrome",
        primaryHex = "#E5E7EB",
        darkBackgroundHex = "#000000",
        darkSurfaceHex = "#0B0C0E",
        lightBackgroundHex = "#F5F5F5",
        lightSurfaceHex = "#FFFFFF"
    ),
    BLUE(
        displayName = "Blue Kali",
        primaryHex = "#38BDF8",
        darkBackgroundHex = "#000000",
        darkSurfaceHex = "#050B11",
        lightBackgroundHex = "#F2F7FB",
        lightSurfaceHex = "#FFFFFF"
    ),
    CUSTOM(
        displayName = "Custom Accent",
        primaryHex = "#00E676",
        darkBackgroundHex = "#000000",
        darkSurfaceHex = "#0A0C0E",
        lightBackgroundHex = "#F4F6F8",
        lightSurfaceHex = "#FFFFFF"
    )
}

enum class TerminalFontFamily(val displayName: String) {
    MONOSPACE("System Monospace"),
    SANS_MONO("Condensed Terminal"),
    SERIF_MONO("Typewriter Serif")
}

enum class ClockFormat(val displayName: String) {
    HOUR_24("24-Hour (HH:mm:ss)"),
    HOUR_12("12-Hour (hh:mm:ss a)")
}

enum class AppSortOrder(val displayName: String) {
    ALPHABETICAL("A-Z"),
    RECENT("Recent First")
}

enum class WallpaperMode(val displayName: String) {
    SOLID("Solid Terminal"),
    SYSTEM("System Wallpaper")
}

enum class LauncherDestination(val label: String, val shortLabel: String) {
    HOME("Home", "HOME"),
    APPS("Applications", "APPS"),
    RECENTS("Recent Apps", "RECENT"),
    DEVICE("Device Info", "DEVICE"),
    NOTIFICATIONS("Notifications", "ALERTS"),
    SETTINGS("Settings & Themes", "CONFIG"),
    ABOUT("About", "ABOUT")
}

data class LauncherPreferences(
    val themePreset: TerminalThemePreset = TerminalThemePreset.GREEN,
    val customAccentHex: String = "#00E676",
    val isDarkMode: Boolean = true,
    val fontSizeSp: Float = 13f,
    val fontFamily: TerminalFontFamily = TerminalFontFamily.MONOSPACE,
    val animationsEnabled: Boolean = true,
    val bootAnimationEnabled: Boolean = true,
    val bootGreeting: String = "Welcome back. Touch any module to begin.",
    val clockFormat: ClockFormat = ClockFormat.HOUR_24,
    val showSystemInfo: Boolean = true,
    val wallpaperMode: WallpaperMode = WallpaperMode.SOLID,
    val wallpaperOverlayAlpha: Float = 0.82f,
    val recentPackageHistory: List<String> = emptyList(),
    val launchCounts: Map<String, Int> = emptyMap()
)

data class AppShortcutInfo(
    val id: String,
    val shortLabel: String,
    val longLabel: String,
    val packageName: String
)

data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: ImageBitmap? = null,
    val lastLaunchedEpochMs: Long = 0L,
    val launchCount: Int = 0
)

data class DeviceSnapshot(
    val hostname: String,
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val apiLevel: Int,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val batteryTempCelsius: Float,
    val networkStatus: String,
    val networkType: String,
    val storageFreeText: String,
    val storageTotalText: String,
    val storageUsedPercent: Int,
    val ramFreeText: String,
    val ramTotalText: String,
    val ramUsedPercent: Int,
    val screenResolution: String,
    val screenDensityDpi: Int,
    val cpuArchitecture: String,
    val supportedAbis: String
)

data class TerminalNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestampMs: Long,
    val isClearable: Boolean
)
