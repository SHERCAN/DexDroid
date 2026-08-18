package com.androiddex.desktop.capabilities

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Detecta dispositivos de entrada (mouse, teclado, touch) via InputManager. */
class InputCapabilitiesRepository(context: Context) {

    private val inputManager =
        context.getSystemService(Context.INPUT_SERVICE) as InputManager

    private val _capabilities = MutableStateFlow(scan())
    val capabilities: StateFlow<InputCapabilities> = _capabilities

    fun refresh() {
        _capabilities.value = scan()
    }

    private fun scan(): InputCapabilities {
        var mouse = 0
        var keyboard = 0
        var touch = 0
        for (deviceId in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(deviceId) ?: continue
            if (device.sources and InputDevice.SOURCE_MOUSE != 0) mouse++
            if (device.sources and InputDevice.SOURCE_KEYBOARD != 0) keyboard++
            if (device.sources and InputDevice.SOURCE_TOUCHSCREEN != 0) touch++
        }
        return InputCapabilities(
            mouseCount = mouse,
            keyboardCount = keyboard,
            touchCount = touch
        )
    }
}
