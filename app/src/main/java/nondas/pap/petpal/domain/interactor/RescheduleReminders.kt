package nondas.pap.petpal.domain.interactor

import kotlinx.coroutines.CoroutineDispatcher
import nondas.pap.petpal.domain.executor.IoDispatcher
import nondas.pap.petpal.domain.reminder.ReminderManager
import javax.inject.Inject


class RescheduleReminders @Inject constructor(
    private val reminderManager: ReminderManager,
    @IoDispatcher dispatcher: CoroutineDispatcher
): SuspendUseCase<Unit, Unit>(dispatcher) {

    override suspend fun invoke(params: Unit) {
        reminderManager.rescheduleAll()
    }
}
