package nondas.pap.petpal.domain.interactor.pet

import kotlinx.coroutines.CoroutineDispatcher
import nondas.pap.petpal.domain.executor.IoDispatcher
import nondas.pap.petpal.domain.interactor.SuspendUseCase
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.repository.PetRepository
import nondas.pap.petpal.domain.reminder.ReminderManager
import javax.inject.Inject

class UpdatePet @Inject constructor(
    private val petRepository: PetRepository,
    private val reminderManager: ReminderManager,
    @IoDispatcher dispatcher: CoroutineDispatcher
): SuspendUseCase<Unit, UpdatePet.Params>(dispatcher) {

    override suspend fun invoke(params: Params) {
        petRepository.update(params.pet)
        // The pet's name is part of the notification text.
        reminderManager.scheduleForPet(params.pet)
    }

    data class Params(val pet: Pet)
}