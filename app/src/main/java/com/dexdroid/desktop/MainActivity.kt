package com.dexdroid.desktop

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
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.dexdroid.desktop.capabilities.CapabilitiesViewModel
import com.dexdroid.desktop.desktop.DesktopViewModel
import com.dexdroid.desktop.launcher.AppLauncher
import com.dexdroid.desktop.launcher.LauncherViewModel
import com.dexdroid.desktop.ui.capabilities.CapabilitiesScreen
import com.dexdroid.desktop.ui.desktop.DesktopScreen
import com.dexdroid.desktop.ui.launcher.LauncherScreen
import com.dexdroid.desktop.ui.theme.DexDroidTheme

class MainActivity : ComponentActivity() {

    private val capabilitiesViewModel: CapabilitiesViewModel by viewModels()
    private val launcherViewModel: LauncherViewModel by viewModels()
    private val desktopViewModel: DesktopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DexDroidTheme {
                val capabilities by capabilitiesViewModel.capabilities.collectAsState()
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
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Default.DesktopWindows, contentDescription = null) },
                                label = { Text("Desktop") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        when (selectedTab) {
                            0 -> CapabilitiesScreen(capabilities = capabilities)
                            1 -> LauncherScreen(
                                viewModel = launcherViewModel,
                                onLaunch = { app -> AppLauncher.launch(this@MainActivity, app) }
                            )
                            else -> DesktopScreen(viewModel = desktopViewModel)
                        }
                    }
                }
            }
        }
    }
}
