package nondas.pap.petpal.domain.interactor.medicine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.MedicineRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class AddMedicineTest {

    private lateinit var addMedicine: AddMedicine

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        addMedicine = AddMedicine(medicineRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_addMedicine() = runTest {
        val medicine = Medicine(petId = "petId", name = "Rabies")
        val saved = medicine.copy(id = "medicineId")
        whenever(medicineRepository.add(medicine)).thenReturn(saved)

        addMedicine.execute(AddMedicine.Params(medicine))

        verify(medicineRepository).add(medicine)
        verify(reminderManager).schedule(saved)
    }

    @Test
    fun execute_addMedicine_whenRepositoryFails_doesNotSchedule() = runTest {
        val medicine = Medicine(petId = "petId", name = "Rabies")
        val exception = RuntimeException()
        whenever(medicineRepository.add(medicine)).thenThrow(exception)

        val result = addMedicine.execute(AddMedicine.Params(medicine))

        assertEquals(exception, result.exceptionOrNull())
        verifyNoInteractions(reminderManager)
    }
}
