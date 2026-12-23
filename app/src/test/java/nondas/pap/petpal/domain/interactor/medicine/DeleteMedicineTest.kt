package nondas.pap.petpal.domain.interactor.medicine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Medicine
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
class DeleteMedicineTest {

    private lateinit var deleteMedicine: DeleteMedicine

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        deleteMedicine = DeleteMedicine(medicineRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_deleteMedicine() = runTest {
        val medicine = Medicine(id = "medicineId", petId = "petId", name = "Rabies")

        deleteMedicine.execute(DeleteMedicine.Params(medicine))

        verify(medicineRepository).delete(medicine)
        verify(reminderManager).cancel("medicineId")
    }
}
