package nondas.pap.petpal.domain.interactor.medicine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.MedicineRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class SetMedicineDoneTest {

    private lateinit var setMedicineDone: SetMedicineDone

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        setMedicineDone = SetMedicineDone(medicineRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_setMedicineDone() = runTest {
        setMedicineDone.execute(SetMedicineDone.Params("petId", "medicineId"))

        verify(reminderManager).cancel("medicineId")
        verify(medicineRepository).setDone("petId", "medicineId", true)
    }
}
