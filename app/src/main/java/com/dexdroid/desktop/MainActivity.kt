package com.dexdroid.desktop

import android.hardware.display.DisplayManager
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Toast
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
import androidx.compose.material3.MaterialTheme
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
import com.dexdroid.desktop.capabilities.CapabilitiesViewModel
import com.dexdroid.desktop.capabilities.Gate2Repository
import com.dexdroid.desktop.launcher.AppLauncher
import com.dexdroid.desktop.launcher.LauncherViewModel
import com.dexdroid.desktop.presentation.ExternalDisplayManager
import com.dexdroid.desktop.presentation.VirtualPointer
import com.dexdroid.desktop.ui.capabilities.CapabilitiesScreen
import com.dexdroid.desktop.ui.launcher.LauncherScreen
import com.dexdroid.desktop.ui.theme.DexDroidTheme

class MainActivity : ComponentActivity() {

private val capabilitiesViewModel: CapabilitiesViewModel by viewModels()
    private val launcherViewModel: LauncherViewModel by viewModels()
    private val externalDisplayManager by lazy {
        ExternalDisplayManager(this) { app ->
            val displayManager = getSystemService(DISPLAY_SERVICE) as DisplayManager
            val external = capabilitiesViewModel.capabilities.value.externalDisplays.firstOrNull()
            val display = external?.let { displayManager.getDisplay(it.displayId) }
            if (display == null) {
                AppLauncher.launch(this, app)
            } else {
                when (val result = gate2Repository.launchAppOnDisplay(
                    app.packageName, app.className, display
                )) {
                    is Gate2Repository.LaunchResult.Success -> Log.i(TAG, result.message)
                    is Gate2Repository.LaunchResult.SecurityDenied -> {
                        Log.w(TAG, result.message)
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                        AppLauncher.launch(this, app)
                    }
                    is Gate2Repository.LaunchResult.Failure -> {
                        Log.e(TAG, result.message)
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                        AppLauncher.launch(this, app)
                    }
                }
            }
        }
    }
    private val gate2Repository by lazy { Gate2Repository(this) }

    private fun notifyGate2Launch(displayId: Int, withBounds: Boolean) {
        val displayManager = getSystemService(DISPLAY_SERVICE) as DisplayManager
        val display = displayManager.getDisplay(displayId) ?: return
        when (val result = gate2Repository.launchOnDisplay(display, withBounds)) {
            is Gate2Repository.LaunchResult.Success -> Log.i(TAG, result.message)
            is Gate2Repository.LaunchResult.SecurityDenied -> {
                Log.w(TAG, result.message)
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
            }
            is Gate2Repository.LaunchResult.Failure -> {
                Log.e(TAG, result.message)
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun isMouseEvent(event: MotionEvent): Boolean =
        (event.source and android.view.InputDevice.SOURCE_MOUSE) != 0

    private fun pointerFrom(event: MotionEvent) {
        val decor = window.decorView
        val w = decor.width
        val h = decor.height
        if (w == 0 || h == 0) return
        VirtualPointer.move(event.x / w, event.y / h)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (isMouseEvent(event)) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> VirtualPointer.press(event.x, event.y)
                MotionEvent.ACTION_MOVE -> pointerFrom(event)
                MotionEvent.ACTION_UP -> {
                    pointerFrom(event)
                    VirtualPointer.release()
                }
            }
            // Los eventos del mouse f\u00edsico se consumen aqu\u00ed para
            // alimentar el puntero virtual del display externo.
            return true
        }
        return super.dispatchTouchEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (isMouseEvent(event) && event.actionMasked == MotionEvent.ACTION_HOVER_MOVE) {
            pointerFrom(event)
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Config cambios de display sin reiniciar activity
        try {
            setContent {
                DexDroidTheme {
                    val capabilities by capabilitiesViewModel.capabilities.collectAsState()
                    val externalDisplay = capabilities.displays.firstOrNull { it.isExternal }

                    LaunchedEffect(externalDisplay?.displayId) {
                        try {
                            val displayManager = getSystemService(DISPLAY_SERVICE) as DisplayManager
                            if (externalDisplay != null) {
                                val display = displayManager.getDisplay(externalDisplay.displayId)
                                if (display != null) {
                                    externalDisplayManager.showOnExternalDisplay(display)
                                } else {
                                    externalDisplayManager.dismiss()
                                }
                            } else {
                                externalDisplayManager.dismiss()
                            }
                        } catch (e: Exception) {
                            Log.i("MainActivity", "No se pudo presentar en display externo: ${e.message}")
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
                    },
                    onLaunchOnExternalDisplay = {
                        val displayId = capabilities.externalDisplays.first().displayId
                        notifyGate2Launch(displayId, withBounds = false)
                    },
                    onLaunchWithBoundsOnExternalDisplay = {
                        val displayId = capabilities.externalDisplays.first().displayId
                        notifyGate2Launch(displayId, withBounds = true)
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
        } catch (e: Exception) {
            setContent {
                DexDroidTheme {
                    setContent {
                        Text(
                            text = "DEXDROID — Error de inicio",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
            Log.e("MainActivity", "Error fatal al iniciar la app: ${e.message}", e)
        }
    }

override fun onDestroy() {
        externalDisplayManager.dismiss()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}
