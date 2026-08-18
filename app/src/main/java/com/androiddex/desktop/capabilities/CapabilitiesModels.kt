package com.androiddex.desktop.capabilities

/** Modelo de datos para un display detectado. */
data class DisplayInfo(
    val displayId: Int,
    val isDefault: Boolean,
    val isExternal: Boolean,
    val isValid: Boolean,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val refreshRate: Float,
    val rotation: String,
    val flags: List<String>,
    val state: String
)

/** Capacidades de entrada detectadas via InputManager. */
data class InputCapabilities(
    val mouseCount: Int = 0,
    val keyboardCount: Int = 0,
    val touchCount: Int = 0
) {
    val hasMouse: Boolean get() = mouseCount > 0
    val hasKeyboard: Boolean get() = keyboardCount > 0
    val hasTouch: Boolean get() = touchCount > 0
}

/** Conjunto de capacidades del dispositivo. */
data class DeviceCapabilities(
    val displays: List<DisplayInfo> = emptyList(),
    val input: InputCapabilities = InputCapabilities(),
    val manufacturer: String = "",
    val productName: String = "",
    val androidVersion: String = "",
    val apiLevel: Int = 0
) {
    val externalDisplays: List<DisplayInfo> get() = displays.filter { it.isExternal }
    val hasExternalDisplay: Boolean get() = externalDisplays.isNotEmpty()
}

