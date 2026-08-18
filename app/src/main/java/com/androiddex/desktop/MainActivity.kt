package com.androiddex.desktop

import android.hardware.display.DisplayManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.androiddex.desktop.capabilities.CapabilitiesViewModel
import com.androiddex.desktop.launcher.AppLauncher
import com.androiddex.desktop.launcher.LauncherViewModel
import com.androiddex.desktop.presentation.ExternalDisplayManager
import com.androiddex.desktop.ui.capabilities.CapabilitiesScreen
import com.androiddex.desktop.ui.launcher.LauncherScreen
import com.androiddex.desktop.ui.theme.AndroidDEXTheme

class MainActivity : ComponentActivity() {

    private val capabilitiesViewModel: CapabilitiesViewModel by viewModels()
    private val launcherViewModel: LauncherViewModel by viewModels()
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
                    val displayManager = getSystemService(DISPLAY_SERVICE) as DisplayManager
                    if (externalDisplay != null) {
                        val display = displayManager.getDisplay(externalDisplay.displayId)
                        if (display != null) {
                            externalDisplayManager.showOnExternalDisplay(display)
                        }
                    } else {
                        externalDisplayManager.dismiss()
                    }
                }

                var selectedTab by rememberSaveable { mutableIntStateOf(0) }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Memory, contentDescription = null) },
                                label = { Text("Capacidades") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                                label = { Text("Apps") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        when (selectedTab) {
                            0 -> CapabilitiesScreen(
                                capabilities = capabilities,
                                onTestExternalDisplay = {
                                    val displayManager =
                                        getSystemService(DISPLAY_SERVICE) as DisplayManager
                                    val display = displayManager.getDisplay(
                                        capabilities.externalDisplays.first().displayId
                                    )
                                    if (display != null) {
                                        externalDisplayManager.showOnExternalDisplay(display)
                                    }
                                }
                            )
                            else -> LauncherScreen(
                                viewModel = launcherViewModel,
                                onLaunch = { app -> AppLauncher.launch(this@MainActivity, app) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        externalDisplayManager.dismiss()
        super.onDestroy()
    }
}
