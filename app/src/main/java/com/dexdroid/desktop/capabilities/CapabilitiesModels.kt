package com.dexdroid.desktop.capabilities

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

/**
 * Diagnóstico de la "Puerta 2" (GATE 2): ¿puede una APK normal lanzar actividades
 * de terceros en el display externo?
 *
 * Ref: GATE2_Investigacion.md — setLaunchDisplayId, isActivityStartAllowedOnDisplay,
 * FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS, FEATURE_FREEFORM_WINDOW_MANAGEMENT.
 */
data class Gate2Report(
    val activitiesOnSecondaryDisplays: Boolean = false,
    val freeformWindowManagement: Boolean = false,
    val pictureInPicture: Boolean = false,
    val targetLabel: String = "",
    val targetPackage: String = "",
    val checkedDisplayId: Int = -1,
    val checkedDisplayIsPublic: Boolean = false,
    val startAllowedOnDisplay: Boolean = false
) {
    val launcherFeatureOk: Boolean get() = activitiesOnSecondaryDisplays
    val hasExternalProbe: Boolean get() = checkedDisplayId >= 0
    val canLaunchThirdParty: Boolean get() =
        activitiesOnSecondaryDisplays && checkedDisplayIsPublic && startAllowedOnDisplay
    val canConfigureWindowSize: Boolean get() = freeformWindowManagement || pictureInPicture

    val verdict: String get() = when {
        !hasExternalProbe -> "Conecta un monitor externo para ejecutar la prueba GATE 2."
        !launcherFeatureOk ->
            "Sin FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS: setLaunchDisplayId se ignorar\u00e1."
        !checkedDisplayIsPublic -> "El monitor es privado: no podr\u00e1n lanzarse apps de terceros en \u00e9l."
        !startAllowedOnDisplay -> "El sistema deniega iniciar actividades en este monitor."
        canConfigureWindowSize ->
            "VALIDO: se pueden lanzar apps de terceros y definir tama\u00f1o/posici\u00f3n de ventana."
        else ->
            "PARCIAL: las apps abren en el monitor, pero mover/redimensionar requiere freeform/PiP del sistema."
    }
}

/** Conjunto de capacidades del dispositivo. */
data class DeviceCapabilities(
    val displays: List<DisplayInfo> = emptyList(),
    val input: InputCapabilities = InputCapabilities(),
    val gate2: Gate2Report = Gate2Report(),
    val manufacturer: String = "",
    val productName: String = "",
    val androidVersion: String = "",
    val apiLevel: Int = 0
) {
    val externalDisplays: List<DisplayInfo> get() = displays.filter { it.isExternal }
    val hasExternalDisplay: Boolean get() = externalDisplays.isNotEmpty()
}

