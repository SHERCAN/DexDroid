package com.androiddex.desktop.capabilities

import android.content.Context
import android.hardware.display.DisplayManager
import android.util.DisplayMetrics
import android.view.Display
import android.view.Surface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Detecta y observa los displays conectados usando [DisplayManager].
 * Notifica via [displays] (StateFlow) y permite callback al cambiar displays.
 */
class DisplayCapabilitiesRepository(
    context: Context,
    private val onDisplaysChanged: (() -> Unit)? = null
) : DisplayManager.DisplayListener {

    private val displayManager =
        context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private val _displays = MutableStateFlow<List<DisplayInfo>>(emptyList())
    val displays: StateFlow<List<DisplayInfo>> = _displays

    init {
        displayManager.registerDisplayListener(this, null)
        refresh()
    }

    override fun onDisplayAdded(displayId: Int) = refresh()
    override fun onDisplayRemoved(displayId: Int) = refresh()
    override fun onDisplayChanged(displayId: Int) = refresh()

    fun refresh() {
        _displays.value = displayManager.displays.map { it.toDisplayInfo() }
        onDisplaysChanged?.invoke()
    }

    fun unregister() {
        displayManager.unregisterDisplayListener(this)
    }

    @Suppress("DEPRECATION")
    private fun Display.toDisplayInfo(): DisplayInfo {
        val metrics = DisplayMetrics()
        getRealMetrics(metrics)
        val flagNames = buildList {
            if (displayId == Display.DEFAULT_DISPLAY) add("DEFAULT")
            if (flags and Display.FLAG_PRESENTATION != 0) add("PRESENTATION")
            if (flags and Display.FLAG_PRIVATE != 0) add("PRIVATE")
            if (flags and Display.FLAG_SECURE != 0) add("SECURE")
            if (flags and Display.FLAG_SUPPORTS_PROTECTED_BUFFERS != 0) add("PROTECTED")
        }
        val isExternal =
            displayId != Display.DEFAULT_DISPLAY && (flags and Display.FLAG_PRESENTATION) != 0
        return DisplayInfo(
            displayId = displayId,
            isDefault = displayId == Display.DEFAULT_DISPLAY,
            isExternal = isExternal,
            isValid = isValid,
            widthPx = metrics.widthPixels,
            heightPx = metrics.heightPixels,
            densityDpi = metrics.densityDpi,
            refreshRate = refreshRate,
            rotation = when (rotation) {
                Surface.ROTATION_0 -> "0 deg"
                Surface.ROTATION_90 -> "90 deg"
                Surface.ROTATION_180 -> "180 deg"
                Surface.ROTATION_270 -> "270 deg"
                else -> "${rotation} deg"
            },
            flags = flagNames,
            state = when (state) {
                Display.STATE_ON -> "ON"
                Display.STATE_OFF -> "OFF"
                Display.STATE_DOZE -> "DOZE"
                Display.STATE_DOZE_SUSPEND -> "DOZE_SUSPEND"
                else -> "state=$state"
            }
        )
    }
}


