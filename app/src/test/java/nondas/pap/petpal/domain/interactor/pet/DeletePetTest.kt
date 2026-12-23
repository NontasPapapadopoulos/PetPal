package nondas.pap.petpal.domain.interactor.pet

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.PetRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class DeletePetTest {

    private lateinit var deletePet: DeletePet

    @Mock
    private lateinit var petRepository: PetRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        deletePet = DeletePet(petRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_deletePet() = runTest {
        deletePet.execute(DeletePet.Params("petId"))

        inOrder(reminderManager, petRepository) {
            verify(reminderManager).cancelForPet("petId")
            verify(petRepository).delete("petId")
        }
    }
}
