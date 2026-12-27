package com.karal.terminalos.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karal.terminalos.model.LauncherDestination
import com.karal.terminalos.model.WallpaperMode
import com.karal.terminalos.ui.components.TerminalNavBar
import com.karal.terminalos.ui.screens.AboutScreen
import com.karal.terminalos.ui.screens.AppsScreen
import com.karal.terminalos.ui.screens.BootScreen
import com.karal.terminalos.ui.screens.DeviceInfoScreen
import com.karal.terminalos.ui.screens.HomeScreen
import com.karal.terminalos.ui.screens.NotificationsScreen
import com.karal.terminalos.ui.screens.RecentAppsScreen
import com.karal.terminalos.ui.screens.SettingsThemesScreen
import com.karal.terminalos.ui.theme.KaralTerminalTheme
import com.karal.terminalos.ui.theme.LocalTerminalPalette

@Composable
fun KaralTerminalApp(viewModel: LauncherViewModel) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val showBoot by viewModel.showBootSequence.collectAsStateWithLifecycle()
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val recentApps by viewModel.recentApps.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val deviceSnapshot by viewModel.deviceSnapshot.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val hasNotificationAccess by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()
    val selectedShortcuts by viewModel.selectedShortcuts.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    BackHandler(enabled = destination != LauncherDestination.HOME || showBoot) {
        if (showBoot) {
            viewModel.finishBootSequence()
        } else {
            viewModel.navigateHome()
        }
    }

    KaralTerminalTheme(preferences = prefs) {
        val palette = LocalTerminalPalette.current
        val containerBackground = if (prefs.wallpaperMode == WallpaperMode.SYSTEM) {
            palette.background.copy(alpha = prefs.wallpaperOverlayAlpha)
        } else {
            palette.background
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(containerBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (showBoot && prefs.bootAnimationEnabled) {
                BootScreen(
                    hostname = deviceSnapshot?.hostname ?: "root@karal-device",
                    greeting = prefs.bootGreeting,
                    onComplete = viewModel::finishBootSequence
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = destination,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "launcherScreen"
                        ) { target ->
                            when (target) {
                                LauncherDestination.HOME -> HomeScreen(
                                    preferences = prefs,
                                    deviceSnapshot = deviceSnapshot,
                                    apps = allApps,
                                    recentApps = recentApps,
                                    notificationCount = notifications.size,
                                    onLaunchApp = viewModel::launchApp,
                                    onNavigate = viewModel::navigate
                                )

                                LauncherDestination.APPS -> AppsScreen(
                                    apps = filteredApps,
                                    searchQuery = searchQuery,
                                    sortOrder = sortOrder,
                                    isLoading = isLoadingApps,
                                    selectedShortcuts = selectedShortcuts,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onToggleSort = viewModel::toggleSortOrder,
                                    onLaunchApp = viewModel::launchApp,
                                    onOpenShortcuts = viewModel::openShortcutsFor,
                                    onDismissShortcuts = viewModel::dismissShortcuts,
                                    onLaunchShortcut = viewModel::launchShortcut,
                                    onOpenAppSettings = viewModel::openAppSettings
                                )

                                LauncherDestination.RECENTS -> RecentAppsScreen(
                                    recentApps = recentApps,
                                    onLaunchApp = viewModel::launchApp,
                                    onClearHistory = viewModel::clearRecentHistory,
                                    onBrowseApps = { viewModel.navigate(LauncherDestination.APPS) }
                                )

                                LauncherDestination.DEVICE -> DeviceInfoScreen(
                                    snapshot = deviceSnapshot,
                                    onRefresh = { viewModel.refreshAll(context) }
                                )

                                LauncherDestination.NOTIFICATIONS -> NotificationsScreen(
                                    hasAccess = hasNotificationAccess,
                                    notifications = notifications,
                                    onOpenNotification = viewModel::openNotification,
                                    onDismissNotification = viewModel::dismissNotification
                                )

                                LauncherDestination.SETTINGS -> SettingsThemesScreen(
                                    preferences = prefs,
                                    onSelectTheme = viewModel::setTheme,
                                    onSetCustomAccent = viewModel::setCustomAccentHex,
                                    onSetDarkMode = viewModel::setDarkMode,
                                    onSetFontSize = viewModel::setFontSize,
                                    onSetFontFamily = viewModel::setFontFamily,
                                    onSetAnimations = viewModel::setAnimationsEnabled,
                                    onSetBootAnimation = viewModel::setBootAnimationEnabled,
                                    onSetBootGreeting = viewModel::setBootGreeting,
                                    onSetClockFormat = viewModel::setClockFormat,
                                    onSetShowSystemInfo = viewModel::setShowSystemInfo,
                                    onSetWallpaperMode = viewModel::setWallpaperMode,
                                    onSetWallpaperOverlayAlpha = viewModel::setWallpaperOverlayAlpha,
                                    onOpenDefaultLauncher = viewModel::openDefaultLauncherSettings,
                                    onResetSettings = viewModel::resetSettings
                                )

                                LauncherDestination.ABOUT -> AboutScreen(
                                    onOpenDefaultLauncher = viewModel::openDefaultLauncherSettings
                                )
                            }
                        }
                    }

                    if (statusMessage != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .border(1.dp, palette.primary, RoundedCornerShape(4.dp))
                                .background(palette.surfaceElevated, RoundedCornerShape(4.dp))
                                .clickable { viewModel.clearStatusMessage() }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = statusMessage.orEmpty(),
                                color = palette.primary,
                                fontFamily = palette.fontFamily,
                                fontSize = (palette.baseFontSizeSp - 1f).sp
                            )
                        }
                    }

                    TerminalNavBar(
                        current = destination,
                        notificationCount = notifications.size,
                        onSelect = viewModel::navigate
                    )
                }
            }
        }
    }
}
