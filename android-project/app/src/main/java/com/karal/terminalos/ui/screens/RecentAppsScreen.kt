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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.model.InstalledAppInfo
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.components.TerminalSectionHeader
import com.karal.terminalos.ui.theme.LocalTerminalPalette

@Composable
fun RecentAppsScreen(
    recentApps: List<InstalledAppInfo>,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onClearHistory: () -> Unit,
    onBrowseApps: () -> Unit
) {
    val palette = LocalTerminalPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        TerminalSectionHeader(
            title = "Recent Applications",
            trailing = "${recentApps.size} tracked"
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (recentApps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "No apps launched from this launcher yet.",
                        color = palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = palette.baseFontSizeSp.sp
                    )
                    TerminalButton(
                        label = "Browse Applications",
                        onClick = onBrowseApps,
                        emphasized = true
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stored locally inside DataStore",
                    color = palette.textMuted,
                    fontFamily = palette.fontFamily,
                    fontSize = (palette.baseFontSizeSp - 2f).sp
                )
                TerminalButton(
                    label = "Clear History",
                    onClick = onClearHistory
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(recentApps, key = { _, app -> app.packageName }) { index, app ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLaunchApp(app) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "[${(index + 1).toString().padStart(2, '0')}]",
                                color = palette.textMuted,
                                fontFamily = palette.fontFamily,
                                fontSize = (palette.baseFontSizeSp - 1f).sp,
                                modifier = Modifier.width(44.dp)
                            )
                            if (app.icon != null) {
                                Image(
                                    bitmap = app.icon,
                                    contentDescription = "${app.label} icon",
                                    modifier = Modifier
                                        .size(28.dp)
                                        .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                                )
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                                        .background(palette.primaryDim, RoundedCornerShape(4.dp))
                                ) {
                                    Text(
                                        text = app.label.take(1).uppercase(),
                                        color = palette.primary,
                                        fontFamily = palette.fontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = palette.textPrimary,
                                    fontFamily = palette.fontFamily,
                                    fontSize = palette.baseFontSizeSp.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Launches: ${app.launchCount}",
                                    color = palette.textMuted,
                                    fontFamily = palette.fontFamily,
                                    fontSize = (palette.baseFontSizeSp - 2f).sp
                                )
                            }
                            Text(
                                text = "OPEN >",
                                color = palette.primary,
                                fontFamily = palette.fontFamily,
                                fontSize = (palette.baseFontSizeSp - 2f).sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TerminalDivider()
                    }
                }
            }
        }
    }
}
