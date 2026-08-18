package com.androiddex.desktop.launcher

import android.graphics.drawable.Drawable
import android.content.pm.ApplicationInfo

/** Aplicaci\u00f3n instalada y lanzable, con sus metadatos. */
data class LaunchableApp(
    val packageName: String,
    val className: String,
    val label: String,
    val icon: Drawable?,
    val category: Int = ApplicationInfo.CATEGORY_UNDEFINED
) {
    val componentName: String get() = "$packageName/$className"
    val categoryLabel: String get() = when (category) {
        ApplicationInfo.CATEGORY_GAME -> "Juego"
        ApplicationInfo.CATEGORY_AUDIO -> "Audio"
        ApplicationInfo.CATEGORY_VIDEO -> "Video"
        ApplicationInfo.CATEGORY_IMAGE -> "Imagen"
        ApplicationInfo.CATEGORY_SOCIAL -> "Social"
        ApplicationInfo.CATEGORY_NEWS -> "Noticias"
        ApplicationInfo.CATEGORY_MAPS -> "Mapas"
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productividad"
        ApplicationInfo.CATEGORY_ACCESSIBILITY -> "Accesibilidad"
        else -> "Otro"
    }
}
