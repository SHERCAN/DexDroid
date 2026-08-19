package com.dexdroid.desktop.presentation

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.Display
import android.view.WindowManager
import com.dexdroid.desktop.launcher.LaunchableApp

/**
 * Gestiona el ciclo de vida del [DesktopPresentation] sobre el display externo.
 * Deduplica por displayId y se recupera de excepciones de WindowManager
 * (por ejemplo, displays que no admiten presentaciones de apps normales).
 */
class ExternalDisplayManager(
    context: Context,
    private val onLaunchApp: (LaunchableApp) -> Unit
) {

    private val hostActivity = context as? Activity
    private val appContext = context.applicationContext
    private var presentation: DesktopPresentation? = null

    val isShowing: Boolean get() = presentation?.isShowing == true

    fun showOnExternalDisplay(display: Display): Boolean {
        if (presentation?.display?.displayId == display.displayId && isShowing) {
            return true
        }
        dismiss()
        return try {
            if (display == null) { Log.e(TAG, "display es null"); return false }
            if (display.displayId == Display.DEFAULT_DISPLAY) { Log.e(TAG, "es display principal"); return false }
            val newPresentation = DesktopPresentation(appContext, display, hostActivity, onLaunchApp)
            newPresentation.show()
            presentation = newPresentation
            Log.i(TAG, "Presentation mostrado en display ${display.displayId} (${display.name})")
            true
        } catch (e: WindowManager.InvalidDisplayException) {
            Log.e(TAG, "Display invalido para Presentation: ${display.displayId}", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error mostrando Presentation", e)
            false
        }
    }

    fun dismiss() {
        try {
            presentation?.dismiss()
        } catch (e: Exception) {
            Log.w(TAG, "Error al dismiss del Presentation", e)
        }
        presentation = null
    }

    private companion object {
        const val TAG = "ExternalDisplay"
    }
}