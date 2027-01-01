package io.github.ivandietta.tengwarminimal.home

import io.github.ivandietta.tengwarminimal.core.platform.time.FakeDeviceClock
import io.github.ivandietta.tengwarminimal.data.CoreData
import io.github.ivandietta.tengwarminimal.data.CoreDataRepository
import io.github.ivandietta.tengwarminimal.data.FakeDataStore
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

        val viewModel = HomeViewModel(clock, CoreDataRepository(FakeDataStore(CoreData())))

        assertEquals(
            LocalTime.of(9, 41, 30),
            viewModel.uiState.value.clockTime.dateTime.toLocalTime(),
        )
    }

    @Test
    fun uiState_minuteEnds_showsTheNextMinute() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-01T09:41:30Z"))
        val viewModel = HomeViewModel(clock, CoreDataRepository(FakeDataStore(CoreData())))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceTimeBy(30_000)
        runCurrent()

        assertEquals(LocalTime.of(9, 42), viewModel.uiState.value.clockTime.dateTime.toLocalTime())
    }

    @Test
    fun uiState_backOnScreenAfterAnHour_showsTheCurrentTimeAtOnce() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-01T09:41:30Z"))
        val viewModel = HomeViewModel(clock, CoreDataRepository(FakeDataStore(CoreData())))
        val onScreen = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        onScreen.cancel()
        runCurrent()
        // The screen went off, and the device slept at once, so no timer moved in that hour.
        clock.sleep(Duration.ofHours(1))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        assertEquals(
            LocalTime.of(10, 41, 30),
            viewModel.uiState.value.clockTime.dateTime.toLocalTime(),
        )
    }

    @Test
    fun uiState_neverSwipedUp_showsTheHint() = runTest {
        val viewModel = homeViewModel(CoreData(hasSwipedUpForApps = false))

        assertTrue(viewModel.uiState.first { it.showSwipeUpHint }.showSwipeUpHint)
    }

    @Test
    fun uiState_swipedUpBefore_hasNoHint() = runTest {
        val viewModel = homeViewModel(CoreData(hasSwipedUpForApps = true))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { assertFalse(it.showSwipeUpHint) }
        }

        runCurrent()
    }

    @Test
    fun onSwipeUp_firstTime_takesTheHintAwayForGood() = runTest {
        val coreData = CoreDataRepository(FakeDataStore(CoreData()))
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-01T09:41:30Z"))
        val viewModel = HomeViewModel(clock, coreData)
        viewModel.uiState.first { it.showSwipeUpHint }

        viewModel.onSwipeUp()

        viewModel.uiState.first { !it.showSwipeUpHint }
        assertTrue(coreData.data.first().hasSwipedUpForApps)
    }

    @Test
    fun currentUiState_changesWhileOffScreen_hasThem() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-01T09:41:30Z"))
        val viewModel = HomeViewModel(clock, CoreDataRepository(FakeDataStore(CoreData())))
        assertTrue(viewModel.uiState.first { it.showSwipeUpHint }.showSwipeUpHint)
        runCurrent()

        // Nobody collects the state now.
        clock.sleep(Duration.ofHours(1))
        viewModel.onSwipeUp()
        runCurrent()

        val uiState = viewModel.currentUiState()
        assertEquals(LocalTime.of(10, 41, 30), uiState.clockTime.dateTime.toLocalTime())
        assertFalse(uiState.showSwipeUpHint)
    }

    private fun TestScope.homeViewModel(coreData: CoreData) = HomeViewModel(
        FakeDeviceClock(testScheduler, Instant.parse("2026-12-01T09:41:30Z")),
        CoreDataRepository(FakeDataStore(coreData)),
    )
}
