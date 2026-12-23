package nondas.pap.petpal.domain.interactor.pet

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.repository.PetRepository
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
class GetPetTest {

    private lateinit var getPet: GetPet

    @Mock
    private lateinit var petRepository: PetRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        getPet = GetPet(petRepository, dispatcher)
    }

    @Test
    fun execute_getPet() = runTest {
        val pet = Pet(id = "petId", name = "Rex")
        whenever(petRepository.get("petId")).thenReturn(flowOf(pet))

        val result = getPet.execute(GetPet.Params("petId")).first()

        assertEquals(Result.success(pet), result)
        verify(petRepository).get("petId")
    }

    @Test
    fun execute_getPet_whenIdIsEmpty_emitsNothing() = runTest {
        val results = getPet.execute(GetPet.Params("")).toList()

        assertTrue(results.isEmpty())
        verifyNoInteractions(petRepository)
    }
}
