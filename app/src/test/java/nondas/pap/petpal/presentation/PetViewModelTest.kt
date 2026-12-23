package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.pet.AddPet
import nondas.pap.petpal.domain.interactor.pet.GetPet
import nondas.pap.petpal.domain.interactor.pet.UpdatePet
import nondas.pap.petpal.domain.model.Pet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class PetViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var addPet: AddPet

    @Mock
    private lateinit var updatePet: UpdatePet

    @Mock
    private lateinit var getPet: GetPet

    private lateinit var viewModel: PetViewModel

    private val pet = Pet(id = "petId", name = "Rex")

    private fun initViewModel() {
        viewModel = PetViewModel(addPet, updatePet, getPet, "petId")
    }

    @Before
    fun setUp() {
        whenever(getPet.execute(GetPet.Params("petId"))).thenReturn(flowOf(Result.success(pet)))
    }

    @Test
    fun onFlowStart_getPet() = runTest {
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(Pet(photoUrl = ""), pet), states)
    }

    @Test
    fun onGetPetFailure_keepsInitialState() = runTest {
        whenever(getPet.execute(GetPet.Params("petId")))
            .thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(Pet(photoUrl = "")), states)
    }

    @Test
    fun onAddPet_success_navigates() = runTest {
        whenever(addPet.execute(AddPet.Params(pet))).thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onAddPet(pet)
        advanceUntilIdle()

        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onAddPet_failure_doesNotNavigate() = runTest {
        whenever(addPet.execute(AddPet.Params(pet))).thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onAddPet(pet)
        advanceUntilIdle()

        assertTrue(navigation.isEmpty())
    }

    @Test
    fun onUpdate_success_navigates() = runTest {
        whenever(updatePet.execute(UpdatePet.Params(pet))).thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onUpdate(pet)
        advanceUntilIdle()

        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onUpdate_failure_doesNotNavigate() = runTest {
        whenever(updatePet.execute(UpdatePet.Params(pet)))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onUpdate(pet)
        advanceUntilIdle()

        assertTrue(navigation.isEmpty())
    }
}
