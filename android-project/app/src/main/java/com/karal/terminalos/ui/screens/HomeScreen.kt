package com.karal.terminalos.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.model.ClockFormat
import com.karal.terminalos.model.DeviceSnapshot
import com.karal.terminalos.model.InstalledAppInfo
import com.karal.terminalos.model.LauncherDestination
import com.karal.terminalos.model.LauncherPreferences
import com.karal.terminalos.ui.components.BlinkingCursor
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.components.TerminalKeyValueRow
import com.karal.terminalos.ui.components.TerminalSectionHeader
import com.karal.terminalos.ui.components.TypingRevealText
import com.karal.terminalos.ui.theme.LocalTerminalPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    preferences: LauncherPreferences,
    deviceSnapshot: DeviceSnapshot?,
    apps: List<InstalledAppInfo>,
    recentApps: List<InstalledAppInfo>,
    notificationCount: Int,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onNavigate: (LauncherDestination) -> Unit
) {
    val palette = LocalTerminalPalette.current
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val timePattern = if (preferences.clockFormat == ClockFormat.HOUR_24) "HH:mm:ss" else "hh:mm:ss a"
    val timeText = remember(nowMs, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(nowMs))
    }
    val dateText = remember(nowMs / 60_000L) {
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date(nowMs))
    }

    val quickApps = remember(apps) { apps.take(8) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = deviceSnapshot?.hostname ?: "root@karal-device",
                    color = palette.primary,
                    fontFamily = palette.fontFamily,
                    fontSize = (palette.baseFontSizeSp + 1f).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                BlinkingCursor()
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$timeText  |  $dateText",
                color = palette.textPrimary,
                fontFamily = palette.fontFamily,
                fontSize = (palette.baseFontSizeSp + 3f).sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            TypingRevealText(text = preferences.bootGreeting)
        }

        if (preferences.showSystemInfo && deviceSnapshot != null) {
            item {
                TerminalSectionHeader(
                    title = "System Information",
                    trailing = "Details >"
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(LauncherDestination.DEVICE) }
                        .padding(vertical = 8.dp)
                ) {
                    TerminalKeyValueRow("DEVICE", "${deviceSnapshot.manufacturer} ${deviceSnapshot.model}")
                    TerminalKeyValueRow("OS", "Android ${deviceSnapshot.androidVersion} (API ${deviceSnapshot.apiLevel})")
                    TerminalKeyValueRow(
                        "BATTERY",
                        "${deviceSnapshot.batteryPercent}%${if (deviceSnapshot.isCharging) " (Charging)" else ""}"
                    )
                    TerminalKeyValueRow("NETWORK", "${deviceSnapshot.networkStatus} (${deviceSnapshot.networkType})")
                    TerminalKeyValueRow(
                        "STORAGE",
                        "${deviceSnapshot.storageFreeText} free / ${deviceSnapshot.storageTotalText}"
                    )
                    TerminalKeyValueRow(
                        "MEMORY",
                        "${deviceSnapshot.ramFreeText} free / ${deviceSnapshot.ramTotalText}"
                    )
                    TerminalKeyValueRow("CPU ARCH", deviceSnapshot.cpuArchitecture)
                    TerminalKeyValueRow("ALERTS", "$notificationCount active notifications")
                }
            }
        }

        if (recentApps.isNotEmpty()) {
            item {
                TerminalSectionHeader(
                    title = "Recently Used",
                    trailing = "${recentApps.size.coerceAtMost(4)} items"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentApps.take(4).forEachIndexed { index, app ->
                        AppQuickRow(
                            indexLabel = (index + 1).toString().padStart(2, '0'),
                            app = app,
                            onClick = { onLaunchApp(app) }
                        )
                    }
                }
            }
        }

        item {
            TerminalSectionHeader(
                title = "Applications",
                trailing = "${apps.size} installed"
            )
        }

        if (quickApps.isEmpty()) {
            item {
                Text(
                    text = "Scanning installed launchable applications...",
                    color = palette.textMuted,
                    fontFamily = palette.fontFamily,
                    fontSize = palette.baseFontSizeSp.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            itemsIndexed(quickApps, key = { _, app -> "${app.packageName}/${app.activityName}" }) { idx, app ->
                AppQuickRow(
                    indexLabel = (idx + 1).toString().padStart(2, '0'),
                    app = app,
                    onClick = { onLaunchApp(app) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = "All Apps (${apps.size})",
                    onClick = { onNavigate(LauncherDestination.APPS) },
                    emphasized = true,
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "Themes",
                    onClick = { onNavigate(LauncherDestination.SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AppQuickRow(
    indexLabel: String,
    app: InstalledAppInfo,
    onClick: () -> Unit
) {
    val palette = LocalTerminalPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "[$indexLabel]",
                color = palette.textMuted,
                fontFamily = palette.fontFamily,
                fontSize = (palette.baseFontSizeSp - 1f).sp,
                modifier = Modifier.width(42.dp)
            )
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = "${app.label} icon",
                    modifier = Modifier
                        .size(24.dp)
                        .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                        .background(palette.primaryDim, RoundedCornerShape(4.dp))
                ) {
                    Text(
                        text = app.label.take(1).uppercase(),
                        color = palette.primary,
                        fontFamily = palette.fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = app.label,
                color = palette.textPrimary,
                fontFamily = palette.fontFamily,
                fontSize = palette.baseFontSizeSp.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = ">",
                color = palette.textMuted,
                fontFamily = palette.fontFamily,
                fontSize = palette.baseFontSizeSp.sp
            )
        }
        TerminalDivider()
    }
}
