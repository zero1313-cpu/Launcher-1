package com.karal.terminalos.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.model.AppShortcutInfo
import com.karal.terminalos.model.AppSortOrder
import com.karal.terminalos.model.InstalledAppInfo
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.components.TerminalSectionHeader
import com.karal.terminalos.ui.theme.LocalTerminalPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppsScreen(
    apps: List<InstalledAppInfo>,
    searchQuery: String,
    sortOrder: AppSortOrder,
    isLoading: Boolean,
    selectedShortcuts: Pair<InstalledAppInfo, List<AppShortcutInfo>>?,
    onSearchChange: (String) -> Unit,
    onToggleSort: () -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onOpenShortcuts: (InstalledAppInfo) -> Unit,
    onDismissShortcuts: () -> Unit,
    onLaunchShortcut: (AppShortcutInfo) -> Unit,
    onOpenAppSettings: (String) -> Unit
) {
    val palette = LocalTerminalPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        TerminalSectionHeader(
            title = "Application Directory",
            trailing = "${apps.size} matched"
        )
        Spacer(modifier = Modifier.height(10.dp))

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
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search installed apps...",
                        color = palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = palette.baseFontSizeSp.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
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

            if (searchQuery.isNotEmpty()) {
                TerminalButton(
                    label = "Clear",
                    onClick = { onSearchChange("") }
                )
            }
            TerminalButton(
                label = sortOrder.displayName,
                onClick = onToggleSort
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedShortcuts != null) {
            val (app, shortcuts) = selectedShortcuts
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.primary, RoundedCornerShape(4.dp))
                    .background(palette.surfaceElevated, RoundedCornerShape(4.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${app.label} actions",
                        color = palette.primary,
                        fontFamily = palette.fontFamily,
                        fontSize = palette.baseFontSizeSp.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TerminalButton(label = "Close", onClick = onDismissShortcuts)
                }
                if (shortcuts.isEmpty()) {
                    Text(
                        text = "No dynamic app shortcuts published by this app.",
                        color = palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = (palette.baseFontSizeSp - 1f).sp
                    )
                } else {
                    shortcuts.forEach { shortcut ->
                        TerminalButton(
                            label = shortcut.shortLabel,
                            onClick = { onLaunchShortcut(shortcut) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TerminalButton(
                        label = "Open App",
                        onClick = {
                            onDismissShortcuts()
                            onLaunchApp(app)
                        },
                        emphasized = true,
                        modifier = Modifier.weight(1f)
                    )
                    TerminalButton(
                        label = "App Info",
                        onClick = {
                            onDismissShortcuts()
                            onOpenAppSettings(app.packageName)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = palette.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Loading applications...",
                            color = palette.textMuted,
                            fontFamily = palette.fontFamily,
                            fontSize = palette.baseFontSizeSp.sp
                        )
                    }
                }
            }

            apps.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching apps found for \"$searchQuery\".",
                        color = palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = palette.baseFontSizeSp.sp
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(
                        items = apps,
                        key = { _, app -> "${app.packageName}/${app.activityName}" }
                    ) { index, app ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = { onLaunchApp(app) },
                                        onLongClick = { onOpenShortcuts(app) }
                                    )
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
                                        text = app.packageName,
                                        color = palette.textMuted,
                                        fontFamily = palette.fontFamily,
                                        fontSize = (palette.baseFontSizeSp - 3f).sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TerminalButton(
                                    label = "More",
                                    onClick = { onOpenShortcuts(app) }
                                )
                            }
                            TerminalDivider()
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}
