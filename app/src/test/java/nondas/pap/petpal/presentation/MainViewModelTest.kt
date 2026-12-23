package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.interactor.settings.GetSettings
import nondas.pap.petpal.domain.model.Settings
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var getSettings: GetSettings

    private lateinit var viewModel: MainViewModel

    private val settings = Settings(darkThemeEnabled = true)

    private fun initViewModel() {
        viewModel = MainViewModel(getSettings)
    }

    @Test
    fun onFlowStart_getSettings() = runTest {
        whenever(getSettings.execute()).thenReturn(flowOf(Result.success(settings)))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(Settings.DEFAULT, settings), states)
    }

    @Test
    fun onSettingsChanged_updatesState() = runTest {
        val settingsFlow = MutableStateFlow(Result.success(settings))
        whenever(getSettings.execute()).thenReturn(settingsFlow)
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()
        settingsFlow.value = Result.success(settings.copy(darkThemeEnabled = false, reminderTime = "18:00"))
        advanceUntilIdle()

        assertEquals(
            listOf(Settings.DEFAULT, settings, Settings(reminderTime = "18:00")),
            states
        )
    }

    @Test
    fun onGetSettingsFailure_keepsInitialState() = runTest {
        whenever(getSettings.execute()).thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(Settings.DEFAULT), states)
    }
}
