package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.interactor.medicine.AddMedicine
import nondas.pap.petpal.domain.interactor.medicine.DeleteMedicine
import nondas.pap.petpal.domain.interactor.medicine.GetMedicine
import nondas.pap.petpal.domain.interactor.medicine.UpdateMedicine
import nondas.pap.petpal.domain.interactor.pet.GetPets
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
class MedicineViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var getMedicine: GetMedicine

    @Mock
    private lateinit var addMedicine: AddMedicine

    @Mock
    private lateinit var updateMedicine: UpdateMedicine

    @Mock
    private lateinit var deleteMedicine: DeleteMedicine

    @Mock
    private lateinit var getPets: GetPets

    private lateinit var viewModel: MedicineViewModel

    private val pets = listOf(Pet(id = "petId", name = "Rex"), Pet(id = "otherId", name = "Luna"))

    private val medicine = Medicine(id = "medicineId", petId = "petId", name = "Rabies")

    private fun initViewModel() {
        viewModel = MedicineViewModel(
            getMedicine,
            addMedicine,
            updateMedicine,
            deleteMedicine,
            getPets,
            "petId",
            "medicineId"
        )
    }

    @Before
    fun setUp() {
        whenever(getPets.execute()).thenReturn(flowOf(Result.success(pets)))
        whenever(getMedicine.execute(GetMedicine.Params("petId", "medicineId")))
            .thenReturn(flowOf(Result.success(medicine)))
    }

    @Test
    fun onFlowStart_getPets_and_medicine() = runTest {
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(MedicineState(), MedicineState(pets, medicine)), states)
    }

    @Test
    fun onGetPetsFailure_keepsInitialState() = runTest {
        whenever(getPets.execute()).thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(MedicineState()), states)
    }

    @Test
    fun onGetMedicineFailure_keepsInitialState() = runTest {
        whenever(getMedicine.execute(GetMedicine.Params("petId", "medicineId")))
            .thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(MedicineState()), states)
    }

    @Test
    fun onAddMedicine_success_addsToPetAndNavigates() = runTest {
        whenever(addMedicine.execute(AddMedicine.Params(medicine))).thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onAddMedicine(medicine.copy(petId = ""))
        advanceUntilIdle()

        verify(addMedicine).execute(AddMedicine.Params(medicine))
        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onAddMedicine_failure_doesNotNavigate() = runTest {
        whenever(addMedicine.execute(AddMedicine.Params(medicine)))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onAddMedicine(medicine)
        advanceUntilIdle()

        assertTrue(navigation.isEmpty())
    }

    @Test
    fun onUpdateMedicine_success_navigates() = runTest {
        whenever(updateMedicine.execute(UpdateMedicine.Params(medicine)))
            .thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onUpdateMedicine(medicine)
        advanceUntilIdle()

        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onUpdateMedicine_failure_doesNotNavigate() = runTest {
        whenever(updateMedicine.execute(UpdateMedicine.Params(medicine)))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onUpdateMedicine(medicine)
        advanceUntilIdle()

        assertTrue(navigation.isEmpty())
    }

    @Test
    fun onDeleteMedicine_success_navigatesAndShowsMessage() = runTest {
        whenever(deleteMedicine.execute(DeleteMedicine.Params(medicine)))
            .thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        val messages = collectStates(viewModel.messageFlow)
        collectStates(viewModel.state)
        advanceUntilIdle()
        viewModel.onDeleteMedicine()
        advanceUntilIdle()

        assertEquals(listOf(Unit), navigation)
        assertEquals(listOf("Medicine deleted"), messages)
    }

    @Test
    fun onDeleteMedicine_failure_showsError() = runTest {
        whenever(deleteMedicine.execute(DeleteMedicine.Params(medicine)))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        collectStates(viewModel.state)
        advanceUntilIdle()
        viewModel.onDeleteMedicine()
        advanceUntilIdle()

        assertEquals(listOf("Failed"), messages)
        assertTrue(navigation.isEmpty())
    }
}
