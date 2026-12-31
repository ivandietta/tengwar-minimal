package io.github.ivandietta.tengwarminimal.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ivandietta.tengwarminimal.core.platform.time.DeviceClock
import io.github.ivandietta.tengwarminimal.core.platform.time.clockTimes
import io.github.ivandietta.tengwarminimal.core.platform.time.currentTime
import io.github.ivandietta.tengwarminimal.data.CoreDataRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Home's state. The clock runs while Home is on screen, and each time it starts, it starts from the
 * current time: Home has no loading state, and coming back to Home doesn't show an old time.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    clock: DeviceClock,
    private val coreData: CoreDataRepository,
) : ViewModel() {
    /** False until the stored data is read, so that the clock never waits for the disk. */
    private val showSwipeUpHint: StateFlow<Boolean> = coreData.data
        .map { !it.hasSwipedUpForApps }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = false)

    val uiState: StateFlow<HomeUiState> = combine(
        clock.clockTimes(),
        showSwipeUpHint,
        ::HomeUiState,
    )
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HomeUiState(clock.currentTime()),
        )

    /** The user swiped up, so they know the gesture and its hint goes away for good. */
    fun onSwipeUp() {
        viewModelScope.launch { coreData.update { it.copy(hasSwipedUpForApps = true) } }
    }
}

/**
 * How long the clock keeps running once Home is off screen, so that a configuration change, such
 * as a rotation, doesn't restart it.
 */
private const val STOP_TIMEOUT_MILLIS = 5_000L
