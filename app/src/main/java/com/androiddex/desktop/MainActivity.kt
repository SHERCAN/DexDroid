package com.androiddex.desktop

import android.hardware.display.DisplayManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.androiddex.desktop.capabilities.CapabilitiesViewModel
import com.androiddex.desktop.presentation.ExternalDisplayManager
import com.androiddex.desktop.ui.capabilities.CapabilitiesScreen
import com.androiddex.desktop.ui.theme.AndroidDEXTheme

class MainActivity : ComponentActivity() {

    private val capabilitiesViewModel: CapabilitiesViewModel by viewModels()
    private val externalDisplayManager by lazy { ExternalDisplayManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidDEXTheme {
                val capabilities by capabilitiesViewModel.capabilities.collectAsState()
                val externalDisplay = capabilities.displays.firstOrNull { it.isExternal }

                // GATE 1: presentar autom\u00e1ticamente el Desktop Shell al conectar el monitor
                LaunchedEffect(externalDisplay?.displayId) {
                    val displayManager =
                        getSystemService(DISPLAY_SERVICE) as DisplayManager
                    if (externalDisplay != null) {
                        val display = displayManager.getDisplay(externalDisplay.displayId)
                        if (display != null) {
                            externalDisplayManager.showOnExternalDisplay(display)
                        }
                    } else {
                        externalDisplayManager.dismiss()
                    }
                }

                CapabilitiesScreen(
                    capabilities = capabilities,
                    onTestExternalDisplay = {
                        val displayManager =
                            getSystemService(DISPLAY_SERVICE) as DisplayManager
                        val display = displayManager
                            .getDisplay(capabilities.externalDisplays.first().displayId)
                        if (display != null) {
                            externalDisplayManager.showOnExternalDisplay(display)
                        }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        externalDisplayManager.dismiss()
        super.onDestroy()
    }
}
