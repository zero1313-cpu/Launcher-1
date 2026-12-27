package com.karal.terminalos.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.karal.terminalos.model.TerminalNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KaralNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        _isConnected.value = true
        refreshActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _isConnected.value = false
        instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActiveNotifications()
    }

    fun refreshActiveNotifications() {
        val current = runCatching { activeNotifications }.getOrNull() ?: emptyArray()
        val pm = applicationContext.packageManager
        val mapped = current
            .filter { sbn ->
                val flags = sbn.notification.flags
                (flags and Notification.FLAG_GROUP_SUMMARY) == 0
            }
            .sortedByDescending { it.postTime }
            .map { sbn ->
                val extras = sbn.notification.extras
                val appLabel = runCatching {
                    val info = pm.getApplicationInfo(sbn.packageName, 0)
                    pm.getApplicationLabel(info).toString()
                }.getOrDefault(sbn.packageName)

                val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val body = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                    ?: extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

                TerminalNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = appLabel,
                    title = title.ifBlank { appLabel },
                    text = body.ifBlank { "No message body provided." },
                    timestampMs = sbn.postTime,
                    isClearable = sbn.isClearable
                )
            }
        _notifications.value = mapped
    }

    companion object {
        private val _notifications = MutableStateFlow<List<TerminalNotification>>(emptyList())
        val notifications: StateFlow<List<TerminalNotification>> = _notifications.asStateFlow()

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        @Volatile
        private var instance: KaralNotificationListenerService? = null

        fun hasNotificationAccess(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val component = ComponentName(context, KaralNotificationListenerService::class.java)
            return enabled.contains(component.flattenToString()) ||
                enabled.contains(component.flattenToShortString())
        }

        fun dismissNotification(key: String) {
            runCatching { instance?.cancelNotification(key) }
        }

        fun openNotification(key: String): Boolean {
            val service = instance ?: return false
            val sbn = service.activeNotifications?.firstOrNull { it.key == key } ?: return false
            val intent = sbn.notification.contentIntent ?: return false
            return runCatching {
                intent.send()
                true
            }.getOrDefault(false)
        }
    }
}
