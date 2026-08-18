package com.androiddex.desktop.presentation

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import androidx.compose.ui.platform.ComposeView
import com.androiddex.desktop.ui.desktop.DesktopPreviewScreen
import com.androiddex.desktop.ui.theme.AndroidDEXTheme

/**
 * GATE 1: ventana que se presenta en un display externo via [Presentation].
 * El teléfono (MainActivity) sigue funcionando de forma independiente.
 */
class DesktopPresentation(
    context: Context,
    display: Display
) : Presentation(context, display) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            ComposeView(context).apply {
                setContent {
                    AndroidDEXTheme(darkTheme = true) {
                        DesktopPreviewScreen(displayName = display.name)
                    }
                }
            }
        )
        window?.setDimAmount(0f)
    }
}

