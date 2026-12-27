package com.karal.terminalos.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Process
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.karal.terminalos.model.AppShortcutInfo
import com.karal.terminalos.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    private val iconCache = LruCache<String, ImageBitmap>(180)

    suspend fun loadLaunchableApps(
        recentPackages: List<String>,
        launchCounts: Map<String, Int>
    ): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val ownPackage = context.packageName
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolved = runCatching {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(launcherIntent, 0)
            }
        }.getOrDefault(emptyList())

        val recentRank = recentPackages.withIndex().associate { it.value to it.index }

        resolved
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != ownPackage }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { resolveInfo ->
                val pkg = resolveInfo.activityInfo.packageName
                val act = resolveInfo.activityInfo.name
                val label = resolveInfo.loadLabel(packageManager)?.toString()?.trim()
                    .takeUnless { it.isNullOrBlank() } ?: pkg

                val cacheKey = "$pkg/$act"
                val icon = iconCache.get(cacheKey) ?: run {
                    val drawable = runCatching { resolveInfo.loadIcon(packageManager) }.getOrNull()
                    drawable?.toSmallImageBitmap(72)?.also { iconCache.put(cacheKey, it) }
                }

                val rank = recentRank[pkg]
                InstalledAppInfo(
                    label = label,
                    packageName = pkg,
                    activityName = act,
                    icon = icon,
                    lastLaunchedEpochMs = if (rank != null) (1_000_000L - rank) else 0L,
                    launchCount = launchCounts[pkg] ?: 0
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun launchApp(app: InstalledAppInfo): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = packageManager.getLaunchIntentForPackage(app.packageName)
                ?: throw IllegalStateException("No launchable activity found for ${app.label}.")
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        }
    }

    fun loadShortcuts(packageName: String): List<AppShortcutInfo> {
        val service = launcherApps ?: return emptyList()
        if (!service.hasShortcutHostPermission()) return emptyList()

        return runCatching {
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(packageName)
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
            }
            service.getShortcuts(query, Process.myUserHandle())
                ?.map { info ->
                    AppShortcutInfo(
                        id = info.id,
                        shortLabel = info.shortLabel?.toString().orEmpty().ifBlank { info.id },
                        longLabel = info.longLabel?.toString().orEmpty(),
                        packageName = info.`package`
                    )
                }
                ?.take(6)
                ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun launchShortcut(shortcut: AppShortcutInfo): Result<Unit> = runCatching {
        val service = launcherApps
            ?: throw IllegalStateException("LauncherApps service unavailable.")
        service.startShortcut(
            shortcut.packageName,
            shortcut.id,
            null,
            null,
            Process.myUserHandle()
        )
    }

    fun openAppSettings(packageName: String): Result<Unit> = runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openDefaultLauncherSettings(): Result<Unit> = runCatching {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun Drawable.toSmallImageBitmap(sizePx: Int): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
            val scaled = Bitmap.createScaledBitmap(bitmap, sizePx, sizePx, true)
            return scaled.asImageBitmap()
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bitmap.asImageBitmap()
    }
}
