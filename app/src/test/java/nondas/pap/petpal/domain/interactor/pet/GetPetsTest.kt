package nondas.pap.petpal.domain.interactor.pet

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.repository.PetRepository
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
class GetPetsTest {

    private lateinit var getPets: GetPets

    @Mock
    private lateinit var petRepository: PetRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        getPets = GetPets(petRepository, dispatcher)
    }

    @Test
    fun execute_getPets() = runTest {
        val pets = listOf(Pet(id = "1"), Pet(id = "2"))
        whenever(petRepository.getAll()).thenReturn(flowOf(pets))

        val result = getPets.execute().first()

        assertEquals(Result.success(pets), result)
        verify(petRepository).getAll()
    }
}
