package com.androiddex.desktop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.androiddex.desktop.capabilities.CapabilitiesViewModel
import com.androiddex.desktop.ui.capabilities.CapabilitiesScreen
import com.androiddex.desktop.ui.theme.AndroidDEXTheme

class MainActivity : ComponentActivity() {

    private val capabilitiesViewModel: CapabilitiesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidDEXTheme {
                val capabilities by capabilitiesViewModel.capabilities.collectAsState()
                CapabilitiesScreen(capabilities = capabilities)
            }
        }
    }
}
