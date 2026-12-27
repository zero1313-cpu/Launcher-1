package com.karal.terminalos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.model.ClockFormat
import com.karal.terminalos.model.LauncherPreferences
import com.karal.terminalos.model.TerminalFontFamily
import com.karal.terminalos.model.TerminalThemePreset
import com.karal.terminalos.model.WallpaperMode
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalSectionHeader
import com.karal.terminalos.ui.theme.LocalTerminalPalette
import com.karal.terminalos.ui.theme.parseHexColor

@Composable
fun SettingsThemesScreen(
    preferences: LauncherPreferences,
    onSelectTheme: (TerminalThemePreset) -> Unit,
    onSetCustomAccent: (String) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetFontFamily: (TerminalFontFamily) -> Unit,
    onSetAnimations: (Boolean) -> Unit,
    onSetBootAnimation: (Boolean) -> Unit,
    onSetBootGreeting: (String) -> Unit,
    onSetClockFormat: (ClockFormat) -> Unit,
    onSetShowSystemInfo: (Boolean) -> Unit,
    onSetWallpaperMode: (WallpaperMode) -> Unit,
    onSetWallpaperOverlayAlpha: (Float) -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onResetSettings: () -> Unit
) {
    val palette = LocalTerminalPalette.current
    var greetingDraft by remember(preferences.bootGreeting) { mutableStateOf(preferences.bootGreeting) }
    val accentSwatches = remember {
        listOf("#00E676", "#FFB300", "#38BDF8", "#E5E7EB", "#F97316", "#A78BFA")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            TerminalSectionHeader(
                title = "Themes & Appearance",
                trailing = "Saved offline"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TerminalThemePreset.entries.filter { it != TerminalThemePreset.CUSTOM }.forEach { preset ->
                    val selected = preferences.themePreset == preset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (selected) palette.primary else palette.divider,
                                RoundedCornerShape(4.dp)
                            )
                            .background(
                                if (selected) palette.primaryDim else palette.surface,
                                RoundedCornerShape(4.dp)
                            )
                            .clickable { onSelectTheme(preset) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(parseHexColor(preset.primaryHex), RoundedCornerShape(2.dp))
                            )
                            Text(
                                text = preset.displayName,
                                color = palette.textPrimary,
                                fontFamily = palette.fontFamily,
                                fontSize = palette.baseFontSizeSp.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        Text(
                            text = if (selected) "ACTIVE" else "SELECT",
                            color = if (selected) palette.primary else palette.textMuted,
                            fontFamily = palette.fontFamily,
                            fontSize = (palette.baseFontSizeSp - 2f).sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            TerminalSectionHeader(title = "Custom Accent Color")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accentSwatches.forEach { hex ->
                    val isSelected = preferences.themePreset == TerminalThemePreset.CUSTOM &&
                        preferences.customAccentHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) palette.textPrimary else palette.divider,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .background(parseHexColor(hex), RoundedCornerShape(4.dp))
                            .clickable { onSetCustomAccent(hex) }
                    )
                }
            }
        }

        item {
            TerminalSectionHeader(title = "Typography & Display")
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Font size: ${preferences.fontSizeSp.toInt()} sp",
                color = palette.textPrimary,
                fontFamily = palette.fontFamily,
                fontSize = palette.baseFontSizeSp.sp
            )
            Slider(
                value = preferences.fontSizeSp,
                onValueChange = onSetFontSize,
                valueRange = 10f..20f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.primary,
                    activeTrackColor = palette.primary
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalFontFamily.entries.forEach { family ->
                    TerminalButton(
                        label = family.displayName.substringBefore(" "),
                        onClick = { onSetFontFamily(family) },
                        emphasized = preferences.fontFamily == family,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            PreferenceToggleRow(
                label = "Dark surface mode",
                checked = preferences.isDarkMode,
                onCheckedChange = onSetDarkMode
            )
            PreferenceToggleRow(
                label = "Show system info on Home",
                checked = preferences.showSystemInfo,
                onCheckedChange = onSetShowSystemInfo
            )
            PreferenceToggleRow(
                label = "Terminal animations",
                checked = preferences.animationsEnabled,
                onCheckedChange = onSetAnimations
            )
            PreferenceToggleRow(
                label = "Boot screen on launch",
                checked = preferences.bootAnimationEnabled,
                onCheckedChange = onSetBootAnimation
            )
        }

        item {
            TerminalSectionHeader(title = "Clock & Wallpaper")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClockFormat.entries.forEach { format ->
                    TerminalButton(
                        label = if (format == ClockFormat.HOUR_24) "24-Hour" else "12-Hour",
                        onClick = { onSetClockFormat(format) },
                        emphasized = preferences.clockFormat == format,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperMode.entries.forEach { mode ->
                    TerminalButton(
                        label = mode.displayName,
                        onClick = { onSetWallpaperMode(mode) },
                        emphasized = preferences.wallpaperMode == mode,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (preferences.wallpaperMode == WallpaperMode.SYSTEM) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Overlay tint opacity: ${(preferences.wallpaperOverlayAlpha * 100).toInt()}%",
                    color = palette.textPrimary,
                    fontFamily = palette.fontFamily,
                    fontSize = (palette.baseFontSizeSp - 1f).sp
                )
                Slider(
                    value = preferences.wallpaperOverlayAlpha,
                    onValueChange = onSetWallpaperOverlayAlpha,
                    valueRange = 0.35f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.primary,
                        activeTrackColor = palette.primary
                    )
                )
            }
        }

        item {
            TerminalSectionHeader(title = "Boot Greeting")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                        .background(palette.surface, RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    BasicTextField(
                        value = greetingDraft,
                        onValueChange = { greetingDraft = it.take(120) },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.textPrimary,
                            fontFamily = palette.fontFamily,
                            fontSize = palette.baseFontSizeSp.sp
                        ),
                        cursorBrush = SolidColor(palette.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TerminalButton(
                    label = "Save",
                    onClick = { onSetBootGreeting(greetingDraft) },
                    emphasized = true
                )
            }
        }

        item {
            TerminalSectionHeader(title = "Default Launcher")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = "Set as Home App",
                    onClick = onOpenDefaultLauncher,
                    emphasized = true,
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "Reset Defaults",
                    onClick = onResetSettings,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalTerminalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = palette.textPrimary,
            fontFamily = palette.fontFamily,
            fontSize = palette.baseFontSizeSp.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.background,
                checkedTrackColor = palette.primary
            )
        )
    }
}
