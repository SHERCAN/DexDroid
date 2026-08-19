package com.dexdroid.desktop.capabilities

import android.app.ActivityManager
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.Display
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Experimento GATE 2: diagnosticar (con APIs públicas) si es posible lanzar
 * aplicaciones de terceros en el display externo y si se puede dimensionar.
 *
 * - Detecta los features clave (sin permisos).
 * - Comprueba isActivityStartAllowedOnDisplay sobre el monitor externo.
 * - Permite lanzar una app de prueba en el monitor con setLaunchDisplayId
 *   (+ setLaunchBounds opcional).
 *
 * Ref: GATE2_Investigacion.md
 */
class Gate2Repository(context: Context) {

    private val context = context.applicationContext
    private val packageManager = context.packageManager
    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

    private val _report = MutableStateFlow(Gate2Report())
    val report: StateFlow<Gate2Report> = _report

    /** Intent de una app de prueba (Chrome si está instalada, si no la primera launcher). */
    private val probeIntent: Intent by lazy {
        val chrome = packageManager.resolveActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setPackage(CHROME_PACKAGE),
            0
        )
        if (chrome != null) {
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setPackage(CHROME_PACKAGE)
        } else {
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val first = packageManager.queryIntentActivities(launcher, 0).firstOrNull()
            first?.let {
                launcher.setClassName(it.activityInfo.packageName, it.activityInfo.name)
            }
            launcher
        }
    }

    val probeTargetLabel: String
        get() = runCatching {
            packageManager.resolveActivity(probeIntent, 0)
                ?.loadLabel(packageManager)?.toString() ?: ""
        }.getOrDefault("")
    val probeTargetPackage: String
        get() = probeIntent.component?.packageName ?: ""

    /** Reconstruye el diagnóstico aplicando las comprobaciones sobre el display externo. */
    fun probe(externalDisplay: DisplayInfo?): Gate2Report {
        val displayId = externalDisplay?.displayId ?: -1
        val report = Gate2Report(
            activitiesOnSecondaryDisplays = packageManager.hasSystemFeature(
                PackageManager.FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS
            ),
            freeformWindowManagement = packageManager.hasSystemFeature(
                PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT
            ),
            pictureInPicture = packageManager.hasSystemFeature(
                PackageManager.FEATURE_PICTURE_IN_PICTURE
            ),
            targetLabel = probeTargetLabel,
            targetPackage = probeTargetPackage,
            checkedDisplayId = displayId,
            checkedDisplayIsPublic = externalDisplay?.flags?.contains("PRIVATE") == false,
            startAllowedOnDisplay = isStartAllowed(displayId)
        )
        _report.value = report
        return report
    }

    /** Comprueba si el contexto actual puede lanzar una activity en displayId. */
    private fun isStartAllowed(displayId: Int): Boolean {
        if (displayId < 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return try {
            activityManager.isActivityStartAllowedOnDisplay(context, displayId, probeIntent)
        } catch (e: Exception) {
            Log.w(TAG, "isActivityStartAllowedOnDisplay falló", e)
            false
        }
    }

    /** Lanza una app arbitraria en el display externo (setLaunchDisplayId). */
    fun launchAppOnDisplay(
        packageName: String,
        className: String,
        display: Display,
        withBounds: Boolean = false,
        bounds: Rect? = null
    ): LaunchResult {
        return try {
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(packageName, className)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            val options = ActivityOptions.makeBasic()
            options.setLaunchDisplayId(display.displayId)
            if (withBounds && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                options.setLaunchBounds(bounds ?: Rect(80, 60, 1080, 720))
            }
            context.startActivity(intent, options.toBundle())
            LaunchResult.Success(className.substringAfterLast('.') , display.displayId)
        } catch (e: SecurityException) {
            LaunchResult.SecurityDenied(e.message ?: "")
        } catch (e: Exception) {
            LaunchResult.Failure(e.message ?: e.javaClass.simpleName)
        }
    }

    /** Lanza la app de prueba en el display externo (setLaunchDisplayId). */
    fun launchOnDisplay(
        display: Display,
        withBounds: Boolean = false,
        bounds: Rect? = null
    ): LaunchResult {
        return try {
            val options = ActivityOptions.makeBasic()
            options.setLaunchDisplayId(display.displayId)
            if (withBounds && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                options.setLaunchBounds(bounds ?: Rect(80, 60, 1080, 720))
            }
            probeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(probeIntent, options.toBundle())
            LaunchResult.Success(probeTargetLabel, display.displayId)
        } catch (e: SecurityException) {
            LaunchResult.SecurityDenied(e.message ?: "")
        } catch (e: Exception) {
            LaunchResult.Failure(e.message ?: e.javaClass.simpleName)
        }
    }

    sealed interface LaunchResult {
        data class Success(val label: String, val displayId: Int) : LaunchResult {
            val message: String
                get() = "OK: $label se abrió en display $displayId"
        }

        data class SecurityDenied(val detail: String) : LaunchResult {
            val message: String
                get() = "DENEGADO por el sistema: $detail"
        }

        data class Failure(val detail: String) : LaunchResult {
            val message: String
                get() = "ERROR: $detail"
        }
    }

    private companion object {
        const val TAG = "Gate2Repository"
        const val CHROME_PACKAGE = "com.android.chrome"
    }
}