package nondas.pap.petpal.domain.reminder

import nondas.pap.petpal.domain.model.Reminder

/**
 * Platform abstraction for scheduling reminder alarms. Implemented with AlarmManager
 * in the reminders package.
 */
interface ReminderScheduler {

    /** Schedules (or replaces) the reminder for [nondas.pap.petpal.domain.model.Reminder.medicineId]. */
    fun schedule(reminder: Reminder)

    /**
     * Cancels the pending reminder for [medicineId].
     * When [dismissNotification] is true, a notification that is already showing is removed too.
     */
    fun cancel(medicineId: String, dismissNotification: Boolean = true)

    /** Cancels every reminder this scheduler has scheduled. */
    fun cancelAll(dismissNotifications: Boolean = true)
}
