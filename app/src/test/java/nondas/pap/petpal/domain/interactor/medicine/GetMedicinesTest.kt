package nondas.pap.petpal.domain.interactor.medicine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.repository.MedicineRepository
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
class GetMedicinesTest {

    private lateinit var getMedicines: GetMedicines

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        getMedicines = GetMedicines(medicineRepository, dispatcher)
    }

    @Test
    fun execute_getMedicines() = runTest {
        val medicines = listOf(Medicine(id = "1"), Medicine(id = "2"))
        whenever(medicineRepository.getAll("petId")).thenReturn(flowOf(medicines))

        val result = getMedicines.execute(GetMedicines.Params("petId")).first()

        assertEquals(Result.success(medicines), result)
        verify(medicineRepository).getAll("petId")
    }
}
