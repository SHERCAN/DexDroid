package com.androiddex.desktop.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Lista las apps instaladas y filtra por b\u00fasqueda. */
class LauncherViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = LauncherRepository(app)
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _apps = MutableStateFlow(repository.getLaunchableApps())
    val apps: StateFlow<List<LaunchableApp>> = _apps

    val filteredApps: StateFlow<List<LaunchableApp>> =
        combine(_apps, _query) { apps, q ->
            if (q.isBlank()) {
                apps
            } else {
                apps.filter {
                    it.label.contains(q, ignoreCase = true) ||
                        it.packageName.contains(q, ignoreCase = true)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = _apps.value
        )

    fun setQuery(q: String) {
        _query.value = q
    }

    fun refresh() {
        _apps.value = repository.getLaunchableApps()
    }
}
