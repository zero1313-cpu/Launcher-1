package com.karal.terminalos

import com.karal.terminalos.model.ClockFormat
import com.karal.terminalos.model.LauncherDestination
import com.karal.terminalos.model.LauncherPreferences
import com.karal.terminalos.model.TerminalThemePreset
import com.karal.terminalos.ui.theme.parseHexColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherLogicTest {

    @Test
    fun defaultPreferences_areOfflineAndDarkGreen() {
        val prefs = LauncherPreferences()
        assertEquals(TerminalThemePreset.GREEN, prefs.themePreset)
        assertTrue(prefs.isDarkMode)
        assertTrue(prefs.showSystemInfo)
        assertEquals(ClockFormat.HOUR_24, prefs.clockFormat)
        assertEquals(13f, prefs.fontSizeSp, 0.01f)
    }

    @Test
    fun allSevenDestinationsExist() {
        assertEquals(7, LauncherDestination.entries.size)
        assertTrue(LauncherDestination.entries.contains(LauncherDestination.HOME))
        assertTrue(LauncherDestination.entries.contains(LauncherDestination.APPS))
        assertTrue(LauncherDestination.entries.contains(LauncherDestination.RECENTS))
        assertTrue(LauncherDestination.entries.contains(LauncherDestination.DEVICE))
        assertTrue(LauncherDestination.entries.contains(LauncherDestination.NOTIFICATIONS))
        assertTrue(LauncherDestination.entries.contains(LauncherDestination.SETTINGS))
        assertTrue(LauncherDestination.entries.contains(LauncherDestination.ABOUT))
    }

    @Test
    fun hexColorParser_handlesValidAndInvalidInputs() {
        val amber = parseHexColor("#FFB300")
        assertEquals(1.0f, amber.red, 0.01f)
        val fallback = parseHexColor("not-a-color")
        assertFalse(fallback.green == 0f)
    }
}
