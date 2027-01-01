package io.github.ivandietta.tengwarminimal.allapps

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ivandietta.tengwarminimal.DefaultDispatcher
import io.github.ivandietta.tengwarminimal.core.platform.apps.AppId
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApps
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The state of All apps, which starts from the apps already read, so the list opens full. */
@HiltViewModel
class AllAppsViewModel @Inject constructor(
    private val installedApps: InstalledApps,
    private val savedStateHandle: SavedStateHandle,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {
    /** What the user types to search. It is saved, in case Android closes the process. */
    val query = TextFieldState(savedStateHandle[QUERY_KEY] ?: "")

    private val savedQueries: Flow<String> = snapshotFlow { query.text.toString() }
        .onEach { savedStateHandle[QUERY_KEY] = it }

    val uiState: StateFlow<AllAppsUiState> = combine(installedApps.apps, savedQueries, ::search)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            // A search that comes back with the screen isn't for the main thread: it starts empty.
            initialValue = AllAppsUiState(
                if (query.text.isEmpty()) installedApps.apps.value.orEmpty() else emptyList(),
            ),
        )

    fun open(id: AppId) {
        installedApps.open(id)
    }

    /**
     * Opens the best match of the search, as the keyboard's Go key asks. It searches for the text
     * as it is now, since [uiState] can still be one letter behind.
     */
    fun openBestMatch() {
        viewModelScope.launch {
            val now = search(installedApps.apps.value, query.text.toString())
            if (now.isSearch) now.apps.firstOrNull()?.let { open(it.id) }
        }
    }

    private suspend fun search(apps: List<InstalledApp>?, query: String): AllAppsUiState =
        withContext(defaultDispatcher) {
            val found = apps?.search(query)
            if (found == null) AllAppsUiState(apps.orEmpty()) else AllAppsUiState(found, query)
        }

    private companion object {
        const val QUERY_KEY = "query"
    }
}
