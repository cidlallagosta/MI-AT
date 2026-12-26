package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Queries real launchable apps installed on the phone or car head unit
 * using PackageManager (API 24–37 compatible via <queries> LAUNCHER intent).
 */
class InstalledAppsRepository(context: Context) {

    private val appContext = context.applicationContext
    private val iconCache = LruCache<String, ImageBitmap>(80)

    suspend fun loadLaunchableApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = appContext.packageManager
        val selfPkg = appContext.packageName
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        }.getOrDefault(emptyList())

        val unique = LinkedHashMap<String, InstalledAppInfo>()
        for (info in resolved) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == selfPkg) continue
            if (unique.containsKey(pkg)) continue

            val label = runCatching {
                info.loadLabel(pm).toString().trim()
            }.getOrDefault(pkg).ifBlank { pkg }

            val isSystem = (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            unique[pkg] = InstalledAppInfo(
                packageName = pkg,
                activityName = activityInfo.name,
                label = label,
                isSystemApp = isSystem,
            )
        }

        unique.values.sortedBy { it.label.lowercase() }
    }

    suspend fun loadAppIcon(packageName: String, sizePx: Int = 112): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }
        return withContext(Dispatchers.IO) {
            val drawable = runCatching {
                appContext.packageManager.getApplicationIcon(packageName)
            }.getOrNull() ?: return@withContext null
            val bitmap = drawableToBitmap(drawable, sizePx)
            val imageBitmap = bitmap.asImageBitmap()
            iconCache.put(packageName, imageBitmap)
            imageBitmap
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
            val src = drawable.bitmap
            return if (src.width <= sizePx * 2 && src.height <= sizePx * 2) {
                src
            } else {
                Bitmap.createScaledBitmap(src, sizePx, sizePx, true)
            }
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
