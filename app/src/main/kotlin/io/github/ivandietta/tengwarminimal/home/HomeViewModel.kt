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
 *
 * It stops as soon as Home leaves the screen, without the usual timeout: a phone that went to sleep
 * before that timeout ended would come back to the same clock, waiting for the next minute with a
 * timer that doesn't count the sleep.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val clock: DeviceClock,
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
            started = SharingStarted.WhileSubscribed(),
            initialValue = currentUiState(),
        )

    /**
     * What Home shows now. Home starts from it each time it is shown, since [uiState] stays as Home
     * left it until Home collects it again.
     */
    fun currentUiState(): HomeUiState = HomeUiState(clock.currentTime(), showSwipeUpHint.value)

    /** The user swiped up, so they know the gesture and its hint goes away for good. */
    fun onSwipeUp() {
        viewModelScope.launch { coreData.update { it.copy(hasSwipedUpForApps = true) } }
    }
}
