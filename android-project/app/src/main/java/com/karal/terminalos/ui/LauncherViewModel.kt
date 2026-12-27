package com.karal.terminalos.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.karal.terminalos.data.AppRepository
import com.karal.terminalos.data.DeviceInfoProvider
import com.karal.terminalos.data.PreferencesRepository
import com.karal.terminalos.model.AppShortcutInfo
import com.karal.terminalos.model.AppSortOrder
import com.karal.terminalos.model.ClockFormat
import com.karal.terminalos.model.DeviceSnapshot
import com.karal.terminalos.model.InstalledAppInfo
import com.karal.terminalos.model.LauncherDestination
import com.karal.terminalos.model.LauncherPreferences
import com.karal.terminalos.model.TerminalFontFamily
import com.karal.terminalos.model.TerminalNotification
import com.karal.terminalos.model.TerminalThemePreset
import com.karal.terminalos.model.WallpaperMode
import com.karal.terminalos.service.KaralNotificationListenerService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val appRepository: AppRepository,
    private val deviceInfoProvider: DeviceInfoProvider
) : ViewModel() {

    val preferences: StateFlow<LauncherPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LauncherPreferences()
        )

    private val _currentDestination = MutableStateFlow(LauncherDestination.HOME)
    val currentDestination: StateFlow<LauncherDestination> = _currentDestination.asStateFlow()

    private val _showBootSequence = MutableStateFlow(true)
    val showBootSequence: StateFlow<Boolean> = _showBootSequence.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val allApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(AppSortOrder.ALPHABETICAL)
    val sortOrder: StateFlow<AppSortOrder> = _sortOrder.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _deviceSnapshot = MutableStateFlow<DeviceSnapshot?>(null)
    val deviceSnapshot: StateFlow<DeviceSnapshot?> = _deviceSnapshot.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _selectedShortcuts = MutableStateFlow<Pair<InstalledAppInfo, List<AppShortcutInfo>>?>(null)
    val selectedShortcuts: StateFlow<Pair<InstalledAppInfo, List<AppShortcutInfo>>?> =
        _selectedShortcuts.asStateFlow()

    private val _hasNotificationAccess = MutableStateFlow(false)
    val hasNotificationAccess: StateFlow<Boolean> = _hasNotificationAccess.asStateFlow()

    val notifications: StateFlow<List<TerminalNotification>> =
        KaralNotificationListenerService.notifications

    val filteredApps: StateFlow<List<InstalledAppInfo>> = combine(
        _installedApps,
        _searchQuery,
        _sortOrder
    ) { apps, query, sort ->
        val trimmed = query.trim().lowercase()
        val matching = if (trimmed.isEmpty()) {
            apps
        } else {
            apps.filter {
                it.label.lowercase().contains(trimmed) ||
                    it.packageName.lowercase().contains(trimmed)
            }
        }
        when (sort) {
            AppSortOrder.ALPHABETICAL -> matching.sortedBy { it.label.lowercase() }
            AppSortOrder.RECENT -> matching.sortedWith(
                compareByDescending<InstalledAppInfo> { it.lastLaunchedEpochMs }
                    .thenBy { it.label.lowercase() }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val recentApps: StateFlow<List<InstalledAppInfo>> = combine(
        _installedApps,
        preferences
    ) { apps, prefs ->
        val map = apps.associateBy { it.packageName }
        prefs.recentPackageHistory.mapNotNull { map[it] }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            preferences.collectLatest { prefs ->
                if (!prefs.bootAnimationEnabled) {
                    _showBootSequence.value = false
                }
                refreshApps(prefs)
            }
        }
    }

    fun refreshAll(context: Context) {
        _deviceSnapshot.value = deviceInfoProvider.captureSnapshot()
        _hasNotificationAccess.value = KaralNotificationListenerService.hasNotificationAccess(context)
        viewModelScope.launch {
            refreshApps(preferences.value)
        }
    }

    private suspend fun refreshApps(prefs: LauncherPreferences) {
        _isLoadingApps.value = _installedApps.value.isEmpty()
        _installedApps.value = appRepository.loadLaunchableApps(
            recentPackages = prefs.recentPackageHistory,
            launchCounts = prefs.launchCounts
        )
        _isLoadingApps.value = false
    }

    fun finishBootSequence() {
        _showBootSequence.value = false
    }

    fun navigate(destination: LauncherDestination) {
        _currentDestination.value = destination
    }

    fun navigateHome() {
        _currentDestination.value = LauncherDestination.HOME
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSortOrder() {
        _sortOrder.value = if (_sortOrder.value == AppSortOrder.ALPHABETICAL) {
            AppSortOrder.RECENT
        } else {
            AppSortOrder.ALPHABETICAL
        }
    }

    fun launchApp(app: InstalledAppInfo) {
        appRepository.launchApp(app)
            .onSuccess {
                viewModelScope.launch {
                    preferencesRepository.recordAppLaunch(app.packageName)
                }
            }
            .onFailure { error ->
                postMessage("Unable to open ${app.label}: ${error.message ?: "Restricted activity"}")
            }
    }

    fun openShortcutsFor(app: InstalledAppInfo) {
        val shortcuts = appRepository.loadShortcuts(app.packageName)
        _selectedShortcuts.value = app to shortcuts
    }

    fun dismissShortcuts() {
        _selectedShortcuts.value = null
    }

    fun launchShortcut(shortcut: AppShortcutInfo) {
        appRepository.launchShortcut(shortcut)
            .onSuccess { _selectedShortcuts.value = null }
            .onFailure { postMessage("Shortcut unavailable: ${it.message ?: "Launch blocked"}") }
    }

    fun openAppSettings(packageName: String) {
        appRepository.openAppSettings(packageName)
            .onFailure { postMessage("Could not open system app info.") }
    }

    fun openDefaultLauncherSettings() {
        appRepository.openDefaultLauncherSettings()
            .onFailure { postMessage("Open Android Settings > Apps > Default apps > Home app.") }
    }

    fun dismissNotification(key: String) {
        KaralNotificationListenerService.dismissNotification(key)
    }

    fun openNotification(key: String) {
        if (!KaralNotificationListenerService.openNotification(key)) {
            postMessage("Notification action could not be launched.")
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch {
            preferencesRepository.clearRecentHistory()
            postMessage("Recent app history cleared.")
        }
    }

    fun setTheme(preset: TerminalThemePreset) {
        viewModelScope.launch { preferencesRepository.updateTheme(preset) }
    }

    fun setCustomAccentHex(hex: String) {
        viewModelScope.launch { preferencesRepository.updateCustomAccentHex(hex) }
    }

    fun setDarkMode(isDark: Boolean) {
        viewModelScope.launch { preferencesRepository.updateDarkMode(isDark) }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch { preferencesRepository.updateFontSize(sizeSp) }
    }

    fun setFontFamily(family: TerminalFontFamily) {
        viewModelScope.launch { preferencesRepository.updateFontFamily(family) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateAnimationsEnabled(enabled) }
    }

    fun setBootAnimationEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateBootAnimationEnabled(enabled) }
    }

    fun setBootGreeting(greeting: String) {
        viewModelScope.launch { preferencesRepository.updateBootGreeting(greeting) }
    }

    fun setClockFormat(format: ClockFormat) {
        viewModelScope.launch { preferencesRepository.updateClockFormat(format) }
    }

    fun setShowSystemInfo(show: Boolean) {
        viewModelScope.launch { preferencesRepository.updateShowSystemInfo(show) }
    }

    fun setWallpaperMode(mode: WallpaperMode) {
        viewModelScope.launch { preferencesRepository.updateWallpaperMode(mode) }
    }

    fun setWallpaperOverlayAlpha(alpha: Float) {
        viewModelScope.launch { preferencesRepository.updateWallpaperOverlayAlpha(alpha) }
    }

    fun resetSettings() {
        viewModelScope.launch {
            preferencesRepository.resetAllSettings()
            postMessage("Default launcher preferences restored.")
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun postMessage(message: String) {
        _statusMessage.value = message
        viewModelScope.launch {
            delay(3_200L)
            if (_statusMessage.value == message) {
                _statusMessage.value = null
            }
        }
    }
}

class LauncherViewModelFactory(
    private val preferencesRepository: PreferencesRepository,
    private val appRepository: AppRepository,
    private val deviceInfoProvider: DeviceInfoProvider
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LauncherViewModel::class.java)) {
            return LauncherViewModel(
                preferencesRepository,
                appRepository,
                deviceInfoProvider
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
