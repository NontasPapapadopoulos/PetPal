package nondas.pap.petpal.domain.interactor

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.reminder.ReminderManager
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class RescheduleRemindersTest {

    private lateinit var rescheduleReminders: RescheduleReminders

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        rescheduleReminders = RescheduleReminders(reminderManager, dispatcher)
    }

    @Test
    fun execute_rescheduleReminders() = runTest {
        rescheduleReminders.execute()

        verify(reminderManager).rescheduleAll()
    }
}
