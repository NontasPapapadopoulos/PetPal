package nondas.pap.petpal.domain.interactor.settings

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.SettingsRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class UpdateSettingsTest {

    private lateinit var updateSettings: UpdateSettings

    @Mock
    private lateinit var settingsRepository: SettingsRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        updateSettings = UpdateSettings(settingsRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_updateSettings() = runTest {
        val settings = Settings(reminderTime = "18:00")

        updateSettings.execute(UpdateSettings.Params(settings))

        verify(settingsRepository).update(settings)
        verify(reminderManager).rescheduleAll(settings)
    }
}
