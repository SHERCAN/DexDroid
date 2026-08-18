package com.androiddex.desktop.launcher

import android.content.Context
import android.content.Intent
import android.util.Log

/** Enumeraci\u00f3n y lanzamiento de aplicaciones instaladas. */
class LauncherRepository(context: Context) {

    private val packageManager = context.packageManager

    fun getLaunchableApps(): List<LaunchableApp> {
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(mainIntent, 0)
            .mapNotNull { ri ->
                val info = ri.activityInfo ?: return@mapNotNull null
                LaunchableApp(
                    packageName = info.packageName,
                    className = info.name,
                    label = ri.loadLabel(packageManager).toString(),
                    icon = ri.loadIcon(packageManager),
                    category = info.applicationInfo?.category ?: 0
                )
            }
            .sortedBy { it.label.lowercase() }
    }
}

/** Abre una aplicaci\u00f3n mediante Intent launcher. */
object AppLauncher {
    private const val TAG = "AppLauncher"

    fun launch(context: Context, app: LaunchableApp): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(app.packageName, app.className)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "No se pudo abrir ${app.packageName}", e)
            false
        }
    }
}
