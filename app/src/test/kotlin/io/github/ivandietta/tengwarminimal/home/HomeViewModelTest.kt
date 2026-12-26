package io.github.ivandietta.tengwarminimal.home

import io.github.ivandietta.tengwarminimal.core.platform.time.FakeDeviceClock
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @Before
    fun setUp() {
        // runTest and the view model's scope share this dispatcher's virtual time.
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_created_showsTheCurrentTime() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-01T09:41:30Z"))

        val viewModel = HomeViewModel(clock)

        assertEquals(
            LocalTime.of(9, 41, 30),
            viewModel.uiState.value.clockTime.dateTime.toLocalTime(),
        )
    }

    @Test
    fun uiState_minuteEnds_showsTheNextMinute() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-01T09:41:30Z"))
        val viewModel = HomeViewModel(clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceTimeBy(30_000)
        runCurrent()

        assertEquals(LocalTime.of(9, 42), viewModel.uiState.value.clockTime.dateTime.toLocalTime())
    }
}
