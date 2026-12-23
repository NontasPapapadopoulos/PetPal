package nondas.pap.petpal.domain.interactor.settings

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.repository.SettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class GetSettingsTest {

    private lateinit var getSettings: GetSettings

    @Mock
    private lateinit var settingsRepository: SettingsRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        getSettings = GetSettings(settingsRepository, dispatcher)
    }

    @Test
    fun execute_getSettings() = runTest {
        val settings = Settings(darkThemeEnabled = true)
        whenever(settingsRepository.get()).thenReturn(flowOf(settings))

        val result = getSettings.execute().first()

        assertEquals(Result.success(settings), result)
        verify(settingsRepository).get()
    }
}
