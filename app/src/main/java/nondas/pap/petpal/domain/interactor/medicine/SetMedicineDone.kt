package nondas.pap.petpal.domain.interactor.medicine

import kotlinx.coroutines.CoroutineDispatcher
import nondas.pap.petpal.domain.executor.IoDispatcher
import nondas.pap.petpal.domain.interactor.SuspendUseCase
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.MedicineRepository
import javax.inject.Inject


class SetMedicineDone @Inject constructor(
    private val medicineRepository: MedicineRepository,
    private val reminderManager: ReminderManager,
    @IoDispatcher dispatcher: CoroutineDispatcher
): SuspendUseCase<Unit, SetMedicineDone.Params>(dispatcher) {

    override suspend fun invoke(params: Params) {
        reminderManager.cancel(params.medicineId)
        medicineRepository.setDone(params.petId, params.medicineId, done = true)
    }

    data class Params(val petId: String, val medicineId: String)
}
