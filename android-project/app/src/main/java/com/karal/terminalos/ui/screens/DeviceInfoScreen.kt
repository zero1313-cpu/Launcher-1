package com.karal.terminalos.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.model.DeviceSnapshot
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalKeyValueRow
import com.karal.terminalos.ui.components.TerminalSectionHeader
import com.karal.terminalos.ui.theme.LocalTerminalPalette

@Composable
fun DeviceInfoScreen(
    snapshot: DeviceSnapshot?,
    onRefresh: () -> Unit
) {
    val palette = LocalTerminalPalette.current
    val context = LocalContext.current

    fun openSystemSettings(action: String) {
        runCatching {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            TerminalSectionHeader(
                title = "Device Information",
                trailing = "No root required"
            )
        }

        if (snapshot == null) {
            item {
                Text(
                    text = "Reading Android system properties...",
                    color = palette.textMuted,
                    fontFamily = palette.fontFamily,
                    fontSize = palette.baseFontSizeSp.sp
                )
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TerminalSectionHeader(title = "Identity & OS")
                    Spacer(modifier = Modifier.height(4.dp))
                    TerminalKeyValueRow("HOSTNAME", snapshot.hostname)
                    TerminalKeyValueRow("VENDOR", snapshot.manufacturer)
                    TerminalKeyValueRow("MODEL", snapshot.model)
                    TerminalKeyValueRow("ANDROID", snapshot.androidVersion)
                    TerminalKeyValueRow("API LEVEL", snapshot.apiLevel.toString())
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TerminalSectionHeader(title = "Power & Connectivity")
                    Spacer(modifier = Modifier.height(4.dp))
                    TerminalKeyValueRow("BATTERY", "${snapshot.batteryPercent}%")
                    TerminalKeyValueRow("CHARGING", if (snapshot.isCharging) "Yes" else "Discharging")
                    TerminalKeyValueRow("TEMP", "${snapshot.batteryTempCelsius} C")
                    TerminalKeyValueRow("NETWORK", snapshot.networkStatus)
                    TerminalKeyValueRow("TRANSPORT", snapshot.networkType)
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TerminalSectionHeader(title = "Storage, Memory & CPU")
                    Spacer(modifier = Modifier.height(4.dp))
                    TerminalKeyValueRow(
                        "STORAGE",
                        "${snapshot.storageFreeText} free / ${snapshot.storageTotalText} (${snapshot.storageUsedPercent}% used)"
                    )
                    TerminalKeyValueRow(
                        "RAM",
                        "${snapshot.ramFreeText} free / ${snapshot.ramTotalText} (${snapshot.ramUsedPercent}% used)"
                    )
                    TerminalKeyValueRow("DISPLAY", "${snapshot.screenResolution} @ ${snapshot.screenDensityDpi} dpi")
                    TerminalKeyValueRow("CPU ARCH", snapshot.cpuArchitecture)
                    TerminalKeyValueRow("ABIS", snapshot.supportedAbis)
                }
            }
        }

        item {
            TerminalSectionHeader(title = "Android System Quick Links")
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TerminalButton(
                        label = "Refresh Data",
                        onClick = onRefresh,
                        emphasized = true,
                        modifier = Modifier.weight(1f)
                    )
                    TerminalButton(
                        label = "Android Settings",
                        onClick = { openSystemSettings(Settings.ACTION_SETTINGS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TerminalButton(
                        label = "Wi-Fi",
                        onClick = { openSystemSettings(Settings.ACTION_WIFI_SETTINGS) },
                        modifier = Modifier.weight(1f)
                    )
                    TerminalButton(
                        label = "Display",
                        onClick = { openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TerminalButton(
                        label = "Battery",
                        onClick = { openSystemSettings(Intent.ACTION_POWER_USAGE_SUMMARY) },
                        modifier = Modifier.weight(1f)
                    )
                    TerminalButton(
                        label = "Storage",
                        onClick = { openSystemSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
