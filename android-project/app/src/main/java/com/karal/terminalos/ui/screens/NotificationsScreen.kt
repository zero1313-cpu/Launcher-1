package com.karal.terminalos.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.model.TerminalNotification
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.components.TerminalSectionHeader
import com.karal.terminalos.ui.theme.LocalTerminalPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    hasAccess: Boolean,
    notifications: List<TerminalNotification>,
    onOpenNotification: (String) -> Unit,
    onDismissNotification: (String) -> Unit
) {
    val palette = LocalTerminalPalette.current
    val context = LocalContext.current
    var expandedKey by remember { mutableStateOf<String?>(null) }

    fun openAccessSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            TerminalSectionHeader(
                title = "Notifications",
                trailing = if (hasAccess) "${notifications.size} active" else "Access off"
            )
        }

        if (!hasAccess) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                        .background(palette.surface, RoundedCornerShape(4.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Notification Access Permission Required",
                        color = palette.primary,
                        fontFamily = palette.fontFamily,
                        fontSize = palette.baseFontSizeSp.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "To display active alerts inside this terminal screen, Android requires explicit Notification Listener approval. Enable \"KARAL Terminal Notifications\" in System Settings.",
                        color = palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = (palette.baseFontSizeSp - 1f).sp,
                        lineHeight = (palette.baseFontSizeSp + 4f).sp
                    )
                    TerminalButton(
                        label = "Open Notification Access Settings",
                        onClick = { openAccessSettings() },
                        emphasized = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else if (notifications.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No active notifications.",
                        color = palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = palette.baseFontSizeSp.sp
                    )
                }
            }
        } else {
            items(notifications, key = { it.key }) { item ->
                val isExpanded = expandedKey == item.key
                val timeStr = remember(item.timestampMs) {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.timestampMs))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                        .background(palette.surface, RoundedCornerShape(4.dp))
                        .clickable {
                            expandedKey = if (isExpanded) null else item.key
                        }
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.appName.uppercase(),
                            color = palette.primary,
                            fontFamily = palette.fontFamily,
                            fontSize = (palette.baseFontSizeSp - 2f).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = timeStr,
                            color = palette.textMuted,
                            fontFamily = palette.fontFamily,
                            fontSize = (palette.baseFontSizeSp - 2f).sp
                        )
                    }
                    Text(
                        text = item.title,
                        color = palette.textPrimary,
                        fontFamily = palette.fontFamily,
                        fontSize = palette.baseFontSizeSp.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = if (isExpanded) 4 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.text,
                        color = palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = (palette.baseFontSizeSp - 1f).sp,
                        maxLines = if (isExpanded) 8 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isExpanded) {
                        TerminalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TerminalButton(
                                label = "Open",
                                onClick = { onOpenNotification(item.key) },
                                emphasized = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (item.isClearable) {
                                TerminalButton(
                                    label = "Dismiss",
                                    onClick = { onDismissNotification(item.key) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            TerminalSectionHeader(title = "Android Platform Limits")
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Standard third-party Android launchers cannot replace the protected system notification shade, lock screen, or status bar icons. Notifications shown here use Android's official NotificationListenerService API strictly on-device with your explicit permission.",
                color = palette.textMuted,
                fontFamily = palette.fontFamily,
                fontSize = (palette.baseFontSizeSp - 2f).sp,
                lineHeight = (palette.baseFontSizeSp + 3f).sp
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
