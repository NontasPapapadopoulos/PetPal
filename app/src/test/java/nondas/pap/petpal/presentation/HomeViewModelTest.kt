package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.interactor.RescheduleReminders
import nondas.pap.petpal.domain.interactor.pet.GetPets
import nondas.pap.petpal.domain.interactor.user.GetUser
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.User
import nondas.pap.petpal.domain.model.enums.Sex
import nondas.pap.petpal.domain.model.enums.Specie
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var getPets: GetPets

    @Mock
    private lateinit var getUser: GetUser

    @Mock
    private lateinit var rescheduleReminders: RescheduleReminders

    private lateinit var viewModel: HomeViewModel

    private fun initViewModel() {
        viewModel = HomeViewModel(getPets, getUser, rescheduleReminders)
    }


    @Before
    fun setUp() {
        whenever(getPets.execute()).thenReturn(flowOf(Result.success(pets)))
        whenever(getUser.execute()).thenReturn(flowOf(Result.success(user)))
    }


    @Test
    fun onFlowStart_getUser_and_pets() = runTest {
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(HomeState(), HomeState(user, pets)), states)
    }

    @Test
    fun onPetsChanged_updatesState() = runTest {
        val petsFlow = MutableStateFlow(Result.success(pets))
        whenever(getPets.execute()).thenReturn(petsFlow)
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()
        petsFlow.value = Result.success(pets.take(1))
        advanceUntilIdle()

        assertEquals(
            listOf(HomeState(), HomeState(user, pets), HomeState(user, pets.take(1))),
            states
        )
    }

    @Test
    fun onGetPetsFailure_keepsInitialState() = runTest {
        whenever(getPets.execute()).thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(HomeState()), states)
    }

    @Test
    fun onGetUserFailure_keepsInitialState() = runTest {
        whenever(getUser.execute()).thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(HomeState()), states)
    }


    companion object {

        val pets = (1..3).map {
            Pet(
                id = it.toString(),
                ownerId = ((1..100).random()).toString(),
                name = "Happy Pet $it",
                birthday = ((1..12).random()).toString(),
                sex = Sex.Male,
                specie = Specie.Dog,
                breed = "whatever",
                weight = "10",
                microchipNumber = ((1..10000).random()).toString()
            )
        }

        val user = User(
            fullName = "Nondas papa",
            email = "nondas@pap.gr"
        )
    }
}