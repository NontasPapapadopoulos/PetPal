package nondas.pap.petpal.domain.interactor.pet

import kotlinx.coroutines.CoroutineDispatcher
import nondas.pap.petpal.domain.executor.IoDispatcher
import nondas.pap.petpal.domain.interactor.SuspendUseCase
import nondas.pap.petpal.domain.repository.PetRepository
import nondas.pap.petpal.domain.reminder.ReminderManager
import javax.inject.Inject

class DeletePet @Inject constructor(
    private val petRepository: PetRepository,
    private val reminderManager: ReminderManager,
    @IoDispatcher dispatcher: CoroutineDispatcher
): SuspendUseCase<Unit, DeletePet.Params>(dispatcher) {

    override suspend fun invoke(params: Params) {
        // Read the pet's medicines before they are deleted.
        reminderManager.cancelForPet(params.petId)
        petRepository.delete(params.petId)
    }

    data class Params(val petId: String)
}