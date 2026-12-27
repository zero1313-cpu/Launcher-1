package com.karal.terminalos.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.DisplayMetrics
import android.view.WindowManager
import com.karal.terminalos.model.DeviceSnapshot
import java.util.Locale

class DeviceInfoProvider(private val context: Context) {

    fun captureSnapshot(): DeviceSnapshot {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0

        val (netStatus, netType) = readNetworkStatus()
        val (freeStorage, totalStorage, storagePct) = readStorageInfo()
        val (freeRam, totalRam, ramPct) = readMemoryInfo()
        val (resolution, densityDpi) = readDisplayInfo()

        val rawHost = "${Build.MANUFACTURER}-${Build.MODEL}"
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(22)

        return DeviceSnapshot(
            hostname = if (rawHost.isNotBlank()) "root@$rawHost" else "root@karal-device",
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase(Locale.ROOT) },
            model = Build.MODEL,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            apiLevel = Build.VERSION.SDK_INT,
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            batteryTempCelsius = rawTemp / 10f,
            networkStatus = netStatus,
            networkType = netType,
            storageFreeText = formatBytes(freeStorage),
            storageTotalText = formatBytes(totalStorage),
            storageUsedPercent = storagePct,
            ramFreeText = formatBytes(freeRam),
            ramTotalText = formatBytes(totalRam),
            ramUsedPercent = ramPct,
            screenResolution = resolution,
            screenDensityDpi = densityDpi,
            cpuArchitecture = System.getProperty("os.arch") ?: Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(", ")
        )
    }

    private fun readNetworkStatus(): Pair<String, String> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return "Offline" to "None"
        val network = cm.activeNetwork ?: return "Disconnected" to "None"
        val caps = cm.getNetworkCapabilities(network) ?: return "Disconnected" to "None"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Connected" to "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Connected" to "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Connected" to "Ethernet"
            else -> "Connected" to "Other"
        }
    }

    private fun readStorageInfo(): Triple<Long, Long, Int> = runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes
        val free = stat.availableBytes
        val usedPct = if (total > 0L) (((total - free) * 100L) / total).toInt() else 0
        Triple(free, total, usedPct)
    }.getOrDefault(Triple(0L, 0L, 0))

    private fun readMemoryInfo(): Triple<Long, Long, Int> = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return Triple(0L, 0L, 0)
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val total = info.totalMem
        val avail = info.availMem
        val usedPct = if (total > 0L) (((total - avail) * 100L) / total).toInt() else 0
        Triple(avail, total, usedPct)
    }.getOrDefault(Triple(0L, 0L, 0))

    private fun readDisplayInfo(): Pair<String, Int> {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            ?: return "Unknown" to 0
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            val dpi = context.resources.displayMetrics.densityDpi
            "${bounds.width()} x ${bounds.height()}" to dpi
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            "${dm.widthPixels} x ${dm.heightPixels}" to dm.densityDpi
        }
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) {
            String.format(Locale.ROOT, "%.1f GB", gb)
        } else {
            val mb = bytes / (1024.0 * 1024.0)
            String.format(Locale.ROOT, "%.0f MB", mb)
        }
    }
}
