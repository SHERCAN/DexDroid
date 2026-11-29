package com.dexdroid.desktop.desktop

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Estado de UI del tab Desktop (FASE D1). */
data class DesktopUiState(
    val termuxInstalled: Boolean = true,
    val desktopRunning: Boolean = false,
    val banner: String? = null,
    val probeDetail: String? = null,
    val busy: Boolean = false,
    val message: String? = null
)

class DesktopViewModel(application: Application) : AndroidViewModel(application) {

    private val manager = DesktopManager(application)

    private val _state = MutableStateFlow(
        DesktopUiState(termuxInstalled = manager.isTermuxInstalled())
    )
    val state: StateFlow<DesktopUiState> = _state.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            val result = manager.probe()
            _state.update {
                it.copy(
                    desktopRunning = result.running,
                    banner = result.banner,
                    probeDetail = result.detail
                )
            }
        }
    }

    fun startDesktop() = send { manager.startDesktop() }

    fun stopDesktop() = send { manager.stopDesktop() }

    private fun send(command: () -> String?) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null) }
            val error = withContext(Dispatchers.IO) { command() }
            _state.update { it.copy(busy = false, message = error) }
            // Xvfb/x11vnc tardan varios segundos en subir: sondear dos veces
            // para reflejar el nuevo estado sin esperar al ciclo periódico.
            delay(1500)
            refresh()
            delay(4000)
            refresh()
        }
    }
}
