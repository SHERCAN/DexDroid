package com.dexdroid.desktop.capabilities

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Expone las capacidades del dispositivo combinadas en un solo StateFlow. */
class CapabilitiesViewModel(app: Application) : AndroidViewModel(app) {

private val inputRepo = InputCapabilitiesRepository(app)
    private val displayRepo = DisplayCapabilitiesRepository(app) { inputRepo.refresh() }
    private val gate2Repo = Gate2Repository(app)

    private val initial = DeviceCapabilities(
        displays = emptyList(),
        input = InputCapabilities(),
        manufacturer = Build.MANUFACTURER,
        productName = Build.MODEL,
        androidVersion = Build.VERSION.RELEASE,
        apiLevel = Build.VERSION.SDK_INT
    )

    val capabilities: StateFlow<DeviceCapabilities> =
        combine(displayRepo.displays, inputRepo.capabilities) { displays, input ->
            DeviceCapabilities(
                displays = displays,
                input = input,
                gate2 = gate2Repo.probe(displays.firstOrNull { it.isExternal }),
                manufacturer = Build.MANUFACTURER,
                productName = Build.MODEL,
                androidVersion = Build.VERSION.RELEASE,
                apiLevel = Build.VERSION.SDK_INT
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = initial
        )

    fun refresh() {
        displayRepo.refresh()
        inputRepo.refresh()
    }
}
