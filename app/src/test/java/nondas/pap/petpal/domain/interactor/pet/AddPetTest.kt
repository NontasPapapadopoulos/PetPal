package nondas.pap.petpal.domain.interactor.pet

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.repository.PetRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class AddPetTest {

    private lateinit var addPet: AddPet

    @Mock
    private lateinit var petRepository: PetRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        addPet = AddPet(petRepository, dispatcher)
    }

    @Test
    fun execute_addPet() = runTest {
        val pet = Pet(id = "petId", name = "Rex")

        addPet.execute(AddPet.Params(pet))

        verify(petRepository).add(pet)
    }
}
