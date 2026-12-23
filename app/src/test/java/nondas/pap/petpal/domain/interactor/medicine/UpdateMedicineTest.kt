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
class UpdateMedicineTest {

    private lateinit var updateMedicine: UpdateMedicine

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        updateMedicine = UpdateMedicine(medicineRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_updateMedicine() = runTest {
        val medicine = Medicine(id = "medicineId", petId = "petId", name = "Rabies")

        updateMedicine.execute(UpdateMedicine.Params(medicine))

        verify(medicineRepository).update(medicine)
        verify(reminderManager).schedule(medicine)
    }
}
