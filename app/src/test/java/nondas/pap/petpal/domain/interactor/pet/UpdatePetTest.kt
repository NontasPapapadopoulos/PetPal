package nondas.pap.petpal.domain.interactor.pet

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.PetRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class UpdatePetTest {

    private lateinit var updatePet: UpdatePet

    @Mock
    private lateinit var petRepository: PetRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        updatePet = UpdatePet(petRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_updatePet() = runTest {
        val pet = Pet(id = "petId", name = "Rex")

        updatePet.execute(UpdatePet.Params(pet))

        verify(petRepository).update(pet)
        verify(reminderManager).scheduleForPet(pet)
    }
}
