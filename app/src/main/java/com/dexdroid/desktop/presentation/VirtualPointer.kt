package com.dexdroid.desktop.presentation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Puente de puntero virtual entre MainActivity (que recibe los eventos del mouse
 * f\u00edsico sobre la pantalla del tel\u00e9fono) y el DesktopShellScreen que se
 * renderiza en el display externo.
 *
 * El sistema no permite a una app normal mover el cursor nativo a un display
 * virtual (requiere permisos de sistema / INJECT_EVENTS). En su lugar se captura
 * el movimiento del rat\u00f3n en el m\u00f3vil y se re-mapea en coordenadas
 * normalizadas (0..1) que el shell consuma en el monitor.
 */
object VirtualPointer {

    data class State(
        val xNorm: Float = 0.5f,
        val yNorm: Float = 0.5f,
        val down: Boolean = false
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    fun move(xNorm: Float, yNorm: Float) {
        _state.update { it.copy(xNorm = xNorm, yNorm = yNorm) }
    }

    fun press(xNorm: Float, yNorm: Float) {
        _state.update { it.copy(xNorm = xNorm, yNorm = yNorm, down = true) }
    }

    fun release() {
        _state.update { it.copy(down = false) }
    }

    fun reset() {
        _state.value = State()
    }
}