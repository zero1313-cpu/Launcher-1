package com.karal.terminalos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.BuildConfig
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalKeyValueRow
import com.karal.terminalos.ui.components.TerminalSectionHeader
import com.karal.terminalos.ui.theme.LocalTerminalPalette

@Composable
fun AboutScreen(
    onOpenDefaultLauncher: () -> Unit
) {
    val palette = LocalTerminalPalette.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "KARAL TERMINAL OS",
                color = palette.primary,
                fontFamily = palette.fontFamily,
                fontSize = (palette.baseFontSizeSp + 4f).sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Touch-first Android Home Launcher designed with a classic Linux terminal visual language. No command typing, no root access, and no internet connection required.",
                color = palette.textMuted,
                fontFamily = palette.fontFamily,
                fontSize = (palette.baseFontSizeSp - 1f).sp,
                lineHeight = (palette.baseFontSizeSp + 4f).sp
            )
        }

        item {
            TerminalSectionHeader(title = "Build Details")
            Spacer(modifier = Modifier.height(6.dp))
            Column {
                TerminalKeyValueRow("VERSION", BuildConfig.VERSION_NAME)
                TerminalKeyValueRow("PACKAGE", BuildConfig.APPLICATION_ID)
                TerminalKeyValueRow("UI STACK", "Kotlin + Jetpack Compose")
                TerminalKeyValueRow("STORAGE", "AndroidX DataStore (Local)")
                TerminalKeyValueRow("TARGET", "Android 16 (API 36)")
                TerminalKeyValueRow("NETWORK", "100% Offline Operation")
            }
        }

        item {
            TerminalSectionHeader(title = "Privacy Guarantee")
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "This launcher collects zero telemetry, makes zero network calls, includes no analytics SDKs, and requires no account login. Preferences and recent app history stay strictly inside app-private local storage.",
                color = palette.textMuted,
                fontFamily = palette.fontFamily,
                fontSize = (palette.baseFontSizeSp - 1f).sp,
                lineHeight = (palette.baseFontSizeSp + 4f).sp
            )
        }

        item {
            TerminalButton(
                label = "Open Default Home App Settings",
                onClick = onOpenDefaultLauncher,
                emphasized = true
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
