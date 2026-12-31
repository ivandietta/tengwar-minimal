package io.github.ivandietta.tengwarminimal.allapps

import io.github.ivandietta.tengwarminimal.core.platform.apps.FakeInstalledApps
import io.github.ivandietta.tengwarminimal.core.platform.apps.installedApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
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
        val viewModel = AllAppsViewModel(FakeInstalledApps(listOf(calculator)))

        assertEquals(AllAppsUiState(listOf(calculator)), viewModel.uiState.value)
    }

    @Test
    fun uiState_appsNotReadYet_isEmpty() = runTest {
        val viewModel = AllAppsViewModel(FakeInstalledApps(apps = null))

        assertEquals(AllAppsUiState(emptyList()), viewModel.uiState.value)
    }

    @Test
    fun uiState_appInstalled_followsTheChange() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator))
        val viewModel = AllAppsViewModel(installedApps)

        installedApps.setApps(listOf(calculator, camera))
        runCurrent()

        assertEquals(AllAppsUiState(listOf(calculator, camera)), viewModel.uiState.value)
    }

    @Test
    fun open_anApp_opensIt() = runTest {
        val installedApps = FakeInstalledApps(listOf(calculator, camera))
        val viewModel = AllAppsViewModel(installedApps)

        viewModel.open(camera.id)

        assertEquals(listOf(camera.id), installedApps.opened)
    }
}
