package nondas.pap.petpal.domain.interactor.medicine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.repository.MedicineRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
class GetMedicineTest {

    private lateinit var getMedicine: GetMedicine

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        getMedicine = GetMedicine(medicineRepository, dispatcher)
    }

    @Test
    fun execute_getMedicine() = runTest {
        val medicine = Medicine(id = "medicineId", petId = "petId", name = "Rabies")
        whenever(medicineRepository.get("petId", "medicineId")).thenReturn(flowOf(medicine))

        val result = getMedicine.execute(GetMedicine.Params("petId", "medicineId")).first()

        assertEquals(Result.success(medicine), result)
        verify(medicineRepository).get("petId", "medicineId")
    }

    @Test
    fun execute_getMedicine_whenMedicineIdIsEmpty_emitsNothing() = runTest {
        val results = getMedicine.execute(GetMedicine.Params("petId", "")).toList()

        assertTrue(results.isEmpty())
        verifyNoInteractions(medicineRepository)
    }
}
