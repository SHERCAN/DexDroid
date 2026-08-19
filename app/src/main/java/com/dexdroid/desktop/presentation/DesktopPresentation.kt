package com.dexdroid.desktop.presentation

import android.app.Activity
import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.savedstate.SavedStateRegistryOwner
import com.dexdroid.desktop.launcher.LaunchableApp
import com.dexdroid.desktop.ui.desktop.DesktopShellScreen
import com.dexdroid.desktop.ui.theme.DexDroidTheme

/**
 * GATE 1: ventana que se presenta en un display externo via [Presentation].
 * El teléfono (MainActivity) sigue funcionando de forma independiente.
 *
 * Un Presentation no es un ComponentActivity, por lo que su ComposeView no
 * tiene LifecycleOwner/ViewModelStoreOwner de forma nativa. Se propagan los
 * de la Activity anfitriona al ViewTree para que Compose pueda recomponerse
 * (ViewTreeLifecycleOwner not found crash).
 */
class DesktopPresentation(
    context: Context,
    display: Display,
    private val host: Activity?,
    private val onLaunchApp: (LaunchableApp) -> Unit
) : Presentation(context, display) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            ComposeView(context).apply {
                host?.let { h ->
                    val lo = h as? LifecycleOwner
                    val vso = h as? ViewModelStoreOwner
                    val sso = h as? SavedStateRegistryOwner
                    if (lo != null && vso != null && sso != null) {
                        ViewTreeOwners.attach(this, lo, vso, sso)
                    }
                }
                setContent {
                    DexDroidTheme(darkTheme = true) {
                        DesktopShellScreen(
                            displayName = display.name,
                            onLaunchApp = onLaunchApp
                        )
                    }
                }
            }
        )
        window?.setDimAmount(0f)
    }
}
