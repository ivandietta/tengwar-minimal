package io.github.ivandietta.tengwarminimal.allapps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ivandietta.tengwarminimal.core.platform.apps.AppId
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApps
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The state of All apps, which starts from the apps already read, so the list opens full. */
@HiltViewModel
class AllAppsViewModel @Inject constructor(private val installedApps: InstalledApps) :
    ViewModel() {
    val uiState: StateFlow<AllAppsUiState> = installedApps.apps
        .map(::toUiState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = toUiState(installedApps.apps.value),
        )

    fun open(id: AppId) {
        installedApps.open(id)
    }

    private fun toUiState(apps: List<InstalledApp>?) = AllAppsUiState(apps.orEmpty())
}
