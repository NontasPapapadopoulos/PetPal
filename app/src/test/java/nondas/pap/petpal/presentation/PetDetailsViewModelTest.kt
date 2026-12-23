package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.medicine.GetMedicines
import nondas.pap.petpal.domain.interactor.medicine.UpdateMedicine
import nondas.pap.petpal.domain.interactor.pet.DeletePet
import nondas.pap.petpal.domain.interactor.pet.GetPet
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Pet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class PetDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var getMedicines: GetMedicines

    @Mock
    private lateinit var getPet: GetPet

    @Mock
    private lateinit var deletePet: DeletePet

    @Mock
    private lateinit var updateMedicine: UpdateMedicine

    private lateinit var viewModel: PetDetailsViewModel

    private val pet = Pet(id = "petId", name = "Rex")

    private val medicine = Medicine(id = "medicineId", petId = "petId", name = "Rabies")

    private fun initViewModel() {
        viewModel = PetDetailsViewModel(
            getMedicines,
            getPet,
            deletePet,
            updateMedicine,
            "petId"
        )
    }

    @Before
    fun setUp() {
        whenever(getPet.execute(GetPet.Params("petId"))).thenReturn(flowOf(Result.success(pet)))
        whenever(getMedicines.execute(GetMedicines.Params("petId")))
            .thenReturn(flowOf(Result.success(listOf(medicine))))
    }

    @Test
    fun onFlowStart_getPet_and_medicines() = runTest {
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(PetState(), PetState(pet, listOf(medicine))), states)
    }

    @Test
    fun onMedicinesChanged_updatesState() = runTest {
        val medicinesFlow = MutableStateFlow(Result.success(listOf(medicine)))
        whenever(getMedicines.execute(GetMedicines.Params("petId"))).thenReturn(medicinesFlow)
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()
        medicinesFlow.value = Result.success(emptyList())
        advanceUntilIdle()

        assertEquals(
            listOf(PetState(), PetState(pet, listOf(medicine)), PetState(pet, emptyList())),
            states
        )
    }

    @Test
    fun onGetPetFailure_keepsInitialState() = runTest {
        whenever(getPet.execute(GetPet.Params("petId")))
            .thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(PetState()), states)
    }

    @Test
    fun onGetMedicinesFailure_keepsInitialState() = runTest {
        whenever(getMedicines.execute(GetMedicines.Params("petId")))
            .thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(PetState()), states)
    }

    @Test
    fun deletePet_success_navigatesAndShowsMessage() = runTest {
        whenever(deletePet.execute(DeletePet.Params("petId"))).thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        val messages = collectStates(viewModel.messageFlow)
        viewModel.deletePet()
        advanceUntilIdle()

        assertEquals(listOf(Unit), navigation)
        assertEquals(listOf("Pet deleted"), messages)
    }

    @Test
    fun deletePet_failure_showsError() = runTest {
        whenever(deletePet.execute(DeletePet.Params("petId")))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.deletePet()
        advanceUntilIdle()

        assertEquals(listOf("Failed"), messages)
        assertTrue(navigation.isEmpty())
    }

    @Test
    fun updateMedicine_togglesDone() = runTest {
        val done = medicine.copy(done = true)
        whenever(updateMedicine.execute(UpdateMedicine.Params(done)))
            .thenReturn(Result.success(Unit))
        whenever(updateMedicine.execute(UpdateMedicine.Params(medicine)))
            .thenReturn(Result.success(Unit))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        viewModel.updateMedicine(medicine)
        viewModel.updateMedicine(done)
        advanceUntilIdle()

        verify(updateMedicine).execute(UpdateMedicine.Params(done))
        verify(updateMedicine).execute(UpdateMedicine.Params(medicine))
        assertTrue(messages.isEmpty())
    }

    @Test
    fun updateMedicine_failure_showsError() = runTest {
        whenever(updateMedicine.execute(UpdateMedicine.Params(medicine.copy(done = true))))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        viewModel.updateMedicine(medicine)
        advanceUntilIdle()

        assertEquals(listOf("Failed"), messages)
    }
}
