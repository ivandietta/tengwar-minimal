package io.github.ivandietta.tengwarminimal.allapps

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.ivandietta.tengwarminimal.core.platform.apps.FakeInstalledApps
import io.github.ivandietta.tengwarminimal.core.platform.apps.installedApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// The search runs on Android's ICU, which needs Robolectric.
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class AllAppsViewModelTest {
    private val calculator = installedApp("Calculator")
    private val camera = installedApp("Camera")

    @Before
    fun setUp() {
        // Runs nothing until the test asks for it, so a test sees what the view model starts with.
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_created_hasTheAppsAlreadyRead() = runTest {
        val viewModel = viewModel(FakeInstalledApps(listOf(calculator)))

        assertEquals(AllAppsUiState(listOf(calculator)), viewModel.uiState.value)
    }

    @Test
    fun uiState_appsNotReadYet_isEmpty() = runTest {
        val viewModel = viewModel(FakeInstalledApps(apps = null))

        assertEquals(AllAppsUiState(emptyList()), viewModel.uiState.value)
    }

    @Test
    fun uiState_appInstalled_followsTheChange() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator))
        val viewModel = viewModel(installedApps)

        installedApps.setApps(listOf(calculator, camera))
        runCurrent()

        assertEquals(AllAppsUiState(listOf(calculator, camera)), viewModel.uiState.value)
    }

    @Test
    fun uiState_userTypes_hasTheAppsFound() = runTest {
        val viewModel = viewModel(FakeInstalledApps(listOf(calculator, camera)))

        viewModel.type("cam")
        runCurrent()

        assertEquals(AllAppsUiState(listOf(camera), query = "cam"), viewModel.uiState.value)
    }

    @Test
    fun uiState_textCleared_hasEveryAppAgain() = runTest {
        val viewModel = viewModel(FakeInstalledApps(listOf(calculator, camera)))
        viewModel.type("cam")
        runCurrent()

        viewModel.type("")
        runCurrent()

        assertEquals(AllAppsUiState(listOf(calculator, camera)), viewModel.uiState.value)
    }

    @Test
    fun uiState_appInstalledDuringASearch_followsTheChange() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator))
        val viewModel = viewModel(installedApps)
        viewModel.type("cam")
        runCurrent()
        assertEquals(AllAppsUiState(emptyList(), query = "cam"), viewModel.uiState.value)

        installedApps.setApps(listOf(calculator, camera))
        runCurrent()

        assertEquals(AllAppsUiState(listOf(camera), query = "cam"), viewModel.uiState.value)
    }

    @Test
    fun uiState_searchRestoredBeforeTheAppsAreRead_isNotASearchWithNoResults() = runTest {
        val installedApps = FakeInstalledApps(apps = null)
        val viewModel = viewModel(installedApps, savedSearch("cam"))
        runCurrent()
        assertEquals(AllAppsUiState(), viewModel.uiState.value)

        installedApps.setApps(listOf(calculator, camera))
        runCurrent()

        assertEquals(AllAppsUiState(listOf(camera), query = "cam"), viewModel.uiState.value)
    }

    @Test
    fun uiState_searchRestoredWithTheAppsRead_isEmptyUntilItSearches() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator, camera))
        val viewModel = viewModel(installedApps, savedSearch("cam"))
        assertEquals("cam", viewModel.query.text.toString())
        assertEquals(AllAppsUiState(), viewModel.uiState.value)

        runCurrent()

        assertEquals(AllAppsUiState(listOf(camera), query = "cam"), viewModel.uiState.value)
    }

    @Test
    fun open_anApp_opensIt() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator, camera))
        val viewModel = viewModel(installedApps)

        viewModel.open(camera.id)

        assertEquals(listOf(camera.id), installedApps.opened)
    }

    @Test
    fun openBestMatch_resultsOneLetterBehind_opensTheMatchOfTheWholeText() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator, camera))
        val viewModel = viewModel(installedApps)
        viewModel.type("ca")
        runCurrent()
        assertEquals(calculator, viewModel.uiState.value.apps.first())

        viewModel.type("cam")
        viewModel.openBestMatch()
        runCurrent()

        assertEquals(listOf(camera.id), installedApps.opened)
    }

    @Test
    fun openBestMatch_nothingTypedOrFound_opensNothing() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator, camera))
        val viewModel = viewModel(installedApps)

        listOf("", " ", "zq").forEach {
            viewModel.type(it)
            viewModel.openBestMatch()
            runCurrent()
        }

        assertEquals(emptyList<Any>(), installedApps.opened)
    }

    private fun viewModel(
        installedApps: FakeInstalledApps,
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ) = AllAppsViewModel(installedApps, savedStateHandle, StandardTestDispatcher())

    private fun AllAppsViewModel.type(text: String) {
        query.setTextAndPlaceCursorAtEnd(text)
        // Compose does this before each frame, and here there is no composition.
        Snapshot.sendApplyNotifications()
    }

    /** What a screen that closed with [text] in its field left saved. */
    private fun TestScope.savedSearch(text: String): SavedStateHandle {
        val savedStateHandle = SavedStateHandle()
        viewModel(FakeInstalledApps(), savedStateHandle).type(text)
        runCurrent()
        return savedStateHandle
    }
}
