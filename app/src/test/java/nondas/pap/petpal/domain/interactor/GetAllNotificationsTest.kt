package nondas.pap.petpal.domain.interactor

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Notification
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.repository.MedicineRepository
import nondas.pap.petpal.domain.repository.PetRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class GetAllNotificationsTest {

    private lateinit var getAllNotifications: GetAllNotifications

    @Mock
    private lateinit var petRepository: PetRepository

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        getAllNotifications = GetAllNotifications(petRepository, medicineRepository, dispatcher)
    }

    @Test
    fun execute_getAllNotifications() = runTest(dispatcher) {
        val rex = Pet(id = "rexId", name = "Rex")
        val luna = Pet(id = "lunaId", name = "Luna")
        val vaccine = Medicine(id = "1", type = MedicineType.Vaccine, date = "10/01/2027")
        val pill = Medicine(id = "2", type = MedicineType.Pill, date = "11/01/2027")
        val treatment = Medicine(id = "3", type = MedicineType.Treatment, date = "12/01/2027")
        whenever(petRepository.getAll()).thenReturn(flowOf(listOf(rex, luna)))
        whenever(medicineRepository.getAll("rexId")).thenReturn(flowOf(listOf(vaccine, pill)))
        whenever(medicineRepository.getAll("lunaId")).thenReturn(flowOf(listOf(treatment)))

        val result = getAllNotifications.execute().first()

        val expected = listOf(
            Notification(medicineType = MedicineType.Vaccine, pet = "Rex", date = "10/01/2027"),
            Notification(medicineType = MedicineType.Pill, pet = "Rex", date = "11/01/2027"),
            Notification(medicineType = MedicineType.Treatment, pet = "Luna", date = "12/01/2027")
        )
        assertEquals(Result.success(expected), result)
    }

    @Test
    fun execute_getAllNotifications_excludesDoneMedicines() = runTest(dispatcher) {
        val pending = Medicine(id = "1", type = MedicineType.Pill, date = "10/01/2027")
        val done = Medicine(id = "2", type = MedicineType.Vaccine, date = "11/01/2027", done = true)
        whenever(petRepository.getAll()).thenReturn(flowOf(listOf(Pet(id = "petId", name = "Rex"))))
        whenever(medicineRepository.getAll("petId")).thenReturn(flowOf(listOf(pending, done)))

        val result = getAllNotifications.execute().first()

        val expected = listOf(
            Notification(medicineType = MedicineType.Pill, pet = "Rex", date = "10/01/2027")
        )
        assertEquals(Result.success(expected), result)
    }

    @Test
    fun execute_getAllNotifications_whenNoPets_returnsEmptyList() = runTest(dispatcher) {
        whenever(petRepository.getAll()).thenReturn(flowOf(emptyList()))

        val result = getAllNotifications.execute().first()

        assertEquals(Result.success(emptyList<Notification>()), result)
        verifyNoInteractions(medicineRepository)
    }
}
